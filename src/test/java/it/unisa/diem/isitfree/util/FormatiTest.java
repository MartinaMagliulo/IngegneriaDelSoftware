/**
 * @file FormatiTest.java
 * @brief Test di unità della classe Formati.
 * @author Federica Salerno
 * @date 9 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica la scrittura di date e orari (gg/mm/aaaa, hh:mm) e la
 *        lettura di orari e numeri interi digitati dall'Operatore.
 *
 * Casi di test: UTC2.1–UTC2.28 (modello della lezione 18).
 */
public class FormatiTest {

    private LocalDate data;
    private LocalTime ora;

    /**
     * @brief Prepara una data e un orario con giorno, mese e ora di una sola cifra.
     */
    @BeforeEach
    public void setUp() {
        data = LocalDate.of(2026, 12, 7);
        ora = LocalTime.of(9, 0);
    }

    /**
     * @brief UTC2.1 Test Formati – Data con giorno di una cifra (esempio del contratto).
     *
     * @par Test items
     * class Formati: data
     * @par Input
     * 7 dicembre 2026.
     * @par Oracle
     * "07/12/2026", 10 caratteri.
     */
    @Test
    public void testDataGiornoDiUnaCifra() {
        String testo = Formati.data(data);
        assertEquals("07/12/2026", testo);
        assertEquals(10, testo.length());
    }

    /**
     * @brief UTC2.2 Test Formati – Data con giorno e mese di una cifra.
     *
     * @par Test items
     * class Formati: data
     * @par Input
     * 1 gennaio 2027.
     * @par Oracle
     * "01/01/2027".
     */
    @Test
    public void testDataPrimoGennaio() {
        assertEquals("01/01/2027", Formati.data(LocalDate.of(2027, 1, 1)));
    }

    /**
     * @brief UTC2.3 Test Formati – Ultimo giorno dell'anno.
     *
     * @par Test items
     * class Formati: data
     * @par Input
     * 31 dicembre 2026.
     * @par Oracle
     * "31/12/2026".
     */
    @Test
    public void testDataUltimoGiornoDellAnno() {
        assertEquals("31/12/2026", Formati.data(LocalDate.of(2026, 12, 31)));
    }

    /**
     * @brief UTC2.4 Test Formati – Orario con ora di una cifra (esempio del contratto).
     *
     * @par Test items
     * class Formati: ora
     * @par Input
     * 9:00.
     * @par Oracle
     * "09:00", 5 caratteri.
     */
    @Test
    public void testOraDiUnaCifra() {
        String testo = Formati.ora(ora);
        assertEquals("09:00", testo);
        assertEquals(5, testo.length());
    }

    /**
     * @brief UTC2.5 Test Formati – Mezzanotte (valore limite inferiore).
     *
     * @par Test items
     * class Formati: ora
     * @par Input
     * 0:00.
     * @par Oracle
     * "00:00".
     */
    @Test
    public void testOraMezzanotte() {
        assertEquals("00:00", Formati.ora(LocalTime.MIDNIGHT));
    }

    /**
     * @brief UTC2.6 Test Formati – I secondi non sono riportati.
     *
     * @par Test items
     * class Formati: ora
     * @par Input
     * 23:59:59.
     * @par Oracle
     * "23:59".
     */
    @Test
    public void testOraSecondiIgnorati() {
        assertEquals("23:59", Formati.ora(LocalTime.of(23, 59, 59)));
    }

    /**
     * @brief UTC2.7 Test Formati – Orario nel formato hh:mm.
     *
     * @par Test items
     * class Formati: leggiOra
     * @par Input
     * "09:30".
     * @par Oracle
     * 9:30.
     */
    @Test
    public void testLeggiOraDueCifre() {
        assertEquals(Optional.of(LocalTime.of(9, 30)), Formati.leggiOra("09:30"));
    }

    /**
     * @brief UTC2.8 Test Formati – Orario nel formato h:mm.
     *
     * @par Test items
     * class Formati: leggiOra
     * @par Input
     * "9:30".
     * @par Oracle
     * 9:30.
     */
    @Test
    public void testLeggiOraUnaCifra() {
        assertEquals(Optional.of(LocalTime.of(9, 30)), Formati.leggiOra("9:30"));
    }

    /**
     * @brief UTC2.9 Test Formati – Spazi iniziali e finali ignorati.
     *
     * @par Test items
     * class Formati: leggiOra
     * @par Input
     * " 14:05 ".
     * @par Oracle
     * 14:05.
     */
    @Test
    public void testLeggiOraSpaziEsterni() {
        assertEquals(Optional.of(LocalTime.of(14, 5)), Formati.leggiOra("  14:05 "));
    }

    /**
     * @brief UTC2.10 Test Formati – Valori limite validi.
     *
     * @par Test items
     * class Formati: leggiOra
     * @par Input
     * "0:00", "00:00", "23:59".
     * @par Oracle
     * 0:00, 0:00, 23:59.
     */
    @Test
    public void testLeggiOraLimitiValidi() {
        assertEquals(Optional.of(LocalTime.MIDNIGHT), Formati.leggiOra("0:00"));
        assertEquals(Optional.of(LocalTime.MIDNIGHT), Formati.leggiOra("00:00"));
        assertEquals(Optional.of(LocalTime.of(23, 59)), Formati.leggiOra("23:59"));
    }

    /**
     * @brief UTC2.11 Test Formati – Ora 24 (primo valore fuori intervallo).
     *
     * @par Test items
     * class Formati: leggiOra
     * @par Input
     * "24:00".
     * @par Oracle
     * risultato vuoto.
     */
    @Test
    public void testLeggiOraVentiquattro() {
        assertFalse(Formati.leggiOra("24:00").isPresent());
    }

    /**
     * @brief UTC2.12 Test Formati – Minuti 60 (primo valore fuori intervallo).
     *
     * @par Test items
     * class Formati: leggiOra
     * @par Input
     * "9:60".
     * @par Oracle
     * risultato vuoto.
     */
    @Test
    public void testLeggiOraMinutiSessanta() {
        assertFalse(Formati.leggiOra("9:60").isPresent());
    }

    /**
     * @brief UTC2.13 Test Formati – Minuti di una sola cifra.
     *
     * @par Test items
     * class Formati: leggiOra
     * @par Input
     * "9:5".
     * @par Oracle
     * risultato vuoto.
     */
    @Test
    public void testLeggiOraMinutiDiUnaCifra() {
        assertFalse(Formati.leggiOra("9:5").isPresent());
    }

    /**
     * @brief UTC2.14 Test Formati – Ora di tre cifre.
     *
     * @par Test items
     * class Formati: leggiOra
     * @par Input
     * "009:30".
     * @par Oracle
     * risultato vuoto.
     */
    @Test
    public void testLeggiOraTreCifre() {
        assertFalse(Formati.leggiOra("009:30").isPresent());
    }

    /**
     * @brief UTC2.15 Test Formati – Separatore assente o diverso dai due punti.
     *
     * @par Test items
     * class Formati: leggiOra
     * @par Input
     * "0930", "9.30".
     * @par Oracle
     * risultato vuoto.
     */
    @Test
    public void testLeggiOraSeparatoreErrato() {
        assertFalse(Formati.leggiOra("0930").isPresent());
        assertFalse(Formati.leggiOra("9.30").isPresent());
    }

    /**
     * @brief UTC2.16 Test Formati – Orario con i secondi.
     *
     * @par Test items
     * class Formati: leggiOra
     * @par Input
     * "09:30:00".
     * @par Oracle
     * risultato vuoto.
     */
    @Test
    public void testLeggiOraConSecondi() {
        assertFalse(Formati.leggiOra("09:30:00").isPresent());
    }

    /**
     * @brief UTC2.17 Test Formati – Testo non numerico od ora negativa.
     *
     * @par Test items
     * class Formati: leggiOra
     * @par Input
     * "nove", "-1:00".
     * @par Oracle
     * risultato vuoto.
     */
    @Test
    public void testLeggiOraTestoNonValido() {
        assertFalse(Formati.leggiOra("nove").isPresent());
        assertFalse(Formati.leggiOra("-1:00").isPresent());
    }

    /**
     * @brief UTC2.18 Test Formati – Testo null o vuoto.
     *
     * @par Test items
     * class Formati: leggiOra
     * @par Input
     * null, "", " ".
     * @par Oracle
     * risultato vuoto.
     */
    @Test
    public void testLeggiOraNullOVuoto() {
        assertFalse(Formati.leggiOra(null).isPresent());
        assertFalse(Formati.leggiOra("").isPresent());
        assertFalse(Formati.leggiOra("   ").isPresent());
    }

    /**
     * @brief UTC2.19 Test Formati – leggiOra() rilegge ciò che scrive ora().
     *
     * @par Test items
     * class Formati: leggiOra, ora
     * @par Input
     * 9:00 scritto con ora().
     * @par Oracle
     * 9:00.
     */
    @Test
    public void testLeggiOraInversaDiOra() {
        assertEquals(Optional.of(ora), Formati.leggiOra(Formati.ora(ora)));
    }

    /**
     * @brief UTC2.20 Test Formati – Intero positivo.
     *
     * @par Test items
     * class Formati: leggiIntero
     * @par Input
     * "12".
     * @par Oracle
     * 12.
     */
    @Test
    public void testLeggiInteroPositivo() {
        assertEquals(Optional.of(12), Formati.leggiIntero("12"));
    }

    /**
     * @brief UTC2.21 Test Formati – Intero negativo (piano interrato).
     *
     * @par Test items
     * class Formati: leggiIntero
     * @par Input
     * "-1".
     * @par Oracle
     * -1.
     */
    @Test
    public void testLeggiInteroNegativo() {
        assertEquals(Optional.of(-1), Formati.leggiIntero("-1"));
    }

    /**
     * @brief UTC2.22 Test Formati – Segno più e zero.
     *
     * @par Test items
     * class Formati: leggiIntero
     * @par Input
     * "+3", "0".
     * @par Oracle
     * 3, 0.
     */
    @Test
    public void testLeggiInteroSegnoPiuEZero() {
        assertEquals(Optional.of(3), Formati.leggiIntero("+3"));
        assertEquals(Optional.of(0), Formati.leggiIntero("0"));
    }

    /**
     * @brief UTC2.23 Test Formati – Spazi iniziali e finali ignorati.
     *
     * @par Test items
     * class Formati: leggiIntero
     * @par Input
     * " 42 ".
     * @par Oracle
     * 42.
     */
    @Test
    public void testLeggiInteroSpaziEsterni() {
        assertEquals(Optional.of(42), Formati.leggiIntero("  42 "));
    }

    /**
     * @brief UTC2.24 Test Formati – Numero decimale (esempio del contratto).
     *
     * @par Test items
     * class Formati: leggiIntero
     * @par Input
     * "12,5", "12.5".
     * @par Oracle
     * risultato vuoto.
     */
    @Test
    public void testLeggiInteroDecimale() {
        assertFalse(Formati.leggiIntero("12,5").isPresent());
        assertFalse(Formati.leggiIntero("12.5").isPresent());
    }

    /**
     * @brief UTC2.25 Test Formati – Numero scritto in lettere (esempio del contratto).
     *
     * @par Test items
     * class Formati: leggiIntero
     * @par Input
     * "dieci".
     * @par Oracle
     * risultato vuoto.
     */
    @Test
    public void testLeggiInteroInLettere() {
        assertFalse(Formati.leggiIntero("dieci").isPresent());
    }

    /**
     * @brief UTC2.26 Test Formati – Solo segno o spazio interno.
     *
     * @par Test items
     * class Formati: leggiIntero
     * @par Input
     * "-", "1 2".
     * @par Oracle
     * risultato vuoto.
     */
    @Test
    public void testLeggiInteroMalformato() {
        assertFalse(Formati.leggiIntero("-").isPresent());
        assertFalse(Formati.leggiIntero("1 2").isPresent());
    }

    /**
     * @brief UTC2.27 Test Formati – Testo null o vuoto.
     *
     * @par Test items
     * class Formati: leggiIntero
     * @par Input
     * null, "", " ".
     * @par Oracle
     * risultato vuoto.
     */
    @Test
    public void testLeggiInteroNullOVuoto() {
        assertFalse(Formati.leggiIntero(null).isPresent());
        assertFalse(Formati.leggiIntero("").isPresent());
        assertFalse(Formati.leggiIntero("  ").isPresent());
    }

    /**
     * @brief UTC2.28 Test Formati – Limiti del tipo int.
     *
     * @par Test items
     * class Formati: leggiIntero
     * @par Input
     * "2147483647", "2147483648".
     * @par Oracle
     * Integer.MAX_VALUE; risultato vuoto.
     */
    @Test
    public void testLeggiInteroLimitiDelTipo() {
        assertEquals(Optional.of(Integer.MAX_VALUE), Formati.leggiIntero("2147483647"));
        assertFalse(Formati.leggiIntero("2147483648").isPresent());
    }
}
