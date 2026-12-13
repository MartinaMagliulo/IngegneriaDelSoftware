/**
 * @file PrenotazioneTest.java
 * @brief Test di unità della classe Prenotazione.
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
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica validazione, appartenenza a una serie, conflitti,
 *        confronto con un istante, modifica tramite candidata, ordinamento
 *        e uguaglianza delle prenotazioni.
 *
 * Casi di test: UTC11.1–UTC11.32 (modello della lezione 18).
 */
public class PrenotazioneTest {

    private static final String OBBLIGATORIO = "campo obbligatorio";
    private static final String DENOMINAZIONE = "Ingegneria del Software";

    private LocalDate data;
    private Aula aula;
    private Aula altraAula;
    private Docente docente;
    private Docente altroDocente;
    private Intervallo intervallo;
    private Serie serie;
    private Prenotazione prenotazione;

    /**
     * @brief Prepara la prenotazione di riferimento: aula A1, Mario Rossi,
     *        lezione, lunedì 14/12/2026 dalle 9:00 alle 11:00, non in serie.
     *
     * @throws DatiNonValidiException mai: i dati sono validi.
     */
    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        data = LocalDate.of(2026, 12, 14);
        aula = new Aula("A1", "Aula Magna", "Edificio E", 1, 100, EnumSet.of(Dotazione.PROIETTORE));
        altraAula = new Aula("B2", "Aula 2", "Edificio F", 0, 30, EnumSet.noneOf(Dotazione.class));
        docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        altroDocente = new Docente("anna.bianchi@unisa.it", "Anna", "Bianchi");
        intervallo = new Intervallo(data, LocalTime.of(9, 0), LocalTime.of(11, 0));
        serie = new Serie(LocalDate.of(2027, 1, 31));
        prenotazione = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, DENOMINAZIONE, intervallo, null);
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
     * @brief Crea una prenotazione singola con identificativo generato.
     *
     * @param[in] a Aula.
     * @param[in] d Docente.
     * @param[in] i Intervallo.
     * @return La prenotazione creata.
     * @throws DatiNonValidiException mai: i dati sono validi.
     */
    private Prenotazione prenota(Aula a, Docente d, Intervallo i) throws DatiNonValidiException {
        return new Prenotazione(a, d, TipoAttivita.SEMINARIO, "Seminario", i, null);
    }

    /**
     * @brief UTC11.1 Test Prenotazione – Costruttore con dati validi, prenotazione singola.
     *
     * @par Test items
     * class Prenotazione: costruttore, getId, getAula, getDocente, getTipo, getDenominazione,
     * getIntervallo, getSerie, inSerie
     * @par Input
     * A1, Rossi, lezione, "Ingegneria del Software", 14/12 9-11, serie null.
     * @par Oracle
     * getter con i valori dati, identificativo presente, nessuna serie.
     */
    @Test
    public void testCostruttoreDatiValidi() {
        assertNotNull(prenotazione.getId());
        assertSame(aula, prenotazione.getAula());
        assertSame(docente, prenotazione.getDocente());
        assertEquals(TipoAttivita.LEZIONE, prenotazione.getTipo());
        assertEquals(DENOMINAZIONE, prenotazione.getDenominazione());
        assertEquals(intervallo, prenotazione.getIntervallo());
        assertFalse(prenotazione.getSerie().isPresent());
        assertFalse(prenotazione.inSerie());
    }

    /**
     * @brief UTC11.2 Test Prenotazione – Identificativi generati diversi.
     *
     * @par Test items
     * class Prenotazione: costruttore, getId
     * @par Input
     * due prenotazioni con gli stessi dati.
     * @par Oracle
     * identificativi diversi.
     */
    @Test
    public void testCostruttoreIdentificativiDiversi() throws DatiNonValidiException {
        Prenotazione altra = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, DENOMINAZIONE,
                intervallo, null);
        assertNotEquals(prenotazione.getId(), altra.getId());
    }

    /**
     * @brief UTC11.3 Test Prenotazione – Occorrenza di una serie.
     *
     * @par Test items
     * class Prenotazione: costruttore, inSerie, getSerie
     * @par Input
     * serie non null.
     * @par Oracle
     * inSerie() vero, getSerie() contiene la serie.
     */
    @Test
    public void testCostruttoreConSerie() throws DatiNonValidiException {
        Prenotazione occorrenza = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, DENOMINAZIONE,
                intervallo, serie);
        assertTrue(occorrenza.inSerie());
        assertSame(serie, occorrenza.getSerie().get());
    }

    /**
     * @brief UTC11.4 Test Prenotazione – Denominazione con spazi iniziali e finali.
     *
     * @par Test items
     * class Prenotazione: costruttore, getDenominazione
     * @par Input
     * " Analisi I ".
     * @par Oracle
     * denominazione "Analisi I".
     */
    @Test
    public void testCostruttoreDenominazioneConSpazi() throws DatiNonValidiException {
        Prenotazione p = new Prenotazione(aula, docente, TipoAttivita.ESAME, "  Analisi I ",
                intervallo, null);
        assertEquals("Analisi I", p.getDenominazione());
    }

    /**
     * @brief UTC11.5 Test Prenotazione – Aula non selezionata.
     *
     * @par Test items
     * class Prenotazione: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * aula null.
     * @par Oracle
     * il solo campo `aula`, motivo "campo obbligatorio".
     */
    @Test
    public void testCostruttoreAulaNull() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Prenotazione(null, docente, TipoAttivita.LEZIONE, DENOMINAZIONE, intervallo, null));
        assertEquals(1, e.getErrori().size());
        assertEquals(OBBLIGATORIO, e.getErrori().get("aula"));
    }

    /**
     * @brief UTC11.6 Test Prenotazione – Docente non selezionato.
     *
     * @par Test items
     * class Prenotazione: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * docente null.
     * @par Oracle
     * il solo campo `docente`.
     */
    @Test
    public void testCostruttoreDocenteNull() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Prenotazione(aula, null, TipoAttivita.LEZIONE, DENOMINAZIONE, intervallo, null));
        assertEquals(Arrays.asList("docente"), new ArrayList<>(e.getErrori().keySet()));
    }

    /**
     * @brief UTC11.7 Test Prenotazione – Tipo di attività non selezionato.
     *
     * @par Test items
     * class Prenotazione: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * tipo null.
     * @par Oracle
     * il solo campo `tipo`.
     */
    @Test
    public void testCostruttoreTipoNull() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Prenotazione(aula, docente, null, DENOMINAZIONE, intervallo, null));
        assertEquals(Arrays.asList("tipo"), new ArrayList<>(e.getErrori().keySet()));
    }

    /**
     * @brief UTC11.8 Test Prenotazione – Denominazione vuota, di soli spazi o mancante.
     *
     * @par Test items
     * class Prenotazione: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * "", " ", null.
     * @par Oracle
     * il solo campo `denominazione`.
     */
    @Test
    public void testCostruttoreDenominazioneVuota() {
        for (String denominazione : new String[] {"", "   ", null}) {
            DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> new Prenotazione(aula, docente, TipoAttivita.LEZIONE, denominazione, intervallo, null));
            assertEquals(Arrays.asList("denominazione"), new ArrayList<>(e.getErrori().keySet()));
            assertEquals(OBBLIGATORIO, e.getErrori().get("denominazione"));
        }
    }

    /**
     * @brief UTC11.9 Test Prenotazione – Tutti i campi errati.
     *
     * @par Test items
     * class Prenotazione: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * aula, docente e tipo null, denominazione "".
     * @par Oracle
     * campi `aula`, `docente`, `tipo`, `denominazione` in quest'ordine.
     */
    @Test
    public void testCostruttoreTuttiICampiErrati() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Prenotazione(null, null, null, "", intervallo, serie));
        assertEquals(Arrays.asList("aula", "docente", "tipo", "denominazione"),
                new ArrayList<>(e.getErrori().keySet()));
    }

    /**
     * @brief UTC11.10 Test Prenotazione – Costruttore con identificativo già assegnato.
     *
     * @par Test items
     * class Prenotazione: costruttore, getId, getAula, getDocente, getTipo, getDenominazione,
     * inSerie; class Dialoghi: fromString
     * @par Input
     * UUID fisso e dati validi, in serie.
     * @par Oracle
     * getId() restituisce quell'UUID; gli altri dati sono quelli dati.
     */
    @Test
    public void testCostruttoreConIdentificativo() throws DatiNonValidiException {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000007");
        Prenotazione riletta = new Prenotazione(id, altraAula, altroDocente, TipoAttivita.ALTRO,
                "Riunione", intervallo, serie);
        assertEquals(id, riletta.getId());
        assertSame(altraAula, riletta.getAula());
        assertSame(altroDocente, riletta.getDocente());
        assertEquals(TipoAttivita.ALTRO, riletta.getTipo());
        assertEquals("Riunione", riletta.getDenominazione());
        assertTrue(riletta.inSerie());
    }

    /**
     * @brief UTC11.11 Test Prenotazione – Costruttore con identificativo e dati mancanti.
     *
     * @par Test items
     * class Prenotazione: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * UUID, aula null, denominazione " ".
     * @par Oracle
     * campi `aula` e `denominazione`.
     */
    @Test
    public void testCostruttoreConIdentificativoDatiMancanti() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Prenotazione(UUID.randomUUID(), null, docente, TipoAttivita.LEZIONE, " ",
                    intervallo, null));
        assertEquals(Arrays.asList("aula", "denominazione"), new ArrayList<>(e.getErrori().keySet()));
    }

    /**
     * @brief UTC11.12 Test Prenotazione – Stessa aula, docenti diversi, intervalli sovrapposti
     *        (FI3.10).
     *
     * @par Test items
     * class Prenotazione: costruttore, inConflittoCon; class Intervallo: costruttore
     * @par Input
     * A1, Bianchi, 10:00-12:00.
     * @par Oracle
     * true in entrambi i versi.
     */
    @Test
    public void testInConflittoConStessaAula() throws DatiNonValidiException {
        Prenotazione altra = prenota(aula, altroDocente, intervalloDelGiorno("10:00", "12:00"));
        assertTrue(prenotazione.inConflittoCon(altra));
        assertTrue(altra.inConflittoCon(prenotazione));
    }

    /**
     * @brief UTC11.13 Test Prenotazione – Stesso docente, aule diverse, intervalli sovrapposti
     *        (FI3.11).
     *
     * @par Test items
     * class Prenotazione: costruttore, inConflittoCon; class Intervallo: costruttore
     * @par Input
     * B2, Rossi, 8:00-10:00.
     * @par Oracle
     * true in entrambi i versi.
     */
    @Test
    public void testInConflittoConStessoDocente() throws DatiNonValidiException {
        Prenotazione altra = prenota(altraAula, docente, intervalloDelGiorno("08:00", "10:00"));
        assertTrue(prenotazione.inConflittoCon(altra));
        assertTrue(altra.inConflittoCon(prenotazione));
    }

    /**
     * @brief UTC11.14 Test Prenotazione – Aula e docente diversi, stesso intervallo.
     *
     * @par Test items
     * class Prenotazione: costruttore, inConflittoCon
     * @par Input
     * B2, Bianchi, 9:00-11:00.
     * @par Oracle
     * false.
     */
    @Test
    public void testInConflittoConAulaEDocenteDiversi() throws DatiNonValidiException {
        Prenotazione altra = prenota(altraAula, altroDocente, intervallo);
        assertFalse(prenotazione.inConflittoCon(altra));
    }

    /**
     * @brief UTC11.15 Test Prenotazione – Stessa aula, intervalli contigui (valore limite).
     *
     * @par Test items
     * class Prenotazione: costruttore, inConflittoCon; class Intervallo: costruttore
     * @par Input
     * A1, Rossi, 11:00-13:00.
     * @par Oracle
     * false.
     */
    @Test
    public void testInConflittoConIntervalliContigui() throws DatiNonValidiException {
        Prenotazione altra = prenota(aula, docente, intervalloDelGiorno("11:00", "13:00"));
        assertFalse(prenotazione.inConflittoCon(altra));
        assertFalse(altra.inConflittoCon(prenotazione));
    }

    /**
     * @brief UTC11.16 Test Prenotazione – Stessa aula, sovrapposizione di un minuto (valore
     *        limite).
     *
     * @par Test items
     * class Prenotazione: costruttore, inConflittoCon; class Intervallo: costruttore
     * @par Input
     * A1, Bianchi, 10:59-13:00.
     * @par Oracle
     * true.
     */
    @Test
    public void testInConflittoConSovrapposizioneDiUnMinuto() throws DatiNonValidiException {
        Prenotazione altra = prenota(aula, altroDocente, intervalloDelGiorno("10:59", "13:00"));
        assertTrue(prenotazione.inConflittoCon(altra));
    }

    /**
     * @brief UTC11.17 Test Prenotazione – Stessa aula e stesso docente in un'altra data.
     *
     * @par Test items
     * class Prenotazione: costruttore, inConflittoCon; class Intervallo: conData
     * @par Input
     * A1, Rossi, 15/12 9:00-11:00.
     * @par Oracle
     * false.
     */
    @Test
    public void testInConflittoConDataDiversa() throws DatiNonValidiException {
        Prenotazione altra = prenota(aula, docente, intervallo.conData(data.plusDays(1)));
        assertFalse(prenotazione.inConflittoCon(altra));
    }

    /**
     * @brief UTC11.18 Test Prenotazione – Stessa aula indicata con un altro oggetto e maiuscole
     *        diverse.
     *
     * @par Test items
     * class Prenotazione: costruttore, inConflittoCon; class Aula: costruttore
     * @par Input
     * aula "a1" (altro oggetto), Bianchi, 9:00-11:00.
     * @par Oracle
     * true.
     */
    @Test
    public void testInConflittoConStessoCodiceAltroOggetto() throws DatiNonValidiException {
        Aula stessaAula = new Aula("a1", "Copia", "Edificio E", 1, 100, EnumSet.noneOf(Dotazione.class));
        assertTrue(prenotazione.inConflittoCon(prenota(stessaAula, altroDocente, intervallo)));
    }

    /**
     * @brief UTC11.19 Test Prenotazione – Candidata di una modifica (stesso identificativo,
     *        FI4.8).
     *
     * @par Test items
     * class Prenotazione: costruttore, getId, inConflittoCon; class Intervallo: costruttore
     * @par Input
     * candidata con lo stesso id, stessa aula, 10:00-12:00; la prenotazione stessa.
     * @par Oracle
     * false.
     */
    @Test
    public void testInConflittoConStessoIdentificativo() throws DatiNonValidiException {
        Prenotazione candidata = new Prenotazione(prenotazione.getId(), aula, docente,
                TipoAttivita.LEZIONE, DENOMINAZIONE, intervalloDelGiorno("10:00", "12:00"), null);
        assertFalse(prenotazione.inConflittoCon(candidata));
        assertFalse(candidata.inConflittoCon(prenotazione));
        assertFalse(prenotazione.inConflittoCon(prenotazione));
    }

    /**
     * @brief UTC11.20 Test Prenotazione – Istante uguale all'inizio (valore limite).
     *
     * @par Test items
     * class Prenotazione: iniziataPrimaDi
     * @par Input
     * 14/12/2026 9:00.
     * @par Oracle
     * false.
     */
    @Test
    public void testIniziataPrimaDiIstanteUgualeAllInizio() {
        assertFalse(prenotazione.iniziataPrimaDi(LocalDateTime.of(data, LocalTime.of(9, 0))));
    }

    /**
     * @brief UTC11.21 Test Prenotazione – Istanti un minuto prima e un minuto dopo l'inizio.
     *
     * @par Test items
     * class Prenotazione: iniziataPrimaDi
     * @par Input
     * 8:59 e 9:01 del 14/12/2026.
     * @par Oracle
     * false e true.
     */
    @Test
    public void testIniziataPrimaDiIntornoAllInizio() {
        assertFalse(prenotazione.iniziataPrimaDi(LocalDateTime.of(data, LocalTime.of(8, 59))));
        assertTrue(prenotazione.iniziataPrimaDi(LocalDateTime.of(data, LocalTime.of(9, 1))));
    }

    /**
     * @brief UTC11.22 Test Prenotazione – Copia dei dati da una candidata (FI4.7, FI4.9).
     *
     * @par Test items
     * class Prenotazione: costruttore, getId, aggiornaDa, getAula, getDocente, getTipo,
     * getDenominazione, getIntervallo, inSerie, getSerie; class Intervallo: costruttore
     * @par Input
     * occorrenza di una serie; candidata con lo stesso id, B2, Bianchi, esame, "Analisi I",
     * 15/12 14-16, senza serie.
     * @par Oracle
     * dati copiati; id e serie invariati.
     */
    @Test
    public void testAggiornaDa() throws DatiNonValidiException {
        Prenotazione occorrenza = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, DENOMINAZIONE,
                intervallo, serie);
        UUID id = occorrenza.getId();
        Intervallo nuovo = new Intervallo(data.plusDays(1), LocalTime.of(14, 0), LocalTime.of(16, 0));
        Prenotazione candidata = new Prenotazione(id, altraAula, altroDocente, TipoAttivita.ESAME,
                "Analisi I", nuovo, null);
        occorrenza.aggiornaDa(candidata);
        assertSame(altraAula, occorrenza.getAula());
        assertSame(altroDocente, occorrenza.getDocente());
        assertEquals(TipoAttivita.ESAME, occorrenza.getTipo());
        assertEquals("Analisi I", occorrenza.getDenominazione());
        assertEquals(nuovo, occorrenza.getIntervallo());
        assertEquals(id, occorrenza.getId());
        assertTrue(occorrenza.inSerie());
        assertSame(serie, occorrenza.getSerie().get());
    }

    /**
     * @brief UTC11.23 Test Prenotazione – Date diverse.
     *
     * @par Test items
     * class Prenotazione: costruttore, compareTo; class Intervallo: costruttore
     * @par Input
     * prenotazione del 14/12 e del 13/12 (ora più tarda).
     * @par Oracle
     * il 13/12 precede.
     */
    @Test
    public void testCompareToDataDiversa() throws DatiNonValidiException {
        Prenotazione primaData = prenota(altraAula, altroDocente,
                new Intervallo(data.minusDays(1), LocalTime.of(17, 0), LocalTime.of(18, 30)));
        assertTrue(primaData.compareTo(prenotazione) < 0);
        assertTrue(prenotazione.compareTo(primaData) > 0);
    }

    /**
     * @brief UTC11.24 Test Prenotazione – Stessa data, ore di inizio diverse.
     *
     * @par Test items
     * class Prenotazione: costruttore, compareTo; class Intervallo: costruttore
     * @par Input
     * 14/12 8:59-9:30 in B2 e 14/12 9:00-11:00 in A1.
     * @par Oracle
     * quella delle 8:59 precede.
     */
    @Test
    public void testCompareToOraInizioDiversa() throws DatiNonValidiException {
        Prenotazione primaOra = prenota(altraAula, altroDocente, intervalloDelGiorno("08:59", "10:00"));
        assertTrue(primaOra.compareTo(prenotazione) < 0);
        assertTrue(prenotazione.compareTo(primaOra) > 0);
    }

    /**
     * @brief UTC11.25 Test Prenotazione – Stessa data e ora, aule diverse con maiuscole
     *        diverse.
     *
     * @par Test items
     * class Prenotazione: costruttore, compareTo; class Aula: costruttore
     * @par Input
     * aule "a2" e "B1".
     * @par Oracle
     * "a2" precede "B1" (ordine senza distinguere maiuscole e minuscole).
     */
    @Test
    public void testCompareToCodiceAula() throws DatiNonValidiException {
        Aula a2 = new Aula("a2", "Aula a2", "Edificio E", 1, 10, EnumSet.noneOf(Dotazione.class));
        Aula b1 = new Aula("B1", "Aula B1", "Edificio E", 1, 10, EnumSet.noneOf(Dotazione.class));
        Prenotazione inA2 = prenota(a2, docente, intervallo);
        Prenotazione inB1 = prenota(b1, altroDocente, intervallo);
        assertTrue(inA2.compareTo(inB1) < 0);
        assertTrue(inB1.compareTo(inA2) > 0);
    }

    /**
     * @brief UTC11.26 Test Prenotazione – Stessa data, ora e aula: decide l'identificativo.
     *
     * @par Test items
     * class Prenotazione: costruttore, compareTo; class Dialoghi: fromString
     * @par Input
     * due prenotazioni con UUID ...01 e ...02.
     * @par Oracle
     * ...01 precede, risultato mai zero.
     */
    @Test
    public void testCompareToIdentificativo() throws DatiNonValidiException {
        Prenotazione prima = new Prenotazione(UUID.fromString("00000000-0000-0000-0000-000000000001"),
                aula, docente, TipoAttivita.LEZIONE, DENOMINAZIONE, intervallo, null);
        Prenotazione seconda = new Prenotazione(UUID.fromString("00000000-0000-0000-0000-000000000002"),
                aula, altroDocente, TipoAttivita.LEZIONE, DENOMINAZIONE, intervallo, null);
        assertTrue(prima.compareTo(seconda) < 0);
        assertTrue(seconda.compareTo(prima) > 0);
    }

    /**
     * @brief UTC11.27 Test Prenotazione – Stessa prenotazione.
     *
     * @par Test items
     * class Prenotazione: costruttore, getId, compareTo
     * @par Input
     * la prenotazione stessa e una candidata con stesso id e stessi dati.
     * @par Oracle
     * zero.
     */
    @Test
    public void testCompareToStessaPrenotazione() throws DatiNonValidiException {
        Prenotazione copia = new Prenotazione(prenotazione.getId(), aula, docente, TipoAttivita.LEZIONE,
                DENOMINAZIONE, intervallo, null);
        assertEquals(0, prenotazione.compareTo(prenotazione));
        assertEquals(0, prenotazione.compareTo(copia));
    }

    /**
     * @brief UTC11.28 Test Prenotazione – Ordinamento di un elenco (FI4.1).
     *
     * @par Test items
     * class Prenotazione: costruttore; class Intervallo: costruttore, conData
     * @par Input
     * prenotazioni del 15/12 9:00, 14/12 9:00 in B2, 14/12 9:00 in A1, 14/12 8:00.
     * @par Oracle
     * 14/12 8:00, 14/12 9:00 A1, 14/12 9:00 B2, 15/12 9:00.
     */
    @Test
    public void testCompareToOrdinamento() throws DatiNonValidiException {
        Prenotazione domani = prenota(aula, docente, intervallo.conData(data.plusDays(1)));
        Prenotazione inB2 = prenota(altraAula, altroDocente, intervallo);
        Prenotazione presto = prenota(altraAula, docente, intervalloDelGiorno("08:00", "09:00"));
        List<Prenotazione> elenco = new ArrayList<>(Arrays.asList(domani, inB2, prenotazione, presto));
        Collections.sort(elenco);
        assertEquals(Arrays.asList(presto, prenotazione, inB2, domani), elenco);
    }

    /**
     * @brief UTC11.29 Test Prenotazione – Stesso identificativo, dati diversi (candidata).
     *
     * @par Test items
     * class Prenotazione: costruttore, getId, equals, hashCode; class Intervallo: conData
     * @par Input
     * candidata con lo stesso id in B2 il 15/12.
     * @par Oracle
     * uguali, con lo stesso hashCode.
     */
    @Test
    public void testEqualsStessoIdentificativo() throws DatiNonValidiException {
        Prenotazione candidata = new Prenotazione(prenotazione.getId(), altraAula, altroDocente,
                TipoAttivita.ESAME, "Analisi I", intervallo.conData(data.plusDays(1)), serie);
        assertTrue(prenotazione.equals(candidata));
        assertTrue(candidata.equals(prenotazione));
        assertEquals(prenotazione.hashCode(), candidata.hashCode());
        assertTrue(prenotazione.equals(prenotazione));
    }

    /**
     * @brief UTC11.30 Test Prenotazione – Stessi dati, identificativi diversi.
     *
     * @par Test items
     * class Prenotazione: costruttore, equals
     * @par Input
     * nuova prenotazione con gli stessi dati.
     * @par Oracle
     * false.
     */
    @Test
    public void testEqualsIdentificativoDiverso() throws DatiNonValidiException {
        assertFalse(prenotazione.equals(new Prenotazione(aula, docente, TipoAttivita.LEZIONE,
                DENOMINAZIONE, intervallo, null)));
    }

    /**
     * @brief UTC11.31 Test Prenotazione – Confronto con null e con un oggetto di un'altra
     *        classe.
     *
     * @par Test items
     * class Prenotazione: equals, getId
     * @par Input
     * null, l'UUID della prenotazione.
     * @par Oracle
     * false.
     */
    @Test
    public void testEqualsNullEAltraClasse() {
        assertFalse(prenotazione.equals(null));
        assertFalse(prenotazione.equals(prenotazione.getId()));
    }

    /**
     * @brief UTC11.32 Test Prenotazione – Il codice hash non cambia con la modifica.
     *
     * @par Test items
     * class Prenotazione: costruttore, hashCode, aggiornaDa, getId; class Intervallo: conData
     * @par Input
     * aggiornaDa() con nuovi dati.
     * @par Oracle
     * stesso hashCode di prima.
     */
    @Test
    public void testHashCodeInvariatoDopoAggiornaDa() throws DatiNonValidiException {
        int prima = prenotazione.hashCode();
        prenotazione.aggiornaDa(new Prenotazione(prenotazione.getId(), altraAula, altroDocente,
                TipoAttivita.ESAME, "Analisi I", intervallo.conData(data.plusDays(1)), null));
        assertEquals(prima, prenotazione.hashCode());
    }
}
