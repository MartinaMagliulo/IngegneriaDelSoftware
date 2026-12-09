/**
 * @file EsitoInvio.java
 * @brief Definisce la classe EsitoInvio.
 * @author Daniele Iannone
 * @date 9 dicembre 2026
 * @version 1.2
 */
package it.unisa.diem.isitfree.notifiche;

import it.unisa.diem.isitfree.util.ConfrontoTesti;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief Risultato dell'invio delle e-mail generate da un'operazione.
 *
 * Un invio non riuscito non è un errore dell'operazione, che è già salvata e
 * resta valida (FI6.12): è un dato restituito a chi l'ha chiesta. L'esito
 * elenca gli indirizzi a cui l'e-mail è stata inviata (FI6.14) e quelli non
 * raggiunti (FI6.13), così l'interfaccia grafica può mostrarli all'Operatore.
 *
 * Un esito senza indirizzi indica che l'operazione non richiedeva e-mail, ad
 * esempio la cancellazione di una prenotazione già passata (FI6.7).
 *
 * Due indirizzi che differiscono solo per maiuscole e minuscole sono
 * considerati lo stesso indirizzo, come le e-mail dei docenti (FI2.2).
 *
 * @invariant Nessun indirizzo compare sia tra i raggiunti sia tra i non raggiunti.
 * @invariant Nessun indirizzo compare due volte nell'esito.
 * @see ServizioNotifiche
 * @see InvioNonRiuscitoException
 */
public class EsitoInvio {

    /** @brief Messaggio dell'eccezione per un indirizzo mancante o già registrato. */
    private static final String MESSAGGIO_INDIRIZZO_NON_REGISTRABILE =
            "L'indirizzo manca oppure è già registrato in questo esito";

    /**
     * @brief Indirizzi e-mail dei destinatari a cui l'invio è riuscito.
     *
     * La lista mantiene l'ordine di registrazione e non deve contenere
     * indirizzi presenti anche in {@link #nonRaggiunti}.
     */
    private final List<String> raggiunti;

    /**
     * @brief Indirizzi e-mail dei destinatari a cui l'invio non è riuscito.
     *
     * La lista mantiene l'ordine di registrazione e non deve contenere
     * indirizzi presenti anche in {@link #raggiunti}.
     */
    private final List<String> nonRaggiunti;

    /**
     * @brief Crea un esito vuoto.
     *
     * @post `getRaggiunti().isEmpty() && getNonRaggiunti().isEmpty()`
     * @post `completo() == true`
     * @see #completo()
     */
    public EsitoInvio() {
        this.raggiunti = new ArrayList<>();
        this.nonRaggiunti = new ArrayList<>();
    }

    /**
     * @brief Registra un indirizzo a cui l'e-mail è stata inviata.
     *
     * @pre `indirizzo != null` e l'indirizzo non è già stato registrato in
     *      questo esito.
     * @post `getRaggiunti()` contiene `indirizzo` come ultimo elemento.
     *
     * @param[in] indirizzo Indirizzo e-mail del destinatario raggiunto.
     * @throws IllegalArgumentException se la precondizione non è rispettata;
     *         in questo caso l'esito non è cambiato.
     * @see #getRaggiunti()
     * @see #registraNonRaggiunto(String)
     */
    public void registraInviato(String indirizzo) {
        verificaNuovo(indirizzo);
        raggiunti.add(indirizzo);
    }

    /**
     * @brief Registra un indirizzo a cui l'invio non è riuscito.
     *
     * @pre `indirizzo != null` e l'indirizzo non è già stato registrato in
     *      questo esito.
     * @post `getNonRaggiunti()` contiene `indirizzo` come ultimo elemento.
     * @post `completo() == false`
     *
     * @param[in] indirizzo Indirizzo e-mail del destinatario non raggiunto.
     * @throws IllegalArgumentException se la precondizione non è rispettata;
     *         in questo caso l'esito non è cambiato.
     * @see #getNonRaggiunti()
     * @see #registraInviato(String)
     */
    public void registraNonRaggiunto(String indirizzo) {
        verificaNuovo(indirizzo);
        nonRaggiunti.add(indirizzo);
    }

    /**
     * @brief Controlla che un indirizzo possa essere registrato.
     *
     * @param[in] indirizzo Indirizzo da registrare.
     * @throws IllegalArgumentException se `indirizzo` è `null` oppure compare
     *         già tra i raggiunti o tra i non raggiunti.
     */
    private void verificaNuovo(String indirizzo) {
        if (indirizzo == null || registrato(indirizzo)) {
            throw new IllegalArgumentException(MESSAGGIO_INDIRIZZO_NON_REGISTRABILE);
        }
    }

    /**
     * @brief Dice se un indirizzo è già registrato nell'esito.
     *
     * @param[in] indirizzo Indirizzo da cercare, non `null`.
     * @return `true` se l'indirizzo compare tra i raggiunti o tra i non
     *         raggiunti, senza distinguere maiuscole e minuscole.
     */
    private boolean registrato(String indirizzo) {
        for (String presente : raggiunti) {
            if (ConfrontoTesti.uguali(presente, indirizzo)) {
                return true;
            }
        }
        for (String presente : nonRaggiunti) {
            if (ConfrontoTesti.uguali(presente, indirizzo)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @brief Restituisce gli indirizzi a cui l'e-mail è stata inviata (FI6.14).
     * @return Lista non modificabile, nell'ordine di registrazione; vuota se
     *         nessun invio è riuscito o nessuna e-mail era dovuta.
     * @see #registraInviato(String)
     */
    public List<String> getRaggiunti() {
        return Collections.unmodifiableList(new ArrayList<>(raggiunti));
    }

    /**
     * @brief Restituisce gli indirizzi a cui l'invio non è riuscito (FI6.13).
     * @return Lista non modificabile, nell'ordine di registrazione; vuota se
     *         tutti gli invii sono riusciti.
     * @see #registraNonRaggiunto(String)
     */
    public List<String> getNonRaggiunti() {
        return Collections.unmodifiableList(new ArrayList<>(nonRaggiunti));
    }

    /**
     * @brief Dice se tutti gli invii richiesti sono riusciti.
     *
     * @return `true` se non ci sono indirizzi non raggiunti (anche quando
     *         nessuna e-mail era dovuta); `false` se almeno un invio non è
     *         riuscito.
     * @see #getNonRaggiunti()
     */
    public boolean completo() {
        return nonRaggiunti.isEmpty();
    }
}
