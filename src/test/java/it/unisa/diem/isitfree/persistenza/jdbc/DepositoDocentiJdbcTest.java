/**
 * @file DepositoDocentiJdbcTest.java
 * @brief Test di unità della classe DepositoDocentiJdbc.
 * @author Federica Salerno
 * @date 10 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.persistenza.jdbc;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @brief Verifica salvataggio, rilettura, modifica ed eliminazione dei docenti.
 *
 * Richiede il database di prova (DatabaseDiProva): senza, i test sono saltati.
 * Prima di ogni test le tabelle sono svuotate.
 *
 * Casi di test: UTC20.1–UTC20.7 (modello della lezione 18).
 */
public class DepositoDocentiJdbcTest {

    private Database database;
    private DepositoDocentiJdbc deposito;
    private Docente rossi;
    private Docente damico;

    /**
     * @brief Prepara il database vuoto, il deposito e due docenti non ancora salvati.
     */
    @BeforeEach
    public void setUp() throws Exception {
        database = DatabaseDiProva.prepara();
        deposito = new DepositoDocentiJdbc(database);
        rossi = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        damico = new Docente("roberto.damico@unisa.it", "Niccolò", "D'Amico");
    }

    /**
     * @brief Cerca in una lista il docente con l'e-mail indicata.
     *
     * @param[in] docenti Docenti in cui cercare.
     * @param[in] email E-mail cercata, con le stesse maiuscole.
     * @return Il docente trovato, oppure `null`.
     */
    private static Docente trova(List<Docente> docenti, String email) {
        for (Docente docente : docenti) {
            if (docente.getEmail().equals(email)) {
                return docente;
            }
        }
        return null;
    }

    /**
     * @brief Verifica che due docenti abbiano gli stessi dati, campo per campo.
     *
     * @param[in] atteso Docente con i dati attesi.
     * @param[in] letto Docente riletto dal database.
     */
    private static void assertStessiDati(Docente atteso, Docente letto) {
        assertNotNull(letto);
        assertEquals(atteso.getEmail(), letto.getEmail());
        assertEquals(atteso.getNome(), letto.getNome());
        assertEquals(atteso.getCognome(), letto.getCognome());
    }

    /**
     * @brief UTC20.1 Test DepositoDocentiJdbc – Lettura di un archivio vuoto (FI5.4).
     *
     * @par Test items
     * class DepositoDocentiJdbc: caricaTutti
     * @par Input
     * tabelle vuote.
     * @par Oracle
     * caricaTutti() restituisce una lista vuota.
     */
    @Test
    public void testCaricaTuttiArchivioVuoto() throws PersistenzaException {
        assertTrue(deposito.caricaTutti().isEmpty());
    }

    /**
     * @brief UTC20.2 Test DepositoDocentiJdbc – Inserimento e rilettura (ED4.1).
     *
     * @par Test items
     * class DepositoDocentiJdbc: inserisci, caricaTutti; class Docente: getEmail, getNome,
     * getCognome
     * @par Input
     * due docenti, uno con apostrofo nel cognome e lettera accentata nel nome.
     * @par Oracle
     * caricaTutti() restituisce due docenti con gli stessi dati, campo per campo.
     */
    @Test
    public void testInserisciECaricaTutti() throws PersistenzaException {
        deposito.inserisci(rossi);
        deposito.inserisci(damico);

        List<Docente> letti = deposito.caricaTutti();

        assertEquals(2, letti.size());
        assertStessiDati(rossi, trova(letti, "mario.rossi@unisa.it"));
        assertStessiDati(damico, trova(letti, "roberto.damico@unisa.it"));
    }

    /**
     * @brief UTC20.3 Test DepositoDocentiJdbc – E-mail già salvata con maiuscole diverse
     *        (seconda linea di difesa dello schema).
     *
     * @par Test items
     * class DepositoDocentiJdbc: inserisci, caricaTutti; class Docente: costruttore, getEmail,
     * getNome, getCognome
     * @par Input
     * `mario.rossi@unisa.it` salvato, poi inserimento di `Mario.Rossi@UNISA.it`.
     * @par Oracle
     * PersistenzaException; resta salvato il solo docente originale.
     */
    @Test
    public void testInserisciEmailGiaPresenteMaiuscole() throws Exception {
        deposito.inserisci(rossi);
        Docente doppione = new Docente("Mario.Rossi@UNISA.it", "Marco", "Rossetti");

        assertThrows(PersistenzaException.class, () -> deposito.inserisci(doppione));

        List<Docente> letti = deposito.caricaTutti();
        assertEquals(1, letti.size());
        assertStessiDati(rossi, letti.get(0));
    }

    /**
     * @brief UTC20.4 Test DepositoDocentiJdbc – Modifica di nome e cognome.
     *
     * @par Test items
     * class DepositoDocentiJdbc: inserisci, aggiorna, caricaTutti; class Docente: costruttore,
     * getEmail, getNome, getCognome
     * @par Input
     * docente salvato, poi aggiorna() con nome e cognome diversi.
     * @par Oracle
     * il docente riletto ha i nuovi nome e cognome e la stessa e-mail.
     */
    @Test
    public void testAggiorna() throws Exception {
        deposito.inserisci(rossi);
        Docente modificato = new Docente("mario.rossi@unisa.it", "Mariano", "Rossini");

        deposito.aggiorna(modificato);

        List<Docente> letti = deposito.caricaTutti();
        assertEquals(1, letti.size());
        assertStessiDati(modificato, letti.get(0));
    }

    /**
     * @brief UTC20.5 Test DepositoDocentiJdbc – Modifica con l'e-mail scritta con maiuscole
     *        diverse.
     *
     * @par Test items
     * class DepositoDocentiJdbc: inserisci, aggiorna, caricaTutti; class Docente: costruttore,
     * getEmail, getNome, getCognome
     * @par Input
     * `mario.rossi@unisa.it` salvato, aggiorna() con un docente di e-mail
     * `Mario.Rossi@unisa.it`.
     * @par Oracle
     * nome e cognome sono aggiornati e l'e-mail salvata resta `mario.rossi@unisa.it`.
     */
    @Test
    public void testAggiornaEmailMaiuscoleDiverse() throws Exception {
        deposito.inserisci(rossi);
        Docente modificato = new Docente("Mario.Rossi@unisa.it", "Mariano", "Rossini");

        deposito.aggiorna(modificato);

        Docente letto = deposito.caricaTutti().get(0);
        assertEquals("mario.rossi@unisa.it", letto.getEmail());
        assertEquals("Mariano", letto.getNome());
        assertEquals("Rossini", letto.getCognome());
    }

    /**
     * @brief UTC20.6 Test DepositoDocentiJdbc – Eliminazione.
     *
     * @par Test items
     * class DepositoDocentiJdbc: inserisci, elimina, caricaTutti; class Docente: getEmail,
     * getNome, getCognome
     * @par Input
     * due docenti salvati, eliminazione di uno.
     * @par Oracle
     * resta salvato solo l'altro.
     */
    @Test
    public void testElimina() throws PersistenzaException {
        deposito.inserisci(rossi);
        deposito.inserisci(damico);

        deposito.elimina(rossi);

        List<Docente> letti = deposito.caricaTutti();
        assertEquals(1, letti.size());
        assertStessiDati(damico, letti.get(0));
    }

    /**
     * @brief UTC20.7 Test DepositoDocentiJdbc – Rilettura di un docente che non rispetta le
     *        regole del dominio.
     *
     * @par Test items
     * class DepositoDocentiJdbc: caricaTutti; class OperazioneSql: esegui; class
     * PersistenzaException: getCause
     * @par Input
     * docente con e-mail senza chiocciola, scritto direttamente nel database.
     * @par Oracle
     * PersistenzaException con causa DatiNonValidiException.
     */
    @Test
    public void testCaricaTuttiDatiNonValidi() throws PersistenzaException {
        DatabaseDiProva.esegui(database, "INSERT INTO docente (email, nome, cognome) "
                + "VALUES ('mario.rossi.unisa.it', 'Mario', 'Rossi')");

        PersistenzaException eccezione = assertThrows(PersistenzaException.class,
                () -> deposito.caricaTutti());

        assertTrue(eccezione.getCause() instanceof DatiNonValidiException);
    }
}
