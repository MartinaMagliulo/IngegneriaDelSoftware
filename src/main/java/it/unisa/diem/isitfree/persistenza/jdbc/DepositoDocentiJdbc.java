/**
 * @file DepositoDocentiJdbc.java
 * @brief Definisce la classe DepositoDocentiJdbc.
 * @author Federica Salerno
 * @date 6 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.persistenza.jdbc;

import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.persistenza.DepositoDocenti;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.util.List;

/**
 * @brief Realizzazione di DepositoDocenti su database PostgreSQL tramite JDBC.
 *
 * Usa la tabella `docente`. Contiene solo le istruzioni SQL: connessione e
 * transazioni sono affidate a Database.
 *
 * Il contratto di ogni metodo è quello di DepositoDocenti.
 *
 * @see DepositoDocenti
 * @see Database
 */
public class DepositoDocentiJdbc implements DepositoDocenti {

    private final Database database;

    /**
     * @brief Crea il deposito.
     *
     * @pre `database != null`
     *
     * @param[in] database Accesso al database da usare per tutte le operazioni.
     * @see Database
     */
    public DepositoDocentiJdbc(Database database) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Legge tutte le righe di `docente`.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoDocenti#caricaTutti().
     *
     * @return I docenti letti dal database.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6).
     * @see DepositoDocenti#caricaTutti()
     * @see Database#inTransazione
     */
    @Override
    public List<Docente> caricaTutti() throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce una riga in `docente`.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoDocenti#inserisci(Docente).
     *
     * @param[in] docente Docente da salvare.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6).
     * @see DepositoDocenti#inserisci(Docente)
     * @see Database#inTransazione
     */
    @Override
    public void inserisci(Docente docente) throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna nome e cognome nella riga di `docente`.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoDocenti#aggiorna(Docente).
     *
     * @param[in] docente Docente con i dati da salvare.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6).
     * @see DepositoDocenti#aggiorna(Docente)
     * @see Database#inTransazione
     */
    @Override
    public void aggiorna(Docente docente) throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cancella la riga di `docente`.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoDocenti#elimina(Docente).
     *
     * @param[in] docente Docente da eliminare.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6).
     * @see DepositoDocenti#elimina(Docente)
     * @see Database#inTransazione
     */
    @Override
    public void elimina(Docente docente) throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
