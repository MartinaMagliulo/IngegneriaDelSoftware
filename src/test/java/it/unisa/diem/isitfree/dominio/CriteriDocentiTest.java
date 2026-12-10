/**
 * @file CriteriDocentiTest.java
 * @brief Test di unità della classe CriteriDocenti.
 * @author Massimiliano Spadoni
 * @date 10 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica l'impostazione dei criteri di ricerca dei docenti e la loro
 *        combinazione in AND.
 *
 * Casi di test: UTC13.1–UTC13.7 (modello della lezione 18).
 */
public class CriteriDocentiTest {

    private CriteriDocenti criteri;
    private Docente docente;

    /**
     * @brief Prepara criteri vuoti e il docente Mario Rossi.
     *
     * @throws DatiNonValidiException mai: i dati sono validi.
     */
    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        criteri = new CriteriDocenti();
        docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
    }

    /**
     * @brief UTC13.1 Test CriteriDocenti – Criteri appena creati.
     *
     * @par Test items
     * class CriteriDocenti: getCognome, getNome, getEmail, soddisfa
     * @par Input
     * nessuno.
     * @par Oracle
     * getter null; ogni docente soddisfa i criteri.
     */
    @Test
    public void testCostruttoreNessunCriterio() {
        assertNull(criteri.getCognome());
        assertNull(criteri.getNome());
        assertNull(criteri.getEmail());
        assertTrue(criteri.soddisfa(docente));
    }

    /**
     * @brief UTC13.2 Test CriteriDocenti – Impostazione dei criteri.
     *
     * @par Test items
     * class CriteriDocenti: setCognome, setNome, setEmail, getCognome, getNome, getEmail
     * @par Input
     * cognome "ross", nome "mar", e-mail "mario.rossi@unisa.it".
     * @par Oracle
     * i getter restituiscono i testi impostati.
     */
    @Test
    public void testSetCriteri() {
        criteri.setCognome("ross");
        criteri.setNome("mar");
        criteri.setEmail("mario.rossi@unisa.it");
        assertEquals("ross", criteri.getCognome());
        assertEquals("mar", criteri.getNome());
        assertEquals("mario.rossi@unisa.it", criteri.getEmail());
    }

    /**
     * @brief UTC13.3 Test CriteriDocenti – Testi vuoti, di soli spazi o null.
     *
     * @par Test items
     * class CriteriDocenti: setCognome, setNome, setEmail, getCognome, getNome, getEmail,
     * soddisfa
     * @par Input
     * "", " ", null dopo valori che escludono il docente.
     * @par Oracle
     * criteri non impostati; il docente li soddisfa.
     */
    @Test
    public void testSetCriteriVuoti() {
        criteri.setCognome("Bianchi");
        criteri.setNome("Anna");
        criteri.setEmail("anna.bianchi@unisa.it");
        criteri.setCognome("");
        criteri.setNome("  ");
        criteri.setEmail(null);
        assertNull(criteri.getCognome());
        assertNull(criteri.getNome());
        assertNull(criteri.getEmail());
        assertTrue(criteri.soddisfa(docente));
    }

    /**
     * @brief UTC13.4 Test CriteriDocenti – Cognome: corrispondenza parziale (FI2.8).
     *
     * @par Test items
     * class CriteriDocenti: setCognome, soddisfa
     * @par Input
     * "OSS", poi "Bianchi".
     * @par Oracle
     * true, poi false.
     */
    @Test
    public void testSoddisfaCognome() {
        criteri.setCognome("OSS");
        assertTrue(criteri.soddisfa(docente));
        criteri.setCognome("Bianchi");
        assertFalse(criteri.soddisfa(docente));
    }

    /**
     * @brief UTC13.5 Test CriteriDocenti – Nome: corrispondenza parziale (FI2.10).
     *
     * @par Test items
     * class CriteriDocenti: setNome, soddisfa
     * @par Input
     * " ar ", poi "Luigi".
     * @par Oracle
     * true, poi false.
     */
    @Test
    public void testSoddisfaNome() {
        criteri.setNome(" ar ");
        assertTrue(criteri.soddisfa(docente));
        criteri.setNome("Luigi");
        assertFalse(criteri.soddisfa(docente));
    }

    /**
     * @brief UTC13.6 Test CriteriDocenti – E-mail: corrispondenza esatta senza maiuscole
     *        (FI2.9).
     *
     * @par Test items
     * class CriteriDocenti: setEmail, soddisfa
     * @par Input
     * "MARIO.ROSSI@UNISA.IT", poi "mario.rossi" (solo parziale).
     * @par Oracle
     * true, poi false.
     */
    @Test
    public void testSoddisfaEmail() {
        criteri.setEmail("MARIO.ROSSI@UNISA.IT");
        assertTrue(criteri.soddisfa(docente));
        criteri.setEmail("mario.rossi");
        assertFalse(criteri.soddisfa(docente));
    }

    /**
     * @brief UTC13.7 Test CriteriDocenti – Criteri combinati (FI2.12).
     *
     * @par Test items
     * class CriteriDocenti: setCognome, setNome, soddisfa, setEmail
     * @par Input
     * cognome e nome soddisfatti; poi e-mail non soddisfatta.
     * @par Oracle
     * true, poi false.
     */
    @Test
    public void testSoddisfaTuttiICriteri() {
        criteri.setCognome("rossi");
        criteri.setNome("mario");
        assertTrue(criteri.soddisfa(docente));
        criteri.setEmail("luigi.rossi@unisa.it");
        assertFalse(criteri.soddisfa(docente));
    }
}
