/**
 * @file Formati.java
 * @brief Definisce la classe di utilità Formati.
 * @author Federica Salerno
 * @date 4 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

/**
 * @brief Conversione tra testi e valori (date, orari, numeri interi).
 *
 * Definisce in un punto solo il formato con cui date e orari sono mostrati
 * all'Operatore e scritti nelle e-mail (NF15: gg/mm/aaaa e hh:mm), e la lettura
 * dei valori digitati nei moduli (FI1.12). È usata dall'interfaccia grafica e
 * da it.unisa.diem.isitfree.notifiche.CompositoreMessaggi.
 *
 * La classe non ha stato e non può essere istanziata: offre solo metodi statici.
 *
 * @see ConfrontoTesti
 */
public final class Formati {

    /**
     * @brief Costruttore privato: la classe non deve essere istanziata.
     */
    private Formati() {
        throw new UnsupportedOperationException("Classe di utilità: non istanziabile");
    }

    /**
     * @brief Scrive una data nel formato gg/mm/aaaa (NF15).
     *
     * Esempio: il 7 dicembre 2026 diventa `"07/12/2026"`.
     *
     * @pre `data != null`
     *
     * @param[in] data Data da scrivere.
     * @return Il testo della data, sempre di 10 caratteri.
     * @see #ora(LocalTime)
     */
    public static String data(LocalDate data) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Scrive un orario nel formato hh:mm (NF15).
     *
     * Esempio: le nove del mattino diventano `"09:00"`. I secondi non sono riportati.
     *
     * @pre `ora != null`
     *
     * @param[in] ora Orario da scrivere.
     * @return Il testo dell'orario, sempre di 5 caratteri.
     * @see #data(LocalDate)
     * @see #leggiOra(String)
     */
    public static String ora(LocalTime ora) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Legge un orario scritto dall'Operatore.
     *
     * Sono accettati i testi nel formato hh:mm oppure h:mm (es. `"09:30"`,
     * `"9:30"`), con ore da 0 a 23 e minuti da 0 a 59. Gli spazi iniziali e
     * finali sono ignorati.
     *
     * @param[in] testo Testo digitato; può essere `null`.
     * @return L'orario letto, oppure un risultato vuoto se `testo` è `null`,
     *         vuoto o non rappresenta un orario valido.
     * @see #ora(LocalTime)
     * @see #leggiIntero(String)
     */
    public static Optional<LocalTime> leggiOra(String testo) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Legge un numero intero scritto dall'Operatore.
     *
     * Serve per i campi piano, capienza e capienza minima: se il risultato è
     * vuoto, il modulo segnala il campo come non valido (FI1.12, FI1.13, IU2.2).
     * È accettato un segno iniziale (es. `"-1"` per un piano interrato); gli
     * spazi iniziali e finali sono ignorati.
     *
     * @param[in] testo Testo digitato; può essere `null`.
     * @return Il numero letto, oppure un risultato vuoto se `testo` è `null`,
     *         vuoto o non rappresenta un numero intero (es. `"12,5"`, `"dieci"`).
     * @see #leggiOra(String)
     */
    public static Optional<Integer> leggiIntero(String testo) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
