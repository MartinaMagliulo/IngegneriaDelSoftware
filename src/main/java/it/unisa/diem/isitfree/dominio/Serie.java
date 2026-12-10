/**
 * @file Serie.java
 * @brief Definisce la classe Serie.
 * @author Massimiliano Spadoni
 * @date 10 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.dominio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * @brief Dati comuni alle occorrenze di una prenotazione ricorrente (ED3.2).
 *
 * Una prenotazione ricorrente è un insieme di oggetti Prenotazione collegati
 * alla stessa Serie. La serie contiene l'identificativo comune e la data di
 * termine, e sa calcolare le date delle occorrenze: una per settimana, nello
 * stesso giorno della settimana della data iniziale (FI3.7, FI3.8).
 *
 * È un oggetto immutabile.
 *
 * @invariant `id` e `dataTermine` non sono `null`.
 * @see Prenotazione#getSerie()
 * @see Intervallo#conData(LocalDate)
 * @see DatiNonValidiException
 */
public class Serie {

    /** @brief Nome del campo data di termine nelle segnalazioni di errore. */
    private static final String CAMPO_DATA_TERMINE = "dataTermine";

    /** @brief Motivo di errore per un valore mancante. */
    private static final String MOTIVO_OBBLIGATORIO = "campo obbligatorio";

    /** @brief Messaggio dell'eccezione sollevata da dateOccorrenze(). */
    private static final String MESSAGGIO_DATA_INIZIALE_NON_VALIDA =
            "La data iniziale manca o è successiva alla data di termine";

    private final UUID id;
    private final LocalDate dataTermine;

    /**
     * @brief Crea una nuova serie con un identificativo generato dall'applicazione.
     *
     * @post `getId()` è diverso da quello di ogni altra serie.
     *
     * @param[in] dataTermine Ultimo giorno in cui può cadere un'occorrenza.
     * @throws DatiNonValidiException se `dataTermine` è `null`, cioè la
     *         ricorrenza è attiva ma la data di termine non è indicata
     *         (FI3.7, FI3.16). Campo riportato: `dataTermine`.
     * @see Serie#Serie(UUID, LocalDate)
     */
    public Serie(LocalDate dataTermine) throws DatiNonValidiException {
        this(UUID.randomUUID(), dataTermine);
    }

    /**
     * @brief Ricrea una serie già esistente, con il suo identificativo.
     *
     * Serve a chi rilegge l'archivio dal database (ED4.1).
     *
     * @pre `id != null`
     * @post `getId().equals(id)`
     *
     * @param[in] id Identificativo della serie.
     * @param[in] dataTermine Ultimo giorno in cui può cadere un'occorrenza.
     * @throws DatiNonValidiException se `dataTermine` è `null`.
     * @see Serie#Serie(LocalDate)
     */
    public Serie(UUID id, LocalDate dataTermine) throws DatiNonValidiException {
        if (dataTermine == null) {
            throw new DatiNonValidiException(CAMPO_DATA_TERMINE, MOTIVO_OBBLIGATORIO);
        }
        this.id = id;
        this.dataTermine = dataTermine;
    }

    /**
     * @brief Restituisce l'identificativo della serie.
     * @return L'identificativo, comune a tutte le occorrenze (ED3.2).
     */
    public UUID getId() {
        return id;
    }

    /**
     * @brief Restituisce la data di termine della ricorrenza.
     * @return La data di termine, mai `null`.
     * @see #dateOccorrenze(LocalDate)
     */
    public LocalDate getDataTermine() {
        return dataTermine;
    }

    /**
     * @brief Calcola le date delle occorrenze a partire da una data iniziale (FI3.8).
     *
     * Esempio: con data iniziale martedì 01/12/2026 e termine 20/12/2026 le
     * date sono 01/12, 08/12 e 15/12. Se il termine coincide con la data
     * iniziale il risultato contiene solo quella data (FI3.9).
     *
     * @pre `dataIniziale != null` e `dataIniziale` non è successiva a
     *      `getDataTermine()`. Il controllo della regola FI3.9 sui dati
     *      dell'Operatore spetta a chi chiama.
     * @post Il risultato contiene almeno una data; la prima è `dataIniziale`;
     *       ogni data successiva dista 7 giorni dalla precedente; nessuna data
     *       è successiva a `getDataTermine()`; la data di termine è inclusa se
     *       cade nello stesso giorno della settimana di `dataIniziale`.
     *
     * @param[in] dataIniziale Data della prima occorrenza.
     * @return Le date delle occorrenze, in ordine crescente.
     * @throws IllegalArgumentException se la precondizione non è rispettata.
     * @see #getDataTermine()
     * @see Intervallo#conData(LocalDate)
     */
    public List<LocalDate> dateOccorrenze(LocalDate dataIniziale) {
        if (dataIniziale == null || dataIniziale.isAfter(dataTermine)) {
            throw new IllegalArgumentException(MESSAGGIO_DATA_INIZIALE_NON_VALIDA);
        }
        List<LocalDate> date = new ArrayList<>();
        LocalDate giorno = dataIniziale;
        while (!giorno.isAfter(dataTermine)) {
            date.add(giorno);
            giorno = giorno.plusWeeks(1);
        }
        return date;
    }

    /**
     * @brief Confronta questa serie con un altro oggetto.
     *
     * Due oggetti rappresentano la stessa serie se hanno lo stesso
     * identificativo (ED3.2): è così che si riconoscono le occorrenze di una
     * stessa prenotazione ricorrente (FI4.6).
     *
     * @param[in] altro Oggetto da confrontare; può essere `null`.
     * @return `true` se `altro` è una serie con lo stesso identificativo; `false`
     *         altrimenti, anche quando `altro` è `null` o di un'altra classe.
     * @see #getId()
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
        return id.equals(((Serie) altro).id);
    }

    /**
     * @brief Calcola il codice hash, coerente con equals().
     *
     * @post Due oggetti uguali secondo equals() hanno lo stesso codice hash.
     *
     * @return Codice hash calcolato dal solo identificativo.
     * @see #equals(Object)
     */
    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
