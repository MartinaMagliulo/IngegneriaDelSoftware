/**
 * @file MessaggioTest.java
 * @brief Test di unità della classe Messaggio.
 * @author Daniele Iannone
 * @date 11 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.notifiche;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica la costruzione del messaggio e il rifiuto dei messaggi incompleti.
 *
 * Casi di test: UTC22.1–UTC22.5 (modello della lezione 18).
 */
public class MessaggioTest {

    private String destinatario;
    private String oggetto;
    private String corpo;

    /**
     * @brief Prepara destinatario, oggetto e corpo validi (con lettere accentate).
     */
    @BeforeEach
    public void setUp() {
        destinatario = "mario.rossi@unisa.it";
        oggetto = "Conferma prenotazione – E2-001 – 14/12/2026";
        corpo = "Gentile prof. Mario Rossi,\n\nla prenotazione è registrata.";
    }

    /**
     * @brief UTC22.1 Test Messaggio – Costruttore con dati validi.
     *
     * @par Test items
     * class Messaggio: costruttore, getDestinatario, getOggetto, getCorpo
     * @par Input
     * destinatario, oggetto e corpo validi.
     * @par Oracle
     * i getter restituiscono i tre valori.
     */
    @Test
    public void testCostruttore() {
        Messaggio messaggio = new Messaggio(destinatario, oggetto, corpo);
        assertEquals(destinatario, messaggio.getDestinatario());
        assertEquals(oggetto, messaggio.getOggetto());
        assertEquals(corpo, messaggio.getCorpo());
    }

    /**
     * @brief UTC22.2 Test Messaggio – Corpo vuoto (valore limite ammesso).
     *
     * @par Test items
     * class Messaggio: costruttore, getCorpo
     * @par Input
     * corpo "".
     * @par Oracle
     * messaggio creato, getCorpo() vuoto.
     */
    @Test
    public void testCostruttoreCorpoVuoto() {
        Messaggio messaggio = new Messaggio(destinatario, oggetto, "");
        assertEquals("", messaggio.getCorpo());
    }

    /**
     * @brief UTC22.3 Test Messaggio – Destinatario vuoto o fatto di spazi.
     *
     * @par Test items
     * class Messaggio: costruttore
     * @par Input
     * destinatario "" e " ".
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testCostruttoreDestinatarioVuoto() {
        assertThrows(IllegalArgumentException.class, () -> new Messaggio("", oggetto, corpo));
        assertThrows(IllegalArgumentException.class, () -> new Messaggio("  ", oggetto, corpo));
    }

    /**
     * @brief UTC22.4 Test Messaggio – Oggetto vuoto.
     *
     * @par Test items
     * class Messaggio: costruttore
     * @par Input
     * oggetto "".
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testCostruttoreOggettoVuoto() {
        assertThrows(IllegalArgumentException.class, () -> new Messaggio(destinatario, "", corpo));
    }

    /**
     * @brief UTC22.5 Test Messaggio – Valori mancanti, rifiutati come dichiarato dal contratto.
     *
     * @par Test items
     * class Messaggio: costruttore
     * @par Input
     * destinatario, oggetto o corpo null.
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testCostruttoreValoriMancanti() {
        assertThrows(IllegalArgumentException.class, () -> new Messaggio(null, oggetto, corpo));
        assertThrows(IllegalArgumentException.class,
                () -> new Messaggio(destinatario, null, corpo));
        assertThrows(IllegalArgumentException.class,
                () -> new Messaggio(destinatario, oggetto, null));
    }
}
