/**
 * @file DepositoAuleJdbc.java
 * @brief Definisce la classe DepositoAuleJdbc.
 * @author Federica Salerno
 * @date 14 dicembre 2026
 * @version 1.2
 */
package it.unisa.diem.isitfree.persistenza.jdbc;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.PeriodoIndisponibilita;
import it.unisa.diem.isitfree.persistenza.DepositoAule;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * @brief Realizzazione di DepositoAule su database PostgreSQL tramite JDBC.
 *
 * Usa le tabelle `aula` e `aula_dotazione`. Contiene solo le istruzioni SQL:
 * connessione e transazioni sono affidate a Database. Ogni metodo esegue le
 * proprie istruzioni in un'unica transazione, quindi un'aula e le sue
 * dotazioni sono salvate insieme oppure per nulla (NF9).
 *
 * Le dotazioni sono salvate con il nome del valore dell'enumerazione
 * (es. `PROIETTORE`). L'aula da aggiornare o eliminare è cercata per codice
 * senza distinguere maiuscole e minuscole, come fa Aula#haCodice(String).
 *
 * Il contratto di ogni metodo è quello di DepositoAule.
 *
 * @see DepositoAule
 * @see Database
 */
public class DepositoAuleJdbc implements DepositoAule {

    /** @brief Lettura di tutte le aule. */
    private static final String SQL_LEGGI_AULE =
            "SELECT codice, nome, edificio, piano, capienza, indisponibile_dal, indisponibile_al "
            + "FROM aula";
    /** @brief Lettura di tutte le dotazioni delle aule. */
    private static final String SQL_LEGGI_DOTAZIONI =
            "SELECT aula_codice, dotazione FROM aula_dotazione";
    /** @brief Inserimento di un'aula. */
    private static final String SQL_INSERISCI_AULA =
            "INSERT INTO aula (codice, nome, edificio, piano, capienza, indisponibile_dal, "
            + "indisponibile_al) VALUES (?, ?, ?, ?, ?, ?, ?)";
    /** @brief Inserimento di una dotazione di un'aula. */
    private static final String SQL_INSERISCI_DOTAZIONE =
            "INSERT INTO aula_dotazione (aula_codice, dotazione) VALUES (?, ?)";
    /** @brief Aggiornamento di un'aula; restituisce il codice come è salvato. */
    private static final String SQL_AGGIORNA_AULA =
            "UPDATE aula SET nome = ?, edificio = ?, piano = ?, capienza = ?, "
            + "indisponibile_dal = ?, indisponibile_al = ? "
            + "WHERE lower(codice) = lower(?) RETURNING codice";
    /** @brief Cancellazione delle dotazioni di un'aula. */
    private static final String SQL_ELIMINA_DOTAZIONI =
            "DELETE FROM aula_dotazione WHERE aula_codice = ?";
    /** @brief Cancellazione di un'aula; le dotazioni sono cancellate a cascata. */
    private static final String SQL_ELIMINA_AULA =
            "DELETE FROM aula WHERE lower(codice) = lower(?)";

    /** @brief Messaggio per un'aula salvata con dati non validi; `%s` è il codice. */
    private static final String MESSAGGIO_AULA_NON_VALIDA =
            "Il database contiene dati non validi per l'aula %s.";
    /** @brief Messaggio per un'aula da modificare o eliminare che non è salvata; `%s` è il codice. */
    private static final String MESSAGGIO_AULA_ASSENTE =
            "Salvataggio non riuscito: l'aula %s non è presente nel database.";

    private final Database database;

    /**
     * @brief Crea il deposito.
     *
     * @pre `database != null`
     *
     * @param[in] database Accesso al database da usare per tutte le operazioni.
     * @see Database
     */
    public DepositoAuleJdbc(Database database) {
        this.database = database;
    }

    /**
     * @brief Legge tutte le righe di `aula` con le relative righe di `aula_dotazione`.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoAule#caricaTutte().
     *
     * @return Le aule lette dal database, ciascuna con le proprie dotazioni.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6).
     * @see DepositoAule#caricaTutte()
     * @see Database#inTransazione
     */
    @Override
    public List<Aula> caricaTutte() throws PersistenzaException {
        return database.inTransazione(connessione -> {
            Map<String, Set<Dotazione>> dotazioni = leggiDotazioni(connessione);
            List<Aula> aule = new ArrayList<>();
            try (PreparedStatement comando = connessione.prepareStatement(SQL_LEGGI_AULE);
                    ResultSet righe = comando.executeQuery()) {
                while (righe.next()) {
                    String codice = righe.getString("codice");
                    Set<Dotazione> dotazioniAula = dotazioni.get(codice);
                    if (dotazioniAula == null) {
                        dotazioniAula = EnumSet.noneOf(Dotazione.class);
                    }
                    aule.add(creaAula(codice, righe.getString("nome"),
                            righe.getString("edificio"), righe.getInt("piano"),
                            righe.getInt("capienza"), dotazioniAula,
                            righe.getObject("indisponibile_dal", LocalDate.class),
                            righe.getObject("indisponibile_al", LocalDate.class)));
                }
            }
            return aule;
        });
    }

    /**
     * @brief Legge tutte le righe di `aula_dotazione`, raggruppate per codice dell'aula.
     *
     * @param[in] connessione Connessione con la transazione in corso.
     * @return Per ogni codice d'aula che ha dotazioni, l'insieme delle sue dotazioni.
     * @throws SQLException se la lettura non riesce.
     * @throws PersistenzaException se una riga contiene il nome di una
     *         dotazione che non esiste.
     */
    private static Map<String, Set<Dotazione>> leggiDotazioni(Connection connessione)
            throws SQLException, PersistenzaException {
        Map<String, Set<Dotazione>> dotazioni = new HashMap<>();
        try (PreparedStatement comando = connessione.prepareStatement(SQL_LEGGI_DOTAZIONI);
                ResultSet righe = comando.executeQuery()) {
            while (righe.next()) {
                String codice = righe.getString("aula_codice");
                Set<Dotazione> dotazioniAula = dotazioni.get(codice);
                if (dotazioniAula == null) {
                    dotazioniAula = EnumSet.noneOf(Dotazione.class);
                    dotazioni.put(codice, dotazioniAula);
                }
                try {
                    dotazioniAula.add(Dotazione.valueOf(righe.getString("dotazione")));
                } catch (IllegalArgumentException e) {
                    throw new PersistenzaException(
                            String.format(MESSAGGIO_AULA_NON_VALIDA, codice), e);
                }
            }
        }
        return dotazioni;
    }

    /**
     * @brief Crea un'aula con i dati letti, traducendo l'errore di validazione.
     *
     * @param[in] codice Codice letto.
     * @param[in] nome Nome letto.
     * @param[in] edificio Edificio letto.
     * @param[in] piano Piano letto.
     * @param[in] capienza Capienza letta.
     * @param[in] dotazioni Dotazioni lette.
     * @return L'aula con i dati letti.
     * @throws PersistenzaException se i dati non rispettano le regole di Aula.
     */
    private static Aula creaAula(String codice, String nome, String edificio, int piano,
            int capienza, Set<Dotazione> dotazioni, LocalDate indisponibileDal,
            LocalDate indisponibileAl) throws PersistenzaException {
        try {
            PeriodoIndisponibilita periodo = null;
            if (indisponibileDal != null || indisponibileAl != null) {
                periodo = new PeriodoIndisponibilita(indisponibileDal, indisponibileAl);
            }
            return new Aula(codice, nome, edificio, piano, capienza, dotazioni, periodo);
        } catch (DatiNonValidiException e) {
            throw new PersistenzaException(String.format(MESSAGGIO_AULA_NON_VALIDA, codice), e);
        }
    }

    /**
     * @brief Inserisce una riga in `aula` e una riga in `aula_dotazione` per ogni dotazione.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoAule#inserisci(Aula).
     *
     * @param[in] aula Aula da salvare.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6).
     * @see DepositoAule#inserisci(Aula)
     * @see Database#inTransazione
     */
    @Override
    public void inserisci(Aula aula) throws PersistenzaException {
        database.inTransazione(connessione -> {
            try (PreparedStatement comando = connessione.prepareStatement(SQL_INSERISCI_AULA)) {
                comando.setString(1, aula.getCodice());
                comando.setString(2, aula.getNome());
                comando.setString(3, aula.getEdificio());
                comando.setInt(4, aula.getPiano());
                comando.setInt(5, aula.getCapienza());
                impostaIndisponibilita(comando, 6, 7, aula.getIndisponibilita());
                comando.executeUpdate();
            }
            inserisciDotazioni(connessione, aula.getCodice(), aula.getDotazioni());
            return null;
        });
    }

    /**
     * @brief Aggiorna la riga di `aula` e sostituisce le righe di `aula_dotazione`.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoAule#aggiorna(Aula).
     *
     * @param[in] aula Aula con i dati da salvare.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6), anche quando nessuna
     *         aula salvata ha il codice di `aula`.
     * @see DepositoAule#aggiorna(Aula)
     * @see Database#inTransazione
     */
    @Override
    public void aggiorna(Aula aula) throws PersistenzaException {
        database.inTransazione(connessione -> {
            String codiceSalvato;
            try (PreparedStatement comando = connessione.prepareStatement(SQL_AGGIORNA_AULA)) {
                comando.setString(1, aula.getNome());
                comando.setString(2, aula.getEdificio());
                comando.setInt(3, aula.getPiano());
                comando.setInt(4, aula.getCapienza());
                impostaIndisponibilita(comando, 5, 6, aula.getIndisponibilita());
                comando.setString(7, aula.getCodice());
                try (ResultSet righe = comando.executeQuery()) {
                    if (!righe.next()) {
                        throw new PersistenzaException(
                                String.format(MESSAGGIO_AULA_ASSENTE, aula.getCodice()));
                    }
                    codiceSalvato = righe.getString("codice");
                }
            }
            try (PreparedStatement comando = connessione.prepareStatement(SQL_ELIMINA_DOTAZIONI)) {
                comando.setString(1, codiceSalvato);
                comando.executeUpdate();
            }
            inserisciDotazioni(connessione, codiceSalvato, aula.getDotazioni());
            return null;
        });
    }

    /**
     * @brief Imposta le colonne `indisponibile_dal` e `indisponibile_al` in un comando SQL.
     *
     * @param[in,out] comando Istruzione preparata.
     * @param[in] indiceDal Indice del parametro `indisponibile_dal`.
     * @param[in] indiceAl Indice del parametro `indisponibile_al`.
     * @param[in] indisponibilita Eventuale periodo di indisponibilità.
     * @throws SQLException se un parametro non si può impostare.
     */
    private static void impostaIndisponibilita(PreparedStatement comando, int indiceDal,
            int indiceAl, Optional<PeriodoIndisponibilita> indisponibilita) throws SQLException {
        if (indisponibilita.isPresent()) {
            comando.setObject(indiceDal, indisponibilita.get().getDataInizio());
            comando.setObject(indiceAl, indisponibilita.get().getDataFine());
        } else {
            comando.setNull(indiceDal, Types.DATE);
            comando.setNull(indiceAl, Types.DATE);
        }
    }

    /**
     * @brief Inserisce in `aula_dotazione` una riga per ogni dotazione indicata.
     *
     * @param[in] connessione Connessione con la transazione in corso.
     * @param[in] codice Codice dell'aula, come è salvato in `aula`.
     * @param[in] dotazioni Dotazioni da salvare; può essere vuoto.
     * @throws SQLException se un inserimento non riesce.
     */
    private static void inserisciDotazioni(Connection connessione, String codice,
            Set<Dotazione> dotazioni) throws SQLException {
        if (dotazioni.isEmpty()) {
            return;
        }
        try (PreparedStatement comando = connessione.prepareStatement(SQL_INSERISCI_DOTAZIONE)) {
            for (Dotazione dotazione : dotazioni) {
                comando.setString(1, codice);
                comando.setString(2, dotazione.name());
                comando.addBatch();
            }
            comando.executeBatch();
        }
    }

    /**
     * @brief Cancella la riga di `aula`; le righe di `aula_dotazione` sono cancellate a cascata.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoAule#elimina(Aula).
     *
     * @param[in] aula Aula da eliminare.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6), anche quando l'aula ha
     *         prenotazioni salvate o non è salvata.
     * @see DepositoAule#elimina(Aula)
     * @see Database#inTransazione
     */
    @Override
    public void elimina(Aula aula) throws PersistenzaException {
        database.inTransazione(connessione -> {
            try (PreparedStatement comando = connessione.prepareStatement(SQL_ELIMINA_AULA)) {
                comando.setString(1, aula.getCodice());
                if (comando.executeUpdate() == 0) {
                    throw new PersistenzaException(
                            String.format(MESSAGGIO_AULA_ASSENTE, aula.getCodice()));
                }
            }
            return null;
        });
    }
}
