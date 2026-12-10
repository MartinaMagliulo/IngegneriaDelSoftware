/**
 * @file DatabaseDiProva.java
 * @brief Classe di supporto dei test che usano il database PostgreSQL di prova.
 * @author Federica Salerno
 * @date 10 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.persistenza.jdbc;

import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import org.junit.jupiter.api.Assumptions;

/**
 * @brief Fornisce ai test JDBC il database di prova, oppure li fa saltare se non c'è.
 *
 * I parametri sono letti dal file `configurazione-test.properties` nella
 * radice del progetto (la cartella da cui Maven esegue i test), con le chiavi
 * `db.url`, `db.utente` e `db.password`. Il file si crea con lo script
 * `scripts/db-locale.ps1` (Windows) o `scripts/db-locale.sh` (macOS e Linux)
 * e non va pubblicato nel repository.
 *
 * Se il file manca o il database non risponde, i test che chiamano prepara()
 * sono segnati come saltati (non falliti), così `mvn test` resta eseguibile
 * anche su un computer senza PostgreSQL.
 *
 * Il tentativo di collegamento è fatto una volta sola per tutti i test.
 * La classe è pubblica perché la usano anche i test di integrazione
 * (package `it.unisa.diem.isitfree.integrazione`).
 */
public final class DatabaseDiProva {

    /** @brief File con i parametri del database di prova. */
    private static final Path FILE_CONFIGURAZIONE = Paths.get("configurazione-test.properties");
    /** @brief Chiave dell'indirizzo JDBC. */
    private static final String CHIAVE_URL = "db.url";
    /** @brief Chiave del nome utente. */
    private static final String CHIAVE_UTENTE = "db.utente";
    /** @brief Chiave della password. */
    private static final String CHIAVE_PASSWORD = "db.password";
    /** @brief Testo aggiunto alla password vera per ottenerne una sbagliata. */
    private static final String SUFFISSO_PASSWORD_ERRATA = "-errata";
    /** @brief Svuotamento di tutte le tabelle dello schema. */
    private static final String SQL_SVUOTA =
            "TRUNCATE TABLE prenotazione, serie, aula_dotazione, aula, docente CASCADE";
    /** @brief Conteggio delle righe di una tabella; `%s` è il nome della tabella. */
    private static final String SQL_CONTA = "SELECT count(*) FROM %s";

    /** @brief Motivo per cui i test sono saltati se manca il file. */
    private static final String MOTIVO_FILE_ASSENTE =
            "Manca il file configurazione-test.properties nella radice del progetto "
            + "(si crea con scripts/db-locale): test sul database saltati.";
    /** @brief Motivo per cui i test sono saltati se il file è incompleto; `%s` è la chiave. */
    private static final String MOTIVO_CHIAVE_ASSENTE =
            "Nel file configurazione-test.properties manca il parametro %s: test sul database saltati.";
    /** @brief Motivo per cui i test sono saltati se il database non risponde; `%s` è l'errore. */
    private static final String MOTIVO_DATABASE_NON_RAGGIUNGIBILE =
            "Database di prova non raggiungibile (%s): test sul database saltati.";

    /** @brief Indica se il collegamento è già stato tentato. */
    private static boolean tentato;
    /** @brief Parametri letti dal file; `null` se il database non è disponibile. */
    private static Properties parametri;
    /** @brief Motivo per cui il database non è disponibile; `null` se lo è. */
    private static String motivoAssenza;

    /**
     * @brief Costruttore privato: la classe offre solo metodi statici.
     */
    private DatabaseDiProva() {
    }

    /**
     * @brief Restituisce il database di prova con lo schema creato e le tabelle vuote.
     *
     * Se il database non è disponibile il test che chiama il metodo è
     * interrotto e segnato come saltato.
     *
     * @return Un oggetto Database collegato al database di prova.
     * @throws PersistenzaException se la creazione dello schema o lo
     *         svuotamento delle tabelle non riesce: in questo caso il test
     *         fallisce, perché il database risponde ma qualcosa non va.
     */
    public static Database prepara() throws PersistenzaException {
        controllaDisponibilita();
        Database database = new Database(parametri.getProperty(CHIAVE_URL),
                parametri.getProperty(CHIAVE_UTENTE), parametri.getProperty(CHIAVE_PASSWORD));
        database.preparaSchema();
        svuota(database);
        return database;
    }

    /**
     * @brief Restituisce un oggetto Database con indirizzo e utente giusti ma password sbagliata.
     *
     * Se il database non è disponibile il test che chiama il metodo è
     * interrotto e segnato come saltato.
     *
     * @return Un oggetto Database che non riesce ad autenticarsi.
     */
    public static Database conPasswordErrata() {
        controllaDisponibilita();
        return new Database(parametri.getProperty(CHIAVE_URL),
                parametri.getProperty(CHIAVE_UTENTE),
                parametri.getProperty(CHIAVE_PASSWORD) + SUFFISSO_PASSWORD_ERRATA);
    }

    /**
     * @brief Svuota tutte le tabelle dello schema.
     *
     * @param[in] database Database di prova.
     * @throws PersistenzaException se lo svuotamento non riesce.
     */
    public static void svuota(Database database) throws PersistenzaException {
        database.inTransazione(connessione -> {
            try (Statement comando = connessione.createStatement()) {
                comando.execute(SQL_SVUOTA);
            }
            return null;
        });
    }

    /**
     * @brief Conta le righe di una tabella.
     *
     * @param[in] database Database di prova.
     * @param[in] tabella Nome di una tabella dello schema (scritto nel test, mai
     *                    fornito dall'esterno).
     * @return Il numero di righe della tabella.
     * @throws PersistenzaException se il conteggio non riesce.
     */
    public static int conta(Database database, String tabella) throws PersistenzaException {
        return database.inTransazione(connessione -> {
            try (Statement comando = connessione.createStatement();
                    ResultSet righe = comando.executeQuery(String.format(SQL_CONTA, tabella))) {
                righe.next();
                return righe.getInt(1);
            }
        });
    }

    /**
     * @brief Esegue un'istruzione SQL qualsiasi in una transazione.
     *
     * Serve ai test per scrivere direttamente nel database dati che i
     * depositi non scriverebbero mai (es. una dotazione sconosciuta).
     *
     * @param[in] database Database di prova.
     * @param[in] sql Istruzione da eseguire, scritta nel test.
     * @throws PersistenzaException se l'istruzione non riesce.
     */
    public static void esegui(Database database, String sql) throws PersistenzaException {
        database.inTransazione(connessione -> {
            try (Statement comando = connessione.createStatement()) {
                comando.execute(sql);
            }
            return null;
        });
    }

    /**
     * @brief Fa saltare il test chiamante se il database di prova non è disponibile.
     */
    private static synchronized void controllaDisponibilita() {
        if (!tentato) {
            tentato = true;
            motivoAssenza = tentaCollegamento();
        }
        Assumptions.assumeTrue(motivoAssenza == null, motivoAssenza);
    }

    /**
     * @brief Legge il file dei parametri e prova ad aprire una connessione.
     *
     * @return `null` se il collegamento riesce, altrimenti il motivo per cui
     *         i test vanno saltati.
     */
    private static String tentaCollegamento() {
        if (!Files.isRegularFile(FILE_CONFIGURAZIONE)) {
            return MOTIVO_FILE_ASSENTE;
        }
        Properties letti = new Properties();
        try (Reader lettore = Files.newBufferedReader(FILE_CONFIGURAZIONE, StandardCharsets.UTF_8)) {
            letti.load(lettore);
        } catch (IOException e) {
            return MOTIVO_FILE_ASSENTE;
        }
        for (String chiave : new String[] {CHIAVE_URL, CHIAVE_UTENTE, CHIAVE_PASSWORD}) {
            String valore = letti.getProperty(chiave);
            if (valore == null || valore.trim().isEmpty()) {
                return String.format(MOTIVO_CHIAVE_ASSENTE, chiave);
            }
            letti.setProperty(chiave, valore.trim());
        }
        try (Connection connessione = DriverManager.getConnection(letti.getProperty(CHIAVE_URL),
                letti.getProperty(CHIAVE_UTENTE), letti.getProperty(CHIAVE_PASSWORD))) {
            parametri = letti;
            return null;
        } catch (SQLException e) {
            return String.format(MOTIVO_DATABASE_NON_RAGGIUNGIBILE, e.getMessage());
        }
    }
}
