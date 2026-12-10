/**
 * @file PersistenzaExceptionTest.java
 * @brief Test di unità dell'eccezione PersistenzaException.
 * @author Federica Salerno
 * @date 10 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.persistenza;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @brief Verifica i due costruttori dell'eccezione e il suo tipo.
 *
 * Casi di test: UTC17.1–UTC17.3 (modello della lezione 18).
 */
public class PersistenzaExceptionTest {

    private String messaggio;
    private SQLException causa;

    /**
     * @brief Prepara il messaggio e l'errore originale usati dai test.
     */
    @BeforeEach
    public void setUp() {
        messaggio = "Impossibile collegarsi al database.";
        causa = new SQLException("Connection refused", "08001");
    }

    /**
     * @brief UTC17.1 Test PersistenzaException – Costruttore con il solo messaggio.
     *
     * @par Test items
     * class PersistenzaException: costruttore, getMessage, getCause
     * @par Input
     * messaggio.
     * @par Oracle
     * getMessage() restituisce il messaggio e getCause() è `null`.
     */
    @Test
    public void testCostruttoreMessaggio() {
        PersistenzaException eccezione = new PersistenzaException(messaggio);

        assertEquals(messaggio, eccezione.getMessage());
        assertNull(eccezione.getCause());
    }

    /**
     * @brief UTC17.2 Test PersistenzaException – Costruttore con messaggio e causa.
     *
     * @par Test items
     * class PersistenzaException: costruttore, getMessage, getCause
     * @par Input
     * messaggio e una SQLException.
     * @par Oracle
     * getMessage() restituisce il messaggio e getCause() è proprio la SQLException ricevuta.
     */
    @Test
    public void testCostruttoreMessaggioCausa() {
        PersistenzaException eccezione = new PersistenzaException(messaggio, causa);

        assertEquals(messaggio, eccezione.getMessage());
        assertSame(causa, eccezione.getCause());
    }

    /**
     * @brief UTC17.3 Test PersistenzaException – È un'eccezione controllata.
     *
     * @par Test items
     * class PersistenzaException: costruttore
     * @par Input
     * un'istanza dell'eccezione.
     * @par Oracle
     * è una Exception ma non una RuntimeException.
     */
    @Test
    public void testEccezioneControllata() {
        Exception eccezione = new PersistenzaException(messaggio);

        assertFalse(eccezione instanceof RuntimeException);
    }
}
