/**
 * @file CampiAulaTest.java
 * @brief Test di unità della classe CampiAula.
 * @author Martina Magliulo
 * @date 13 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Edificio;
import it.unisa.diem.isitfree.gui.InserimentoRapido.Riscrittura;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica le regole senza JavaFX dei campi del modulo dell'aula: maschera del codice (IU2.7), iniziale del nome (IU2.8) e voci degli elenchi (IU2.5, IU2.6).
 *
 * Ogni modifica è descritta come la descrive un TextFormatter: testo prima
 * della modifica, tratto sostituito, testo inserito e cursore prima della
 * modifica.
 *
 * Casi di test: UTC38.1–UTC38.11.
 */
public class CampiAulaTest {

    /**
     * @brief Verifica testo e cursore di una riscrittura.
     *
     * @param[in] testo Testo atteso.
     * @param[in] cursore Posizione attesa del cursore.
     * @param[in] esito Riscrittura da controllare, non `null`.
     */
    private static void assertRiscrittura(String testo, int cursore, Riscrittura esito) {
        assertNotNull(esito);
        assertEquals(testo, esito.testo);
        assertEquals(cursore, esito.cursore);
    }

    /**
     * @brief Simula un carattere digitato in fondo al campo.
     *
     * @param[in] prima Testo del campo.
     * @param[in] carattere Carattere digitato.
     * @return La riscrittura del campo.
     */
    private static Riscrittura digita(String prima, String carattere) {
        return CampiAula.riscriviCodice(prima, prima.length(), prima.length(), carattere, prima.length());
    }

    /**
     * @brief UTC38.1 Test CampiAula – Codice digitato un carattere alla volta (IU2.7).
     *
     * @par Test items
     * class CampiAula: riscriviCodice
     * @par Input
     * "e", "1", "1", "0", "3" digitati in fondo al campo.
     * @par Oracle
     * "E", "E1-" (il trattino compare da solo), "E1-1", "E1-10", "E1-103", con il cursore
     * sempre in fondo.
     */
    @Test
    public void testCodiceDigitato() {
        assertRiscrittura("E", 1, digita("", "e"));
        assertRiscrittura("E1-", 3, digita("E", "1"));
        assertRiscrittura("E1-1", 4, digita("E1-", "1"));
        assertRiscrittura("E1-10", 5, digita("E1-1", "0"));
        assertRiscrittura("E1-103", 6, digita("E1-10", "3"));
    }

    /**
     * @brief UTC38.2 Test CampiAula – Carattere fuori posto rifiutato (IU2.7).
     *
     * @par Test items
     * class CampiAula: riscriviCodice
     * @par Input
     * "1" su campo vuoto; "x" dopo "E"; "a" dopo "E1-"; "à" su campo vuoto.
     * @par Oracle
     * null: la modifica è rifiutata.
     */
    @Test
    public void testCarattereFuoriPosto() {
        assertNull(digita("", "1"));
        assertNull(digita("E", "x"));
        assertNull(digita("E1-", "a"));
        assertRiscrittura("", 0, digita("", "à"));
    }

    /**
     * @brief UTC38.3 Test CampiAula – Codice incollato (IU2.7).
     *
     * @par Test items
     * class CampiAula: riscriviCodice
     * @par Input
     * "e1103", "E1-103" e "e1 - 103" incollati su campo vuoto; "E1-1034" incollato al posto di
     * tutto il testo "E2".
     * @par Oracle
     * sempre "E1-103" con il cursore in fondo: i caratteri in più sono scartati.
     */
    @Test
    public void testCodiceIncollato() {
        assertRiscrittura("E1-103", 6, CampiAula.riscriviCodice("", 0, 0, "e1103", 0));
        assertRiscrittura("E1-103", 6, CampiAula.riscriviCodice("", 0, 0, "E1-103", 0));
        assertRiscrittura("E1-103", 6, CampiAula.riscriviCodice("", 0, 0, "e1 - 103", 0));
        assertRiscrittura("E1-103", 6, CampiAula.riscriviCodice("E2-", 0, 3, "E1-1034", 3));
    }

    /**
     * @brief UTC38.4 Test CampiAula – Trattino digitato dall'Operatore.
     *
     * @par Test items
     * class CampiAula: riscriviCodice
     * @par Input
     * "-" in fondo a "E1-"; "-" con il cursore davanti al trattino di "E1-103"; "-" dopo "E".
     * @par Oracle
     * testo invariato; davanti al trattino il cursore lo scavalca.
     */
    @Test
    public void testTrattinoDigitato() {
        assertRiscrittura("E1-", 3, digita("E1-", "-"));
        assertRiscrittura("E1-103", 3, CampiAula.riscriviCodice("E1-103", 2, 2, "-", 2));
        assertRiscrittura("E", 1, digita("E", "-"));
    }

    /**
     * @brief UTC38.5 Test CampiAula – Backspace e Canc sul trattino.
     *
     * @par Test items
     * class CampiAula: riscriviCodice
     * @par Input
     * Backspace in fondo a "E1-"; Canc con il cursore davanti al trattino di "E1-103";
     * Backspace sull'ultima cifra di "E1-103".
     * @par Oracle
     * "E" (si cancella anche la cifra), "E1-03", "E1-10".
     */
    @Test
    public void testCancellazioneTrattino() {
        assertRiscrittura("E", 1, CampiAula.riscriviCodice("E1-", 2, 3, "", 3));
        assertRiscrittura("E1-03", 3, CampiAula.riscriviCodice("E1-103", 2, 3, "", 2));
        assertRiscrittura("E1-10", 5, CampiAula.riscriviCodice("E1-103", 5, 6, "", 6));
    }

    /**
     * @brief UTC38.6 Test CampiAula – Cancellazione che lascia un carattere fuori posto.
     *
     * @par Test items
     * class CampiAula: riscriviCodice
     * @par Input
     * Backspace sulla lettera di "E1-103"; poi "F" digitato all'inizio.
     * @par Oracle
     * "1-103" com'è, con il cursore all'inizio; poi "F1-103".
     */
    @Test
    public void testCancellazioneLettera() {
        assertRiscrittura("1-103", 0, CampiAula.riscriviCodice("E1-103", 0, 1, "", 1));
        assertRiscrittura("F1-103", 1, CampiAula.riscriviCodice("1-103", 0, 0, "F", 0));
    }

    /**
     * @brief UTC38.7 Test CampiAula – Scrittura in mezzo al codice.
     *
     * @par Test items
     * class CampiAula: riscriviCodice
     * @par Input
     * "2" inserito dopo la lettera di "E1-103" (codice pieno); "2" al posto della cifra
     * selezionata in "E1-103".
     * @par Oracle
     * il primo rifiutato (null); il secondo "E2-103" con il cursore dopo il trattino.
     */
    @Test
    public void testScritturaInMezzo() {
        assertNull(CampiAula.riscriviCodice("E1-103", 1, 1, "2", 1));
        assertRiscrittura("E2-103", 3, CampiAula.riscriviCodice("E1-103", 1, 2, "2", 2));
    }

    /**
     * @brief UTC38.8 Test CampiAula – Regole di base del codice.
     *
     * @par Test items
     * class CampiAula: componiCodice, caratteriCodice, caratteriAlPosto
     * @par Input
     * sequenze di caratteri significativi; testi con trattini, spazi e lettere accentate.
     * @par Oracle
     * il trattino compare dopo due caratteri; restano solo lettere maiuscole e cifre; sono al
     * posto solo le sequenze lettera, cifre (al più cinque caratteri).
     */
    @Test
    public void testRegoleCodice() {
        assertEquals("E", CampiAula.componiCodice("E"));
        assertEquals("E1-", CampiAula.componiCodice("E1"));
        assertEquals("E1-10", CampiAula.componiCodice("E110"));
        assertEquals("E113", CampiAula.caratteriCodice(" e1-1à3 "));
        assertTrue(CampiAula.caratteriAlPosto(""));
        assertTrue(CampiAula.caratteriAlPosto("E"));
        assertTrue(CampiAula.caratteriAlPosto("E1103"));
        assertFalse(CampiAula.caratteriAlPosto("E11034"));
        assertFalse(CampiAula.caratteriAlPosto("11"));
        assertFalse(CampiAula.caratteriAlPosto("EE"));
    }

    /**
     * @brief UTC38.9 Test CampiAula – Un codice completo della maschera è nel formato del dominio (FI1.20).
     *
     * @par Test items
     * class CampiAula: riscriviCodice; class Aula: codiceNelFormato
     * @par Input
     * "z9999" incollato; "E1-10" incompleto.
     * @par Oracle
     * "Z9-999" è nel formato; "E1-10" no.
     */
    @Test
    public void testCoerenzaConDominio() {
        Riscrittura completo = CampiAula.riscriviCodice("", 0, 0, "z9999", 0);
        assertEquals("Z9-999", completo.testo);
        assertTrue(Aula.codiceNelFormato(completo.testo));
        assertFalse(Aula.codiceNelFormato("E1-10"));
    }

    /**
     * @brief UTC38.10 Test CampiAula – Iniziale maiuscola del nome (IU2.8).
     *
     * @par Test items
     * class CampiAula: conIniziale
     * @par Input
     * "aula magna", "  aula", "èlite", "3B", "Aula", "", null.
     * @par Oracle
     * "Aula magna", "  Aula", "Èlite"; gli altri invariati.
     */
    @Test
    public void testConIniziale() {
        assertEquals("Aula magna", CampiAula.conIniziale("aula magna"));
        assertEquals("  Aula", CampiAula.conIniziale("  aula"));
        assertEquals("Èlite", CampiAula.conIniziale("èlite"));
        assertEquals("3B", CampiAula.conIniziale("3B"));
        assertEquals("Aula", CampiAula.conIniziale("Aula"));
        assertEquals("", CampiAula.conIniziale(""));
        assertNull(CampiAula.conIniziale(null));
    }

    /**
     * @brief UTC38.11 Test CampiAula – Voci degli elenchi di edifici e piani (IU2.5, IU2.6).
     *
     * @par Test items
     * class CampiAula: descriviEdificio, descriviPiano; class Edificio: costruttore
     * @par Input
     * edifici E1 (4 piani) e B1 (1 piano); piani -1, 0 e 2.
     * @par Oracle
     * "E1 · 4 piani", "B1 · 1 piano", "-1 (interrato)", "0 (piano terra)", "2".
     */
    @Test
    public void testVociElenchi() {
        assertEquals("E1 · 4 piani", CampiAula.descriviEdificio(new Edificio("E1", 4, -1)));
        assertEquals("B1 · 1 piano", CampiAula.descriviEdificio(new Edificio("B1", 1, 0)));
        assertEquals("-1 (interrato)", CampiAula.descriviPiano(-1));
        assertEquals("0 (piano terra)", CampiAula.descriviPiano(0));
        assertEquals("2", CampiAula.descriviPiano(2));
    }
}
