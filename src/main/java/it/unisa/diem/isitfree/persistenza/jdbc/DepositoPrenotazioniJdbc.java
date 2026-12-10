/**
 * @file DepositoPrenotazioniJdbc.java
 * @brief Definisce la classe DepositoPrenotazioniJdbc.
 * @author Federica Salerno
 * @date 10 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.persistenza.jdbc;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Intervallo;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.dominio.Serie;
import it.unisa.diem.isitfree.dominio.TipoAttivita;
import it.unisa.diem.isitfree.persistenza.DepositoPrenotazioni;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * @brief Realizzazione di DepositoPrenotazioni su database PostgreSQL tramite JDBC.
 *
 * Usa le tabelle `prenotazione` e `serie`. Contiene solo le istruzioni SQL:
 * connessione e transazioni sono affidate a Database. Ogni metodo esegue le
 * proprie istruzioni in un'unica transazione: una serie e le sue occorrenze
 * sono salvate o cancellate tutte insieme oppure per nulla (NF9, FI3.12).
 *
 * La riga di `serie` è inserita insieme alle prime occorrenze ed è cancellata
 * quando non le resta più alcuna occorrenza. Il tipo di attività è salvato
 * con il nome del valore dell'enumerazione (es. `LEZIONE`).
 *
 * Il contratto di ogni metodo è quello di DepositoPrenotazioni.
 *
 * @see DepositoPrenotazioni
 * @see Database
 */
public class DepositoPrenotazioniJdbc implements DepositoPrenotazioni {

    /** @brief Lettura di tutte le serie. */
    private static final String SQL_LEGGI_SERIE =
            "SELECT id, data_termine FROM serie";
    /** @brief Lettura di tutte le prenotazioni. */
    private static final String SQL_LEGGI_PRENOTAZIONI =
            "SELECT id, aula_codice, docente_email, tipo, denominazione, data, ora_inizio, "
            + "ora_fine, serie_id FROM prenotazione";
    /** @brief Inserimento di una serie, se non è già salvata. */
    private static final String SQL_INSERISCI_SERIE =
            "INSERT INTO serie (id, data_termine) VALUES (?, ?) ON CONFLICT (id) DO NOTHING";
    /**
     * @brief Inserimento di una prenotazione.
     *
     * I primi sette parametri sono nello stesso ordine di SQL_AGGIORNA_PRENOTAZIONE.
     */
    private static final String SQL_INSERISCI_PRENOTAZIONE =
            "INSERT INTO prenotazione (aula_codice, docente_email, tipo, denominazione, data, "
            + "ora_inizio, ora_fine, id, serie_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    /** @brief Aggiornamento di una prenotazione; `serie_id` non è toccato (FI4.9). */
    private static final String SQL_AGGIORNA_PRENOTAZIONE =
            "UPDATE prenotazione SET aula_codice = ?, docente_email = ?, tipo = ?, "
            + "denominazione = ?, data = ?, ora_inizio = ?, ora_fine = ? WHERE id = ?";
    /** @brief Cancellazione di una prenotazione. */
    private static final String SQL_ELIMINA_PRENOTAZIONE =
            "DELETE FROM prenotazione WHERE id = ?";
    /** @brief Cancellazione delle serie rimaste senza occorrenze. */
    private static final String SQL_ELIMINA_SERIE_SENZA_OCCORRENZE =
            "DELETE FROM serie WHERE NOT EXISTS "
            + "(SELECT 1 FROM prenotazione WHERE prenotazione.serie_id = serie.id)";

    /** @brief Posizione del parametro `id` in SQL_INSERISCI_PRENOTAZIONE e SQL_AGGIORNA_PRENOTAZIONE. */
    private static final int PARAMETRO_ID = 8;
    /** @brief Posizione del parametro `serie_id` in SQL_INSERISCI_PRENOTAZIONE. */
    private static final int PARAMETRO_SERIE = 9;

    /** @brief Messaggio per una prenotazione salvata con dati non validi; `%s` è l'identificativo. */
    private static final String MESSAGGIO_PRENOTAZIONE_NON_VALIDA =
            "Il database contiene dati non validi per la prenotazione %s.";
    /** @brief Messaggio per un'aula assente dall'elenco; i segnaposto sono prenotazione e codice. */
    private static final String MESSAGGIO_AULA_SCONOSCIUTA =
            "La prenotazione %s riferisce l'aula %s, che non è tra le aule caricate.";
    /** @brief Messaggio per un docente assente dall'elenco; i segnaposto sono prenotazione ed e-mail. */
    private static final String MESSAGGIO_DOCENTE_SCONOSCIUTO =
            "La prenotazione %s riferisce il docente %s, che non è tra i docenti caricati.";
    /** @brief Messaggio per una serie assente; i segnaposto sono prenotazione e serie. */
    private static final String MESSAGGIO_SERIE_SCONOSCIUTA =
            "La prenotazione %s riferisce la serie %s, che non è salvata.";
    /** @brief Messaggio per una prenotazione da modificare o eliminare che non è salvata. */
    private static final String MESSAGGIO_PRENOTAZIONE_ASSENTE =
            "Salvataggio non riuscito: la prenotazione %s non è presente nel database.";

    private final Database database;

    /**
     * @brief Crea il deposito.
     *
     * @pre `database != null`
     *
     * @param[in] database Accesso al database da usare per tutte le operazioni.
     * @see Database
     */
    public DepositoPrenotazioniJdbc(Database database) {
        this.database = database;
    }

    /**
     * @brief Legge tutte le righe di `prenotazione` e di `serie`.
     *
     * Ogni prenotazione è collegata all'aula con lo stesso codice e al
     * docente con la stessa e-mail presenti nelle liste ricevute; le
     * occorrenze con lo stesso `serie_id` condividono un solo oggetto Serie.
     * Codici ed e-mail sono confrontati senza distinguere maiuscole e
     * minuscole.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoPrenotazioni#caricaTutte(List, List).
     *
     * @param[in] aule Aule già caricate, a cui collegare le prenotazioni.
     * @param[in] docenti Docenti già caricati, a cui collegare le prenotazioni.
     * @return Le prenotazioni lette dal database, collegate ad aule, docenti
     *        e serie.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6), se i dati letti non
     *         rispettano le regole del dominio oppure se una prenotazione
     *         riferisce un'aula o un docente assenti dalle liste.
     * @see DepositoPrenotazioni#caricaTutte(List<Aula>, List<Docente>)
     * @see Database#inTransazione
     */
    @Override
    public List<Prenotazione> caricaTutte(List<Aula> aule, List<Docente> docenti)
            throws PersistenzaException {
        final Map<String, Aula> aulePerCodice = new HashMap<>();
        for (Aula aula : aule) {
            aulePerCodice.put(chiave(aula.getCodice()), aula);
        }
        final Map<String, Docente> docentiPerEmail = new HashMap<>();
        for (Docente docente : docenti) {
            docentiPerEmail.put(chiave(docente.getEmail()), docente);
        }
        return database.inTransazione(connessione -> {
            Map<UUID, Serie> seriePerId = leggiSerie(connessione);
            List<Prenotazione> prenotazioni = new ArrayList<>();
            try (PreparedStatement comando = connessione.prepareStatement(SQL_LEGGI_PRENOTAZIONI);
                    ResultSet righe = comando.executeQuery()) {
                while (righe.next()) {
                    prenotazioni.add(creaPrenotazione(righe, aulePerCodice, docentiPerEmail,
                            seriePerId));
                }
            }
            return prenotazioni;
        });
    }

    /**
     * @brief Restituisce la forma di un codice o di un'e-mail usata per cercarli nelle mappe.
     *
     * @param[in] testo Codice di un'aula o e-mail di un docente.
     * @return Il testo in minuscolo, così il confronto non distingue
     *         maiuscole e minuscole.
     */
    private static String chiave(String testo) {
        return testo.toLowerCase(Locale.ROOT);
    }

    /**
     * @brief Legge tutte le righe di `serie`, creando un solo oggetto Serie per riga.
     *
     * @param[in] connessione Connessione con la transazione in corso.
     * @return Le serie salvate, indicizzate per identificativo.
     * @throws SQLException se la lettura non riesce.
     * @throws PersistenzaException se una riga non rispetta le regole di Serie.
     */
    private static Map<UUID, Serie> leggiSerie(Connection connessione)
            throws SQLException, PersistenzaException {
        Map<UUID, Serie> seriePerId = new HashMap<>();
        try (PreparedStatement comando = connessione.prepareStatement(SQL_LEGGI_SERIE);
                ResultSet righe = comando.executeQuery()) {
            while (righe.next()) {
                UUID id = righe.getObject("id", UUID.class);
                try {
                    seriePerId.put(id, new Serie(id, righe.getObject("data_termine",
                            LocalDate.class)));
                } catch (DatiNonValidiException e) {
                    throw new PersistenzaException(
                            String.format(MESSAGGIO_PRENOTAZIONE_NON_VALIDA, id), e);
                }
            }
        }
        return seriePerId;
    }

    /**
     * @brief Crea la prenotazione della riga corrente, collegata ad aula, docente e serie.
     *
     * @param[in] riga Risultato posizionato sulla riga da leggere.
     * @param[in] aulePerCodice Aule caricate, indicizzate con chiave().
     * @param[in] docentiPerEmail Docenti caricati, indicizzati con chiave().
     * @param[in] seriePerId Serie lette, indicizzate per identificativo.
     * @return La prenotazione letta.
     * @throws SQLException se la lettura della riga non riesce.
     * @throws PersistenzaException se l'aula, il docente o la serie non si
     *         trovano oppure i dati non rispettano le regole del dominio.
     */
    private static Prenotazione creaPrenotazione(ResultSet riga, Map<String, Aula> aulePerCodice,
            Map<String, Docente> docentiPerEmail, Map<UUID, Serie> seriePerId)
            throws SQLException, PersistenzaException {
        UUID id = riga.getObject("id", UUID.class);
        String codiceAula = riga.getString("aula_codice");
        Aula aula = aulePerCodice.get(chiave(codiceAula));
        if (aula == null) {
            throw new PersistenzaException(String.format(MESSAGGIO_AULA_SCONOSCIUTA, id, codiceAula));
        }
        String email = riga.getString("docente_email");
        Docente docente = docentiPerEmail.get(chiave(email));
        if (docente == null) {
            throw new PersistenzaException(String.format(MESSAGGIO_DOCENTE_SCONOSCIUTO, id, email));
        }
        UUID idSerie = riga.getObject("serie_id", UUID.class);
        Serie serie = null;
        if (idSerie != null) {
            serie = seriePerId.get(idSerie);
            if (serie == null) {
                throw new PersistenzaException(
                        String.format(MESSAGGIO_SERIE_SCONOSCIUTA, id, idSerie));
            }
        }
        try {
            TipoAttivita tipo = TipoAttivita.valueOf(riga.getString("tipo"));
            Intervallo intervallo = new Intervallo(riga.getObject("data", LocalDate.class),
                    riga.getObject("ora_inizio", LocalTime.class),
                    riga.getObject("ora_fine", LocalTime.class));
            return new Prenotazione(id, aula, docente, tipo, riga.getString("denominazione"),
                    intervallo, serie);
        } catch (DatiNonValidiException | IllegalArgumentException e) {
            throw new PersistenzaException(String.format(MESSAGGIO_PRENOTAZIONE_NON_VALIDA, id), e);
        }
    }

    /**
     * @brief Inserisce una riga in `prenotazione` per ogni elemento e, se serve, la riga di `serie`.
     *
     * La riga di `serie` è inserita prima delle occorrenze e solo se non è
     * già salvata.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoPrenotazioni#inserisci(List).
     *
     * @param[in] prenotazioni Prenotazioni da salvare tutte insieme.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6).
     * @see DepositoPrenotazioni#inserisci(List<Prenotazione>)
     * @see Database#inTransazione
     */
    @Override
    public void inserisci(List<Prenotazione> prenotazioni) throws PersistenzaException {
        database.inTransazione(connessione -> {
            Set<UUID> serieGiaInserite = new HashSet<>();
            try (PreparedStatement comandoSerie = connessione.prepareStatement(SQL_INSERISCI_SERIE);
                    PreparedStatement comando =
                            connessione.prepareStatement(SQL_INSERISCI_PRENOTAZIONE)) {
                for (Prenotazione prenotazione : prenotazioni) {
                    Optional<Serie> serie = prenotazione.getSerie();
                    if (serie.isPresent() && serieGiaInserite.add(serie.get().getId())) {
                        comandoSerie.setObject(1, serie.get().getId());
                        comandoSerie.setObject(2, serie.get().getDataTermine());
                        comandoSerie.executeUpdate();
                    }
                    impostaDati(comando, prenotazione);
                    comando.setObject(PARAMETRO_ID, prenotazione.getId());
                    if (serie.isPresent()) {
                        comando.setObject(PARAMETRO_SERIE, serie.get().getId());
                    } else {
                        comando.setNull(PARAMETRO_SERIE, Types.OTHER);
                    }
                    comando.addBatch();
                }
                comando.executeBatch();
            }
            return null;
        });
    }

    /**
     * @brief Imposta i primi sette parametri comuni a inserimento e aggiornamento.
     *
     * @param[in,out] comando Istruzione SQL_INSERISCI_PRENOTAZIONE o SQL_AGGIORNA_PRENOTAZIONE.
     * @param[in] prenotazione Prenotazione da cui leggere i dati.
     * @throws SQLException se un parametro non si può impostare.
     */
    private static void impostaDati(PreparedStatement comando, Prenotazione prenotazione)
            throws SQLException {
        Intervallo intervallo = prenotazione.getIntervallo();
        comando.setString(1, prenotazione.getAula().getCodice());
        comando.setString(2, prenotazione.getDocente().getEmail());
        comando.setString(3, prenotazione.getTipo().name());
        comando.setString(4, prenotazione.getDenominazione());
        comando.setObject(5, intervallo.getData());
        comando.setObject(6, intervallo.getOraInizio());
        comando.setObject(7, intervallo.getOraFine());
    }

    /**
     * @brief Aggiorna la riga di `prenotazione` con lo stesso identificativo, senza toccare `serie_id`.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoPrenotazioni#aggiorna(Prenotazione).
     *
     * @param[in] prenotazione Prenotazione con i dati da salvare.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6), anche quando nessuna
     *         prenotazione salvata ha l'identificativo di `prenotazione`.
     * @see DepositoPrenotazioni#aggiorna(Prenotazione)
     * @see Database#inTransazione
     */
    @Override
    public void aggiorna(Prenotazione prenotazione) throws PersistenzaException {
        database.inTransazione(connessione -> {
            try (PreparedStatement comando =
                    connessione.prepareStatement(SQL_AGGIORNA_PRENOTAZIONE)) {
                impostaDati(comando, prenotazione);
                comando.setObject(PARAMETRO_ID, prenotazione.getId());
                if (comando.executeUpdate() == 0) {
                    throw new PersistenzaException(
                            String.format(MESSAGGIO_PRENOTAZIONE_ASSENTE, prenotazione.getId()));
                }
            }
            return null;
        });
    }

    /**
     * @brief Cancella le righe di `prenotazione` e le righe di `serie` rimaste senza occorrenze.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoPrenotazioni#elimina(List).
     *
     * @param[in] prenotazioni Prenotazioni da eliminare tutte insieme.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6), anche quando una delle
     *         prenotazioni non è salvata.
     * @see DepositoPrenotazioni#elimina(List<Prenotazione>)
     * @see Database#inTransazione
     */
    @Override
    public void elimina(List<Prenotazione> prenotazioni) throws PersistenzaException {
        database.inTransazione(connessione -> {
            try (PreparedStatement comando =
                    connessione.prepareStatement(SQL_ELIMINA_PRENOTAZIONE)) {
                for (Prenotazione prenotazione : prenotazioni) {
                    comando.setObject(1, prenotazione.getId());
                    comando.addBatch();
                }
                int[] righeCancellate = comando.executeBatch();
                for (int i = 0; i < righeCancellate.length; i++) {
                    if (righeCancellate[i] == 0) {
                        throw new PersistenzaException(String.format(
                                MESSAGGIO_PRENOTAZIONE_ASSENTE, prenotazioni.get(i).getId()));
                    }
                }
            }
            try (PreparedStatement comando =
                    connessione.prepareStatement(SQL_ELIMINA_SERIE_SENZA_OCCORRENZE)) {
                comando.executeUpdate();
            }
            return null;
        });
    }
}
