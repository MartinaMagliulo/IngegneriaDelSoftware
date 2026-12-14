/**
 * @file CompositoreMessaggiTest.java
 * @brief Test di unità della classe CompositoreMessaggi.
 * @author Daniele Iannone
 * @date 13 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.notifiche;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.PeriodoIndisponibilita;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.dominio.TipoAttivita;
import it.unisa.diem.isitfree.supporto.DatiDiProva;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica destinatario, oggetto e contenuto delle e-mail: aula, tipo, denominazione, date e orari formattati.
 *
 * Casi di test: UTC26.1–UTC26.11 (modello della lezione 18).
 */
public class CompositoreMessaggiTest {

    private static final String DESCRIZIONE_MAGNA = "E2-001 – Aula Magna, edificio E2, piano 0";
    private static final String FIRMA = "Segreteria didattica – Dipartimento DIEM";

    private CompositoreMessaggi compositore;
    private Aula magna;
    private Docente rossi;
    private Docente bianchi;
    /** Rossi, Aula Magna, lunedì 14/12/2026 09:05-11:00, Esame «Analisi Matematica I». */
    private Prenotazione singola;
    /** Occorrenze di Rossi nell'Aula Magna: 14/12, 21/12 e 28/12/2026, 11:00-13:00. */
    private List<Prenotazione> serie;

    /**
     * @brief Prepara il compositore, una prenotazione singola e una serie di tre occorrenze.
     */
    @BeforeEach
    public void setUp() {
        compositore = new CompositoreMessaggi();
        magna = DatiDiProva.aulaMagna();
        rossi = DatiDiProva.rossi();
        bianchi = DatiDiProva.bianchi();
        singola = DatiDiProva.prenotazione(magna, rossi, TipoAttivita.ESAME, "Analisi Matematica I",
                DatiDiProva.futuro(5, "09:05", "11:00"), null);
        serie = DatiDiProva.occorrenze(magna, rossi, DatiDiProva.futuro(5, "11:00", "13:00"),
                DatiDiProva.OGGI.plusDays(19));
    }

    /**
     * @brief Verifica che un testo contenga tutte le parti indicate.
     *
     * @param[in] testo Testo da esaminare.
     * @param[in] parti Parti che devono comparire.
     */
    private static void assertContiene(String testo, String... parti) {
        for (String parte : parti) {
            assertTrue(testo.contains(parte), "Manca «" + parte + "» in:\n" + testo);
        }
    }

    /**
     * @brief Verifica che le parti compaiano nel testo nell'ordine indicato.
     *
     * @param[in] testo Testo da esaminare.
     * @param[in] parti Parti in ordine di comparsa.
     */
    private static void assertInOrdine(String testo, String... parti) {
        int posizione = -1;
        for (String parte : parti) {
            int trovata = testo.indexOf(parte, posizione + 1);
            assertTrue(trovata > posizione, "«" + parte + "» fuori ordine in:\n" + testo);
            posizione = trovata;
        }
    }

    /**
     * @brief UTC26.1 Test CompositoreMessaggi – Conferma di una prenotazione singola (FI6.1).
     *
     * @par Test items
     * class CompositoreMessaggi: confermaInserimento; class Messaggio: getDestinatario,
     * getOggetto, getCorpo
     * @par Input
     * [singola].
     * @par Oracle
     * destinatario Rossi; oggetto con codice e data; corpo con saluto, aula, tipo,
     * denominazione, data e orari nel formato gg/mm/aaaa e hh:mm, firma.
     */
    @Test
    public void testConfermaInserimentoSingola() {
        Messaggio m = compositore.confermaInserimento(Collections.singletonList(singola));
        assertEquals("mario.rossi@unisa.it", m.getDestinatario());
        assertEquals("Conferma prenotazione – E2-001 – 14/12/2026", m.getOggetto());
        assertContiene(m.getCorpo(), "Gentile prof. Mario Rossi,", DESCRIZIONE_MAGNA, "Esame",
                "Analisi Matematica I", "14/12/2026", "09:05", "11:00", FIRMA);
    }

    /**
     * @brief UTC26.2 Test CompositoreMessaggi – Conferma di una serie: un solo messaggio con
     *        tutte le date (FI6.2).
     *
     * @par Test items
     * class CompositoreMessaggi: confermaInserimento; class Messaggio: getDestinatario,
     * getOggetto, getCorpo
     * @par Input
     * tre occorrenze.
     * @par Oracle
     * oggetto «Conferma prenotazione ricorrente – E2-001»; corpo con aula, tipo, denominazione,
     * orario e le tre date in ordine.
     */
    @Test
    public void testConfermaInserimentoSerie() {
        Messaggio m = compositore.confermaInserimento(serie);
        assertEquals("mario.rossi@unisa.it", m.getDestinatario());
        assertEquals("Conferma prenotazione ricorrente – E2-001", m.getOggetto());
        assertContiene(m.getCorpo(), DESCRIZIONE_MAGNA, "Lezione", DatiDiProva.DENOMINAZIONE,
                "11:00", "13:00", "(3)");
        assertInOrdine(m.getCorpo(), "14/12/2026", "21/12/2026", "28/12/2026");
    }

    /**
     * @brief UTC26.3 Test CompositoreMessaggi – Serie con una sola occorrenza (termine uguale
     *        alla data iniziale).
     *
     * @par Test items
     * class CompositoreMessaggi: confermaInserimento; class Messaggio: getOggetto, getCorpo
     * @par Input
     * una occorrenza di una serie.
     * @par Oracle
     * oggetto della prenotazione ricorrente, una data.
     */
    @Test
    public void testConfermaInserimentoSerieUnaOccorrenza() {
        List<Prenotazione> una = DatiDiProva.occorrenze(magna, rossi,
                DatiDiProva.futuro(5, "11:00", "13:00"), DatiDiProva.OGGI.plusDays(5));
        Messaggio m = compositore.confermaInserimento(una);
        assertEquals("Conferma prenotazione ricorrente – E2-001", m.getOggetto());
        assertContiene(m.getCorpo(), "14/12/2026", "(1)");
    }

    /**
     * @brief UTC26.4 Test CompositoreMessaggi – Dati aggiornati di una prenotazione modificata
     *        (FI6.3).
     *
     * @par Test items
     * class CompositoreMessaggi: aggiornamento; class Messaggio: getDestinatario, getOggetto,
     * getCorpo
     * @par Input
     * singola.
     * @par Oracle
     * destinatario Rossi, oggetto «Prenotazione modificata – E2-001 – 14/12/2026», corpo con i
     * dati e senza la nota sulle serie.
     */
    @Test
    public void testAggiornamento() {
        Messaggio m = compositore.aggiornamento(singola);
        assertEquals("mario.rossi@unisa.it", m.getDestinatario());
        assertEquals("Prenotazione modificata – E2-001 – 14/12/2026", m.getOggetto());
        assertContiene(m.getCorpo(), "Gentile prof. Mario Rossi,", DESCRIZIONE_MAGNA, "Esame",
                "Analisi Matematica I", "14/12/2026", "09:05", "11:00");
        assertFalse(m.getCorpo().contains("ricorrente"));
    }

    /**
     * @brief UTC26.5 Test CompositoreMessaggi – Modifica di un'occorrenza di una serie (FI4.9).
     *
     * @par Test items
     * class CompositoreMessaggi: aggiornamento; class Messaggio: getOggetto, getCorpo
     * @par Input
     * seconda occorrenza.
     * @par Oracle
     * il corpo precisa che le altre date non cambiano.
     */
    @Test
    public void testAggiornamentoOccorrenzaSerie() {
        Messaggio m = compositore.aggiornamento(serie.get(1));
        assertEquals("Prenotazione modificata – E2-001 – 21/12/2026", m.getOggetto());
        assertContiene(m.getCorpo(), "21/12/2026", "solo questa data", "ricorrente");
    }

    /**
     * @brief UTC26.6 Test CompositoreMessaggi – E-mail al docente precedente (FI6.4).
     *
     * @par Test items
     * class CompositoreMessaggi: riassegnazione; class Messaggio: getDestinatario, getOggetto,
     * getCorpo
     * @par Input
     * singola (ora di Rossi), precedente Bianchi.
     * @par Oracle
     * destinatario Bianchi, oggetto «Prenotazione non più assegnata – …», corpo con nome del
     * nuovo docente ma non la sua e-mail.
     */
    @Test
    public void testRiassegnazione() {
        Messaggio m = compositore.riassegnazione(singola, bianchi);
        assertEquals("anna.bianchi@unisa.it", m.getDestinatario());
        assertEquals("Prenotazione non più assegnata – E2-001 – 14/12/2026", m.getOggetto());
        assertContiene(m.getCorpo(), "Gentile prof. Anna Bianchi,", "Mario Rossi",
                DESCRIZIONE_MAGNA, "Analisi Matematica I", "14/12/2026", "09:05");
        assertFalse(m.getCorpo().contains("mario.rossi@unisa.it"));
    }

    /**
     * @brief UTC26.7 Test CompositoreMessaggi – Cancellazione di una prenotazione (FI6.5).
     *
     * @par Test items
     * class CompositoreMessaggi: cancellazione; class Messaggio: getDestinatario, getOggetto,
     * getCorpo
     * @par Input
     * Rossi, [singola].
     * @par Oracle
     * oggetto «Prenotazione cancellata – E2-001 – 14/12/2026», dati nel corpo.
     */
    @Test
    public void testCancellazioneSingola() {
        Messaggio m = compositore.cancellazione(rossi, Collections.singletonList(singola));
        assertEquals("mario.rossi@unisa.it", m.getDestinatario());
        assertEquals("Prenotazione cancellata – E2-001 – 14/12/2026", m.getOggetto());
        assertContiene(m.getCorpo(), "Gentile prof. Mario Rossi,", DESCRIZIONE_MAGNA, "Esame",
                "Analisi Matematica I", "14/12/2026", "09:05", "11:00", FIRMA);
    }

    /**
     * @brief UTC26.8 Test CompositoreMessaggi – Cancellazione di più occorrenze: un solo
     *        messaggio (FI6.6).
     *
     * @par Test items
     * class CompositoreMessaggi: cancellazione; class Messaggio: getOggetto, getCorpo
     * @par Input
     * Rossi, seconda e terza occorrenza.
     * @par Oracle
     * oggetto «Prenotazioni cancellate – E2-001», le due date in ordine, non la prima.
     */
    @Test
    public void testCancellazionePiuDate() {
        Messaggio m = compositore.cancellazione(rossi, serie.subList(1, 3));
        assertEquals("Prenotazioni cancellate – E2-001", m.getOggetto());
        assertContiene(m.getCorpo(), DESCRIZIONE_MAGNA, DatiDiProva.DENOMINAZIONE, "11:00", "13:00");
        assertInOrdine(m.getCorpo(), "21/12/2026", "28/12/2026");
        assertFalse(m.getCorpo().contains("14/12/2026"));
    }

    /**
     * @brief UTC26.9 Test CompositoreMessaggi – Avviso di perdita di strumentazione (FI6.9).
     *
     * @par Test items
     * class CompositoreMessaggi: perditaStrumentazione; class AvvisoStrumentazione:
     * costruttore; class Messaggio: getDestinatario, getOggetto, getCorpo
     * @par Input
     * avviso con proiettore e impianto audio rimossi e prenotazioni di Rossi e Bianchi; docente
     * Rossi.
     * @par Oracle
     * oggetto con il codice, corpo con le dotazioni rimosse e le sole prenotazioni di Rossi.
     */
    @Test
    public void testPerditaStrumentazione() {
        Prenotazione diBianchi = DatiDiProva.prenotazione(magna, bianchi, TipoAttivita.SEMINARIO,
                "Seminario di Robotica", DatiDiProva.futuro(6, "15:00", "17:00"), null);
        AvvisoStrumentazione avviso = new AvvisoStrumentazione(magna,
                EnumSet.of(Dotazione.PROIETTORE, Dotazione.IMPIANTO_AUDIO),
                Arrays.asList(diBianchi, singola));
        Messaggio m = compositore.perditaStrumentazione(avviso, rossi);
        assertEquals("mario.rossi@unisa.it", m.getDestinatario());
        assertEquals("Avviso: strumentazione rimossa dall'aula E2-001", m.getOggetto());
        assertContiene(m.getCorpo(), "Gentile prof. Mario Rossi,", DESCRIZIONE_MAGNA, "Proiettore",
                "Impianto audio", "14/12/2026", "09:05", "Analisi Matematica I");
        assertFalse(m.getCorpo().contains("Seminario di Robotica"));
        assertFalse(m.getCorpo().contains("15/12/2026"));
    }

    /**
     * @brief UTC26.10 Test CompositoreMessaggi – Piano negativo nella descrizione dell'aula
     *        (valore limite).
     *
     * @par Test items
     * class CompositoreMessaggi: confermaInserimento; class Messaggio: getCorpo
     * @par Input
     * prenotazione nell'aula seminari (piano -1).
     * @par Oracle
     * il corpo riporta «piano -1».
     */
    @Test
    public void testDescrizioneAulaPianoNegativo() {
        Prenotazione inSeminari = DatiDiProva.prenotazione(DatiDiProva.aulaSeminari(), rossi,
                DatiDiProva.futuro(5, "09:00", "10:00"));
        Messaggio m = compositore.confermaInserimento(Collections.singletonList(inSeminari));
        assertContiene(m.getCorpo(), "F3-012 – Aula Seminari, edificio F3, piano -1");
    }

    /**
     * @brief UTC26.11 Test CompositoreMessaggi – Avviso di nuova strumentazione (UC18, FI6.16).
     *
     * @par Test items
     * class CompositoreMessaggi: nuovaStrumentazione; class AvvisoStrumentazione: costruttore;
     * class Messaggio: getDestinatario, getOggetto, getCorpo
     * @par Input
     * avviso di tipo AGGIUNTA per Aula Magna con computer e lavagna interattiva e prenotazioni
     * di Rossi e Bianchi; docente Rossi.
     * @par Oracle
     * e-mail a Rossi con oggetto «Avviso: nuova strumentazione nell'aula E2-001»; il corpo
     * descrive l'aula, elenca le due dotazioni prima della sola prenotazione di Rossi e dice
     * che le prenotazioni restano invariate.
     */
    @Test
    public void testNuovaStrumentazione() {
        Prenotazione diBianchi = DatiDiProva.prenotazione(magna, bianchi, TipoAttivita.SEMINARIO,
                "Seminario di Robotica", DatiDiProva.futuro(6, "15:00", "17:00"), null);
        AvvisoStrumentazione avviso = new AvvisoStrumentazione(magna,
                AvvisoStrumentazione.Tipo.AGGIUNTA,
                EnumSet.of(Dotazione.COMPUTER, Dotazione.LAVAGNA_INTERATTIVA),
                Arrays.asList(diBianchi, singola));
        Messaggio m = compositore.nuovaStrumentazione(avviso, rossi);
        assertEquals("mario.rossi@unisa.it", m.getDestinatario());
        assertEquals("Avviso: nuova strumentazione nell'aula E2-001", m.getOggetto());
        assertContiene(m.getCorpo(), "Gentile prof. Mario Rossi,", DESCRIZIONE_MAGNA,
                "le prenotazioni restano invariate", FIRMA);
        assertInOrdine(m.getCorpo(), "- " + Dotazione.COMPUTER.getEtichetta(),
                "- " + Dotazione.LAVAGNA_INTERATTIVA.getEtichetta(), "14/12/2026", "09:05",
                "Analisi Matematica I");
        assertFalse(m.getCorpo().contains("Seminario di Robotica"));
    }

    /**
     * @brief UTC26.12 Test CompositoreMessaggi – Cancellazione di una prenotazione per «Aula Cancellata» (UC3, FI6.18).
     */
    @Test
    public void testCancellazioneAulaSingola() {
        Messaggio m = compositore.cancellazioneAula(rossi, Collections.singletonList(singola));
        assertEquals("mario.rossi@unisa.it", m.getDestinatario());
        assertEquals("Prenotazione cancellata (Aula Cancellata) – E2-001 – 14/12/2026",
                m.getOggetto());
        assertContiene(m.getCorpo(), "Gentile prof. Mario Rossi,",
                "Causa della cancellazione: Aula Cancellata.",
                DESCRIZIONE_MAGNA, "Analisi Matematica I", "14/12/2026", "09:05", "11:00", FIRMA);
    }

    /**
     * @brief UTC26.13 Test CompositoreMessaggi – Cancellazione di più prenotazioni per «Aula Cancellata» (UC3, FI6.18).
     */
    @Test
    public void testCancellazioneAulaPiuDate() {
        Messaggio m = compositore.cancellazioneAula(rossi, serie.subList(0, 2));
        assertEquals("Prenotazioni cancellate (Aula Cancellata) – E2-001", m.getOggetto());
        assertContiene(m.getCorpo(), "Causa della cancellazione: Aula Cancellata.",
                DESCRIZIONE_MAGNA, DatiDiProva.DENOMINAZIONE);
        assertInOrdine(m.getCorpo(), "14/12/2026", "21/12/2026");
    }

    /**
     * @brief UTC26.14 Test CompositoreMessaggi – Avviso di indisponibilità temporanea con timeout (UC19, FI6.19).
     */
    @Test
    public void testIndisponibilitaAula() throws Exception {
        PeriodoIndisponibilita periodo = new PeriodoIndisponibilita(
                LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 20));
        Messaggio m = compositore.indisponibilitaAula(
                magna, periodo, rossi, Collections.singletonList(singola));
        assertEquals("mario.rossi@unisa.it", m.getDestinatario());
        assertEquals("Avviso: aula E2-001 non disponibile (14/12/2026 – 20/12/2026)", m.getOggetto());
        assertContiene(m.getCorpo(), "Gentile prof. Mario Rossi,", DESCRIZIONE_MAGNA,
                "Aula non disponibile tra 14/12/2026 e 20/12/2026",
                "non sono state cancellate", "timeout", "14/12/2026", "Analisi Matematica I", FIRMA);
    }

    /**
     * @brief UTC26.15 Test CompositoreMessaggi – Avviso di aula nuovamente disponibile (UC19, FI6.20).
     */
    @Test
    public void testAulaDisponibile() throws Exception {
        PeriodoIndisponibilita periodo = new PeriodoIndisponibilita(
                LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 20));
        Messaggio m = compositore.aulaDisponibile(
                magna, periodo, rossi, Collections.singletonList(singola));
        assertEquals("mario.rossi@unisa.it", m.getDestinatario());
        assertEquals("Avviso: aula E2-001 nuovamente disponibile", m.getOggetto());
        assertContiene(m.getCorpo(), "Gentile prof. Mario Rossi,", DESCRIZIONE_MAGNA,
                "tornata nuovamente disponibile", "14/12/2026", "20/12/2026",
                "timeout", "Analisi Matematica I", FIRMA);
    }
}
