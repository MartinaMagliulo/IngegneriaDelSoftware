/**
 * @file ConflittoExceptionTest.java
 * @brief Test di unità dell'eccezione ConflittoException.
 * @author Daniele Iannone
 * @date 11 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.servizi;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.supporto.DatiDiProva;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica che l'eccezione conservi una copia non modificabile dei conflitti, nell'ordine ricevuto.
 *
 * Casi di test: UTC29.1–UTC29.5 (modello della lezione 18).
 */
public class ConflittoExceptionTest {

    private Prenotazione prima;
    private Prenotazione seconda;
    private List<Prenotazione> conflitti;

    /**
     * @brief Prepara due prenotazioni in conflitto, passate in ordine inverso di data.
     */
    @BeforeEach
    public void setUp() {
        Aula magna = DatiDiProva.aulaMagna();
        prima = DatiDiProva.prenotazione(magna, DatiDiProva.rossi(),
                DatiDiProva.futuro(5, "09:00", "11:00"));
        seconda = DatiDiProva.prenotazione(magna, DatiDiProva.bianchi(),
                DatiDiProva.futuro(12, "09:00", "11:00"));
        conflitti = new ArrayList<>(Arrays.asList(seconda, prima));
    }

    /**
     * @brief UTC29.1 Test ConflittoException – Conflitti conservati nell'ordine ricevuto.
     *
     * @par Test items
     * class ConflittoException: costruttore, getConflitti
     * @par Input
     * [seconda, prima].
     * @par Oracle
     * getConflitti() = [seconda, prima].
     */
    @Test
    public void testGetConflitti() {
        ConflittoException e = new ConflittoException(conflitti);
        assertEquals(Arrays.asList(seconda, prima), e.getConflitti());
    }

    /**
     * @brief UTC29.2 Test ConflittoException – Modifiche successive alla lista passata non
     *        hanno effetto.
     *
     * @par Test items
     * class ConflittoException: costruttore, getConflitti
     * @par Input
     * lista svuotata dopo la costruzione.
     * @par Oracle
     * getConflitti() ha ancora due elementi.
     */
    @Test
    public void testCostruttoreCopiaDifensiva() {
        ConflittoException e = new ConflittoException(conflitti);
        conflitti.clear();
        assertEquals(2, e.getConflitti().size());
    }

    /**
     * @brief UTC29.3 Test ConflittoException – Lista restituita non modificabile.
     *
     * @par Test items
     * class ConflittoException: costruttore, getConflitti
     * @par Input
     * remove() sul risultato.
     * @par Oracle
     * UnsupportedOperationException.
     */
    @Test
    public void testGetConflittiNonModificabile() {
        ConflittoException e = new ConflittoException(conflitti);
        assertThrows(UnsupportedOperationException.class, () -> e.getConflitti().remove(0));
    }

    /**
     * @brief UTC29.4 Test ConflittoException – Un solo conflitto (valore limite) e messaggio.
     *
     * @par Test items
     * class ConflittoException: costruttore, getConflitti, getMessage
     * @par Input
     * [prima].
     * @par Oracle
     * getConflitti() = [prima]; il messaggio è al singolare.
     */
    @Test
    public void testUnSoloConflitto() {
        ConflittoException e = new ConflittoException(Arrays.asList(prima));
        assertEquals(Arrays.asList(prima), e.getConflitti());
        assertEquals("La prenotazione si sovrappone a una prenotazione esistente", e.getMessage());
    }

    /**
     * @brief UTC29.5 Test ConflittoException – È un'eccezione controllata.
     *
     * @par Test items
     * class ConflittoException
     * @par Input
     * la classe.
     * @par Oracle
     * sottoclasse di Exception ma non di RuntimeException.
     */
    @Test
    public void testEccezioneControllata() {
        assertTrue(Exception.class.isAssignableFrom(ConflittoException.class));
        assertFalse(RuntimeException.class.isAssignableFrom(ConflittoException.class));
    }
}
