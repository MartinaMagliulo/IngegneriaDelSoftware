/**
 * @file PostaSmtp.java
 * @brief Definisce la classe PostaSmtp.
 * @author Daniele Iannone
 * @date 10 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.notifiche.smtp;

import it.unisa.diem.isitfree.notifiche.InvioNonRiuscitoException;
import it.unisa.diem.isitfree.notifiche.Messaggio;
import it.unisa.diem.isitfree.notifiche.ServizioPosta;
import java.util.Date;
import java.util.Properties;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

/**
 * @brief Realizzazione di ServizioPosta tramite un server SMTP (IS2).
 *
 * È l'unica classe che conosce il protocollo SMTP e la libreria di posta. Si
 * collega al server con connessione cifrata (TLS) e autenticazione, e
 * interrompe il tentativo se il server non risponde entro il tempo limite
 * (NF18).
 *
 * La cifratura è obbligatoria: sulla porta 465 la connessione è cifrata fin
 * dall'apertura (SSL implicito); sulle altre porte (di norma 587) il server
 * deve offrire STARTTLS, altrimenti l'invio non avviene e le credenziali non
 * sono trasmesse. Il certificato del server è verificato con le regole
 * standard di Java, compresa la corrispondenza con il nome del server.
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

    /** @brief Millisecondi in un secondo, per convertire il tempo limite. */
    private static final int MILLISECONDI_PER_SECONDO = 1000;

    /** @brief Porta su cui il server usa SSL implicito invece di STARTTLS. */
    private static final int PORTA_SSL_IMPLICITO = 465;

    /** @brief Nome del protocollo usato dalla libreria di posta. */
    private static final String PROTOCOLLO = "smtp";

    /** @brief Codifica dei caratteri di oggetto e corpo. */
    private static final String CODIFICA = "UTF-8";

    /** @brief Valore "vero" delle proprietà della libreria di posta. */
    private static final String VERO = "true";

    /** @brief Proprietà: nome del server. */
    private static final String PROP_HOST = "mail.smtp.host";

    /** @brief Proprietà: porta del server. */
    private static final String PROP_PORTA = "mail.smtp.port";

    /** @brief Proprietà: autenticazione obbligatoria. */
    private static final String PROP_AUTENTICAZIONE = "mail.smtp.auth";

    /** @brief Proprietà: connessione cifrata fin dall'apertura (SSL implicito). */
    private static final String PROP_SSL = "mail.smtp.ssl.enable";

    /** @brief Proprietà: passaggio a TLS con il comando STARTTLS. */
    private static final String PROP_STARTTLS = "mail.smtp.starttls.enable";

    /** @brief Proprietà: STARTTLS obbligatorio (senza, l'invio non avviene). */
    private static final String PROP_STARTTLS_OBBLIGATORIO = "mail.smtp.starttls.required";

    /** @brief Proprietà: verifica che il certificato corrisponda al nome del server. */
    private static final String PROP_VERIFICA_IDENTITA = "mail.smtp.ssl.checkserveridentity";

    /** @brief Proprietà: tempo limite per aprire la connessione, in millisecondi. */
    private static final String PROP_TIMEOUT_CONNESSIONE = "mail.smtp.connectiontimeout";

    /** @brief Proprietà: tempo limite per ogni risposta del server, in millisecondi. */
    private static final String PROP_TIMEOUT_LETTURA = "mail.smtp.timeout";

    /** @brief Proprietà: tempo limite per ogni scrittura verso il server, in millisecondi. */
    private static final String PROP_TIMEOUT_SCRITTURA = "mail.smtp.writetimeout";

    /** @brief Messaggio dell'eccezione: indirizzo del destinatario e causa. */
    private static final String MESSAGGIO_INVIO_NON_RIUSCITO =
            "Invio dell'e-mail a %s non riuscito: %s";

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
     * @see #TIMEOUT_SECONDI
     */
    public PostaSmtp(String host, int porta, String utente, String password, String mittente) {
        this.host = host;
        this.porta = porta;
        this.utente = utente;
        this.password = password;
        this.mittente = mittente;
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
     *         risponde entro il tempo limite, se non offre una connessione
     *         cifrata, se le credenziali sono errate o se l'indirizzo del
     *         destinatario è rifiutato.
     * @see ServizioPosta#invia(Messaggio)
     * @see #TIMEOUT_SECONDI
     */
    @Override
    public void invia(Messaggio messaggio) throws InvioNonRiuscitoException {
        Session sessione = Session.getInstance(proprieta(), new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(utente, password);
            }
        });
        try {
            MimeMessage mime = componi(sessione, messaggio);
            Transport trasporto = sessione.getTransport(PROTOCOLLO);
            try {
                trasporto.connect();
                trasporto.sendMessage(mime, mime.getAllRecipients());
            } finally {
                chiudi(trasporto);
            }
        } catch (MessagingException e) {
            throw new InvioNonRiuscitoException(String.format(MESSAGGIO_INVIO_NON_RIUSCITO,
                    messaggio.getDestinatario(), e.getMessage()), e);
        }
    }

    /**
     * @brief Costruisce il messaggio nel formato della libreria di posta.
     *
     * Il mittente è quello configurato; oggetto e corpo sono codificati in
     * UTF-8, così le lettere accentate arrivano intatte. Le intestazioni sono
     * già aggiornate (tipo del contenuto, identificativo del messaggio). È
     * package-private per poterlo provare senza collegarsi a un server.
     *
     * @pre `sessione != null && messaggio != null`
     *
     * @param[in] sessione Sessione della libreria di posta.
     * @param[in] messaggio Messaggio da convertire.
     * @return Il messaggio pronto per essere consegnato al server.
     * @throws MessagingException se l'indirizzo del mittente o del
     *         destinatario non è valido.
     */
    MimeMessage componi(Session sessione, Messaggio messaggio) throws MessagingException {
        MimeMessage mime = new MimeMessage(sessione);
        mime.setFrom(new InternetAddress(mittente));
        mime.setRecipient(Message.RecipientType.TO,
                new InternetAddress(messaggio.getDestinatario()));
        mime.setSubject(messaggio.getOggetto(), CODIFICA);
        mime.setText(messaggio.getCorpo(), CODIFICA);
        mime.setSentDate(new Date());
        mime.saveChanges();
        return mime;
    }

    /**
     * @brief Prepara le proprietà della sessione: server, cifratura, autenticazione, tempi limite.
     *
     * Sulla porta 465 attiva SSL implicito; sulle altre porte rende
     * obbligatorio STARTTLS. Non disattiva mai la verifica dei certificati.
     * È package-private per poterlo provare senza collegarsi a un server.
     *
     * @return Le proprietà per una nuova sessione della libreria di posta.
     */
    Properties proprieta() {
        String timeout = Integer.toString(TIMEOUT_SECONDI * MILLISECONDI_PER_SECONDO);
        Properties proprieta = new Properties();
        proprieta.setProperty(PROP_HOST, host);
        proprieta.setProperty(PROP_PORTA, Integer.toString(porta));
        proprieta.setProperty(PROP_AUTENTICAZIONE, VERO);
        if (porta == PORTA_SSL_IMPLICITO) {
            proprieta.setProperty(PROP_SSL, VERO);
        } else {
            proprieta.setProperty(PROP_STARTTLS, VERO);
            proprieta.setProperty(PROP_STARTTLS_OBBLIGATORIO, VERO);
        }
        proprieta.setProperty(PROP_VERIFICA_IDENTITA, VERO);
        proprieta.setProperty(PROP_TIMEOUT_CONNESSIONE, timeout);
        proprieta.setProperty(PROP_TIMEOUT_LETTURA, timeout);
        proprieta.setProperty(PROP_TIMEOUT_SCRITTURA, timeout);
        return proprieta;
    }

    /**
     * @brief Chiude la connessione con il server, se è aperta.
     *
     * Un errore durante la chiusura è ignorato: se l'invio è riuscito il
     * messaggio è già stato accettato dal server; se non è riuscito conta
     * l'errore dell'invio, che è più utile per capire che cosa è successo.
     *
     * @param[in] trasporto Connessione da chiudere.
     */
    private static void chiudi(Transport trasporto) {
        try {
            trasporto.close();
        } catch (MessagingException e) {
            // ignorato: vedi il commento del metodo
        }
    }
}
