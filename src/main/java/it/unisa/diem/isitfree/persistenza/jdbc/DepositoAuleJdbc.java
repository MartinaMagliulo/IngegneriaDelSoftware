/**
 * @file DepositoAuleJdbc.java
 * @brief Definisce la classe DepositoAuleJdbc.
 * @author Federica Salerno
 * @date 6 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.persistenza.jdbc;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.persistenza.DepositoAule;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.util.List;

/**
 * @brief Realizzazione di DepositoAule su database PostgreSQL tramite JDBC.
 *
 * Usa le tabelle `aula` e `aula_dotazione`. Contiene solo le istruzioni SQL:
 * connessione e transazioni sono affidate a Database. Ogni metodo esegue le
 * proprie istruzioni in un'unica transazione, quindi un'aula e le sue
 * dotazioni sono salvate insieme oppure per nulla (NF9).
 *
 * Il contratto di ogni metodo è quello di DepositoAule.
 *
 * @see DepositoAule
 * @see Database
 */
public class DepositoAuleJdbc implements DepositoAule {

    private final Database database;

    /**
     * @brief Crea il deposito.
     *
     * @pre `database != null`
     *
     * @param[in] database Accesso al database da usare per tutte le operazioni.
     * @see Database
     */
    public DepositoAuleJdbc(Database database) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Legge tutte le righe di `aula` con le relative righe di `aula_dotazione`.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoAule#caricaTutte().
     *
     * @return Le aule lette dal database, ciascuna con le proprie dotazioni.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6).
     * @see DepositoAule#caricaTutte()
     * @see Database#inTransazione
     */
    @Override
    public List<Aula> caricaTutte() throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce una riga in `aula` e una riga in `aula_dotazione` per ogni dotazione.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoAule#inserisci(Aula).
     *
     * @param[in] aula Aula da salvare.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6).
     * @see DepositoAule#inserisci(Aula)
     * @see Database#inTransazione
     */
    @Override
    public void inserisci(Aula aula) throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna la riga di `aula` e sostituisce le righe di `aula_dotazione`.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoAule#aggiorna(Aula).
     *
     * @param[in] aula Aula con i dati da salvare.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6).
     * @see DepositoAule#aggiorna(Aula)
     * @see Database#inTransazione
     */
    @Override
    public void aggiorna(Aula aula) throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cancella la riga di `aula`; le righe di `aula_dotazione` sono cancellate a cascata.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoAule#elimina(Aula).
     *
     * @param[in] aula Aula da eliminare.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6).
     * @see DepositoAule#elimina(Aula)
     * @see Database#inTransazione
     */
    @Override
    public void elimina(Aula aula) throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
