/**
 * @file DepositoPrenotazioni.java
 * @brief Definisce l'interfaccia DepositoPrenotazioni.
 * @author Federica Salerno
 * @date 6 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.persistenza;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import java.util.List;

/**
 * @brief Salvataggio e rilettura delle prenotazioni nell'archivio permanente (FI5.1).
 *
 * È l'astrazione da cui dipende la logica applicativa: il contratto non nomina
 * né SQL né transazioni. La realizzano
 * it.unisa.diem.isitfree.persistenza.jdbc.DepositoPrenotazioniJdbc e, nei
 * test, un deposito che tiene i dati in memoria. Ogni realizzazione deve
 * rispettare questo contratto senza aggiungere precondizioni.
 *
 * Inserimento ed eliminazione ricevono una lista perché una serie va salvata
 * o cancellata tutta insieme: l'operazione riguarda tutte le prenotazioni
 * della lista oppure nessuna (NF9, FI3.12). Insieme alle prenotazioni sono
 * salvati i dati della serie a cui appartengono (ED3.2).
 *
 * @see Prenotazione
 * @see DepositoAule
 * @see DepositoDocenti
 * @see PersistenzaException
 */
public interface DepositoPrenotazioni {

    /**
     * @brief Legge tutte le prenotazioni salvate e le collega ad aule e docenti (FI5.3).
     *
     * Le prenotazioni restituite riferiscono gli oggetti contenuti nelle due
     * liste ricevute, non copie. Le occorrenze della stessa serie riferiscono
     * lo stesso oggetto it.unisa.diem.isitfree.dominio.Serie.
     *
     * @pre `aule != null && docenti != null`; le due liste contengono tutte
     *      le aule e tutti i docenti salvati (risultato di
     *      DepositoAule#caricaTutte() e DepositoDocenti#caricaTutti()).
     * @post L'archivio permanente non è modificato.
     *
     * @param[in] aule Aule già caricate.
     * @param[in] docenti Docenti già caricati.
     * @return Le prenotazioni salvate, in ordine qualsiasi; lista vuota se
     *         non ce ne sono (FI5.4).
     * @throws PersistenzaException se l'archivio permanente non è
     *         raggiungibile, contiene dati che non rispettano le regole del
     *         dominio oppure una prenotazione riferisce un'aula o un docente
     *         assenti dalle liste.
     * @see DepositoAule#caricaTutte()
     * @see DepositoDocenti#caricaTutti()
     */
    List<Prenotazione> caricaTutte(List<Aula> aule, List<Docente> docenti)
            throws PersistenzaException;

    /**
     * @brief Salva una o più nuove prenotazioni, tutte insieme.
     *
     * @pre `prenotazioni != null`, la lista non è vuota, nessuna delle
     *      prenotazioni è già salvata e l'aula e il docente di ciascuna sono
     *      salvati.
     * @post Tutte le prenotazioni della lista sono salvate, con i dati della
     *       loro serie se ne hanno una.
     *
     * @param[in] prenotazioni Prenotazioni da salvare: un elemento per una
     *                         prenotazione singola, tutte le occorrenze per
     *                         una serie.
     * @throws PersistenzaException se il salvataggio non riesce; in questo
     *         caso nessuna prenotazione della lista è stata salvata.
     * @see #aggiorna(Prenotazione)
     * @see #elimina(List<Prenotazione>)
     */
    void inserisci(List<Prenotazione> prenotazioni) throws PersistenzaException;

    /**
     * @brief Sostituisce i dati di una prenotazione già salvata.
     *
     * La prenotazione da aggiornare è quella con lo stesso identificativo di
     * `prenotazione`. La serie di appartenenza non cambia (FI4.9).
     *
     * @pre `prenotazione != null` ed esiste una prenotazione salvata con lo
     *      stesso identificativo; l'aula e il docente indicati sono salvati.
     * @post Aula, docente, tipo, denominazione, data e orari salvati
     *       coincidono con quelli di `prenotazione`.
     *
     * @param[in] prenotazione Prenotazione con i nuovi dati.
     * @throws PersistenzaException se il salvataggio non riesce; in questo
     *         caso i dati salvati sono rimasti quelli precedenti.
     * @see #inserisci(List<Prenotazione>)
     */
    void aggiorna(Prenotazione prenotazione) throws PersistenzaException;

    /**
     * @brief Elimina una o più prenotazioni salvate, tutte insieme.
     *
     * @pre `prenotazioni != null`, la lista non è vuota e tutte le
     *      prenotazioni sono salvate.
     * @post Nessuna prenotazione della lista è più salvata.
     *
     * @param[in] prenotazioni Prenotazioni da eliminare.
     * @throws PersistenzaException se l'eliminazione non riesce; in questo
     *         caso tutte le prenotazioni della lista sono ancora salvate.
     * @see #inserisci(List<Prenotazione>)
     */
    void elimina(List<Prenotazione> prenotazioni) throws PersistenzaException;
}
