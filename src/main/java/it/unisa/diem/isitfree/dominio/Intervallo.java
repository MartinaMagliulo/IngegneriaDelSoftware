/**
 * @file Intervallo.java
 * @brief Definisce la classe Intervallo.
 * @author Massimiliano Spadoni
 * @date 10 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.dominio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @brief Data e fascia oraria di una prenotazione o di una ricerca di disponibilità.
 *
 * Raccoglie i tre valori che viaggiano sempre insieme (data, ora di inizio,
 * ora di fine) e le regole che li riguardano: validità (FI3.6),
 * sovrapposizione (FI3.14) e confronto con un istante (FI3.13, FI4.11, FI6.7).
 * Un intervallo inizia e finisce nella stessa giornata (ED3.1).
 *
 * È un oggetto valore immutabile: dopo la costruzione non cambia più. Per
 * ottenere lo stesso orario in un'altra data si usa conData().
 *
 * @invariant `data`, `oraInizio` e `oraFine` non sono `null` (FI3.16).
 * @invariant `oraFine` è successiva a `oraInizio` (FI3.6).
 * @see Prenotazione#getIntervallo()
 * @see Settimana
 * @see DatiNonValidiException
 */
public final class Intervallo {

    /** @brief Nome del campo data nelle segnalazioni di errore. */
    private static final String CAMPO_DATA = "data";

    /** @brief Nome del campo ora di inizio nelle segnalazioni di errore. */
    private static final String CAMPO_ORA_INIZIO = "oraInizio";

    /** @brief Nome del campo ora di fine nelle segnalazioni di errore. */
    private static final String CAMPO_ORA_FINE = "oraFine";

    /** @brief Motivo di errore per un valore mancante. */
    private static final String MOTIVO_OBBLIGATORIO = "campo obbligatorio";

    /** @brief Motivo di errore per un'ora di fine non successiva all'inizio. */
    private static final String MOTIVO_FINE_NON_SUCCESSIVA =
            "deve essere successiva all'ora di inizio";

    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;

    /**
     * @brief Crea un intervallo dopo aver controllato i dati.
     *
     * @post L'intervallo rispetta le invarianti della classe e non cambia più.
     *
     * @param[in] data Giorno dell'intervallo.
     * @param[in] oraInizio Ora di inizio.
     * @param[in] oraFine Ora di fine.
     * @throws DatiNonValidiException se uno dei tre valori è `null` (FI3.16)
     *         oppure `oraFine` non è successiva a `oraInizio` (FI3.6).
     *         L'eccezione riporta tutti i campi errati (`data`, `oraInizio`,
     *         `oraFine`).
     * @see #conData(LocalDate)
     * @see DatiNonValidiException
     */
    public Intervallo(LocalDate data, LocalTime oraInizio, LocalTime oraFine)
            throws DatiNonValidiException {
        Map<String, String> errori = new LinkedHashMap<>();
        if (data == null) {
            errori.put(CAMPO_DATA, MOTIVO_OBBLIGATORIO);
        }
        if (oraInizio == null) {
            errori.put(CAMPO_ORA_INIZIO, MOTIVO_OBBLIGATORIO);
        }
        if (oraFine == null) {
            errori.put(CAMPO_ORA_FINE, MOTIVO_OBBLIGATORIO);
        } else if (oraInizio != null && !oraFine.isAfter(oraInizio)) {
            errori.put(CAMPO_ORA_FINE, MOTIVO_FINE_NON_SUCCESSIVA);
        }
        if (!errori.isEmpty()) {
            throw new DatiNonValidiException(errori);
        }
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
    }

    /**
     * @brief Crea un intervallo con l'orario di un altro, già controllato, in un'altra data.
     *
     * Non ripete i controlli: l'orario di `modello` rispetta già le invarianti.
     *
     * @pre `data != null && modello != null`
     *
     * @param[in] data Giorno del nuovo intervallo.
     * @param[in] modello Intervallo da cui copiare ora di inizio e ora di fine.
     * @see #conData(LocalDate)
     */
    private Intervallo(LocalDate data, Intervallo modello) {
        this.data = data;
        this.oraInizio = modello.oraInizio;
        this.oraFine = modello.oraFine;
    }

    /**
     * @brief Restituisce il giorno dell'intervallo.
     * @return La data, mai `null`.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Restituisce l'ora di inizio.
     * @return L'ora di inizio, mai `null`.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Restituisce l'ora di fine.
     * @return L'ora di fine, sempre successiva all'ora di inizio.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Verifica se questo intervallo si sovrappone a un altro (FI3.14).
     *
     * È l'unica definizione di sovrapposizione dell'applicazione: la usano
     * l'inserimento, la modifica e la ricerca delle aule libere.
     *
     * @pre `altro != null`
     * @post Nessuno dei due intervalli è modificato.
     *
     * @param[in] altro Intervallo da confrontare con questo.
     * @return `true` se i due intervalli hanno la stessa data e l'inizio di
     *         ciascuno è precedente alla fine dell'altro; `false` altrimenti.
     *         Due intervalli contigui (es. 9:00-11:00 e 11:00-13:00) non si
     *         sovrappongono.
     * @see Prenotazione#inConflittoCon(Prenotazione)
     * @see Archivio#auleLibere(Intervallo)
     */
    public boolean siSovrappone(Intervallo altro) {
        return data.equals(altro.data)
                && oraInizio.isBefore(altro.oraFine)
                && altro.oraInizio.isBefore(oraFine);
    }

    /**
     * @brief Verifica se l'intervallo inizia prima di un istante.
     *
     * Con l'istante attuale come parametro dice se l'intervallo è già
     * iniziato o trascorso (FI3.13, FI4.11, FI6.7).
     *
     * @pre `istante != null`
     *
     * @param[in] istante Data e ora con cui confrontare l'inizio dell'intervallo.
     * @return `true` se data e ora di inizio sono precedenti a `istante`;
     *         `false` se coincidono con `istante` o sono successive.
     * @see Prenotazione#iniziataPrimaDi(LocalDateTime)
     */
    public boolean iniziaPrimaDi(LocalDateTime istante) {
        return LocalDateTime.of(data, oraInizio).isBefore(istante);
    }

    /**
     * @brief Crea un intervallo con lo stesso orario in un'altra data.
     *
     * Serve per generare le occorrenze di una serie (FI3.8).
     *
     * @pre `nuovaData != null`
     * @post Questo intervallo non è modificato.
     *
     * @param[in] nuovaData Data del nuovo intervallo.
     * @return Un nuovo intervallo con data `nuovaData` e le stesse ore di
     *         inizio e di fine di questo.
     * @see Serie#dateOccorrenze(LocalDate)
     */
    public Intervallo conData(LocalDate nuovaData) {
        return new Intervallo(nuovaData, this);
    }

    /**
     * @brief Confronta questo intervallo con un altro oggetto.
     *
     * Un intervallo è un oggetto valore: due intervalli sono uguali se hanno la
     * stessa data, la stessa ora di inizio e la stessa ora di fine.
     *
     * @param[in] altro Oggetto da confrontare; può essere `null`.
     * @return `true` se `altro` è un intervallo con stessa data, ora di inizio e
     *         ora di fine; `false` altrimenti, anche quando `altro` è `null` o di
     *         un'altra classe.
     * @see #siSovrappone(Intervallo)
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
        Intervallo i = (Intervallo) altro;
        return data.equals(i.data) && oraInizio.equals(i.oraInizio) && oraFine.equals(i.oraFine);
    }

    /**
     * @brief Calcola il codice hash, coerente con equals().
     *
     * @post Due oggetti uguali secondo equals() hanno lo stesso codice hash.
     *
     * @return Codice hash calcolato da data, ora di inizio e ora di fine.
     * @see #equals(Object)
     */
    @Override
    public int hashCode() {
        return Objects.hash(data, oraInizio, oraFine);
    }
}
