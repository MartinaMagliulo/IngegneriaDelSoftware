/**
 * @file DepositoAuleInMemoria.java
 * @brief Definisce il doppio di test DepositoAuleInMemoria.
 * @author Daniele Iannone
 * @date 11 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.supporto;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.persistenza.DepositoAule;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * @brief Deposito delle aule che tiene i dati in memoria, per i test (fake).
 *
 * Rispetta il contratto di DepositoAule: ogni scrittura è eseguita per
 * intero oppure per nulla. Conserva copie delle aule salvate, come farebbe un
 * database: modificare un oggetto Aula dopo averlo salvato non cambia i dati
 * salvati, e caricaTutte() restituisce oggetti nuovi.
 *
 * Per i test offre in più:
 * - il conteggio delle chiamate a ciascuna operazione (anche quelle fallite);
 * - falliscaAlProssimo() e falliscaLettura(), che simulano un database non
 *   raggiungibile;
 * - precarica() e trova(), per preparare e controllare i dati salvati.
 *
 * Una precondizione violata (es. aggiornare un'aula mai salvata) è un errore
 * del chiamante ed è segnalata con `IllegalArgumentException`.
 *
 * @see DepositoAule
 */
public class DepositoAuleInMemoria implements DepositoAule {

    /** @brief Messaggio dell'eccezione simulata. */
    private static final String MESSAGGIO_GUASTO = "Database non raggiungibile (guasto simulato)";

    /** @brief Messaggio per un'aula già salvata. */
    private static final String MESSAGGIO_GIA_SALVATA = "Aula già salvata: ";

    /** @brief Messaggio per un'aula mai salvata. */
    private static final String MESSAGGIO_NON_SALVATA = "Aula non salvata: ";

    /** @brief Copie delle aule salvate, per codice in minuscolo, in ordine di inserimento. */
    private final Map<String, Aula> salvate = new LinkedHashMap<>();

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
     * @brief Salva delle aule senza contare le chiamate, per preparare un test.
     *
     * @param[in] aule Aule da salvare; un'aula già salvata è sostituita.
     */
    public void precarica(Collection<Aula> aule) {
        for (Aula aula : aule) {
            salvate.put(chiave(aula), copia(aula));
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
     * @brief Restituisce una copia dell'aula salvata con un certo codice.
     *
     * @param[in] codice Codice da cercare, senza distinguere maiuscole e minuscole.
     * @return La copia dei dati salvati, oppure un risultato vuoto.
     */
    public Optional<Aula> trova(String codice) {
        Aula salvata = salvate.get(codice.trim().toLowerCase(Locale.ROOT));
        return salvata == null ? Optional.<Aula>empty() : Optional.of(copia(salvata));
    }

    /**
     * @brief Restituisce il numero di aule salvate.
     * @return Il numero di aule salvate.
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
     * @brief Legge tutte le aule salvate.
     * @return Copie nuove delle aule salvate, in ordine di inserimento.
     * @throws PersistenzaException se è stato chiesto un guasto in lettura.
     */
    @Override
    public List<Aula> caricaTutte() throws PersistenzaException {
        letture++;
        if (guastoLettura) {
            guastoLettura = false;
            throw new PersistenzaException(MESSAGGIO_GUASTO);
        }
        List<Aula> copie = new ArrayList<>();
        for (Aula aula : salvate.values()) {
            copie.add(copia(aula));
        }
        return copie;
    }

    /**
     * @brief Salva una copia di una nuova aula.
     * @param[in] aula Aula da salvare, con un codice non ancora salvato.
     * @throws PersistenzaException se è stato chiesto un guasto in scrittura.
     */
    @Override
    public void inserisci(Aula aula) throws PersistenzaException {
        inserimenti++;
        verificaGuasto();
        if (salvate.containsKey(chiave(aula))) {
            throw new IllegalArgumentException(MESSAGGIO_GIA_SALVATA + aula.getCodice());
        }
        salvate.put(chiave(aula), copia(aula));
    }

    /**
     * @brief Sostituisce i dati salvati dell'aula con lo stesso codice.
     * @param[in] aula Aula con i nuovi dati, già salvata.
     * @throws PersistenzaException se è stato chiesto un guasto in scrittura.
     */
    @Override
    public void aggiorna(Aula aula) throws PersistenzaException {
        aggiornamenti++;
        verificaGuasto();
        verificaSalvata(aula);
        salvate.put(chiave(aula), copia(aula));
    }

    /**
     * @brief Elimina l'aula salvata con lo stesso codice.
     * @param[in] aula Aula da eliminare, già salvata.
     * @throws PersistenzaException se è stato chiesto un guasto in scrittura.
     */
    @Override
    public void elimina(Aula aula) throws PersistenzaException {
        eliminazioni++;
        verificaGuasto();
        verificaSalvata(aula);
        salvate.remove(chiave(aula));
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
     * @brief Controlla la precondizione "l'aula è salvata".
     * @param[in] aula Aula da cercare.
     * @throws IllegalArgumentException se l'aula non è salvata.
     */
    private void verificaSalvata(Aula aula) {
        if (!salvate.containsKey(chiave(aula))) {
            throw new IllegalArgumentException(MESSAGGIO_NON_SALVATA + aula.getCodice());
        }
    }

    /**
     * @brief Calcola la chiave di un'aula: il codice in minuscolo.
     * @param[in] aula Aula di cui si vuole la chiave.
     * @return Il codice in minuscolo.
     */
    private static String chiave(Aula aula) {
        return aula.getCodice().toLowerCase(Locale.ROOT);
    }

    /**
     * @brief Copia un'aula, come se fosse stata scritta e riletta dal database.
     * @param[in] aula Aula da copiare.
     * @return Un nuovo oggetto con gli stessi dati.
     */
    private static Aula copia(Aula aula) {
        try {
            return new Aula(aula.getCodice(), aula.getNome(), aula.getEdificio(), aula.getPiano(),
                    aula.getCapienza(), aula.getDotazioni(), aula.getIndisponibilita().orElse(null));
        } catch (DatiNonValidiException e) {
            // un'aula esistente rispetta già le invarianti
            throw new IllegalStateException(e);
        }
    }
}
