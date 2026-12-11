/**
 * @file PostaSmtpTest.java
 * @brief Test di unità della classe PostaSmtp, senza rete né server reali.
 * @author Daniele Iannone
 * @date 11 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.notifiche.smtp;

import it.unisa.diem.isitfree.notifiche.InvioNonRiuscitoException;
import it.unisa.diem.isitfree.notifiche.Messaggio;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica configurazione, tempi limite, cifratura obbligatoria e composizione del messaggio.
 *
 * Il server SMTP in esercizio è un server remoto reale. Questi test non lo
 * usano: al suo posto aprono, solo durante il test, socket locali su
 * 127.0.0.1 che si comportano come un server irraggiungibile, muto o privo
 * di STARTTLS. Così girano sempre, senza rete e senza credenziali. L'invio
 * vero è provato da PostaSmtpServerRealeTest.
 *
 * Casi di test: UTC28.1–UTC28.8 (modello della lezione 18).
 */
public class PostaSmtpTest {

    private static final String INDIRIZZO_LOCALE = "127.0.0.1";
    private static final String UTENTE = "utente.prova";
    private static final String PASSWORD = "password.prova";
    private static final String MITTENTE = "segreteria.didattica@example.org";
    private static final String DESTINATARIO = "mario.rossi@unisa.it";
    private static final String OGGETTO = "Conferma prenotazione – E2-001 – 14/12/2026 (attività già prenotata)";
    private static final String CORPO = "Gentile prof. Mario Rossi,\n\nla prenotazione è registrata: "
            + "lunedì, aula «E2-001». Perché? Così. àèéìòù\n";

    private Messaggio messaggio;
    private ServerSocket server;
    private Thread serverFinto;
    private List<String> comandiRicevuti;

    /**
     * @brief Prepara un messaggio con lettere accentate e l'elenco dei comandi ricevuti dal server finto.
     */
    @BeforeEach
    public void setUp() {
        messaggio = new Messaggio(DESTINATARIO, OGGETTO, CORPO);
        comandiRicevuti = Collections.synchronizedList(new ArrayList<String>());
    }

    /**
     * @brief Chiude il socket del server finto e attende la fine del suo thread.
     *
     * @throws Exception se l'attesa è interrotta.
     */
    @AfterEach
    public void tearDown() throws Exception {
        if (server != null) {
            server.close();
        }
        if (serverFinto != null) {
            serverFinto.join(TimeUnit.SECONDS.toMillis(5));
        }
    }

    /**
     * @brief Apre un socket in ascolto su una porta libera di 127.0.0.1.
     *
     * @return Il socket aperto.
     * @throws IOException se il socket non può essere aperto.
     */
    private static ServerSocket apriSocketLocale() throws IOException {
        return new ServerSocket(0, 1, InetAddress.getByName(INDIRIZZO_LOCALE));
    }

    /**
     * @brief Crea il servizio di posta collegato a una porta di 127.0.0.1.
     *
     * @param[in] porta Porta del server locale.
     * @return Il servizio di posta.
     */
    private static PostaSmtp postaVerso(int porta) {
        return new PostaSmtp(INDIRIZZO_LOCALE, porta, UTENTE, PASSWORD, MITTENTE);
    }

    /**
     * @brief Avvia un server SMTP finto che risponde a EHLO senza offrire STARTTLS.
     *
     * Registra ogni comando ricevuto in comandiRicevuti.
     *
     * @throws IOException se il socket non può essere aperto.
     */
    private void avviaServerSenzaStartTls() throws IOException {
        server = apriSocketLocale();
        serverFinto = new Thread(() -> {
            try (Socket client = server.accept();
                    BufferedReader in = new BufferedReader(new InputStreamReader(
                            client.getInputStream(), StandardCharsets.US_ASCII));
                    Writer out = new OutputStreamWriter(client.getOutputStream(),
                            StandardCharsets.US_ASCII)) {
                rispondi(out, "220 server.finto ESMTP");
                String riga;
                while ((riga = in.readLine()) != null) {
                    comandiRicevuti.add(riga);
                    String comando = riga.toUpperCase(Locale.ROOT);
                    if (comando.startsWith("EHLO")) {
                        rispondi(out, "250-server.finto\r\n250 AUTH PLAIN LOGIN");
                    } else if (comando.startsWith("QUIT")) {
                        rispondi(out, "221 arrivederci");
                        break;
                    } else {
                        rispondi(out, "502 comando non gestito");
                    }
                }
            } catch (IOException e) {
                // il client ha chiuso la connessione o il test è terminato
            }
        });
        serverFinto.setDaemon(true);
        serverFinto.start();
    }

    /**
     * @brief Invia una risposta del server finto.
     *
     * @param[in] out Flusso verso il client.
     * @param[in] risposta Righe della risposta, separate da CRLF.
     * @throws IOException se la scrittura non riesce.
     */
    private static void rispondi(Writer out, String risposta) throws IOException {
        out.write(risposta + "\r\n");
        out.flush();
    }

    /**
     * @brief UTC28.1 Test PostaSmtp – Il costruttore non apre connessioni.
     *
     * @par Test items
     * class PostaSmtp: costruttore
     * @par Input
     * PostaSmtp verso un socket locale in ascolto.
     * @par Oracle
     * nessuna connessione arriva entro 300 ms (accept() scade).
     */
    @Test
    public void testCostruttoreNonApreConnessioni() throws IOException {
        server = apriSocketLocale();
        server.setSoTimeout(300);
        assertNotNull(postaVerso(server.getLocalPort()));
        assertThrows(SocketTimeoutException.class, () -> server.accept());
    }

    /**
     * @brief UTC28.2 Test PostaSmtp – Proprietà sulla porta 587: STARTTLS obbligatorio (IS2).
     *
     * @par Test items
     * class PostaSmtp: costruttore, proprieta; class Dialoghi: toString
     * @par Input
     * porta 587.
     * @par Oracle
     * auth, starttls.enable e starttls.required veri, SSL implicito non attivo, verifica
     * dell'identità del server attiva, nessun ssl.trust, tempi limite di 10000 ms.
     */
    @Test
    public void testProprietaStartTls() {
        Properties p = new PostaSmtp("smtp.example.org", 587, UTENTE, PASSWORD, MITTENTE)
                .proprieta();
        assertEquals("smtp.example.org", p.getProperty("mail.smtp.host"));
        assertEquals("587", p.getProperty("mail.smtp.port"));
        assertEquals("true", p.getProperty("mail.smtp.auth"));
        assertEquals("true", p.getProperty("mail.smtp.starttls.enable"));
        assertEquals("true", p.getProperty("mail.smtp.starttls.required"));
        assertNull(p.getProperty("mail.smtp.ssl.enable"));
        assertEquals("true", p.getProperty("mail.smtp.ssl.checkserveridentity"));
        assertNull(p.getProperty("mail.smtp.ssl.trust"));
        String timeout = Integer.toString(PostaSmtp.TIMEOUT_SECONDI * 1000);
        assertEquals(timeout, p.getProperty("mail.smtp.connectiontimeout"));
        assertEquals(timeout, p.getProperty("mail.smtp.timeout"));
        assertEquals(timeout, p.getProperty("mail.smtp.writetimeout"));
    }

    /**
     * @brief UTC28.3 Test PostaSmtp – Proprietà sulla porta 465: SSL implicito.
     *
     * @par Test items
     * class PostaSmtp: costruttore, proprieta
     * @par Input
     * porta 465.
     * @par Oracle
     * ssl.enable vero, STARTTLS non richiesto, nessun ssl.trust.
     */
    @Test
    public void testProprietaSslImplicito() {
        Properties p = new PostaSmtp("smtp.example.org", 465, UTENTE, PASSWORD, MITTENTE)
                .proprieta();
        assertEquals("465", p.getProperty("mail.smtp.port"));
        assertEquals("true", p.getProperty("mail.smtp.ssl.enable"));
        assertNull(p.getProperty("mail.smtp.starttls.required"));
        assertEquals("true", p.getProperty("mail.smtp.ssl.checkserveridentity"));
        assertNull(p.getProperty("mail.smtp.ssl.trust"));
    }

    /**
     * @brief UTC28.4 Test PostaSmtp – Server non raggiungibile (porta chiusa).
     *
     * @par Test items
     * class PostaSmtp: costruttore, invia; class InvioNonRiuscitoException: getMessage,
     * getCause
     * @par Input
     * porta locale appena liberata.
     * @par Oracle
     * InvioNonRiuscitoException con l'indirizzo del destinatario nel messaggio e la causa della
     * libreria di posta.
     */
    @Test
    @Timeout(30)
    public void testInviaPortaChiusa() throws IOException {
        int porta;
        try (ServerSocket libera = apriSocketLocale()) {
            porta = libera.getLocalPort();
        }
        PostaSmtp posta = postaVerso(porta);
        InvioNonRiuscitoException e = assertThrows(InvioNonRiuscitoException.class,
                () -> posta.invia(messaggio));
        assertTrue(e.getMessage().contains(DESTINATARIO));
        assertTrue(e.getCause() instanceof MessagingException);
    }

    /**
     * @brief UTC28.5 Test PostaSmtp – Server che accetta la connessione ma non risponde (NF18).
     *
     * @par Test items
     * class PostaSmtp: costruttore, invia
     * @par Input
     * socket locale in ascolto che non scrive nulla.
     * @par Oracle
     * InvioNonRiuscitoException dopo circa TIMEOUT_SECONDI secondi, comunque entro il doppio.
     */
    @Test
    @Timeout(30)
    public void testInviaServerMuto() throws IOException {
        server = apriSocketLocale();
        PostaSmtp posta = postaVerso(server.getLocalPort());
        long inizio = System.nanoTime();
        assertThrows(InvioNonRiuscitoException.class, () -> posta.invia(messaggio));
        long secondi = TimeUnit.NANOSECONDS.toSeconds(System.nanoTime() - inizio);
        assertTrue(secondi < 2L * PostaSmtp.TIMEOUT_SECONDI, "Attesa di " + secondi + " s");
    }

    /**
     * @brief UTC28.6 Test PostaSmtp – Server senza STARTTLS: la cifratura è obbligatoria (IS2).
     *
     * @par Test items
     * class PostaSmtp: costruttore, invia; class App: start
     * @par Input
     * server finto che risponde a EHLO senza offrire STARTTLS.
     * @par Oracle
     * InvioNonRiuscitoException; il client ha inviato EHLO ma nessun comando AUTH né MAIL.
     */
    @Test
    @Timeout(30)
    public void testInviaServerSenzaStartTls() throws IOException {
        avviaServerSenzaStartTls();
        PostaSmtp posta = postaVerso(server.getLocalPort());
        assertThrows(InvioNonRiuscitoException.class, () -> posta.invia(messaggio));
        List<String> comandi;
        synchronized (comandiRicevuti) {
            comandi = new ArrayList<>(comandiRicevuti);
        }
        assertFalse(comandi.isEmpty());
        assertTrue(comandi.get(0).toUpperCase(Locale.ROOT).startsWith("EHLO"));
        for (String comando : comandi) {
            String maiuscolo = comando.toUpperCase(Locale.ROOT);
            assertFalse(maiuscolo.startsWith("AUTH"), "Credenziali inviate in chiaro");
            assertFalse(maiuscolo.startsWith("MAIL"), "Messaggio inviato in chiaro");
        }
    }

    /**
     * @brief UTC28.7 Test PostaSmtp – Composizione del messaggio.
     *
     * @par Test items
     * class PostaSmtp: costruttore, componi
     * @par Input
     * messaggio con lettere accentate.
     * @par Oracle
     * mittente configurato, un solo destinatario, oggetto e corpo identici, testo semplice in
     * UTF-8.
     */
    @Test
    public void testComponi() throws MessagingException, IOException {
        PostaSmtp posta = new PostaSmtp("smtp.example.org", 587, UTENTE, PASSWORD, MITTENTE);
        MimeMessage mime = posta.componi(Session.getInstance(new Properties()), messaggio);
        assertEquals(MITTENTE, ((InternetAddress) mime.getFrom()[0]).getAddress());
        assertEquals(1, mime.getAllRecipients().length);
        assertEquals(DESTINATARIO,
                ((InternetAddress) mime.getRecipients(Message.RecipientType.TO)[0]).getAddress());
        assertEquals(OGGETTO, mime.getSubject());
        assertEquals(CORPO, mime.getContent());
        String tipo = mime.getContentType().toLowerCase(Locale.ROOT);
        assertTrue(tipo.startsWith("text/plain"));
        assertTrue(tipo.contains("charset=utf-8"));
        assertNotNull(mime.getSentDate());
    }

    /**
     * @brief UTC28.8 Test PostaSmtp – Oggetto con lettere accentate codificato in UTF-8 nel
     *        messaggio trasmesso.
     *
     * @par Test items
     * class PostaSmtp: costruttore, componi
     * @par Input
     * messaggio con «–» e lettere accentate nell'oggetto.
     * @par Oracle
     * l'intestazione Subject è una parola codificata UTF-8 (RFC 2047) e il messaggio trasmesso
     * contiene solo caratteri ASCII.
     */
    @Test
    public void testComponiCodificaUtf8() throws MessagingException, IOException {
        PostaSmtp posta = new PostaSmtp("smtp.example.org", 587, UTENTE, PASSWORD, MITTENTE);
        MimeMessage mime = posta.componi(Session.getInstance(new Properties()), messaggio);
        ByteArrayOutputStream uscita = new ByteArrayOutputStream();
        mime.writeTo(uscita);
        String grezzo = new String(uscita.toByteArray(), StandardCharsets.ISO_8859_1);
        assertTrue(grezzo.toUpperCase(Locale.ROOT).contains("SUBJECT: =?UTF-8?"));
        for (char c : grezzo.toCharArray()) {
            assertTrue(c < 128, "Carattere non ASCII nel messaggio trasmesso");
        }
    }
}
