/**
 * @file DepositoPrenotazioniJdbc.java
 * @brief Definisce la classe DepositoPrenotazioniJdbc.
 * @author Federica Salerno
 * @date 6 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.persistenza.jdbc;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.persistenza.DepositoPrenotazioni;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.util.List;

/**
 * @brief Realizzazione di DepositoPrenotazioni su database PostgreSQL tramite JDBC.
 *
 * Usa le tabelle `prenotazione` e `serie`. Contiene solo le istruzioni SQL:
 * connessione e transazioni sono affidate a Database. Ogni metodo esegue le
 * proprie istruzioni in un'unica transazione: una serie e le sue occorrenze
 * sono salvate o cancellate tutte insieme oppure per nulla (NF9, FI3.12).
 *
 * La riga di `serie` è inserita insieme alle prime occorrenze ed è cancellata
 * quando non le resta più alcuna occorrenza.
 *
 * Il contratto di ogni metodo è quello di DepositoPrenotazioni.
 *
 * @see DepositoPrenotazioni
 * @see Database
 */
public class DepositoPrenotazioniJdbc implements DepositoPrenotazioni {

    private final Database database;

    /**
     * @brief Crea il deposito.
     *
     * @pre `database != null`
     *
     * @param[in] database Accesso al database da usare per tutte le operazioni.
     * @see Database
     */
    public DepositoPrenotazioniJdbc(Database database) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Legge tutte le righe di `prenotazione` e di `serie`.
     *
     * Ogni prenotazione è collegata all'aula con lo stesso codice e al
     * docente con la stessa e-mail presenti nelle liste ricevute; le
     * occorrenze con lo stesso `serie_id` condividono un solo oggetto Serie.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoPrenotazioni#caricaTutte(List, List).
     *
     * @param[in] aule Aule già caricate, a cui collegare le prenotazioni.
     * @param[in] docenti Docenti già caricati, a cui collegare le prenotazioni.
     * @return Le prenotazioni lette dal database, collegate ad aule, docenti
     *        e serie.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6).
     * @see DepositoPrenotazioni#caricaTutte(List<Aula>, List<Docente>)
     * @see Database#inTransazione
     */
    @Override
    public List<Prenotazione> caricaTutte(List<Aula> aule, List<Docente> docenti)
            throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce una riga in `prenotazione` per ogni elemento e, se serve, la riga di `serie`.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoPrenotazioni#inserisci(List).
     *
     * @param[in] prenotazioni Prenotazioni da salvare tutte insieme.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6).
     * @see DepositoPrenotazioni#inserisci(List<Prenotazione>)
     * @see Database#inTransazione
     */
    @Override
    public void inserisci(List<Prenotazione> prenotazioni) throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna la riga di `prenotazione` con lo stesso identificativo, senza toccare `serie_id`.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoPrenotazioni#aggiorna(Prenotazione).
     *
     * @param[in] prenotazione Prenotazione con i dati da salvare.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6).
     * @see DepositoPrenotazioni#aggiorna(Prenotazione)
     * @see Database#inTransazione
     */
    @Override
    public void aggiorna(Prenotazione prenotazione) throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cancella le righe di `prenotazione` e le righe di `serie` rimaste senza occorrenze.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoPrenotazioni#elimina(List).
     *
     * @param[in] prenotazioni Prenotazioni da eliminare tutte insieme.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6).
     * @see DepositoPrenotazioni#elimina(List<Prenotazione>)
     * @see Database#inTransazione
     */
    @Override
    public void elimina(List<Prenotazione> prenotazioni) throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
