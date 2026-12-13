/**
 * @file EdificioTest.java
 * @brief Test di unità della classe Edificio.
 * @author Massimiliano Spadoni
 * @date 13 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica costruzione, piani, confronto dei codici e uguaglianza degli edifici (ED1.3).
 *
 * Casi di test: UTC36.1–UTC36.7 (modello della lezione 18).
 */
public class EdificioTest {

    /** E1: 4 piani, dal -1 al 2. */
    private Edificio edificio;

    /**
     * @brief Prepara l'edificio E1 con 4 piani a partire dal -1.
     */
    @BeforeEach
    public void setUp() {
        edificio = new Edificio("E1", 4, -1);
    }

    /**
     * @brief UTC36.1 Test Edificio – Costruzione con dati validi.
     *
     * @par Test items
     * class Edificio: costruttore, getCodice, getNumeroPiani, getPianoMinimo, getPianoMassimo
     * @par Input
     * codice " E2 ", 3 piani, piano più basso 0.
     * @par Oracle
     * codice "E2" senza spazi; 3 piani, dal piano 0 al piano 2.
     */
    @Test
    public void testCostruttore() {
        Edificio e2 = new Edificio(" E2 ", 3, 0);
        assertEquals("E2", e2.getCodice());
        assertEquals(3, e2.getNumeroPiani());
        assertEquals(0, e2.getPianoMinimo());
        assertEquals(2, e2.getPianoMassimo());
    }

    /**
     * @brief UTC36.2 Test Edificio – Elenco dei piani dal più basso al più alto (IU2.6).
     *
     * @par Test items
     * class Edificio: getPiani
     * @par Input
     * edificio E1 (4 piani dal -1).
     * @par Oracle
     * [-1, 0, 1, 2]; la lista non è modificabile.
     */
    @Test
    public void testGetPiani() {
        List<Integer> piani = edificio.getPiani();
        assertEquals(Arrays.asList(-1, 0, 1, 2), piani);
        assertThrows(UnsupportedOperationException.class, () -> piani.add(3));
    }

    /**
     * @brief UTC36.3 Test Edificio – Edificio di un solo piano (valore limite).
     *
     * @par Test items
     * class Edificio: costruttore, getPiani, getPianoMassimo
     * @par Input
     * 1 piano, piano più basso 0.
     * @par Oracle
     * il solo piano 0, che è anche il più alto.
     */
    @Test
    public void testUnSoloPiano() {
        Edificio basso = new Edificio("B1", 1, 0);
        assertEquals(Collections.singletonList(0), basso.getPiani());
        assertEquals(0, basso.getPianoMassimo());
    }

    /**
     * @brief UTC36.4 Test Edificio – Dati non validi.
     *
     * @par Test items
     * class Edificio: costruttore
     * @par Input
     * 0 piani; -1 piani; codice null, vuoto e di soli spazi.
     * @par Oracle
     * IllegalArgumentException in ogni caso.
     */
    @Test
    public void testDatiNonValidi() {
        assertThrows(IllegalArgumentException.class, () -> new Edificio("E1", 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Edificio("E1", -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Edificio(null, 3, 0));
        assertThrows(IllegalArgumentException.class, () -> new Edificio("", 3, 0));
        assertThrows(IllegalArgumentException.class, () -> new Edificio("   ", 3, 0));
    }

    /**
     * @brief UTC36.5 Test Edificio – Appartenenza di un piano all'edificio (FI1.23, valori limite).
     *
     * @par Test items
     * class Edificio: haPiano
     * @par Input
     * piani -2, -1, 2 e 3 dell'edificio E1 (dal -1 al 2).
     * @par Oracle
     * -1 e 2 appartengono all'edificio, -2 e 3 no.
     */
    @Test
    public void testHaPiano() {
        assertTrue(edificio.haPiano(-1));
        assertTrue(edificio.haPiano(2));
        assertFalse(edificio.haPiano(-2));
        assertFalse(edificio.haPiano(3));
    }

    /**
     * @brief UTC36.6 Test Edificio – Confronto del codice senza maiuscole e spazi (FI1.22).
     *
     * @par Test items
     * class Edificio: haCodice
     * @par Input
     * " e1 ", "E1", "E2".
     * @par Oracle
     * true per " e1 " ed "E1", false per "E2".
     */
    @Test
    public void testHaCodice() {
        assertTrue(edificio.haCodice(" e1 "));
        assertTrue(edificio.haCodice("E1"));
        assertFalse(edificio.haCodice("E2"));
    }

    /**
     * @brief UTC36.7 Test Edificio – Uguaglianza per codice.
     *
     * @par Test items
     * class Edificio: equals, hashCode
     * @par Input
     * "e1" con dati diversi; "E2"; null; la stringa "E1".
     * @par Oracle
     * uguale a "e1" con lo stesso hashCode; diverso dagli altri.
     */
    @Test
    public void testEquals() {
        Edificio stesso = new Edificio("e1", 2, 0);
        assertEquals(edificio, stesso);
        assertEquals(edificio.hashCode(), stesso.hashCode());
        assertNotEquals(edificio, new Edificio("E2", 4, -1));
        assertFalse(edificio.equals(null));
        assertFalse(edificio.equals("E1"));
    }
}
