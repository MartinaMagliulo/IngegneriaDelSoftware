/**
 * @file ArchivioTest.java
 * @brief Test di unità della classe Archivio.
 * @author Massimiliano Spadoni
 * @date 10 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica le invarianti dell'archivio (chiavi univoche, riferimenti
 *        validi, nessun conflitto), l'ordine delle liste restituite, le
 *        ricerche e le operazioni tutto-o-niente sulle prenotazioni.
 *
 * Casi di test: UTC15.1–UTC15.60 (modello della lezione 18).
 */
public class ArchivioTest {

    private LocalDate lunedi;
    private LocalDate martedi;

    private Aula a1;
    private Aula b2;
    private Aula c3;
    private Docente rossi;
    private Docente bianchi;
    private Docente verdi;

    /** Aula a1, Rossi, lunedì 14/12/2026 9:00-11:00. */
    private Prenotazione p1;
    /** Aula B2, Bianchi, lunedì 14/12/2026 9:00-11:00. */
    private Prenotazione p2;
    /** Aula a1, Bianchi, martedì 15/12/2026 9:00-11:00. */
    private Prenotazione p3;

    private List<Aula> listaAule;
    private List<Docente> listaDocenti;
    private List<Prenotazione> listaPrenotazioni;
    private Archivio archivio;

    /**
     * @brief Prepara un archivio con tre aule (codici "a1", "B2", "C3"), tre
     *        docenti (Rossi, Bianchi, Verdi) e tre prenotazioni, passate in
     *        ordine diverso da quello atteso in lettura.
     *
     * @throws DatiNonValidiException mai: i dati sono validi.
     */
    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        lunedi = LocalDate.of(2026, 12, 14);
        martedi = LocalDate.of(2026, 12, 15);

        a1 = new Aula("a1", "Aula Uno", "Edificio E", 1, 100, EnumSet.of(Dotazione.PROIETTORE));
        b2 = new Aula("B2", "Aula Due", "Edificio E", 2, 50, EnumSet.noneOf(Dotazione.class));
        c3 = new Aula("C3", "Aula Tre", "Edificio F", -1, 20, EnumSet.of(Dotazione.COMPUTER));
        rossi = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        bianchi = new Docente("anna.bianchi@unisa.it", "Anna", "Bianchi");
        verdi = new Docente("luca.verdi@unisa.it", "Luca", "Verdi");

        p1 = prenota(a1, rossi, lunedi, "09:00", "11:00");
        p2 = prenota(b2, bianchi, lunedi, "09:00", "11:00");
        p3 = prenota(a1, bianchi, martedi, "09:00", "11:00");

        listaAule = new ArrayList<>(Arrays.asList(b2, c3, a1));
        listaDocenti = new ArrayList<>(Arrays.asList(verdi, rossi, bianchi));
        listaPrenotazioni = new ArrayList<>(Arrays.asList(p3, p2, p1));
        archivio = new Archivio(listaAule, listaDocenti, listaPrenotazioni);
    }

    /**
     * @brief Crea una prenotazione singola di una lezione.
     *
     * @param[in] aula Aula prenotata.
     * @param[in] docente Docente responsabile.
     * @param[in] data Giorno della prenotazione.
     * @param[in] inizio Ora di inizio, nel formato "hh:mm".
     * @param[in] fine Ora di fine, nel formato "hh:mm".
     * @return La prenotazione creata.
     * @throws DatiNonValidiException se gli orari non sono validi.
     */
    private Prenotazione prenota(Aula aula, Docente docente, LocalDate data, String inizio, String fine)
            throws DatiNonValidiException {
        Intervallo intervallo = new Intervallo(data, LocalTime.parse(inizio), LocalTime.parse(fine));
        return new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Lezione", intervallo, null);
    }

    /**
     * @brief Crea un intervallo.
     *
     * @param[in] data Giorno dell'intervallo.
     * @param[in] inizio Ora di inizio, nel formato "hh:mm".
     * @param[in] fine Ora di fine, nel formato "hh:mm".
     * @return L'intervallo creato.
     * @throws DatiNonValidiException se gli orari non sono validi.
     */
    private Intervallo intervallo(LocalDate data, String inizio, String fine) throws DatiNonValidiException {
        return new Intervallo(data, LocalTime.parse(inizio), LocalTime.parse(fine));
    }

    // ------------------------------------------------------------ costruttore

    /**
     * @brief UTC15.1 Test Archivio – Archivio vuoto (FI5.4).
     *
     * @par Test items
     * class Archivio: costruttore, getAule, getDocenti, getPrenotazioni
     * @par Input
     * tre liste vuote.
     * @par Oracle
     * getAule(), getDocenti() e getPrenotazioni() vuote.
     */
    @Test
    public void testCostruttoreListeVuote() {
        Archivio vuoto = new Archivio(new ArrayList<Aula>(), new ArrayList<Docente>(),
                new ArrayList<Prenotazione>());
        assertTrue(vuoto.getAule().isEmpty());
        assertTrue(vuoto.getDocenti().isEmpty());
        assertTrue(vuoto.getPrenotazioni().isEmpty());
    }

    /**
     * @brief UTC15.2 Test Archivio – L'archivio contiene tutti e soli gli elementi dati.
     *
     * @par Test items
     * class Archivio: getAule, getDocenti, getPrenotazioni
     * @par Input
     * le liste del setUp.
     * @par Oracle
     * tre aule, tre docenti, tre prenotazioni.
     */
    @Test
    public void testCostruttoreContieneTuttiGliElementi() {
        assertEquals(3, archivio.getAule().size());
        assertTrue(archivio.getAule().containsAll(listaAule));
        assertEquals(3, archivio.getDocenti().size());
        assertTrue(archivio.getDocenti().containsAll(listaDocenti));
        assertEquals(3, archivio.getPrenotazioni().size());
        assertTrue(archivio.getPrenotazioni().containsAll(listaPrenotazioni));
    }

    /**
     * @brief UTC15.3 Test Archivio – Copia difensiva delle liste.
     *
     * @par Test items
     * class Archivio: getAule, getDocenti, getPrenotazioni
     * @par Input
     * le liste passate al costruttore sono svuotate dopo.
     * @par Oracle
     * l'archivio non cambia.
     */
    @Test
    public void testCostruttoreCopiaDifensiva() {
        listaAule.clear();
        listaDocenti.clear();
        listaPrenotazioni.clear();
        assertEquals(3, archivio.getAule().size());
        assertEquals(3, archivio.getDocenti().size());
        assertEquals(3, archivio.getPrenotazioni().size());
    }

    /**
     * @brief UTC15.4 Test Archivio – Una delle liste è null.
     *
     * @par Test items
     * class Archivio: costruttore
     * @par Input
     * null al posto di ciascuna lista.
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testCostruttoreListaNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new Archivio(null, listaDocenti, listaPrenotazioni));
        assertThrows(IllegalArgumentException.class,
            () -> new Archivio(listaAule, null, listaPrenotazioni));
        assertThrows(IllegalArgumentException.class,
            () -> new Archivio(listaAule, listaDocenti, null));
    }

    /**
     * @brief UTC15.5 Test Archivio – Due aule con lo stesso codice a meno di maiuscole (FI1.2).
     *
     * @par Test items
     * class Archivio: costruttore; class Aula: costruttore
     * @par Input
     * aule "a1" e "A1".
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testCostruttoreCodiciDuplicati() throws DatiNonValidiException {
        Aula duplicata = new Aula("A1", "Altra", "Edificio F", 0, 10, EnumSet.noneOf(Dotazione.class));
        assertThrows(IllegalArgumentException.class,
            () -> new Archivio(Arrays.asList(a1, duplicata), listaDocenti, new ArrayList<Prenotazione>()));
    }

    /**
     * @brief UTC15.6 Test Archivio – Due docenti con la stessa e-mail a meno di maiuscole
     *        (FI2.2).
     *
     * @par Test items
     * class Archivio: costruttore; class Docente: costruttore
     * @par Input
     * "mario.rossi@unisa.it" e "MARIO.ROSSI@unisa.it".
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testCostruttoreEmailDuplicate() throws DatiNonValidiException {
        Docente duplicato = new Docente("MARIO.ROSSI@unisa.it", "Marco", "Rossini");
        assertThrows(IllegalArgumentException.class,
            () -> new Archivio(listaAule, Arrays.asList(rossi, duplicato), new ArrayList<Prenotazione>()));
    }

    /**
     * @brief UTC15.7 Test Archivio – Prenotazione che riferisce un'aula assente (NF7).
     *
     * @par Test items
     * class Archivio: costruttore
     * @par Input
     * aule senza a1, prenotazioni p1 e p2.
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testCostruttoreRiferimentoAulaAssente() {
        assertThrows(IllegalArgumentException.class,
            () -> new Archivio(Arrays.asList(b2, c3), listaDocenti, Arrays.asList(p1, p2)));
    }

    /**
     * @brief UTC15.8 Test Archivio – Prenotazione che riferisce un docente assente (NF7).
     *
     * @par Test items
     * class Archivio: costruttore
     * @par Input
     * docenti senza Rossi, prenotazione p1.
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testCostruttoreRiferimentoDocenteAssente() {
        assertThrows(IllegalArgumentException.class,
            () -> new Archivio(listaAule, Arrays.asList(bianchi, verdi), Arrays.asList(p1)));
    }

    /**
     * @brief UTC15.9 Test Archivio – Due prenotazioni in conflitto (NF6).
     *
     * @par Test items
     * class Archivio: costruttore; class Intervallo: costruttore; class Prenotazione:
     * costruttore
     * @par Input
     * p1 e una prenotazione di a1 il 14/12 10:59-12:00 (un minuto di sovrapposizione).
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testCostruttorePrenotazioniInConflitto() throws DatiNonValidiException {
        Prenotazione sovrapposta = prenota(a1, verdi, lunedi, "10:59", "12:00");
        assertThrows(IllegalArgumentException.class,
            () -> new Archivio(listaAule, listaDocenti, Arrays.asList(p1, sovrapposta)));
    }

    /**
     * @brief UTC15.10 Test Archivio – Prenotazioni contigue nella stessa aula (valore limite).
     *
     * @par Test items
     * class Archivio: costruttore, getPrenotazioni; class Intervallo: costruttore; class
     * Prenotazione: costruttore
     * @par Input
     * p1 e una prenotazione di a1 il 14/12 11:00-13:00.
     * @par Oracle
     * archivio creato con due prenotazioni.
     */
    @Test
    public void testCostruttorePrenotazioniContigue() throws DatiNonValidiException {
        Prenotazione contigua = prenota(a1, rossi, lunedi, "11:00", "13:00");
        Archivio creato = new Archivio(listaAule, listaDocenti, Arrays.asList(p1, contigua));
        assertEquals(Arrays.asList(p1, contigua), creato.getPrenotazioni());
    }

    /**
     * @brief UTC15.11 Test Archivio – La stessa prenotazione due volte.
     *
     * @par Test items
     * class Archivio: costruttore
     * @par Input
     * p1, p1.
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testCostruttorePrenotazioneDuplicata() {
        assertThrows(IllegalArgumentException.class,
            () -> new Archivio(listaAule, listaDocenti, Arrays.asList(p1, p1)));
    }

    // ------------------------------------------------------------------- aule

    /**
     * @brief UTC15.12 Test Archivio – Aule ordinate per codice senza distinguere maiuscole
     *        (FI1.7).
     *
     * @par Test items
     * class Archivio: getAule
     * @par Input
     * aule inserite come B2, C3, a1.
     * @par Oracle
     * a1, B2, C3.
     */
    @Test
    public void testGetAuleOrdinatePerCodice() {
        assertEquals(Arrays.asList(a1, b2, c3), archivio.getAule());
    }

    /**
     * @brief UTC15.13 Test Archivio – La lista delle aule non è modificabile.
     *
     * @par Test items
     * class Archivio: getAule
     * @par Input
     * add e remove sulla lista restituita.
     * @par Oracle
     * UnsupportedOperationException.
     */
    @Test
    public void testGetAuleNonModificabile() {
        List<Aula> aule = archivio.getAule();
        assertThrows(UnsupportedOperationException.class, () -> aule.add(c3));
        assertThrows(UnsupportedOperationException.class, () -> aule.remove(0));
    }

    /**
     * @brief UTC15.14 Test Archivio – Ricerca per codice senza distinguere maiuscole.
     *
     * @par Test items
     * class Archivio: trovaAula
     * @par Input
     * "A1", " b2 ".
     * @par Oracle
     * gli oggetti a1 e B2 dell'archivio.
     */
    @Test
    public void testTrovaAula() {
        assertSame(a1, archivio.trovaAula("A1").get());
        assertSame(b2, archivio.trovaAula(" b2 ").get());
    }

    /**
     * @brief UTC15.15 Test Archivio – Codice assente o solo parziale.
     *
     * @par Test items
     * class Archivio: trovaAula
     * @par Input
     * "Z9", "a".
     * @par Oracle
     * risultato vuoto.
     */
    @Test
    public void testTrovaAulaAssente() {
        assertFalse(archivio.trovaAula("Z9").isPresent());
        assertFalse(archivio.trovaAula("a").isPresent());
    }

    /**
     * @brief UTC15.16 Test Archivio – Aggiunta di un'aula nuova.
     *
     * @par Test items
     * class Archivio: aggiungiAula, getAule, getDocenti, getPrenotazioni; class Aula:
     * costruttore
     * @par Input
     * aula "A0".
     * @par Oracle
     * presente al primo posto dell'elenco; docenti e prenotazioni invariati.
     */
    @Test
    public void testAggiungiAula() throws DatiNonValidiException {
        Aula a0 = new Aula("A0", "Aula Zero", "Edificio E", 0, 10, EnumSet.noneOf(Dotazione.class));
        archivio.aggiungiAula(a0);
        assertEquals(Arrays.asList(a0, a1, b2, c3), archivio.getAule());
        assertEquals(3, archivio.getDocenti().size());
        assertEquals(3, archivio.getPrenotazioni().size());
    }

    /**
     * @brief UTC15.17 Test Archivio – Aggiunta di un'aula con codice già presente a meno di
     *        maiuscole.
     *
     * @par Test items
     * class Archivio: aggiungiAula, getAule, trovaAula; class Aula: costruttore
     * @par Input
     * aula "b2".
     * @par Oracle
     * IllegalArgumentException; le aule non cambiano.
     */
    @Test
    public void testAggiungiAulaCodiceDuplicato() throws DatiNonValidiException {
        Aula duplicata = new Aula("b2", "Altra", "Edificio F", 0, 10, EnumSet.noneOf(Dotazione.class));
        assertThrows(IllegalArgumentException.class, () -> archivio.aggiungiAula(duplicata));
        assertEquals(Arrays.asList(a1, b2, c3), archivio.getAule());
        assertSame(b2, archivio.trovaAula("B2").get());
    }

    /**
     * @brief UTC15.18 Test Archivio – Rimozione di un'aula senza prenotazioni.
     *
     * @par Test items
     * class Archivio: rimuoviAula, getAule, trovaAula, getDocenti, getPrenotazioni
     * @par Input
     * C3.
     * @par Oracle
     * non più presente; docenti e prenotazioni invariati.
     */
    @Test
    public void testRimuoviAula() {
        archivio.rimuoviAula(c3);
        assertEquals(Arrays.asList(a1, b2), archivio.getAule());
        assertFalse(archivio.trovaAula("C3").isPresent());
        assertEquals(3, archivio.getDocenti().size());
        assertEquals(3, archivio.getPrenotazioni().size());
    }

    /**
     * @brief UTC15.19 Test Archivio – Rimozione di un'aula con prenotazioni (FI1.6).
     *
     * @par Test items
     * class Archivio: rimuoviAula, getAule
     * @par Input
     * a1.
     * @par Oracle
     * IllegalArgumentException; a1 resta presente.
     */
    @Test
    public void testRimuoviAulaConPrenotazioni() {
        assertThrows(IllegalArgumentException.class, () -> archivio.rimuoviAula(a1));
        assertEquals(Arrays.asList(a1, b2, c3), archivio.getAule());
    }

    /**
     * @brief UTC15.20 Test Archivio – Rimozione di un'aula non presente.
     *
     * @par Test items
     * class Archivio: rimuoviAula, getAule; class Aula: costruttore
     * @par Input
     * aula "Z9".
     * @par Oracle
     * IllegalArgumentException; le aule non cambiano.
     */
    @Test
    public void testRimuoviAulaAssente() throws DatiNonValidiException {
        Aula assente = new Aula("Z9", "Assente", "Edificio Z", 0, 10, EnumSet.noneOf(Dotazione.class));
        assertThrows(IllegalArgumentException.class, () -> archivio.rimuoviAula(assente));
        assertEquals(3, archivio.getAule().size());
    }

    /**
     * @brief UTC15.21 Test Archivio – Rimozione di un'aula dopo averne cancellato le
     *        prenotazioni.
     *
     * @par Test items
     * class Archivio: rimuoviPrenotazioni, rimuoviAula, getAule
     * @par Input
     * rimozione di p2, poi di B2.
     * @par Oracle
     * B2 non più presente.
     */
    @Test
    public void testRimuoviAulaDopoRimozionePrenotazioni() {
        archivio.rimuoviPrenotazioni(Arrays.asList(p2));
        archivio.rimuoviAula(b2);
        assertEquals(Arrays.asList(a1, c3), archivio.getAule());
    }

    // ---------------------------------------------------------------- docenti

    /**
     * @brief UTC15.22 Test Archivio – Docenti ordinati per cognome e nome (FI2.7).
     *
     * @par Test items
     * class Archivio: getDocenti
     * @par Input
     * docenti inseriti come Verdi, Rossi, Bianchi.
     * @par Oracle
     * Bianchi, Rossi, Verdi.
     */
    @Test
    public void testGetDocentiOrdinati() {
        assertEquals(Arrays.asList(bianchi, rossi, verdi), archivio.getDocenti());
    }

    /**
     * @brief UTC15.23 Test Archivio – L'ordine è calcolato in lettura.
     *
     * @par Test items
     * class Archivio: getDocenti; class Docente: costruttore, aggiornaDa
     * @par Input
     * Rossi è modificato con aggiornaDa() in "Abate".
     * @par Oracle
     * Abate (Rossi), Bianchi, Verdi.
     */
    @Test
    public void testGetDocentiOrdineDopoAggiornaDa() throws DatiNonValidiException {
        rossi.aggiornaDa(new Docente("mario.rossi@unisa.it", "Mario", "Abate"));
        assertEquals(Arrays.asList(rossi, bianchi, verdi), archivio.getDocenti());
    }

    /**
     * @brief UTC15.24 Test Archivio – La lista dei docenti non è modificabile.
     *
     * @par Test items
     * class Archivio: getDocenti
     * @par Input
     * add sulla lista restituita.
     * @par Oracle
     * UnsupportedOperationException.
     */
    @Test
    public void testGetDocentiNonModificabile() {
        List<Docente> docenti = archivio.getDocenti();
        assertThrows(UnsupportedOperationException.class, () -> docenti.add(verdi));
    }

    /**
     * @brief UTC15.25 Test Archivio – Ricerca per e-mail senza distinguere maiuscole; e-mail
     *        assente.
     *
     * @par Test items
     * class Archivio: trovaDocente
     * @par Input
     * "Mario.Rossi@UNISA.it", "luigi.neri@unisa.it".
     * @par Oracle
     * Rossi; risultato vuoto.
     */
    @Test
    public void testTrovaDocente() {
        assertSame(rossi, archivio.trovaDocente("Mario.Rossi@UNISA.it").get());
        assertFalse(archivio.trovaDocente("luigi.neri@unisa.it").isPresent());
    }

    /**
     * @brief UTC15.26 Test Archivio – Aggiunta di un docente nuovo.
     *
     * @par Test items
     * class Archivio: aggiungiDocente, getDocenti, getAule, getPrenotazioni; class Docente:
     * costruttore
     * @par Input
     * Luigi Neri.
     * @par Oracle
     * presente, in ordine dopo Bianchi; aule e prenotazioni invariate.
     */
    @Test
    public void testAggiungiDocente() throws DatiNonValidiException {
        Docente neri = new Docente("luigi.neri@unisa.it", "Luigi", "Neri");
        archivio.aggiungiDocente(neri);
        assertEquals(Arrays.asList(bianchi, neri, rossi, verdi), archivio.getDocenti());
        assertEquals(3, archivio.getAule().size());
        assertEquals(3, archivio.getPrenotazioni().size());
    }

    /**
     * @brief UTC15.27 Test Archivio – Aggiunta di un docente con e-mail già presente a meno di
     *        maiuscole.
     *
     * @par Test items
     * class Archivio: aggiungiDocente, getDocenti; class Docente: costruttore
     * @par Input
     * "LUCA.VERDI@unisa.it".
     * @par Oracle
     * IllegalArgumentException; i docenti non cambiano.
     */
    @Test
    public void testAggiungiDocenteEmailDuplicata() throws DatiNonValidiException {
        Docente duplicato = new Docente("LUCA.VERDI@unisa.it", "Luca", "Verdini");
        assertThrows(IllegalArgumentException.class, () -> archivio.aggiungiDocente(duplicato));
        assertEquals(Arrays.asList(bianchi, rossi, verdi), archivio.getDocenti());
    }

    /**
     * @brief UTC15.28 Test Archivio – Rimozione di un docente senza prenotazioni.
     *
     * @par Test items
     * class Archivio: rimuoviDocente, getDocenti, getAule, getPrenotazioni
     * @par Input
     * Verdi.
     * @par Oracle
     * non più presente; aule e prenotazioni invariate.
     */
    @Test
    public void testRimuoviDocente() {
        archivio.rimuoviDocente(verdi);
        assertEquals(Arrays.asList(bianchi, rossi), archivio.getDocenti());
        assertEquals(3, archivio.getAule().size());
        assertEquals(3, archivio.getPrenotazioni().size());
    }

    /**
     * @brief UTC15.29 Test Archivio – Rimozione di un docente con prenotazioni (FI2.6) o
     *        assente.
     *
     * @par Test items
     * class Archivio: rimuoviDocente, getDocenti; class Docente: costruttore
     * @par Input
     * Rossi; Luigi Neri (non presente).
     * @par Oracle
     * IllegalArgumentException in entrambi i casi; i docenti non cambiano.
     */
    @Test
    public void testRimuoviDocenteNonRimovibile() throws DatiNonValidiException {
        Docente neri = new Docente("luigi.neri@unisa.it", "Luigi", "Neri");
        assertThrows(IllegalArgumentException.class, () -> archivio.rimuoviDocente(rossi));
        assertThrows(IllegalArgumentException.class, () -> archivio.rimuoviDocente(neri));
        assertEquals(Arrays.asList(bianchi, rossi, verdi), archivio.getDocenti());
    }

    // ----------------------------------------------------------- prenotazioni

    /**
     * @brief UTC15.30 Test Archivio – Prenotazioni ordinate per data, ora e codice dell'aula
     *        (FI4.1).
     *
     * @par Test items
     * class Archivio: getPrenotazioni
     * @par Input
     * prenotazioni inserite come p3, p2, p1.
     * @par Oracle
     * p1 (a1), p2 (B2), p3.
     */
    @Test
    public void testGetPrenotazioniOrdinate() {
        assertEquals(Arrays.asList(p1, p2, p3), archivio.getPrenotazioni());
    }

    /**
     * @brief UTC15.31 Test Archivio – L'ordine delle prenotazioni è calcolato in lettura.
     *
     * @par Test items
     * class Archivio: conflittiCon, getPrenotazioni; class Prenotazione: costruttore, getId,
     * aggiornaDa; class Intervallo: costruttore
     * @par Input
     * p1 spostata con aggiornaDa() a mercoledì 16/12.
     * @par Oracle
     * p2, p3, p1.
     */
    @Test
    public void testGetPrenotazioniOrdineDopoAggiornaDa() throws DatiNonValidiException {
        Prenotazione candidata = new Prenotazione(p1.getId(), a1, rossi, TipoAttivita.LEZIONE, "Lezione",
                intervallo(lunedi.plusDays(2), "09:00", "11:00"), null);
        assertTrue(archivio.conflittiCon(candidata).isEmpty());
        p1.aggiornaDa(candidata);
        assertEquals(Arrays.asList(p2, p3, p1), archivio.getPrenotazioni());
    }

    /**
     * @brief UTC15.32 Test Archivio – La lista delle prenotazioni non è modificabile.
     *
     * @par Test items
     * class Archivio: getPrenotazioni
     * @par Input
     * clear sulla lista restituita.
     * @par Oracle
     * UnsupportedOperationException.
     */
    @Test
    public void testGetPrenotazioniNonModificabile() {
        List<Prenotazione> prenotazioni = archivio.getPrenotazioni();
        assertThrows(UnsupportedOperationException.class, () -> prenotazioni.clear());
    }

    /**
     * @brief UTC15.33 Test Archivio – Prenotazioni di un'aula.
     *
     * @par Test items
     * class Archivio: prenotazioniDi; class Aula: costruttore
     * @par Input
     * a1; un altro oggetto con codice "A1"; C3.
     * @par Oracle
     * [p1, p3], [p1, p3], lista vuota.
     */
    @Test
    public void testPrenotazioniDiAula() throws DatiNonValidiException {
        Aula stessoCodice = new Aula("A1", "Copia", "Edificio E", 1, 10, EnumSet.noneOf(Dotazione.class));
        assertEquals(Arrays.asList(p1, p3), archivio.prenotazioniDi(a1));
        assertEquals(Arrays.asList(p1, p3), archivio.prenotazioniDi(stessoCodice));
        assertTrue(archivio.prenotazioniDi(c3).isEmpty());
    }

    /**
     * @brief UTC15.34 Test Archivio – Prenotazioni di un docente.
     *
     * @par Test items
     * class Archivio: prenotazioniDi
     * @par Input
     * Bianchi; Verdi.
     * @par Oracle
     * [p2, p3]; lista vuota.
     */
    @Test
    public void testPrenotazioniDiDocente() {
        assertEquals(Arrays.asList(p2, p3), archivio.prenotazioniDi(bianchi));
        assertTrue(archivio.prenotazioniDi(verdi).isEmpty());
    }

    /**
     * @brief UTC15.35 Test Archivio – Le liste delle prenotazioni di aula e docente non sono
     *        modificabili.
     *
     * @par Test items
     * class Archivio: prenotazioniDi
     * @par Input
     * add sulle liste restituite.
     * @par Oracle
     * UnsupportedOperationException.
     */
    @Test
    public void testPrenotazioniDiNonModificabile() {
        List<Prenotazione> diAula = archivio.prenotazioniDi(a1);
        List<Prenotazione> diDocente = archivio.prenotazioniDi(verdi);
        assertThrows(UnsupportedOperationException.class, () -> diAula.add(p2));
        assertThrows(UnsupportedOperationException.class, () -> diDocente.add(p2));
    }

    /**
     * @brief UTC15.36 Test Archivio – Candidata senza conflitti.
     *
     * @par Test items
     * class Archivio: conflittiCon; class Intervallo: costruttore; class Prenotazione:
     * costruttore
     * @par Input
     * C3, Verdi, 14/12 9:00-11:00.
     * @par Oracle
     * lista vuota.
     */
    @Test
    public void testConflittiConNessuno() throws DatiNonValidiException {
        assertTrue(archivio.conflittiCon(prenota(c3, verdi, lunedi, "09:00", "11:00")).isEmpty());
    }

    /**
     * @brief UTC15.37 Test Archivio – Conflitto per aula (FI3.10).
     *
     * @par Test items
     * class Archivio: conflittiCon; class Intervallo: costruttore; class Prenotazione:
     * costruttore
     * @par Input
     * a1, Verdi, 14/12 10:00-12:00.
     * @par Oracle
     * [p1].
     */
    @Test
    public void testConflittiConStessaAula() throws DatiNonValidiException {
        assertEquals(Arrays.asList(p1), archivio.conflittiCon(prenota(a1, verdi, lunedi, "10:00", "12:00")));
    }

    /**
     * @brief UTC15.38 Test Archivio – Conflitto per docente (FI3.11).
     *
     * @par Test items
     * class Archivio: conflittiCon; class Intervallo: costruttore; class Prenotazione:
     * costruttore
     * @par Input
     * C3, Rossi, 14/12 8:00-9:01.
     * @par Oracle
     * [p1].
     */
    @Test
    public void testConflittiConStessoDocente() throws DatiNonValidiException {
        assertEquals(Arrays.asList(p1), archivio.conflittiCon(prenota(c3, rossi, lunedi, "08:00", "09:01")));
    }

    /**
     * @brief UTC15.39 Test Archivio – Più conflitti, restituiti in ordine.
     *
     * @par Test items
     * class Archivio: conflittiCon, getPrenotazioni; class Intervallo: costruttore; class
     * Prenotazione: costruttore
     * @par Input
     * a1, Bianchi, 14/12 8:00-12:00.
     * @par Oracle
     * [p1, p2] (p1 per l'aula, p2 per il docente); l'archivio non cambia.
     */
    @Test
    public void testConflittiConPiuPrenotazioni() throws DatiNonValidiException {
        List<Prenotazione> conflitti = archivio.conflittiCon(prenota(a1, bianchi, lunedi, "08:00", "12:00"));
        assertEquals(Arrays.asList(p1, p2), conflitti);
        assertThrows(UnsupportedOperationException.class, () -> conflitti.clear());
        assertEquals(3, archivio.getPrenotazioni().size());
    }

    /**
     * @brief UTC15.40 Test Archivio – Candidata contigua (valore limite).
     *
     * @par Test items
     * class Archivio: conflittiCon; class Intervallo: costruttore; class Prenotazione:
     * costruttore
     * @par Input
     * a1, Rossi, 14/12 11:00-13:00.
     * @par Oracle
     * lista vuota.
     */
    @Test
    public void testConflittiConContigua() throws DatiNonValidiException {
        assertTrue(archivio.conflittiCon(prenota(a1, rossi, lunedi, "11:00", "13:00")).isEmpty());
    }

    /**
     * @brief UTC15.41 Test Archivio – Candidata di una modifica (FI4.8).
     *
     * @par Test items
     * class Archivio: conflittiCon; class Prenotazione: costruttore, getId, getIntervallo
     * @par Input
     * candidata con l'id di p1 e gli stessi dati; poi spostata in B2.
     * @par Oracle
     * lista vuota (p1 non compare); poi [p2].
     */
    @Test
    public void testConflittiConCandidataDiUnaModifica() throws DatiNonValidiException {
        Prenotazione stessa = new Prenotazione(p1.getId(), a1, rossi, TipoAttivita.ESAME, "Esame",
                p1.getIntervallo(), null);
        assertTrue(archivio.conflittiCon(stessa).isEmpty());
        Prenotazione inB2 = new Prenotazione(p1.getId(), b2, rossi, TipoAttivita.ESAME, "Esame",
                p1.getIntervallo(), null);
        assertEquals(Arrays.asList(p2), archivio.conflittiCon(inB2));
    }

    /**
     * @brief UTC15.42 Test Archivio – Aule libere in un intervallo occupato (FI3.1).
     *
     * @par Test items
     * class Archivio: auleLibere; class Intervallo: costruttore
     * @par Input
     * 14/12 10:00-12:00.
     * @par Oracle
     * [C3].
     */
    @Test
    public void testAuleLibereIntervalloOccupato() throws DatiNonValidiException {
        assertEquals(Arrays.asList(c3), archivio.auleLibere(intervallo(lunedi, "10:00", "12:00")));
    }

    /**
     * @brief UTC15.43 Test Archivio – Intervallo contiguo alle prenotazioni (valore limite).
     *
     * @par Test items
     * class Archivio: getAule, auleLibere; class Intervallo: costruttore
     * @par Input
     * 14/12 11:00-13:00.
     * @par Oracle
     * tutte le aule, nell'ordine di getAule().
     */
    @Test
    public void testAuleLibereIntervalloContiguo() throws DatiNonValidiException {
        assertEquals(archivio.getAule(), archivio.auleLibere(intervallo(lunedi, "11:00", "13:00")));
        assertEquals(Arrays.asList(a1, b2, c3), archivio.auleLibere(intervallo(lunedi, "08:00", "09:00")));
    }

    /**
     * @brief UTC15.44 Test Archivio – Sovrapposizione di un minuto (valore limite).
     *
     * @par Test items
     * class Archivio: auleLibere; class Intervallo: costruttore
     * @par Input
     * 14/12 10:59-12:00.
     * @par Oracle
     * [C3].
     */
    @Test
    public void testAuleLibereSovrapposizioneDiUnMinuto() throws DatiNonValidiException {
        assertEquals(Arrays.asList(c3), archivio.auleLibere(intervallo(lunedi, "10:59", "12:00")));
    }

    /**
     * @brief UTC15.45 Test Archivio – Stesso orario in una data senza prenotazioni.
     *
     * @par Test items
     * class Archivio: auleLibere; class Intervallo: costruttore
     * @par Input
     * mercoledì 16/12 9:00-11:00.
     * @par Oracle
     * tutte le aule.
     */
    @Test
    public void testAuleLibereAltraData() throws DatiNonValidiException {
        assertEquals(Arrays.asList(a1, b2, c3),
                archivio.auleLibere(intervallo(lunedi.plusDays(2), "09:00", "11:00")));
    }

    /**
     * @brief UTC15.46 Test Archivio – Nessuna aula libera; lista non modificabile.
     *
     * @par Test items
     * class Archivio: aggiungiPrenotazioni, auleLibere; class Intervallo: costruttore; class
     * Prenotazione: costruttore
     * @par Input
     * C3 prenotata il 14/12 9:00-11:00, poi ricerca nello stesso intervallo.
     * @par Oracle
     * lista vuota, non modificabile.
     */
    @Test
    public void testAuleLibereNessuna() throws DatiNonValidiException {
        archivio.aggiungiPrenotazioni(Arrays.asList(prenota(c3, verdi, lunedi, "09:00", "11:00")));
        List<Aula> libere = archivio.auleLibere(intervallo(lunedi, "09:00", "11:00"));
        assertTrue(libere.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> libere.add(c3));
    }

    /**
     * @brief UTC15.47 Test Archivio – Aggiunta di una prenotazione singola.
     *
     * @par Test items
     * class Archivio: aggiungiPrenotazioni, getPrenotazioni, getAule, getDocenti; class
     * Intervallo: costruttore; class Prenotazione: costruttore
     * @par Input
     * [C3, Verdi, 14/12 9:00-11:00].
     * @par Oracle
     * presente nell'elenco al posto atteso; aule e docenti invariati.
     */
    @Test
    public void testAggiungiPrenotazioniSingola() throws DatiNonValidiException {
        Prenotazione nuova = prenota(c3, verdi, lunedi, "09:00", "11:00");
        archivio.aggiungiPrenotazioni(Collections.singletonList(nuova));
        assertEquals(Arrays.asList(p1, p2, nuova, p3), archivio.getPrenotazioni());
        assertEquals(3, archivio.getAule().size());
        assertEquals(3, archivio.getDocenti().size());
    }

    /**
     * @brief UTC15.48 Test Archivio – Aggiunta delle occorrenze di una serie.
     *
     * @par Test items
     * class Archivio: aggiungiPrenotazioni, getPrenotazioni; class Serie: costruttore,
     * dateOccorrenze; class Prenotazione: costruttore; class Intervallo: costruttore, conData
     * @par Input
     * tre occorrenze settimanali in C3 con Verdi dal 14/12 al 28/12.
     * @par Oracle
     * tutte presenti.
     */
    @Test
    public void testAggiungiPrenotazioniSerie() throws DatiNonValidiException {
        Serie serie = new Serie(LocalDate.of(2026, 12, 28));
        Intervallo primo = intervallo(lunedi, "09:00", "11:00");
        List<Prenotazione> occorrenze = new ArrayList<>();
        for (LocalDate giorno : serie.dateOccorrenze(lunedi)) {
            occorrenze.add(new Prenotazione(c3, verdi, TipoAttivita.LEZIONE, "Lezione",
                    primo.conData(giorno), serie));
        }
        archivio.aggiungiPrenotazioni(occorrenze);
        assertEquals(6, archivio.getPrenotazioni().size());
        assertTrue(archivio.getPrenotazioni().containsAll(occorrenze));
    }

    /**
     * @brief UTC15.49 Test Archivio – Lista vuota.
     *
     * @par Test items
     * class Archivio: aggiungiPrenotazioni, getPrenotazioni
     * @par Input
     * lista vuota.
     * @par Oracle
     * nessuna eccezione, prenotazioni invariate.
     */
    @Test
    public void testAggiungiPrenotazioniListaVuota() {
        archivio.aggiungiPrenotazioni(new ArrayList<Prenotazione>());
        assertEquals(Arrays.asList(p1, p2, p3), archivio.getPrenotazioni());
    }

    /**
     * @brief UTC15.50 Test Archivio – Aggiunta contigua a una prenotazione esistente (valore
     *        limite).
     *
     * @par Test items
     * class Archivio: aggiungiPrenotazioni, getPrenotazioni; class Intervallo: costruttore;
     * class Prenotazione: costruttore
     * @par Input
     * [a1, Rossi, 14/12 11:00-13:00].
     * @par Oracle
     * presente.
     */
    @Test
    public void testAggiungiPrenotazioniContigua() throws DatiNonValidiException {
        Prenotazione contigua = prenota(a1, rossi, lunedi, "11:00", "13:00");
        archivio.aggiungiPrenotazioni(Arrays.asList(contigua));
        assertTrue(archivio.getPrenotazioni().contains(contigua));
    }

    /**
     * @brief UTC15.51 Test Archivio – Una sola prenotazione della lista in conflitto con
     *        l'archivio (NF9).
     *
     * @par Test items
     * class Archivio: aggiungiPrenotazioni, getPrenotazioni; class Intervallo: costruttore;
     * class Prenotazione: costruttore
     * @par Input
     * [C3 il 14/12, a1 il 14/12 10:00-12:00 (in conflitto con p1), C3 il 21/12].
     * @par Oracle
     * IllegalArgumentException; nessuna prenotazione aggiunta.
     */
    @Test
    public void testAggiungiPrenotazioniUnaInConflittoConArchivio() throws DatiNonValidiException {
        Prenotazione prima = prenota(c3, verdi, lunedi, "09:00", "11:00");
        Prenotazione inConflitto = prenota(a1, verdi, lunedi, "10:00", "12:00");
        Prenotazione ultima = prenota(c3, verdi, lunedi.plusDays(7), "09:00", "11:00");
        assertThrows(IllegalArgumentException.class,
            () -> archivio.aggiungiPrenotazioni(Arrays.asList(prima, inConflitto, ultima)));
        assertEquals(Arrays.asList(p1, p2, p3), archivio.getPrenotazioni());
    }

    /**
     * @brief UTC15.52 Test Archivio – Due prenotazioni della lista in conflitto tra loro (NF6).
     *
     * @par Test items
     * class Archivio: aggiungiPrenotazioni, getPrenotazioni; class Intervallo: costruttore;
     * class Prenotazione: costruttore
     * @par Input
     * [C3 14/12 9:00-11:00 con Verdi, C3 14/12 11:00-12:00 con Rossi, C3 14/12 10:59-11:30 con
     * Verdi]: solo l'ultima si sovrappone, e solo alle altre due della lista.
     * @par Oracle
     * IllegalArgumentException; nessuna prenotazione aggiunta.
     */
    @Test
    public void testAggiungiPrenotazioniConflittoNellaLista() throws DatiNonValidiException {
        Prenotazione prima = prenota(c3, verdi, lunedi, "09:00", "11:00");
        Prenotazione seconda = prenota(c3, rossi, lunedi, "11:00", "12:00");
        Prenotazione sovrapposta = prenota(c3, verdi, lunedi, "10:59", "12:00");
        assertThrows(IllegalArgumentException.class,
            () -> archivio.aggiungiPrenotazioni(Arrays.asList(prima, seconda, sovrapposta)));
        assertEquals(Arrays.asList(p1, p2, p3), archivio.getPrenotazioni());
    }

    /**
     * @brief UTC15.53 Test Archivio – Prenotazione che riferisce un'aula o un docente non
     *        presenti (NF7).
     *
     * @par Test items
     * class Archivio: aggiungiPrenotazioni, getPrenotazioni; class Aula: costruttore; class
     * Docente: costruttore; class Intervallo: costruttore; class Prenotazione: costruttore
     * @par Input
     * [C3 con Verdi valida, aula "D4" non presente]; [docente Neri non presente].
     * @par Oracle
     * IllegalArgumentException; nessuna prenotazione aggiunta.
     */
    @Test
    public void testAggiungiPrenotazioniRiferimentoAssente() throws DatiNonValidiException {
        Aula d4 = new Aula("D4", "Aula Quattro", "Edificio F", 0, 10, EnumSet.noneOf(Dotazione.class));
        Docente neri = new Docente("luigi.neri@unisa.it", "Luigi", "Neri");
        Prenotazione valida = prenota(c3, verdi, lunedi, "09:00", "11:00");
        Prenotazione aulaAssente = prenota(d4, verdi, martedi, "09:00", "11:00");
        Prenotazione docenteAssente = prenota(c3, neri, martedi, "14:00", "16:00");
        assertThrows(IllegalArgumentException.class,
            () -> archivio.aggiungiPrenotazioni(Arrays.asList(valida, aulaAssente)));
        assertThrows(IllegalArgumentException.class,
            () -> archivio.aggiungiPrenotazioni(Arrays.asList(valida, docenteAssente)));
        assertEquals(Arrays.asList(p1, p2, p3), archivio.getPrenotazioni());
    }

    /**
     * @brief UTC15.54 Test Archivio – Prenotazione già presente.
     *
     * @par Test items
     * class Archivio: aggiungiPrenotazioni, getPrenotazioni; class Prenotazione: costruttore,
     * getId; class Intervallo: costruttore
     * @par Input
     * [p3]; [candidata con l'id di p1 spostata al 16/12].
     * @par Oracle
     * IllegalArgumentException in entrambi i casi; prenotazioni invariate.
     */
    @Test
    public void testAggiungiPrenotazioniGiaPresente() throws DatiNonValidiException {
        Prenotazione stessoId = new Prenotazione(p1.getId(), c3, verdi, TipoAttivita.LEZIONE, "Lezione",
                intervallo(lunedi.plusDays(2), "09:00", "11:00"), null);
        assertThrows(IllegalArgumentException.class,
            () -> archivio.aggiungiPrenotazioni(Arrays.asList(p3)));
        assertThrows(IllegalArgumentException.class,
            () -> archivio.aggiungiPrenotazioni(Arrays.asList(stessoId)));
        assertEquals(Arrays.asList(p1, p2, p3), archivio.getPrenotazioni());
    }

    /**
     * @brief UTC15.55 Test Archivio – La stessa prenotazione due volte nella lista.
     *
     * @par Test items
     * class Archivio: aggiungiPrenotazioni, getPrenotazioni; class Intervallo: costruttore;
     * class Prenotazione: costruttore
     * @par Input
     * [nuova, nuova].
     * @par Oracle
     * IllegalArgumentException; nessuna prenotazione aggiunta.
     */
    @Test
    public void testAggiungiPrenotazioniDuplicataNellaLista() throws DatiNonValidiException {
        Prenotazione nuova = prenota(c3, verdi, lunedi, "09:00", "11:00");
        assertThrows(IllegalArgumentException.class,
            () -> archivio.aggiungiPrenotazioni(Arrays.asList(nuova, nuova)));
        assertEquals(3, archivio.getPrenotazioni().size());
    }

    /**
     * @brief UTC15.56 Test Archivio – Lista null.
     *
     * @par Test items
     * class Archivio: aggiungiPrenotazioni
     * @par Input
     * null.
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testAggiungiPrenotazioniNull() {
        assertThrows(IllegalArgumentException.class, () -> archivio.aggiungiPrenotazioni(null));
    }

    /**
     * @brief UTC15.57 Test Archivio – Rimozione di più prenotazioni.
     *
     * @par Test items
     * class Archivio: rimuoviPrenotazioni, getPrenotazioni, getAule, getDocenti
     * @par Input
     * [p1, p3].
     * @par Oracle
     * resta solo p2; aule e docenti invariati.
     */
    @Test
    public void testRimuoviPrenotazioni() {
        archivio.rimuoviPrenotazioni(Arrays.asList(p1, p3));
        assertEquals(Arrays.asList(p2), archivio.getPrenotazioni());
        assertEquals(3, archivio.getAule().size());
        assertEquals(3, archivio.getDocenti().size());
    }

    /**
     * @brief UTC15.58 Test Archivio – Una sola prenotazione della lista non presente.
     *
     * @par Test items
     * class Archivio: rimuoviPrenotazioni, getPrenotazioni; class Intervallo: costruttore;
     * class Prenotazione: costruttore
     * @par Input
     * [p1, prenotazione mai aggiunta].
     * @par Oracle
     * IllegalArgumentException; nessuna prenotazione rimossa.
     */
    @Test
    public void testRimuoviPrenotazioniUnaAssente() throws DatiNonValidiException {
        Prenotazione assente = prenota(c3, verdi, lunedi, "09:00", "11:00");
        assertThrows(IllegalArgumentException.class,
            () -> archivio.rimuoviPrenotazioni(Arrays.asList(p1, assente)));
        assertEquals(Arrays.asList(p1, p2, p3), archivio.getPrenotazioni());
    }

    /**
     * @brief UTC15.59 Test Archivio – Lista vuota.
     *
     * @par Test items
     * class Archivio: rimuoviPrenotazioni, getPrenotazioni
     * @par Input
     * lista vuota.
     * @par Oracle
     * nessuna eccezione, prenotazioni invariate.
     */
    @Test
    public void testRimuoviPrenotazioniListaVuota() {
        archivio.rimuoviPrenotazioni(new ArrayList<Prenotazione>());
        assertEquals(Arrays.asList(p1, p2, p3), archivio.getPrenotazioni());
    }

    /**
     * @brief UTC15.60 Test Archivio – Lista null.
     *
     * @par Test items
     * class Archivio: rimuoviPrenotazioni
     * @par Input
     * null.
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testRimuoviPrenotazioniNull() {
        assertThrows(IllegalArgumentException.class, () -> archivio.rimuoviPrenotazioni(null));
    }

    /**
     * @brief UTC15.61 Test Archivio – auleLibere() esclude le aule indisponibili nella data richiesta (FI1.26).
     */
    @Test
    public void testAuleLibereEscludeIndisponibili() throws DatiNonValidiException {
        PeriodoIndisponibilita periodo = new PeriodoIndisponibilita(lunedi, lunedi.plusDays(2));
        c3.aggiornaDa(c3.conIndisponibilita(periodo));
        assertFalse(archivio.auleLibere(intervallo(lunedi, "09:00", "11:00")).contains(c3));
        assertTrue(archivio.auleLibere(intervallo(lunedi.plusDays(3), "09:00", "11:00")).contains(c3));
    }
}
