/**
 * @file EsitoModificaAulaTest.java
 * @brief Test di unità della classe EsitoModificaAula.
 * @author Daniele Iannone
 * @date 13 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.servizi;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.notifiche.AvvisoStrumentazione;
import it.unisa.diem.isitfree.supporto.DatiDiProva;
import java.util.Collections;
import java.util.EnumSet;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica il risultato della modifica di un'aula: proposte di avviso facoltative e controllo dei tipi.
 *
 * Casi di test: UTC39.1–UTC39.4 (modello della lezione 18).
 */
public class EsitoModificaAulaTest {

    /**
     * @brief UTC39.1 Test EsitoModificaAula – Risultato con entrambe le proposte di avviso.
     *
     * @par Test items
     * class EsitoModificaAula: costruttore, getAvvisoPerdita, getAvvisoNuovaStrumentazione
     * @par Input
     * avviso di perdita del proiettore e avviso di aggiunta del computer per l'Aula Magna.
     * @par Oracle
     * i getter restituiscono gli stessi oggetti.
     */
    @Test
    public void testConEntrambiGliAvvisi() {
        Aula magna = DatiDiProva.aulaMagna();
        Prenotazione futura = DatiDiProva.prenotazione(magna, DatiDiProva.rossi(),
                DatiDiProva.futuro(5, "09:00", "11:00"));
        AvvisoStrumentazione perdita = new AvvisoStrumentazione(magna,
                AvvisoStrumentazione.Tipo.PERDITA, EnumSet.of(Dotazione.PROIETTORE),
                Collections.singletonList(futura));
        AvvisoStrumentazione nuova = new AvvisoStrumentazione(magna,
                AvvisoStrumentazione.Tipo.AGGIUNTA, EnumSet.of(Dotazione.COMPUTER),
                Collections.singletonList(futura));
        EsitoModificaAula esito = new EsitoModificaAula(perdita, nuova);
        assertSame(perdita, esito.getAvvisoPerdita().get());
        assertSame(nuova, esito.getAvvisoNuovaStrumentazione().get());
    }

    /**
     * @brief UTC39.2 Test EsitoModificaAula – Nessuna proposta di avviso (valore limite).
     *
     * @par Test items
     * class EsitoModificaAula: costruttore, getAvvisoPerdita, getAvvisoNuovaStrumentazione
     * @par Input
     * entrambi gli avvisi null.
     * @par Oracle
     * entrambi gli Optional vuoti.
     */
    @Test
    public void testSenzaAvvisi() {
        EsitoModificaAula esito = new EsitoModificaAula(null, null);
        assertFalse(esito.getAvvisoPerdita().isPresent());
        assertFalse(esito.getAvvisoNuovaStrumentazione().isPresent());
    }

    /**
     * @brief UTC39.3 Test EsitoModificaAula – Avviso di perdita con tipo sbagliato.
     *
     * @par Test items
     * class EsitoModificaAula: costruttore
     * @par Input
     * avviso di tipo AGGIUNTA passato come avvisoPerdita.
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testAvvisoPerditaTipoErrato() {
        Aula magna = DatiDiProva.aulaMagna();
        Prenotazione futura = DatiDiProva.prenotazione(magna, DatiDiProva.rossi(),
                DatiDiProva.futuro(5, "09:00", "11:00"));
        AvvisoStrumentazione aggiunta = new AvvisoStrumentazione(magna,
                AvvisoStrumentazione.Tipo.AGGIUNTA, EnumSet.of(Dotazione.COMPUTER),
                Collections.singletonList(futura));
        assertThrows(IllegalArgumentException.class, () -> new EsitoModificaAula(aggiunta, null));
    }

    /**
     * @brief UTC39.4 Test EsitoModificaAula – Avviso di nuova strumentazione con tipo sbagliato.
     *
     * @par Test items
     * class EsitoModificaAula: costruttore
     * @par Input
     * avviso di tipo PERDITA passato come avvisoNuovaStrumentazione.
     * @par Oracle
     * IllegalArgumentException.
     */
    @Test
    public void testAvvisoNuovaTipoErrato() {
        Aula magna = DatiDiProva.aulaMagna();
        Prenotazione futura = DatiDiProva.prenotazione(magna, DatiDiProva.rossi(),
                DatiDiProva.futuro(5, "09:00", "11:00"));
        AvvisoStrumentazione perdita = new AvvisoStrumentazione(magna,
                AvvisoStrumentazione.Tipo.PERDITA, EnumSet.of(Dotazione.PROIETTORE),
                Collections.singletonList(futura));
        assertThrows(IllegalArgumentException.class, () -> new EsitoModificaAula(null, perdita));
    }
}
