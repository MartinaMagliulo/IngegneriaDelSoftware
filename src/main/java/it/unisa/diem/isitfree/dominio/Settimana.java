/**
 * @file Settimana.java
 * @brief Definisce la classe Settimana.
 * @author Massimiliano Spadoni
 * @date 5 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import java.time.LocalDate;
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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il primo giorno della settimana.
     * @return La data del lunedì.
     * @see #getGiorni()
     */
    public LocalDate getLunedi() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce i giorni della settimana.
     * @return Lista non modificabile di sette date consecutive, da lunedì a domenica.
     * @see #contiene(LocalDate)
     */
    public List<LocalDate> getGiorni() {
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
    }
}
