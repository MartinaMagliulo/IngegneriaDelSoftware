/**
 * @file InvioNonRiuscitoExceptionTest.java
 * @brief Test di unità dell'eccezione InvioNonRiuscitoException.
 * @author Daniele Iannone
 * @date 11 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.notifiche;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica messaggio, causa e natura controllata dell'eccezione.
 *
 * Casi di test: UTC24.1–UTC24.3 (modello della lezione 18).
 */
public class InvioNonRiuscitoExceptionTest {

    private String descrizione;
    private Exception causa;

    /**
     * @brief Prepara una descrizione e una causa di esempio.
     */
    @BeforeEach
    public void setUp() {
        descrizione = "Invio dell'e-mail a mario.rossi@unisa.it non riuscito";
        causa = new Exception("Server non raggiungibile");
    }

    /**
     * @brief UTC24.1 Test InvioNonRiuscitoException – Costruttore con il solo messaggio.
     *
     * @par Test items
     * class InvioNonRiuscitoException: costruttore, getMessage, getCause
     * @par Input
     * descrizione.
     * @par Oracle
     * getMessage() = descrizione, getCause() null.
     */
    @Test
    public void testCostruttoreMessaggio() {
        InvioNonRiuscitoException e = new InvioNonRiuscitoException(descrizione);
        assertEquals(descrizione, e.getMessage());
        assertNull(e.getCause());
    }

    /**
     * @brief UTC24.2 Test InvioNonRiuscitoException – Costruttore con messaggio e causa.
     *
     * @par Test items
     * class InvioNonRiuscitoException: costruttore, getMessage, getCause
     * @par Input
     * descrizione e causa.
     * @par Oracle
     * getMessage() = descrizione, getCause() = causa.
     */
    @Test
    public void testCostruttoreConCausa() {
        InvioNonRiuscitoException e = new InvioNonRiuscitoException(descrizione, causa);
        assertEquals(descrizione, e.getMessage());
        assertSame(causa, e.getCause());
    }

    /**
     * @brief UTC24.3 Test InvioNonRiuscitoException – È un'eccezione controllata.
     *
     * @par Test items
     * class InvioNonRiuscitoException
     * @par Input
     * la classe.
     * @par Oracle
     * sottoclasse di Exception ma non di RuntimeException.
     */
    @Test
    public void testEccezioneControllata() {
        assertTrue(Exception.class.isAssignableFrom(InvioNonRiuscitoException.class));
        assertFalse(RuntimeException.class.isAssignableFrom(InvioNonRiuscitoException.class));
    }
}
