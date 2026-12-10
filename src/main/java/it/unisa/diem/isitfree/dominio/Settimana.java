/**
 * @file Settimana.java
 * @brief Definisce la classe Settimana.
 * @author Massimiliano Spadoni
 * @date 10 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.dominio;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief Settimana da lunedì a domenica mostrata dalla vista calendario (FI4.12).
 *
 * Tiene fuori dall'interfaccia grafica i calcoli sulle date: quale lunedì apre
 * la settimana di un certo giorno (FI4.16), quali sono la settimana precedente
 * e la successiva (FI4.13), se una data appartiene alla settimana.
 *
 * È un oggetto valore immutabile.
 *
 * @invariant `lunedi` non è `null` ed è un lunedì.
 * @see Intervallo#getData()
 * @see FiltroPrenotazioni
 */
public final class Settimana {

    /** @brief Numero di giorni di una settimana, da lunedì a domenica. */
    private static final int GIORNI_PER_SETTIMANA = 7;

    private final LocalDate lunedi;

    /**
     * @brief Crea la settimana che contiene un certo giorno.
     *
     * Per aprire il calendario sulla settimana corrente si passa la data
     * odierna (FI4.16).
     *
     * @pre `giorno != null`
     * @post `contiene(giorno) == true`
     *
     * @param[in] giorno Un giorno qualsiasi della settimana, da lunedì a domenica.
     * @see #getLunedi()
     */
    public Settimana(LocalDate giorno) {
        this.lunedi = giorno.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /**
     * @brief Restituisce il primo giorno della settimana.
     * @return La data del lunedì.
     * @see #getGiorni()
     */
    public LocalDate getLunedi() {
        return lunedi;
    }

    /**
     * @brief Restituisce i giorni della settimana.
     * @return Lista non modificabile di sette date consecutive, da lunedì a domenica.
     * @see #contiene(LocalDate)
     */
    public List<LocalDate> getGiorni() {
        List<LocalDate> giorni = new ArrayList<>(GIORNI_PER_SETTIMANA);
        for (int i = 0; i < GIORNI_PER_SETTIMANA; i++) {
            giorni.add(lunedi.plusDays(i));
        }
        return Collections.unmodifiableList(giorni);
    }

    /**
     * @brief Restituisce l'ultimo giorno della settimana.
     * @return La data della domenica.
     */
    private LocalDate getDomenica() {
        return lunedi.plusDays(GIORNI_PER_SETTIMANA - 1);
    }

    /**
     * @brief Verifica se una data appartiene alla settimana.
     *
     * @pre `data != null`
     *
     * @param[in] data Data da esaminare.
     * @return `true` se `data` è compresa tra il lunedì e la domenica della
     *         settimana, estremi inclusi.
     * @see #getGiorni()
     */
    public boolean contiene(LocalDate data) {
        return !data.isBefore(lunedi) && !data.isAfter(getDomenica());
    }

    /**
     * @brief Restituisce la settimana che precede questa (FI4.13).
     *
     * @post Questa settimana non è modificata.
     *
     * @return Una nuova settimana il cui lunedì precede di 7 giorni quello di questa.
     * @see #successiva()
     */
    public Settimana precedente() {
        return new Settimana(lunedi.minusWeeks(1));
    }

    /**
     * @brief Restituisce la settimana che segue questa (FI4.13).
     *
     * @post Questa settimana non è modificata.
     *
     * @return Una nuova settimana il cui lunedì segue di 7 giorni quello di questa.
     * @see #precedente()
     */
    public Settimana successiva() {
        return new Settimana(lunedi.plusWeeks(1));
    }

    /**
     * @brief Confronta questa settimana con un altro oggetto.
     *
     * Una settimana è un oggetto valore: due settimane sono uguali se iniziano
     * lo stesso lunedì, qualunque sia il giorno con cui sono state create.
     *
     * @param[in] altro Oggetto da confrontare; può essere `null`.
     * @return `true` se `altro` è una settimana con lo stesso lunedì; `false`
     *         altrimenti, anche quando `altro` è `null` o di un'altra classe.
     * @see #getLunedi()
     * @see #hashCode()
     */
    @Override
    public boolean equals(Object altro) {
        if (this == altro) {
            return true;
        }
        if (altro == null || getClass() != altro.getClass()) {
            return false;
        }
        return lunedi.equals(((Settimana) altro).lunedi);
    }

    /**
     * @brief Calcola il codice hash, coerente con equals().
     *
     * @post Due oggetti uguali secondo equals() hanno lo stesso codice hash.
     *
     * @return Codice hash calcolato dal lunedì della settimana.
     * @see #equals(Object)
     */
    @Override
    public int hashCode() {
        return lunedi.hashCode();
    }
}
