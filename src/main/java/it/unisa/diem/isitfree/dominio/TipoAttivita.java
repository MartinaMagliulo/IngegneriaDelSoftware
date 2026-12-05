/**
 * @file TipoAttivita.java
 * @brief Definisce l'enumerazione TipoAttivita.
 * @author Massimiliano Spadoni
 * @date 5 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

/**
 * @brief Tipo di attività per cui un'aula è prenotata (FI3.5).
 *
 * L'elenco è chiuso e predefinito. Nel database è salvato il nome del valore
 * (es. `LEZIONE`), non l'etichetta: un nome già usato non va quindi cambiato.
 *
 * @see Prenotazione#getTipo()
 */
public enum TipoAttivita {

    /** @brief Lezione di un corso. */
    LEZIONE("Lezione"),

    /** @brief Prova d'esame. */
    ESAME("Esame"),

    /** @brief Seminario. */
    SEMINARIO("Seminario"),

    /** @brief Attività che non rientra nei tipi precedenti. */
    ALTRO("Altro");

    private final String etichetta;

    /**
     * @brief Associa al valore il nome da mostrare all'Operatore.
     *
     * @param[in] etichetta Nome in italiano del tipo di attività (NF12).
     * @see #getEtichetta()
     */
    TipoAttivita(String etichetta) {
        this.etichetta = etichetta;
    }

    /**
     * @brief Restituisce il nome del tipo di attività da mostrare all'Operatore.
     *
     * @return L'etichetta in italiano (NF12), es. `"Seminario"`.
     * @see Dotazione#getEtichetta()
     */
    public String getEtichetta() {
        return etichetta;
    }
}
