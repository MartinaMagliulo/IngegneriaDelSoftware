/**
 * @file DepositoPrenotazioniInMemoria.java
 * @brief Definisce il doppio di test DepositoPrenotazioniInMemoria.
 * @author Daniele Iannone
 * @date 11 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.supporto;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.dominio.Serie;
import it.unisa.diem.isitfree.persistenza.DepositoPrenotazioni;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * @brief Deposito delle prenotazioni che tiene i dati in memoria, per i test (fake).
 *
 * Rispetta il contratto di DepositoPrenotazioni: inserimento ed eliminazione
 * riguardano tutte le prenotazioni della lista oppure nessuna. Conserva
 * copie delle prenotazioni salvate (stesso identificativo e stessi dati), così
 * una modifica fatta in memoria con `aggiornaDa` non cambia i dati salvati
 * finché non è chiamato aggiorna().
 *
 * Come un database, caricaTutte() ricollega le prenotazioni alle aule e ai
 * docenti ricevuti (per codice ed e-mail) e fa riferire alle occorrenze della
 * stessa serie un unico oggetto Serie.
 *
 * Per i test offre in più il conteggio delle chiamate (anche di quelle
 * fallite), falliscaAlProssimo() e falliscaLettura() per simulare un
 * database non raggiungibile, precarica(), trova() e contiene() per
 * preparare e controllare i dati salvati.
 *
 * Una precondizione violata (es. eliminare una prenotazione mai salvata) è un
 * errore del chiamante ed è segnalata con `IllegalArgumentException`.
 *
 * @see DepositoPrenotazioni
 */
public class DepositoPrenotazioniInMemoria implements DepositoPrenotazioni {

    /** @brief Messaggio dell'eccezione simulata. */
    private static final String MESSAGGIO_GUASTO = "Database non raggiungibile (guasto simulato)";

    /** @brief Messaggio per una lista mancante o vuota. */
    private static final String MESSAGGIO_LISTA_VUOTA = "La lista è mancante o vuota";

    /** @brief Messaggio per una prenotazione già salvata. */
    private static final String MESSAGGIO_GIA_SALVATA = "Prenotazione già salvata: ";

    /** @brief Messaggio per una prenotazione mai salvata. */
    private static final String MESSAGGIO_NON_SALVATA = "Prenotazione non salvata: ";

    /** @brief Messaggio per un riferimento ad aula o docente non caricati. */
    private static final String MESSAGGIO_RIFERIMENTO = "Aula o docente mancanti per la prenotazione ";

    /** @brief Copie delle prenotazioni salvate, per identificativo, in ordine di inserimento. */
    private final Map<UUID, Prenotazione> salvate = new LinkedHashMap<>();

    /** @brief Numero di chiamate a caricaTutte(). */
    private int letture;

    /** @brief Numero di chiamate a inserisci(). */
    private int inserimenti;

    /** @brief Numero di chiamate ad aggiorna(). */
    private int aggiornamenti;

    /** @brief Numero di chiamate a elimina(). */
    private int eliminazioni;

    /** @brief Se vero, la prossima scrittura fallisce. */
    private boolean guastoScrittura;

    /** @brief Se vero, la prossima lettura fallisce. */
    private boolean guastoLettura;

    /**
     * @brief Salva delle prenotazioni senza contare le chiamate né fare controlli, per preparare un test.
     *
     * @param[in] prenotazioni Prenotazioni da salvare; una prenotazione già
     *                         salvata è sostituita.
     */
    public void precarica(Collection<Prenotazione> prenotazioni) {
        for (Prenotazione p : prenotazioni) {
            salvate.put(p.getId(), copia(p));
        }
    }

    /**
     * @brief Fa fallire la prossima scrittura (inserisci, aggiorna o elimina).
     *
     * La scrittura solleva PersistenzaException senza salvare nulla; quelle
     * successive tornano a funzionare.
     */
    public void falliscaAlProssimo() {
        guastoScrittura = true;
    }

    /**
     * @brief Fa fallire la prossima chiamata a caricaTutte() con PersistenzaException.
     */
    public void falliscaLettura() {
        guastoLettura = true;
    }

    /**
     * @brief Dice se una prenotazione è salvata.
     *
     * @param[in] prenotazione Prenotazione da cercare (per identificativo).
     * @return `true` se è salvata una prenotazione con lo stesso identificativo.
     */
    public boolean contiene(Prenotazione prenotazione) {
        return salvate.containsKey(prenotazione.getId());
    }

    /**
     * @brief Restituisce una copia dei dati salvati di una prenotazione.
     *
     * @param[in] id Identificativo della prenotazione.
     * @return La copia dei dati salvati, oppure un risultato vuoto.
     */
    public Optional<Prenotazione> trova(UUID id) {
        Prenotazione salvata = salvate.get(id);
        return salvata == null ? Optional.<Prenotazione>empty() : Optional.of(copia(salvata));
    }

    /**
     * @brief Restituisce il numero di prenotazioni salvate.
     * @return Il numero di prenotazioni salvate.
     */
    public int numeroSalvate() {
        return salvate.size();
    }

    /**
     * @brief Restituisce il numero di chiamate a caricaTutte().
     * @return Le letture, comprese quelle fallite.
     */
    public int getLetture() {
        return letture;
    }

    /**
     * @brief Restituisce il numero di chiamate a inserisci().
     * @return Gli inserimenti, compresi quelli falliti.
     */
    public int getInserimenti() {
        return inserimenti;
    }

    /**
     * @brief Restituisce il numero di chiamate ad aggiorna().
     * @return Gli aggiornamenti, compresi quelli falliti.
     */
    public int getAggiornamenti() {
        return aggiornamenti;
    }

    /**
     * @brief Restituisce il numero di chiamate a elimina().
     * @return Le eliminazioni, comprese quelle fallite.
     */
    public int getEliminazioni() {
        return eliminazioni;
    }

    /**
     * @brief Restituisce il numero totale di scritture richieste.
     * @return La somma di inserimenti, aggiornamenti ed eliminazioni.
     */
    public int getScritture() {
        return inserimenti + aggiornamenti + eliminazioni;
    }

    /**
     * @brief Legge le prenotazioni salvate e le collega alle aule e ai docenti ricevuti.
     *
     * @param[in] aule Aule già caricate.
     * @param[in] docenti Docenti già caricati.
     * @return Prenotazioni nuove, in ordine di inserimento; le occorrenze della
     *         stessa serie riferiscono lo stesso oggetto Serie.
     * @throws PersistenzaException se è stato chiesto un guasto in lettura o se
     *         una prenotazione riferisce un'aula o un docente assenti dalle liste.
     */
    @Override
    public List<Prenotazione> caricaTutte(List<Aula> aule, List<Docente> docenti)
            throws PersistenzaException {
        letture++;
        if (guastoLettura) {
            guastoLettura = false;
            throw new PersistenzaException(MESSAGGIO_GUASTO);
        }
        Map<UUID, Serie> serie = new HashMap<>();
        List<Prenotazione> caricate = new ArrayList<>();
        for (Prenotazione p : salvate.values()) {
            int posizioneAula = aule.indexOf(p.getAula());
            int posizioneDocente = docenti.indexOf(p.getDocente());
            if (posizioneAula < 0 || posizioneDocente < 0) {
                throw new PersistenzaException(MESSAGGIO_RIFERIMENTO + p.getId());
            }
            Serie comune = null;
            if (p.inSerie()) {
                Serie salvata = p.getSerie().get();
                comune = serie.computeIfAbsent(salvata.getId(), id -> copia(salvata));
            }
            caricate.add(crea(p.getId(), aule.get(posizioneAula), docenti.get(posizioneDocente),
                    p, comune));
        }
        return caricate;
    }

    /**
     * @brief Salva copie di nuove prenotazioni, tutte insieme.
     * @param[in] prenotazioni Prenotazioni non ancora salvate; la lista non è vuota.
     * @throws PersistenzaException se è stato chiesto un guasto in scrittura.
     */
    @Override
    public void inserisci(List<Prenotazione> prenotazioni) throws PersistenzaException {
        inserimenti++;
        verificaGuasto();
        verificaNonVuota(prenotazioni);
        Set<UUID> nuove = new HashSet<>();
        for (Prenotazione p : prenotazioni) {
            if (salvate.containsKey(p.getId()) || !nuove.add(p.getId())) {
                throw new IllegalArgumentException(MESSAGGIO_GIA_SALVATA + p.getId());
            }
        }
        precarica(prenotazioni);
    }

    /**
     * @brief Sostituisce i dati salvati della prenotazione con lo stesso identificativo.
     * @param[in] prenotazione Prenotazione con i nuovi dati, già salvata.
     * @throws PersistenzaException se è stato chiesto un guasto in scrittura.
     */
    @Override
    public void aggiorna(Prenotazione prenotazione) throws PersistenzaException {
        aggiornamenti++;
        verificaGuasto();
        Prenotazione salvata = salvate.get(prenotazione.getId());
        if (salvata == null) {
            throw new IllegalArgumentException(MESSAGGIO_NON_SALVATA + prenotazione.getId());
        }
        // la serie di appartenenza non cambia (FI4.9)
        salvate.put(prenotazione.getId(), crea(prenotazione.getId(), prenotazione.getAula(),
                prenotazione.getDocente(), prenotazione, salvata.getSerie().orElse(null)));
    }

    /**
     * @brief Elimina le prenotazioni indicate, tutte insieme.
     * @param[in] prenotazioni Prenotazioni salvate; la lista non è vuota.
     * @throws PersistenzaException se è stato chiesto un guasto in scrittura.
     */
    @Override
    public void elimina(List<Prenotazione> prenotazioni) throws PersistenzaException {
        eliminazioni++;
        verificaGuasto();
        verificaNonVuota(prenotazioni);
        for (Prenotazione p : prenotazioni) {
            if (!salvate.containsKey(p.getId())) {
                throw new IllegalArgumentException(MESSAGGIO_NON_SALVATA + p.getId());
            }
        }
        for (Prenotazione p : prenotazioni) {
            salvate.remove(p.getId());
        }
    }

    /**
     * @brief Solleva il guasto richiesto con falliscaAlProssimo(), una volta sola.
     * @throws PersistenzaException se il guasto è stato richiesto.
     */
    private void verificaGuasto() throws PersistenzaException {
        if (guastoScrittura) {
            guastoScrittura = false;
            throw new PersistenzaException(MESSAGGIO_GUASTO);
        }
    }

    /**
     * @brief Controlla la precondizione "lista non vuota".
     * @param[in] prenotazioni Lista da controllare.
     * @throws IllegalArgumentException se la lista è `null` o vuota.
     */
    private static void verificaNonVuota(List<Prenotazione> prenotazioni) {
        if (prenotazioni == null || prenotazioni.isEmpty()) {
            throw new IllegalArgumentException(MESSAGGIO_LISTA_VUOTA);
        }
    }

    /**
     * @brief Copia una prenotazione, con lo stesso identificativo e la stessa serie.
     * @param[in] p Prenotazione da copiare.
     * @return Un nuovo oggetto con gli stessi dati.
     */
    private static Prenotazione copia(Prenotazione p) {
        return crea(p.getId(), p.getAula(), p.getDocente(), p, p.getSerie().orElse(null));
    }

    /**
     * @brief Copia una serie, come se fosse stata riletta dal database.
     * @param[in] serie Serie da copiare.
     * @return Un nuovo oggetto con lo stesso identificativo e la stessa data di termine.
     */
    private static Serie copia(Serie serie) {
        try {
            return new Serie(serie.getId(), serie.getDataTermine());
        } catch (DatiNonValidiException e) {
            // una serie esistente ha già la data di termine
            throw new IllegalStateException(e);
        }
    }

    /**
     * @brief Crea una prenotazione con i dati di un'altra e i riferimenti indicati.
     *
     * @param[in] id Identificativo.
     * @param[in] aula Aula da riferire.
     * @param[in] docente Docente da riferire.
     * @param[in] dati Prenotazione da cui copiare tipo, denominazione e intervallo.
     * @param[in] serie Serie da riferire, oppure `null`.
     * @return La nuova prenotazione.
     */
    private static Prenotazione crea(UUID id, Aula aula, Docente docente, Prenotazione dati,
            Serie serie) {
        try {
            return new Prenotazione(id, aula, docente, dati.getTipo(), dati.getDenominazione(),
                    dati.getIntervallo(), serie);
        } catch (DatiNonValidiException e) {
            // una prenotazione esistente rispetta già le invarianti
            throw new IllegalStateException(e);
        }
    }
}
