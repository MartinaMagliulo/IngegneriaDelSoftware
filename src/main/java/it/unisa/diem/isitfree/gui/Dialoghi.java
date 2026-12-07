/**
 * @file Dialoghi.java
 * @brief Definisce la classe di utilità Dialoghi.
 * @author Martina Magliulo
 * @date 2 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.notifiche.EsitoInvio;

/**
 * @brief Finestre di dialogo comuni a tutte le sezioni dell'interfaccia grafica.
 *
 * Conferme, errori ed esiti dell'invio delle e-mail hanno lo stesso aspetto
 * in tutta l'applicazione e sono scritti qui una volta sola. Ogni metodo apre
 * una finestra modale e ritorna quando l'Operatore l'ha chiusa. I testi sono
 * in italiano (NF12).
 *
 * La classe non ha stato e non può essere istanziata: offre solo metodi
 * statici, da chiamare dal thread dell'interfaccia grafica.
 *
 * @see AmbitoCancellazione
 * @see EsitoInvio
 */
public final class Dialoghi {

    /**
     * @brief Costruttore privato: la classe non deve essere istanziata.
     */
    private Dialoghi() {
        throw new UnsupportedOperationException("Classe di utilità: non istanziabile");
    }

    /**
     * @brief Chiede all'Operatore di confermare un'operazione (IU4.1).
     *
     * @pre `messaggio != null`
     *
     * @param[in] messaggio Domanda da mostrare
     *                      (es. `"Eliminare l'aula A1?"`).
     * @return `true` se l'Operatore ha confermato, `false` se ha annullato o
     *         chiuso la finestra.
     * @see #ambitoCancellazione()
     */
    public static boolean conferma(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Chiede se cancellare solo un'occorrenza o anche le successive (IU4.2).
     *
     * @return La scelta dell'Operatore; AmbitoCancellazione#ANNULLA se ha
     *         annullato o chiuso la finestra.
     * @see AmbitoCancellazione
     * @see #conferma(String)
     */
    public static AmbitoCancellazione ambitoCancellazione() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra un messaggio di errore (FI5.7, FI5.8).
     *
     * @pre `messaggio != null`
     *
     * @param[in] messaggio Testo dell'errore da mostrare.
     * @see #esitoInvio(EsitoInvio)
     */
    public static void errore(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra a chi è stata inviata l'e-mail e chi non è stato raggiunto.
     *
     * Elenca gli indirizzi raggiunti (FI6.14) e, in evidenza, quelli non
     * raggiunti (FI6.13), ricordando che l'operazione è comunque salvata. Se
     * l'esito è vuoto non mostra nulla.
     *
     * @pre `esito != null`
     *
     * @param[in] esito Esito restituito dal gestore dopo l'operazione.
     * @see EsitoInvio#completo()
     * @see EsitoInvio#getNonRaggiunti()
     */
    public static void esitoInvio(EsitoInvio esito) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
