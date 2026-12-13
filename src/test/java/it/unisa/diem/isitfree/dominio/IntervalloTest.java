/**
 * @file IntervalloTest.java
 * @brief Test di unità della classe Intervallo.
 * @author Massimiliano Spadoni
 * @date 10 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica validazione, sovrapposizione, confronto con un istante e
 *        uguaglianza degli intervalli.
 *
 * Casi di test: UTC6.1–UTC6.26 (modello della lezione 18).
 */
public class IntervalloTest {

    private LocalDate data;
    private LocalTime nove;
    private LocalTime undici;
    private Intervallo intervallo;

    /**
     * @brief Prepara l'intervallo di riferimento: lunedì 14/12/2026 dalle 9:00 alle 11:00.
     *
     * @throws DatiNonValidiException mai: i dati sono validi.
     */
    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        data = LocalDate.of(2026, 12, 14);
        nove = LocalTime.of(9, 0);
        undici = LocalTime.of(11, 0);
        intervallo = new Intervallo(data, nove, undici);
    }

    /**
     * @brief Crea un intervallo nella data di riferimento.
     *
     * @param[in] inizio Ora di inizio, nel formato "hh:mm".
     * @param[in] fine Ora di fine, nel formato "hh:mm".
     * @return L'intervallo creato.
     * @throws DatiNonValidiException se gli orari non sono validi.
     */
    private Intervallo intervalloDelGiorno(String inizio, String fine) throws DatiNonValidiException {
        return new Intervallo(data, LocalTime.parse(inizio), LocalTime.parse(fine));
    }

    /**
     * @brief UTC6.1 Test Intervallo – Costruttore con dati validi.
     *
     * @par Test items
     * class Intervallo: costruttore, getData, getOraInizio, getOraFine
     * @par Input
     * 14/12/2026, 9:00, 11:00.
     * @par Oracle
     * i getter restituiscono i tre valori.
     */
    @Test
    public void testCostruttoreDatiValidi() {
        assertEquals(data, intervallo.getData());
        assertEquals(nove, intervallo.getOraInizio());
        assertEquals(undici, intervallo.getOraFine());
    }

    /**
     * @brief UTC6.2 Test Intervallo – Durata minima di un'ora (valore limite valido).
     *
     * @par Test items
     * class Intervallo: costruttore, getOraFine
     * @par Input
     * 9:00-10:00.
     * @par Oracle
     * intervallo creato.
     */
    @Test
    public void testCostruttoreDurataMinimaUnOra() throws DatiNonValidiException {
        Intervallo breve = intervalloDelGiorno("09:00", "10:00");
        assertEquals(LocalTime.of(10, 0), breve.getOraFine());
    }

    /**
     * @brief UTC6.3 Test Intervallo – Data mancante.
     *
     * @par Test items
     * class Intervallo: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * data null.
     * @par Oracle
     * DatiNonValidiException con il solo campo `data`, motivo "campo obbligatorio".
     */
    @Test
    public void testCostruttoreDataNull() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Intervallo(null, nove, undici));
        assertEquals(1, e.getErrori().size());
        assertEquals("campo obbligatorio", e.getErrori().get("data"));
    }

    /**
     * @brief UTC6.4 Test Intervallo – Ora di inizio mancante.
     *
     * @par Test items
     * class Intervallo: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * oraInizio null.
     * @par Oracle
     * DatiNonValidiException con il solo campo `oraInizio`.
     */
    @Test
    public void testCostruttoreOraInizioNull() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Intervallo(data, null, undici));
        assertEquals(Arrays.asList("oraInizio"), new ArrayList<>(e.getErrori().keySet()));
        assertEquals("campo obbligatorio", e.getErrori().get("oraInizio"));
    }

    /**
     * @brief UTC6.5 Test Intervallo – Ora di fine mancante.
     *
     * @par Test items
     * class Intervallo: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * oraFine null.
     * @par Oracle
     * DatiNonValidiException con il solo campo `oraFine`.
     */
    @Test
    public void testCostruttoreOraFineNull() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Intervallo(data, nove, null));
        assertEquals(Arrays.asList("oraFine"), new ArrayList<>(e.getErrori().keySet()));
        assertEquals("campo obbligatorio", e.getErrori().get("oraFine"));
    }

    /**
     * @brief UTC6.6 Test Intervallo – Tutti i valori mancanti.
     *
     * @par Test items
     * class Intervallo: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * null, null, null.
     * @par Oracle
     * campi `data`, `oraInizio`, `oraFine` in quest'ordine.
     */
    @Test
    public void testCostruttoreTuttiNull() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Intervallo(null, null, null));
        assertEquals(Arrays.asList("data", "oraInizio", "oraFine"),
                new ArrayList<>(e.getErrori().keySet()));
    }

    /**
     * @brief UTC6.7 Test Intervallo – Ora di fine uguale all'inizio (valore limite).
     *
     * @par Test items
     * class Intervallo: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * 9:00-9:00.
     * @par Oracle
     * campo `oraFine`, motivo "deve essere successiva all'ora di inizio".
     */
    @Test
    public void testCostruttoreFineUgualeInizio() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> intervalloDelGiorno("09:00", "09:00"));
        assertEquals(1, e.getErrori().size());
        assertEquals("deve essere successiva all'ora di inizio", e.getErrori().get("oraFine"));
    }

    /**
     * @brief UTC6.8 Test Intervallo – Ora di fine precedente all'inizio.
     *
     * @par Test items
     * class Intervallo: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * 11:00-9:00.
     * @par Oracle
     * il solo campo `oraFine`.
     */
    @Test
    public void testCostruttoreFinePrecedenteInizio() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> intervalloDelGiorno("11:00", "09:00"));
        assertEquals(Arrays.asList("oraFine"), new ArrayList<>(e.getErrori().keySet()));
    }

    /**
     * @brief UTC6.9 Test Intervallo – Più errori insieme.
     *
     * @par Test items
     * class Intervallo: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * data null, 11:00-9:00.
     * @par Oracle
     * campi `data` e `oraFine`.
     */
    @Test
    public void testCostruttoreDataNullEFineNonSuccessiva() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Intervallo(null, undici, nove));
        assertEquals(Arrays.asList("data", "oraFine"), new ArrayList<>(e.getErrori().keySet()));
    }

    /**
     * @brief UTC6.10 Test Intervallo – Stesso intervallo.
     *
     * @par Test items
     * class Intervallo: costruttore, siSovrappone
     * @par Input
     * 9:00-11:00 con 9:00-11:00.
     * @par Oracle
     * true.
     */
    @Test
    public void testSiSovrapponeStessoIntervallo() throws DatiNonValidiException {
        assertTrue(intervallo.siSovrappone(intervalloDelGiorno("09:00", "11:00")));
    }

    /**
     * @brief UTC6.11 Test Intervallo – Intervalli contigui (esempio del contratto).
     *
     * @par Test items
     * class Intervallo: costruttore, siSovrappone
     * @par Input
     * 9:00-11:00 con 11:00-13:00 e con 7:00-9:00.
     * @par Oracle
     * false in entrambi i versi.
     */
    @Test
    public void testSiSovrapponeIntervalliContigui() throws DatiNonValidiException {
        Intervallo dopo = intervalloDelGiorno("11:00", "13:00");
        Intervallo prima = intervalloDelGiorno("08:00", "09:00");
        assertFalse(intervallo.siSovrappone(dopo));
        assertFalse(dopo.siSovrappone(intervallo));
        assertFalse(intervallo.siSovrappone(prima));
        assertFalse(prima.siSovrappone(intervallo));
    }

    /**
     * @brief UTC6.12 Test Intervallo – Sovrapposizione di un minuto alla fine (valore limite).
     *
     * @par Test items
     * class Intervallo: costruttore, siSovrappone
     * @par Input
     * 9:00-11:00 con 10:59-13:00.
     * @par Oracle
     * true in entrambi i versi.
     */
    @Test
    public void testSiSovrapponeUnMinutoAllaFine() throws DatiNonValidiException {
        Intervallo altro = intervalloDelGiorno("10:59", "13:00");
        assertTrue(intervallo.siSovrappone(altro));
        assertTrue(altro.siSovrappone(intervallo));
    }

    /**
     * @brief UTC6.13 Test Intervallo – Sovrapposizione di un minuto all'inizio (valore limite).
     *
     * @par Test items
     * class Intervallo: costruttore, siSovrappone
     * @par Input
     * 9:00-11:00 con 8:00-9:01.
     * @par Oracle
     * true in entrambi i versi.
     */
    @Test
    public void testSiSovrapponeUnMinutoAllInizio() throws DatiNonValidiException {
        Intervallo altro = intervalloDelGiorno("08:00", "09:01");
        assertTrue(intervallo.siSovrappone(altro));
        assertTrue(altro.siSovrappone(intervallo));
    }

    /**
     * @brief UTC6.14 Test Intervallo – Un intervallo contenuto nell'altro.
     *
     * @par Test items
     * class Intervallo: costruttore, siSovrappone
     * @par Input
     * 9:00-11:00 con 9:30-10:00.
     * @par Oracle
     * true in entrambi i versi.
     */
    @Test
    public void testSiSovrapponeIntervalloContenuto() throws DatiNonValidiException {
        Intervallo interno = intervalloDelGiorno("09:30", "10:30");
        assertTrue(intervallo.siSovrappone(interno));
        assertTrue(interno.siSovrappone(intervallo));
    }

    /**
     * @brief UTC6.15 Test Intervallo – Intervalli disgiunti nello stesso giorno.
     *
     * @par Test items
     * class Intervallo: costruttore, siSovrappone
     * @par Input
     * 9:00-11:00 con 14:00-16:00.
     * @par Oracle
     * false.
     */
    @Test
    public void testSiSovrapponeIntervalliDisgiunti() throws DatiNonValidiException {
        assertFalse(intervallo.siSovrappone(intervalloDelGiorno("14:00", "16:00")));
    }

    /**
     * @brief UTC6.16 Test Intervallo – Stesso orario in date diverse.
     *
     * @par Test items
     * class Intervallo: costruttore, siSovrappone
     * @par Input
     * 9:00-11:00 del 14/12 e del 15/12.
     * @par Oracle
     * false.
     */
    @Test
    public void testSiSovrapponeDataDiversa() throws DatiNonValidiException {
        Intervallo giornoDopo = new Intervallo(data.plusDays(1), nove, undici);
        assertFalse(intervallo.siSovrappone(giornoDopo));
        assertFalse(giornoDopo.siSovrappone(intervallo));
    }

    /**
     * @brief UTC6.17 Test Intervallo – Istante uguale all'inizio (valore limite).
     *
     * @par Test items
     * class Intervallo: iniziaPrimaDi
     * @par Input
     * 14/12/2026 9:00.
     * @par Oracle
     * false (l'intervallo non è ancora iniziato).
     */
    @Test
    public void testIniziaPrimaDiIstanteUgualeAllInizio() {
        assertFalse(intervallo.iniziaPrimaDi(LocalDateTime.of(data, nove)));
    }

    /**
     * @brief UTC6.18 Test Intervallo – Istante un minuto dopo l'inizio.
     *
     * @par Test items
     * class Intervallo: iniziaPrimaDi
     * @par Input
     * 14/12/2026 9:01.
     * @par Oracle
     * true.
     */
    @Test
    public void testIniziaPrimaDiUnMinutoDopo() {
        assertTrue(intervallo.iniziaPrimaDi(LocalDateTime.of(data, LocalTime.of(9, 1))));
    }

    /**
     * @brief UTC6.19 Test Intervallo – Istante un minuto prima dell'inizio.
     *
     * @par Test items
     * class Intervallo: iniziaPrimaDi
     * @par Input
     * 14/12/2026 8:59.
     * @par Oracle
     * false.
     */
    @Test
    public void testIniziaPrimaDiUnMinutoPrima() {
        assertFalse(intervallo.iniziaPrimaDi(LocalDateTime.of(data, LocalTime.of(8, 59))));
    }

    /**
     * @brief UTC6.20 Test Intervallo – Istante durante e dopo l'intervallo.
     *
     * @par Test items
     * class Intervallo: iniziaPrimaDi
     * @par Input
     * 14/12 10:00 e 15/12 0:00.
     * @par Oracle
     * true.
     */
    @Test
    public void testIniziaPrimaDiIntervalloInCorsoOTrascorso() {
        assertTrue(intervallo.iniziaPrimaDi(LocalDateTime.of(data, LocalTime.of(10, 0))));
        assertTrue(intervallo.iniziaPrimaDi(data.plusDays(1).atStartOfDay()));
    }

    /**
     * @brief UTC6.21 Test Intervallo – Istante in un giorno precedente, a un'ora successiva.
     *
     * @par Test items
     * class Intervallo: iniziaPrimaDi
     * @par Input
     * 13/12/2026 23:59.
     * @par Oracle
     * false.
     */
    @Test
    public void testIniziaPrimaDiGiornoPrecedente() {
        assertFalse(intervallo.iniziaPrimaDi(LocalDateTime.of(data.minusDays(1), LocalTime.of(23, 59))));
    }

    /**
     * @brief UTC6.22 Test Intervallo – Stesso orario in un'altra data.
     *
     * @par Test items
     * class Intervallo: conData, getData, getOraInizio, getOraFine
     * @par Input
     * 21/12/2026.
     * @par Oracle
     * nuovo intervallo 21/12 9:00-11:00; l'originale non cambia.
     */
    @Test
    public void testConData() {
        LocalDate nuovaData = LocalDate.of(2026, 12, 21);
        Intervallo copia = intervallo.conData(nuovaData);
        assertEquals(nuovaData, copia.getData());
        assertEquals(nove, copia.getOraInizio());
        assertEquals(undici, copia.getOraFine());
        assertEquals(data, intervallo.getData());
        assertNotSame(intervallo, copia);
    }

    /**
     * @brief UTC6.23 Test Intervallo – Stessa data.
     *
     * @par Test items
     * class Intervallo: conData
     * @par Input
     * 14/12/2026.
     * @par Oracle
     * un intervallo uguale all'originale.
     */
    @Test
    public void testConDataStessaData() {
        assertEquals(intervallo, intervallo.conData(data));
    }

    /**
     * @brief UTC6.24 Test Intervallo – Intervalli con gli stessi dati.
     *
     * @par Test items
     * class Intervallo: costruttore, equals, hashCode
     * @par Input
     * due oggetti 14/12 9:00-11:00.
     * @par Oracle
     * uguali, con lo stesso hashCode.
     */
    @Test
    public void testEqualsStessiDati() throws DatiNonValidiException {
        Intervallo altro = intervalloDelGiorno("09:00", "11:00");
        assertTrue(intervallo.equals(altro));
        assertTrue(altro.equals(intervallo));
        assertEquals(intervallo.hashCode(), altro.hashCode());
        assertTrue(intervallo.equals(intervallo));
    }

    /**
     * @brief UTC6.25 Test Intervallo – Intervalli che differiscono per un solo valore.
     *
     * @par Test items
     * class Intervallo: costruttore, equals
     * @par Input
     * data, ora di inizio od ora di fine diverse.
     * @par Oracle
     * false.
     */
    @Test
    public void testEqualsDatiDiversi() throws DatiNonValidiException {
        assertFalse(intervallo.equals(new Intervallo(data.plusDays(1), nove, undici)));
        assertFalse(intervallo.equals(intervalloDelGiorno("09:30", "11:00")));
        assertFalse(intervallo.equals(intervalloDelGiorno("09:00", "11:30")));
    }

    /**
     * @brief UTC6.26 Test Intervallo – Confronto con null e con un oggetto di un'altra classe.
     *
     * @par Test items
     * class Intervallo: equals
     * @par Input
     * null, una stringa.
     * @par Oracle
     * false.
     */
    @Test
    public void testEqualsNullEAltraClasse() {
        assertFalse(intervallo.equals(null));
        assertFalse(intervallo.equals("14/12/2026 09:00-11:00"));
    }

    /**
     * @brief UTC6.27 Test Intervallo – Durata inferiore a un'ora rifiutata.
     */
    @Test
    public void testCostruttoreDurataInferioreAdUnOra() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> intervalloDelGiorno("09:00", "09:59"));
        assertTrue(e.getErrori().containsKey("oraFine"));
    }

    /**
     * @brief UTC6.28 Test Intervallo – Sabato e domenica consentiti.
     */
    @Test
    public void testCostruttoreSabatoEDomenicaConsentiti() throws DatiNonValidiException {
        LocalDate sabato = LocalDate.of(2026, 12, 19);
        LocalDate domenica = LocalDate.of(2026, 12, 20);
        assertEquals(sabato, new Intervallo(sabato, nove, undici).getData());
        assertEquals(domenica, new Intervallo(domenica, nove, undici).getData());
    }

    /**
     * @brief UTC6.29 Test Intervallo – Ora di inizio prima delle 08:00 rifiutata.
     */
    @Test
    public void testCostruttoreOraInizioPrimaDelleOtto() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> intervalloDelGiorno("07:59", "09:00"));
        assertTrue(e.getErrori().containsKey("oraInizio"));
    }

    /**
     * @brief UTC6.30 Test Intervallo – Ora di inizio dopo le 21:00 rifiutata.
     */
    @Test
    public void testCostruttoreOraInizioOltreLimite() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> intervalloDelGiorno("21:01", "22:00"));
        assertTrue(e.getErrori().containsKey("oraInizio"));
    }

    /**
     * @brief UTC6.31 Test Intervallo – Ora di fine dopo le 22:00 rifiutata.
     */
    @Test
    public void testCostruttoreOraFineOltreLimite() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> intervalloDelGiorno("20:30", "22:01"));
        assertTrue(e.getErrori().containsKey("oraFine"));
    }

    /**
     * @brief UTC6.32 Test Intervallo – Estremi consentiti (08:00-09:00 e 21:00-22:00).
     */
    @Test
    public void testCostruttoreEstremiConsentiti() throws DatiNonValidiException {
        LocalDate sabato = LocalDate.of(2026, 12, 19);
        Intervallo apertura = new Intervallo(data, LocalTime.of(8, 0), LocalTime.of(9, 0));
        Intervallo chiusura = new Intervallo(sabato, LocalTime.of(21, 0), LocalTime.of(22, 0));
        assertEquals(LocalTime.of(8, 0), apertura.getOraInizio());
        assertEquals(LocalTime.of(22, 0), chiusura.getOraFine());
    }
}
