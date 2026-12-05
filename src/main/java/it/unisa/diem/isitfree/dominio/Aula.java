/**
 * @file Aula.java
 * @brief Definisce la classe Aula.
 * @author Massimiliano Spadoni
 * @date 5 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

import java.util.Set;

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
 * @see Prenotazione
 * @see Archivio
 * @see CriteriAule
 * @see DatiNonValidiException
 */
public class Aula {

    private final String codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;
    private Set<Dotazione> dotazioni;

    /**
     * @brief Crea un'aula dopo aver controllato i dati.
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
     * @throws DatiNonValidiException se `codice`, `nome` o `edificio` sono
     *         vuoti (FI1.3) oppure `capienza` non è maggiore di zero (FI1.13).
     *         L'eccezione riporta tutti i campi errati.
     * @see #aggiornaDa(Aula)
     * @see DatiNonValidiException
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza,
            Set<Dotazione> dotazioni) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il codice identificativo dell'aula.
     * @return Il codice, mai vuoto.
     * @see #haCodice(String)
     */
    public String getCodice() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Il nome, mai vuoto.
     */
    public String getNome() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * @return L'edificio, mai vuoto.
     */
    public String getEdificio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il piano dell'aula.
     * @return Il piano (zero per il piano terra, negativo per i piani interrati).
     */
    public int getPiano() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la capienza dell'aula.
     * @return Il numero di posti, sempre maggiore di zero.
     */
    public int getCapienza() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la strumentazione dell'aula.
     * @return Insieme non modificabile delle dotazioni; vuoto se l'aula non ne ha.
     * @see Dotazione
     * @see #possiede(Set<Dotazione>)
     */
    public Set<Dotazione> getDotazioni() {
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
    }
}
