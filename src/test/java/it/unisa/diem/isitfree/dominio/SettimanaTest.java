/**
 * @file SettimanaTest.java
 * @brief Test di unità della classe Settimana.
 * @author Massimiliano Spadoni
 * @date 10 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica il calcolo del lunedì, dei giorni, dell'appartenenza e
 *        delle settimane vicine.
 *
 * Casi di test: UTC8.1–UTC8.14 (modello della lezione 18).
 */
public class SettimanaTest {

    private LocalDate lunedi;
    private LocalDate domenica;
    private Settimana settimana;

    /**
     * @brief Prepara la settimana dal 7 al 13 dicembre 2026, creata da mercoledì 9.
     */
    @BeforeEach
    public void setUp() {
        lunedi = LocalDate.of(2026, 12, 7);
        domenica = LocalDate.of(2026, 12, 13);
        settimana = new Settimana(LocalDate.of(2026, 12, 9));
    }

    /**
     * @brief UTC8.1 Test Settimana – Costruttore con un giorno centrale.
     *
     * @par Test items
     * class Settimana: costruttore, getLunedi
     * @par Input
     * mercoledì 09/12/2026.
     * @par Oracle
     * lunedì 07/12/2026.
     */
    @Test
    public void testCostruttoreDaMercoledi() {
        assertEquals(lunedi, settimana.getLunedi());
    }

    /**
     * @brief UTC8.2 Test Settimana – Costruttore con il lunedì (valore limite).
     *
     * @par Test items
     * class Settimana: costruttore, getLunedi
     * @par Input
     * lunedì 07/12/2026.
     * @par Oracle
     * lo stesso giorno.
     */
    @Test
    public void testCostruttoreDaLunedi() {
        assertEquals(lunedi, new Settimana(lunedi).getLunedi());
    }

    /**
     * @brief UTC8.3 Test Settimana – Costruttore con la domenica (valore limite).
     *
     * @par Test items
     * class Settimana: costruttore, getLunedi
     * @par Input
     * domenica 13/12/2026.
     * @par Oracle
     * lunedì 07/12/2026, non il 14.
     */
    @Test
    public void testCostruttoreDaDomenica() {
        assertEquals(lunedi, new Settimana(domenica).getLunedi());
    }

    /**
     * @brief UTC8.4 Test Settimana – Settimana a cavallo di due mesi e di due anni.
     *
     * @par Test items
     * class Settimana: costruttore, getLunedi
     * @par Input
     * martedì 01/12/2026, venerdì 01/01/2027.
     * @par Oracle
     * lunedì 30/11/2026 e lunedì 28/12/2026.
     */
    @Test
    public void testCostruttoreACavalloDiMeseEAnno() {
        assertEquals(LocalDate.of(2026, 11, 30), new Settimana(LocalDate.of(2026, 12, 1)).getLunedi());
        assertEquals(LocalDate.of(2026, 12, 28), new Settimana(LocalDate.of(2027, 1, 1)).getLunedi());
    }

    /**
     * @brief UTC8.5 Test Settimana – Sette giorni consecutivi da lunedì a domenica.
     *
     * @par Test items
     * class Settimana: getGiorni
     * @par Input
     * nessuno.
     * @par Oracle
     * 07/12 ... 13/12, nei giorni della settimana da lunedì a domenica.
     */
    @Test
    public void testGetGiorni() {
        List<LocalDate> giorni = settimana.getGiorni();
        assertEquals(7, giorni.size());
        for (int i = 0; i < giorni.size(); i++) {
            assertEquals(lunedi.plusDays(i), giorni.get(i));
            assertEquals(DayOfWeek.of(i + 1), giorni.get(i).getDayOfWeek());
        }
        assertEquals(domenica, giorni.get(6));
    }

    /**
     * @brief UTC8.6 Test Settimana – La lista dei giorni non è modificabile.
     *
     * @par Test items
     * class Settimana: getGiorni
     * @par Input
     * add e clear sulla lista.
     * @par Oracle
     * UnsupportedOperationException.
     */
    @Test
    public void testGetGiorniNonModificabile() {
        List<LocalDate> giorni = settimana.getGiorni();
        assertThrows(UnsupportedOperationException.class, () -> giorni.add(domenica.plusDays(1)));
        assertThrows(UnsupportedOperationException.class, () -> giorni.clear());
    }

    /**
     * @brief UTC8.7 Test Settimana – Primo e ultimo giorno (estremi inclusi).
     *
     * @par Test items
     * class Settimana: contiene
     * @par Input
     * lunedì 07/12, domenica 13/12.
     * @par Oracle
     * true.
     */
    @Test
    public void testContieneEstremi() {
        assertTrue(settimana.contiene(lunedi));
        assertTrue(settimana.contiene(domenica));
    }

    /**
     * @brief UTC8.8 Test Settimana – Giorni appena fuori dalla settimana (valori limite).
     *
     * @par Test items
     * class Settimana: contiene
     * @par Input
     * domenica 06/12, lunedì 14/12.
     * @par Oracle
     * false.
     */
    @Test
    public void testContieneGiorniAdiacenti() {
        assertFalse(settimana.contiene(lunedi.minusDays(1)));
        assertFalse(settimana.contiene(domenica.plusDays(1)));
    }

    /**
     * @brief UTC8.9 Test Settimana – Postcondizione del costruttore.
     *
     * @par Test items
     * class Settimana: costruttore, contiene
     * @par Input
     * ogni giorno dal 07/12 al 13/12 usato per creare una settimana.
     * @par Oracle
     * la settimana contiene il giorno ed è uguale a quella di riferimento.
     */
    @Test
    public void testContieneGiornoDiCostruzione() {
        for (LocalDate giorno = lunedi; !giorno.isAfter(domenica); giorno = giorno.plusDays(1)) {
            Settimana creata = new Settimana(giorno);
            assertTrue(creata.contiene(giorno));
            assertEquals(settimana, creata);
        }
    }

    /**
     * @brief UTC8.10 Test Settimana – Settimana precedente.
     *
     * @par Test items
     * class Settimana: precedente, getLunedi
     * @par Input
     * nessuno.
     * @par Oracle
     * lunedì 30/11/2026; la settimana di partenza non cambia.
     */
    @Test
    public void testPrecedente() {
        Settimana precedente = settimana.precedente();
        assertEquals(LocalDate.of(2026, 11, 30), precedente.getLunedi());
        assertEquals(lunedi, settimana.getLunedi());
    }

    /**
     * @brief UTC8.11 Test Settimana – Settimana successiva.
     *
     * @par Test items
     * class Settimana: successiva, getLunedi
     * @par Input
     * nessuno.
     * @par Oracle
     * lunedì 14/12/2026; la settimana di partenza non cambia.
     */
    @Test
    public void testSuccessiva() {
        Settimana successiva = settimana.successiva();
        assertEquals(LocalDate.of(2026, 12, 14), successiva.getLunedi());
        assertEquals(lunedi, settimana.getLunedi());
    }

    /**
     * @brief UTC8.12 Test Settimana – Avanti e indietro di una settimana.
     *
     * @par Test items
     * class Settimana: precedente, successiva
     * @par Input
     * precedente() poi successiva().
     * @par Oracle
     * una settimana uguale a quella di partenza.
     */
    @Test
    public void testPrecedenteESuccessivaInverse() {
        assertEquals(settimana, settimana.precedente().successiva());
        assertEquals(settimana, settimana.successiva().precedente());
    }

    /**
     * @brief UTC8.13 Test Settimana – Settimane create da giorni diversi della stessa
     *        settimana.
     *
     * @par Test items
     * class Settimana: costruttore, equals, hashCode
     * @par Input
     * lunedì 07/12 e domenica 13/12.
     * @par Oracle
     * uguali, con lo stesso hashCode.
     */
    @Test
    public void testEqualsStessaSettimana() {
        Settimana daLunedi = new Settimana(lunedi);
        Settimana daDomenica = new Settimana(domenica);
        assertTrue(daLunedi.equals(daDomenica));
        assertEquals(daLunedi.hashCode(), daDomenica.hashCode());
        assertTrue(settimana.equals(settimana));
    }

    /**
     * @brief UTC8.14 Test Settimana – Settimane diverse, null e altra classe.
     *
     * @par Test items
     * class Settimana: equals, successiva
     * @par Input
     * settimana successiva, null, il lunedì come LocalDate.
     * @par Oracle
     * false.
     */
    @Test
    public void testEqualsSettimaneDiverse() {
        assertFalse(settimana.equals(settimana.successiva()));
        assertFalse(settimana.equals(null));
        assertFalse(settimana.equals(lunedi));
    }
}
