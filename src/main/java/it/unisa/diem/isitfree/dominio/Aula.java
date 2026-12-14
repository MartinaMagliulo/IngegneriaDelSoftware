/**
 * @file Aula.java
 * @brief Definisce la classe Aula.
 * @author Massimiliano Spadoni
 * @date 14 dicembre 2026
 * @version 1.3
 */
package it.unisa.diem.isitfree.dominio;

import it.unisa.diem.isitfree.util.ConfrontoTesti;

import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * @brief Aula del dipartimento che può essere prenotata (ED1.1, ED1.2).
 *
 * Un'aula è identificata dal codice, che non cambia dopo la creazione (FI1.4).
 * Gli altri dati si modificano solo con aggiornaDa(), a partire da un secondo
 * oggetto Aula (la "candidata") costruito con i nuovi valori: in questo modo le
 * regole di validità sono scritte solo nel costruttore e valgono sia per
 * l'inserimento sia per la modifica.
 *
 * I testi sono memorizzati senza spazi iniziali e finali.
 *
 * @invariant `codice`, `nome` ed `edificio` non sono vuoti (FI1.3).
 * @invariant `capienza > 0` (FI1.13).
 * @invariant L'insieme delle dotazioni non è `null`; può essere vuoto (ED1.2).
 * @invariant `codice` non cambia per tutta la vita dell'oggetto (FI1.4).
 * @see Dotazione
 * @see Edificio
 * @see Prenotazione
 * @see Archivio
 * @see CriteriAule
 * @see DatiNonValidiException
 */
public class Aula {

    /** @brief Nome del campo codice nelle segnalazioni di errore. */
    private static final String CAMPO_CODICE = "codice";

    /** @brief Nome del campo nome nelle segnalazioni di errore. */
    private static final String CAMPO_NOME = "nome";

    /** @brief Nome del campo edificio nelle segnalazioni di errore. */
    private static final String CAMPO_EDIFICIO = "edificio";

    /** @brief Nome del campo capienza nelle segnalazioni di errore. */
    private static final String CAMPO_CAPIENZA = "capienza";

    /** @brief Motivo di errore per un campo obbligatorio vuoto. */
    private static final String MOTIVO_OBBLIGATORIO = "campo obbligatorio";

    /** @brief Motivo di errore per una capienza non maggiore di zero. */
    private static final String MOTIVO_CAPIENZA_NON_POSITIVA =
            "inserire un numero intero maggiore di zero";

    /**
     * @brief Formato del codice di una nuova aula (FI1.20): lettera maiuscola,
     *        cifra, trattino e tre cifre (es. `E1-103`).
     */
    private static final Pattern FORMATO_CODICE = Pattern.compile("[A-Z][0-9]-[0-9]{3}");

    private final String codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;
    private Set<Dotazione> dotazioni;
    private PeriodoIndisponibilita indisponibilita;

    /**
     * @brief Crea un'aula disponibile dopo aver controllato i dati.
     *
     * @pre `dotazioni != null` (l'insieme può essere vuoto).
     * @post L'aula rispetta le invarianti della classe e non ha un periodo di
     *       indisponibilità attivo.
     * @post Modifiche successive all'insieme `dotazioni` passato come
     *       parametro non hanno effetto sull'aula.
     *
     * @param[in] codice Codice identificativo univoco (es. `"A1"`).
     * @param[in] nome Nome dell'aula (es. `"Aula Magna"`).
     * @param[in] edificio Edificio in cui si trova l'aula.
     * @param[in] piano Piano dell'edificio; può essere zero o negativo.
     * @param[in] capienza Numero di posti.
     * @param[in] dotazioni Strumentazione presente nell'aula.
     * @throws DatiNonValidiException se `codice`, `nome` o `edificio` sono
     *         vuoti (FI1.3) oppure `capienza` non è maggiore di zero (FI1.13).
     *         L'eccezione riporta tutti i campi errati.
     * @see #Aula(String, String, String, int, int, Set, PeriodoIndisponibilita)
     * @see #aggiornaDa(Aula)
     * @see DatiNonValidiException
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza,
            Set<Dotazione> dotazioni) throws DatiNonValidiException {
        this(codice, nome, edificio, piano, capienza, dotazioni, null);
    }

    /**
     * @brief Crea un'aula con un eventuale periodo di indisponibilità temporanea (FI1.26).
     *
     * @pre `dotazioni != null` (l'insieme può essere vuoto).
     * @post L'aula rispetta le invarianti della classe.
     * @post Modifiche successive all'insieme `dotazioni` passato come
     *       parametro non hanno effetto sull'aula.
     *
     * @param[in] codice Codice identificativo univoco (es. `"A1"`).
     * @param[in] nome Nome dell'aula (es. `"Aula Magna"`).
     * @param[in] edificio Edificio in cui si trova l'aula.
     * @param[in] piano Piano dell'edificio; può essere zero o negativo.
     * @param[in] capienza Numero di posti.
     * @param[in] dotazioni Strumentazione presente nell'aula.
     * @param[in] indisponibilita Periodo di indisponibilità temporanea, oppure
     *                            `null` se l'aula è disponibile.
     * @throws DatiNonValidiException se `codice`, `nome` o `edificio` sono
     *         vuoti (FI1.3) oppure `capienza` non è maggiore di zero (FI1.13).
     *         L'eccezione riporta tutti i campi errati.
     * @see PeriodoIndisponibilita
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza,
            Set<Dotazione> dotazioni, PeriodoIndisponibilita indisponibilita)
            throws DatiNonValidiException {
        Map<String, String> errori = new LinkedHashMap<>();
        if (ConfrontoTesti.vuoto(codice)) {
            errori.put(CAMPO_CODICE, MOTIVO_OBBLIGATORIO);
        }
        if (ConfrontoTesti.vuoto(nome)) {
            errori.put(CAMPO_NOME, MOTIVO_OBBLIGATORIO);
        }
        if (ConfrontoTesti.vuoto(edificio)) {
            errori.put(CAMPO_EDIFICIO, MOTIVO_OBBLIGATORIO);
        }
        if (capienza <= 0) {
            errori.put(CAMPO_CAPIENZA, MOTIVO_CAPIENZA_NON_POSITIVA);
        }
        if (!errori.isEmpty()) {
            throw new DatiNonValidiException(errori);
        }
        this.codice = codice.trim();
        this.nome = nome.trim();
        this.edificio = edificio.trim();
        this.piano = piano;
        this.capienza = capienza;
        this.dotazioni = copiaNonModificabile(dotazioni);
        this.indisponibilita = indisponibilita;
    }

    /**
     * @brief Verifica se un codice ha il formato richiesto per una nuova aula (FI1.20).
     *
     * Il formato è: una lettera maiuscola, una cifra, un trattino e tre cifre
     * (es. `E1-103`). Gli spazi iniziali e finali non contano. Il costruttore
     * non applica questa regola, perché le aule salvate prima che esistesse
     * possono avere codici in un altro formato (es. `E2-S01`): la applica
     * it.unisa.diem.isitfree.servizi.GestoreAule all'inserimento.
     *
     * @param[in] codice Codice da controllare; può essere `null`.
     * @return `true` se il codice ha il formato richiesto, `false` altrimenti
     *         (anche se `codice` è `null`).
     */
    public static boolean codiceNelFormato(String codice) {
        return codice != null && FORMATO_CODICE.matcher(codice.trim()).matches();
    }

    /**
     * @brief Copia un insieme di dotazioni in un insieme non modificabile.
     *
     * @pre `origine != null`
     *
     * @param[in] origine Insieme da copiare; può essere vuoto.
     * @return Una copia non modificabile, indipendente da `origine`.
     */
    private static Set<Dotazione> copiaNonModificabile(Set<Dotazione> origine) {
        Set<Dotazione> copia = EnumSet.noneOf(Dotazione.class);
        copia.addAll(origine);
        return Collections.unmodifiableSet(copia);
    }

    /**
     * @brief Restituisce il codice identificativo dell'aula.
     * @return Il codice, mai vuoto.
     * @see #haCodice(String)
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Il nome, mai vuoto.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * @return L'edificio, mai vuoto.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano dell'aula.
     * @return Il piano (zero per il piano terra, negativo per i piani interrati).
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza dell'aula.
     * @return Il numero di posti, sempre maggiore di zero.
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Restituisce la strumentazione dell'aula.
     * @return Insieme non modificabile delle dotazioni; vuoto se l'aula non ne ha.
     * @see Dotazione
     * @see #possiede(Set<Dotazione>)
     */
    public Set<Dotazione> getDotazioni() {
        return dotazioni;
    }

    /**
     * @brief Restituisce l'eventuale periodo di indisponibilità temporanea dell'aula (FI1.26).
     * @return Il periodo di indisponibilità, oppure `Optional.empty()` se l'aula è disponibile.
     * @see PeriodoIndisponibilita
     * @see #isIndisponibileIn(LocalDate)
     */
    public Optional<PeriodoIndisponibilita> getIndisponibilita() {
        return Optional.ofNullable(indisponibilita);
    }

    /**
     * @brief Verifica se l'aula è non disponibile nella data indicata (FI1.26).
     *
     * @pre `data != null`
     *
     * @param[in] data Data da controllare.
     * @return `true` se l'aula ha un periodo di indisponibilità che comprende
     *         `data`, `false` altrimenti.
     * @see PeriodoIndisponibilita#contiene(LocalDate)
     */
    public boolean isIndisponibileIn(LocalDate data) {
        return indisponibilita != null && indisponibilita.contiene(data);
    }

    /**
     * @brief Costruisce una copia dell'aula con il periodo di indisponibilità indicato.
     *
     * Serve per preparare la candidata da salvare nel deposito prima di
     * applicarla con aggiornaDa().
     *
     * @post Questa aula non è modificata.
     *
     * @param[in] nuovoPeriodo Nuovo periodo di indisponibilità, oppure `null`
     *                         per rendere l'aula nuovamente disponibile.
     * @return Una nuova istanza Aula con gli stessi dati e il periodo indicato.
     */
    public Aula conIndisponibilita(PeriodoIndisponibilita nuovoPeriodo) {
        try {
            return new Aula(codice, nome, edificio, piano, capienza, dotazioni, nuovoPeriodo);
        } catch (DatiNonValidiException impossibile) {
            throw new IllegalStateException(impossibile);
        }
    }

    /**
     * @brief Verifica se l'aula ha il codice indicato.
     *
     * Il confronto non distingue maiuscole e minuscole (FI1.2, FI1.9): chi
     * cerca un'aula non deve sapere come si confrontano i codici.
     *
     * @pre `codice != null`
     *
     * @param[in] codice Codice da confrontare con quello dell'aula.
     * @return `true` se i due codici coincidono, `false` altrimenti.
     * @see it.unisa.diem.isitfree.util.ConfrontoTesti#uguali(String, String)
     * @see Archivio#trovaAula(String)
     */
    public boolean haCodice(String codice) {
        return ConfrontoTesti.uguali(this.codice, codice);
    }

    /**
     * @brief Verifica se l'aula possiede tutte le dotazioni richieste (FI1.16, FI3.15).
     *
     * @pre `richieste != null`
     *
     * @param[in] richieste Dotazioni che l'aula deve avere.
     * @return `true` se ogni dotazione di `richieste` è presente nell'aula;
     *         `true` anche se `richieste` è vuoto.
     * @see CriteriAule#soddisfa(Aula)
     */
    public boolean possiede(Set<Dotazione> richieste) {
        return dotazioni.containsAll(richieste);
    }

    /**
     * @brief Calcola le dotazioni che l'aula perderebbe con una modifica (FI6.8).
     *
     * @pre `aggiornata != null`
     * @post Nessuna delle due aule è modificata.
     *
     * @param[in] aggiornata Aula con i dati successivi alla modifica.
     * @return Le dotazioni presenti in questa aula e assenti in `aggiornata`;
     *         insieme vuoto se non ne viene rimossa nessuna.
     * @see #aggiornaDa(Aula)
     */
    public Set<Dotazione> dotazioniRimosseIn(Aula aggiornata) {
        Set<Dotazione> rimosse = EnumSet.noneOf(Dotazione.class);
        rimosse.addAll(dotazioni);
        rimosse.removeAll(aggiornata.dotazioni);
        return Collections.unmodifiableSet(rimosse);
    }

    /**
     * @brief Calcola le dotazioni che l'aula acquisterebbe con una modifica (FI6.15).
     *
     * @pre `aggiornata != null`
     * @post Nessuna delle due aule è modificata.
     *
     * @param[in] aggiornata Aula con i dati successivi alla modifica.
     * @return Le dotazioni presenti in `aggiornata` e assenti in questa aula;
     *         insieme vuoto se non ne viene aggiunta nessuna.
     * @see #dotazioniRimosseIn(Aula)
     */
    public Set<Dotazione> dotazioniAggiunteIn(Aula aggiornata) {
        Set<Dotazione> aggiunte = EnumSet.noneOf(Dotazione.class);
        aggiunte.addAll(aggiornata.dotazioni);
        aggiunte.removeAll(dotazioni);
        return Collections.unmodifiableSet(aggiunte);
    }

    /**
     * @brief Verifica se un'altra aula ha lo stesso nome nello stesso edificio (FI1.21).
     *
     * Nome ed edificio sono confrontati senza distinguere maiuscole e
     * minuscole. Un'aula non è mai omonima di sé stessa: due oggetti con lo
     * stesso codice rappresentano la stessa aula.
     *
     * @pre `altra != null`
     *
     * @param[in] altra Aula da confrontare con questa.
     * @return `true` se le due aule hanno codici diversi, lo stesso nome e lo
     *         stesso edificio; `false` altrimenti.
     * @see #equals(Object)
     */
    public boolean omonimaDi(Aula altra) {
        return !equals(altra) && ConfrontoTesti.uguali(nome, altra.nome)
                && ConfrontoTesti.uguali(edificio, altra.edificio);
    }

    /**
     * @brief Copia in questa aula i dati di un'aula già validata.
     *
     * È l'unico modo per modificare un'aula. L'oggetto resta lo stesso, quindi
     * le prenotazioni che lo riferiscono vedono subito i nuovi dati.
     *
     * @pre `aggiornata != null && aggiornata.haCodice(getCodice())`
     * @post Nome, edificio, piano, capienza e dotazioni sono uguali a quelli
     *       di `aggiornata`.
     * @post Il codice non è cambiato (FI1.4).
     *
     * @param[in] aggiornata Aula con lo stesso codice e i nuovi dati.
     * @see Aula#Aula(String, String, String, int, int, Set<Dotazione>)
     * @see #dotazioniRimosseIn(Aula)
     */
    public void aggiornaDa(Aula aggiornata) {
        this.nome = aggiornata.nome;
        this.edificio = aggiornata.edificio;
        this.piano = aggiornata.piano;
        this.capienza = aggiornata.capienza;
        this.dotazioni = aggiornata.dotazioni;
        this.indisponibilita = aggiornata.indisponibilita;
    }

    /**
     * @brief Confronta questa aula con un altro oggetto.
     *
     * Due oggetti rappresentano la stessa aula se hanno lo stesso codice, senza
     * distinguere maiuscole e minuscole (FI1.2). Gli altri dati non contano,
     * perché possono cambiare con aggiornaDa().
     *
     * @param[in] altro Oggetto da confrontare; può essere `null`.
     * @return `true` se `altro` è un'aula con lo stesso codice; `false` altrimenti,
     *         anche quando `altro` è `null` o di un'altra classe.
     * @see #haCodice(String)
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
        return haCodice(((Aula) altro).codice);
    }

    /**
     * @brief Calcola il codice hash, coerente con equals().
     *
     * @post Due oggetti uguali secondo equals() hanno lo stesso codice hash.
     *
     * @return Codice hash calcolato dal solo codice, senza distinguere maiuscole e
     *         minuscole: non cambia quando l'aula è modificata.
     * @see #equals(Object)
     */
    @Override
    public int hashCode() {
        return codice.toLowerCase(Locale.ROOT).hashCode();
    }
}
