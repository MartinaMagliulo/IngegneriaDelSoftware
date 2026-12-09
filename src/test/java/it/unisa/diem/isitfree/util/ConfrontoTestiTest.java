/**
 * @file ConfrontoTestiTest.java
 * @brief Test di unità della classe ConfrontoTesti.
 * @author Federica Salerno
 * @date 9 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.util;

import java.util.Locale;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica le regole di confronto tra testi: uguaglianza senza
 *        distinzione tra maiuscole e minuscole, corrispondenza parziale e
 *        riconoscimento dei testi vuoti.
 *
 * Casi di test: UTC1.1–UTC1.18 (modello della lezione 18).
 */
public class ConfrontoTestiTest {

    private Locale localeOriginale;

    /**
     * @brief Salva la lingua di sistema, che un test cambia.
     */
    @BeforeEach
    public void setUp() {
        localeOriginale = Locale.getDefault();
    }

    /**
     * @brief Ripristina la lingua di sistema.
     */
    @AfterEach
    public void tearDown() {
        Locale.setDefault(localeOriginale);
    }

    /**
     * @brief UTC1.1 Test ConfrontoTesti – Testi identici.
     *
     * @par Test items
     * class ConfrontoTesti: uguali
     * @par Input
     * "A1", "A1".
     * @par Oracle
     * true.
     */
    @Test
    public void testUgualiTestiIdentici() {
        assertTrue(ConfrontoTesti.uguali("A1", "A1"));
    }

    /**
     * @brief UTC1.2 Test ConfrontoTesti – Testi che differiscono solo per maiuscole e
     *        minuscole.
     *
     * @par Test items
     * class ConfrontoTesti: uguali
     * @par Input
     * "Aula Magna", "aULA mAGNA".
     * @par Oracle
     * true.
     */
    @Test
    public void testUgualiMaiuscoleMinuscole() {
        assertTrue(ConfrontoTesti.uguali("Aula Magna", "aULA mAGNA"));
    }

    /**
     * @brief UTC1.3 Test ConfrontoTesti – Spazi iniziali e finali (esempio del contratto).
     *
     * @par Test items
     * class ConfrontoTesti: uguali
     * @par Input
     * "A1", " a1 ".
     * @par Oracle
     * true.
     */
    @Test
    public void testUgualiSpaziEsterni() {
        assertTrue(ConfrontoTesti.uguali("A1", " a1 "));
        assertTrue(ConfrontoTesti.uguali("\tA1  ", "a1"));
    }

    /**
     * @brief UTC1.4 Test ConfrontoTesti – Testi diversi.
     *
     * @par Test items
     * class ConfrontoTesti: uguali
     * @par Input
     * "A1", "A2" e "A1", "A10".
     * @par Oracle
     * false.
     */
    @Test
    public void testUgualiTestiDiversi() {
        assertFalse(ConfrontoTesti.uguali("A1", "A2"));
        assertFalse(ConfrontoTesti.uguali("A1", "A10"));
    }

    /**
     * @brief UTC1.5 Test ConfrontoTesti – Gli spazi interni sono significativi.
     *
     * @par Test items
     * class ConfrontoTesti: uguali
     * @par Input
     * "A 1", "A1".
     * @par Oracle
     * false.
     */
    @Test
    public void testUgualiSpazioInterno() {
        assertFalse(ConfrontoTesti.uguali("A 1", "A1"));
    }

    /**
     * @brief UTC1.6 Test ConfrontoTesti – Due testi vuoti (valore limite).
     *
     * @par Test items
     * class ConfrontoTesti: uguali
     * @par Input
     * "", " ".
     * @par Oracle
     * true (entrambi vuoti dopo il trim).
     */
    @Test
    public void testUgualiTestiVuoti() {
        assertTrue(ConfrontoTesti.uguali("", "   "));
    }

    /**
     * @brief UTC1.7 Test ConfrontoTesti – Il risultato non dipende dalla lingua del sistema.
     *
     * @par Test items
     * class ConfrontoTesti: uguali, contiene
     * @par Input
     * lingua turca (dove "I" minuscola è "ı"), "TITOLO", "titolo".
     * @par Oracle
     * true.
     */
    @Test
    public void testUgualiIndipendenteDallaLingua() {
        Locale.setDefault(new Locale("tr", "TR"));
        assertTrue(ConfrontoTesti.uguali("TITOLO", "titolo"));
        assertTrue(ConfrontoTesti.contiene("AULA INFORMATICA", "info"));
    }

    /**
     * @brief UTC1.8 Test ConfrontoTesti – Parte contenuta (esempio del contratto).
     *
     * @par Test items
     * class ConfrontoTesti: contiene
     * @par Input
     * "Aula Magna", "magn".
     * @par Oracle
     * true.
     */
    @Test
    public void testContieneParteContenuta() {
        assertTrue(ConfrontoTesti.contiene("Aula Magna", "magn"));
    }

    /**
     * @brief UTC1.9 Test ConfrontoTesti – Parte all'inizio e alla fine del testo.
     *
     * @par Test items
     * class ConfrontoTesti: contiene
     * @par Input
     * "Aula Magna" con "AULA" e con "gna".
     * @par Oracle
     * true.
     */
    @Test
    public void testContieneParteAgliEstremi() {
        assertTrue(ConfrontoTesti.contiene("Aula Magna", "AULA"));
        assertTrue(ConfrontoTesti.contiene("Aula Magna", "gna"));
    }

    /**
     * @brief UTC1.10 Test ConfrontoTesti – Parte assente.
     *
     * @par Test items
     * class ConfrontoTesti: contiene
     * @par Input
     * "Aula Magna", "rossa".
     * @par Oracle
     * false.
     */
    @Test
    public void testContieneParteAssente() {
        assertFalse(ConfrontoTesti.contiene("Aula Magna", "rossa"));
    }

    /**
     * @brief UTC1.11 Test ConfrontoTesti – Parte più lunga del testo.
     *
     * @par Test items
     * class ConfrontoTesti: contiene
     * @par Input
     * "Aula", "Aula Magna".
     * @par Oracle
     * false.
     */
    @Test
    public void testContienePartePiuLunga() {
        assertFalse(ConfrontoTesti.contiene("Aula", "Aula Magna"));
    }

    /**
     * @brief UTC1.12 Test ConfrontoTesti – Parte vuota (valore limite).
     *
     * @par Test items
     * class ConfrontoTesti: contiene
     * @par Input
     * "Aula Magna" con "" e con " ".
     * @par Oracle
     * true.
     */
    @Test
    public void testContieneParteVuota() {
        assertTrue(ConfrontoTesti.contiene("Aula Magna", ""));
        assertTrue(ConfrontoTesti.contiene("Aula Magna", "   "));
        assertTrue(ConfrontoTesti.contiene("", ""));
    }

    /**
     * @brief UTC1.13 Test ConfrontoTesti – Gli spazi esterni della parte non contano.
     *
     * @par Test items
     * class ConfrontoTesti: contiene
     * @par Input
     * "Aula Magna", " magna ".
     * @par Oracle
     * true.
     */
    @Test
    public void testContieneParteConSpaziEsterni() {
        assertTrue(ConfrontoTesti.contiene("Aula Magna", " magna "));
    }

    /**
     * @brief UTC1.14 Test ConfrontoTesti – Testo e parte uguali.
     *
     * @par Test items
     * class ConfrontoTesti: contiene
     * @par Input
     * "Aula", "aula".
     * @par Oracle
     * true.
     */
    @Test
    public void testContieneTestoUguale() {
        assertTrue(ConfrontoTesti.contiene("Aula", "aula"));
    }

    /**
     * @brief UTC1.15 Test ConfrontoTesti – Testo null.
     *
     * @par Test items
     * class ConfrontoTesti: vuoto
     * @par Input
     * null.
     * @par Oracle
     * true.
     */
    @Test
    public void testVuotoNull() {
        assertTrue(ConfrontoTesti.vuoto(null));
    }

    /**
     * @brief UTC1.16 Test ConfrontoTesti – Stringa vuota.
     *
     * @par Test items
     * class ConfrontoTesti: vuoto
     * @par Input
     * "".
     * @par Oracle
     * true.
     */
    @Test
    public void testVuotoStringaVuota() {
        assertTrue(ConfrontoTesti.vuoto(""));
    }

    /**
     * @brief UTC1.17 Test ConfrontoTesti – Solo spazi e tabulazioni.
     *
     * @par Test items
     * class ConfrontoTesti: vuoto
     * @par Input
     * " \t ".
     * @par Oracle
     * true.
     */
    @Test
    public void testVuotoSoloSpazi() {
        assertTrue(ConfrontoTesti.vuoto("  \t "));
    }

    /**
     * @brief UTC1.18 Test ConfrontoTesti – Testo con almeno un carattere (valore limite).
     *
     * @par Test items
     * class ConfrontoTesti: vuoto
     * @par Input
     * " a ".
     * @par Oracle
     * false.
     */
    @Test
    public void testVuotoConContenuto() {
        assertFalse(ConfrontoTesti.vuoto(" a "));
        assertFalse(ConfrontoTesti.vuoto("Aula Magna"));
    }
}
