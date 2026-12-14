/**
 * @file DepositoAuleJdbcTest.java
 * @brief Test di unità della classe DepositoAuleJdbc.
 * @author Federica Salerno
 * @date 10 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.persistenza.jdbc;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.PeriodoIndisponibilita;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @brief Verifica salvataggio, rilettura, modifica ed eliminazione delle aule.
 *
 * Richiede il database di prova (DatabaseDiProva): senza, i test sono saltati.
 * Prima di ogni test le tabelle sono svuotate.
 *
 * Casi di test: UTC19.1–UTC19.10 (modello della lezione 18).
 */
public class DepositoAuleJdbcTest {

    private Database database;
    private DepositoAuleJdbc deposito;
    private Aula aulaConDotazioni;
    private Aula aulaSenzaDotazioni;

    /**
     * @brief Prepara il database vuoto, il deposito e due aule non ancora salvate.
     */
    @BeforeEach
    public void setUp() throws Exception {
        database = DatabaseDiProva.prepara();
        deposito = new DepositoAuleJdbc(database);
        aulaConDotazioni = new Aula("E1-101", "Aula 5", "E1", 1, 80,
                EnumSet.of(Dotazione.PROIETTORE, Dotazione.LAVAGNA_INTERATTIVA));
        aulaSenzaDotazioni = new Aula("E2-S01", "Aula Studio", "E2", -1, 24,
                EnumSet.noneOf(Dotazione.class));
    }

    /**
     * @brief Cerca in una lista l'aula con il codice indicato.
     *
     * @param[in] aule Aule in cui cercare.
     * @param[in] codice Codice cercato, con le stesse maiuscole.
     * @return L'aula trovata, oppure `null`.
     */
    private static Aula trova(List<Aula> aule, String codice) {
        for (Aula aula : aule) {
            if (aula.getCodice().equals(codice)) {
                return aula;
            }
        }
        return null;
    }

    /**
     * @brief Verifica che due aule abbiano gli stessi dati, campo per campo.
     *
     * @param[in] attesa Aula con i dati attesi.
     * @param[in] letta Aula riletta dal database.
     */
    private static void assertStessiDati(Aula attesa, Aula letta) {
        assertNotNull(letta);
        assertEquals(attesa.getCodice(), letta.getCodice());
        assertEquals(attesa.getNome(), letta.getNome());
        assertEquals(attesa.getEdificio(), letta.getEdificio());
        assertEquals(attesa.getPiano(), letta.getPiano());
        assertEquals(attesa.getCapienza(), letta.getCapienza());
        assertEquals(attesa.getDotazioni(), letta.getDotazioni());
    }

    /**
     * @brief UTC19.1 Test DepositoAuleJdbc – Lettura di un archivio vuoto (FI5.4).
     *
     * @par Test items
     * class DepositoAuleJdbc: caricaTutte
     * @par Input
     * tabelle vuote.
     * @par Oracle
     * caricaTutte() restituisce una lista vuota.
     */
    @Test
    public void testCaricaTutteArchivioVuoto() throws PersistenzaException {
        assertTrue(deposito.caricaTutte().isEmpty());
    }

    /**
     * @brief UTC19.2 Test DepositoAuleJdbc – Inserimento e rilettura (ED4.1).
     *
     * @par Test items
     * class DepositoAuleJdbc: inserisci, caricaTutte; class Aula: getCodice, getNome,
     * getEdificio, getPiano, getCapienza, getDotazioni
     * @par Input
     * un'aula con due dotazioni e un'aula senza dotazioni al piano -1.
     * @par Oracle
     * caricaTutte() restituisce due aule con gli stessi dati, campo per campo, comprese le
     * dotazioni.
     */
    @Test
    public void testInserisciECaricaTutte() throws PersistenzaException {
        deposito.inserisci(aulaConDotazioni);
        deposito.inserisci(aulaSenzaDotazioni);

        List<Aula> lette = deposito.caricaTutte();

        assertEquals(2, lette.size());
        assertStessiDati(aulaConDotazioni, trova(lette, "E1-101"));
        assertStessiDati(aulaSenzaDotazioni, trova(lette, "E2-S01"));
        assertEquals(2, DatabaseDiProva.conta(database, "aula_dotazione"));
    }

    /**
     * @brief UTC19.3 Test DepositoAuleJdbc – Inserimento di un'aula con tutte le dotazioni.
     *
     * @par Test items
     * class DepositoAuleJdbc: inserisci, caricaTutte; class Aula: costruttore
     * @par Input
     * aula con le cinque dotazioni.
     * @par Oracle
     * l'aula riletta ha le cinque dotazioni.
     */
    @Test
    public void testInserisciTutteLeDotazioni() throws Exception {
        Aula completa = new Aula("E2-001", "Aula Magna", "E2", 0, 300,
                EnumSet.allOf(Dotazione.class));

        deposito.inserisci(completa);

        assertEquals(EnumSet.allOf(Dotazione.class), deposito.caricaTutte().get(0).getDotazioni());
    }

    /**
     * @brief UTC19.4 Test DepositoAuleJdbc – Codice già salvato con maiuscole diverse (seconda
     *        linea di difesa dello schema).
     *
     * @par Test items
     * class DepositoAuleJdbc: inserisci, caricaTutte; class Aula: costruttore, getCodice,
     * getNome, getEdificio, getPiano, getCapienza, getDotazioni
     * @par Input
     * `E1-101` salvata, poi inserimento di `e1-101`.
     * @par Oracle
     * PersistenzaException; resta salvata la sola aula originale.
     */
    @Test
    public void testInserisciCodiceGiaPresenteMaiuscole() throws Exception {
        deposito.inserisci(aulaConDotazioni);
        Aula doppione = new Aula("e1-101", "Altra aula", "E2", 0, 50,
                EnumSet.of(Dotazione.COMPUTER));

        assertThrows(PersistenzaException.class, () -> deposito.inserisci(doppione));

        List<Aula> lette = deposito.caricaTutte();
        assertEquals(1, lette.size());
        assertStessiDati(aulaConDotazioni, lette.get(0));
    }

    /**
     * @brief UTC19.5 Test DepositoAuleJdbc – Modifica di tutti i dati e delle dotazioni.
     *
     * @par Test items
     * class DepositoAuleJdbc: inserisci, aggiorna, caricaTutte; class Aula: costruttore,
     * getCodice, getNome, getEdificio, getPiano, getCapienza, getDotazioni
     * @par Input
     * aula salvata, poi aggiorna() con nome, edificio, piano, capienza e dotazioni diversi.
     * @par Oracle
     * l'aula riletta ha i nuovi dati.
     */
    @Test
    public void testAggiorna() throws Exception {
        deposito.inserisci(aulaConDotazioni);
        Aula modificata = new Aula("E1-101", "Aula 5 bis", "E2", 1, 1,
                EnumSet.of(Dotazione.COMPUTER, Dotazione.IMPIANTO_AUDIO));

        deposito.aggiorna(modificata);

        List<Aula> lette = deposito.caricaTutte();
        assertEquals(1, lette.size());
        assertStessiDati(modificata, lette.get(0));
    }

    /**
     * @brief UTC19.6 Test DepositoAuleJdbc – Modifica che toglie tutte le dotazioni.
     *
     * @par Test items
     * class DepositoAuleJdbc: inserisci, aggiorna, caricaTutte; class Aula: costruttore
     * @par Input
     * aula con due dotazioni, aggiornata con l'insieme vuoto.
     * @par Oracle
     * l'aula riletta non ha dotazioni e `aula_dotazione` è vuota.
     */
    @Test
    public void testAggiornaTogliTutteLeDotazioni() throws Exception {
        deposito.inserisci(aulaConDotazioni);
        Aula modificata = new Aula("E1-101", "Aula 5", "E1", 1, 80,
                EnumSet.noneOf(Dotazione.class));

        deposito.aggiorna(modificata);

        assertTrue(deposito.caricaTutte().get(0).getDotazioni().isEmpty());
        assertEquals(0, DatabaseDiProva.conta(database, "aula_dotazione"));
    }

    /**
     * @brief UTC19.7 Test DepositoAuleJdbc – Modifica con il codice scritto con maiuscole
     *        diverse.
     *
     * @par Test items
     * class DepositoAuleJdbc: inserisci, aggiorna, caricaTutte; class Aula: costruttore,
     * getCodice, getNome, getCapienza, getDotazioni
     * @par Input
     * `E1-101` salvata, aggiorna() con un'aula di codice `e1-101`.
     * @par Oracle
     * i dati sono aggiornati e il codice salvato resta `E1-101`.
     */
    @Test
    public void testAggiornaCodiceMaiuscoleDiverse() throws Exception {
        deposito.inserisci(aulaConDotazioni);
        Aula modificata = new Aula("e1-101", "Aula 5 bis", "E1", 1, 90,
                EnumSet.of(Dotazione.PROIETTORE));

        deposito.aggiorna(modificata);

        Aula letta = deposito.caricaTutte().get(0);
        assertEquals("E1-101", letta.getCodice());
        assertEquals("Aula 5 bis", letta.getNome());
        assertEquals(90, letta.getCapienza());
        assertEquals(EnumSet.of(Dotazione.PROIETTORE), letta.getDotazioni());
    }

    /**
     * @brief UTC19.8 Test DepositoAuleJdbc – Eliminazione con le dotazioni.
     *
     * @par Test items
     * class DepositoAuleJdbc: inserisci, elimina, caricaTutte; class Aula: getCodice, getNome,
     * getEdificio, getPiano, getCapienza, getDotazioni
     * @par Input
     * due aule salvate, eliminazione di quella con due dotazioni.
     * @par Oracle
     * resta l'altra aula e `aula_dotazione` è vuota (cancellazione a cascata).
     */
    @Test
    public void testElimina() throws PersistenzaException {
        deposito.inserisci(aulaConDotazioni);
        deposito.inserisci(aulaSenzaDotazioni);

        deposito.elimina(aulaConDotazioni);

        List<Aula> lette = deposito.caricaTutte();
        assertEquals(1, lette.size());
        assertStessiDati(aulaSenzaDotazioni, lette.get(0));
        assertEquals(0, DatabaseDiProva.conta(database, "aula_dotazione"));
    }

    /**
     * @brief UTC19.9 Test DepositoAuleJdbc – Rilettura di una dotazione sconosciuta.
     *
     * @par Test items
     * class DepositoAuleJdbc: inserisci, caricaTutte; class OperazioneSql: esegui
     * @par Input
     * riga di `aula_dotazione` con il valore `TELEVISORE`, scritta direttamente nel database.
     * @par Oracle
     * PersistenzaException.
     */
    @Test
    public void testCaricaTutteDotazioneSconosciuta() throws PersistenzaException {
        deposito.inserisci(aulaSenzaDotazioni);
        DatabaseDiProva.esegui(database,
                "INSERT INTO aula_dotazione (aula_codice, dotazione) VALUES ('E2-S01', 'TELEVISORE')");

        assertThrows(PersistenzaException.class, () -> deposito.caricaTutte());
    }

    /**
     * @brief UTC19.10 Test DepositoAuleJdbc – Rilettura di un'aula che non rispetta le regole
     *        del dominio.
     *
     * @par Test items
     * class DepositoAuleJdbc: caricaTutte; class OperazioneSql: esegui; class
     * PersistenzaException: getCause
     * @par Input
     * aula con nome vuoto, scritta direttamente nel database.
     * @par Oracle
     * PersistenzaException con causa DatiNonValidiException.
     */
    @Test
    public void testCaricaTutteDatiNonValidi() throws PersistenzaException {
        DatabaseDiProva.esegui(database, "INSERT INTO aula (codice, nome, edificio, piano, capienza) "
                + "VALUES ('E9-001', '', 'E9', 0, 10)");

        PersistenzaException eccezione = assertThrows(PersistenzaException.class,
                () -> deposito.caricaTutte());

        assertTrue(eccezione.getCause() instanceof DatiNonValidiException);
    }

    /**
     * @brief UTC19.11 Test DepositoAuleJdbc – Persistenza, aggiornamento e rimozione del periodo di indisponibilità (FI1.26).
     */
    @Test
    public void testIndisponibilitaSalvaAggiornaERimuove()
            throws DatiNonValidiException, PersistenzaException {
        PeriodoIndisponibilita p1 = new PeriodoIndisponibilita(
                LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 20));
        PeriodoIndisponibilita p2 = new PeriodoIndisponibilita(
                LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 24));
        Aula conPeriodo = aulaConDotazioni.conIndisponibilita(p1);
        deposito.inserisci(conPeriodo);

        Aula letta = deposito.caricaTutte().get(0);
        assertEquals(p1, letta.getIndisponibilita().get());

        deposito.aggiorna(letta.conIndisponibilita(p2));
        assertEquals(p2, deposito.caricaTutte().get(0).getIndisponibilita().get());

        deposito.aggiorna(letta.conIndisponibilita(null));
        assertFalse(deposito.caricaTutte().get(0).getIndisponibilita().isPresent());
    }

    /**
     * @brief UTC19.12 Test DepositoAuleJdbc – Indisponibilità corrotta nel database.
     */
    @Test
    public void testCaricaTutteIndisponibilitaNonValida() throws PersistenzaException {
        DatabaseDiProva.esegui(database, "ALTER TABLE aula DROP CONSTRAINT IF EXISTS aula_indisponibilita_valida");
        try {
            DatabaseDiProva.esegui(database, "INSERT INTO aula (codice, nome, edificio, piano, capienza, "
                    + "indisponibile_dal, indisponibile_al) VALUES ('E9-002', 'Aula Corrotta', 'E1', 0, 10, "
                    + "'2026-12-20', '2026-12-15')");
            PersistenzaException e = assertThrows(PersistenzaException.class, () -> deposito.caricaTutte());
            assertTrue(e.getCause() instanceof DatiNonValidiException);
        } finally {
            DatabaseDiProva.esegui(database, "DELETE FROM aula WHERE codice = 'E9-002'");
            DatabaseDiProva.esegui(database, "ALTER TABLE aula ADD CONSTRAINT aula_indisponibilita_valida CHECK ("
                    + "(indisponibile_dal IS NULL AND indisponibile_al IS NULL) "
                    + "OR (indisponibile_dal IS NOT NULL AND indisponibile_al IS NOT NULL "
                    + "AND indisponibile_al >= indisponibile_dal))");
        }
    }
}
