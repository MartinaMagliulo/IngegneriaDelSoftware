/**
 * @file PostaSmtp.java
 * @brief Definisce la classe PostaSmtp.
 * @author Daniele Iannone
 * @date 6 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.notifiche.smtp;

import it.unisa.diem.isitfree.notifiche.InvioNonRiuscitoException;
import it.unisa.diem.isitfree.notifiche.Messaggio;
import it.unisa.diem.isitfree.notifiche.ServizioPosta;

/**
 * @brief Realizzazione di ServizioPosta tramite un server SMTP (IS2).
 *
 * È l'unica classe che conosce il protocollo SMTP e la libreria di posta. Si
 * collega al server con connessione cifrata (TLS) e autenticazione, e
 * interrompe il tentativo se il server non risponde entro il tempo limite
 * (NF18).
 *
 * Riceve i parametri di connessione nel costruttore e non sa da dove
 * provengono (NF10). Per ogni messaggio apre una nuova connessione.
 *
 * @see ServizioPosta
 * @see Messaggio
 * @see InvioNonRiuscitoException
 */
public class PostaSmtp implements ServizioPosta {

    /**
     * @brief Tempo massimo di attesa del server, in secondi (NF18).
     *
     * Vale sia per l'apertura della connessione sia per le risposte del server.
     *
     * @see #invia(Messaggio)
     */
    public static final int TIMEOUT_SECONDI = 10;

    private final String host;
    private final int porta;
    private final String utente;
    private final String password;
    private final String mittente;

    /**
     * @brief Crea il servizio di posta, senza ancora collegarsi al server.
     *
     * @pre `host`, `utente`, `password` e `mittente` non sono `null`;
     *      `porta` è compresa tra 1 e 65535.
     * @post Nessuna connessione è stata aperta.
     *
     * @param[in] host Nome del server SMTP.
     * @param[in] porta Porta del server SMTP (es. 587).
     * @param[in] utente Nome utente per l'autenticazione.
     * @param[in] password Password per l'autenticazione.
     * @param[in] mittente Indirizzo e-mail che compare come mittente dei messaggi.
     * 
     * (Per tutte i metodi che seguono nelle classi commentate, vedi README.md)
     * @throws UnsupportedOperationException - Ogni metodo ancora da scrivere solleva
     *         UnsupportedOperationException("Da implementare"). Per trovare ciò che manca 
     *         basta cercare il testo Da implementare.
     * @see #TIMEOUT_SECONDI
     */
    public PostaSmtp(String host, int porta, String utente, String password, String mittente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Invia un messaggio tramite il server SMTP.
     *
     * Si collega al server con TLS, si autentica e consegna il messaggio con
     * il mittente configurato.
     *
     * @pre `messaggio != null`
     * @post Se il metodo termina normalmente, il server ha accettato il messaggio.
     * @post Il metodo non attende il server più di TIMEOUT_SECONDI secondi
     *       per ogni fase dell'invio.
     * @post La connessione usata è chiusa.
     *
     * @param[in] messaggio Messaggio da inviare.
     * @throws InvioNonRiuscitoException se il server non è raggiungibile o non
     *         risponde entro il tempo limite, se le credenziali sono errate o
     *         se l'indirizzo del destinatario è rifiutato.
     * @see ServizioPosta#invia(Messaggio)
     * @see #TIMEOUT_SECONDI
     */
    @Override
    public void invia(Messaggio messaggio) throws InvioNonRiuscitoException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
