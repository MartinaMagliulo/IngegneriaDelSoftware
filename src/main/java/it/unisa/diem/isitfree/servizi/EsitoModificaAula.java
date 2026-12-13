/**
 * @file EsitoModificaAula.java
 * @brief Definisce la classe EsitoModificaAula.
 * @author Daniele Iannone
 * @date 13 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.servizi;

import it.unisa.diem.isitfree.notifiche.AvvisoStrumentazione;
import it.unisa.diem.isitfree.notifiche.EsitoInvio;
import java.util.Optional;

/**
 * @brief Risultato della modifica di un'aula (UC2), con le notifiche che ne seguono.
 *
 * Una modifica salvata può avere due conseguenze sulla posta ai docenti con
 * prenotazioni future nell'aula:
 * - se ha rimosso dotazioni, una proposta di avviso che l'Operatore deve
 *   confermare prima dell'invio (UC16, FI6.8);
 * - se ha aggiunto dotazioni, l'avviso di nuova strumentazione, che il
 *   sistema ha già inviato senza chiedere conferma (UC18, FI6.15): di
 *   questo resta l'esito dell'invio, da mostrare all'Operatore (FI6.13,
 *   FI6.14).
 *
 * È un oggetto immutabile; lo crea GestoreAule#modifica.
 *
 * @invariant L'esito dell'invio non è `null`; è vuoto se nessuna e-mail era dovuta.
 * @see GestoreAule#modifica
 * @see AvvisoStrumentazione
 * @see EsitoInvio
 */
public class EsitoModificaAula {

    private final AvvisoStrumentazione avvisoPerdita;
    private final EsitoInvio invioNuovaStrumentazione;

    /**
     * @brief Crea il risultato della modifica.
     *
     * @pre `invioNuovaStrumentazione != null`
     *
     * @param[in] avvisoPerdita Proposta di avviso per le dotazioni rimosse,
     *                          oppure `null` se non è necessaria.
     * @param[in] invioNuovaStrumentazione Esito dell'invio dell'avviso di
     *                                     nuova strumentazione; vuoto se
     *                                     nessuna e-mail era dovuta.
     * @throws IllegalArgumentException se `invioNuovaStrumentazione` è `null`.
     */
    public EsitoModificaAula(AvvisoStrumentazione avvisoPerdita, EsitoInvio invioNuovaStrumentazione) {
        if (invioNuovaStrumentazione == null) {
            throw new IllegalArgumentException("L'esito dell'invio non può essere null");
        }
        this.avvisoPerdita = avvisoPerdita;
        this.invioNuovaStrumentazione = invioNuovaStrumentazione;
    }

    /**
     * @brief Restituisce la proposta di avviso per la strumentazione rimossa (UC16).
     *
     * @return La proposta da mostrare all'Operatore, oppure `Optional.empty()`
     *         se la modifica non ha rimosso dotazioni o l'aula non ha
     *         prenotazioni future.
     * @see GestoreAule#inviaAvviso(AvvisoStrumentazione)
     */
    public Optional<AvvisoStrumentazione> getAvvisoPerdita() {
        return Optional.ofNullable(avvisoPerdita);
    }

    /**
     * @brief Restituisce l'esito dell'avviso di nuova strumentazione (UC18).
     *
     * @return L'esito con i docenti avvisati e quelli non raggiunti; vuoto se
     *         la modifica non ha aggiunto dotazioni o l'aula non ha
     *         prenotazioni future.
     * @see EsitoInvio#getRaggiunti()
     * @see EsitoInvio#getNonRaggiunti()
     */
    public EsitoInvio getInvioNuovaStrumentazione() {
        return invioNuovaStrumentazione;
    }
}
