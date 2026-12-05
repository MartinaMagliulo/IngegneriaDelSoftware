/**
 * @file Prenotazione.java
 * @brief Definisce la classe Prenotazione.
 * @author Massimiliano Spadoni
 * @date 5 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * @brief Prenotazione di un'aula per un'attività in una data e fascia oraria (ED3.1).
 *
 * Collega un'Aula, un Docente responsabile, un TipoAttivita e un Intervallo.
 * Se è un'occorrenza di una prenotazione ricorrente è collegata anche a una
 * Serie; non esiste una sottoclasse per le prenotazioni ricorrenti.
 *
 * L'identificativo è generato dall'applicazione alla creazione dell'oggetto e
 * non cambia. Gli altri dati si modificano solo con aggiornaDa(), a partire da
 * una seconda Prenotazione (la "candidata") con lo stesso identificativo.
 *
 * @invariant `id`, `aula`, `docente`, `tipo` e `intervallo` non sono `null` (FI3.16).
 * @invariant `denominazione` non è vuota (FI3.16).
 * @invariant `id` e la serie di appartenenza non cambiano per tutta la vita
 *            dell'oggetto (FI4.9).
 * @see Aula
 * @see Docente
 * @see TipoAttivita
 * @see Intervallo
 * @see Serie
 * @see Archivio
 * @see DatiNonValidiException
 */
public class Prenotazione implements Comparable<Prenotazione> {

    private final UUID id;
    private Aula aula;
    private Docente docente;
    private TipoAttivita tipo;
    private String denominazione;
    private Intervallo intervallo;
    private final Serie serie;

    /**
     * @brief Crea una nuova prenotazione con un identificativo generato dall'applicazione.
     *
     * @pre `intervallo != null` (se data od orari mancano, l'errore è già
     *      stato segnalato dal costruttore di Intervallo).
     * @post La prenotazione rispetta le invarianti della classe.
     * @post `getId()` è diverso da quello di ogni altra prenotazione.
     * @post `inSerie() == (serie != null)`
     *
     * @param[in] aula Aula prenotata.
     * @param[in] docente Docente responsabile.
     * @param[in] tipo Tipo di attività.
     * @param[in] denominazione Denominazione dell'attività (es. nome del corso).
     * @param[in] intervallo Data e fascia oraria.
     * @param[in] serie Serie di cui la prenotazione è un'occorrenza, oppure
     *                  `null` per una prenotazione singola.
     * @throws DatiNonValidiException se `aula`, `docente` o `tipo` sono `null`
     *         (non selezionati) oppure `denominazione` è vuota (FI3.16).
     *         L'eccezione riporta tutti i campi errati.
     * @see Prenotazione#Prenotazione(UUID, Aula, Docente, TipoAttivita, String, Intervallo, Serie)
     * @see DatiNonValidiException
     */
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipo, String denominazione,
            Intervallo intervallo, Serie serie) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Crea una prenotazione con un identificativo già assegnato.
     *
     * Serve in due casi: per costruire la candidata di una modifica, che deve
     * avere lo stesso identificativo dell'originale (FI4.8), e per ricreare le
     * prenotazioni rilette dal database (ED4.1). I controlli sono gli stessi
     * dell'altro costruttore.
     *
     * @pre `id != null && intervallo != null`
     * @post La prenotazione rispetta le invarianti della classe.
     * @post `getId().equals(id)`
     *
     * @param[in] id Identificativo della prenotazione.
     * @param[in] aula Aula prenotata.
     * @param[in] docente Docente responsabile.
     * @param[in] tipo Tipo di attività.
     * @param[in] denominazione Denominazione dell'attività.
     * @param[in] intervallo Data e fascia oraria.
     * @param[in] serie Serie di appartenenza, oppure `null`.
     * @throws DatiNonValidiException se `aula`, `docente` o `tipo` sono `null`
     *         oppure `denominazione` è vuota (FI3.16).
     * @see Prenotazione#Prenotazione(Aula, Docente, TipoAttivita, String, Intervallo, Serie)
     * @see #aggiornaDa(Prenotazione)
     */
    public Prenotazione(UUID id, Aula aula, Docente docente, TipoAttivita tipo,
            String denominazione, Intervallo intervallo, Serie serie)
            throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'identificativo della prenotazione.
     * @return L'identificativo univoco (ED3.1).
     */
    public UUID getId() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'aula prenotata.
     * @return L'aula, mai `null`.
     * @see Aula
     */
    public Aula getAula() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il docente responsabile.
     * @return Il docente, mai `null`.
     * @see Docente
     */
    public Docente getDocente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il tipo di attività.
     * @return Il tipo di attività, mai `null`.
     * @see TipoAttivita
     */
    public TipoAttivita getTipo() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     * @return La denominazione, mai vuota.
     */
    public String getDenominazione() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce data e fascia oraria della prenotazione.
     * @return L'intervallo, mai `null`.
     * @see Intervallo
     */
    public Intervallo getIntervallo() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la serie di cui la prenotazione è un'occorrenza.
     * @return La serie, oppure un risultato vuoto per una prenotazione singola.
     * @see Serie
     * @see #inSerie()
     */
    public Optional<Serie> getSerie() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Dice se la prenotazione è un'occorrenza di una serie ricorrente.
     *
     * L'interfaccia grafica lo usa per scegliere quale conferma chiedere
     * prima di una cancellazione (IU4.2).
     *
     * @return `true` se la prenotazione appartiene a una serie, `false` se è singola.
     * @see #getSerie()
     */
    public boolean inSerie() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se questa prenotazione è in conflitto con un'altra (FI3.10, FI3.11).
     *
     * Una prenotazione non è mai in conflitto con se stessa: per questo, in
     * una modifica, la candidata (che ha lo stesso identificativo
     * dell'originale) non risulta in conflitto con l'originale (FI4.8).
     *
     * @pre `altra != null`
     * @post Nessuna delle due prenotazioni è modificata.
     *
     * @param[in] altra Prenotazione da confrontare con questa.
     * @return `true` se le due prenotazioni hanno identificativi diversi, i
     *         loro intervalli si sovrappongono e hanno la stessa aula (stesso
     *         codice) oppure lo stesso docente (stessa e-mail); `false`
     *         altrimenti.
     * @see Intervallo#siSovrappone(Intervallo)
     * @see Archivio#conflittiCon(Prenotazione)
     */
    public boolean inConflittoCon(Prenotazione altra) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se la prenotazione è iniziata prima di un istante.
     *
     * Con l'istante attuale come parametro dice se la prenotazione è già
     * iniziata o passata (FI4.11, FI6.7).
     *
     * @pre `istante != null`
     *
     * @param[in] istante Data e ora di riferimento.
     * @return `true` se data e ora di inizio sono precedenti a `istante`.
     * @see Intervallo#iniziaPrimaDi(LocalDateTime)
     * @see #getIntervallo()
     */
    public boolean iniziataPrimaDi(LocalDateTime istante) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Copia in questa prenotazione i dati di una prenotazione già validata.
     *
     * È l'unico modo per modificare una prenotazione (FI4.7).
     *
     * @pre `aggiornata != null && aggiornata.getId().equals(getId())`
     * @post Aula, docente, tipo, denominazione e intervallo sono uguali a
     *       quelli di `aggiornata`.
     * @post Identificativo e serie di appartenenza non sono cambiati: una
     *       occorrenza modificata resta parte della sua serie (FI4.9).
     *
     * @param[in] aggiornata Prenotazione con lo stesso identificativo e i nuovi dati.
     * @see Archivio#conflittiCon(Prenotazione)
     */
    public void aggiornaDa(Prenotazione aggiornata) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Confronta due prenotazioni secondo l'ordine degli elenchi (FI4.1).
     *
     * L'ordine è per data e, a parità, per ora di inizio. A parità di data e
     * ora di inizio decide il codice dell'aula e infine l'identificativo, così
     * l'ordine è sempre lo stesso. Il risultato è zero solo per due
     * prenotazioni con lo stesso identificativo.
     *
     * @pre `altra != null`
     *
     * @param[in] altra Prenotazione con cui confrontare questa.
     * @return Un valore negativo, zero o positivo se questa prenotazione
     *         precede, coincide con o segue `altra`.
     * @see Archivio#getPrenotazioni()
     * @see #equals(Object)
     */
    @Override
    public int compareTo(Prenotazione altra) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Confronta questa prenotazione con un altro oggetto.
     *
     * Due oggetti rappresentano la stessa prenotazione se hanno lo stesso
     * identificativo (ED3.1): la candidata di una modifica è quindi uguale
     * all'originale. Il risultato è coerente con compareTo().
     *
     * @param[in] altro Oggetto da confrontare; può essere `null`.
     * @return `true` se `altro` è una prenotazione con lo stesso identificativo;
     *         `false` altrimenti, anche quando `altro` è `null` o di un'altra
     *         classe.
     * @see #getId()
     * @see #compareTo(Prenotazione)
     * @see #hashCode()
     */
    @Override
    public boolean equals(Object altro) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Calcola il codice hash, coerente con equals().
     *
     * @post Due oggetti uguali secondo equals() hanno lo stesso codice hash.
     *
     * @return Codice hash calcolato dal solo identificativo: non cambia quando la
     *         prenotazione è modificata.
     * @see #equals(Object)
     */
    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
