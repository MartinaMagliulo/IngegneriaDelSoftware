/**
 * @file PostaSmtpServerRealeTest.java
 * @brief Test di integrazione di PostaSmtp con il server SMTP reale del gruppo.
 * @author Daniele Iannone
 * @date 11 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.notifiche.smtp;

import it.unisa.diem.isitfree.notifiche.Messaggio;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Invia un vero messaggio di prova tramite il server SMTP remoto del gruppo (IS2).
 *
 * Legge i parametri dal file `configurazione-test.properties` nella cartella
 * del progetto, con le chiavi `smtp.host`, `smtp.porta`, `smtp.utente`,
 * `smtp.password`, `smtp.mittente` e `test.destinatario`. Il file contiene
 * credenziali reali e non va pubblicato nel repository (NF10).
 *
 * Se il file manca, o manca o è vuota una delle chiavi, il test è saltato
 * (non fallisce): così `mvn test` funziona anche su un computer senza
 * credenziali o senza rete.
 *
 * Caso di test: ITC3.1 (modello della lezione 18).
 */
public class PostaSmtpServerRealeTest {

    private static final String FILE_CONFIGURAZIONE = "configurazione-test.properties";
    private static final String OGGETTO = "IsItFree? – messaggio di prova del server SMTP";
    private static final String CORPO = "Questo è un messaggio di prova inviato dai test automatici "
            + "di IsItFree?.\nLettere accentate: à è é ì ò ù.\n";

    private String host;
    private int porta;
    private String utente;
    private String password;
    private String mittente;
    private String destinatario;

    /**
     * @brief Legge i parametri del server reale, oppure salta il test se non sono disponibili.
     *
     * @throws IOException se il file esiste ma non può essere letto.
     */
    @BeforeEach
    public void setUp() throws IOException {
        File file = new File(FILE_CONFIGURAZIONE);
        Assumptions.assumeTrue(file.isFile(),
                FILE_CONFIGURAZIONE + " assente: prova con il server reale saltata");
        Properties parametri = new Properties();
        try (Reader lettore = new InputStreamReader(new FileInputStream(file),
                StandardCharsets.UTF_8)) {
            parametri.load(lettore);
        }
        host = leggi(parametri, "smtp.host").trim();
        porta = Integer.parseInt(leggi(parametri, "smtp.porta").trim());
        utente = leggi(parametri, "smtp.utente").trim();
        password = leggi(parametri, "smtp.password");
        mittente = leggi(parametri, "smtp.mittente").trim();
        destinatario = leggi(parametri, "test.destinatario").trim();
    }

    /**
     * @brief Legge un parametro, oppure salta il test se manca o è vuoto.
     *
     * @param[in] parametri Parametri letti dal file.
     * @param[in] chiave Nome del parametro.
     * @return Il valore del parametro, non vuoto.
     */
    private static String leggi(Properties parametri, String chiave) {
        String valore = parametri.getProperty(chiave);
        Assumptions.assumeTrue(valore != null && !valore.trim().isEmpty(),
                "Parametro " + chiave + " mancante: prova con il server reale saltata");
        return valore;
    }

    /**
     * @brief ITC3.1 Test integrazione di PostaSmtp con il server SMTP reale – Invio di un
     *        messaggio reale tramite il server del gruppo (IS2, NF18).
     *
     * @par Test items
     * class PostaSmtp: costruttore, invia; class Messaggio: costruttore
     * @par Input
     * messaggio di prova con lettere accentate, indirizzato a test.destinatario.
     * @par Oracle
     * invia() termina senza eccezioni (il server ha accettato il messaggio).
     */
    @Test
    @Timeout(60)
    public void testInviaMessaggioReale() {
        PostaSmtp posta = new PostaSmtp(host, porta, utente, password, mittente);
        Messaggio messaggio = new Messaggio(destinatario, OGGETTO, CORPO);
        assertDoesNotThrow(() -> posta.invia(messaggio));
    }
}
