/**
 * @file AvvisoStrumentazioneController.java
 * @brief Definisce la classe AvvisoStrumentazioneController.
 * @author Martina Magliulo
 * @date 2 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.notifiche.AvvisoStrumentazione;

/**
 * @brief Controller della finestra che propone l'avviso di perdita di strumentazione (IU4.3).
 *
 * Mostra le dotazioni rimosse, i docenti coinvolti e le loro prenotazioni
 * future nell'aula, con i pulsanti "Invia avviso" e "Non inviare". Non invia
 * nulla: riporta solo la scelta dell'Operatore a chi l'ha chiamato.
 *
 * @see AvvisoStrumentazione
 * @see ModuloAulaController
 * @see it.unisa.diem.isitfree.servizi.GestoreAule#inviaAvviso(AvvisoStrumentazione)
 */
public class AvvisoStrumentazioneController {

    /**
     * @brief Mostra la proposta di avviso e attende la scelta dell'Operatore (FI6.8).
     *
     * La finestra è modale: il metodo ritorna quando l'Operatore ha scelto.
     *
     * @pre `avviso != null`
     *
     * @param[in] avviso Proposta di avviso restituita da
     *                   it.unisa.diem.isitfree.servizi.GestoreAule#modifica.
     * @return `true` se l'Operatore ha scelto "Invia avviso"; `false` se ha
     *         scelto "Non inviare" o ha chiuso la finestra (FI6.10).
     * @see it.unisa.diem.isitfree.servizi.GestoreAule#inviaAvviso(AvvisoStrumentazione)
     * @see AvvisoStrumentazione#getDocenti()
     */
    public boolean chiedi(AvvisoStrumentazione avviso) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
