/**
 * @file DepositoDocentiJdbc.java
 * @brief Definisce la classe DepositoDocentiJdbc.
 * @author Federica Salerno
 * @date 10 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.persistenza.jdbc;

import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.persistenza.DepositoDocenti;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Realizzazione di DepositoDocenti su database PostgreSQL tramite JDBC.
 *
 * Usa la tabella `docente`. Contiene solo le istruzioni SQL: connessione e
 * transazioni sono affidate a Database.
 *
 * Il docente da aggiornare o eliminare è cercato per e-mail senza
 * distinguere maiuscole e minuscole, come fa Docente#haEmail(String).
 *
 * Il contratto di ogni metodo è quello di DepositoDocenti.
 *
 * @see DepositoDocenti
 * @see Database
 */
public class DepositoDocentiJdbc implements DepositoDocenti {

    /** @brief Lettura di tutti i docenti. */
    private static final String SQL_LEGGI_DOCENTI =
            "SELECT email, nome, cognome FROM docente";
    /** @brief Inserimento di un docente. */
    private static final String SQL_INSERISCI_DOCENTE =
            "INSERT INTO docente (email, nome, cognome) VALUES (?, ?, ?)";
    /** @brief Aggiornamento di nome e cognome di un docente. */
    private static final String SQL_AGGIORNA_DOCENTE =
            "UPDATE docente SET nome = ?, cognome = ? WHERE lower(email) = lower(?)";
    /** @brief Cancellazione di un docente. */
    private static final String SQL_ELIMINA_DOCENTE =
            "DELETE FROM docente WHERE lower(email) = lower(?)";

    /** @brief Messaggio per un docente salvato con dati non validi; `%s` è l'e-mail. */
    private static final String MESSAGGIO_DOCENTE_NON_VALIDO =
            "Il database contiene dati non validi per il docente %s.";
    /** @brief Messaggio per un docente da modificare o eliminare che non è salvato; `%s` è l'e-mail. */
    private static final String MESSAGGIO_DOCENTE_ASSENTE =
            "Salvataggio non riuscito: il docente %s non è presente nel database.";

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
        this.database = database;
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
        return database.inTransazione(connessione -> {
            List<Docente> docenti = new ArrayList<>();
            try (PreparedStatement comando = connessione.prepareStatement(SQL_LEGGI_DOCENTI);
                    ResultSet righe = comando.executeQuery()) {
                while (righe.next()) {
                    String email = righe.getString("email");
                    try {
                        docenti.add(new Docente(email, righe.getString("nome"),
                                righe.getString("cognome")));
                    } catch (DatiNonValidiException e) {
                        throw new PersistenzaException(
                                String.format(MESSAGGIO_DOCENTE_NON_VALIDO, email), e);
                    }
                }
            }
            return docenti;
        });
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
        database.inTransazione(connessione -> {
            try (PreparedStatement comando = connessione.prepareStatement(SQL_INSERISCI_DOCENTE)) {
                comando.setString(1, docente.getEmail());
                comando.setString(2, docente.getNome());
                comando.setString(3, docente.getCognome());
                comando.executeUpdate();
            }
            return null;
        });
    }

    /**
     * @brief Aggiorna nome e cognome nella riga di `docente`.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoDocenti#aggiorna(Docente).
     *
     * @param[in] docente Docente con i dati da salvare.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6), anche quando nessun
     *         docente salvato ha l'e-mail di `docente`.
     * @see DepositoDocenti#aggiorna(Docente)
     * @see Database#inTransazione
     */
    @Override
    public void aggiorna(Docente docente) throws PersistenzaException {
        database.inTransazione(connessione -> {
            try (PreparedStatement comando = connessione.prepareStatement(SQL_AGGIORNA_DOCENTE)) {
                comando.setString(1, docente.getNome());
                comando.setString(2, docente.getCognome());
                comando.setString(3, docente.getEmail());
                if (comando.executeUpdate() == 0) {
                    throw new PersistenzaException(
                            String.format(MESSAGGIO_DOCENTE_ASSENTE, docente.getEmail()));
                }
            }
            return null;
        });
    }

    /**
     * @brief Cancella la riga di `docente`.
     *
     * Precondizioni, postcondizioni ed eccezioni sono quelle di DepositoDocenti#elimina(Docente).
     *
     * @param[in] docente Docente da eliminare.
     * @throws PersistenzaException se il database non è raggiungibile o
     *         l'operazione non riesce (FI5.5, FI5.6), anche quando il docente
     *         ha prenotazioni salvate o non è salvato.
     * @see DepositoDocenti#elimina(Docente)
     * @see Database#inTransazione
     */
    @Override
    public void elimina(Docente docente) throws PersistenzaException {
        database.inTransazione(connessione -> {
            try (PreparedStatement comando = connessione.prepareStatement(SQL_ELIMINA_DOCENTE)) {
                comando.setString(1, docente.getEmail());
                if (comando.executeUpdate() == 0) {
                    throw new PersistenzaException(
                            String.format(MESSAGGIO_DOCENTE_ASSENTE, docente.getEmail()));
                }
            }
            return null;
        });
    }
}
