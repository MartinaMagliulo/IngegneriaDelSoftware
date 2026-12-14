/**
 * @file PeriodoIndisponibilita.java
 * @brief Definisce la classe PeriodoIndisponibilita.
 * @author Federica Salerno
 * @date 14 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import it.unisa.diem.isitfree.util.Formati;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @brief Periodo temporaneo in cui un'aula non è disponibile (FI1.26, ED1.1).
 *
 * Rappresenta un intervallo chiuso di date `[dataInizio, dataFine]` (estremi
 * inclusi): in ogni giorno compreso tra `dataInizio` e `dataFine` l'aula non
 * è prenotabile, mentre le prenotazioni già esistenti non vengono cancellate
 * ma risultano temporaneamente sospese (in timeout).
 *
 * È un oggetto valore immutabile: dopo la creazione le date non cambiano.
 *
 * @invariant `dataInizio != null && dataFine != null`
 * @invariant `!dataFine.isBefore(dataInizio)`
 * @see Aula
 * @see DatiNonValidiException
 */
public class PeriodoIndisponibilita {

    /** @brief Nome del campo data di inizio nelle segnalazioni di errore. */
    public static final String CAMPO_DATA_INIZIO = "dataInizioIndisponibilita";

    /** @brief Nome del campo data di fine nelle segnalazioni di errore. */
    public static final String CAMPO_DATA_FINE = "dataFineIndisponibilita";

    /** @brief Motivo di errore per un campo obbligatorio mancante. */
    private static final String MOTIVO_OBBLIGATORIO = "campo obbligatorio";

    /** @brief Motivo di errore per una data di fine precedente alla data di inizio. */
    private static final String MOTIVO_ORDINE_DATE =
            "deve essere uguale o successiva alla data di inizio";

    private final LocalDate dataInizio;
    private final LocalDate dataFine;

    /**
     * @brief Crea un periodo di indisponibilità dopo aver verificato le date.
     *
     * @post Il periodo rispetta tutte le invarianti della classe.
     *
     * @param[in] dataInizio Primo giorno di indisponibilità (incluso).
     * @param[in] dataFine Ultimo giorno di indisponibilità (incluso).
     * @throws DatiNonValidiException se una data è `null` oppure `dataFine`
     *         precede `dataInizio`. L'eccezione riporta tutti i campi errati.
     */
    public PeriodoIndisponibilita(LocalDate dataInizio, LocalDate dataFine)
            throws DatiNonValidiException {
        Map<String, String> errori = new LinkedHashMap<>();
        if (dataInizio == null) {
            errori.put(CAMPO_DATA_INIZIO, MOTIVO_OBBLIGATORIO);
        }
        if (dataFine == null) {
            errori.put(CAMPO_DATA_FINE, MOTIVO_OBBLIGATORIO);
        }
        if (dataInizio != null && dataFine != null && dataFine.isBefore(dataInizio)) {
            errori.put(CAMPO_DATA_FINE, MOTIVO_ORDINE_DATE);
        }
        if (!errori.isEmpty()) {
            throw new DatiNonValidiException(errori);
        }
        this.dataInizio = dataInizio;
        this.dataFine = dataFine;
    }

    /**
     * @brief Restituisce il primo giorno di indisponibilità (incluso).
     * @return La data di inizio, mai `null`.
     */
    public LocalDate getDataInizio() {
        return dataInizio;
    }

    /**
     * @brief Restituisce l'ultimo giorno di indisponibilità (incluso).
     * @return La data di fine, mai `null` e mai precedente alla data di inizio.
     */
    public LocalDate getDataFine() {
        return dataFine;
    }

    /**
     * @brief Verifica se una data ricade nel periodo di indisponibilità (estremi inclusi).
     *
     * @pre `data != null`
     *
     * @param[in] data Data da controllare.
     * @return `true` se `dataInizio <= data <= dataFine`, `false` altrimenti.
     */
    public boolean contiene(LocalDate data) {
        return !data.isBefore(dataInizio) && !data.isAfter(dataFine);
    }

    /**
     * @brief Verifica se il periodo è scaduto rispetto alla data odierna (FI1.27).
     *
     * Il periodo termina al termine della giornata `dataFine`: è quindi scaduto
     * a partire dal giorno successivo (`oggi > dataFine`).
     *
     * @pre `oggi != null`
     *
     * @param[in] oggi Data di riferimento.
     * @return `true` se `dataFine` è precedente a `oggi`, `false` altrimenti.
     */
    public boolean scadutoRispettoA(LocalDate oggi) {
        return dataFine.isBefore(oggi);
    }

    /**
     * @brief Confronta due periodi per data di inizio e data di fine.
     *
     * @param[in] altro Oggetto da confrontare; può essere `null`.
     * @return `true` se `altro` è un PeriodoIndisponibilita con le stesse date.
     */
    @Override
    public boolean equals(Object altro) {
        if (this == altro) {
            return true;
        }
        if (altro == null || getClass() != altro.getClass()) {
            return false;
        }
        PeriodoIndisponibilita altroPeriodo = (PeriodoIndisponibilita) altro;
        return dataInizio.equals(altroPeriodo.dataInizio)
                && dataFine.equals(altroPeriodo.dataFine);
    }

    /**
     * @brief Calcola il codice hash coerente con equals().
     * @return Codice hash basato su `dataInizio` e `dataFine`.
     */
    @Override
    public int hashCode() {
        return Objects.hash(dataInizio, dataFine);
    }

    /**
     * @brief Rappresentazione testuale leggibile del periodo (`gg/mm/aaaa – gg/mm/aaaa`).
     * @return Le due date formattate.
     */
    @Override
    public String toString() {
        return Formati.data(dataInizio) + " – " + Formati.data(dataFine);
    }
}
