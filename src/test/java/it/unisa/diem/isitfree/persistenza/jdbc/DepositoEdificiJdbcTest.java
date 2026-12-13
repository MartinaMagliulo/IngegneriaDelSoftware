/**
 * @file DepositoEdificiJdbcTest.java
 * @brief Test di unità della classe DepositoEdificiJdbc.
 * @author Federica Salerno
 * @date 13 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.persistenza.jdbc;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.isitfree.dominio.Edificio;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @brief Verifica la lettura dell'elenco fisso degli edifici (ED1.3).
 *
 * Richiede il database di prova (DatabaseDiProva): senza, i test sono saltati.
 * La tabella `edificio` non è svuotata tra un test e l'altro, perché schema.sql
 * la riempie con gli edifici predefiniti E1, E2 ed E3: prima e dopo ogni test
 * sono tolte solo le righe aggiunte dai test.
 *
 * Casi di test: UTC37.1–UTC37.6 (modello della lezione 18).
 */
public class DepositoEdificiJdbcTest {

    /** @brief Toglie gli edifici aggiunti dai test, lasciando quelli di schema.sql. */
    private static final String TOGLI_AGGIUNTI = "DELETE FROM edificio WHERE codice NOT IN ('E1', 'E2', 'E3')";

    private Database database;
    private DepositoEdificiJdbc deposito;

    /**
     * @brief Prepara il database, con gli edifici predefiniti, e il deposito.
     *
     * @throws PersistenzaException se il database non si prepara (il test fallisce).
     */
    @BeforeEach
    public void setUp() throws PersistenzaException {
        database = DatabaseDiProva.prepara();
        DatabaseDiProva.esegui(database, TOGLI_AGGIUNTI);
        deposito = new DepositoEdificiJdbc(database);
    }

    /**
     * @brief Toglie gli edifici aggiunti dal test.
     *
     * @throws PersistenzaException se il comando non riesce.
     */
    @AfterEach
    public void tearDown() throws PersistenzaException {
        if (database != null) {
            DatabaseDiProva.esegui(database, TOGLI_AGGIUNTI);
        }
    }

    /**
     * @brief Restituisce i codici degli edifici, nell'ordine.
     *
     * @param[in] edifici Edifici letti.
     * @return I codici.
     */
    private static List<String> codici(List<Edificio> edifici) {
        List<String> codici = new ArrayList<>();
        for (Edificio edificio : edifici) {
            codici.add(edificio.getCodice());
        }
        return codici;
    }

    /**
     * @brief UTC37.1 Test DepositoEdificiJdbc – Edifici predefiniti di schema.sql (ED1.3).
     *
     * @par Test items
     * class DepositoEdificiJdbc: costruttore, caricaTutti; class Edificio: getCodice,
     * getNumeroPiani, getPianoMinimo
     * @par Input
     * database appena preparato.
     * @par Oracle
     * E1 (4 piani dal -1), E2 (3 piani dal -1), E3 (3 piani dallo 0), in quest'ordine.
     */
    @Test
    public void testEdificiPredefiniti() throws PersistenzaException {
        List<Edificio> edifici = deposito.caricaTutti();
        assertEquals(Arrays.asList("E1", "E2", "E3"), codici(edifici));
        assertEquals(4, edifici.get(0).getNumeroPiani());
        assertEquals(-1, edifici.get(0).getPianoMinimo());
        assertEquals(3, edifici.get(1).getNumeroPiani());
        assertEquals(-1, edifici.get(1).getPianoMinimo());
        assertEquals(3, edifici.get(2).getNumeroPiani());
        assertEquals(0, edifici.get(2).getPianoMinimo());
    }

    /**
     * @brief UTC37.2 Test DepositoEdificiJdbc – Ordine per codice senza distinguere le maiuscole.
     *
     * @par Test items
     * class DepositoEdificiJdbc: caricaTutti
     * @par Input
     * edifici "a9" e "F1" aggiunti alla tabella.
     * @par Oracle
     * a9, E1, E2, E3, F1.
     */
    @Test
    public void testOrdinePerCodice() throws PersistenzaException {
        DatabaseDiProva.esegui(database, "INSERT INTO edificio (codice, numero_piani, piano_minimo) VALUES "
                + "('F1', 2, 0), ('a9', 1, 0)");
        assertEquals(Arrays.asList("a9", "E1", "E2", "E3", "F1"), codici(deposito.caricaTutti()));
    }

    /**
     * @brief UTC37.3 Test DepositoEdificiJdbc – Il database rifiuta un edificio senza piani.
     *
     * @par Test items
     * class Database: inTransazione (tramite DatabaseDiProva.esegui); vincolo
     * edificio_numero_piani_positivo
     * @par Input
     * inserimento di un edificio con 0 piani.
     * @par Oracle
     * PersistenzaException; l'elenco resta quello predefinito.
     */
    @Test
    public void testEdificioSenzaPianiRifiutato() throws PersistenzaException {
        assertThrows(PersistenzaException.class, () -> DatabaseDiProva.esegui(database,
                "INSERT INTO edificio (codice, numero_piani, piano_minimo) VALUES ('Z1', 0, 0)"));
        assertEquals(3, deposito.caricaTutti().size());
    }

    /**
     * @brief UTC37.4 Test DepositoEdificiJdbc – Riga con dati non validi.
     *
     * @par Test items
     * class DepositoEdificiJdbc: caricaTutti; class PersistenzaException: getMessage
     * @par Input
     * edificio con il codice di soli spazi, scritto direttamente nel database.
     * @par Oracle
     * PersistenzaException che parla di dati non validi.
     */
    @Test
    public void testRigaNonValida() throws PersistenzaException {
        DatabaseDiProva.esegui(database,
                "INSERT INTO edificio (codice, numero_piani, piano_minimo) VALUES ('   ', 2, 0)");
        PersistenzaException e = assertThrows(PersistenzaException.class, deposito::caricaTutti);
        assertTrue(e.getMessage().contains("dati non validi"));
    }

    /**
     * @brief UTC37.5 Test DepositoEdificiJdbc – Preparare di nuovo lo schema non duplica gli edifici.
     *
     * @par Test items
     * class Database: preparaSchema; class DepositoEdificiJdbc: caricaTutti
     * @par Input
     * preparaSchema() eseguito una seconda volta.
     * @par Oracle
     * ancora i soli tre edifici predefiniti.
     */
    @Test
    public void testSchemaRipetuto() throws PersistenzaException {
        database.preparaSchema();
        assertEquals(Arrays.asList("E1", "E2", "E3"), codici(deposito.caricaTutti()));
    }

    /**
     * @brief UTC37.6 Test DepositoEdificiJdbc – Database non raggiungibile (FI5.5).
     *
     * @par Test items
     * class DepositoEdificiJdbc: caricaTutti
     * @par Input
     * credenziali errate.
     * @par Oracle
     * PersistenzaException.
     */
    @Test
    public void testDatabaseNonRaggiungibile() {
        DepositoEdificiJdbc irraggiungibile = new DepositoEdificiJdbc(DatabaseDiProva.conPasswordErrata());
        assertThrows(PersistenzaException.class, irraggiungibile::caricaTutti);
    }
}
