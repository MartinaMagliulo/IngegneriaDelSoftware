/**
 * @file Dotazione.java
 * @brief Definisce l'enumerazione Dotazione.
 * @author Massimiliano Spadoni
 * @date 5 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

/**
 * @brief Dotazione che può far parte della strumentazione di un'aula (ED1.2).
 *
 * L'elenco è chiuso e predefinito. Aule, criteri di ricerca, moduli e messaggi
 * trattano le dotazioni come un insieme e non nominano mai i singoli valori:
 * per aggiungere una dotazione basta aggiungere un valore a questa enumerazione.
 *
 * Nel database è salvato il nome del valore (es. `PRESE_ELETTRICHE`), non
 * l'etichetta: un nome già usato non va quindi cambiato.
 *
 * @see Aula#getDotazioni()
 * @see CriteriAule#setDotazioni(Set<Dotazione>)
 */
public enum Dotazione {

    /** @brief Proiettore. */
    PROIETTORE("Proiettore"),

    /** @brief Prese elettriche ai banchi. */
    PRESE_ELETTRICHE("Prese elettriche ai banchi"),

    /** @brief Computer. */
    COMPUTER("Computer"),

    /** @brief Lavagna interattiva. */
    LAVAGNA_INTERATTIVA("Lavagna interattiva"),

    /** @brief Impianto audio. */
    IMPIANTO_AUDIO("Impianto audio");

    private final String etichetta;

    /**
     * @brief Associa al valore il nome da mostrare all'Operatore.
     *
     * @param[in] etichetta Nome in italiano della dotazione (NF12).
     * @see #getEtichetta()
     */
    Dotazione(String etichetta) {
        this.etichetta = etichetta;
    }

    /**
     * @brief Restituisce il nome della dotazione da mostrare all'Operatore.
     *
     * @return L'etichetta in italiano (NF12), es. `"Lavagna interattiva"`.
     * @see TipoAttivita#getEtichetta()
     */
    public String getEtichetta() {
        return etichetta;
    }
}
