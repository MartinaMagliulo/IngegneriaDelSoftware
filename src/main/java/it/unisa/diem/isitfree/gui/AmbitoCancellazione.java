/**
 * @file AmbitoCancellazione.java
 * @brief Definisce l'enumerazione AmbitoCancellazione.
 * @author Martina Magliulo
 * @date 2 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.gui;

/**
 * @brief Scelta dell'Operatore alla cancellazione di un'occorrenza di una serie (IU4.2).
 *
 * È il risultato di Dialoghi#ambitoCancellazione(). Il controller la traduce
 * nella chiamata a uno di due metodi distinti di
 * it.unisa.diem.isitfree.servizi.GestorePrenotazioni: non viene passata al
 * gestore come parametro.
 *
 * @see Dialoghi#ambitoCancellazione()
 * @see it.unisa.diem.isitfree.servizi.GestorePrenotazioni#elimina(Prenotazione)
 * @see it.unisa.diem.isitfree.servizi.GestorePrenotazioni#eliminaConSuccessive(Prenotazione)
 */
public enum AmbitoCancellazione {

    /** @brief Cancellare solo l'occorrenza selezionata (FI4.5). */
    SOLO_QUESTA,

    /** @brief Cancellare l'occorrenza selezionata e tutte le successive della serie (FI4.6). */
    QUESTA_E_SUCCESSIVE,

    /** @brief Non cancellare nulla. */
    ANNULLA
}
