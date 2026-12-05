/**
 * @file Configurazione.java
 * @brief Definisce la classe Configurazione.
 * @author Federica Salerno
 * @date 5 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.configurazione;

import java.io.IOException;
import java.nio.file.Path;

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
     */
    private Configurazione() {
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'indirizzo JDBC del database.
     * @return Il valore di `db.url`.
     * @see #carica(Path)
     */
    public String getUrlDatabase() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il nome utente del database.
     * @return Il valore di `db.utente`.
     * @see #carica(Path)
     */
    public String getUtenteDatabase() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la password del database.
     * @return Il valore di `db.password`.
     * @see #carica(Path)
     */
    public String getPasswordDatabase() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il nome del server SMTP.
     * @return Il valore di `smtp.host`.
     * @see #carica(Path)
     */
    public String getHostSmtp() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la porta del server SMTP.
     * @return Il valore di `smtp.porta`, compreso tra 1 e 65535.
     * @see #carica(Path)
     */
    public int getPortaSmtp() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il nome utente per l'autenticazione sul server SMTP.
     * @return Il valore di `smtp.utente`.
     * @see #carica(Path)
     */
    public String getUtenteSmtp() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la password per l'autenticazione sul server SMTP.
     * @return Il valore di `smtp.password`.
     * @see #carica(Path)
     */
    public String getPasswordSmtp() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'indirizzo e-mail usato come mittente dei messaggi.
     * @return Il valore di `smtp.mittente`.
     * @see #carica(Path)
     */
    public String getMittente() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
