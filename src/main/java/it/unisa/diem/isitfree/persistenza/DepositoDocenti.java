/**
 * @file DepositoDocenti.java
 * @brief Definisce l'interfaccia DepositoDocenti.
 * @author Federica Salerno
 * @date 5 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.persistenza;

import it.unisa.diem.isitfree.dominio.Docente;
import java.util.List;

/**
 * @brief Salvataggio e rilettura dei docenti nell'archivio permanente (FI5.1).
 *
 * È l'astrazione da cui dipende la logica applicativa: il contratto non nomina
 * né SQL né transazioni. La realizzano
 * it.unisa.diem.isitfree.persistenza.jdbc.DepositoDocentiJdbc e, nei test, un
 * deposito che tiene i dati in memoria. Ogni realizzazione deve rispettare
 * questo contratto senza aggiungere precondizioni.
 *
 * Ogni operazione di modifica è salvata per intero oppure per nulla (NF9): se
 * solleva PersistenzaException, l'archivio permanente è rimasto com'era.
 *
 * @see Docente
 * @see DepositoAule
 * @see DepositoPrenotazioni
 * @see PersistenzaException
 */
public interface DepositoDocenti {

    /**
     * @brief Legge tutti i docenti salvati (FI5.3).
     *
     * @post L'archivio permanente non è modificato.
     *
     * @return I docenti salvati, in ordine qualsiasi; lista vuota se non ce
     *         ne sono (FI5.4).
     * @throws PersistenzaException se l'archivio permanente non è raggiungibile
     *         o contiene dati che non rispettano le regole del dominio.
     * @see DepositoPrenotazioni#caricaTutte(List<Aula>, List<Docente>)
     */
    List<Docente> caricaTutti() throws PersistenzaException;

    /**
     * @brief Salva un nuovo docente.
     *
     * @pre `docente != null` e nessun docente salvato ha la stessa e-mail.
     * @post Il docente è salvato: una successiva caricaTutti() lo restituisce
     *       con gli stessi dati (ED4.1).
     *
     * @param[in] docente Docente da salvare.
     * @throws PersistenzaException se il salvataggio non riesce; in questo
     *         caso nulla è stato salvato.
     * @see #aggiorna(Docente)
     * @see #elimina(Docente)
     */
    void inserisci(Docente docente) throws PersistenzaException;

    /**
     * @brief Sostituisce i dati di un docente già salvato.
     *
     * Il docente da aggiornare è quello con la stessa e-mail di `docente`.
     *
     * @pre `docente != null` ed esiste un docente salvato con la stessa e-mail.
     * @post Nome e cognome salvati coincidono con quelli di `docente`.
     *
     * @param[in] docente Docente con i nuovi dati.
     * @throws PersistenzaException se il salvataggio non riesce; in questo
     *         caso i dati salvati sono rimasti quelli precedenti.
     * @see #inserisci(Docente)
     */
    void aggiorna(Docente docente) throws PersistenzaException;

    /**
     * @brief Elimina un docente salvato.
     *
     * @pre `docente != null`, il docente è salvato e nessuna prenotazione
     *      salvata lo riferisce (NF7).
     * @post Il docente non è più salvato.
     *
     * @param[in] docente Docente da eliminare.
     * @throws PersistenzaException se l'eliminazione non riesce; in questo
     *         caso il docente è ancora salvato.
     * @see #inserisci(Docente)
     */
    void elimina(Docente docente) throws PersistenzaException;
}
