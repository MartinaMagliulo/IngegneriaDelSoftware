/**
 * @file ServizioNotificheTest.java
 * @brief Test di unità della classe ServizioNotifiche.
 * @author Daniele Iannone
 * @date 13 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.notifiche;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.PeriodoIndisponibilita;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.supporto.DatiDiProva;
import it.unisa.diem.isitfree.supporto.PostaFinta;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica le decisioni sulle notifiche: quante e-mail, a chi, in che ordine, quando non inviarne.
 *
 * Usa il compositore reale, una posta finta e l'orologio fermo su mercoledì
 * 09/12/2026 ore 09:00.
 *
 * Casi di test: UTC27.1–UTC27.18 (modello della lezione 18).
 */
public class ServizioNotificheTest {

    private static final String ROSSI = "mario.rossi@unisa.it";
    private static final String BIANCHI = "anna.bianchi@unisa.it";

    private PostaFinta posta;
    private ServizioNotifiche servizio;
    private Aula magna;
    private Docente rossi;
    private Docente bianchi;
    /** Rossi, Aula Magna, lunedì 14/12/2026 09:00-11:00. */
    private Prenotazione futura;

    /**
     * @brief Prepara il servizio con la posta finta e una prenotazione futura di Rossi.
     */
    @BeforeEach
    public void setUp() {
        posta = new PostaFinta();
        servizio = new ServizioNotifiche(posta, new CompositoreMessaggi(), DatiDiProva.OROLOGIO);
        magna = DatiDiProva.aulaMagna();
        rossi = DatiDiProva.rossi();
        bianchi = DatiDiProva.bianchi();
        futura = DatiDiProva.prenotazione(magna, rossi, DatiDiProva.futuro(5, "09:00", "11:00"));
    }

    // ------------------------------------------------------------ inserimento

    /**
     * @brief UTC27.1 Test ServizioNotifiche – Conferma di una prenotazione singola (FI6.1).
     *
     * @par Test items
     * class ServizioNotifiche: notificaInserimento; class EsitoInvio: getRaggiunti, completo
     * @par Input
     * [futura].
     * @par Oracle
     * una e-mail a Rossi; esito con Rossi tra i raggiunti.
     */
    @Test
    public void testNotificaInserimentoSingola() {
        EsitoInvio esito = servizio.notificaInserimento(Collections.singletonList(futura)).invia();
        assertEquals(Collections.singletonList(ROSSI), posta.getDestinatari());
        assertEquals(Collections.singletonList(ROSSI), esito.getRaggiunti());
        assertTrue(esito.completo());
    }

    /**
     * @brief UTC27.2 Test ServizioNotifiche – Conferma di una serie: una sola e-mail (FI6.2).
     *
     * @par Test items
     * class ServizioNotifiche: notificaInserimento; class Messaggio: getCorpo; class
     * EsitoInvio: getRaggiunti
     * @par Input
     * tre occorrenze.
     * @par Oracle
     * una e-mail a Rossi con le tre date.
     */
    @Test
    public void testNotificaInserimentoSerie() {
        List<Prenotazione> serie = DatiDiProva.occorrenze(magna, rossi,
                DatiDiProva.futuro(5, "11:00", "13:00"), DatiDiProva.OGGI.plusDays(19));
        EsitoInvio esito = servizio.notificaInserimento(serie).invia();
        assertEquals(1, posta.getInviati().size());
        String corpo = posta.getInviati().get(0).getCorpo();
        assertTrue(corpo.contains("14/12/2026") && corpo.contains("21/12/2026")
                && corpo.contains("28/12/2026"));
        assertEquals(Collections.singletonList(ROSSI), esito.getRaggiunti());
    }

    /**
     * @brief UTC27.3 Test ServizioNotifiche – Invio non riuscito (FI6.12, FI6.13).
     *
     * @par Test items
     * class ServizioNotifiche: notificaInserimento; class EsitoInvio: getNonRaggiunti,
     * getRaggiunti, completo
     * @par Input
     * posta che fallisce per Rossi.
     * @par Oracle
     * nessuna eccezione; Rossi tra i non raggiunti.
     */
    @Test
    public void testNotificaInserimentoInvioNonRiuscito() {
        posta.fallisciPer(ROSSI);
        EsitoInvio esito = servizio.notificaInserimento(Collections.singletonList(futura)).invia();
        assertEquals(Collections.singletonList(ROSSI), esito.getNonRaggiunti());
        assertTrue(esito.getRaggiunti().isEmpty());
        assertFalse(esito.completo());
    }

    // --------------------------------------------------------------- modifica

    /**
     * @brief UTC27.4 Test ServizioNotifiche – Modifica senza cambio di docente (FI6.3).
     *
     * @par Test items
     * class ServizioNotifiche: notificaModifica; class EsitoInvio: getRaggiunti
     * @par Input
     * futura, precedente Rossi.
     * @par Oracle
     * una sola e-mail, a Rossi.
     */
    @Test
    public void testNotificaModificaStessoDocente() {
        EsitoInvio esito = servizio.notificaModifica(futura, rossi).invia();
        assertEquals(Collections.singletonList(ROSSI), posta.getDestinatari());
        assertEquals(Collections.singletonList(ROSSI), esito.getRaggiunti());
    }

    /**
     * @brief UTC27.5 Test ServizioNotifiche – Stesso docente con e-mail scritta in maiuscolo
     *        (valore limite di equals).
     *
     * @par Test items
     * class ServizioNotifiche: notificaModifica
     * @par Input
     * precedente "MARIO.ROSSI@unisa.it".
     * @par Oracle
     * una sola e-mail.
     */
    @Test
    public void testNotificaModificaStessoDocenteMaiuscole() {
        Docente stesso = DatiDiProva.docente("MARIO.ROSSI@unisa.it", "Mario", "Rossi");
        servizio.notificaModifica(futura, stesso).invia();
        assertEquals(1, posta.getInviati().size());
    }

    /**
     * @brief UTC27.6 Test ServizioNotifiche – Cambio di docente: due e-mail (FI6.3, FI6.4).
     *
     * @par Test items
     * class ServizioNotifiche: notificaModifica; class Messaggio: getOggetto; class EsitoInvio:
     * getRaggiunti
     * @par Input
     * futura (ora di Rossi), precedente Bianchi.
     * @par Oracle
     * prima Rossi (dati aggiornati), poi Bianchi (non più assegnata); esito con i due indirizzi
     * nello stesso ordine.
     */
    @Test
    public void testNotificaModificaDocenteCambiato() {
        EsitoInvio esito = servizio.notificaModifica(futura, bianchi).invia();
        assertEquals(Arrays.asList(ROSSI, BIANCHI), posta.getDestinatari());
        assertTrue(posta.getInviati().get(0).getOggetto().startsWith("Prenotazione modificata"));
        assertTrue(posta.getInviati().get(1).getOggetto().startsWith("Prenotazione non più assegnata"));
        assertEquals(Arrays.asList(ROSSI, BIANCHI), esito.getRaggiunti());
    }

    /**
     * @brief UTC27.7 Test ServizioNotifiche – Il primo invio fallisce, il secondo parte
     *        comunque.
     *
     * @par Test items
     * class ServizioNotifiche: notificaModifica; class EsitoInvio: getNonRaggiunti,
     * getRaggiunti
     * @par Input
     * cambio di docente, posta che fallisce per Rossi.
     * @par Oracle
     * Rossi non raggiunto, Bianchi raggiunto.
     */
    @Test
    public void testNotificaModificaPrimoInvioNonRiuscito() {
        posta.fallisciPer(ROSSI);
        EsitoInvio esito = servizio.notificaModifica(futura, bianchi).invia();
        assertEquals(Collections.singletonList(ROSSI), esito.getNonRaggiunti());
        assertEquals(Collections.singletonList(BIANCHI), esito.getRaggiunti());
        assertEquals(2, posta.getRicevuti().size());
    }

    // ---------------------------------------------------------- cancellazione

    /**
     * @brief UTC27.8 Test ServizioNotifiche – Cancellazione di una prenotazione futura (FI6.5).
     *
     * @par Test items
     * class ServizioNotifiche: notificaCancellazione; class Messaggio: getOggetto; class
     * EsitoInvio: getRaggiunti
     * @par Input
     * [futura].
     * @par Oracle
     * una e-mail di cancellazione a Rossi.
     */
    @Test
    public void testNotificaCancellazioneFutura() {
        EsitoInvio esito = servizio.notificaCancellazione(Collections.singletonList(futura)).invia();
        assertEquals(Collections.singletonList(ROSSI), posta.getDestinatari());
        assertTrue(posta.getInviati().get(0).getOggetto().startsWith("Prenotazione cancellata"));
        assertEquals(Collections.singletonList(ROSSI), esito.getRaggiunti());
    }

    /**
     * @brief UTC27.9 Test ServizioNotifiche – Cancellazione di una prenotazione passata
     *        (FI6.7).
     *
     * @par Test items
     * class ServizioNotifiche: notificaCancellazione; class EsitoInvio: getRaggiunti,
     * getNonRaggiunti, completo
     * @par Input
     * prenotazione di lunedì 07/12/2026.
     * @par Oracle
     * nessuna e-mail; esito vuoto e completo.
     */
    @Test
    public void testNotificaCancellazionePassata() {
        Prenotazione passata = DatiDiProva.prenotazione(magna, rossi,
                DatiDiProva.passato(2, "09:00", "11:00"));
        EsitoInvio esito = servizio.notificaCancellazione(Collections.singletonList(passata)).invia();
        assertTrue(posta.getRicevuti().isEmpty());
        assertTrue(esito.getRaggiunti().isEmpty());
        assertTrue(esito.getNonRaggiunti().isEmpty());
        assertTrue(esito.completo());
    }

    /**
     * @brief UTC27.10 Test ServizioNotifiche – Prenotazione già iniziata oggi (FI6.7).
     *
     * @par Test items
     * class ServizioNotifiche: notificaCancellazione
     * @par Input
     * oggi 08:00-10:00, adesso 09:00.
     * @par Oracle
     * nessuna e-mail.
     */
    @Test
    public void testNotificaCancellazioneGiaIniziata() {
        Prenotazione iniziata = DatiDiProva.prenotazione(magna, rossi,
                DatiDiProva.oggi("08:00", "10:00"));
        servizio.notificaCancellazione(Collections.singletonList(iniziata)).invia();
        assertTrue(posta.getRicevuti().isEmpty());
    }

    /**
     * @brief UTC27.11 Test ServizioNotifiche – Prenotazione che inizia esattamente adesso
     *        (valore limite).
     *
     * @par Test items
     * class ServizioNotifiche: notificaCancellazione
     * @par Input
     * oggi 09:00-10:00, adesso 09:00.
     * @par Oracle
     * non è iniziata, quindi una e-mail.
     */
    @Test
    public void testNotificaCancellazioneInizioUgualeAdesso() {
        Prenotazione adesso = DatiDiProva.prenotazione(magna, rossi,
                DatiDiProva.oggi("09:00", "10:00"));
        servizio.notificaCancellazione(Collections.singletonList(adesso)).invia();
        assertEquals(Collections.singletonList(ROSSI), posta.getDestinatari());
    }

    /**
     * @brief UTC27.12 Test ServizioNotifiche – Più occorrenze, alcune passate: una e-mail con
     *        le sole date future.
     *
     * @par Test items
     * class ServizioNotifiche: notificaCancellazione; class Messaggio: getCorpo
     * @par Input
     * occorrenze del 02/12 (passata), 09/12 alle 08:00 (iniziata), 16/12 e 23/12.
     * @par Oracle
     * una e-mail a Rossi con 16/12 e 23/12, senza le date trascorse.
     */
    @Test
    public void testNotificaCancellazioneEscludeTrascorse() {
        List<Prenotazione> serie = DatiDiProva.occorrenze(magna, rossi,
                DatiDiProva.passato(7, "08:00", "10:00"), DatiDiProva.OGGI.plusDays(14));
        servizio.notificaCancellazione(serie).invia();
        assertEquals(1, posta.getInviati().size());
        String corpo = posta.getInviati().get(0).getCorpo();
        assertTrue(corpo.contains("16/12/2026") && corpo.contains("23/12/2026"));
        assertFalse(corpo.contains("02/12/2026"));
        assertFalse(corpo.contains("09/12/2026"));
    }

    /**
     * @brief UTC27.13 Test ServizioNotifiche – Raggruppamento per docente (FI6.6).
     *
     * @par Test items
     * class ServizioNotifiche: notificaCancellazione; class Prenotazione: costruttore,
     * aggiornaDa, getId, getTipo, getDenominazione, getIntervallo; class Messaggio: getCorpo;
     * class EsitoInvio: getRaggiunti
     * @par Input
     * tre occorrenze, la seconda riassegnata a Bianchi.
     * @par Oracle
     * due e-mail, prima Bianchi poi Rossi (ordine per cognome); quella di Rossi con le sue due
     * date, quella di Bianchi con la sua.
     */
    @Test
    public void testNotificaCancellazioneRaggruppaPerDocente() throws DatiNonValidiException {
        List<Prenotazione> serie = DatiDiProva.occorrenze(magna, rossi,
                DatiDiProva.futuro(5, "11:00", "13:00"), DatiDiProva.OGGI.plusDays(19));
        Prenotazione seconda = serie.get(1);
        seconda.aggiornaDa(new Prenotazione(seconda.getId(), magna, bianchi,
                seconda.getTipo(), seconda.getDenominazione(), seconda.getIntervallo(), null));
        EsitoInvio esito = servizio.notificaCancellazione(serie).invia();
        assertEquals(Arrays.asList(BIANCHI, ROSSI), posta.getDestinatari());
        String perBianchi = posta.getInviati().get(0).getCorpo();
        String perRossi = posta.getInviati().get(1).getCorpo();
        assertTrue(perBianchi.contains("21/12/2026"));
        assertFalse(perBianchi.contains("14/12/2026"));
        assertTrue(perRossi.contains("14/12/2026") && perRossi.contains("28/12/2026"));
        assertFalse(perRossi.contains("21/12/2026"));
        assertEquals(Arrays.asList(BIANCHI, ROSSI), esito.getRaggiunti());
    }

    /**
     * @brief UTC27.14 Test ServizioNotifiche – Lista vuota (valore limite).
     *
     * @par Test items
     * class ServizioNotifiche: notificaCancellazione; class EsitoInvio: getRaggiunti, completo
     * @par Input
     * lista vuota.
     * @par Oracle
     * nessuna e-mail, esito vuoto.
     */
    @Test
    public void testNotificaCancellazioneListaVuota() {
        EsitoInvio esito = servizio.notificaCancellazione(new ArrayList<Prenotazione>()).invia();
        assertTrue(posta.getRicevuti().isEmpty());
        assertTrue(esito.getRaggiunti().isEmpty());
        assertTrue(esito.completo());
    }

    // ------------------------------------------------------------------ avviso

    /**
     * @brief UTC27.15 Test ServizioNotifiche – Avviso di perdita di strumentazione: una e-mail
     *        per docente (FI6.9).
     *
     * @par Test items
     * class ServizioNotifiche: inviaAvvisoStrumentazione; class AvvisoStrumentazione:
     * costruttore; class Messaggio: getCorpo; class EsitoInvio: getRaggiunti
     * @par Input
     * avviso con due prenotazioni di Rossi e una di Bianchi.
     * @par Oracle
     * due e-mail, Bianchi poi Rossi; ognuna con le sole prenotazioni del destinatario.
     */
    @Test
    public void testInviaAvvisoStrumentazione() {
        Prenotazione rossiTardi = DatiDiProva.prenotazione(magna, rossi,
                DatiDiProva.futuro(12, "09:00", "11:00"));
        Prenotazione diBianchi = DatiDiProva.prenotazione(magna, bianchi,
                DatiDiProva.futuro(6, "09:00", "11:00"));
        AvvisoStrumentazione avviso = new AvvisoStrumentazione(magna,
                EnumSet.of(Dotazione.PROIETTORE), Arrays.asList(futura, rossiTardi, diBianchi));
        EsitoInvio esito = servizio.inviaAvvisoStrumentazione(avviso);
        assertEquals(Arrays.asList(BIANCHI, ROSSI), posta.getDestinatari());
        String perBianchi = posta.getInviati().get(0).getCorpo();
        String perRossi = posta.getInviati().get(1).getCorpo();
        assertTrue(perBianchi.contains("15/12/2026") && !perBianchi.contains("14/12/2026"));
        assertTrue(perRossi.contains("14/12/2026") && perRossi.contains("21/12/2026"));
        assertFalse(perRossi.contains("15/12/2026"));
        assertEquals(Arrays.asList(BIANCHI, ROSSI), esito.getRaggiunti());
    }

    /**
     * @brief UTC27.16 Test ServizioNotifiche – Avviso con un docente non raggiungibile.
     *
     * @par Test items
     * class ServizioNotifiche: inviaAvvisoStrumentazione; class AvvisoStrumentazione:
     * costruttore; class EsitoInvio: getNonRaggiunti, getRaggiunti
     * @par Input
     * posta che fallisce per Bianchi.
     * @par Oracle
     * Bianchi non raggiunto, Rossi raggiunto.
     */
    @Test
    public void testInviaAvvisoDocenteNonRaggiunto() {
        Prenotazione diBianchi = DatiDiProva.prenotazione(magna, bianchi,
                DatiDiProva.futuro(6, "09:00", "11:00"));
        AvvisoStrumentazione avviso = new AvvisoStrumentazione(magna,
                EnumSet.of(Dotazione.PROIETTORE), Arrays.asList(futura, diBianchi));
        posta.fallisciPer(BIANCHI);
        EsitoInvio esito = servizio.inviaAvvisoStrumentazione(avviso);
        assertEquals(Collections.singletonList(BIANCHI), esito.getNonRaggiunti());
        assertEquals(Collections.singletonList(ROSSI), esito.getRaggiunti());
    }

    // -------------------------------------------------- nuova strumentazione

    /**
     * @brief UTC27.17 Test ServizioNotifiche – Avviso di nuova strumentazione: una e-mail per
     *        docente (UC18; FI6.15, FI6.16).
     *
     * @par Test items
     * class ServizioNotifiche: inviaAvvisoStrumentazione; class AvvisoStrumentazione:
     * costruttore; class EsitoInvio: getRaggiunti; class Messaggio: getOggetto, getCorpo
     * @par Input
     * avviso di tipo AGGIUNTA per Aula Magna con computer aggiunto, due prenotazioni future di
     * Rossi e una futura di Bianchi.
     * @par Oracle
     * due e-mail, prima a Bianchi poi a Rossi; oggetto di nuova strumentazione; ciascuna elenca
     * solo le prenotazioni del destinatario.
     */
    @Test
    public void testInviaAvvisoNuovaStrumentazione() {
        Prenotazione secondaRossi = DatiDiProva.prenotazione(magna, rossi, DatiDiProva.futuro(12, "09:00", "11:00"));
        Prenotazione futuraBianchi = DatiDiProva.prenotazione(magna, bianchi,
                DatiDiProva.futuro(6, "14:00", "16:00"));
        AvvisoStrumentazione avviso = new AvvisoStrumentazione(magna,
                AvvisoStrumentazione.Tipo.AGGIUNTA, EnumSet.of(Dotazione.COMPUTER),
                Arrays.asList(secondaRossi, futura, futuraBianchi));
        EsitoInvio esito = servizio.inviaAvvisoStrumentazione(avviso);
        assertEquals(Arrays.asList(BIANCHI, ROSSI), posta.getDestinatari());
        assertEquals(Arrays.asList(BIANCHI, ROSSI), esito.getRaggiunti());
        String corpoBianchi = posta.getInviati().get(0).getCorpo();
        String corpoRossi = posta.getInviati().get(1).getCorpo();
        assertEquals("Avviso: nuova strumentazione nell'aula E2-001", posta.getInviati().get(1).getOggetto());
        assertTrue(corpoBianchi.contains("15/12/2026") && !corpoBianchi.contains("14/12/2026"));
        assertTrue(corpoRossi.contains("14/12/2026") && corpoRossi.contains("21/12/2026"));
    }

    /**
     * @brief UTC27.18 Test ServizioNotifiche – Avviso di nuova strumentazione con un docente non
     *        raggiungibile.
     *
     * @par Test items
     * class ServizioNotifiche: inviaAvvisoStrumentazione; class AvvisoStrumentazione:
     * costruttore; class EsitoInvio: getNonRaggiunti, getRaggiunti
     * @par Input
     * avviso di tipo AGGIUNTA; posta che fallisce per Rossi.
     * @par Oracle
     * Rossi non raggiunto, Bianchi raggiunto.
     */
    @Test
    public void testInviaAvvisoNuovaStrumentazioneDocenteNonRaggiunto() {
        Prenotazione futuraBianchi = DatiDiProva.prenotazione(magna, bianchi,
                DatiDiProva.futuro(6, "14:00", "16:00"));
        AvvisoStrumentazione avviso = new AvvisoStrumentazione(magna,
                AvvisoStrumentazione.Tipo.AGGIUNTA, EnumSet.of(Dotazione.COMPUTER),
                Arrays.asList(futura, futuraBianchi));
        posta.fallisciPer(ROSSI);
        EsitoInvio esito = servizio.inviaAvvisoStrumentazione(avviso);
        assertEquals(Collections.singletonList(ROSSI), esito.getNonRaggiunti());
        assertEquals(Collections.singletonList(BIANCHI), esito.getRaggiunti());
    }

    // ----------------------------- cancellazione aula e indisponibilità (UC3, UC19)

    /**
     * @brief UTC27.19 Test ServizioNotifiche – Notifica di cancellazione per «Aula Cancellata» (UC3, FI6.18).
     */
    @Test
    public void testNotificaCancellazioneAula() {
        Prenotazione passata = DatiDiProva.prenotazione(magna, rossi, DatiDiProva.passato(2, "09:00", "11:00"));
        Prenotazione futuraBianchi = DatiDiProva.prenotazione(magna, bianchi,
                DatiDiProva.futuro(6, "14:00", "16:00"));
        EsitoInvio esito = servizio.notificaCancellazioneAula(
                Arrays.asList(passata, futura, futuraBianchi)).invia();
        assertEquals(Arrays.asList(BIANCHI, ROSSI), posta.getDestinatari());
        assertEquals(Arrays.asList(BIANCHI, ROSSI), esito.getRaggiunti());
        assertTrue(posta.getInviati().get(0).getCorpo().contains("Aula Cancellata"));
        assertTrue(posta.getInviati().get(1).getCorpo().contains("Aula Cancellata"));
        assertFalse(posta.getInviati().get(1).getCorpo().contains("07/12/2026"));
    }

    /**
     * @brief UTC27.20 Test ServizioNotifiche – Notifica automatica di indisponibilità temporanea (UC19, FI6.19).
     */
    @Test
    public void testNotificaIndisponibilitaAula() throws Exception {
        PeriodoIndisponibilita periodo = new PeriodoIndisponibilita(
                LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 20));
        Prenotazione passata = DatiDiProva.prenotazione(magna, bianchi, DatiDiProva.passato(2, "09:00", "11:00"));
        EsitoInvio esito = servizio.notificaIndisponibilitaAula(
                magna, periodo, Arrays.asList(passata, futura)).invia();
        assertEquals(Collections.singletonList(ROSSI), posta.getDestinatari());
        assertEquals(Collections.singletonList(ROSSI), esito.getRaggiunti());
        String corpo = posta.getInviati().get(0).getCorpo();
        assertTrue(corpo.contains("Aula non disponibile tra 14/12/2026 e 20/12/2026"));
        assertTrue(corpo.contains("timeout"));
    }

    /**
     * @brief UTC27.21 Test ServizioNotifiche – Notifica di ritorno alla disponibilità alla scadenza: include i docenti con prenotazioni ricadute nel periodo scaduto (UC19, FI6.20).
     */
    @Test
    public void testNotificaAulaDisponibileAllaScadenza() throws Exception {
        PeriodoIndisponibilita periodo = new PeriodoIndisponibilita(
                LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 16));
        Clock dopoScadenza = Clock.fixed(Instant.parse("2026-12-17T08:00:00Z"), ZoneOffset.UTC);
        ServizioNotifiche servizioDopo = new ServizioNotifiche(posta, new CompositoreMessaggi(), dopoScadenza);
        Prenotazione vecchia = DatiDiProva.prenotazione(magna, bianchi, DatiDiProva.passato(2, "09:00", "11:00"));
        EsitoInvio esito = servizioDopo.notificaAulaDisponibile(
                magna, periodo, Arrays.asList(vecchia, futura)).invia();
        assertEquals(Collections.singletonList(ROSSI), posta.getDestinatari());
        assertEquals(Collections.singletonList(ROSSI), esito.getRaggiunti());
        assertTrue(posta.getInviati().get(0).getCorpo().contains("tornata nuovamente disponibile"));
    }
}
