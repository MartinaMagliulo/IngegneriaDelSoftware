/**
 * @file Archivio.java
 * @brief Definisce la classe Archivio.
 * @author Massimiliano Spadoni
 * @date 14 dicembre 2026
 * @version 1.2
 */
package it.unisa.diem.isitfree.dominio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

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
 * Un elemento è presente nell'archivio se ne contiene uno uguale secondo
 * `equals`.
 *
 * Le liste interne non sono tenute in ordine, perché aule, docenti e
 * prenotazioni possono essere modificati con `aggiornaDa` dopo l'inserimento:
 * l'ordine è calcolato ogni volta che una lista è restituita.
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

    /** @brief Ordine delle aule: per codice, senza distinguere maiuscole e minuscole. */
    private static final Comparator<Aula> ORDINE_AULE =
            Comparator.comparing((Aula aula) -> aula.getCodice().toLowerCase(Locale.ROOT));

    /** @brief Messaggio per una lista mancante. */
    private static final String MESSAGGIO_LISTA_MANCANTE = "La lista non può essere null";

    /** @brief Messaggio per un elemento mancante in una lista. */
    private static final String MESSAGGIO_ELEMENTO_MANCANTE = "La lista contiene un elemento null";

    /** @brief Messaggio per due aule con lo stesso codice. */
    private static final String MESSAGGIO_AULA_DUPLICATA = "Due aule hanno lo stesso codice";

    /** @brief Messaggio per due docenti con la stessa e-mail. */
    private static final String MESSAGGIO_DOCENTE_DUPLICATO = "Due docenti hanno la stessa e-mail";

    /** @brief Messaggio per due prenotazioni con lo stesso identificativo. */
    private static final String MESSAGGIO_PRENOTAZIONE_DUPLICATA =
            "Due prenotazioni hanno lo stesso identificativo";

    /** @brief Messaggio per una prenotazione che riferisce aula o docente assenti. */
    private static final String MESSAGGIO_RIFERIMENTO_MANCANTE =
            "Una prenotazione riferisce un'aula o un docente non presenti nell'archivio";

    /** @brief Messaggio per due prenotazioni in conflitto. */
    private static final String MESSAGGIO_CONFLITTO = "Due prenotazioni sono in conflitto";

    /** @brief Messaggio per un'aula nulla o con un codice già presente. */
    private static final String MESSAGGIO_AULA_NON_AGGIUNGIBILE =
            "L'aula manca o il suo codice è già presente nell'archivio";

    /** @brief Messaggio per un'aula assente o con prenotazioni. */
    private static final String MESSAGGIO_AULA_NON_RIMOVIBILE =
            "L'aula non è presente nell'archivio oppure ha prenotazioni";

    /** @brief Messaggio per un docente nullo o con un'e-mail già presente. */
    private static final String MESSAGGIO_DOCENTE_NON_AGGIUNGIBILE =
            "Il docente manca o la sua e-mail è già presente nell'archivio";

    /** @brief Messaggio per un docente assente o con prenotazioni. */
    private static final String MESSAGGIO_DOCENTE_NON_RIMOVIBILE =
            "Il docente non è presente nell'archivio oppure ha prenotazioni";

    /** @brief Messaggio per una prenotazione già registrata. */
    private static final String MESSAGGIO_PRENOTAZIONE_GIA_PRESENTE =
            "La prenotazione è già presente nell'archivio";

    /** @brief Messaggio per una prenotazione da rimuovere che non è registrata. */
    private static final String MESSAGGIO_PRENOTAZIONE_ASSENTE =
            "La prenotazione non è presente nell'archivio";

    /** @brief Aule registrate, in ordine di inserimento. */
    private final List<Aula> aule;

    /** @brief Docenti registrati, in ordine di inserimento. */
    private final List<Docente> docenti;

    /** @brief Prenotazioni registrate, in ordine di inserimento. */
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
        if (aule == null || docenti == null || prenotazioni == null) {
            throw new IllegalArgumentException(MESSAGGIO_LISTA_MANCANTE);
        }
        List<Aula> copiaAule = new ArrayList<>(aule);
        List<Docente> copiaDocenti = new ArrayList<>(docenti);
        List<Prenotazione> copiaPrenotazioni = new ArrayList<>(prenotazioni);
        verificaSenzaDuplicati(copiaAule, MESSAGGIO_AULA_DUPLICATA);
        verificaSenzaDuplicati(copiaDocenti, MESSAGGIO_DOCENTE_DUPLICATO);
        verificaSenzaDuplicati(copiaPrenotazioni, MESSAGGIO_PRENOTAZIONE_DUPLICATA);
        Set<Aula> insiemeAule = new HashSet<>(copiaAule);
        Set<Docente> insiemeDocenti = new HashSet<>(copiaDocenti);
        for (Prenotazione p : copiaPrenotazioni) {
            verificaRiferimenti(p, insiemeAule, insiemeDocenti);
        }
        verificaSenzaConflitti(copiaPrenotazioni);
        this.aule = copiaAule;
        this.docenti = copiaDocenti;
        this.prenotazioni = copiaPrenotazioni;
    }

    // ------------------------------------------------------- metodi di aiuto

    /**
     * @brief Restituisce una copia ordinata e non modificabile di una lista.
     *
     * @param[in] elementi Lista da copiare; non è modificata.
     * @param[in] ordine Criterio di ordinamento.
     * @return La copia ordinata, non modificabile.
     */
    private static <T> List<T> ordinata(List<T> elementi, Comparator<? super T> ordine) {
        List<T> copia = new ArrayList<>(elementi);
        copia.sort(ordine);
        return Collections.unmodifiableList(copia);
    }

    /**
     * @brief Controlla che una lista non contenga `null` né elementi uguali.
     *
     * @param[in] elementi Lista da controllare.
     * @param[in] messaggio Messaggio dell'eccezione in caso di elementi uguali.
     * @throws IllegalArgumentException se un elemento è `null` o due elementi
     *         sono uguali secondo `equals`.
     */
    private static <T> void verificaSenzaDuplicati(List<T> elementi, String messaggio) {
        Set<T> visti = new HashSet<>();
        for (T elemento : elementi) {
            if (elemento == null) {
                throw new IllegalArgumentException(MESSAGGIO_ELEMENTO_MANCANTE);
            }
            if (!visti.add(elemento)) {
                throw new IllegalArgumentException(messaggio);
            }
        }
    }

    /**
     * @brief Controlla che aula e docente di una prenotazione siano presenti (NF7).
     *
     * @param[in] p Prenotazione da controllare.
     * @param[in] aule Aule in cui cercare l'aula della prenotazione.
     * @param[in] docenti Docenti in cui cercare il docente della prenotazione.
     * @throws IllegalArgumentException se l'aula o il docente mancano.
     */
    private static void verificaRiferimenti(Prenotazione p, Collection<Aula> aule,
            Collection<Docente> docenti) {
        if (!aule.contains(p.getAula()) || !docenti.contains(p.getDocente())) {
            throw new IllegalArgumentException(MESSAGGIO_RIFERIMENTO_MANCANTE);
        }
    }

    /**
     * @brief Controlla che nessuna coppia di prenotazioni sia in conflitto (NF6).
     *
     * Confronta solo le prenotazioni della stessa data, le sole che possono
     * sovrapporsi.
     *
     * @param[in] elenco Prenotazioni da controllare.
     * @throws IllegalArgumentException se due prenotazioni sono in conflitto.
     * @see Prenotazione#inConflittoCon(Prenotazione)
     */
    private static void verificaSenzaConflitti(Collection<Prenotazione> elenco) {
        Map<LocalDate, List<Prenotazione>> perData = new HashMap<>();
        for (Prenotazione p : elenco) {
            List<Prenotazione> stessoGiorno = perData.computeIfAbsent(
                    p.getIntervallo().getData(), data -> new ArrayList<>());
            for (Prenotazione altra : stessoGiorno) {
                if (p.inConflittoCon(altra)) {
                    throw new IllegalArgumentException(MESSAGGIO_CONFLITTO);
                }
            }
            stessoGiorno.add(p);
        }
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
        return ordinata(aule, ORDINE_AULE);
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
        for (Aula aula : aule) {
            if (aula.haCodice(codice)) {
                return Optional.of(aula);
            }
        }
        return Optional.empty();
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
        if (aula == null || trovaAula(aula.getCodice()).isPresent()) {
            throw new IllegalArgumentException(MESSAGGIO_AULA_NON_AGGIUNGIBILE);
        }
        aule.add(aula);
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
        if (aula == null || !aule.contains(aula) || !prenotazioniDi(aula).isEmpty()) {
            throw new IllegalArgumentException(MESSAGGIO_AULA_NON_RIMOVIBILE);
        }
        aule.remove(aula);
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
        return ordinata(docenti, Comparator.<Docente>naturalOrder());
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
        for (Docente docente : docenti) {
            if (docente.haEmail(email)) {
                return Optional.of(docente);
            }
        }
        return Optional.empty();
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
        if (docente == null || trovaDocente(docente.getEmail()).isPresent()) {
            throw new IllegalArgumentException(MESSAGGIO_DOCENTE_NON_AGGIUNGIBILE);
        }
        docenti.add(docente);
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
        if (docente == null || !docenti.contains(docente) || !prenotazioniDi(docente).isEmpty()) {
            throw new IllegalArgumentException(MESSAGGIO_DOCENTE_NON_RIMOVIBILE);
        }
        docenti.remove(docente);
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
        return ordinata(prenotazioni, Comparator.<Prenotazione>naturalOrder());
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
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : prenotazioni) {
            if (p.getAula().equals(aula)) {
                risultato.add(p);
            }
        }
        return ordinata(risultato, Comparator.<Prenotazione>naturalOrder());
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
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : prenotazioni) {
            if (p.getDocente().equals(docente)) {
                risultato.add(p);
            }
        }
        return ordinata(risultato, Comparator.<Prenotazione>naturalOrder());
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
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : prenotazioni) {
            if (p.inConflittoCon(candidata)) {
                risultato.add(p);
            }
        }
        return ordinata(risultato, Comparator.<Prenotazione>naturalOrder());
    }

    /**
     * @brief Trova le aule disponibili e senza prenotazioni in un intervallo (FI3.1, FI1.26).
     *
     * Le aule con un periodo di indisponibilità temporanea che comprende la
     * data dell'intervallo sono escluse.
     *
     * @pre `intervallo != null`
     * @post L'archivio non è modificato.
     *
     * @param[in] intervallo Data e fascia oraria richieste.
     * @return Le aule disponibili nella data richiesta e prive di prenotazioni
     *         sovrapposte a `intervallo` (FI3.14), nello stesso ordine di getAule().
     * @see Intervallo#siSovrappone(Intervallo)
     * @see Aula#isIndisponibileIn(LocalDate)
     * @see CriteriAule#soddisfa(Aula)
     */
    public List<Aula> auleLibere(Intervallo intervallo) {
        Set<Aula> occupate = new HashSet<>();
        for (Prenotazione p : prenotazioni) {
            if (p.getIntervallo().siSovrappone(intervallo)) {
                occupate.add(p.getAula());
            }
        }
        LocalDate data = intervallo.getData();
        List<Aula> libere = new ArrayList<>();
        for (Aula aula : getAule()) {
            if (!occupate.contains(aula) && !aula.isIndisponibileIn(data)) {
                libere.add(aula);
            }
        }
        return Collections.unmodifiableList(libere);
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
        if (nuove == null) {
            throw new IllegalArgumentException(MESSAGGIO_LISTA_MANCANTE);
        }
        List<Prenotazione> copia = new ArrayList<>(nuove);
        verificaSenzaDuplicati(copia, MESSAGGIO_PRENOTAZIONE_DUPLICATA);
        Set<Prenotazione> presenti = new HashSet<>(prenotazioni);
        for (Prenotazione p : copia) {
            if (presenti.contains(p)) {
                throw new IllegalArgumentException(MESSAGGIO_PRENOTAZIONE_GIA_PRESENTE);
            }
            verificaRiferimenti(p, aule, docenti);
            for (Prenotazione registrata : prenotazioni) {
                if (registrata.inConflittoCon(p)) {
                    throw new IllegalArgumentException(MESSAGGIO_CONFLITTO);
                }
            }
        }
        verificaSenzaConflitti(copia);
        prenotazioni.addAll(copia);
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
        if (daRimuovere == null) {
            throw new IllegalArgumentException(MESSAGGIO_LISTA_MANCANTE);
        }
        Set<Prenotazione> presenti = new HashSet<>(prenotazioni);
        for (Prenotazione p : daRimuovere) {
            if (p == null || !presenti.contains(p)) {
                throw new IllegalArgumentException(MESSAGGIO_PRENOTAZIONE_ASSENTE);
            }
        }
        prenotazioni.removeAll(new HashSet<>(daRimuovere));
    }
}
