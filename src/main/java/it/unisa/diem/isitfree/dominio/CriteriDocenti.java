/**
 * @file CriteriDocenti.java
 * @brief Definisce la classe CriteriDocenti.
 * @author Massimiliano Spadoni
 * @date 5 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

/**
 * @brief Criteri di ricerca dei docenti impostati dall'Operatore.
 *
 * Un criterio non impostato non filtra; quelli impostati devono essere
 * soddisfatti tutti insieme (FI2.12). Un oggetto appena creato non ha criteri
 * impostati e quindi accetta ogni docente.
 *
 * @see Docente
 * @see Archivio#getDocenti()
 * @see it.unisa.diem.isitfree.util.ConfrontoTesti
 */
public class CriteriDocenti {

    private String cognome;
    private String nome;
    private String email;

    /**
     * @brief Crea un insieme di criteri vuoto.
     *
     * @post Nessun criterio è impostato: `soddisfa(docente)` è vero per ogni docente.
     */
    public CriteriDocenti() {
        // nessun criterio impostato: tutti gli attributi restano null
    }

    /**
     * @brief Imposta la ricerca per cognome (FI2.8).
     *
     * @param[in] cognome Testo che il cognome deve contenere (corrispondenza
     *                    parziale, senza distinguere maiuscole e minuscole);
     *                    `null` o vuoto per non filtrare per cognome.
     * @see #getCognome()
     * @see it.unisa.diem.isitfree.util.ConfrontoTesti#contiene(String, String)
     */
    public void setCognome(String cognome) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Imposta la ricerca per nome (FI2.10).
     *
     * @param[in] nome Testo che il nome deve contenere (corrispondenza
     *                 parziale, senza distinguere maiuscole e minuscole);
     *                 `null` o vuoto per non filtrare per nome.
     * @see #getNome()
     * @see it.unisa.diem.isitfree.util.ConfrontoTesti#contiene(String, String)
     */
    public void setNome(String nome) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Imposta la ricerca per indirizzo e-mail (FI2.9).
     *
     * @param[in] email Indirizzo che il docente deve avere (corrispondenza
     *                  esatta, senza distinguere maiuscole e minuscole);
     *                  `null` o vuoto per non filtrare per e-mail.
     * @see #getEmail()
     * @see Docente#haEmail(String)
     */
    public void setEmail(String email) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il testo cercato nel cognome.
     * @return Il testo impostato con setCognome(), oppure `null` se il criterio non
     *         è impostato (un testo vuoto equivale a criterio non impostato).
     * @see #setCognome(String)
     */
    public String getCognome() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il testo cercato nel nome.
     * @return Il testo impostato con setNome(), oppure `null` se il criterio non è
     *         impostato.
     * @see #setNome(String)
     */
    public String getNome() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'indirizzo e-mail cercato.
     * @return L'indirizzo impostato con setEmail(), oppure `null` se il criterio
     *         non è impostato.
     * @see #setEmail(String)
     */
    public String getEmail() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se un docente soddisfa tutti i criteri impostati (FI2.12).
     *
     * @pre `docente != null`
     * @post Né il docente né i criteri sono modificati.
     *
     * @param[in] docente Docente da esaminare.
     * @return `true` se il docente soddisfa ogni criterio impostato; `true`
     *         se nessun criterio è impostato.
     * @see Docente#haEmail(String)
     * @see it.unisa.diem.isitfree.util.ConfrontoTesti#contiene(String, String)
     */
    public boolean soddisfa(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
