/**
 * @file TipoAttivitaTest.java
 * @brief Test di unità dell'enumerazione TipoAttivita.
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
 * @brief Verifica l'elenco dei tipi di attività e le loro etichette in italiano.
 *
 * Casi di test: UTC4.1–UTC4.4 (modello della lezione 18).
 */
public class TipoAttivitaTest {

    private TipoAttivita[] valori;

    /**
     * @brief Legge l'elenco dei valori.
     */
    @BeforeEach
    public void setUp() {
        valori = TipoAttivita.values();
    }

    /**
     * @brief UTC4.1 Test TipoAttivita – Elenco chiuso dei valori.
     *
     * @par Test items
     * class TipoAttivita: values
     * @par Input
     * nessuno.
     * @par Oracle
     * quattro valori, nell'ordine dichiarato.
     */
    @Test
    public void testValues() {
        assertArrayEquals(new TipoAttivita[] {TipoAttivita.LEZIONE, TipoAttivita.ESAME,
            TipoAttivita.SEMINARIO, TipoAttivita.ALTRO}, valori);
    }

    /**
     * @brief UTC4.2 Test TipoAttivita – Etichetta di ogni valore.
     *
     * @par Test items
     * class TipoAttivita: getEtichetta
     * @par Input
     * ogni valore.
     * @par Oracle
     * il nome in italiano previsto.
     */
    @Test
    public void testGetEtichetta() {
        assertEquals("Lezione", TipoAttivita.LEZIONE.getEtichetta());
        assertEquals("Esame", TipoAttivita.ESAME.getEtichetta());
        assertEquals("Seminario", TipoAttivita.SEMINARIO.getEtichetta());
        assertEquals("Altro", TipoAttivita.ALTRO.getEtichetta());
    }

    /**
     * @brief UTC4.3 Test TipoAttivita – Etichette distinte e non vuote.
     *
     * @par Test items
     * class TipoAttivita: getEtichetta
     * @par Input
     * tutti i valori.
     * @par Oracle
     * quattro etichette diverse, nessuna vuota.
     */
    @Test
    public void testGetEtichettaDistinte() {
        Set<String> etichette = new HashSet<>();
        for (TipoAttivita t : valori) {
            assertFalse(t.getEtichetta().trim().isEmpty());
            etichette.add(t.getEtichetta());
        }
        assertEquals(valori.length, etichette.size());
    }

    /**
     * @brief UTC4.4 Test TipoAttivita – Lettura dal nome salvato nel database.
     *
     * @par Test items
     * class TipoAttivita: valueOf
     * @par Input
     * "SEMINARIO".
     * @par Oracle
     * TipoAttivita.SEMINARIO.
     */
    @Test
    public void testValueOf() {
        assertEquals(TipoAttivita.SEMINARIO, TipoAttivita.valueOf("SEMINARIO"));
    }
}
