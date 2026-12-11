/**
 * @file DepositoDocentiInMemoria.java
 * @brief Definisce il doppio di test DepositoDocentiInMemoria.
 * @author Daniele Iannone
 * @date 11 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.supporto;

import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.persistenza.DepositoDocenti;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * @brief Deposito dei docenti che tiene i dati in memoria, per i test (fake).
 *
 * Rispetta il contratto di DepositoDocenti: ogni scrittura è eseguita per
 * intero oppure per nulla. Conserva copie dei docenti salvati, come farebbe
 * un database: modificare un oggetto Docente dopo averlo salvato non cambia i
 * dati salvati, e caricaTutti() restituisce oggetti nuovi.
 *
 * Per i test offre in più il conteggio delle chiamate (anche di quelle
 * fallite), falliscaAlProssimo() e falliscaLettura() per simulare un
 * database non raggiungibile, precarica() e trova() per preparare e
 * controllare i dati salvati.
 *
 * Una precondizione violata (es. aggiornare un docente mai salvato) è un
 * errore del chiamante ed è segnalata con `IllegalArgumentException`.
 *
 * @see DepositoDocenti
 */
public class DepositoDocentiInMemoria implements DepositoDocenti {

    /** @brief Messaggio dell'eccezione simulata. */
    private static final String MESSAGGIO_GUASTO = "Database non raggiungibile (guasto simulato)";

    /** @brief Messaggio per un docente già salvato. */
    private static final String MESSAGGIO_GIA_SALVATO = "Docente già salvato: ";

    /** @brief Messaggio per un docente mai salvato. */
    private static final String MESSAGGIO_NON_SALVATO = "Docente non salvato: ";

    /** @brief Copie dei docenti salvati, per e-mail in minuscolo, in ordine di inserimento. */
    private final Map<String, Docente> salvati = new LinkedHashMap<>();

    /** @brief Numero di chiamate a caricaTutti(). */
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
     * @brief Salva dei docenti senza contare le chiamate, per preparare un test.
     *
     * @param[in] docenti Docenti da salvare; un docente già salvato è sostituito.
     */
    public void precarica(Collection<Docente> docenti) {
        for (Docente docente : docenti) {
            salvati.put(chiave(docente), copia(docente));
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
     * @brief Fa fallire la prossima chiamata a caricaTutti() con PersistenzaException.
     */
    public void falliscaLettura() {
        guastoLettura = true;
    }

    /**
     * @brief Restituisce una copia del docente salvato con un certo indirizzo.
     *
     * @param[in] email Indirizzo da cercare, senza distinguere maiuscole e minuscole.
     * @return La copia dei dati salvati, oppure un risultato vuoto.
     */
    public Optional<Docente> trova(String email) {
        Docente salvato = salvati.get(email.trim().toLowerCase(Locale.ROOT));
        return salvato == null ? Optional.<Docente>empty() : Optional.of(copia(salvato));
    }

    /**
     * @brief Restituisce il numero di docenti salvati.
     * @return Il numero di docenti salvati.
     */
    public int numeroSalvati() {
        return salvati.size();
    }

    /**
     * @brief Restituisce il numero di chiamate a caricaTutti().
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
     * @brief Legge tutti i docenti salvati.
     * @return Copie nuove dei docenti salvati, in ordine di inserimento.
     * @throws PersistenzaException se è stato chiesto un guasto in lettura.
     */
    @Override
    public List<Docente> caricaTutti() throws PersistenzaException {
        letture++;
        if (guastoLettura) {
            guastoLettura = false;
            throw new PersistenzaException(MESSAGGIO_GUASTO);
        }
        List<Docente> copie = new ArrayList<>();
        for (Docente docente : salvati.values()) {
            copie.add(copia(docente));
        }
        return copie;
    }

    /**
     * @brief Salva una copia di un nuovo docente.
     * @param[in] docente Docente da salvare, con un'e-mail non ancora salvata.
     * @throws PersistenzaException se è stato chiesto un guasto in scrittura.
     */
    @Override
    public void inserisci(Docente docente) throws PersistenzaException {
        inserimenti++;
        verificaGuasto();
        if (salvati.containsKey(chiave(docente))) {
            throw new IllegalArgumentException(MESSAGGIO_GIA_SALVATO + docente.getEmail());
        }
        salvati.put(chiave(docente), copia(docente));
    }

    /**
     * @brief Sostituisce i dati salvati del docente con la stessa e-mail.
     * @param[in] docente Docente con i nuovi dati, già salvato.
     * @throws PersistenzaException se è stato chiesto un guasto in scrittura.
     */
    @Override
    public void aggiorna(Docente docente) throws PersistenzaException {
        aggiornamenti++;
        verificaGuasto();
        verificaSalvato(docente);
        salvati.put(chiave(docente), copia(docente));
    }

    /**
     * @brief Elimina il docente salvato con la stessa e-mail.
     * @param[in] docente Docente da eliminare, già salvato.
     * @throws PersistenzaException se è stato chiesto un guasto in scrittura.
     */
    @Override
    public void elimina(Docente docente) throws PersistenzaException {
        eliminazioni++;
        verificaGuasto();
        verificaSalvato(docente);
        salvati.remove(chiave(docente));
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
     * @brief Controlla la precondizione "il docente è salvato".
     * @param[in] docente Docente da cercare.
     * @throws IllegalArgumentException se il docente non è salvato.
     */
    private void verificaSalvato(Docente docente) {
        if (!salvati.containsKey(chiave(docente))) {
            throw new IllegalArgumentException(MESSAGGIO_NON_SALVATO + docente.getEmail());
        }
    }

    /**
     * @brief Calcola la chiave di un docente: l'e-mail in minuscolo.
     * @param[in] docente Docente di cui si vuole la chiave.
     * @return L'e-mail in minuscolo.
     */
    private static String chiave(Docente docente) {
        return docente.getEmail().toLowerCase(Locale.ROOT);
    }

    /**
     * @brief Copia un docente, come se fosse stato scritto e riletto dal database.
     * @param[in] docente Docente da copiare.
     * @return Un nuovo oggetto con gli stessi dati.
     */
    private static Docente copia(Docente docente) {
        try {
            return new Docente(docente.getEmail(), docente.getNome(), docente.getCognome());
        } catch (DatiNonValidiException e) {
            // un docente esistente rispetta già le invarianti
            throw new IllegalStateException(e);
        }
    }
}
