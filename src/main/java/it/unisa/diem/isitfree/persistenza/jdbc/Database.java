/**
 * @file Database.java
 * @brief Definisce la classe Database.
 * @author Federica Salerno
 * @date 6 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.persistenza.jdbc;

import it.unisa.diem.isitfree.persistenza.PersistenzaException;

/**
 * @brief Accesso al database PostgreSQL: connessione e transazioni (IS1).
 *
 * Raccoglie in un punto solo ciò che altrimenti sarebbe ripetuto in ogni
 * metodo dei depositi JDBC: aprire la connessione, eseguire, confermare o
 * annullare, chiudere, tradurre gli errori. Per ogni operazione apre una
 * nuova connessione: con un solo utente che compie un'operazione alla volta
 * non serve un insieme di connessioni condivise.
 *
 * Riceve i parametri di connessione nel costruttore e non sa da dove
 * provengono (NF10).
 *
 * Schema creato da preparaSchema():
 * - `aula(codice PK, nome, edificio, piano, capienza > 0)`
 * - `aula_dotazione(aula_codice PK/FK, dotazione PK)`
 * - `docente(email PK, nome, cognome)`
 * - `serie(id PK, data_termine)`
 * - `prenotazione(id PK, aula_codice FK, docente_email FK, tipo,
 *   denominazione, data, ora_inizio, ora_fine > ora_inizio, serie_id FK
 *   facoltativa)`
 *
 * Codice dell'aula ed e-mail del docente sono univoci senza distinguere
 * maiuscole e minuscole. Le chiavi esterne della prenotazione impediscono di
 * eliminare un'aula o un docente con prenotazioni (NF7).
 *
 * @see OperazioneSql
 * @see DepositoAuleJdbc
 * @see DepositoDocentiJdbc
 * @see DepositoPrenotazioniJdbc
 * @see PersistenzaException
 */
public class Database {

    private final String url;
    private final String utente;
    private final String password;

    /**
     * @brief Crea l'oggetto di accesso al database, senza ancora collegarsi.
     *
     * @pre `url != null && utente != null && password != null`
     * @post Nessuna connessione è stata aperta.
     *
     * @param[in] url Indirizzo JDBC del database
     *                (es. `jdbc:postgresql://host:5432/nome`).
     * @param[in] utente Nome utente del database.
     * @param[in] password Password dell'utente.
     * @see #preparaSchema()
     */
    public Database(String url, String utente, String password) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Crea le tabelle del database, se non esistono già.
     *
     * Va chiamato all'avvio, prima di leggere l'archivio: con un database
     * nuovo l'applicazione parte così con un archivio vuoto (FI5.4).
     *
     * @post Tutte le tabelle dello schema esistono; i dati già presenti non
     *       sono modificati.
     *
     * @throws PersistenzaException se il database non è raggiungibile (rete
     *         assente, server non attivo, credenziali errate) o la creazione
     *         non riesce (FI5.5).
     * @see #inTransazione
     */
    public void preparaSchema() throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Esegue un'operazione in una transazione (NF9).
     *
     * Apre una connessione, esegue l'operazione e conferma la transazione. Se
     * l'operazione solleva un'eccezione la transazione è annullata. In ogni
     * caso la connessione viene chiusa.
     *
     * Il metodo è `final`: la gestione della transazione resta scritta in
     * questo punto solo e non può essere ridefinita.
     *
     * @pre `operazione != null`
     * @post Se il metodo termina normalmente, tutte le modifiche fatte
     *       dall'operazione sono salvate.
     * @post Se il metodo solleva un'eccezione, nessuna modifica fatta
     *       dall'operazione è salvata.
     * @post La connessione usata è chiusa.
     *
     * @tparam T Tipo del risultato dell'operazione.
     * @param[in] operazione Istruzioni SQL da eseguire.
     * @return Il risultato restituito dall'operazione.
     * @throws PersistenzaException se il database non è raggiungibile oppure
     *         l'operazione non riesce; una `SQLException` è tradotta in
     *         PersistenzaException e conservata come causa.
     * @see OperazioneSql#esegui(Connection)
     * @see PersistenzaException
     */
    public final <T> T inTransazione(OperazioneSql<T> operazione) throws PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
