/**
 * @file DatabaseTest.java
 * @brief Test di unità della classe Database.
 * @author Federica Salerno
 * @date 10 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.persistenza.jdbc;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @brief Verifica connessione, transazioni e creazione dello schema.
 *
 * I test sul database non raggiungibile girano sempre: usano un indirizzo
 * su una porta chiusa del computer locale. Gli altri usano il database di
 * prova (DatabaseDiProva) e sono saltati se non è disponibile.
 *
 * Casi di test: UTC18.1–UTC18.12 (modello della lezione 18).
 */
public class DatabaseTest {

    /** @brief Indirizzo di una porta locale su cui non risponde alcun server. */
    private static final String URL_PORTA_CHIUSA = "jdbc:postgresql://localhost:1/isitfree";
    /** @brief Indirizzo che non è un indirizzo JDBC. */
    private static final String URL_NON_VALIDO = "indirizzo-non-valido";
    /** @brief Inizio del messaggio di Database per una connessione non riuscita. */
    private static final String INIZIO_MESSAGGIO_CONNESSIONE = "Impossibile collegarsi al database";
    /** @brief Inizio del messaggio di Database per un'operazione non riuscita. */
    private static final String INIZIO_MESSAGGIO_OPERAZIONE = "Salvataggio non riuscito";
    /** @brief Inserimento di un docente valido. */
    private static final String SQL_INSERISCI_DOCENTE =
            "INSERT INTO docente (email, nome, cognome) VALUES ('mario.rossi@unisa.it', 'Mario', 'Rossi')";
    /** @brief Inserimento di un'aula con capienza zero, rifiutato dal vincolo dello schema. */
    private static final String SQL_INSERISCI_AULA_NON_VALIDA =
            "INSERT INTO aula (codice, nome, edificio, piano, capienza) VALUES ('E1-001', 'Aula 1', 'E1', 0, 0)";
    /** @brief Conteggio delle tabelle dello schema presenti nel database. */
    private static final String SQL_CONTA_TABELLE =
            "SELECT count(*) FROM information_schema.tables WHERE table_schema = current_schema() "
            + "AND table_name IN ('aula', 'aula_dotazione', 'docente', 'serie', 'prenotazione')";

    private Database databaseNonRaggiungibile;
    private AtomicBoolean operazioneEseguita;

    /**
     * @brief Prepara un database non raggiungibile e l'indicatore di esecuzione dell'operazione.
     */
    @BeforeEach
    public void setUp() {
        databaseNonRaggiungibile = new Database(URL_PORTA_CHIUSA, "isitfree", "password");
        operazioneEseguita = new AtomicBoolean(false);
    }

    /**
     * @brief UTC18.1 Test Database – Il costruttore non si collega.
     *
     * @par Test items
     * class Database: costruttore
     * @par Input
     * indirizzo di una porta chiusa.
     * @par Oracle
     * l'oggetto è creato senza eccezioni.
     */
    @Test
    public void testCostruttoreNonSiCollega() {
        Database database = new Database(URL_PORTA_CHIUSA, "utente", "password");

        assertNotNull(database);
    }

    /**
     * @brief UTC18.2 Test Database – Transazione con il server non raggiungibile.
     *
     * @par Test items
     * class Database: inTransazione; class PersistenzaException: getMessage, getCause
     * @par Input
     * indirizzo di una porta chiusa.
     * @par Oracle
     * PersistenzaException con il messaggio di connessione non riuscita e una SQLException come
     * causa; l'operazione non è eseguita.
     */
    @Test
    public void testInTransazioneServerNonRaggiungibile() {
        PersistenzaException eccezione = assertThrows(PersistenzaException.class,
                () -> databaseNonRaggiungibile.inTransazione(connessione -> {
                    operazioneEseguita.set(true);
                    return null;
                }));

        assertTrue(eccezione.getMessage().startsWith(INIZIO_MESSAGGIO_CONNESSIONE));
        assertTrue(eccezione.getCause() instanceof SQLException);
        assertFalse(operazioneEseguita.get());
    }

    /**
     * @brief UTC18.3 Test Database – Transazione con un indirizzo che non è un indirizzo JDBC.
     *
     * @par Test items
     * class Database: costruttore, inTransazione; class PersistenzaException: getMessage
     * @par Input
     * `indirizzo-non-valido`.
     * @par Oracle
     * PersistenzaException con il messaggio di connessione non riuscita; l'operazione non è
     * eseguita.
     */
    @Test
    public void testInTransazioneUrlNonValido() {
        Database database = new Database(URL_NON_VALIDO, "isitfree", "password");

        PersistenzaException eccezione = assertThrows(PersistenzaException.class,
                () -> database.inTransazione(connessione -> {
                    operazioneEseguita.set(true);
                    return null;
                }));

        assertTrue(eccezione.getMessage().startsWith(INIZIO_MESSAGGIO_CONNESSIONE));
        assertFalse(operazioneEseguita.get());
    }

    /**
     * @brief UTC18.4 Test Database – Creazione dello schema con il server non raggiungibile.
     *
     * @par Test items
     * class Database: preparaSchema; class PersistenzaException: getMessage
     * @par Input
     * indirizzo di una porta chiusa.
     * @par Oracle
     * PersistenzaException con il messaggio di connessione non riuscita.
     */
    @Test
    public void testPreparaSchemaServerNonRaggiungibile() {
        PersistenzaException eccezione = assertThrows(PersistenzaException.class,
                () -> databaseNonRaggiungibile.preparaSchema());

        assertTrue(eccezione.getMessage().startsWith(INIZIO_MESSAGGIO_CONNESSIONE));
    }

    /**
     * @brief UTC18.5 Test Database – Credenziali errate (richiede il database di prova).
     *
     * @par Test items
     * class Database: inTransazione; class PersistenzaException: getMessage, getCause
     * @par Input
     * indirizzo e utente giusti, password sbagliata.
     * @par Oracle
     * PersistenzaException con il messaggio di connessione non riuscita e una SQLException come
     * causa.
     */
    @Test
    public void testInTransazioneCredenzialiErrate() {
        Database database = DatabaseDiProva.conPasswordErrata();

        PersistenzaException eccezione = assertThrows(PersistenzaException.class,
                () -> database.inTransazione(connessione -> {
                    operazioneEseguita.set(true);
                    return null;
                }));

        assertTrue(eccezione.getMessage().startsWith(INIZIO_MESSAGGIO_CONNESSIONE));
        assertTrue(eccezione.getCause() instanceof SQLException);
        assertFalse(operazioneEseguita.get());
    }

    /**
     * @brief UTC18.6 Test Database – Transazione confermata (richiede il database di prova).
     *
     * @par Test items
     * class Database: inTransazione
     * @par Input
     * operazione che inserisce un docente e restituisce un testo.
     * @par Oracle
     * inTransazione restituisce il testo e, in una transazione successiva, la tabella `docente`
     * ha una riga.
     */
    @Test
    public void testInTransazioneConferma() throws PersistenzaException {
        Database database = DatabaseDiProva.prepara();

        String risultato = database.inTransazione(connessione -> {
            try (Statement comando = connessione.createStatement()) {
                comando.executeUpdate(SQL_INSERISCI_DOCENTE);
            }
            return "inserito";
        });

        assertEquals("inserito", risultato);
        assertEquals(1, DatabaseDiProva.conta(database, "docente"));
    }

    /**
     * @brief UTC18.7 Test Database – Annullamento su PersistenzaException dell'operazione
     *        (richiede il database di prova).
     *
     * @par Test items
     * class Database: inTransazione; class PersistenzaException: costruttore
     * @par Input
     * operazione che inserisce un docente e poi solleva una PersistenzaException.
     * @par Oracle
     * arriva la stessa eccezione e la tabella `docente` è vuota.
     */
    @Test
    public void testInTransazioneAnnullaSuPersistenzaException() throws PersistenzaException {
        Database database = DatabaseDiProva.prepara();
        PersistenzaException sollevata = new PersistenzaException("dati non validi");

        PersistenzaException ricevuta = assertThrows(PersistenzaException.class,
                () -> database.inTransazione(connessione -> {
                    try (Statement comando = connessione.createStatement()) {
                        comando.executeUpdate(SQL_INSERISCI_DOCENTE);
                    }
                    throw sollevata;
                }));

        assertSame(sollevata, ricevuta);
        assertEquals(0, DatabaseDiProva.conta(database, "docente"));
    }

    /**
     * @brief UTC18.8 Test Database – Annullamento su RuntimeException dell'operazione (richiede
     *        il database di prova).
     *
     * @par Test items
     * class Database: inTransazione
     * @par Input
     * operazione che inserisce un docente e poi solleva una IllegalStateException.
     * @par Oracle
     * arriva la stessa eccezione e la tabella `docente` è vuota.
     */
    @Test
    public void testInTransazioneAnnullaSuRuntimeException() throws PersistenzaException {
        Database database = DatabaseDiProva.prepara();
        IllegalStateException sollevata = new IllegalStateException("errore di programmazione");

        IllegalStateException ricevuta = assertThrows(IllegalStateException.class,
                () -> database.inTransazione(connessione -> {
                    try (Statement comando = connessione.createStatement()) {
                        comando.executeUpdate(SQL_INSERISCI_DOCENTE);
                    }
                    throw sollevata;
                }));

        assertSame(sollevata, ricevuta);
        assertEquals(0, DatabaseDiProva.conta(database, "docente"));
    }

    /**
     * @brief UTC18.9 Test Database – Traduzione di una SQLException e annullamento (richiede il
     *        database di prova).
     *
     * @par Test items
     * class Database: inTransazione; class PersistenzaException: getMessage, getCause
     * @par Input
     * operazione che inserisce un docente e poi un'aula con capienza zero, rifiutata dal
     * database.
     * @par Oracle
     * PersistenzaException con il messaggio di salvataggio non riuscito e una SQLException come
     * causa; la tabella `docente` è vuota.
     */
    @Test
    public void testInTransazioneTraduceSqlException() throws PersistenzaException {
        Database database = DatabaseDiProva.prepara();

        PersistenzaException eccezione = assertThrows(PersistenzaException.class,
                () -> database.inTransazione(connessione -> {
                    try (Statement comando = connessione.createStatement()) {
                        comando.executeUpdate(SQL_INSERISCI_DOCENTE);
                        comando.executeUpdate(SQL_INSERISCI_AULA_NON_VALIDA);
                    }
                    return null;
                }));

        assertTrue(eccezione.getMessage().startsWith(INIZIO_MESSAGGIO_OPERAZIONE));
        assertTrue(eccezione.getCause() instanceof SQLException);
        assertEquals(0, DatabaseDiProva.conta(database, "docente"));
    }

    /**
     * @brief UTC18.10 Test Database – Connessione senza conferma automatica e chiusa alla fine
     *        (richiede il database di prova).
     *
     * @par Test items
     * class Database: inTransazione
     * @par Input
     * operazione che memorizza la connessione ricevuta, prima con esito normale e poi
     * sollevando un'eccezione.
     * @par Oracle
     * durante l'operazione la conferma automatica è disattivata; dopo inTransazione la
     * connessione è chiusa in entrambi i casi.
     */
    @Test
    public void testInTransazioneChiudeLaConnessione() throws Exception {
        Database database = DatabaseDiProva.prepara();
        AtomicReference<Connection> usata = new AtomicReference<>();

        boolean confermaAutomatica = database.inTransazione(connessione -> {
            usata.set(connessione);
            return connessione.getAutoCommit();
        });

        assertFalse(confermaAutomatica);
        assertTrue(usata.get().isClosed());

        assertThrows(IllegalStateException.class, () -> database.inTransazione(connessione -> {
            usata.set(connessione);
            throw new IllegalStateException("errore");
        }));
        assertTrue(usata.get().isClosed());
    }

    /**
     * @brief UTC18.11 Test Database – Creazione dello schema (richiede il database di prova).
     *
     * @par Test items
     * class Database: inTransazione
     * @par Input
     * database preparato con preparaSchema().
     * @par Oracle
     * esistono le cinque tabelle `aula`, `aula_dotazione`, `docente`, `serie`, `prenotazione`.
     */
    @Test
    public void testPreparaSchemaCreaLeTabelle() throws PersistenzaException {
        Database database = DatabaseDiProva.prepara();

        int tabelle = database.inTransazione(connessione -> {
            try (Statement comando = connessione.createStatement();
                    ResultSet righe = comando.executeQuery(SQL_CONTA_TABELLE)) {
                righe.next();
                return righe.getInt(1);
            }
        });

        assertEquals(5, tabelle);
    }

    /**
     * @brief UTC18.12 Test Database – Una seconda creazione dello schema conserva i dati
     *        (richiede il database di prova).
     *
     * @par Test items
     * class Database: preparaSchema; class OperazioneSql: esegui
     * @par Input
     * un docente salvato, poi preparaSchema() chiamato di nuovo.
     * @par Oracle
     * nessuna eccezione e la tabella `docente` ha ancora una riga.
     */
    @Test
    public void testPreparaSchemaConservaIDati() throws PersistenzaException {
        Database database = DatabaseDiProva.prepara();
        DatabaseDiProva.esegui(database, SQL_INSERISCI_DOCENTE);

        database.preparaSchema();

        assertEquals(1, DatabaseDiProva.conta(database, "docente"));
    }
}
