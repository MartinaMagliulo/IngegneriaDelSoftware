/**
 * @file OperazioneSql.java
 * @brief Definisce l'interfaccia OperazioneSql.
 * @author Federica Salerno
 * @date 6 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.persistenza.jdbc;

import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * @brief Gruppo di istruzioni SQL da eseguire in un'unica transazione.
 *
 * È il parametro di Database#inTransazione(OperazioneSql): i depositi JDBC
 * scrivono qui le sole istruzioni SQL, mentre apertura della connessione,
 * conferma, annullamento e chiusura sono compito di Database.
 *
 * Avendo un solo metodo, può essere scritta come espressione lambda.
 *
 * @tparam T Tipo del risultato dell'operazione; `Void` se non restituisce nulla.
 *
 * @see Database#inTransazione
 */
@FunctionalInterface
public interface OperazioneSql<T> {

    /**
     * @brief Esegue le istruzioni SQL sulla connessione ricevuta.
     *
     * @pre `connessione != null`, è aperta e ha una transazione in corso.
     * @post L'operazione non ha confermato né annullato la transazione e non
     *       ha chiuso la connessione: lo fa chi l'ha chiamata.
     *
     * @param[in] connessione Connessione al database su cui lavorare.
     * @return Il risultato dell'operazione (es. la lista degli oggetti letti),
     *         oppure `null` se l'operazione non produce un risultato.
     * @throws SQLException se un'istruzione SQL non riesce.
     * @throws PersistenzaException se i dati letti non rispettano le regole
     *         del dominio.
     * @see Database#inTransazione
     */
    T esegui(Connection connessione) throws SQLException, PersistenzaException;
}
