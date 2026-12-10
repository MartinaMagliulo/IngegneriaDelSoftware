/**
 * @file DotazioneTest.java
 * @brief Test di unità dell'enumerazione Dotazione.
 * @author Massimiliano Spadoni
 * @date 10 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica l'elenco delle dotazioni e le loro etichette in italiano.
 *
 * Casi di test: UTC3.1–UTC3.4 (modello della lezione 18).
 */
public class DotazioneTest {

    private Dotazione[] valori;

    /**
     * @brief Legge l'elenco dei valori.
     */
    @BeforeEach
    public void setUp() {
        valori = Dotazione.values();
    }

    /**
     * @brief UTC3.1 Test Dotazione – Elenco chiuso dei valori.
     *
     * @par Test items
     * class Dotazione: values
     * @par Input
     * nessuno.
     * @par Oracle
     * cinque valori, nell'ordine dichiarato.
     */
    @Test
    public void testValues() {
        assertArrayEquals(new Dotazione[] {Dotazione.PROIETTORE, Dotazione.PRESE_ELETTRICHE,
            Dotazione.COMPUTER, Dotazione.LAVAGNA_INTERATTIVA, Dotazione.IMPIANTO_AUDIO}, valori);
    }

    /**
     * @brief UTC3.2 Test Dotazione – Etichetta di ogni valore.
     *
     * @par Test items
     * class Dotazione: getEtichetta
     * @par Input
     * ogni valore.
     * @par Oracle
     * il nome in italiano previsto.
     */
    @Test
    public void testGetEtichetta() {
        assertEquals("Proiettore", Dotazione.PROIETTORE.getEtichetta());
        assertEquals("Prese elettriche ai banchi", Dotazione.PRESE_ELETTRICHE.getEtichetta());
        assertEquals("Computer", Dotazione.COMPUTER.getEtichetta());
        assertEquals("Lavagna interattiva", Dotazione.LAVAGNA_INTERATTIVA.getEtichetta());
        assertEquals("Impianto audio", Dotazione.IMPIANTO_AUDIO.getEtichetta());
    }

    /**
     * @brief UTC3.3 Test Dotazione – Etichette distinte e non vuote.
     *
     * @par Test items
     * class Dotazione: getEtichetta
     * @par Input
     * tutti i valori.
     * @par Oracle
     * cinque etichette diverse, nessuna vuota.
     */
    @Test
    public void testGetEtichettaDistinte() {
        Set<String> etichette = new HashSet<>();
        for (Dotazione d : valori) {
            assertFalse(d.getEtichetta().trim().isEmpty());
            etichette.add(d.getEtichetta());
        }
        assertEquals(valori.length, etichette.size());
    }

    /**
     * @brief UTC3.4 Test Dotazione – Lettura dal nome salvato nel database.
     *
     * @par Test items
     * class Dotazione: valueOf
     * @par Input
     * "PRESE_ELETTRICHE".
     * @par Oracle
     * Dotazione.PRESE_ELETTRICHE.
     */
    @Test
    public void testValueOf() {
        assertEquals(Dotazione.PRESE_ELETTRICHE, Dotazione.valueOf("PRESE_ELETTRICHE"));
    }
}
