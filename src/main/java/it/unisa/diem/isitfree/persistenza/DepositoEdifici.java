/**
 * @file DepositoEdifici.java
 * @brief Definisce l'interfaccia DepositoEdifici.
 * @author Federica Salerno
 * @date 13 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.persistenza;

import it.unisa.diem.isitfree.dominio.Edificio;
import java.util.List;

/**
 * @brief Lettura dell'elenco fisso degli edifici dall'archivio permanente (ED1.3).
 *
 * Gli edifici non si inseriscono, non si modificano e non si eliminano
 * dall'applicazione: per questo l'interfaccia ha solo la lettura. La realizza
 * it.unisa.diem.isitfree.persistenza.jdbc.DepositoEdificiJdbc; nei test basta
 * una lista di edifici.
 *
 * @see Edificio
 * @see DepositoAule
 * @see PersistenzaException
 */
public interface DepositoEdifici {

    /**
     * @brief Legge tutti gli edifici salvati, con il numero dei loro piani.
     *
     * @post L'archivio permanente non è modificato.
     *
     * @return Gli edifici salvati, ordinati per codice; lista vuota se non ce
     *         ne sono.
     * @throws PersistenzaException se l'archivio permanente non è raggiungibile
     *         o contiene un edificio con dati non validi (codice vuoto o
     *         numero dei piani non maggiore di zero).
     * @see DepositoAule#caricaTutte()
     */
    List<Edificio> caricaTutti() throws PersistenzaException;
}
