/**
 * @file FiltroPrenotazioniTest.java
 * @brief Test di unità della classe FiltroPrenotazioni.
 * @author Massimiliano Spadoni
 * @date 10 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica l'impostazione dei filtri sulle prenotazioni e la loro
 *        combinazione in AND.
 *
 * Casi di test: UTC14.1–UTC14.7 (modello della lezione 18).
 */
public class FiltroPrenotazioniTest {

    private FiltroPrenotazioni filtro;
    private Aula aula;
    private Aula altraAula;
    private Docente docente;
    private Docente altroDocente;
    private Prenotazione prenotazione;

    /**
     * @brief Prepara un filtro vuoto e la prenotazione in A1 di Mario Rossi per
     *        "Ingegneria del Software".
     *
     * @throws DatiNonValidiException mai: i dati sono validi.
     */
    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        filtro = new FiltroPrenotazioni();
        aula = new Aula("A1", "Aula Magna", "Edificio E", 1, 100, EnumSet.noneOf(Dotazione.class));
        altraAula = new Aula("B2", "Aula 2", "Edificio F", 0, 30, EnumSet.noneOf(Dotazione.class));
        docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        altroDocente = new Docente("anna.bianchi@unisa.it", "Anna", "Bianchi");
        Intervallo intervallo = new Intervallo(LocalDate.of(2026, 12, 14), LocalTime.of(9, 0),
                LocalTime.of(11, 0));
        prenotazione = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                intervallo, null);
    }

    /**
     * @brief UTC14.1 Test FiltroPrenotazioni – Filtro appena creato.
     *
     * @par Test items
     * class FiltroPrenotazioni: getAula, getDocente, getDenominazione, soddisfa
     * @par Input
     * nessuno.
     * @par Oracle
     * getter null; ogni prenotazione soddisfa il filtro.
     */
    @Test
    public void testCostruttoreNessunFiltro() {
        assertNull(filtro.getAula());
        assertNull(filtro.getDocente());
        assertNull(filtro.getDenominazione());
        assertTrue(filtro.soddisfa(prenotazione));
    }

    /**
     * @brief UTC14.2 Test FiltroPrenotazioni – Filtro per aula (FI4.2).
     *
     * @par Test items
     * class FiltroPrenotazioni: setAula, getAula, soddisfa
     * @par Input
     * A1, poi B2, poi null.
     * @par Oracle
     * getter coerente; true, false, true.
     */
    @Test
    public void testSetAula() {
        filtro.setAula(aula);
        assertSame(aula, filtro.getAula());
        assertTrue(filtro.soddisfa(prenotazione));
        filtro.setAula(altraAula);
        assertFalse(filtro.soddisfa(prenotazione));
        filtro.setAula(null);
        assertNull(filtro.getAula());
        assertTrue(filtro.soddisfa(prenotazione));
    }

    /**
     * @brief UTC14.3 Test FiltroPrenotazioni – Aula indicata con un altro oggetto dallo stesso
     *        codice.
     *
     * @par Test items
     * class FiltroPrenotazioni: setAula, soddisfa; class Aula: costruttore
     * @par Input
     * aula "a1" (altro oggetto).
     * @par Oracle
     * true.
     */
    @Test
    public void testSetAulaStessoCodice() throws DatiNonValidiException {
        filtro.setAula(new Aula("a1", "Copia", "Edificio E", 1, 10, EnumSet.noneOf(Dotazione.class)));
        assertTrue(filtro.soddisfa(prenotazione));
    }

    /**
     * @brief UTC14.4 Test FiltroPrenotazioni – Filtro per docente (FI4.3).
     *
     * @par Test items
     * class FiltroPrenotazioni: setDocente, getDocente, soddisfa
     * @par Input
     * Rossi, poi Bianchi, poi null.
     * @par Oracle
     * getter coerente; true, false, true.
     */
    @Test
    public void testSetDocente() {
        filtro.setDocente(docente);
        assertSame(docente, filtro.getDocente());
        assertTrue(filtro.soddisfa(prenotazione));
        filtro.setDocente(altroDocente);
        assertFalse(filtro.soddisfa(prenotazione));
        filtro.setDocente(null);
        assertNull(filtro.getDocente());
        assertTrue(filtro.soddisfa(prenotazione));
    }

    /**
     * @brief UTC14.5 Test FiltroPrenotazioni – Filtro per denominazione: corrispondenza
     *        parziale (FI4.4).
     *
     * @par Test items
     * class FiltroPrenotazioni: setDenominazione, getDenominazione, soddisfa
     * @par Input
     * "SOFTWARE", poi "Analisi".
     * @par Oracle
     * true, poi false.
     */
    @Test
    public void testSetDenominazione() {
        filtro.setDenominazione("SOFTWARE");
        assertEquals("SOFTWARE", filtro.getDenominazione());
        assertTrue(filtro.soddisfa(prenotazione));
        filtro.setDenominazione("Analisi");
        assertFalse(filtro.soddisfa(prenotazione));
    }

    /**
     * @brief UTC14.6 Test FiltroPrenotazioni – Denominazione vuota, di soli spazi o null.
     *
     * @par Test items
     * class FiltroPrenotazioni: setDenominazione, getDenominazione, soddisfa
     * @par Input
     * "Analisi", poi "", " ", null.
     * @par Oracle
     * filtro non impostato.
     */
    @Test
    public void testSetDenominazioneVuota() {
        for (String testo : new String[] {"", "   ", null}) {
            filtro.setDenominazione("Analisi");
            filtro.setDenominazione(testo);
            assertNull(filtro.getDenominazione());
            assertTrue(filtro.soddisfa(prenotazione));
        }
    }

    /**
     * @brief UTC14.7 Test FiltroPrenotazioni – Filtri combinati (FI4.10).
     *
     * @par Test items
     * class FiltroPrenotazioni: setAula, setDenominazione, setDocente, soddisfa
     * @par Input
     * aula e denominazione soddisfatte; poi docente non soddisfatto.
     * @par Oracle
     * true, poi false.
     */
    @Test
    public void testSoddisfaTuttiIFiltri() {
        filtro.setAula(aula);
        filtro.setDenominazione("ingegneria");
        filtro.setDocente(docente);
        assertTrue(filtro.soddisfa(prenotazione));
        filtro.setDocente(altroDocente);
        assertFalse(filtro.soddisfa(prenotazione));
    }
}
