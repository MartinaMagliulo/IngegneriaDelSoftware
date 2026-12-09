/**
 * @file ConfrontoTesti.java
 * @brief Definisce la classe di utilità ConfrontoTesti.
 * @author Federica Salerno
 * @date 9 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.util;

import java.util.Locale;

/**
 * @brief Regole di confronto tra testi usate in tutta l'applicazione.
 *
 * I requisiti prevedono due soli tipi di confronto: l'uguaglianza senza
 * distinzione tra maiuscole e minuscole (FI1.2, FI1.9, FI1.11, FI2.2, FI2.9) e
 * la corrispondenza parziale (FI1.8, FI2.8, FI2.10, FI4.4). Sono definiti qui
 * una volta sola e richiamati dalle entità e dai criteri di ricerca.
 *
 * In tutti i confronti gli spazi iniziali e finali non sono significativi.
 * Maiuscole e minuscole sono rese uguali con le regole di `Locale.ROOT`, così il
 * risultato non dipende dalla lingua del sistema.
 *
 * La classe non ha stato e non può essere istanziata: offre solo metodi statici.
 *
 * @see Formati
 */
public final class ConfrontoTesti {

    /**
     * @brief Costruttore privato: la classe non deve essere istanziata.
     */
    private ConfrontoTesti() {
        throw new UnsupportedOperationException("Classe di utilità: non istanziabile");
    }

    /**
     * @brief Porta un testo nella forma usata per i confronti.
     *
     * @pre `testo != null`
     *
     * @param[in] testo Testo da normalizzare.
     * @return Il testo senza spazi iniziali e finali, in minuscolo.
     */
    private static String normalizza(String testo) {
        return testo.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * @brief Verifica se due testi sono uguali senza distinguere maiuscole e minuscole.
     *
     * Esempio: `uguali("A1", " a1 ")` restituisce `true`.
     *
     * @pre `a != null && b != null`
     * @post I due testi non sono modificati.
     *
     * @param[in] a Primo testo.
     * @param[in] b Secondo testo.
     * @return `true` se i due testi, tolti gli spazi iniziali e finali, sono
     *         uguali ignorando la differenza tra maiuscole e minuscole.
     * @see #contiene(String, String)
     */
    public static boolean uguali(String a, String b) {
        return normalizza(a).equals(normalizza(b));
    }

    /**
     * @brief Verifica se un testo ne contiene un altro (corrispondenza parziale).
     *
     * Il confronto non distingue maiuscole e minuscole.
     * Esempio: `contiene("Aula Magna", "magn")` restituisce `true`.
     *
     * @pre `testo != null && parte != null`
     * @post I due testi non sono modificati.
     *
     * @param[in] testo Testo in cui cercare.
     * @param[in] parte Testo da cercare.
     * @return `true` se `parte`, tolti gli spazi iniziali e finali, compare
     *         all'interno di `testo`; `true` anche se `parte` è vuota.
     * @see #uguali(String, String)
     */
    public static boolean contiene(String testo, String parte) {
        return normalizza(testo).contains(normalizza(parte));
    }

    /**
     * @brief Verifica se un testo è assente o privo di contenuto.
     *
     * È usato per riconoscere i campi obbligatori non compilati
     * (FI1.3, FI2.11, FI3.16) e i criteri di ricerca non impostati.
     *
     * @param[in] testo Testo da esaminare; può essere `null`.
     * @return `true` se `testo` è `null`, è la stringa vuota oppure contiene
     *         solo spazi; `false` altrimenti.
     * @see #uguali(String, String)
     */
    public static boolean vuoto(String testo) {
        return testo == null || testo.trim().isEmpty();
    }
}
