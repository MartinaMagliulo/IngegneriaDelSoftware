/**
 * @file InvioPreparatoTest.java
 * @brief Test di unità della classe InvioPreparato.
 * @author Massimiliano Spadoni
 * @date 14 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.notifiche;

import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.supporto.DatiDiProva;
import it.unisa.diem.isitfree.supporto.PostaFinta;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica che le e-mail preparate partano solo con invia() e che l'esito registri ogni destinatario.
 *
 * Usa una posta finta, che registra i messaggi invece di spedirli e può
 * simulare un indirizzo non raggiungibile.
 *
 * Casi di test: UTC41.1–UTC41.6 (modello della lezione 18).
 */
public class InvioPreparatoTest {

    private static final String ROSSI = "mario.rossi@unisa.it";
    private static final String BIANCHI = "anna.bianchi@unisa.it";

    private PostaFinta posta;
    private Messaggio perRossi;
    private Messaggio perBianchi;

    /**
     * @brief Prepara la posta finta e due messaggi per destinatari diversi.
     */
    @BeforeEach
    public void setUp() {
        posta = new PostaFinta();
        perRossi = new Messaggio(ROSSI, "Prenotazione confermata", "Corpo per Rossi");
        perBianchi = new Messaggio(BIANCHI, "Prenotazione cancellata", "Corpo per Bianchi");
    }

    /**
     * @brief UTC41.1 Test InvioPreparato – Invio vuoto (nessuna e-mail dovuta, FI6.7).
     *
     * @par Test items
     * class InvioPreparato: vuoto, isVuoto, getDestinatari, invia
     * @par Input
     * InvioPreparato.vuoto().
     * @par Oracle
     * isVuoto() vero, nessun destinatario; invia() restituisce un esito vuoto.
     */
    @Test
    public void testVuoto() {
        InvioPreparato invio = InvioPreparato.vuoto();
        assertTrue(invio.isVuoto());
        assertTrue(invio.getDestinatari().isEmpty());
        EsitoInvio esito = invio.invia();
        assertTrue(esito.getRaggiunti().isEmpty());
        assertTrue(esito.getNonRaggiunti().isEmpty());
    }

    /**
     * @brief UTC41.2 Test InvioPreparato – La preparazione non consegna nulla (FI6.11, NF18).
     *
     * @par Test items
     * class ServizioNotifiche: notificaInserimento; class InvioPreparato: isVuoto, getDestinatari
     * @par Input
     * notificaInserimento con una prenotazione futura di Rossi, senza chiamare invia().
     * @par Oracle
     * la posta non riceve messaggi; l'invio non è vuoto e ha Rossi come unico destinatario.
     */
    @Test
    public void testPreparazioneNonConsegna() {
        ServizioNotifiche servizio = new ServizioNotifiche(posta, new CompositoreMessaggi(),
                DatiDiProva.OROLOGIO);
        Prenotazione futura = DatiDiProva.prenotazione(DatiDiProva.aulaMagna(), DatiDiProva.rossi(),
                DatiDiProva.futuro(5, "09:00", "11:00"));

        InvioPreparato invio = servizio.notificaInserimento(Collections.singletonList(futura));

        assertTrue(posta.getRicevuti().isEmpty());
        assertFalse(invio.isVuoto());
        assertEquals(Collections.singletonList(ROSSI), invio.getDestinatari());
    }

    /**
     * @brief UTC41.3 Test InvioPreparato – Consegna riuscita (FI6.14).
     *
     * @par Test items
     * class InvioPreparato: costruttore, invia; class EsitoInvio: getRaggiunti, completo
     * @par Input
     * un messaggio per Rossi; invia().
     * @par Oracle
     * la posta ha inviato il messaggio; raggiunti = [ROSSI], esito completo.
     */
    @Test
    public void testInviaRiuscito() {
        InvioPreparato invio = new InvioPreparato(posta, Collections.singletonList(perRossi));
        EsitoInvio esito = invio.invia();
        assertEquals(Collections.singletonList(perRossi), posta.getInviati());
        assertEquals(Collections.singletonList(ROSSI), esito.getRaggiunti());
        assertTrue(esito.completo());
    }

    /**
     * @brief UTC41.4 Test InvioPreparato – Un indirizzo non raggiunto non ferma gli altri (FI6.12, FI6.13).
     *
     * @par Test items
     * class InvioPreparato: invia; class EsitoInvio: getRaggiunti, getNonRaggiunti, completo
     * @par Input
     * messaggi per Bianchi (non raggiungibile) e per Rossi, in quest'ordine; invia().
     * @par Oracle
     * entrambi i messaggi sono tentati; non raggiunti = [BIANCHI], raggiunti = [ROSSI].
     */
    @Test
    public void testInviaParziale() {
        posta.fallisciPer(BIANCHI);
        InvioPreparato invio = new InvioPreparato(posta, Arrays.asList(perBianchi, perRossi));
        EsitoInvio esito = invio.invia();
        assertEquals(2, posta.getRicevuti().size());
        assertEquals(Collections.singletonList(BIANCHI), esito.getNonRaggiunti());
        assertEquals(Collections.singletonList(ROSSI), esito.getRaggiunti());
        assertFalse(esito.completo());
    }

    /**
     * @brief UTC41.5 Test InvioPreparato – Le e-mail non si inviano due volte.
     *
     * @par Test items
     * class InvioPreparato: invia
     * @par Input
     * un messaggio per Rossi; invia() chiamato due volte.
     * @par Oracle
     * la seconda chiamata solleva IllegalStateException e la posta ha inviato un solo messaggio.
     */
    @Test
    public void testInviaDueVolte() {
        InvioPreparato invio = new InvioPreparato(posta, Collections.singletonList(perRossi));
        invio.invia();
        assertThrows(IllegalStateException.class, invio::invia);
        assertEquals(1, posta.getRicevuti().size());
    }

    /**
     * @brief UTC41.6 Test InvioPreparato – I messaggi sono copiati alla costruzione.
     *
     * @par Test items
     * class InvioPreparato: costruttore, getDestinatari
     * @par Input
     * lista con il messaggio per Rossi; dopo la costruzione vi si aggiunge quello per Bianchi.
     * @par Oracle
     * getDestinatari() = [ROSSI] e restituisce una lista non modificabile.
     */
    @Test
    public void testCopiaDeiMessaggi() {
        List<Messaggio> messaggi = new ArrayList<>(Collections.singletonList(perRossi));
        InvioPreparato invio = new InvioPreparato(posta, messaggi);
        messaggi.add(perBianchi);
        assertEquals(Collections.singletonList(ROSSI), invio.getDestinatari());
        assertThrows(UnsupportedOperationException.class, () -> invio.getDestinatari().add(BIANCHI));
    }
}
