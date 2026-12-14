/**
 * @file AulaTest.java
 * @brief Test di unità della classe Aula.
 * @author Massimiliano Spadoni
 * @date 13 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.dominio;

import java.util.ArrayList;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica validazione, formato e confronto dei codici, dotazioni,
 *        omonimie, modifica tramite candidata e uguaglianza delle aule.
 *
 * Casi di test: UTC9.1–UTC9.31 (modello della lezione 18).
 */
public class AulaTest {

    private static final String OBBLIGATORIO = "campo obbligatorio";
    private static final String CAPIENZA_NON_VALIDA = "inserire un numero intero maggiore di zero";

    private Set<Dotazione> dotazioni;
    private Aula aula;
    private Aula aulaSenzaDotazioni;

    /**
     * @brief Prepara l'aula A1 con proiettore e computer e un'aula senza dotazioni.
     *
     * @throws DatiNonValidiException mai: i dati sono validi.
     */
    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        dotazioni = EnumSet.of(Dotazione.PROIETTORE, Dotazione.COMPUTER);
        aula = new Aula("A1", "Aula Magna", "Edificio E", 1, 100, dotazioni);
        aulaSenzaDotazioni = new Aula("B2", "Aula 2", "Edificio F", 0, 30, EnumSet.noneOf(Dotazione.class));
    }

    /**
     * @brief UTC9.1 Test Aula – Costruttore con dati validi.
     *
     * @par Test items
     * class Aula: costruttore, getCodice, getNome, getEdificio, getPiano, getCapienza,
     * getDotazioni
     * @par Input
     * A1, Aula Magna, Edificio E, piano 1, capienza 100, proiettore e computer.
     * @par Oracle
     * i getter restituiscono i valori dati.
     */
    @Test
    public void testCostruttoreDatiValidi() {
        assertEquals("A1", aula.getCodice());
        assertEquals("Aula Magna", aula.getNome());
        assertEquals("Edificio E", aula.getEdificio());
        assertEquals(1, aula.getPiano());
        assertEquals(100, aula.getCapienza());
        assertEquals(EnumSet.of(Dotazione.PROIETTORE, Dotazione.COMPUTER), aula.getDotazioni());
    }

    /**
     * @brief UTC9.2 Test Aula – Testi con spazi iniziali e finali.
     *
     * @par Test items
     * class Aula: costruttore, getCodice, getNome, getEdificio
     * @par Input
     * " A3 ", " Aula 3 ", " Edificio E ".
     * @par Oracle
     * testi memorizzati senza spazi esterni.
     */
    @Test
    public void testCostruttoreTestiConSpazi() throws DatiNonValidiException {
        Aula conSpazi = new Aula(" A3 ", "  Aula 3 ", " Edificio E ", 2, 50, dotazioni);
        assertEquals("A3", conSpazi.getCodice());
        assertEquals("Aula 3", conSpazi.getNome());
        assertEquals("Edificio E", conSpazi.getEdificio());
    }

    /**
     * @brief UTC9.3 Test Aula – Codice vuoto, fatto di soli spazi o mancante.
     *
     * @par Test items
     * class Aula: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * codice "", " ", null.
     * @par Oracle
     * DatiNonValidiException con il solo campo `codice`, motivo "campo obbligatorio".
     */
    @Test
    public void testCostruttoreCodiceVuoto() {
        for (String codice : new String[] {"", "   ", null}) {
            DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> new Aula(codice, "Aula Magna", "Edificio E", 1, 100, dotazioni));
            assertEquals(1, e.getErrori().size());
            assertEquals(OBBLIGATORIO, e.getErrori().get("codice"));
        }
    }

    /**
     * @brief UTC9.4 Test Aula – Nome vuoto.
     *
     * @par Test items
     * class Aula: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * nome " ".
     * @par Oracle
     * il solo campo `nome`.
     */
    @Test
    public void testCostruttoreNomeVuoto() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Aula("A1", " ", "Edificio E", 1, 100, dotazioni));
        assertEquals(Arrays.asList("nome"), new ArrayList<>(e.getErrori().keySet()));
        assertEquals(OBBLIGATORIO, e.getErrori().get("nome"));
    }

    /**
     * @brief UTC9.5 Test Aula – Edificio vuoto.
     *
     * @par Test items
     * class Aula: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * edificio "".
     * @par Oracle
     * il solo campo `edificio`.
     */
    @Test
    public void testCostruttoreEdificioVuoto() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Aula("A1", "Aula Magna", "", 1, 100, dotazioni));
        assertEquals(Arrays.asList("edificio"), new ArrayList<>(e.getErrori().keySet()));
    }

    /**
     * @brief UTC9.6 Test Aula – Capienza zero (valore limite).
     *
     * @par Test items
     * class Aula: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * capienza 0.
     * @par Oracle
     * DatiNonValidiException con il solo campo `capienza`, motivo "inserire un numero intero
     * maggiore di zero".
     */
    @Test
    public void testCostruttoreCapienzaZero() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Aula("A1", "Aula Magna", "Edificio E", 1, 0, dotazioni));
        assertEquals(1, e.getErrori().size());
        assertEquals(CAPIENZA_NON_VALIDA, e.getErrori().get("capienza"));
    }

    /**
     * @brief UTC9.7 Test Aula – Capienza negativa.
     *
     * @par Test items
     * class Aula: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * capienza -5.
     * @par Oracle
     * il solo campo `capienza`.
     */
    @Test
    public void testCostruttoreCapienzaNegativa() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Aula("A1", "Aula Magna", "Edificio E", 1, -5, dotazioni));
        assertEquals(Arrays.asList("capienza"), new ArrayList<>(e.getErrori().keySet()));
    }

    /**
     * @brief UTC9.8 Test Aula – Capienza uno (valore limite valido).
     *
     * @par Test items
     * class Aula: costruttore, getCapienza
     * @par Input
     * capienza 1.
     * @par Oracle
     * aula creata con capienza 1.
     */
    @Test
    public void testCostruttoreCapienzaUno() throws DatiNonValidiException {
        assertEquals(1, new Aula("A1", "Aula Magna", "Edificio E", 1, 1, dotazioni).getCapienza());
    }

    /**
     * @brief UTC9.9 Test Aula – Tutti i campi errati.
     *
     * @par Test items
     * class Aula: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * "", "", "", capienza 0.
     * @par Oracle
     * campi `codice`, `nome`, `edificio`, `capienza` nell'ordine dei parametri.
     */
    @Test
    public void testCostruttoreTuttiICampiErrati() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Aula("", "", "", 1, 0, dotazioni));
        assertEquals(Arrays.asList("codice", "nome", "edificio", "capienza"),
                new ArrayList<>(e.getErrori().keySet()));
    }

    /**
     * @brief UTC9.10 Test Aula – Piano zero e piano negativo (seminterrato).
     *
     * @par Test items
     * class Aula: costruttore, getPiano
     * @par Input
     * piano 0 e piano -1.
     * @par Oracle
     * aule create con quel piano.
     */
    @Test
    public void testCostruttorePianoZeroENegativo() throws DatiNonValidiException {
        assertEquals(0, aulaSenzaDotazioni.getPiano());
        assertEquals(-1, new Aula("S1", "Seminterrato", "Edificio E", -1, 20, dotazioni).getPiano());
    }

    /**
     * @brief UTC9.11 Test Aula – Aula senza dotazioni.
     *
     * @par Test items
     * class Aula: getDotazioni
     * @par Input
     * insieme vuoto.
     * @par Oracle
     * getDotazioni() è vuoto.
     */
    @Test
    public void testCostruttoreDotazioniVuote() {
        assertTrue(aulaSenzaDotazioni.getDotazioni().isEmpty());
    }

    /**
     * @brief UTC9.12 Test Aula – Copia difensiva delle dotazioni.
     *
     * @par Test items
     * class Aula: getDotazioni
     * @par Input
     * l'insieme passato al costruttore è modificato dopo.
     * @par Oracle
     * le dotazioni dell'aula non cambiano.
     */
    @Test
    public void testCostruttoreCopiaDifensivaDotazioni() {
        dotazioni.add(Dotazione.IMPIANTO_AUDIO);
        dotazioni.remove(Dotazione.PROIETTORE);
        assertEquals(EnumSet.of(Dotazione.PROIETTORE, Dotazione.COMPUTER), aula.getDotazioni());
    }

    /**
     * @brief UTC9.13 Test Aula – L'insieme delle dotazioni restituito non è modificabile.
     *
     * @par Test items
     * class Aula: getDotazioni
     * @par Input
     * add e clear sull'insieme.
     * @par Oracle
     * UnsupportedOperationException.
     */
    @Test
    public void testGetDotazioniNonModificabile() {
        Set<Dotazione> restituite = aula.getDotazioni();
        assertThrows(UnsupportedOperationException.class, () -> restituite.add(Dotazione.IMPIANTO_AUDIO));
        assertThrows(UnsupportedOperationException.class, () -> restituite.clear());
    }

    /**
     * @brief UTC9.14 Test Aula – Codice uguale, anche con maiuscole e spazi diversi.
     *
     * @par Test items
     * class Aula: haCodice
     * @par Input
     * "A1", "a1", " a1 ".
     * @par Oracle
     * true.
     */
    @Test
    public void testHaCodiceUguale() {
        assertTrue(aula.haCodice("A1"));
        assertTrue(aula.haCodice("a1"));
        assertTrue(aula.haCodice(" a1 "));
    }

    /**
     * @brief UTC9.15 Test Aula – Codice diverso o solo parziale.
     *
     * @par Test items
     * class Aula: haCodice
     * @par Input
     * "A10", "A", "B2".
     * @par Oracle
     * false.
     */
    @Test
    public void testHaCodiceDiverso() {
        assertFalse(aula.haCodice("A10"));
        assertFalse(aula.haCodice("A"));
        assertFalse(aula.haCodice("B2"));
    }

    /**
     * @brief UTC9.16 Test Aula – Dotazioni richieste presenti.
     *
     * @par Test items
     * class Aula: possiede
     * @par Input
     * {proiettore}, {proiettore, computer}.
     * @par Oracle
     * true.
     */
    @Test
    public void testPossiedeDotazioniPresenti() {
        assertTrue(aula.possiede(EnumSet.of(Dotazione.PROIETTORE)));
        assertTrue(aula.possiede(EnumSet.of(Dotazione.PROIETTORE, Dotazione.COMPUTER)));
    }

    /**
     * @brief UTC9.17 Test Aula – Nessuna dotazione richiesta (valore limite).
     *
     * @par Test items
     * class Aula: possiede
     * @par Input
     * insieme vuoto, anche per un'aula senza dotazioni.
     * @par Oracle
     * true.
     */
    @Test
    public void testPossiedeInsiemeVuoto() {
        assertTrue(aula.possiede(EnumSet.noneOf(Dotazione.class)));
        assertTrue(aulaSenzaDotazioni.possiede(EnumSet.noneOf(Dotazione.class)));
    }

    /**
     * @brief UTC9.18 Test Aula – Una dotazione richiesta manca.
     *
     * @par Test items
     * class Aula: possiede
     * @par Input
     * {proiettore, impianto audio}; {proiettore} per l'aula senza dotazioni.
     * @par Oracle
     * false.
     */
    @Test
    public void testPossiedeDotazioneMancante() {
        assertFalse(aula.possiede(EnumSet.of(Dotazione.PROIETTORE, Dotazione.IMPIANTO_AUDIO)));
        assertFalse(aulaSenzaDotazioni.possiede(EnumSet.of(Dotazione.PROIETTORE)));
    }

    /**
     * @brief UTC9.19 Test Aula – Modifica che non rimuove dotazioni.
     *
     * @par Test items
     * class Aula: costruttore, dotazioniRimosseIn
     * @par Input
     * aggiornata con proiettore, computer e lavagna.
     * @par Oracle
     * insieme vuoto.
     */
    @Test
    public void testDotazioniRimosseInNessuna() throws DatiNonValidiException {
        Aula aggiornata = new Aula("A1", "Aula Magna", "Edificio E", 1, 100,
                EnumSet.of(Dotazione.PROIETTORE, Dotazione.COMPUTER, Dotazione.LAVAGNA_INTERATTIVA));
        assertTrue(aula.dotazioniRimosseIn(aggiornata).isEmpty());
    }

    /**
     * @brief UTC9.20 Test Aula – Modifica che rimuove una dotazione e ne aggiunge un'altra.
     *
     * @par Test items
     * class Aula: costruttore, dotazioniRimosseIn, getDotazioni
     * @par Input
     * aggiornata con computer e impianto audio.
     * @par Oracle
     * {proiettore}; nessuna delle due aule è modificata.
     */
    @Test
    public void testDotazioniRimosseInUna() throws DatiNonValidiException {
        Aula aggiornata = new Aula("A1", "Aula Magna", "Edificio E", 1, 100,
                EnumSet.of(Dotazione.COMPUTER, Dotazione.IMPIANTO_AUDIO));
        assertEquals(EnumSet.of(Dotazione.PROIETTORE), aula.dotazioniRimosseIn(aggiornata));
        assertEquals(EnumSet.of(Dotazione.PROIETTORE, Dotazione.COMPUTER), aula.getDotazioni());
        assertEquals(EnumSet.of(Dotazione.COMPUTER, Dotazione.IMPIANTO_AUDIO), aggiornata.getDotazioni());
    }

    /**
     * @brief UTC9.21 Test Aula – Modifica che rimuove tutte le dotazioni.
     *
     * @par Test items
     * class Aula: costruttore, dotazioniRimosseIn
     * @par Input
     * aggiornata senza dotazioni.
     * @par Oracle
     * {proiettore, computer}.
     */
    @Test
    public void testDotazioniRimosseInTutte() throws DatiNonValidiException {
        Aula aggiornata = new Aula("A1", "Aula Magna", "Edificio E", 1, 100, EnumSet.noneOf(Dotazione.class));
        assertEquals(EnumSet.of(Dotazione.PROIETTORE, Dotazione.COMPUTER),
                aula.dotazioniRimosseIn(aggiornata));
    }

    /**
     * @brief UTC9.22 Test Aula – Copia dei dati da una candidata.
     *
     * @par Test items
     * class Aula: costruttore, aggiornaDa, getCodice, getNome, getEdificio, getPiano,
     * getCapienza, getDotazioni
     * @par Input
     * candidata "a1", Aula Nuova, Edificio F, piano -1, capienza 1, lavagna.
     * @par Oracle
     * tutti i dati copiati tranne il codice, che resta "A1".
     */
    @Test
    public void testAggiornaDa() throws DatiNonValidiException {
        Aula candidata = new Aula("a1", "Aula Nuova", "Edificio F", -1, 1,
                EnumSet.of(Dotazione.LAVAGNA_INTERATTIVA));
        aula.aggiornaDa(candidata);
        assertEquals("A1", aula.getCodice());
        assertEquals("Aula Nuova", aula.getNome());
        assertEquals("Edificio F", aula.getEdificio());
        assertEquals(-1, aula.getPiano());
        assertEquals(1, aula.getCapienza());
        assertEquals(EnumSet.of(Dotazione.LAVAGNA_INTERATTIVA), aula.getDotazioni());
    }

    /**
     * @brief UTC9.23 Test Aula – Dopo la modifica le dotazioni restano non modificabili.
     *
     * @par Test items
     * class Aula: costruttore, aggiornaDa, getDotazioni
     * @par Input
     * aggiornaDa() poi add sulle dotazioni.
     * @par Oracle
     * UnsupportedOperationException.
     */
    @Test
    public void testAggiornaDaDotazioniNonModificabili() throws DatiNonValidiException {
        aula.aggiornaDa(new Aula("A1", "Aula Magna", "Edificio E", 1, 100, EnumSet.of(Dotazione.COMPUTER)));
        assertThrows(UnsupportedOperationException.class,
            () -> aula.getDotazioni().add(Dotazione.PROIETTORE));
    }

    /**
     * @brief UTC9.24 Test Aula – Stesso codice con maiuscole diverse e altri dati diversi.
     *
     * @par Test items
     * class Aula: costruttore, equals, hashCode
     * @par Input
     * aula "a1" con dati diversi.
     * @par Oracle
     * uguali, con lo stesso hashCode.
     */
    @Test
    public void testEqualsStessoCodice() throws DatiNonValidiException {
        Aula altra = new Aula("a1", "Altra aula", "Edificio F", 3, 10, EnumSet.noneOf(Dotazione.class));
        assertTrue(aula.equals(altra));
        assertTrue(altra.equals(aula));
        assertEquals(aula.hashCode(), altra.hashCode());
        assertTrue(aula.equals(aula));
    }

    /**
     * @brief UTC9.25 Test Aula – Codici diversi, stessi altri dati.
     *
     * @par Test items
     * class Aula: costruttore, equals
     * @par Input
     * aula "A2" con gli stessi dati di A1.
     * @par Oracle
     * false.
     */
    @Test
    public void testEqualsCodiceDiverso() throws DatiNonValidiException {
        assertFalse(aula.equals(new Aula("A2", "Aula Magna", "Edificio E", 1, 100, dotazioni)));
    }

    /**
     * @brief UTC9.26 Test Aula – Confronto con null e con un oggetto di un'altra classe.
     *
     * @par Test items
     * class Aula: equals
     * @par Input
     * null, la stringa "A1".
     * @par Oracle
     * false.
     */
    @Test
    public void testEqualsNullEAltraClasse() {
        assertFalse(aula.equals(null));
        assertFalse(aula.equals("A1"));
    }

    /**
     * @brief UTC9.27 Test Aula – Il codice hash non cambia con la modifica.
     *
     * @par Test items
     * class Aula: costruttore, hashCode, aggiornaDa
     * @par Input
     * aggiornaDa() con nuovi dati.
     * @par Oracle
     * stesso hashCode di prima.
     */
    @Test
    public void testHashCodeInvariatoDopoAggiornaDa() throws DatiNonValidiException {
        int prima = aula.hashCode();
        aula.aggiornaDa(new Aula("A1", "Aula Nuova", "Edificio F", 2, 20, EnumSet.noneOf(Dotazione.class)));
        assertEquals(prima, aula.hashCode());
    }

    /**
     * @brief UTC9.28 Test Aula – Formato del codice (FI1.20).
     *
     * @par Test items
     * class Aula: codiceNelFormato
     * @par Input
     * "E1-103", " Z9-000 "; "e1-103", "E1103", "E1-10", "E1-1034", "EE-103", "1E-103", "",
     * null.
     * @par Oracle
     * true per i primi due (gli spazi esterni non contano), false per gli altri.
     */
    @Test
    public void testCodiceNelFormato() {
        assertTrue(Aula.codiceNelFormato("E1-103"));
        assertTrue(Aula.codiceNelFormato(" Z9-000 "));
        for (String codice : Arrays.asList("e1-103", "E1103", "E1-10", "E1-1034", "EE-103", "1E-103", "")) {
            assertFalse(Aula.codiceNelFormato(codice), codice);
        }
        assertFalse(Aula.codiceNelFormato(null));
    }

    /**
     * @brief UTC9.29 Test Aula – Dotazioni aggiunte da una modifica (UC18).
     *
     * @par Test items
     * class Aula: dotazioniAggiunteIn
     * @par Input
     * A1 (proiettore, computer) confrontata con una candidata con computer e lavagna
     * interattiva, e con una candidata senza dotazioni.
     * @par Oracle
     * {LAVAGNA_INTERATTIVA} nel primo caso, insieme vuoto nel secondo; A1 non cambia.
     */
    @Test
    public void testDotazioniAggiunteIn() throws DatiNonValidiException {
        Aula candidata = new Aula("A1", "Aula Magna", "Edificio E", 1, 100,
                EnumSet.of(Dotazione.COMPUTER, Dotazione.LAVAGNA_INTERATTIVA));
        assertEquals(EnumSet.of(Dotazione.LAVAGNA_INTERATTIVA), aula.dotazioniAggiunteIn(candidata));
        Aula spoglia = new Aula("A1", "Aula Magna", "Edificio E", 1, 100, EnumSet.noneOf(Dotazione.class));
        assertTrue(aula.dotazioniAggiunteIn(spoglia).isEmpty());
        assertEquals(dotazioni, aula.getDotazioni());
    }

    /**
     * @brief UTC9.30 Test Aula – Omonimia nello stesso edificio (FI1.21).
     *
     * @par Test items
     * class Aula: omonimaDi
     * @par Input
     * A3 " aula magna " in "edificio e"; A3 "Aula Magna" in "Edificio F"; A3 "Aula Nuova"
     * in "Edificio E".
     * @par Oracle
     * omonima solo la prima (maiuscole e spazi esterni non contano).
     */
    @Test
    public void testOmonimaDi() throws DatiNonValidiException {
        assertTrue(aula.omonimaDi(new Aula("A3", " aula magna ", "edificio e", 0, 10, dotazioni)));
        assertFalse(aula.omonimaDi(new Aula("A3", "Aula Magna", "Edificio F", 0, 10, dotazioni)));
        assertFalse(aula.omonimaDi(new Aula("A3", "Aula Nuova", "Edificio E", 0, 10, dotazioni)));
    }

    /**
     * @brief UTC9.31 Test Aula – Un'aula non è omonima di sé stessa.
     *
     * @par Test items
     * class Aula: omonimaDi
     * @par Input
     * A1 confrontata con sé stessa e con una candidata dello stesso codice "a1" e stesso nome.
     * @par Oracle
     * false in entrambi i casi: la modifica di un'aula che tiene il suo nome è consentita.
     */
    @Test
    public void testOmonimaDiSeStessa() throws DatiNonValidiException {
        assertFalse(aula.omonimaDi(aula));
        assertFalse(aula.omonimaDi(new Aula("a1", "Aula Magna", "Edificio E", 2, 50, dotazioni)));
    }

    /**
     * @brief UTC9.32 Test Aula – Indisponibilità temporanea: costruzione e verifica su date (FI1.26).
     */
    @Test
    public void testIndisponibilitaTemporanea() throws DatiNonValidiException {
        PeriodoIndisponibilita periodo = new PeriodoIndisponibilita(
                LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 20));
        assertFalse(aula.getIndisponibilita().isPresent());
        assertFalse(aula.isIndisponibileIn(LocalDate.of(2026, 12, 17)));
        Aula conPeriodo = new Aula("A1", "Aula Magna", "Edificio E", 1, 100, dotazioni, periodo);
        assertEquals(periodo, conPeriodo.getIndisponibilita().get());
        assertTrue(conPeriodo.isIndisponibileIn(LocalDate.of(2026, 12, 15)));
        assertTrue(conPeriodo.isIndisponibileIn(LocalDate.of(2026, 12, 20)));
        assertFalse(conPeriodo.isIndisponibileIn(LocalDate.of(2026, 12, 21)));
    }

    /**
     * @brief UTC9.33 Test Aula – conIndisponibilita() non modifica l'originale e aggiornaDa() copia il periodo.
     */
    @Test
    public void testConIndisponibilitaEAggiornaDa() throws DatiNonValidiException {
        PeriodoIndisponibilita periodo = new PeriodoIndisponibilita(
                LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 18));
        Aula candidata = aula.conIndisponibilita(periodo);
        assertFalse(aula.getIndisponibilita().isPresent());
        assertEquals(periodo, candidata.getIndisponibilita().get());
        aula.aggiornaDa(candidata);
        assertEquals(periodo, aula.getIndisponibilita().get());
        aula.aggiornaDa(aula.conIndisponibilita(null));
        assertFalse(aula.getIndisponibilita().isPresent());
    }
}
