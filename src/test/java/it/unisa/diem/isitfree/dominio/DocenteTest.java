/**
 * @file DocenteTest.java
 * @brief Test di unità della classe Docente.
 * @author Massimiliano Spadoni
 * @date 10 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica validazione (formato dell'e-mail compreso), modifica
 *        tramite candidata, ordinamento e uguaglianza dei docenti.
 *
 * Casi di test: UTC10.1–UTC10.27 (modello della lezione 18).
 */
public class DocenteTest {

    private static final String OBBLIGATORIO = "campo obbligatorio";
    private static final String FORMATO_NON_VALIDO = "formato non valido (es. nome.cognome@unisa.it)";

    private Docente docente;

    /**
     * @brief Prepara il docente Mario Rossi.
     *
     * @throws DatiNonValidiException mai: i dati sono validi.
     */
    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
    }

    /**
     * @brief Verifica che un indirizzo sia rifiutato per il solo formato.
     *
     * @param[in] email Indirizzo malformato.
     */
    private void verificaFormatoNonValido(String email) {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Docente(email, "Mario", "Rossi"), email);
        assertEquals(1, e.getErrori().size(), email);
        assertEquals(FORMATO_NON_VALIDO, e.getErrori().get("email"), email);
    }

    /**
     * @brief UTC10.1 Test Docente – Costruttore con dati validi.
     *
     * @par Test items
     * class Docente: costruttore, getEmail, getNome, getCognome
     * @par Input
     * mario.rossi@unisa.it, Mario, Rossi.
     * @par Oracle
     * i getter restituiscono i valori dati.
     */
    @Test
    public void testCostruttoreDatiValidi() {
        assertEquals("mario.rossi@unisa.it", docente.getEmail());
        assertEquals("Mario", docente.getNome());
        assertEquals("Rossi", docente.getCognome());
    }

    /**
     * @brief UTC10.2 Test Docente – Testi con spazi iniziali e finali.
     *
     * @par Test items
     * class Docente: costruttore, getEmail, getNome, getCognome
     * @par Input
     * " anna.bianchi@unisa.it ", " Anna ", " Bianchi ".
     * @par Oracle
     * testi senza spazi esterni.
     */
    @Test
    public void testCostruttoreTestiConSpazi() throws DatiNonValidiException {
        Docente conSpazi = new Docente(" anna.bianchi@unisa.it ", " Anna ", " Bianchi ");
        assertEquals("anna.bianchi@unisa.it", conSpazi.getEmail());
        assertEquals("Anna", conSpazi.getNome());
        assertEquals("Bianchi", conSpazi.getCognome());
    }

    /**
     * @brief UTC10.3 Test Docente – E-mail vuota o mancante.
     *
     * @par Test items
     * class Docente: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * "", " ", null.
     * @par Oracle
     * il solo campo `email`, motivo "campo obbligatorio".
     */
    @Test
    public void testCostruttoreEmailVuota() {
        for (String email : new String[] {"", "  ", null}) {
            DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> new Docente(email, "Mario", "Rossi"));
            assertEquals(1, e.getErrori().size());
            assertEquals(OBBLIGATORIO, e.getErrori().get("email"));
        }
    }

    /**
     * @brief UTC10.4 Test Docente – E-mail senza chiocciola.
     *
     * @par Test items
     * class Docente: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * "mario.rossi.unisa.it".
     * @par Oracle
     * campo `email`, motivo di formato.
     */
    @Test
    public void testCostruttoreEmailSenzaChiocciola() {
        verificaFormatoNonValido("mario.rossi.unisa.it");
    }

    /**
     * @brief UTC10.5 Test Docente – E-mail con due chiocciole.
     *
     * @par Test items
     * class Docente: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * "mario@rossi@unisa.it".
     * @par Oracle
     * campo `email`, motivo di formato.
     */
    @Test
    public void testCostruttoreEmailDueChiocciole() {
        verificaFormatoNonValido("mario@rossi@unisa.it");
    }

    /**
     * @brief UTC10.6 Test Docente – Dominio senza punto.
     *
     * @par Test items
     * class Docente: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * "mario.rossi@unisa".
     * @par Oracle
     * campo `email`, motivo di formato.
     */
    @Test
    public void testCostruttoreEmailDominioSenzaPunto() {
        verificaFormatoNonValido("mario.rossi@unisa");
    }

    /**
     * @brief UTC10.7 Test Docente – Parte locale vuota.
     *
     * @par Test items
     * class Docente: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * "@unisa.it".
     * @par Oracle
     * campo `email`, motivo di formato.
     */
    @Test
    public void testCostruttoreEmailParteLocaleVuota() {
        verificaFormatoNonValido("@unisa.it");
    }

    /**
     * @brief UTC10.8 Test Docente – Spazio all'interno dell'indirizzo.
     *
     * @par Test items
     * class Docente: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * "mario rossi@unisa.it", "mario.rossi@unisa .it".
     * @par Oracle
     * campo `email`, motivo di formato.
     */
    @Test
    public void testCostruttoreEmailConSpazi() {
        verificaFormatoNonValido("mario rossi@unisa.it");
        verificaFormatoNonValido("mario.rossi@unisa .it");
    }

    /**
     * @brief UTC10.9 Test Docente – Punto all'inizio o alla fine del dominio, o punti
     *        consecutivi.
     *
     * @par Test items
     * class Docente: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * "m@.unisa.it", "m@unisa.it.", "m@unisa..it", "m@.".
     * @par Oracle
     * campo `email`, motivo di formato.
     */
    @Test
    public void testCostruttoreEmailPuntiNelDominioMalPosti() {
        verificaFormatoNonValido("m@.unisa.it");
        verificaFormatoNonValido("m@unisa.it.");
        verificaFormatoNonValido("m@unisa..it");
        verificaFormatoNonValido("m@.");
    }

    /**
     * @brief UTC10.10 Test Docente – Indirizzo più corto accettato (valore limite).
     *
     * @par Test items
     * class Docente: costruttore, getEmail
     * @par Input
     * "a@b.c".
     * @par Oracle
     * docente creato.
     */
    @Test
    public void testCostruttoreEmailMinima() throws DatiNonValidiException {
        assertEquals("a@b.c", new Docente("a@b.c", "Mario", "Rossi").getEmail());
    }

    /**
     * @brief UTC10.11 Test Docente – Dominio con più punti.
     *
     * @par Test items
     * class Docente: costruttore, getEmail
     * @par Input
     * "m.rossi@studenti.unisa.it".
     * @par Oracle
     * docente creato.
     */
    @Test
    public void testCostruttoreEmailDominioConPiuPunti() throws DatiNonValidiException {
        assertEquals("m.rossi@studenti.unisa.it",
                new Docente("m.rossi@studenti.unisa.it", "Mario", "Rossi").getEmail());
    }

    /**
     * @brief UTC10.12 Test Docente – Nome vuoto.
     *
     * @par Test items
     * class Docente: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * nome "".
     * @par Oracle
     * il solo campo `nome`.
     */
    @Test
    public void testCostruttoreNomeVuoto() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Docente("mario.rossi@unisa.it", "", "Rossi"));
        assertEquals(Arrays.asList("nome"), new ArrayList<>(e.getErrori().keySet()));
        assertEquals(OBBLIGATORIO, e.getErrori().get("nome"));
    }

    /**
     * @brief UTC10.13 Test Docente – Cognome vuoto.
     *
     * @par Test items
     * class Docente: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * cognome " ".
     * @par Oracle
     * il solo campo `cognome`.
     */
    @Test
    public void testCostruttoreCognomeVuoto() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Docente("mario.rossi@unisa.it", "Mario", "   "));
        assertEquals(Arrays.asList("cognome"), new ArrayList<>(e.getErrori().keySet()));
    }

    /**
     * @brief UTC10.14 Test Docente – Tutti i campi errati.
     *
     * @par Test items
     * class Docente: costruttore; class DatiNonValidiException: getErrori
     * @par Input
     * e-mail malformata, nome e cognome vuoti.
     * @par Oracle
     * campi `email` (motivo di formato), `nome`, `cognome` in quest'ordine.
     */
    @Test
    public void testCostruttoreTuttiICampiErrati() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
            () -> new Docente("mario.rossi", "", ""));
        assertEquals(Arrays.asList("email", "nome", "cognome"), new ArrayList<>(e.getErrori().keySet()));
        assertEquals(FORMATO_NON_VALIDO, e.getErrori().get("email"));
    }

    /**
     * @brief UTC10.15 Test Docente – Stessa e-mail con maiuscole e spazi diversi.
     *
     * @par Test items
     * class Docente: haEmail
     * @par Input
     * "mario.rossi@unisa.it", "Mario.Rossi@UNISA.it", " mario.rossi@unisa.it ".
     * @par Oracle
     * true.
     */
    @Test
    public void testHaEmailUguale() {
        assertTrue(docente.haEmail("mario.rossi@unisa.it"));
        assertTrue(docente.haEmail("Mario.Rossi@UNISA.it"));
        assertTrue(docente.haEmail(" mario.rossi@unisa.it "));
    }

    /**
     * @brief UTC10.16 Test Docente – E-mail diversa o solo parziale.
     *
     * @par Test items
     * class Docente: haEmail
     * @par Input
     * "mario.rossi@unisa.com", "mario.rossi".
     * @par Oracle
     * false.
     */
    @Test
    public void testHaEmailDiversa() {
        assertFalse(docente.haEmail("mario.rossi@unisa.com"));
        assertFalse(docente.haEmail("mario.rossi"));
    }

    /**
     * @brief UTC10.17 Test Docente – Copia dei dati da una candidata.
     *
     * @par Test items
     * class Docente: costruttore, aggiornaDa, getNome, getCognome, getEmail
     * @par Input
     * candidata "MARIO.ROSSI@unisa.it", Marco, Bianchi.
     * @par Oracle
     * nome e cognome copiati, e-mail invariata.
     */
    @Test
    public void testAggiornaDa() throws DatiNonValidiException {
        docente.aggiornaDa(new Docente("MARIO.ROSSI@unisa.it", "Marco", "Bianchi"));
        assertEquals("Marco", docente.getNome());
        assertEquals("Bianchi", docente.getCognome());
        assertEquals("mario.rossi@unisa.it", docente.getEmail());
    }

    /**
     * @brief UTC10.18 Test Docente – Cognomi diversi.
     *
     * @par Test items
     * class Docente: costruttore, compareTo
     * @par Input
     * Anna Bianchi e Mario Rossi.
     * @par Oracle
     * Bianchi precede Rossi.
     */
    @Test
    public void testCompareToCognomeDiverso() throws DatiNonValidiException {
        Docente bianchi = new Docente("anna.bianchi@unisa.it", "Zeno", "Bianchi");
        assertTrue(bianchi.compareTo(docente) < 0);
        assertTrue(docente.compareTo(bianchi) > 0);
    }

    /**
     * @brief UTC10.19 Test Docente – Il cognome è confrontato senza distinguere maiuscole e
     *        minuscole.
     *
     * @par Test items
     * class Docente: costruttore, compareTo
     * @par Input
     * Anna "rossi" e Mario "Rossi".
     * @par Oracle
     * decide il nome, Anna precede Mario.
     */
    @Test
    public void testCompareToCognomeMaiuscoleMinuscole() throws DatiNonValidiException {
        Docente anna = new Docente("anna.rossi@unisa.it", "Anna", "rossi");
        assertTrue(anna.compareTo(docente) < 0);
        assertTrue(docente.compareTo(anna) > 0);
    }

    /**
     * @brief UTC10.20 Test Docente – Stesso cognome, nomi diversi con maiuscole diverse.
     *
     * @par Test items
     * class Docente: costruttore, compareTo
     * @par Input
     * "luca" Rossi e Mario Rossi.
     * @par Oracle
     * luca precede Mario.
     */
    @Test
    public void testCompareToStessoCognomeNomeDiverso() throws DatiNonValidiException {
        Docente luca = new Docente("luca.rossi@unisa.it", "luca", "Rossi");
        assertTrue(luca.compareTo(docente) < 0);
        assertTrue(docente.compareTo(luca) > 0);
    }

    /**
     * @brief UTC10.21 Test Docente – Omonimi: decide l'e-mail.
     *
     * @par Test items
     * class Docente: costruttore, compareTo, equals
     * @par Input
     * Mario Rossi con "m.rossi@unisa.it" e con "mario.rossi@unisa.it".
     * @par Oracle
     * risultato diverso da zero, di segno opposto nei due versi.
     */
    @Test
    public void testCompareToOmonimi() throws DatiNonValidiException {
        Docente omonimo = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        assertTrue(omonimo.compareTo(docente) < 0);
        assertTrue(docente.compareTo(omonimo) > 0);
        assertFalse(omonimo.equals(docente));
    }

    /**
     * @brief UTC10.22 Test Docente – Stessa e-mail, nome e cognome con maiuscole diverse.
     *
     * @par Test items
     * class Docente: costruttore, compareTo, equals
     * @par Input
     * "MARIO.ROSSI@unisa.it", "mario", "ROSSI".
     * @par Oracle
     * zero, e i due docenti sono uguali.
     */
    @Test
    public void testCompareToStessoDocente() throws DatiNonValidiException {
        Docente stesso = new Docente("MARIO.ROSSI@unisa.it", "mario", "ROSSI");
        assertEquals(0, docente.compareTo(stesso));
        assertEquals(0, stesso.compareTo(docente));
        assertTrue(docente.equals(stesso));
        assertEquals(0, docente.compareTo(docente));
    }

    /**
     * @brief UTC10.23 Test Docente – Ordinamento di un elenco (FI2.7).
     *
     * @par Test items
     * class Docente: costruttore
     * @par Input
     * Verdi Luca, Rossi Mario, Bianchi Anna, Rossi Anna.
     * @par Oracle
     * Bianchi Anna, Rossi Anna, Rossi Mario, Verdi Luca.
     */
    @Test
    public void testCompareToOrdinamento() throws DatiNonValidiException {
        Docente verdi = new Docente("luca.verdi@unisa.it", "Luca", "Verdi");
        Docente bianchi = new Docente("anna.bianchi@unisa.it", "Anna", "Bianchi");
        Docente annaRossi = new Docente("anna.rossi@unisa.it", "Anna", "Rossi");
        List<Docente> elenco = new ArrayList<>(Arrays.asList(verdi, docente, bianchi, annaRossi));
        Collections.sort(elenco);
        assertEquals(Arrays.asList(bianchi, annaRossi, docente, verdi), elenco);
    }

    /**
     * @brief UTC10.24 Test Docente – Stessa e-mail con maiuscole diverse e altri dati diversi.
     *
     * @par Test items
     * class Docente: costruttore, equals, hashCode
     * @par Input
     * "Mario.Rossi@Unisa.IT", Luigi, Verdi.
     * @par Oracle
     * uguali, con lo stesso hashCode.
     */
    @Test
    public void testEqualsStessaEmail() throws DatiNonValidiException {
        Docente altro = new Docente("Mario.Rossi@Unisa.IT", "Luigi", "Verdi");
        assertTrue(docente.equals(altro));
        assertTrue(altro.equals(docente));
        assertEquals(docente.hashCode(), altro.hashCode());
        assertTrue(docente.equals(docente));
    }

    /**
     * @brief UTC10.25 Test Docente – E-mail diversa, stessi nome e cognome.
     *
     * @par Test items
     * class Docente: costruttore, equals
     * @par Input
     * "mario.rossi2@unisa.it", Mario, Rossi.
     * @par Oracle
     * false.
     */
    @Test
    public void testEqualsEmailDiversa() throws DatiNonValidiException {
        assertFalse(docente.equals(new Docente("mario.rossi2@unisa.it", "Mario", "Rossi")));
    }

    /**
     * @brief UTC10.26 Test Docente – Confronto con null e con un oggetto di un'altra classe.
     *
     * @par Test items
     * class Docente: equals
     * @par Input
     * null, la stringa dell'e-mail.
     * @par Oracle
     * false.
     */
    @Test
    public void testEqualsNullEAltraClasse() {
        assertFalse(docente.equals(null));
        assertFalse(docente.equals("mario.rossi@unisa.it"));
    }

    /**
     * @brief UTC10.27 Test Docente – Il codice hash non cambia con la modifica.
     *
     * @par Test items
     * class Docente: costruttore, hashCode, aggiornaDa
     * @par Input
     * aggiornaDa() con nuovo nome e cognome.
     * @par Oracle
     * stesso hashCode di prima.
     */
    @Test
    public void testHashCodeInvariatoDopoAggiornaDa() throws DatiNonValidiException {
        int prima = docente.hashCode();
        docente.aggiornaDa(new Docente("mario.rossi@unisa.it", "Marco", "Bianchi"));
        assertEquals(prima, docente.hashCode());
    }
}
