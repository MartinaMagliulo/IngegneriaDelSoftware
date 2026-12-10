/**
 * @file ConflittoException.java
 * @brief Definisce l'eccezione ConflittoException.
 * @author Daniele Iannone
 * @date 11 dicembre 2026
 * @version 1.1
 **/
package it.unisa.diem.isitfree.servizi;

import it.unisa.diem.isitfree.dominio.Prenotazione;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief Segnala che una prenotazione non può essere registrata perché aula o docente sono occupati.
 *
 * La solleva GestorePrenotazioni quando l'inserimento o la modifica di una
 * prenotazione si sovrappone a prenotazioni esistenti nella stessa aula
 * (FI3.10) o dello stesso docente (FI3.11). Per una serie basta un conflitto
 * su una sola occorrenza per rifiutarla tutta (FI3.12).
 *
 * Porta con sé le prenotazioni esistenti in conflitto: da ciascuna
 * l'interfaccia grafica ricava aula, docente, data e orario da mostrare
 * (IU3.3) e, per una serie, l'elenco delle date in conflitto (FI3.18).
 *
 * È un'eccezione controllata.
 *
 * @invariant `getConflitti()` contiene almeno una prenotazione.
 * @see GestorePrenotazioni
 * @see it.unisa.diem.isitfree.dominio.Archivio#conflittiCon(Prenotazione)
 */
public class ConflittoException extends Exception {

    /**
     * @brief Identificatore di versione usato durante la serializzazione.
     */
    private static final long serialVersionUID = 1L;

    /**
     * @brief Prenotazioni esistenti che risultano in conflitto.
     *
     * La lista è una copia non modificabile della lista ricevuta dal
     * costruttore. L'ordine degli elementi è quello della lista originale.
     */
    private final List<Prenotazione> conflitti;

    /**
     * @brief Crea l'eccezione con le prenotazioni in conflitto.
     *
     * @pre `conflitti != null`
     * @pre `!conflitti.isEmpty()`
     * @post `getConflitti()` restituisce una copia non modificabile della
     *       lista ricevuta, con gli stessi elementi e nello stesso ordine.
     *       Le modifiche strutturali successive alla lista originale non
     *       modificano la lista conservata dall'eccezione.
     *
     * @param[in] conflitti Lista non nulla e non vuota delle Prenotazioni già
     *                      registrate che si sovrappongono a quella richiesta, 
     *                      senza ripetizioni. Gli elementi vengono mantenuti nell'ordine
     *                      ricevuto; il costruttore non elimina eventuali
     *                      duplicati.
     * @throws NullPointerException se `conflitti` è `null`.
     * @see it.unisa.diem.isitfree.dominio.Archivio#conflittiCon(Prenotazione)
     */
    public ConflittoException(List<Prenotazione> conflitti) {
        super(conflitti.size() == 1
                ? "La prenotazione si sovrappone a una prenotazione esistente"
                : "La prenotazione si sovrappone a " + conflitti.size()
                        + " prenotazioni esistenti");
        this.conflitti = Collections.unmodifiableList(new ArrayList<>(conflitti));
    }

    /**
     * @brief Restituisce le prenotazioni esistenti in conflitto con quella richiesta.
     *
     * @return Lista non modificabile delle prenotazioni in conflitto, con
     *         almeno un elemento, nello stesso ordine in cui sono state
     *         passate al costruttore (GestorePrenotazioni le passa ordinate per
     *         data e ora di inizio).
     * @see Prenotazione#inConflittoCon(Prenotazione)
     */
    public List<Prenotazione> getConflitti() {
        return conflitti;
    }
}
