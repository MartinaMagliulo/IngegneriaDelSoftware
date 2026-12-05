/**
 * @file CriteriAule.java
 * @brief Definisce la classe CriteriAule.
 * @author Massimiliano Spadoni
 * @date 5 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import java.util.Set;

/**
 * @brief Criteri di ricerca delle aule impostati dall'Operatore.
 *
 * Ha un attributo per ogni criterio. Un criterio non impostato non filtra;
 * quelli impostati devono essere soddisfatti tutti insieme (FI1.14). Un
 * oggetto appena creato non ha criteri impostati e quindi accetta ogni aula.
 *
 * La stessa classe serve alla ricerca nella sezione Aule (UC4) e al filtro
 * delle aule libere (UC9): le regole FI1.19 e FI3.17 sulla capienza minima
 * hanno così una sola realizzazione.
 *
 * @invariant Se la capienza minima è impostata, è maggiore di zero.
 * @see Aula
 * @see Dotazione
 * @see Archivio#getAule()
 * @see Archivio#auleLibere(Intervallo)
 * @see it.unisa.diem.isitfree.util.ConfrontoTesti
 */
public class CriteriAule {

    private String nome;
    private String codice;
    private String edificio;
    private Integer piano;
    private Integer capienzaMinima;
    private Set<Dotazione> dotazioni;

    /**
     * @brief Crea un insieme di criteri vuoto.
     *
     * @post Nessun criterio è impostato: `soddisfa(aula)` è vero per ogni aula.
     */
    public CriteriAule() {
        // nessun criterio impostato: tutti gli attributi restano null
    }

    /**
     * @brief Imposta la ricerca per nome (FI1.8).
     *
     * @param[in] nome Testo che il nome dell'aula deve contenere
     *                 (corrispondenza parziale, senza distinguere maiuscole e
     *                 minuscole); `null` o vuoto per non filtrare per nome.
     * @see #getNome()
     * @see it.unisa.diem.isitfree.util.ConfrontoTesti#contiene(String, String)
     */
    public void setNome(String nome) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Imposta la ricerca per codice (FI1.9).
     *
     * @param[in] codice Codice che l'aula deve avere (corrispondenza esatta,
     *                   senza distinguere maiuscole e minuscole); `null` o
     *                   vuoto per non filtrare per codice.
     * @see #getCodice()
     * @see Aula#haCodice(String)
     */
    public void setCodice(String codice) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Imposta la ricerca per edificio (FI1.11).
     *
     * @param[in] edificio Edificio in cui l'aula deve trovarsi (corrispondenza
     *                     esatta, senza distinguere maiuscole e minuscole);
     *                     `null` o vuoto per non filtrare per edificio.
     * @see #getEdificio()
     * @see it.unisa.diem.isitfree.util.ConfrontoTesti#uguali(String, String)
     */
    public void setEdificio(String edificio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Imposta la ricerca per piano (FI1.17).
     *
     * @param[in] piano Piano a cui l'aula deve trovarsi; `null` per non
     *                  filtrare per piano.
     * @see #getPiano()
     */
    public void setPiano(Integer piano) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Imposta la capienza minima richiesta (FI1.10, FI3.2).
     *
     * @post Se `valore` è valido il criterio è impostato; se è sollevata
     *       l'eccezione il criterio resta com'era.
     *
     * @param[in] valore Numero minimo di posti; `null` per non filtrare per
     *                   capienza.
     * @throws DatiNonValidiException se `valore` non è `null` e non è maggiore
     *         di zero (FI1.19, FI3.17). Campo riportato: `capienzaMinima`.
     * @see #getCapienzaMinima()
     * @see DatiNonValidiException
     */
    public void setCapienzaMinima(Integer valore) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Imposta le dotazioni richieste (FI1.16, FI3.15).
     *
     * @post Modifiche successive all'insieme passato come parametro non hanno
     *       effetto sui criteri.
     *
     * @param[in] dotazioni Dotazioni che l'aula deve possedere tutte; `null` o
     *                      insieme vuoto per non filtrare per strumentazione.
     * @see #getDotazioni()
     * @see Aula#possiede(Set<Dotazione>)
     */
    public void setDotazioni(Set<Dotazione> dotazioni) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il testo cercato nel nome dell'aula.
     * @return Il testo impostato con setNome(), oppure `null` se il criterio non è
     *         impostato (un testo vuoto equivale a criterio non impostato).
     * @see #setNome(String)
     */
    public String getNome() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il codice cercato.
     * @return Il codice impostato con setCodice(), oppure `null` se il criterio non
     *         è impostato.
     * @see #setCodice(String)
     */
    public String getCodice() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'edificio cercato.
     * @return L'edificio impostato con setEdificio(), oppure `null` se il criterio
     *         non è impostato.
     * @see #setEdificio(String)
     */
    public String getEdificio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il piano cercato.
     * @return Il piano impostato con setPiano(), oppure `null` se il criterio non è
     *         impostato.
     * @see #setPiano(Integer)
     */
    public Integer getPiano() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la capienza minima richiesta.
     * @return Il numero minimo di posti, sempre maggiore di zero, oppure `null` se
     *         il criterio non è impostato.
     * @see #setCapienzaMinima(Integer)
     */
    public Integer getCapienzaMinima() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce le dotazioni richieste.
     * @return Insieme non modificabile e non vuoto delle dotazioni richieste,
     *         oppure `null` se il criterio non è impostato.
     * @see #setDotazioni(Set<Dotazione>)
     */
    public Set<Dotazione> getDotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se un'aula soddisfa tutti i criteri impostati (FI1.14).
     *
     * @pre `aula != null`
     * @post Né l'aula né i criteri sono modificati.
     *
     * @param[in] aula Aula da esaminare.
     * @return `true` se l'aula soddisfa ogni criterio impostato: nome che
     *         contiene il testo cercato, codice ed edificio uguali a quelli
     *         cercati, piano uguale, capienza maggiore o uguale alla minima,
     *         tutte le dotazioni richieste presenti. `true` se nessun criterio
     *         è impostato.
     * @see Aula#haCodice(String)
     * @see Aula#possiede(Set<Dotazione>)
     * @see it.unisa.diem.isitfree.util.ConfrontoTesti#contiene(String, String)
     */
    public boolean soddisfa(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
