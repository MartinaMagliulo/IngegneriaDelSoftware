/**
 * @file FiltroPrenotazioni.java
 * @brief Definisce la classe FiltroPrenotazioni.
 * @author Massimiliano Spadoni
 * @date 10 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.dominio;

import it.unisa.diem.isitfree.util.ConfrontoTesti;

/**
 * @brief Filtri sulle prenotazioni impostati dall'Operatore.
 *
 * Un filtro non impostato non esclude nulla; quelli impostati devono essere
 * soddisfatti tutti insieme (FI4.10). Un oggetto appena creato non ha filtri
 * impostati e quindi accetta ogni prenotazione.
 *
 * La vista tabellare e la vista calendario usano lo stesso oggetto: i filtri
 * impostati in una valgono anche nell'altra (FI4.15).
 *
 * @see Prenotazione
 * @see Aula
 * @see Docente
 * @see Settimana
 * @see Archivio#getPrenotazioni()
 */
public class FiltroPrenotazioni {

    private Aula aula;
    private Docente docente;
    private String denominazione;

    /**
     * @brief Crea un filtro vuoto.
     *
     * @post Nessun filtro è impostato: `soddisfa(p)` è vero per ogni prenotazione.
     */
    public FiltroPrenotazioni() {
        // nessun filtro impostato: tutti gli attributi restano null
    }

    /**
     * @brief Imposta il filtro per aula (FI4.2).
     *
     * @param[in] aula Aula di cui mostrare le prenotazioni; `null` per non
     *                 filtrare per aula.
     * @see #getAula()
     */
    public void setAula(Aula aula) {
        this.aula = aula;
    }

    /**
     * @brief Imposta il filtro per docente (FI4.3).
     *
     * @param[in] docente Docente di cui mostrare le prenotazioni; `null` per
     *                    non filtrare per docente.
     * @see #getDocente()
     */
    public void setDocente(Docente docente) {
        this.docente = docente;
    }

    /**
     * @brief Imposta il filtro per denominazione dell'attività (FI4.4).
     *
     * @param[in] denominazione Testo che la denominazione deve contenere
     *                          (corrispondenza parziale, senza distinguere
     *                          maiuscole e minuscole); `null` o vuoto per non
     *                          filtrare per denominazione.
     * @see #getDenominazione()
     * @see it.unisa.diem.isitfree.util.ConfrontoTesti#contiene(String, String)
     */
    public void setDenominazione(String denominazione) {
        this.denominazione = ConfrontoTesti.vuoto(denominazione) ? null : denominazione;
    }

    /**
     * @brief Restituisce l'aula di cui mostrare le prenotazioni.
     * @return L'aula impostata con setAula(), oppure `null` se il filtro non è
     *         impostato.
     * @see #setAula(Aula)
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce il docente di cui mostrare le prenotazioni.
     * @return Il docente impostato con setDocente(), oppure `null` se il filtro
     *         non è impostato.
     * @see #setDocente(Docente)
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce il testo cercato nella denominazione.
     * @return Il testo impostato con setDenominazione(), oppure `null` se il
     *         filtro non è impostato (un testo vuoto equivale a filtro non impostato).
     * @see #setDenominazione(String)
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Verifica se una prenotazione soddisfa tutti i filtri impostati (FI4.10).
     *
     * @pre `p != null`
     * @post Né la prenotazione né il filtro sono modificati.
     *
     * @param[in] p Prenotazione da esaminare.
     * @return `true` se la prenotazione è nell'aula indicata, ha il docente
     *         indicato e la sua denominazione contiene il testo cercato,
     *         considerando solo i filtri impostati; `true` se nessun filtro è
     *         impostato.
     * @see Prenotazione#getAula()
     * @see Prenotazione#getDocente()
     * @see Prenotazione#getDenominazione()
     */
    public boolean soddisfa(Prenotazione p) {
        return (aula == null || aula.equals(p.getAula()))
                && (docente == null || docente.equals(p.getDocente()))
                && (denominazione == null
                        || ConfrontoTesti.contiene(p.getDenominazione(), denominazione));
    }
}
