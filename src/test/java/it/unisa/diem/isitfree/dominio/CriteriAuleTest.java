/**
 * @file CriteriAuleTest.java
 * @brief Test di unità della classe CriteriAule.
 * @author Massimiliano Spadoni
 * @date 10 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import java.util.EnumSet;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica l'impostazione dei criteri di ricerca delle aule e la loro
 *        combinazione in AND.
 *
 * Casi di test: UTC12.1–UTC12.18 (modello della lezione 18).
 */
public class CriteriAuleTest {

    private CriteriAule criteri;
    private Aula aula;

    /**
     * @brief Prepara criteri vuoti e l'aula A1 "Aula Magna", Edificio E, piano 1,
     *        100 posti, proiettore e computer.
     *
     * @throws DatiNonValidiException mai: i dati sono validi.
     */
    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        criteri = new CriteriAule();
        aula = new Aula("A1", "Aula Magna", "Edificio E", 1, 100,
                EnumSet.of(Dotazione.PROIETTORE, Dotazione.COMPUTER));
    }

    /**
     * @brief UTC12.1 Test CriteriAule – Criteri appena creati.
     *
     * @par Test items
     * class CriteriAule: getNome, getCodice, getEdificio, getPiano, getCapienzaMinima,
     * getDotazioni, soddisfa
     * @par Input
     * nessuno.
     * @par Oracle
     * tutti i getter null; ogni aula soddisfa i criteri.
     */
    @Test
    public void testCostruttoreNessunCriterio() {
        assertNull(criteri.getNome());
        assertNull(criteri.getCodice());
        assertNull(criteri.getEdificio());
        assertNull(criteri.getPiano());
        assertNull(criteri.getCapienzaMinima());
        assertNull(criteri.getDotazioni());
        assertTrue(criteri.soddisfa(aula));
    }

    /**
     * @brief UTC12.2 Test CriteriAule – Impostazione dei criteri testuali.
     *
     * @par Test items
     * class CriteriAule: setNome, setCodice, setEdificio, getNome, getCodice, getEdificio
     * @par Input
     * nome "magna", codice "a1", edificio "Edificio E".
     * @par Oracle
     * i getter restituiscono i testi impostati.
     */
    @Test
    public void testSetCriteriTestuali() {
        criteri.setNome("magna");
        criteri.setCodice("a1");
        criteri.setEdificio("Edificio E");
        assertEquals("magna", criteri.getNome());
        assertEquals("a1", criteri.getCodice());
        assertEquals("Edificio E", criteri.getEdificio());
    }

    /**
     * @brief UTC12.3 Test CriteriAule – Testi vuoti, di soli spazi o null.
     *
     * @par Test items
     * class CriteriAule: setNome, setCodice, setEdificio, getNome, getCodice, getEdificio,
     * soddisfa
     * @par Input
     * "", " ", null dopo un valore impostato.
     * @par Oracle
     * criterio non impostato (getter null).
     */
    @Test
    public void testSetCriteriTestualiVuoti() {
        criteri.setNome("magna");
        criteri.setCodice("A1");
        criteri.setEdificio("Edificio E");
        criteri.setNome("");
        criteri.setCodice("   ");
        criteri.setEdificio(null);
        assertNull(criteri.getNome());
        assertNull(criteri.getCodice());
        assertNull(criteri.getEdificio());
        assertTrue(criteri.soddisfa(aula));
    }

    /**
     * @brief UTC12.4 Test CriteriAule – Piano negativo e piano annullato.
     *
     * @par Test items
     * class CriteriAule: setPiano, getPiano
     * @par Input
     * -1, poi null.
     * @par Oracle
     * -1, poi null.
     */
    @Test
    public void testSetPiano() {
        criteri.setPiano(-1);
        assertEquals(Integer.valueOf(-1), criteri.getPiano());
        criteri.setPiano(null);
        assertNull(criteri.getPiano());
    }

    /**
     * @brief UTC12.5 Test CriteriAule – Capienza minima valida, anche uno (valore limite).
     *
     * @par Test items
     * class CriteriAule: setCapienzaMinima, getCapienzaMinima
     * @par Input
     * 50, poi 1.
     * @par Oracle
     * 50, poi 1.
     */
    @Test
    public void testSetCapienzaMinimaValida() throws DatiNonValidiException {
        criteri.setCapienzaMinima(50);
        assertEquals(Integer.valueOf(50), criteri.getCapienzaMinima());
        criteri.setCapienzaMinima(1);
        assertEquals(Integer.valueOf(1), criteri.getCapienzaMinima());
    }

    /**
     * @brief UTC12.6 Test CriteriAule – Capienza minima zero (valore limite, FI1.19).
     *
     * @par Test items
     * class CriteriAule: setCapienzaMinima, getCapienzaMinima; class DatiNonValidiException:
     * getErrori
     * @par Input
     * 0 su criteri vuoti.
     * @par Oracle
     * DatiNonValidiException con il solo campo `capienzaMinima`; il criterio resta non
     * impostato.
     */
    @Test
    public void testSetCapienzaMinimaZero() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> criteri.setCapienzaMinima(0));
        assertEquals(1, e.getErrori().size());
        assertEquals("inserire un numero intero maggiore di zero", e.getErrori().get("capienzaMinima"));
        assertNull(criteri.getCapienzaMinima());
    }

    /**
     * @brief UTC12.7 Test CriteriAule – Capienza minima negativa dopo un valore valido.
     *
     * @par Test items
     * class CriteriAule: setCapienzaMinima, getCapienzaMinima
     * @par Input
     * 50, poi -3.
     * @par Oracle
     * DatiNonValidiException; la capienza minima resta 50.
     */
    @Test
    public void testSetCapienzaMinimaNegativaLasciaCriterioInvariato() throws DatiNonValidiException {
        criteri.setCapienzaMinima(50);
        assertThrows(DatiNonValidiException.class, () -> criteri.setCapienzaMinima(-3));
        assertEquals(Integer.valueOf(50), criteri.getCapienzaMinima());
    }

    /**
     * @brief UTC12.8 Test CriteriAule – Capienza minima annullata.
     *
     * @par Test items
     * class CriteriAule: setCapienzaMinima, getCapienzaMinima
     * @par Input
     * 50, poi null.
     * @par Oracle
     * criterio non impostato.
     */
    @Test
    public void testSetCapienzaMinimaNull() throws DatiNonValidiException {
        criteri.setCapienzaMinima(50);
        criteri.setCapienzaMinima(null);
        assertNull(criteri.getCapienzaMinima());
    }

    /**
     * @brief UTC12.9 Test CriteriAule – Dotazioni richieste e copia difensiva.
     *
     * @par Test items
     * class CriteriAule: setDotazioni, getDotazioni
     * @par Input
     * {proiettore}, poi l'insieme passato è modificato.
     * @par Oracle
     * getDotazioni() resta {proiettore}.
     */
    @Test
    public void testSetDotazioni() {
        Set<Dotazione> richieste = EnumSet.of(Dotazione.PROIETTORE);
        criteri.setDotazioni(richieste);
        richieste.add(Dotazione.IMPIANTO_AUDIO);
        assertEquals(EnumSet.of(Dotazione.PROIETTORE), criteri.getDotazioni());
    }

    /**
     * @brief UTC12.10 Test CriteriAule – Le dotazioni restituite non sono modificabili.
     *
     * @par Test items
     * class CriteriAule: setDotazioni, getDotazioni
     * @par Input
     * add sull'insieme restituito.
     * @par Oracle
     * UnsupportedOperationException.
     */
    @Test
    public void testGetDotazioniNonModificabile() {
        criteri.setDotazioni(EnumSet.of(Dotazione.PROIETTORE));
        Set<Dotazione> restituite = criteri.getDotazioni();
        assertThrows(UnsupportedOperationException.class, () -> restituite.add(Dotazione.COMPUTER));
    }

    /**
     * @brief UTC12.11 Test CriteriAule – Insieme vuoto o null.
     *
     * @par Test items
     * class CriteriAule: setDotazioni, getDotazioni
     * @par Input
     * {proiettore}, poi insieme vuoto; poi null.
     * @par Oracle
     * criterio non impostato.
     */
    @Test
    public void testSetDotazioniVuote() {
        criteri.setDotazioni(EnumSet.of(Dotazione.PROIETTORE));
        criteri.setDotazioni(EnumSet.noneOf(Dotazione.class));
        assertNull(criteri.getDotazioni());
        criteri.setDotazioni(null);
        assertNull(criteri.getDotazioni());
    }

    /**
     * @brief UTC12.12 Test CriteriAule – Nome: corrispondenza parziale (FI1.8).
     *
     * @par Test items
     * class CriteriAule: setNome, soddisfa
     * @par Input
     * "MAGN", poi "Rossa".
     * @par Oracle
     * true, poi false.
     */
    @Test
    public void testSoddisfaNome() {
        criteri.setNome("MAGN");
        assertTrue(criteri.soddisfa(aula));
        criteri.setNome("Rossa");
        assertFalse(criteri.soddisfa(aula));
    }

    /**
     * @brief UTC12.13 Test CriteriAule – Codice: corrispondenza esatta senza maiuscole (FI1.9).
     *
     * @par Test items
     * class CriteriAule: setCodice, soddisfa
     * @par Input
     * " a1 ", poi "A" (solo parziale).
     * @par Oracle
     * true, poi false.
     */
    @Test
    public void testSoddisfaCodice() {
        criteri.setCodice(" a1 ");
        assertTrue(criteri.soddisfa(aula));
        criteri.setCodice("A");
        assertFalse(criteri.soddisfa(aula));
    }

    /**
     * @brief UTC12.14 Test CriteriAule – Edificio: corrispondenza esatta senza maiuscole
     *        (FI1.11).
     *
     * @par Test items
     * class CriteriAule: setEdificio, soddisfa
     * @par Input
     * "edificio e", poi "Edificio" (solo parziale).
     * @par Oracle
     * true, poi false.
     */
    @Test
    public void testSoddisfaEdificio() {
        criteri.setEdificio("edificio e");
        assertTrue(criteri.soddisfa(aula));
        criteri.setEdificio("Edificio");
        assertFalse(criteri.soddisfa(aula));
    }

    /**
     * @brief UTC12.15 Test CriteriAule – Piano uguale, diverso e negativo (FI1.17).
     *
     * @par Test items
     * class CriteriAule: setPiano, soddisfa; class Aula: costruttore
     * @par Input
     * 1, 0; -1 con un'aula al piano -1.
     * @par Oracle
     * true, false, true.
     */
    @Test
    public void testSoddisfaPiano() throws DatiNonValidiException {
        criteri.setPiano(1);
        assertTrue(criteri.soddisfa(aula));
        criteri.setPiano(0);
        assertFalse(criteri.soddisfa(aula));
        criteri.setPiano(-1);
        assertTrue(criteri.soddisfa(new Aula("S1", "Seminterrato", "Edificio E", -1, 20,
                EnumSet.noneOf(Dotazione.class))));
    }

    /**
     * @brief UTC12.16 Test CriteriAule – Capienza minima intorno alla capienza dell'aula
     *        (valori limite).
     *
     * @par Test items
     * class CriteriAule: setCapienzaMinima, soddisfa
     * @par Input
     * 99, 100, 101 con un'aula da 100 posti.
     * @par Oracle
     * true, true, false.
     */
    @Test
    public void testSoddisfaCapienzaMinima() throws DatiNonValidiException {
        criteri.setCapienzaMinima(99);
        assertTrue(criteri.soddisfa(aula));
        criteri.setCapienzaMinima(100);
        assertTrue(criteri.soddisfa(aula));
        criteri.setCapienzaMinima(101);
        assertFalse(criteri.soddisfa(aula));
    }

    /**
     * @brief UTC12.17 Test CriteriAule – Dotazioni richieste (FI1.16).
     *
     * @par Test items
     * class CriteriAule: setDotazioni, soddisfa
     * @par Input
     * {proiettore}, poi {proiettore, impianto audio}.
     * @par Oracle
     * true, poi false.
     */
    @Test
    public void testSoddisfaDotazioni() {
        criteri.setDotazioni(EnumSet.of(Dotazione.PROIETTORE));
        assertTrue(criteri.soddisfa(aula));
        criteri.setDotazioni(EnumSet.of(Dotazione.PROIETTORE, Dotazione.IMPIANTO_AUDIO));
        assertFalse(criteri.soddisfa(aula));
    }

    /**
     * @brief UTC12.18 Test CriteriAule – Tutti i criteri impostati insieme (FI1.14).
     *
     * @par Test items
     * class CriteriAule: setNome, setCodice, setEdificio, setPiano, setCapienzaMinima,
     * setDotazioni, soddisfa
     * @par Input
     * tutti i criteri soddisfatti; poi il solo piano non soddisfatto.
     * @par Oracle
     * true, poi false.
     */
    @Test
    public void testSoddisfaTuttiICriteri() throws DatiNonValidiException {
        criteri.setNome("aula");
        criteri.setCodice("A1");
        criteri.setEdificio("EDIFICIO E");
        criteri.setPiano(1);
        criteri.setCapienzaMinima(100);
        criteri.setDotazioni(EnumSet.of(Dotazione.COMPUTER));
        assertTrue(criteri.soddisfa(aula));
        criteri.setPiano(2);
        assertFalse(criteri.soddisfa(aula));
    }
}
