/**
 * @file DepositoEdificiJdbc.java
 * @brief Definisce la classe DepositoEdificiJdbc.
 * @author Federica Salerno
 * @date 13 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.persistenza.jdbc;

import it.unisa.diem.isitfree.dominio.Edificio;
import it.unisa.diem.isitfree.persistenza.DepositoEdifici;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Realizzazione di DepositoEdifici su database PostgreSQL tramite JDBC.
 *
 * Legge la tabella `edificio`, che schema.sql crea e riempie con l'elenco
 * fisso degli edifici. Connessione e transazioni sono affidate a Database.
 *
 * Il contratto del metodo è quello di DepositoEdifici.
 *
 * @see DepositoEdifici
 * @see Database
 * @see DepositoAuleJdbc
 */
public class DepositoEdificiJdbc implements DepositoEdifici {

    /** @brief Lettura di tutti gli edifici, ordinati per codice. */
    private static final String SQL_LEGGI_EDIFICI =
            "SELECT codice, numero_piani, piano_minimo FROM edificio ORDER BY lower(codice)";

    /** @brief Messaggio per un edificio salvato con dati non validi; `%s` è il codice. */
    private static final String MESSAGGIO_EDIFICIO_NON_VALIDO =
            "Il database contiene dati non validi per l'edificio %s.";

    private final Database database;

    /**
     * @brief Crea il deposito.
     *
     * @pre `database != null`
     *
     * @param[in] database Accesso al database da usare.
     * @see Database
     */
    public DepositoEdificiJdbc(Database database) {
        this.database = database;
    }

    /**
     * @brief Legge tutte le righe di `edificio`.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoEdifici#caricaTutti().
     *
     * @return Gli edifici letti dal database, ordinati per codice.
     * @throws PersistenzaException se il database non è raggiungibile,
     *         l'operazione non riesce (FI5.5, FI5.6) o una riga non è valida.
     * @see DepositoEdifici#caricaTutti()
     * @see Database#inTransazione
     */
    @Override
    public List<Edificio> caricaTutti() throws PersistenzaException {
        return database.inTransazione(connessione -> {
            List<Edificio> edifici = new ArrayList<>();
            try (PreparedStatement comando = connessione.prepareStatement(SQL_LEGGI_EDIFICI);
                    ResultSet righe = comando.executeQuery()) {
                while (righe.next()) {
                    String codice = righe.getString("codice");
                    try {
                        edifici.add(new Edificio(codice, righe.getInt("numero_piani"),
                                righe.getInt("piano_minimo")));
                    } catch (IllegalArgumentException e) {
                        throw new PersistenzaException(
                                String.format(MESSAGGIO_EDIFICIO_NON_VALIDO, codice), e);
                    }
                }
            }
            return edifici;
        });
    }
}
