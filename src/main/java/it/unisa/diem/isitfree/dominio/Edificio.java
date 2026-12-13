/**
 * @file Edificio.java
 * @brief Definisce la classe Edificio.
 * @author Massimiliano Spadoni
 * @date 13 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import it.unisa.diem.isitfree.util.ConfrontoTesti;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * @brief Edificio del dipartimento in cui si trovano le aule (ED1.3).
 *
 * Gli edifici formano un elenco fisso, salvato nel database: l'Operatore li
 * sceglie nel modulo dell'aula ma non li crea né li modifica (IU2.5). Per
 * questo la classe è immutabile e il costruttore rifiuta i dati non validi
 * con IllegalArgumentException, come una precondizione: i dati arrivano dal
 * database, mai dall'Operatore.
 *
 * I piani di un edificio sono numerati in modo consecutivo a partire dal più
 * basso: con 4 piani e piano più basso -1 i piani sono -1, 0, 1 e 2
 * (0 è il piano terra, i numeri negativi sono i piani interrati).
 *
 * @invariant `codice` non è vuoto e non ha spazi iniziali o finali.
 * @invariant `numeroPiani > 0`.
 * @invariant Nessun dato cambia dopo la costruzione.
 * @see Aula#getEdificio()
 * @see Aula#getPiano()
 */
public class Edificio {

    /** @brief Messaggio dell'eccezione per un edificio con dati non validi. */
    private static final String MESSAGGIO_EDIFICIO_NON_VALIDO =
            "Un edificio richiede un codice non vuoto e almeno un piano";

    private final String codice;
    private final int numeroPiani;
    private final int pianoMinimo;

    /**
     * @brief Crea un edificio.
     *
     * @pre `codice` non è vuoto e `numeroPiani > 0`.
     * @post L'edificio rispetta le invarianti della classe.
     *
     * @param[in] codice Codice dell'edificio (es. `"E1"`); gli spazi iniziali
     *                   e finali sono tolti.
     * @param[in] numeroPiani Numero dei piani dell'edificio.
     * @param[in] pianoMinimo Piano più basso (es. -1 per un piano interrato,
     *                        0 se l'edificio parte dal piano terra).
     * @throws IllegalArgumentException se la precondizione non è rispettata.
     */
    public Edificio(String codice, int numeroPiani, int pianoMinimo) {
        if (ConfrontoTesti.vuoto(codice) || numeroPiani <= 0) {
            throw new IllegalArgumentException(MESSAGGIO_EDIFICIO_NON_VALIDO);
        }
        this.codice = codice.trim();
        this.numeroPiani = numeroPiani;
        this.pianoMinimo = pianoMinimo;
    }

    /**
     * @brief Restituisce il codice dell'edificio.
     * @return Il codice, mai vuoto.
     * @see #haCodice(String)
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il numero dei piani dell'edificio.
     * @return Il numero dei piani, sempre maggiore di zero.
     */
    public int getNumeroPiani() {
        return numeroPiani;
    }

    /**
     * @brief Restituisce il piano più basso dell'edificio.
     * @return Il piano più basso (negativo se l'edificio ha piani interrati).
     * @see #getPianoMassimo()
     */
    public int getPianoMinimo() {
        return pianoMinimo;
    }

    /**
     * @brief Restituisce il piano più alto dell'edificio.
     * @return `getPianoMinimo() + getNumeroPiani() - 1`.
     * @see #getPianoMinimo()
     */
    public int getPianoMassimo() {
        return pianoMinimo + numeroPiani - 1;
    }

    /**
     * @brief Restituisce i piani dell'edificio, dal più basso al più alto (IU2.6).
     *
     * @post La lista contiene `getNumeroPiani()` numeri consecutivi.
     *
     * @return Lista non modificabile dei piani (es. `[-1, 0, 1, 2]`).
     * @see #haPiano(int)
     */
    public List<Integer> getPiani() {
        List<Integer> piani = new ArrayList<>();
        for (int piano = pianoMinimo; piano <= getPianoMassimo(); piano++) {
            piani.add(piano);
        }
        return Collections.unmodifiableList(piani);
    }

    /**
     * @brief Verifica se un piano appartiene all'edificio (FI1.23).
     *
     * @param[in] piano Piano da controllare.
     * @return `true` se `piano` è compreso tra il piano più basso e il più alto.
     * @see #getPiani()
     */
    public boolean haPiano(int piano) {
        return piano >= pianoMinimo && piano <= getPianoMassimo();
    }

    /**
     * @brief Verifica se l'edificio ha il codice indicato.
     *
     * Il confronto non distingue maiuscole e minuscole e ignora gli spazi
     * iniziali e finali, come la ricerca delle aule per edificio (FI1.11).
     *
     * @pre `codice != null`
     *
     * @param[in] codice Codice da confrontare.
     * @return `true` se i due codici coincidono, `false` altrimenti.
     * @see it.unisa.diem.isitfree.util.ConfrontoTesti#uguali(String, String)
     */
    public boolean haCodice(String codice) {
        return ConfrontoTesti.uguali(this.codice, codice);
    }

    /**
     * @brief Confronta questo edificio con un altro oggetto.
     *
     * Due oggetti rappresentano lo stesso edificio se hanno lo stesso codice,
     * senza distinguere maiuscole e minuscole.
     *
     * @param[in] altro Oggetto da confrontare; può essere `null`.
     * @return `true` se `altro` è un edificio con lo stesso codice.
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
        return haCodice(((Edificio) altro).codice);
    }

    /**
     * @brief Calcola il codice hash, coerente con equals().
     *
     * @return Codice hash calcolato dal solo codice, senza distinguere
     *         maiuscole e minuscole.
     * @see #equals(Object)
     */
    @Override
    public int hashCode() {
        return codice.toLowerCase(Locale.ROOT).hashCode();
    }
}
