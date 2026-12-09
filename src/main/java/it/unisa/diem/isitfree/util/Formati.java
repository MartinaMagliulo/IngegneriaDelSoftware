/**
 * @file Formati.java
 * @brief Definisce la classe di utilità Formati.
 * @author Federica Salerno
 * @date 9 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

    /** @brief Formato con cui sono scritte le date (gg/mm/aaaa). */
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu");

    /** @brief Formato con cui sono scritti gli orari (hh:mm). */
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");

    /** @brief Forma di un orario digitato: una o due cifre per l'ora, due per i minuti. */
    private static final Pattern MODELLO_ORA = Pattern.compile("([0-9]{1,2}):([0-9]{2})");

    /** @brief Forma di un intero digitato: segno facoltativo e almeno una cifra. */
    private static final Pattern MODELLO_INTERO = Pattern.compile("[+-]?[0-9]+");

    /** @brief Ora più alta accettata da leggiOra(). */
    private static final int ORA_MASSIMA = 23;

    /** @brief Minuto più alto accettato da leggiOra(). */
    private static final int MINUTO_MASSIMO = 59;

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
        return FORMATO_DATA.format(data);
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
        return FORMATO_ORA.format(ora);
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
        if (testo == null) {
            return Optional.empty();
        }
        Matcher parti = MODELLO_ORA.matcher(testo.trim());
        if (!parti.matches()) {
            return Optional.empty();
        }
        int ore = Integer.parseInt(parti.group(1));
        int minuti = Integer.parseInt(parti.group(2));
        if (ore > ORA_MASSIMA || minuti > MINUTO_MASSIMO) {
            return Optional.empty();
        }
        return Optional.of(LocalTime.of(ore, minuti));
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
     *         vuoto o non rappresenta un numero intero (es. `"12,5"`, `"dieci"`),
     *         oppure se il numero è fuori dall'intervallo del tipo `int`.
     * @see #leggiOra(String)
     */
    public static Optional<Integer> leggiIntero(String testo) {
        if (testo == null) {
            return Optional.empty();
        }
        String cifre = testo.trim();
        if (!MODELLO_INTERO.matcher(cifre).matches()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Integer.valueOf(cifre));
        } catch (NumberFormatException e) {
            // il numero non è rappresentabile come int
            return Optional.empty();
        }
    }
}
