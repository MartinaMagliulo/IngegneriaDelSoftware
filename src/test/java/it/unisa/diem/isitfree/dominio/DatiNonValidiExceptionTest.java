/**
 * @file DatiNonValidiExceptionTest.java
 * @brief Test di unità dell'eccezione DatiNonValidiException.
 * @author Massimiliano Spadoni
 * @date 10 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica che l'eccezione riporti i campi errati con il loro motivo,
 *        nell'ordine dato e senza dipendere dalla mappa ricevuta.
 *
 * Casi di test: UTC5.1–UTC5.5 (modello della lezione 18).
 */
public class DatiNonValidiExceptionTest {

    private Map<String, String> errori;

    /**
     * @brief Prepara una mappa con tre campi errati.
     */
    @BeforeEach
    public void setUp() {
        errori = new LinkedHashMap<>();
        errori.put("codice", "campo obbligatorio");
        errori.put("nome", "campo obbligatorio");
        errori.put("capienza", "inserire un numero intero maggiore di zero");
    }

    /**
     * @brief UTC5.1 Test DatiNonValidiException – Costruttore con un solo campo.
     *
     * @par Test items
     * class DatiNonValidiException: costruttore, getErrori, getMessage
     * @par Input
     * "capienza", "inserire un numero intero maggiore di zero".
     * @par Oracle
     * una sola voce campo -> motivo; messaggio "campo: motivo".
     */
    @Test
    public void testCostruttoreUnCampo() {
        DatiNonValidiException e = new DatiNonValidiException("capienza",
                "inserire un numero intero maggiore di zero");
        assertEquals(1, e.getErrori().size());
        assertEquals("inserire un numero intero maggiore di zero", e.getErrori().get("capienza"));
        assertEquals("capienza: inserire un numero intero maggiore di zero", e.getMessage());
    }

    /**
     * @brief UTC5.2 Test DatiNonValidiException – Costruttore con più campi.
     *
     * @par Test items
     * class DatiNonValidiException: costruttore, getErrori
     * @par Input
     * mappa codice, nome, capienza.
     * @par Oracle
     * stesse voci, nello stesso ordine.
     */
    @Test
    public void testCostruttoreMappa() {
        DatiNonValidiException e = new DatiNonValidiException(errori);
        assertEquals(errori, e.getErrori());
        assertEquals(Arrays.asList("codice", "nome", "capienza"),
                new ArrayList<>(e.getErrori().keySet()));
    }

    /**
     * @brief UTC5.3 Test DatiNonValidiException – Copia difensiva della mappa ricevuta.
     *
     * @par Test items
     * class DatiNonValidiException: costruttore, getErrori
     * @par Input
     * la mappa è modificata dopo la costruzione.
     * @par Oracle
     * l'eccezione conserva le tre voci originali.
     */
    @Test
    public void testCostruttoreMappaCopiaDifensiva() {
        DatiNonValidiException e = new DatiNonValidiException(errori);
        errori.put("edificio", "campo obbligatorio");
        errori.remove("codice");
        assertEquals(Arrays.asList("codice", "nome", "capienza"),
                new ArrayList<>(e.getErrori().keySet()));
    }

    /**
     * @brief UTC5.4 Test DatiNonValidiException – La mappa restituita non è modificabile.
     *
     * @par Test items
     * class DatiNonValidiException: costruttore, getErrori
     * @par Input
     * put e clear sulla mappa di getErrori().
     * @par Oracle
     * UnsupportedOperationException.
     */
    @Test
    public void testGetErroriNonModificabile() {
        DatiNonValidiException e = new DatiNonValidiException(errori);
        Map<String, String> restituita = e.getErrori();
        assertThrows(UnsupportedOperationException.class,
            () -> restituita.put("edificio", "campo obbligatorio"));
        assertThrows(UnsupportedOperationException.class, () -> restituita.clear());
        DatiNonValidiException singola = new DatiNonValidiException("email", "campo obbligatorio");
        assertThrows(UnsupportedOperationException.class,
            () -> singola.getErrori().remove("email"));
    }

    /**
     * @brief UTC5.5 Test DatiNonValidiException – È un'eccezione controllata.
     *
     * @par Test items
     * class DatiNonValidiException
     * @par Input
     * la classe.
     * @par Oracle
     * sottoclasse di Exception ma non di RuntimeException.
     */
    @Test
    public void testEccezioneControllata() {
        assertTrue(Exception.class.isAssignableFrom(DatiNonValidiException.class));
        assertFalse(RuntimeException.class.isAssignableFrom(DatiNonValidiException.class));
    }
}
