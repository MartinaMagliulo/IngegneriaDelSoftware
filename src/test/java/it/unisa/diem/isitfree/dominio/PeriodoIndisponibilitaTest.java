/**
 * @file PeriodoIndisponibilitaTest.java
 * @brief Test unitari di PeriodoIndisponibilita (UTC40.1-UTC40.7).
 * @author Federica Salerno
 * @date 14 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @brief Test di unità per PeriodoIndisponibilita (FI1.26, FI1.27).
 */
public class PeriodoIndisponibilitaTest {

    private static final LocalDate INIZIO = LocalDate.of(2026, 12, 15);
    private static final LocalDate FINE = LocalDate.of(2026, 12, 20);

    /**
     * @brief UTC40.1 Test PeriodoIndisponibilita – Creazione valida su più giorni.
     */
    @Test
    public void testCreazioneValida() throws DatiNonValidiException {
        PeriodoIndisponibilita p = new PeriodoIndisponibilita(INIZIO, FINE);
        assertEquals(INIZIO, p.getDataInizio());
        assertEquals(FINE, p.getDataFine());
        assertEquals("15/12/2026 – 20/12/2026", p.toString());
    }

    /**
     * @brief UTC40.2 Test PeriodoIndisponibilita – Periodo di un solo giorno (valore limite).
     */
    @Test
    public void testUnSoloGiorno() throws DatiNonValidiException {
        PeriodoIndisponibilita p = new PeriodoIndisponibilita(INIZIO, INIZIO);
        assertTrue(p.contiene(INIZIO));
        assertFalse(p.contiene(INIZIO.minusDays(1)));
        assertFalse(p.contiene(INIZIO.plusDays(1)));
    }

    /**
     * @brief UTC40.3 Test PeriodoIndisponibilita – Date mancanti segnalate insieme.
     */
    @Test
    public void testDateNull() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> new PeriodoIndisponibilita(null, null));
        assertTrue(e.getErrori().containsKey(PeriodoIndisponibilita.CAMPO_DATA_INIZIO));
        assertTrue(e.getErrori().containsKey(PeriodoIndisponibilita.CAMPO_DATA_FINE));
    }

    /**
     * @brief UTC40.4 Test PeriodoIndisponibilita – Data di fine precedente alla data di inizio.
     */
    @Test
    public void testFinePrecedenteAInizio() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> new PeriodoIndisponibilita(FINE, INIZIO));
        assertEquals(1, e.getErrori().size());
        assertTrue(e.getErrori().containsKey(PeriodoIndisponibilita.CAMPO_DATA_FINE));
    }

    /**
     * @brief UTC40.5 Test PeriodoIndisponibilita – Appartenenza agli estremi e fuori fascia.
     */
    @Test
    public void testContiene() throws DatiNonValidiException {
        PeriodoIndisponibilita p = new PeriodoIndisponibilita(INIZIO, FINE);
        assertFalse(p.contiene(INIZIO.minusDays(1)));
        assertTrue(p.contiene(INIZIO));
        assertTrue(p.contiene(LocalDate.of(2026, 12, 17)));
        assertTrue(p.contiene(FINE));
        assertFalse(p.contiene(FINE.plusDays(1)));
    }

    /**
     * @brief UTC40.6 Test PeriodoIndisponibilita – Scadenza rispetto alla data odierna (FI1.27).
     */
    @Test
    public void testScadutoRispettoA() throws DatiNonValidiException {
        PeriodoIndisponibilita p = new PeriodoIndisponibilita(INIZIO, FINE);
        assertFalse(p.scadutoRispettoA(INIZIO));
        assertFalse(p.scadutoRispettoA(FINE));
        assertTrue(p.scadutoRispettoA(FINE.plusDays(1)));
    }

    /**
     * @brief UTC40.7 Test PeriodoIndisponibilita – Uguaglianza e hashCode.
     */
    @Test
    public void testEqualsEHashCode() throws DatiNonValidiException {
        PeriodoIndisponibilita p1 = new PeriodoIndisponibilita(INIZIO, FINE);
        PeriodoIndisponibilita p2 = new PeriodoIndisponibilita(INIZIO, FINE);
        PeriodoIndisponibilita p3 = new PeriodoIndisponibilita(INIZIO, FINE.plusDays(1));
        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
        assertNotEquals(p1, p3);
        assertNotEquals(p1, null);
        assertNotEquals(p1, "15/12/2026");
    }
}
