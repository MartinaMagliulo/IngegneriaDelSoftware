/**
 * @file Docente.java
 * @brief Definisce la classe Docente.
 * @author Massimiliano Spadoni
 * @date 5 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.dominio;

/**
 * @brief Docente che può essere responsabile di una prenotazione (ED2.1).
 *
 * Un docente è identificato dall'indirizzo e-mail, che non cambia dopo la
 * creazione (FI2.4). Nome e cognome si modificano solo con aggiornaDa(), a
 * partire da un secondo oggetto Docente costruito con i nuovi valori.
 *
 * I testi sono memorizzati senza spazi iniziali e finali.
 *
 * @invariant `email`, `nome` e `cognome` non sono vuoti (FI2.11).
 * @invariant `email` ha la forma `locale@dominio.estensione`: parte locale
 *            non vuota, una chiocciola e dominio con almeno un punto (FI2.3).
 * @invariant `email` non cambia per tutta la vita dell'oggetto (FI2.4).
 * @see Prenotazione
 * @see Archivio
 * @see CriteriDocenti
 * @see DatiNonValidiException
 */
public class Docente implements Comparable<Docente> {

    private final String email;
    private String nome;
    private String cognome;

    /**
     * @brief Crea un docente dopo aver controllato i dati.
     *
     * @post Il docente rispetta le invarianti della classe.
     *
     * @param[in] email Indirizzo e-mail istituzionale (es. `"mario.rossi@unisa.it"`).
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @throws DatiNonValidiException se `email`, `nome` o `cognome` sono vuoti
     *         (FI2.11) oppure `email` non ha la forma richiesta (FI2.3).
     *         L'eccezione riporta tutti i campi errati.
     * @see #aggiornaDa(Docente)
     * @see DatiNonValidiException
     */
    public Docente(String email, String nome, String cognome) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'indirizzo e-mail del docente.
     * @return L'indirizzo e-mail, mai vuoto.
     * @see #haEmail(String)
     */
    public String getEmail() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il nome del docente.
     * @return Il nome, mai vuoto.
     */
    public String getNome() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il cognome del docente.
     * @return Il cognome, mai vuoto.
     */
    public String getCognome() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se il docente ha l'indirizzo e-mail indicato.
     *
     * Il confronto non distingue maiuscole e minuscole (FI2.2, FI2.9).
     *
     * @pre `email != null`
     *
     * @param[in] email Indirizzo da confrontare con quello del docente.
     * @return `true` se i due indirizzi coincidono, `false` altrimenti.
     * @see it.unisa.diem.isitfree.util.ConfrontoTesti#uguali(String, String)
     * @see Archivio#trovaDocente(String)
     */
    public boolean haEmail(String email) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Copia in questo docente i dati di un docente già validato.
     *
     * È l'unico modo per modificare un docente. L'oggetto resta lo stesso,
     * quindi le prenotazioni che lo riferiscono vedono subito i nuovi dati.
     *
     * @pre `aggiornato != null && aggiornato.haEmail(getEmail())`
     * @post Nome e cognome sono uguali a quelli di `aggiornato`.
     * @post L'indirizzo e-mail non è cambiato (FI2.4).
     *
     * @param[in] aggiornato Docente con la stessa e-mail e i nuovi dati.
     * @see Docente#Docente(String, String, String)
     */
    public void aggiornaDa(Docente aggiornato) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Confronta due docenti secondo l'ordine degli elenchi (FI2.7).
     *
     * L'ordine è per cognome e, a parità, per nome, senza distinguere
     * maiuscole e minuscole. A parità di cognome e nome decide l'indirizzo
     * e-mail, così l'ordine è sempre lo stesso. Il risultato è zero solo per
     * due docenti con la stessa e-mail.
     *
     * @pre `altro != null`
     *
     * @param[in] altro Docente con cui confrontare questo.
     * @return Un valore negativo, zero o positivo se questo docente precede,
     *         coincide con o segue `altro`.
     * @see Archivio#getDocenti()
     * @see #equals(Object)
     */
    @Override
    public int compareTo(Docente altro) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Confronta questo docente con un altro oggetto.
     *
     * Due oggetti rappresentano lo stesso docente se hanno lo stesso indirizzo
     * e-mail, senza distinguere maiuscole e minuscole (FI2.2). Il risultato è
     * coerente con compareTo(): è `true` esattamente quando compareTo()
     * restituisce zero.
     *
     * @param[in] altro Oggetto da confrontare; può essere `null`.
     * @return `true` se `altro` è un docente con la stessa e-mail; `false`
     *         altrimenti, anche quando `altro` è `null` o di un'altra classe.
     * @see #haEmail(String)
     * @see #compareTo(Docente)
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
     * @return Codice hash calcolato dal solo indirizzo e-mail, senza distinguere
     *         maiuscole e minuscole: non cambia quando il docente è modificato.
     * @see #equals(Object)
     */
    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
