/**
 * @file Archivio.java
 * @brief Definisce la classe Archivio.
 * @author Massimiliano Spadoni
 * @date 5 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import java.util.List;
import java.util.Optional;

/**
 * @brief Archivio in memoria di aule, docenti e prenotazioni.
 *
 * È la copia di lavoro dei dati caricati dal database all'avvio (FI5.3). Le
 * consultazioni e i controlli lavorano su questo oggetto, senza accedere al
 * database. È condiviso dai tre gestori, che in questo modo non dipendono
 * l'uno dall'altro.
 *
 * L'archivio custodisce i dati e ne garantisce la coerenza. Non valida i campi
 * (lo fanno le entità), non filtra (lo fanno i criteri), non salva (lo fanno i
 * depositi) e non decide quando notificare (lo fanno i gestori).
 *
 * Le operazioni che modificano l'archivio hanno precondizioni, che i gestori
 * verificano prima di chiamarle. Se una precondizione è comunque violata,
 * l'operazione solleva `IllegalArgumentException` e l'archivio non è modificato.
 *
 * @invariant I codici delle aule sono univoci, senza distinguere maiuscole e
 *            minuscole (FI1.2).
 * @invariant Gli indirizzi e-mail dei docenti sono univoci, senza distinguere
 *            maiuscole e minuscole (FI2.2).
 * @invariant Ogni prenotazione riferisce un'aula e un docente presenti
 *            nell'archivio (NF7).
 * @invariant Nessuna coppia di prenotazioni è in conflitto secondo
 *            Prenotazione#inConflittoCon(Prenotazione) (NF6).
 * @see Aula
 * @see Docente
 * @see Prenotazione
 * @see CriteriAule
 * @see CriteriDocenti
 * @see FiltroPrenotazioni
 */
public class Archivio {

    private final List<Aula> aule;
    private final List<Docente> docenti;
    private final List<Prenotazione> prenotazioni;

    /**
     * @brief Crea l'archivio con i dati indicati.
     *
     * Per un archivio vuoto si passano tre liste vuote (FI5.4).
     *
     * @pre Le tre liste non sono `null` e i dati rispettano le invarianti
     *      della classe: chiavi univoche, prenotazioni che riferiscono oggetti
     *      contenuti in `aule` e `docenti`, nessun conflitto.
     * @post L'archivio contiene tutti e soli gli elementi delle tre liste.
     * @post Modifiche successive alle liste passate come parametro non hanno
     *       effetto sull'archivio.
     *
     * @param[in] aule Aule iniziali.
     * @param[in] docenti Docenti iniziali.
     * @param[in] prenotazioni Prenotazioni iniziali.
     * @throws IllegalArgumentException se la precondizione non è rispettata.
     * @see #conflittiCon(Prenotazione)
     */
    public Archivio(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) {
        throw new UnsupportedOperationException("Da implementare");
    }

    // ------------------------------------------------------------------ aule

    /**
     * @brief Restituisce tutte le aule (FI1.7).
     * @return Lista non modificabile delle aule, ordinata per codice senza
     *         distinguere maiuscole e minuscole.
     * @see #trovaAula(String)
     * @see CriteriAule#soddisfa(Aula)
     */
    public List<Aula> getAule() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca l'aula con un certo codice.
     *
     * @pre `codice != null`
     *
     * @param[in] codice Codice da cercare; il confronto non distingue
     *                   maiuscole e minuscole.
     * @return L'aula con quel codice, oppure un risultato vuoto se non esiste.
     * @see Aula#haCodice(String)
     */
    public Optional<Aula> trovaAula(String codice) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiunge un'aula all'archivio.
     *
     * @pre `aula != null` e nessuna aula dell'archivio ha lo stesso codice:
     *      `!trovaAula(aula.getCodice()).isPresent()`.
     * @post `getAule()` contiene `aula`; gli altri dati non sono cambiati.
     *
     * @param[in] aula Aula da aggiungere.
     * @throws IllegalArgumentException se la precondizione non è rispettata.
     * @see #trovaAula(String)
     * @see #rimuoviAula(Aula)
     */
    public void aggiungiAula(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove un'aula dall'archivio.
     *
     * @pre `aula` è presente nell'archivio e nessuna prenotazione la
     *      riferisce: `prenotazioniDi(aula).isEmpty()` (FI1.6, NF7).
     * @post `getAule()` non contiene più `aula`; gli altri dati non sono cambiati.
     *
     * @param[in] aula Aula da rimuovere.
     * @throws IllegalArgumentException se la precondizione non è rispettata.
     * @see #prenotazioniDi(Aula)
     * @see #aggiungiAula(Aula)
     */
    public void rimuoviAula(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    // --------------------------------------------------------------- docenti

    /**
     * @brief Restituisce tutti i docenti (FI2.7).
     * @return Lista non modificabile dei docenti, ordinata per cognome e nome
     *         secondo Docente#compareTo(Docente).
     * @see #trovaDocente(String)
     * @see Docente#compareTo(Docente)
     * @see CriteriDocenti#soddisfa(Docente)
     */
    public List<Docente> getDocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca il docente con un certo indirizzo e-mail.
     *
     * @pre `email != null`
     *
     * @param[in] email Indirizzo da cercare; il confronto non distingue
     *                  maiuscole e minuscole.
     * @return Il docente con quell'indirizzo, oppure un risultato vuoto se non esiste.
     * @see Docente#haEmail(String)
     */
    public Optional<Docente> trovaDocente(String email) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiunge un docente all'archivio.
     *
     * @pre `docente != null` e nessun docente dell'archivio ha la stessa
     *      e-mail: `!trovaDocente(docente.getEmail()).isPresent()`.
     * @post `getDocenti()` contiene `docente`; gli altri dati non sono cambiati.
     *
     * @param[in] docente Docente da aggiungere.
     * @throws IllegalArgumentException se la precondizione non è rispettata.
     * @see #trovaDocente(String)
     * @see #rimuoviDocente(Docente)
     */
    public void aggiungiDocente(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove un docente dall'archivio.
     *
     * @pre `docente` è presente nell'archivio e nessuna prenotazione lo
     *      riferisce: `prenotazioniDi(docente).isEmpty()` (FI2.6, NF7).
     * @post `getDocenti()` non contiene più `docente`; gli altri dati non
     *       sono cambiati.
     *
     * @param[in] docente Docente da rimuovere.
     * @throws IllegalArgumentException se la precondizione non è rispettata.
     * @see #prenotazioniDi(Docente)
     * @see #aggiungiDocente(Docente)
     */
    public void rimuoviDocente(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    // ---------------------------------------------------------- prenotazioni

    /**
     * @brief Restituisce tutte le prenotazioni (FI4.1).
     * @return Lista non modificabile delle prenotazioni, ordinata per data e
     *         ora di inizio secondo Prenotazione#compareTo(Prenotazione).
     * @see Prenotazione#compareTo(Prenotazione)
     * @see FiltroPrenotazioni#soddisfa(Prenotazione)
     */
    public List<Prenotazione> getPrenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce le prenotazioni di un'aula, passate e future.
     *
     * @pre `aula != null`
     *
     * @param[in] aula Aula di cui si vogliono le prenotazioni.
     * @return Lista non modificabile, ordinata per data e ora di inizio;
     *         vuota se l'aula non ha prenotazioni.
     * @see #rimuoviAula(Aula)
     * @see #prenotazioniDi(Docente)
     */
    public List<Prenotazione> prenotazioniDi(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce le prenotazioni di un docente, passate e future.
     *
     * @pre `docente != null`
     *
     * @param[in] docente Docente di cui si vogliono le prenotazioni.
     * @return Lista non modificabile, ordinata per data e ora di inizio;
     *         vuota se il docente non ha prenotazioni.
     * @see #rimuoviDocente(Docente)
     * @see #prenotazioniDi(Aula)
     */
    public List<Prenotazione> prenotazioniDi(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Trova le prenotazioni dell'archivio in conflitto con una candidata.
     *
     * È il controllo comune a inserimento e modifica (FI3.10, FI3.11, FI4.8).
     * La candidata non deve essere già registrata: in una modifica ha lo
     * stesso identificativo dell'originale, che per questo non compare nel
     * risultato.
     *
     * @pre `candidata != null`
     * @post L'archivio non è modificato.
     *
     * @param[in] candidata Prenotazione che si vuole inserire o con cui si
     *                      vuole aggiornare una prenotazione esistente.
     * @return Le prenotazioni `p` dell'archivio per cui
     *         `p.inConflittoCon(candidata)` è vero, ordinate per data e ora di
     *         inizio; lista vuota se non ci sono conflitti.
     * @see Prenotazione#inConflittoCon(Prenotazione)
     * @see #aggiungiPrenotazioni(List<Prenotazione>)
     */
    public List<Prenotazione> conflittiCon(Prenotazione candidata) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Trova le aule senza prenotazioni in un intervallo (FI3.1).
     *
     * @pre `intervallo != null`
     * @post L'archivio non è modificato.
     *
     * @param[in] intervallo Data e fascia oraria richieste.
     * @return Le aule che non hanno prenotazioni sovrapposte a `intervallo`
     *         (FI3.14), nello stesso ordine di getAule().
     * @see Intervallo#siSovrappone(Intervallo)
     * @see CriteriAule#soddisfa(Aula)
     */
    public List<Aula> auleLibere(Intervallo intervallo) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiunge all'archivio una o più prenotazioni, tutte insieme.
     *
     * Una prenotazione singola è una lista di un elemento; una serie è la
     * lista di tutte le sue occorrenze (FI3.12).
     *
     * @pre `nuove != null`; l'aula e il docente di ogni prenotazione sono
     *      presenti nell'archivio (NF7); nessuna prenotazione è in conflitto
     *      con quelle dell'archivio né con le altre della lista (NF6);
     *      nessuna è già presente.
     * @post `getPrenotazioni()` contiene tutte le prenotazioni di `nuove`;
     *       le invarianti dell'archivio valgono ancora.
     *
     * @param[in] nuove Prenotazioni da aggiungere.
     * @throws IllegalArgumentException se la precondizione non è rispettata;
     *         in questo caso nessuna prenotazione è stata aggiunta.
     * @see #conflittiCon(Prenotazione)
     * @see #rimuoviPrenotazioni(List<Prenotazione>)
     */
    public void aggiungiPrenotazioni(List<Prenotazione> nuove) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove dall'archivio una o più prenotazioni, tutte insieme.
     *
     * @pre `daRimuovere != null` e ogni prenotazione della lista è presente
     *      nell'archivio.
     * @post `getPrenotazioni()` non contiene più nessuna prenotazione di
     *       `daRimuovere`; aule, docenti e le altre prenotazioni non sono cambiati.
     *
     * @param[in] daRimuovere Prenotazioni da rimuovere.
     * @throws IllegalArgumentException se la precondizione non è rispettata;
     *         in questo caso nessuna prenotazione è stata rimossa.
     * @see #aggiungiPrenotazioni(List<Prenotazione>)
     */
    public void rimuoviPrenotazioni(List<Prenotazione> daRimuovere) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
