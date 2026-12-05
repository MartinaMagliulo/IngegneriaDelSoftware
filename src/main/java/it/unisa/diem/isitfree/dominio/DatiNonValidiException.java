/**
 * @file DatiNonValidiException.java
 * @brief Definisce l'eccezione DatiNonValidiException.
 * @author Massimiliano Spadoni
 * @date 5 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @brief Segnala che i dati forniti dall'Operatore non rispettano una regola.
 *
 * È sollevata dai costruttori del dominio (campo vuoto o non valido), dai
 * criteri di ricerca (capienza minima non valida) e dai gestori (chiave già
 * presente, data trascorsa, data di termine precedente alla data iniziale).
 *
 * Per ogni campo errato riporta il motivo, così il modulo può indicare
 * all'Operatore che cosa correggere (IU2.2). Il nome del campo coincide con il
 * nome dell'attributo a cui si riferisce: `codice`, `nome`, `edificio`,
 * `capienza`, `email`, `cognome`, `aula`, `docente`, `tipo`, `denominazione`,
 * `data`, `oraInizio`, `oraFine`, `dataTermine`, `capienzaMinima`.
 *
 * È un'eccezione controllata: chi chiama un'operazione che può sollevarla è
 * obbligato a gestirla.
 *
 * @invariant `getErrori()` contiene almeno una voce.
 * @see Aula
 * @see Docente
 * @see Prenotazione
 * @see Intervallo
 * @see Serie
 * @see CriteriAule#setCapienzaMinima(Integer)
 */
public class DatiNonValidiException extends Exception {

    private static final long serialVersionUID = 1L;

    private final Map<String, String> errori;

    /**
     * @brief Crea l'eccezione per un solo campo errato.
     *
     * @pre `campo != null && motivo != null`
     * @post `getErrori()` contiene la sola voce `campo -> motivo`.
     *
     * @param[in] campo Nome del campo errato (es. `"capienza"`).
     * @param[in] motivo Spiegazione da mostrare all'Operatore
     *                   (es. `"inserire un numero intero maggiore di zero"`).
     * @see DatiNonValidiException#DatiNonValidiException(Map<String, String>)
     */
    public DatiNonValidiException(String campo, String motivo) {
        super(campo + ": " + motivo);
        Map<String, String> voci = new LinkedHashMap<>();
        voci.put(campo, motivo);
        this.errori = Collections.unmodifiableMap(voci);
    }

    /**
     * @brief Crea l'eccezione per più campi errati.
     *
     * @pre `errori != null && !errori.isEmpty()`
     * @post `getErrori()` contiene le stesse voci di `errori`, nello stesso
     *       ordine; modifiche successive a `errori` non hanno effetto
     *       sull'eccezione.
     *
     * @param[in] errori Per ogni campo errato (chiave), il motivo (valore).
     * @see DatiNonValidiException#DatiNonValidiException(String, String)
     */
    public DatiNonValidiException(Map<String, String> errori) {
        super(errori.toString());
        this.errori = Collections.unmodifiableMap(new LinkedHashMap<>(errori));
    }

    /**
     * @brief Restituisce i campi errati con il relativo motivo.
     *
     * @return Mappa non modificabile: nome del campo -> motivo.
     */
    public Map<String, String> getErrori() {
        return errori;
    }
}
