/**
 * @file EsitoModificaAulaTest.java
 * @brief Test di unità della classe EsitoModificaAula.
 * @author Daniele Iannone
 * @date 13 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.servizi;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.notifiche.AvvisoStrumentazione;
import it.unisa.diem.isitfree.notifiche.EsitoInvio;
import it.unisa.diem.isitfree.supporto.DatiDiProva;
import java.util.Collections;
import java.util.EnumSet;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica il risultato della modifica di un'aula: proposta di avviso facoltativa ed esito dell'invio obbligatorio.
 *
 * Casi di test: UTC39.1–UTC39.3 (modello della lezione 18).
 */
public class EsitoModificaAulaTest {

    /**
     * @brief UTC39.1 Test EsitoModificaAula – Risultato con proposta di avviso ed esito dell'invio.
     *
     * @par Test items
     * class EsitoModificaAula: costruttore, getAvvisoPerdita, getInvioNuovaStrumentazione
     * @par Input
     * avviso della rimozione del proiettore dall'Aula Magna; esito con un indirizzo raggiunto.
     * @par Oracle
     * i getter restituiscono gli stessi oggetti.
     */
    @Test
    public void testConAvvisoEdEsito() {
        Aula magna = DatiDiProva.aulaMagna();
        Prenotazione futura = DatiDiProva.prenotazione(magna, DatiDiProva.rossi(),
                DatiDiProva.futuro(5, "09:00", "11:00"));
        AvvisoStrumentazione avviso = new AvvisoStrumentazione(magna, EnumSet.of(Dotazione.PROIETTORE),
                Collections.singletonList(futura));
        EsitoInvio invio = new EsitoInvio();
        invio.registraInviato("mario.rossi@unisa.it");
        EsitoModificaAula esito = new EsitoModificaAula(avviso, invio);
        assertSame(avviso, esito.getAvvisoPerdita().get());
        assertSame(invio, esito.getInvioNuovaStrumentazione());
    }

    /**
     * @brief UTC39.2 Test EsitoModificaAula – Nessuna proposta di avviso (valore limite).
     *
     * @par Test items
     * class EsitoModificaAula: costruttore, getAvvisoPerdita, getInvioNuovaStrumentazione
     * @par Input
     * avviso null, esito vuoto.
     * @par Oracle
     * Optional vuoto; esito senza indirizzi.
     */
    @Test
    public void testSenzaAvviso() {
        EsitoModificaAula esito = new EsitoModificaAula(null, new EsitoInvio());
        assertFalse(esito.getAvvisoPerdita().isPresent());
        assertTrue(esito.getInvioNuovaStrumentazione().getRaggiunti().isEmpty());
        assertTrue(esito.getInvioNuovaStrumentazione().getNonRaggiunti().isEmpty());
    }

    /**
     * @brief UTC39.3 Test EsitoModificaAula – Esito dell'invio mancante.
     *
     * @par Test items
     * class EsitoModificaAula: costruttore
     * @par Input
     * esito null.
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testEsitoMancante() {
        assertThrows(IllegalArgumentException.class, () -> new EsitoModificaAula(null, null));
    }
}
