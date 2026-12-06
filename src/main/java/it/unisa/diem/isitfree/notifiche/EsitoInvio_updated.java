/**
 * @file EsitoInvio.java
 * @brief Definisce la classe EsitoInvio.
 * @author Daniele Iannone
 * @date 6 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.notifiche;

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
 * @invariant Nessun indirizzo compare sia tra i raggiunti sia tra i non raggiunti.
 * @see ServizioNotifiche
 * @see InvioNonRiuscitoException
 */
public class EsitoInvio {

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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra un indirizzo a cui l'e-mail è stata inviata.
     *
     * @pre `indirizzo != null` e l'indirizzo non è già stato registrato in
     *      questo esito.
     * @post `getRaggiunti()` contiene `indirizzo` come ultimo elemento.
     *
     * @param[in] indirizzo Indirizzo e-mail del destinatario raggiunto.
     * @see #getRaggiunti()
     * @see #registraNonRaggiunto(String)
     */
    public void registraInviato(String indirizzo) {
        throw new UnsupportedOperationException("Da implementare");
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
     * @see #getNonRaggiunti()
     * @see #registraInviato(String)
     */
    public void registraNonRaggiunto(String indirizzo) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce gli indirizzi a cui l'e-mail è stata inviata (FI6.14).
     * @return Lista non modificabile, nell'ordine di registrazione; vuota se
     *         nessun invio è riuscito o nessuna e-mail era dovuta.
     * @see #registraInviato(String)
     */
    public List<String> getRaggiunti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce gli indirizzi a cui l'invio non è riuscito (FI6.13).
     * @return Lista non modificabile, nell'ordine di registrazione; vuota se
     *         tutti gli invii sono riusciti.
     * @see #registraNonRaggiunto(String)
     */
    public List<String> getNonRaggiunti() {
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
    }
}
