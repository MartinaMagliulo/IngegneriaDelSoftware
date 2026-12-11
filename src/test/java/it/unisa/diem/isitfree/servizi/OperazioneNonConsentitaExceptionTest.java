/**
 * @file OperazioneNonConsentitaExceptionTest.java
 * @brief Test di unità dell'eccezione OperazioneNonConsentitaException.
 * @author Daniele Iannone
 * @date 11 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.servizi;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica il messaggio e la natura controllata dell'eccezione.
 *
 * Casi di test: UTC30.1–UTC30.2 (modello della lezione 18).
 */
public class OperazioneNonConsentitaExceptionTest {

    private String motivo;

    /**
     * @brief Prepara un motivo di esempio.
     */
    @BeforeEach
    public void setUp() {
        motivo = "La prenotazione è già iniziata o trascorsa: si può solo cancellare.";
    }

    /**
     * @brief UTC30.1 Test OperazioneNonConsentitaException – Costruttore con il motivo.
     *
     * @par Test items
     * class OperazioneNonConsentitaException: costruttore, getMessage, getCause
     * @par Input
     * motivo.
     * @par Oracle
     * getMessage() = motivo, nessuna causa.
     */
    @Test
    public void testCostruttore() {
        OperazioneNonConsentitaException e = new OperazioneNonConsentitaException(motivo);
        assertEquals(motivo, e.getMessage());
        assertNull(e.getCause());
    }

    /**
     * @brief UTC30.2 Test OperazioneNonConsentitaException – È un'eccezione controllata.
     *
     * @par Test items
     * class OperazioneNonConsentitaException
     * @par Input
     * la classe.
     * @par Oracle
     * sottoclasse di Exception ma non di RuntimeException.
     */
    @Test
    public void testEccezioneControllata() {
        assertTrue(Exception.class.isAssignableFrom(OperazioneNonConsentitaException.class));
        assertFalse(RuntimeException.class.isAssignableFrom(OperazioneNonConsentitaException.class));
    }
}
