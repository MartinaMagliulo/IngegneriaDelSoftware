/**
 * @file Configurazione.java
 * @brief Definisce la classe Configurazione.
 * @author Federica Salerno
 * @date 10 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.configurazione;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * @brief Parametri di collegamento al database e al server SMTP, letti da un file esterno.
 *
 * Le credenziali non compaiono nel codice sorgente né nel repository (NF10):
 * sono lette all'avvio da un file di proprietà, nel formato `chiave=valore`.
 * Il repository contiene solo il file di esempio
 * `configurazione-esempio.properties`.
 *
 * Chiavi obbligatorie del file:
 * - `db.url`, `db.utente`, `db.password` per il database (IS1);
 * - `smtp.host`, `smtp.porta`, `smtp.utente`, `smtp.password`,
 *   `smtp.mittente` per il server di posta (IS2).
 *
 * Il file è letto con la codifica UTF-8; gli spazi iniziali e finali dei
 * valori non sono significativi.
 *
 * La classe offre un metodo per ogni parametro. Chi usa i parametri (Database,
 * PostaSmtp) riceve i singoli valori dalla radice di composizione e non
 * conosce questa classe.
 *
 * È un oggetto immutabile.
 *
 * @invariant Tutti i parametri sono presenti e non vuoti; la porta SMTP è
 *            compresa tra 1 e 65535.
 * @see Il file `configurazione-esempio.properties` nella radice del progetto,
 *        con l'elenco dei parametri richiesti.
 * @see #carica(Path)
 */
public final class Configurazione {

    /** @brief Chiave dell'indirizzo JDBC del database. */
    private static final String CHIAVE_URL_DATABASE = "db.url";
    /** @brief Chiave del nome utente del database. */
    private static final String CHIAVE_UTENTE_DATABASE = "db.utente";
    /** @brief Chiave della password del database. */
    private static final String CHIAVE_PASSWORD_DATABASE = "db.password";
    /** @brief Chiave del nome del server SMTP. */
    private static final String CHIAVE_HOST_SMTP = "smtp.host";
    /** @brief Chiave della porta del server SMTP. */
    private static final String CHIAVE_PORTA_SMTP = "smtp.porta";
    /** @brief Chiave del nome utente del server SMTP. */
    private static final String CHIAVE_UTENTE_SMTP = "smtp.utente";
    /** @brief Chiave della password del server SMTP. */
    private static final String CHIAVE_PASSWORD_SMTP = "smtp.password";
    /** @brief Chiave dell'indirizzo del mittente dei messaggi. */
    private static final String CHIAVE_MITTENTE = "smtp.mittente";

    /** @brief Numero di porta più piccolo ammesso. */
    private static final int PORTA_MINIMA = 1;
    /** @brief Numero di porta più grande ammesso. */
    private static final int PORTA_MASSIMA = 65535;

    /** @brief Carattere BOM che alcuni editor scrivono all'inizio dei file UTF-8. */
    private static final String BOM = "﻿";

    /** @brief Messaggio per un file assente o non leggibile; `%s` è il percorso. */
    private static final String MESSAGGIO_FILE_NON_LEGGIBILE =
            "Impossibile leggere il file di configurazione %s.";
    /** @brief Messaggio per un file con un formato non valido; `%s` è il percorso. */
    private static final String MESSAGGIO_FORMATO_NON_VALIDO =
            "Il file di configurazione %s non è scritto nel formato chiave=valore.";
    /** @brief Messaggio per una chiave assente; `%s` è la chiave. */
    private static final String MESSAGGIO_CHIAVE_MANCANTE =
            "Nel file di configurazione manca il parametro %s.";
    /** @brief Messaggio per un valore vuoto; `%s` è la chiave. */
    private static final String MESSAGGIO_VALORE_VUOTO =
            "Nel file di configurazione il parametro %s è vuoto.";
    /** @brief Messaggio per una porta non valida; i segnaposto sono la chiave e i limiti. */
    private static final String MESSAGGIO_PORTA_NON_VALIDA =
            "Nel file di configurazione il parametro %s deve essere un numero intero tra %d e %d.";

    private final String urlDatabase;
    private final String utenteDatabase;
    private final String passwordDatabase;
    private final String hostSmtp;
    private final int portaSmtp;
    private final String utenteSmtp;
    private final String passwordSmtp;
    private final String mittente;

    /**
     * @brief Costruttore privato: gli oggetti si ottengono con carica().
     *
     * Riceve i valori già letti e controllati da carica().
     *
     * @param[in] urlDatabase Valore di `db.url`.
     * @param[in] utenteDatabase Valore di `db.utente`.
     * @param[in] passwordDatabase Valore di `db.password`.
     * @param[in] hostSmtp Valore di `smtp.host`.
     * @param[in] portaSmtp Valore di `smtp.porta`.
     * @param[in] utenteSmtp Valore di `smtp.utente`.
     * @param[in] passwordSmtp Valore di `smtp.password`.
     * @param[in] mittente Valore di `smtp.mittente`.
     */
    private Configurazione(String urlDatabase, String utenteDatabase, String passwordDatabase,
            String hostSmtp, int portaSmtp, String utenteSmtp, String passwordSmtp,
            String mittente) {
        this.urlDatabase = urlDatabase;
        this.utenteDatabase = utenteDatabase;
        this.passwordDatabase = passwordDatabase;
        this.hostSmtp = hostSmtp;
        this.portaSmtp = portaSmtp;
        this.utenteSmtp = utenteSmtp;
        this.passwordSmtp = passwordSmtp;
        this.mittente = mittente;
    }

    /**
     * @brief Legge i parametri da un file di configurazione.
     *
     * @pre `percorso != null`
     * @post La configurazione restituita rispetta le invarianti della classe.
     * @post Il file non è modificato.
     *
     * @param[in] percorso Posizione del file di configurazione.
     * @return La configurazione con tutti i parametri letti.
     * @throws IOException se il file non esiste, non è leggibile, manca una
     *         chiave obbligatoria, un valore è vuoto oppure `smtp.porta` non
     *         è un numero di porta valido. Il messaggio indica la chiave
     *         errata, mai il valore di una password.
     * @see #getUrlDatabase()
     * @see #getHostSmtp()
     */
    public static Configurazione carica(Path percorso) throws IOException {
        Properties proprieta = leggiFile(percorso);
        return new Configurazione(
                valoreObbligatorio(proprieta, CHIAVE_URL_DATABASE),
                valoreObbligatorio(proprieta, CHIAVE_UTENTE_DATABASE),
                valoreObbligatorio(proprieta, CHIAVE_PASSWORD_DATABASE),
                valoreObbligatorio(proprieta, CHIAVE_HOST_SMTP),
                porta(proprieta, CHIAVE_PORTA_SMTP),
                valoreObbligatorio(proprieta, CHIAVE_UTENTE_SMTP),
                valoreObbligatorio(proprieta, CHIAVE_PASSWORD_SMTP),
                valoreObbligatorio(proprieta, CHIAVE_MITTENTE));
    }

    /**
     * @brief Legge il file come testo UTF-8 e lo interpreta come file di proprietà.
     *
     * @param[in] percorso Posizione del file.
     * @return Le coppie chiave-valore lette.
     * @throws IOException se il file non esiste, non è leggibile o non ha il
     *         formato di un file di proprietà.
     */
    private static Properties leggiFile(Path percorso) throws IOException {
        String testo;
        try {
            testo = new String(Files.readAllBytes(percorso), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IOException(String.format(MESSAGGIO_FILE_NON_LEGGIBILE, percorso), e);
        }
        if (testo.startsWith(BOM)) {
            testo = testo.substring(BOM.length());
        }
        Properties proprieta = new Properties();
        try {
            proprieta.load(new StringReader(testo));
        } catch (IllegalArgumentException e) {
            // Sequenza di escape Unicode non valida: il valore errato non va nel messaggio.
            throw new IOException(String.format(MESSAGGIO_FORMATO_NON_VALIDO, percorso), e);
        }
        return proprieta;
    }

    /**
     * @brief Restituisce il valore di una chiave obbligatoria, senza spazi iniziali e finali.
     *
     * @param[in] proprieta Coppie chiave-valore lette dal file.
     * @param[in] chiave Chiave da cercare.
     * @return Il valore, mai vuoto.
     * @throws IOException se la chiave manca o il valore è vuoto.
     */
    private static String valoreObbligatorio(Properties proprieta, String chiave)
            throws IOException {
        String valore = proprieta.getProperty(chiave);
        if (valore == null) {
            throw new IOException(String.format(MESSAGGIO_CHIAVE_MANCANTE, chiave));
        }
        valore = valore.trim();
        if (valore.isEmpty()) {
            throw new IOException(String.format(MESSAGGIO_VALORE_VUOTO, chiave));
        }
        return valore;
    }

    /**
     * @brief Restituisce il valore di una chiave che contiene un numero di porta.
     *
     * @param[in] proprieta Coppie chiave-valore lette dal file.
     * @param[in] chiave Chiave da cercare.
     * @return Il numero di porta, compreso tra 1 e 65535.
     * @throws IOException se la chiave manca, il valore è vuoto oppure non è
     *         un numero intero compreso tra 1 e 65535.
     */
    private static int porta(Properties proprieta, String chiave) throws IOException {
        String valore = valoreObbligatorio(proprieta, chiave);
        int numero;
        try {
            numero = Integer.parseInt(valore);
        } catch (NumberFormatException e) {
            throw new IOException(String.format(MESSAGGIO_PORTA_NON_VALIDA, chiave,
                    PORTA_MINIMA, PORTA_MASSIMA), e);
        }
        if (numero < PORTA_MINIMA || numero > PORTA_MASSIMA) {
            throw new IOException(String.format(MESSAGGIO_PORTA_NON_VALIDA, chiave,
                    PORTA_MINIMA, PORTA_MASSIMA));
        }
        return numero;
    }

    /**
     * @brief Restituisce l'indirizzo JDBC del database.
     * @return Il valore di `db.url`.
     * @see #carica(Path)
     */
    public String getUrlDatabase() {
        return urlDatabase;
    }

    /**
     * @brief Restituisce il nome utente del database.
     * @return Il valore di `db.utente`.
     * @see #carica(Path)
     */
    public String getUtenteDatabase() {
        return utenteDatabase;
    }

    /**
     * @brief Restituisce la password del database.
     * @return Il valore di `db.password`.
     * @see #carica(Path)
     */
    public String getPasswordDatabase() {
        return passwordDatabase;
    }

    /**
     * @brief Restituisce il nome del server SMTP.
     * @return Il valore di `smtp.host`.
     * @see #carica(Path)
     */
    public String getHostSmtp() {
        return hostSmtp;
    }

    /**
     * @brief Restituisce la porta del server SMTP.
     * @return Il valore di `smtp.porta`, compreso tra 1 e 65535.
     * @see #carica(Path)
     */
    public int getPortaSmtp() {
        return portaSmtp;
    }

    /**
     * @brief Restituisce il nome utente per l'autenticazione sul server SMTP.
     * @return Il valore di `smtp.utente`.
     * @see #carica(Path)
     */
    public String getUtenteSmtp() {
        return utenteSmtp;
    }

    /**
     * @brief Restituisce la password per l'autenticazione sul server SMTP.
     * @return Il valore di `smtp.password`.
     * @see #carica(Path)
     */
    public String getPasswordSmtp() {
        return passwordSmtp;
    }

    /**
     * @brief Restituisce l'indirizzo e-mail usato come mittente dei messaggi.
     * @return Il valore di `smtp.mittente`.
     * @see #carica(Path)
     */
    public String getMittente() {
        return mittente;
    }
}
