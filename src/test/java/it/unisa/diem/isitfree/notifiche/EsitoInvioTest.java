/**
 * @file EsitoInvioTest.java
 * @brief Test di unità della classe EsitoInvio.
 * @author Daniele Iannone
 * @date 11 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.notifiche;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica la registrazione degli indirizzi raggiunti e non raggiunti e il calcolo di completo().
 *
 * Casi di test: UTC23.1–UTC23.8 (modello della lezione 18).
 */
public class EsitoInvioTest {

    private static final String ROSSI = "mario.rossi@unisa.it";
    private static final String BIANCHI = "anna.bianchi@unisa.it";

    private EsitoInvio esito;

    /**
     * @brief Crea un esito vuoto.
     */
    @BeforeEach
    public void setUp() {
        esito = new EsitoInvio();
    }

    /**
     * @brief UTC23.1 Test EsitoInvio – Esito appena creato (nessuna e-mail dovuta, FI6.7).
     *
     * @par Test items
     * class EsitoInvio: getRaggiunti, getNonRaggiunti, completo
     * @par Input
     * nessuno.
     * @par Oracle
     * liste vuote, completo() vero.
     */
    @Test
    public void testCostruttoreEsitoVuoto() {
        assertTrue(esito.getRaggiunti().isEmpty());
        assertTrue(esito.getNonRaggiunti().isEmpty());
        assertTrue(esito.completo());
    }

    /**
     * @brief UTC23.2 Test EsitoInvio – Un indirizzo raggiunto (FI6.14).
     *
     * @par Test items
     * class EsitoInvio: registraInviato, getRaggiunti, getNonRaggiunti, completo
     * @par Input
     * registraInviato(ROSSI).
     * @par Oracle
     * raggiunti = [ROSSI], completo() vero.
     */
    @Test
    public void testRegistraInviato() {
        esito.registraInviato(ROSSI);
        assertEquals(Collections.singletonList(ROSSI), esito.getRaggiunti());
        assertTrue(esito.getNonRaggiunti().isEmpty());
        assertTrue(esito.completo());
    }

    /**
     * @brief UTC23.3 Test EsitoInvio – Un indirizzo non raggiunto (FI6.13).
     *
     * @par Test items
     * class EsitoInvio: registraNonRaggiunto, getNonRaggiunti, getRaggiunti, completo
     * @par Input
     * registraNonRaggiunto(ROSSI).
     * @par Oracle
     * nonRaggiunti = [ROSSI], completo() falso.
     */
    @Test
    public void testRegistraNonRaggiunto() {
        esito.registraNonRaggiunto(ROSSI);
        assertEquals(Collections.singletonList(ROSSI), esito.getNonRaggiunti());
        assertTrue(esito.getRaggiunti().isEmpty());
        assertFalse(esito.completo());
    }

    /**
     * @brief UTC23.4 Test EsitoInvio – Esito misto e ordine di registrazione.
     *
     * @par Test items
     * class EsitoInvio: registraInviato, registraNonRaggiunto, getRaggiunti, getNonRaggiunti,
     * completo
     * @par Input
     * inviato BIANCHI, poi ROSSI; non raggiunto "luca.verdi@unisa.it".
     * @par Oracle
     * raggiunti = [BIANCHI, ROSSI], completo() falso.
     */
    @Test
    public void testRegistraOrdineDiRegistrazione() {
        esito.registraInviato(BIANCHI);
        esito.registraNonRaggiunto("luca.verdi@unisa.it");
        esito.registraInviato(ROSSI);
        assertEquals(Arrays.asList(BIANCHI, ROSSI), esito.getRaggiunti());
        assertEquals(Collections.singletonList("luca.verdi@unisa.it"), esito.getNonRaggiunti());
        assertFalse(esito.completo());
    }

    /**
     * @brief UTC23.5 Test EsitoInvio – Indirizzo già registrato nella stessa lista o
     *        nell'altra.
     *
     * @par Test items
     * class EsitoInvio: registraInviato, registraNonRaggiunto, getRaggiunti, getNonRaggiunti
     * @par Input
     * ROSSI inviato, poi di nuovo inviato e non raggiunto.
     * @par Oracle
     * IllegalArgumentException; l'esito resta con il solo ROSSI raggiunto.
     */
    @Test
    public void testRegistraIndirizzoGiaRegistrato() {
        esito.registraInviato(ROSSI);
        assertThrows(IllegalArgumentException.class, () -> esito.registraInviato(ROSSI));
        assertThrows(IllegalArgumentException.class, () -> esito.registraNonRaggiunto(ROSSI));
        assertEquals(Collections.singletonList(ROSSI), esito.getRaggiunti());
        assertTrue(esito.getNonRaggiunti().isEmpty());
    }

    /**
     * @brief UTC23.6 Test EsitoInvio – Stesso indirizzo con maiuscole diverse (FI2.2).
     *
     * @par Test items
     * class EsitoInvio: registraNonRaggiunto, registraInviato
     * @par Input
     * "Mario.Rossi@UNISA.it" dopo ROSSI.
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testRegistraIndirizzoMaiuscoleDiverse() {
        esito.registraNonRaggiunto(ROSSI);
        assertThrows(IllegalArgumentException.class,
                () -> esito.registraInviato("Mario.Rossi@UNISA.it"));
    }

    /**
     * @brief UTC23.7 Test EsitoInvio – Indirizzo mancante.
     *
     * @par Test items
     * class EsitoInvio: registraInviato, registraNonRaggiunto
     * @par Input
     * null.
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testRegistraIndirizzoMancante() {
        assertThrows(IllegalArgumentException.class, () -> esito.registraInviato(null));
        assertThrows(IllegalArgumentException.class, () -> esito.registraNonRaggiunto(null));
    }

    /**
     * @brief UTC23.8 Test EsitoInvio – Le liste restituite non sono modificabili.
     *
     * @par Test items
     * class EsitoInvio: registraInviato, getRaggiunti, getNonRaggiunti
     * @par Input
     * add() sulle due liste.
     * @par Oracle
     * UnsupportedOperationException.
     */
    @Test
    public void testGetListeNonModificabili() {
        esito.registraInviato(ROSSI);
        assertThrows(UnsupportedOperationException.class, () -> esito.getRaggiunti().add(BIANCHI));
        assertThrows(UnsupportedOperationException.class,
                () -> esito.getNonRaggiunti().add(BIANCHI));
    }
}
