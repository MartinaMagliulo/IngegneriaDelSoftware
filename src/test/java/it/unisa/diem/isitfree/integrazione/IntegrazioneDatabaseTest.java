/**
 * @file IntegrazioneDatabaseTest.java
 * @brief Test di integrazione dei gestori con i depositi JDBC sul database PostgreSQL di prova.
 * @author Martina Magliulo
 * @date 13 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.integrazione;

import it.unisa.diem.isitfree.dominio.Archivio;
import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.FiltroPrenotazioni;
import it.unisa.diem.isitfree.dominio.PeriodoIndisponibilita;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.dominio.TipoAttivita;
import it.unisa.diem.isitfree.notifiche.AvvisoStrumentazione;
import it.unisa.diem.isitfree.notifiche.CompositoreMessaggi;
import it.unisa.diem.isitfree.notifiche.ServizioNotifiche;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import it.unisa.diem.isitfree.persistenza.jdbc.Database;
import it.unisa.diem.isitfree.persistenza.jdbc.DatabaseDiProva;
import it.unisa.diem.isitfree.persistenza.jdbc.DepositoAuleJdbc;
import it.unisa.diem.isitfree.persistenza.jdbc.DepositoDocentiJdbc;
import it.unisa.diem.isitfree.persistenza.jdbc.DepositoEdificiJdbc;
import it.unisa.diem.isitfree.persistenza.jdbc.DepositoPrenotazioniJdbc;
import it.unisa.diem.isitfree.servizi.CaricatoreArchivio;
import it.unisa.diem.isitfree.servizi.GestoreAule;
import it.unisa.diem.isitfree.servizi.GestoreDocenti;
import it.unisa.diem.isitfree.servizi.GestorePrenotazioni;
import it.unisa.diem.isitfree.supporto.DatiDiProva;
import it.unisa.diem.isitfree.supporto.PostaFinta;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica che ciò che i gestori salvano nel database si ritrovi uguale al riavvio (ED4.1, FI5.1-FI5.8).
 *
 * Gli oggetti sono collegati come in App, con i veri depositi JDBC sul
 * database `isitfree_test`; solo la posta è finta. Il «riavvio» è simulato
 * creando depositi nuovi sullo stesso database e ricaricando l'archivio con
 * CaricatoreArchivio.
 *
 * Il database di prova si prepara con `scripts/db-locale`. Se il file
 * `configurazione-test.properties` manca o PostgreSQL non risponde, i test
 * sono saltati (vedi DatabaseDiProva).
 *
 * Casi di test: ITC2.1–ITC2.4 (modello della lezione 18).
 */
public class IntegrazioneDatabaseTest {

    private static final String ROSSI = "mario.rossi@unisa.it";
    private static final String BIANCHI = "anna.bianchi@unisa.it";
    private static final String DENOMINAZIONE = "Ingegneria del Software";

    private Database database;
    private PostaFinta posta;
    private Archivio archivio;
    private GestoreAule gestoreAule;
    private GestoreDocenti gestoreDocenti;
    private GestorePrenotazioni gestorePrenotazioni;

    /** E2-001, piano terra, 300 posti, proiettore e impianto audio. */
    private Aula magna;
    /** E1-105, primo piano, 40 posti, computer, proiettore e prese. */
    private Aula laboratorio;
    private Docente rossi;
    private Docente bianchi;

    /**
     * @brief Svuota il database di prova, avvia il sistema e inserisce due aule e due docenti.
     *
     * @throws Exception se il database risponde ma un'operazione non riesce
     *         (il test fallisce).
     */
    @BeforeEach
    public void setUp() throws Exception {
        database = DatabaseDiProva.prepara();
        posta = new PostaFinta();
        DepositoPrenotazioniJdbc depositoPrenotazioni = new DepositoPrenotazioniJdbc(database);
        archivio = carica(database);
        ServizioNotifiche notifiche = new ServizioNotifiche(posta, new CompositoreMessaggi(),
                DatiDiProva.OROLOGIO);
        gestoreAule = new GestoreAule(archivio, new DepositoEdificiJdbc(database).caricaTutti(),
                new DepositoAuleJdbc(database), notifiche, DatiDiProva.OROLOGIO);
        gestoreDocenti = new GestoreDocenti(archivio, new DepositoDocentiJdbc(database));
        gestorePrenotazioni = new GestorePrenotazioni(archivio, depositoPrenotazioni, notifiche,
                DatiDiProva.OROLOGIO);

        magna = gestoreAule.inserisci("E2-001", "Aula Magna", "E2", 0, 300,
                EnumSet.of(Dotazione.PROIETTORE, Dotazione.IMPIANTO_AUDIO));
        laboratorio = gestoreAule.inserisci("E1-105", "Laboratorio di Informatica", "E1", 1, 40,
                EnumSet.of(Dotazione.COMPUTER, Dotazione.PROIETTORE, Dotazione.PRESE_ELETTRICHE));
        rossi = gestoreDocenti.inserisci(ROSSI, "Mario", "Rossi");
        bianchi = gestoreDocenti.inserisci(BIANCHI, "Anna", "Bianchi");
    }

    /**
     * @brief Carica l'archivio dal database con depositi nuovi, come all'avvio dell'applicazione.
     *
     * @param[in] db Database da cui leggere.
     * @return L'archivio caricato.
     * @throws PersistenzaException se la lettura non riesce.
     */
    private static Archivio carica(Database db) throws PersistenzaException {
        return new CaricatoreArchivio(new DepositoAuleJdbc(db), new DepositoDocentiJdbc(db),
                new DepositoPrenotazioniJdbc(db)).carica();
    }

    /**
     * @brief Restituisce le prenotazioni di un docente, ordinate per data e ora.
     *
     * @param[in] docente Docente di cui cercare le prenotazioni.
     * @return Le prenotazioni trovate da GestorePrenotazioni.elenco().
     */
    private List<Prenotazione> prenotazioniDi(Docente docente) {
        FiltroPrenotazioni filtro = new FiltroPrenotazioni();
        filtro.setDocente(docente);
        return gestorePrenotazioni.elenco(filtro);
    }

    /**
     * @brief ITC2.1 Test integrazione dei gestori con il database di prova – Inserimenti e
     *        modifiche si ritrovano uguali al riavvio (ED4.1, FI5.1, FI5.2).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisci, inserisciSerie, modifica, elenco; class
     * GestoreAule: modifica; class GestoreDocenti: modifica; class Archivio: trovaDocente;
     * class FiltroPrenotazioni: costruttore, setDocente; class CaricatoreArchivio: costruttore;
     * class DepositoAuleJdbc: costruttore; class DepositoDocentiJdbc: costruttore; class
     * DepositoPrenotazioniJdbc: costruttore
     * @par Input
     * una prenotazione singola di Rossi; una serie di Bianchi di tre martedì; modifica di aula
     * (nome e dotazioni), di docente (nome) e di una sola occorrenza della serie (orario).
     * @par Oracle
     * l'archivio riletto da depositi nuovi ha lo stesso contenuto ed è ben collegato; nel
     * database ci sono 4 prenotazioni e 1 serie; modifica() propone l'avviso della lavagna
     * aggiunta per Bianchi (UC18) senza inviarlo e inviaAvviso() lo recapita, per 4 e-mail in
     * tutto.
     *
     * @throws Exception se un'operazione non riesce (il test fallisce).
     */
    @Test
    public void testSalvataggioERiavvio() throws Exception {
        gestorePrenotazioni.inserisci(magna, rossi, TipoAttivita.LEZIONE, DENOMINAZIONE,
                DatiDiProva.futuro(5, "09:00", "11:00")).invia();
        gestorePrenotazioni.inserisciSerie(laboratorio, bianchi, TipoAttivita.LEZIONE,
                "Fondamenti di Informatica", DatiDiProva.futuro(6, "11:00", "13:00"),
                DatiDiProva.OGGI.plusDays(20)).invia();
        AvvisoStrumentazione avvisoNuova = gestoreAule.modifica(laboratorio, "Laboratorio Informatico",
                "E1", 1, 40, EnumSet.of(Dotazione.COMPUTER, Dotazione.PROIETTORE,
                        Dotazione.PRESE_ELETTRICHE, Dotazione.LAVAGNA_INTERATTIVA))
                .getAvvisoNuovaStrumentazione().get();
        assertEquals(2, posta.getInviati().size());
        gestoreAule.inviaAvviso(avvisoNuova);
        gestoreDocenti.modifica(rossi, "Mario Antonio", "Rossi");
        Prenotazione seconda = prenotazioniDi(bianchi).get(1);
        gestorePrenotazioni.modifica(seconda, laboratorio, bianchi, TipoAttivita.LEZIONE,
                "Fondamenti di Informatica", DatiDiProva.futuro(13, "14:00", "16:00")).invia();

        Archivio riletto = carica(database);

        ConfrontoArchivi.assertStessoContenuto(archivio, riletto);
        assertEquals("Mario Antonio", riletto.trovaDocente(ROSSI).get().getNome());
        assertEquals(4, DatabaseDiProva.conta(database, "prenotazione"));
        assertEquals(1, DatabaseDiProva.conta(database, "serie"));
        assertEquals(6, DatabaseDiProva.conta(database, "aula_dotazione"));
        assertEquals(4, posta.getInviati().size());
        assertEquals("Avviso: nuova strumentazione nell'aula E1-105", posta.getInviati().get(2).getOggetto());
    }

    /**
     * @brief ITC2.2 Test integrazione dei gestori con il database di prova – Le cancellazioni
     *        si ritrovano al riavvio (FI5.3, FI4.6).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisciSerie, eliminaConSuccessive, elimina, elenco; class
     * GestoreAule: elimina; class GestoreDocenti: elimina; class Archivio: getAule, getDocenti,
     * getPrenotazioni; class FiltroPrenotazioni: costruttore, setDocente; class
     * CaricatoreArchivio: costruttore; class DepositoAuleJdbc: costruttore; class
     * DepositoDocentiJdbc: costruttore; class DepositoPrenotazioniJdbc: costruttore
     * @par Input
     * serie di Bianchi di tre martedì; cancellazione dal 22/12 in poi, poi della prima
     * occorrenza; eliminazione del laboratorio e di Bianchi.
     * @par Oracle
     * la serie rimasta senza occorrenze sparisce dal database; l'archivio riletto coincide con
     * quello in memoria (Aula Magna e Rossi).
     *
     * @throws Exception se un'operazione non riesce (il test fallisce).
     */
    @Test
    public void testCancellazioniDopoIlRiavvio() throws Exception {
        gestorePrenotazioni.inserisciSerie(laboratorio, bianchi, TipoAttivita.LEZIONE,
                "Fondamenti di Informatica", DatiDiProva.futuro(6, "11:00", "13:00"),
                DatiDiProva.OGGI.plusDays(20)).invia();
        List<Prenotazione> occorrenze = prenotazioniDi(bianchi);

        gestorePrenotazioni.eliminaConSuccessive(occorrenze.get(1)).invia();
        assertEquals(1, DatabaseDiProva.conta(database, "prenotazione"));
        assertEquals(1, DatabaseDiProva.conta(database, "serie"));

        gestorePrenotazioni.elimina(occorrenze.get(0)).invia();
        assertEquals(0, DatabaseDiProva.conta(database, "serie"));
        gestoreAule.elimina(laboratorio);
        gestoreDocenti.elimina(bianchi);

        Archivio riletto = carica(database);

        ConfrontoArchivi.assertStessoContenuto(archivio, riletto);
        assertEquals(Arrays.asList(magna), riletto.getAule());
        assertEquals(Arrays.asList(rossi), riletto.getDocenti());
        assertTrue(riletto.getPrenotazioni().isEmpty());
        assertEquals(2, DatabaseDiProva.conta(database, "aula_dotazione"));
    }

    /**
     * @brief ITC2.3 Test integrazione dei gestori con il database di prova – Una scrittura
     *        rifiutata dal database lascia invariata la memoria (FI5.6, FI5.8).
     *
     * @par Test items
     * class OperazioneSql: esegui; class GestoreAule: inserisci; class GestorePrenotazioni:
     * inserisci; class Archivio: getAule, getPrenotazioni
     * @par Input
     * un altro programma ha già scritto l'aula «E3-010» e ha cancellato Bianchi direttamente
     * nel database; poi si inserisce l'aula «E3-010» e una prenotazione di Bianchi.
     * @par Oracle
     * entrambe le operazioni sollevano PersistenzaException (codice duplicato, docente
     * inesistente); l'archivio in memoria non cambia e nessuna e-mail è inviata.
     *
     * @throws Exception se un'operazione attesa non riesce (il test fallisce).
     */
    @Test
    public void testScritturaRifiutataDalDatabase() throws Exception {
        DatabaseDiProva.esegui(database, "INSERT INTO aula (codice, nome, edificio, piano, capienza)"
                + " VALUES ('E2-099', 'Aula Esterna', 'E2', 0, 50)");
        DatabaseDiProva.esegui(database, "DELETE FROM docente WHERE email = '" + BIANCHI + "'");

        assertThrows(PersistenzaException.class, () -> gestoreAule.inserisci("E2-099",
                "Aula Nuova", "E2", 0, 60, EnumSet.noneOf(Dotazione.class)));
        assertThrows(PersistenzaException.class, () -> gestorePrenotazioni.inserisci(magna,
                bianchi, TipoAttivita.LEZIONE, DENOMINAZIONE,
                DatiDiProva.futuro(5, "09:00", "11:00")));

        assertEquals(Arrays.asList(laboratorio, magna), archivio.getAule());
        assertTrue(archivio.getPrenotazioni().isEmpty());
        assertTrue(posta.getRicevuti().isEmpty());
        assertEquals(0, DatabaseDiProva.conta(database, "prenotazione"));
    }

    /**
     * @brief ITC2.4 Test integrazione dei gestori con il database di prova – Database non
     *        raggiungibile all'avvio e durante il salvataggio (UC14, FI5.5, FI5.7).
     *
     * @par Test items
     * class GestoreDocenti: costruttore, inserisci; class DepositoDocentiJdbc: costruttore;
     * class Archivio: getDocenti; class CaricatoreArchivio: costruttore; class
     * DepositoAuleJdbc: costruttore; class DepositoPrenotazioniJdbc: costruttore
     * @par Input
     * depositi collegati con una password sbagliata.
     * @par Oracle
     * il caricamento all'avvio solleva PersistenzaException; un inserimento solleva
     * PersistenzaException e lascia l'archivio invariato.
     *
     * @throws Exception se un'operazione attesa non riesce (il test fallisce).
     */
    @Test
    public void testDatabaseNonRaggiungibile() throws Exception {
        Database irraggiungibile = DatabaseDiProva.conPasswordErrata();

        assertThrows(PersistenzaException.class, () -> carica(irraggiungibile));

        GestoreDocenti senzaDatabase = new GestoreDocenti(archivio,
                new DepositoDocentiJdbc(irraggiungibile));
        assertThrows(PersistenzaException.class,
                () -> senzaDatabase.inserisci("luca.verdi@unisa.it", "Luca", "Verdi"));
        assertEquals(Arrays.asList(bianchi, rossi), archivio.getDocenti());
        assertEquals(2, DatabaseDiProva.conta(database, "docente"));
    }

    /**
     * @brief ITC2.5 Test integrazione dei gestori con il database di prova – Indisponibilità temporanea e ripristino salvati su PostgreSQL (UC19, FI1.26-FI1.29).
     */
    @Test
    public void testIndisponibilitaTemporaneaSuDatabase() throws Exception {
        gestorePrenotazioni.inserisci(magna, rossi, TipoAttivita.LEZIONE, DENOMINAZIONE,
                DatiDiProva.futuro(5, "09:00", "11:00")).invia();
        LocalDate inizio = DatiDiProva.OGGI.plusDays(1);
        LocalDate fine = DatiDiProva.OGGI.plusDays(10);
        gestoreAule.impostaIndisponibilita(magna, inizio, fine).invia();

        Archivio riletto = carica(database);
        ConfrontoArchivi.assertStessoContenuto(archivio, riletto);
        assertEquals(new PeriodoIndisponibilita(inizio, fine),
                riletto.trovaAula("E2-001").get().getIndisponibilita().get());

        gestoreAule.rendiDisponibile(magna).invia();
        Archivio dopoRipristino = carica(database);
        ConfrontoArchivi.assertStessoContenuto(archivio, dopoRipristino);
        assertFalse(dopoRipristino.trovaAula("E2-001").get().getIndisponibilita().isPresent());
    }
}
