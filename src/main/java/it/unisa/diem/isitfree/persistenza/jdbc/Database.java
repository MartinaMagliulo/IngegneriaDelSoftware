/**
 * @file Database.java
 * @brief Definisce la classe Database.
 * @author Federica Salerno
 * @date 10 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.persistenza.jdbc;

import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Accesso al database PostgreSQL: connessione e transazioni (IS1).
 *
 * Raccoglie in un punto solo ciò che altrimenti sarebbe ripetuto in ogni
 * metodo dei depositi JDBC: aprire la connessione, eseguire, confermare o
 * annullare, chiudere, tradurre gli errori. Per ogni operazione apre una
 * nuova connessione: con un solo utente che compie un'operazione alla volta
 * non serve un insieme di connessioni condivise.
 *
 * Riceve i parametri di connessione nel costruttore e non sa da dove
 * provengono (NF10).
 *
 * Schema creato da preparaSchema(), con lo script `schema.sql` che si trova
 * tra le risorse di questo package:
 * - `aula(codice PK, nome, edificio, piano, capienza > 0)`
 * - `aula_dotazione(aula_codice PK/FK, dotazione PK)`
 * - `docente(email PK, nome, cognome)`
 * - `serie(id PK, data_termine)`
 * - `prenotazione(id PK, aula_codice FK, docente_email FK, tipo,
 *   denominazione, data, ora_inizio, ora_fine > ora_inizio, serie_id FK
 *   facoltativa)`
 *
 * Codice dell'aula ed e-mail del docente sono univoci senza distinguere
 * maiuscole e minuscole. Le chiavi esterne della prenotazione impediscono di
 * eliminare un'aula o un docente con prenotazioni (NF7).
 *
 * @see OperazioneSql
 * @see DepositoAuleJdbc
 * @see DepositoDocentiJdbc
 * @see DepositoPrenotazioniJdbc
 * @see PersistenzaException
 */
public class Database {

    /** @brief Posizione dello script di creazione delle tabelle tra le risorse del programma. */
    private static final String RISORSA_SCHEMA =
            "/it/unisa/diem/isitfree/persistenza/jdbc/schema.sql";
    /** @brief Carattere che chiude ogni istruzione dello script. */
    private static final String FINE_ISTRUZIONE = ";";
    /** @brief Inizio di una riga di commento dello script. */
    private static final String INIZIO_COMMENTO = "--";
    /** @brief Classe di codici SQLSTATE che indica un problema di connessione. */
    private static final String CLASSE_ERRORE_CONNESSIONE = "08";

    /** @brief Messaggio per un database non raggiungibile o credenziali errate (FI5.5, FI5.7). */
    private static final String MESSAGGIO_CONNESSIONE_NON_RIUSCITA =
            "Impossibile collegarsi al database. Verificare che il server PostgreSQL sia "
            + "attivo e che indirizzo, utente e password nel file di configurazione siano corretti.";
    /** @brief Messaggio per un'operazione rifiutata dal database (FI5.6, FI5.8). */
    private static final String MESSAGGIO_OPERAZIONE_NON_RIUSCITA =
            "Salvataggio non riuscito: il database ha rifiutato l'operazione e nessuna "
            + "modifica è stata salvata.";
    /** @brief Messaggio per uno script di creazione delle tabelle assente o illeggibile. */
    private static final String MESSAGGIO_SCHEMA_NON_LEGGIBILE =
            "Impossibile leggere lo script di creazione delle tabelle del database.";

    private final String url;
    private final String utente;
    private final String password;

    /**
     * @brief Crea l'oggetto di accesso al database, senza ancora collegarsi.
     *
     * @pre `url != null && utente != null && password != null`
     * @post Nessuna connessione è stata aperta.
     *
     * @param[in] url Indirizzo JDBC del database
     *                (es. `jdbc:postgresql://host:5432/nome`).
     * @param[in] utente Nome utente del database.
     * @param[in] password Password dell'utente.
     * @see #preparaSchema()
     */
    public Database(String url, String utente, String password) {
        this.url = url;
        this.utente = utente;
        this.password = password;
    }

    /**
     * @brief Crea le tabelle del database, se non esistono già.
     *
     * Va chiamato all'avvio, prima di leggere l'archivio: con un database
     * nuovo l'applicazione parte così con un archivio vuoto (FI5.4). Esegue
     * in un'unica transazione le istruzioni dello script `schema.sql`.
     *
     * @post Tutte le tabelle dello schema esistono; i dati già presenti non
     *       sono modificati.
     *
     * @throws PersistenzaException se il database non è raggiungibile (rete
     *         assente, server non attivo, credenziali errate) o la creazione
     *         non riesce (FI5.5).
     * @see #inTransazione
     */
    public void preparaSchema() throws PersistenzaException {
        final List<String> istruzioni = leggiSchema();
        inTransazione(connessione -> {
            try (Statement comando = connessione.createStatement()) {
                for (String istruzione : istruzioni) {
                    comando.execute(istruzione);
                }
            }
            return null;
        });
    }

    /**
     * @brief Legge lo script `schema.sql` e lo divide in istruzioni.
     *
     * Le righe vuote e quelle di commento (che iniziano con `--`) sono
     * ignorate; le istruzioni sono separate dal punto e virgola.
     *
     * @return Le istruzioni dello script, nell'ordine in cui compaiono.
     * @throws PersistenzaException se lo script non si trova o non si legge.
     */
    private static List<String> leggiSchema() throws PersistenzaException {
        InputStream flusso = Database.class.getResourceAsStream(RISORSA_SCHEMA);
        if (flusso == null) {
            throw new PersistenzaException(MESSAGGIO_SCHEMA_NON_LEGGIBILE);
        }
        StringBuilder testo = new StringBuilder();
        try (BufferedReader lettore = new BufferedReader(
                new InputStreamReader(flusso, StandardCharsets.UTF_8))) {
            String riga;
            while ((riga = lettore.readLine()) != null) {
                String pulita = riga.trim();
                if (!pulita.isEmpty() && !pulita.startsWith(INIZIO_COMMENTO)) {
                    testo.append(pulita).append('\n');
                }
            }
        } catch (IOException e) {
            throw new PersistenzaException(MESSAGGIO_SCHEMA_NON_LEGGIBILE, e);
        }
        List<String> istruzioni = new ArrayList<>();
        for (String parte : testo.toString().split(FINE_ISTRUZIONE)) {
            String istruzione = parte.trim();
            if (!istruzione.isEmpty()) {
                istruzioni.add(istruzione);
            }
        }
        return istruzioni;
    }

    /**
     * @brief Esegue un'operazione in una transazione (NF9).
     *
     * Apre una connessione, esegue l'operazione e conferma la transazione. Se
     * l'operazione solleva un'eccezione la transazione è annullata. In ogni
     * caso la connessione viene chiusa.
     *
     * Una PersistenzaException o una `RuntimeException` sollevata
     * dall'operazione arriva al chiamante così com'è, dopo l'annullamento.
     *
     * Il metodo è `final`: la gestione della transazione resta scritta in
     * questo punto solo e non può essere ridefinita.
     *
     * @pre `operazione != null`
     * @post Se il metodo termina normalmente, tutte le modifiche fatte
     *       dall'operazione sono salvate.
     * @post Se il metodo solleva un'eccezione, nessuna modifica fatta
     *       dall'operazione è salvata.
     * @post La connessione usata è chiusa.
     *
     * @tparam T Tipo del risultato dell'operazione.
     * @param[in] operazione Istruzioni SQL da eseguire.
     * @return Il risultato restituito dall'operazione.
     * @throws PersistenzaException se il database non è raggiungibile oppure
     *         l'operazione non riesce; una `SQLException` è tradotta in
     *         PersistenzaException e conservata come causa.
     * @see OperazioneSql#esegui(Connection)
     * @see PersistenzaException
     */
    public final <T> T inTransazione(OperazioneSql<T> operazione) throws PersistenzaException {
        Connection connessione = apriConnessione();
        try {
            T risultato = operazione.esegui(connessione);
            connessione.commit();
            return risultato;
        } catch (SQLException e) {
            annulla(connessione, e);
            throw new PersistenzaException(messaggioPer(e), e);
        } catch (PersistenzaException | RuntimeException | Error e) {
            annulla(connessione, e);
            throw e;
        } finally {
            chiudi(connessione);
        }
    }

    /**
     * @brief Apre una connessione con una transazione in corso.
     *
     * @return Una connessione aperta, con la conferma automatica disattivata.
     * @throws PersistenzaException se il database non è raggiungibile o le
     *         credenziali sono errate.
     */
    private Connection apriConnessione() throws PersistenzaException {
        Connection connessione;
        try {
            connessione = DriverManager.getConnection(url, utente, password);
        } catch (SQLException e) {
            throw new PersistenzaException(MESSAGGIO_CONNESSIONE_NON_RIUSCITA, e);
        }
        try {
            connessione.setAutoCommit(false);
        } catch (SQLException e) {
            chiudi(connessione);
            throw new PersistenzaException(MESSAGGIO_CONNESSIONE_NON_RIUSCITA, e);
        }
        return connessione;
    }

    /**
     * @brief Annulla la transazione dopo un errore.
     *
     * Se anche l'annullamento non riesce, il suo errore è aggiunto all'errore
     * originale: il database annulla comunque la transazione non confermata
     * quando la connessione si chiude.
     *
     * @param[in] connessione Connessione con la transazione da annullare.
     * @param[in,out] causa Errore che ha provocato l'annullamento.
     */
    private static void annulla(Connection connessione, Throwable causa) {
        try {
            connessione.rollback();
        } catch (SQLException e) {
            causa.addSuppressed(e);
        }
    }

    /**
     * @brief Chiude la connessione ignorando un eventuale errore.
     *
     * A questo punto la transazione è già stata confermata o annullata: un
     * errore di chiusura non cambia i dati salvati.
     *
     * @param[in] connessione Connessione da chiudere.
     */
    private static void chiudi(Connection connessione) {
        try {
            connessione.close();
        } catch (SQLException e) {
            // Nessun effetto sui dati: la transazione è già conclusa.
        }
    }

    /**
     * @brief Sceglie il messaggio per l'Operatore in base all'errore SQL.
     *
     * @param[in] errore Errore sollevato durante l'operazione o la conferma.
     * @return Il messaggio di connessione non riuscita se l'errore riguarda
     *         la connessione (SQLSTATE di classe `08`), altrimenti quello di
     *         salvataggio non riuscito.
     */
    private static String messaggioPer(SQLException errore) {
        String stato = errore.getSQLState();
        if (stato != null && stato.startsWith(CLASSE_ERRORE_CONNESSIONE)) {
            return MESSAGGIO_CONNESSIONE_NON_RIUSCITA;
        }
        return MESSAGGIO_OPERAZIONE_NON_RIUSCITA;
    }
}
