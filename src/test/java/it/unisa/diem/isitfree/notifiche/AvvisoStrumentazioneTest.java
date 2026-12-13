/**
 * @file AvvisoStrumentazioneTest.java
 * @brief Test di unità della classe AvvisoStrumentazione.
 * @author Daniele Iannone
 * @date 13 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.notifiche;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.supporto.DatiDiProva;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica la proposta di avviso: dati conservati, docenti distinti e ordinati, controlli del costruttore.
 *
 * Casi di test: UTC25.1–UTC25.12 (modello della lezione 18).
 */
public class AvvisoStrumentazioneTest {

    private Aula magna;
    private Docente rossi;
    private Docente bianchi;
    /** Rossi, Aula Magna, lunedì 21/12/2026 09:00-11:00. */
    private Prenotazione rossiTardi;
    /** Bianchi, Aula Magna, lunedì 14/12/2026 11:00-13:00. */
    private Prenotazione bianchiPresto;
    /** Rossi, Aula Magna, lunedì 14/12/2026 09:00-11:00. */
    private Prenotazione rossiPresto;
    private Set<Dotazione> rimosse;
    private List<Prenotazione> future;
    private AvvisoStrumentazione avviso;

    /**
     * @brief Prepara un avviso per l'Aula Magna con tre prenotazioni future di due docenti, passate in disordine.
     */
    @BeforeEach
    public void setUp() {
        magna = DatiDiProva.aulaMagna();
        rossi = DatiDiProva.rossi();
        bianchi = DatiDiProva.bianchi();
        rossiTardi = DatiDiProva.prenotazione(magna, rossi, DatiDiProva.futuro(12, "09:00", "11:00"));
        bianchiPresto = DatiDiProva.prenotazione(magna, bianchi,
                DatiDiProva.futuro(5, "11:00", "13:00"));
        rossiPresto = DatiDiProva.prenotazione(magna, rossi, DatiDiProva.futuro(5, "09:00", "11:00"));
        rimosse = EnumSet.of(Dotazione.PROIETTORE);
        future = new ArrayList<>(Arrays.asList(rossiTardi, bianchiPresto, rossiPresto));
        avviso = new AvvisoStrumentazione(magna, rimosse, future);
    }

    /**
     * @brief UTC25.1 Test AvvisoStrumentazione – Costruttore con dati validi.
     *
     * @par Test items
     * class AvvisoStrumentazione: costruttore, getAula, getDotazioniRimosse
     * @par Input
     * aula, {PROIETTORE}, tre prenotazioni.
     * @par Oracle
     * getAula() e getDotazioniRimosse() restituiscono i dati.
     */
    @Test
    public void testCostruttore() {
        assertSame(magna, avviso.getAula());
        assertEquals(EnumSet.of(Dotazione.PROIETTORE), avviso.getDotazioniRimosse());
    }

    /**
     * @brief UTC25.2 Test AvvisoStrumentazione – Modifiche successive alle collezioni passate
     *        non hanno effetto.
     *
     * @par Test items
     * class AvvisoStrumentazione: getDotazioniRimosse, getDocenti
     * @par Input
     * svuotate le collezioni dopo la costruzione.
     * @par Oracle
     * l'avviso conserva i dati.
     */
    @Test
    public void testCostruttoreCopiaDifensiva() {
        rimosse.add(Dotazione.COMPUTER);
        future.clear();
        assertEquals(EnumSet.of(Dotazione.PROIETTORE), avviso.getDotazioniRimosse());
        assertEquals(2, avviso.getDocenti().size());
    }

    /**
     * @brief UTC25.3 Test AvvisoStrumentazione – Docenti distinti, ordinati per cognome e nome.
     *
     * @par Test items
     * class AvvisoStrumentazione: getDocenti
     * @par Input
     * due prenotazioni di Rossi e una di Bianchi.
     * @par Oracle
     * [Bianchi, Rossi].
     */
    @Test
    public void testGetDocenti() {
        assertEquals(Arrays.asList(bianchi, rossi), avviso.getDocenti());
    }

    /**
     * @brief UTC25.4 Test AvvisoStrumentazione – Prenotazioni di un docente, ordinate per data
     *        e ora.
     *
     * @par Test items
     * class AvvisoStrumentazione: prenotazioniDi
     * @par Input
     * rossi.
     * @par Oracle
     * [14/12, 21/12].
     */
    @Test
    public void testPrenotazioniDi() {
        assertEquals(Arrays.asList(rossiPresto, rossiTardi), avviso.prenotazioniDi(rossi));
        assertEquals(Collections.singletonList(bianchiPresto), avviso.prenotazioniDi(bianchi));
    }

    /**
     * @brief UTC25.5 Test AvvisoStrumentazione – Docente non coinvolto.
     *
     * @par Test items
     * class AvvisoStrumentazione: prenotazioniDi
     * @par Input
     * Verdi.
     * @par Oracle
     * lista vuota.
     */
    @Test
    public void testPrenotazioniDiDocenteNonCoinvolto() {
        assertTrue(avviso.prenotazioniDi(DatiDiProva.verdi()).isEmpty());
    }

    /**
     * @brief UTC25.6 Test AvvisoStrumentazione – Collezioni restituite non modificabili.
     *
     * @par Test items
     * class AvvisoStrumentazione: getDotazioniRimosse, getDocenti, prenotazioniDi
     * @par Input
     * add() sui risultati.
     * @par Oracle
     * UnsupportedOperationException.
     */
    @Test
    public void testRisultatiNonModificabili() {
        assertThrows(UnsupportedOperationException.class,
                () -> avviso.getDotazioniRimosse().add(Dotazione.COMPUTER));
        assertThrows(UnsupportedOperationException.class,
                () -> avviso.getDocenti().add(DatiDiProva.verdi()));
        assertThrows(UnsupportedOperationException.class,
                () -> avviso.prenotazioniDi(rossi).clear());
    }

    /**
     * @brief UTC25.7 Test AvvisoStrumentazione – Nessuna dotazione rimossa.
     *
     * @par Test items
     * class AvvisoStrumentazione: costruttore
     * @par Input
     * insieme vuoto.
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testCostruttoreDotazioniVuote() {
        assertThrows(IllegalArgumentException.class,
                () -> new AvvisoStrumentazione(magna, EnumSet.noneOf(Dotazione.class), future));
    }

    /**
     * @brief UTC25.8 Test AvvisoStrumentazione – Nessuna prenotazione futura.
     *
     * @par Test items
     * class AvvisoStrumentazione: costruttore
     * @par Input
     * lista vuota.
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testCostruttorePrenotazioniVuote() {
        assertThrows(IllegalArgumentException.class,
                () -> new AvvisoStrumentazione(magna, rimosse, new ArrayList<Prenotazione>()));
    }

    /**
     * @brief UTC25.9 Test AvvisoStrumentazione – Prenotazione in un'altra aula.
     *
     * @par Test items
     * class AvvisoStrumentazione: costruttore
     * @par Input
     * una prenotazione del laboratorio.
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testCostruttorePrenotazioneDiAltraAula() {
        Prenotazione altrove = DatiDiProva.prenotazione(DatiDiProva.laboratorio(), rossi,
                DatiDiProva.futuro(6, "09:00", "11:00"));
        assertThrows(IllegalArgumentException.class, () -> new AvvisoStrumentazione(magna,
                rimosse, Arrays.asList(rossiPresto, altrove)));
    }

    /**
     * @brief UTC25.10 Test AvvisoStrumentazione – Aula mancante.
     *
     * @par Test items
     * class AvvisoStrumentazione: costruttore
     * @par Input
     * aula null.
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testCostruttoreAulaMancante() {
        assertThrows(IllegalArgumentException.class,
                () -> new AvvisoStrumentazione(null, rimosse, future));
    }

    /**
     * @brief UTC25.11 Test AvvisoStrumentazione – Costruttore per nuova strumentazione (UC18).
     *
     * @par Test items
     * class AvvisoStrumentazione: costruttore, getTipo, getDotazioni, getDotazioniRimosse,
     * getDocenti
     * @par Input
     * aula, Tipo.AGGIUNTA, {COMPUTER}, tre prenotazioni.
     * @par Oracle
     * getTipo() è AGGIUNTA, getDotazioni() è {COMPUTER}, getDotazioniRimosse() è vuoto,
     * getDocenti() è [Bianchi, Rossi].
     */
    @Test
    public void testCostruttoreAggiunta() {
        AvvisoStrumentazione avvisoNuova = new AvvisoStrumentazione(magna,
                AvvisoStrumentazione.Tipo.AGGIUNTA, EnumSet.of(Dotazione.COMPUTER), future);
        assertEquals(AvvisoStrumentazione.Tipo.AGGIUNTA, avvisoNuova.getTipo());
        assertEquals(EnumSet.of(Dotazione.COMPUTER), avvisoNuova.getDotazioni());
        assertTrue(avvisoNuova.getDotazioniRimosse().isEmpty());
        assertEquals(Arrays.asList(bianchi, rossi), avvisoNuova.getDocenti());
    }

    /**
     * @brief UTC25.12 Test AvvisoStrumentazione – Tipo mancante.
     *
     * @par Test items
     * class AvvisoStrumentazione: costruttore
     * @par Input
     * tipo null.
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testCostruttoreTipoMancante() {
        assertThrows(IllegalArgumentException.class,
                () -> new AvvisoStrumentazione(magna, null, rimosse, future));
    }
}
