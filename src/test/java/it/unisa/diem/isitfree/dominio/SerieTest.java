/**
 * @file SerieTest.java
 * @brief Test di unità della classe Serie.
 * @author Massimiliano Spadoni
 * @date 10 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica la creazione delle serie, il calcolo delle date delle
 *        occorrenze e l'uguaglianza per identificativo.
 *
 * Casi di test: UTC7.1–UTC7.16 (modello della lezione 18).
 */
public class SerieTest {

    private LocalDate martediPrimo;
    private LocalDate termine;
    private Serie serie;

    /**
     * @brief Prepara una serie con termine domenica 20/12/2026 (esempio del contratto).
     *
     * @throws DatiNonValidiException mai: la data di termine è indicata.
     */
    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        martediPrimo = LocalDate.of(2026, 12, 1);
        termine = LocalDate.of(2026, 12, 20);
        serie = new Serie(termine);
    }

    /**
     * @brief UTC7.1 Test Serie – Costruttore con identificativo generato.
     *
     * @par Test items
     * class Serie: costruttore, getId, getDataTermine
     * @par Input
     * termine 20/12/2026.
     * @par Oracle
     * identificativo presente, termine 20/12/2026.
     */
    @Test
    public void testCostruttoreGeneraIdentificativo() {
        assertNotNull(serie.getId());
        assertEquals(termine, serie.getDataTermine());
    }

    /**
     * @brief UTC7.2 Test Serie – Identificativi generati diversi.
     *
     * @par Test items
     * class Serie: costruttore, getId, equals
     * @par Input
     * due serie con lo stesso termine.
     * @par Oracle
     * identificativi diversi, serie diverse.
     */
    @Test
    public void testCostruttoreIdentificativiDiversi() throws DatiNonValidiException {
        Serie altra = new Serie(termine);
        assertNotEquals(serie.getId(), altra.getId());
        assertFalse(serie.equals(altra));
    }

    /**
     * @brief UTC7.3 Test Serie – Data di termine mancante.
     *
     * @par Test items
     * class Serie: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * null.
     * @par Oracle
     * DatiNonValidiException con il solo campo `dataTermine`, motivo "campo obbligatorio".
     */
    @Test
    public void testCostruttoreTermineNull() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Serie((LocalDate) null));
        assertEquals(1, e.getErrori().size());
        assertEquals("campo obbligatorio", e.getErrori().get("dataTermine"));
    }

    /**
     * @brief UTC7.4 Test Serie – Costruttore con identificativo già assegnato.
     *
     * @par Test items
     * class Serie: costruttore, getId, getDataTermine; class Dialoghi: fromString
     * @par Input
     * un UUID fisso, termine 20/12/2026.
     * @par Oracle
     * getId() restituisce quell'UUID.
     */
    @Test
    public void testCostruttoreConIdentificativo() throws DatiNonValidiException {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
        Serie riletta = new Serie(id, termine);
        assertEquals(id, riletta.getId());
        assertEquals(termine, riletta.getDataTermine());
    }

    /**
     * @brief UTC7.5 Test Serie – Costruttore con identificativo e termine mancante.
     *
     * @par Test items
     * class Serie: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * UUID, null.
     * @par Oracle
     * DatiNonValidiException sul campo `dataTermine`.
     */
    @Test
    public void testCostruttoreConIdentificativoTermineNull() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Serie(UUID.randomUUID(), null));
        assertTrue(e.getErrori().containsKey("dataTermine"));
    }

    /**
     * @brief UTC7.6 Test Serie – Esempio del contratto.
     *
     * @par Test items
     * class Serie: dateOccorrenze
     * @par Input
     * data iniziale martedì 01/12/2026, termine 20/12/2026.
     * @par Oracle
     * 01/12, 08/12, 15/12.
     */
    @Test
    public void testDateOccorrenzeEsempio() {
        assertEquals(Arrays.asList(martediPrimo, LocalDate.of(2026, 12, 8), LocalDate.of(2026, 12, 15)),
                serie.dateOccorrenze(martediPrimo));
    }

    /**
     * @brief UTC7.7 Test Serie – Termine uguale alla data iniziale (valore limite, FI3.9).
     *
     * @par Test items
     * class Serie: costruttore, dateOccorrenze
     * @par Input
     * termine e data iniziale 01/12/2026.
     * @par Oracle
     * la sola data 01/12.
     */
    @Test
    public void testDateOccorrenzeTermineUgualeDataIniziale() throws DatiNonValidiException {
        Serie breve = new Serie(martediPrimo);
        assertEquals(Arrays.asList(martediPrimo), breve.dateOccorrenze(martediPrimo));
    }

    /**
     * @brief UTC7.8 Test Serie – Termine nello stesso giorno della settimana.
     *
     * @par Test items
     * class Serie: costruttore, dateOccorrenze
     * @par Input
     * data iniziale martedì 01/12, termine martedì 22/12.
     * @par Oracle
     * quattro date, termine incluso.
     */
    @Test
    public void testDateOccorrenzeTermineStessoGiornoDellaSettimana() throws DatiNonValidiException {
        LocalDate martediVentidue = LocalDate.of(2026, 12, 22);
        List<LocalDate> date = new Serie(martediVentidue).dateOccorrenze(martediPrimo);
        assertEquals(4, date.size());
        assertEquals(martediVentidue, date.get(3));
    }

    /**
     * @brief UTC7.9 Test Serie – Termine il giorno prima di una possibile occorrenza.
     *
     * @par Test items
     * class Serie: costruttore, dateOccorrenze
     * @par Input
     * data iniziale martedì 01/12, termine lunedì 21/12.
     * @par Oracle
     * 01/12, 08/12, 15/12.
     */
    @Test
    public void testDateOccorrenzeTermineGiornoPrecedente() throws DatiNonValidiException {
        List<LocalDate> date = new Serie(LocalDate.of(2026, 12, 21)).dateOccorrenze(martediPrimo);
        assertEquals(Arrays.asList(martediPrimo, LocalDate.of(2026, 12, 8), LocalDate.of(2026, 12, 15)),
                date);
    }

    /**
     * @brief UTC7.10 Test Serie – Termine meno di una settimana dopo la data iniziale.
     *
     * @par Test items
     * class Serie: costruttore, dateOccorrenze
     * @par Input
     * data iniziale 01/12, termine 07/12.
     * @par Oracle
     * la sola data 01/12.
     */
    @Test
    public void testDateOccorrenzeTermineEntroUnaSettimana() throws DatiNonValidiException {
        assertEquals(Arrays.asList(martediPrimo),
                new Serie(LocalDate.of(2026, 12, 7)).dateOccorrenze(martediPrimo));
    }

    /**
     * @brief UTC7.11 Test Serie – Serie a cavallo di due anni.
     *
     * @par Test items
     * class Serie: costruttore, dateOccorrenze
     * @par Input
     * data iniziale 29/12/2026, termine 12/01/2027.
     * @par Oracle
     * 29/12/2026, 05/01/2027, 12/01/2027.
     */
    @Test
    public void testDateOccorrenzeCambioAnno() throws DatiNonValidiException {
        LocalDate inizio = LocalDate.of(2026, 12, 29);
        LocalDate fine = LocalDate.of(2027, 1, 12);
        assertEquals(Arrays.asList(inizio, LocalDate.of(2027, 1, 5), fine),
                new Serie(fine).dateOccorrenze(inizio));
    }

    /**
     * @brief UTC7.12 Test Serie – Ogni data dista sette giorni dalla precedente.
     *
     * @par Test items
     * class Serie: dateOccorrenze
     * @par Input
     * data iniziale 01/12/2026, termine 20/12/2026.
     * @par Oracle
     * stessa giornata della settimana della data iniziale, nessuna data oltre il termine.
     */
    @Test
    public void testDateOccorrenzePostcondizioni() {
        List<LocalDate> date = serie.dateOccorrenze(martediPrimo);
        assertEquals(martediPrimo, date.get(0));
        for (int i = 1; i < date.size(); i++) {
            assertEquals(date.get(i - 1).plusDays(7), date.get(i));
            assertEquals(martediPrimo.getDayOfWeek(), date.get(i).getDayOfWeek());
            assertFalse(date.get(i).isAfter(termine));
        }
    }

    /**
     * @brief UTC7.13 Test Serie – Data iniziale successiva al termine.
     *
     * @par Test items
     * class Serie: dateOccorrenze
     * @par Input
     * data iniziale 21/12/2026, termine 20/12/2026.
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testDateOccorrenzeDataInizialeSuccessivaAlTermine() {
        assertThrows(IllegalArgumentException.class,
            () -> serie.dateOccorrenze(termine.plusDays(1)));
    }

    /**
     * @brief UTC7.14 Test Serie – Data iniziale uguale al termine (valore limite valido).
     *
     * @par Test items
     * class Serie: dateOccorrenze
     * @par Input
     * data iniziale 20/12/2026, termine 20/12/2026.
     * @par Oracle
     * la sola data 20/12.
     */
    @Test
    public void testDateOccorrenzeDataInizialeUgualeAlTermine() {
        assertEquals(Arrays.asList(termine), serie.dateOccorrenze(termine));
    }

    /**
     * @brief UTC7.15 Test Serie – Serie con lo stesso identificativo.
     *
     * @par Test items
     * class Serie: costruttore, getId, equals, hashCode
     * @par Input
     * due serie con lo stesso UUID e termini diversi.
     * @par Oracle
     * uguali, con lo stesso hashCode.
     */
    @Test
    public void testEqualsStessoIdentificativo() throws DatiNonValidiException {
        Serie copia = new Serie(serie.getId(), termine.plusDays(7));
        assertTrue(serie.equals(copia));
        assertTrue(copia.equals(serie));
        assertEquals(serie.hashCode(), copia.hashCode());
        assertTrue(serie.equals(serie));
    }

    /**
     * @brief UTC7.16 Test Serie – Confronto con null e con un oggetto di un'altra classe.
     *
     * @par Test items
     * class Serie: equals, getId
     * @par Input
     * null, l'UUID della serie.
     * @par Oracle
     * false.
     */
    @Test
    public void testEqualsNullEAltraClasse() {
        assertFalse(serie.equals(null));
        assertFalse(serie.equals(serie.getId()));
    }
}
