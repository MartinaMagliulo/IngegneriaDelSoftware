/**
 * @file DepositoAule.java
 * @brief Definisce l'interfaccia DepositoAule.
 * @author Federica Salerno
 * @date 5 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.persistenza;

import it.unisa.diem.isitfree.dominio.Aula;
import java.util.List;

/**
 * @brief Salvataggio e rilettura delle aule nell'archivio permanente (FI5.1).
 *
 * È l'astrazione da cui dipende la logica applicativa: il contratto non nomina
 * né SQL né transazioni. La realizzano
 * it.unisa.diem.isitfree.persistenza.jdbc.DepositoAuleJdbc e, nei test, un
 * deposito che tiene i dati in memoria. Ogni realizzazione deve rispettare
 * questo contratto senza aggiungere precondizioni.
 *
 * Ogni operazione di modifica è salvata per intero oppure per nulla (NF9): se
 * solleva PersistenzaException, l'archivio permanente è rimasto com'era.
 *
 * @see Aula
 * @see DepositoDocenti
 * @see DepositoPrenotazioni
 * @see PersistenzaException
 */
public interface DepositoAule {

    /**
     * @brief Legge tutte le aule salvate, con le loro dotazioni (FI5.3).
     *
     * @post L'archivio permanente non è modificato.
     *
     * @return Le aule salvate, in ordine qualsiasi; lista vuota se non ce ne
     *         sono (FI5.4).
     * @throws PersistenzaException se l'archivio permanente non è raggiungibile
     *         o contiene dati che non rispettano le regole del dominio.
     * @see DepositoPrenotazioni#caricaTutte(List<Aula>, List<Docente>)
     */
    List<Aula> caricaTutte() throws PersistenzaException;

    /**
     * @brief Salva una nuova aula con le sue dotazioni.
     *
     * @pre `aula != null` e nessuna aula salvata ha lo stesso codice.
     * @post L'aula è salvata: una successiva caricaTutte() la restituisce con
     *       gli stessi dati (ED4.1).
     *
     * @param[in] aula Aula da salvare.
     * @throws PersistenzaException se il salvataggio non riesce; in questo
     *         caso nulla è stato salvato.
     * @see #aggiorna(Aula)
     * @see #elimina(Aula)
     */
    void inserisci(Aula aula) throws PersistenzaException;

    /**
     * @brief Sostituisce i dati di un'aula già salvata.
     *
     * L'aula da aggiornare è quella con lo stesso codice di `aula`.
     *
     * @pre `aula != null` ed esiste un'aula salvata con lo stesso codice.
     * @post Nome, edificio, piano, capienza e dotazioni salvati coincidono con
     *       quelli di `aula`.
     *
     * @param[in] aula Aula con i nuovi dati.
     * @throws PersistenzaException se il salvataggio non riesce; in questo
     *         caso i dati salvati sono rimasti quelli precedenti.
     * @see #inserisci(Aula)
     */
    void aggiorna(Aula aula) throws PersistenzaException;

    /**
     * @brief Elimina un'aula salvata, con le sue dotazioni.
     *
     * @pre `aula != null`, l'aula è salvata e nessuna prenotazione salvata la
     *      riferisce (NF7).
     * @post L'aula non è più salvata.
     *
     * @param[in] aula Aula da eliminare.
     * @throws PersistenzaException se l'eliminazione non riesce; in questo
     *         caso l'aula è ancora salvata.
     * @see #inserisci(Aula)
     */
    void elimina(Aula aula) throws PersistenzaException;
}
