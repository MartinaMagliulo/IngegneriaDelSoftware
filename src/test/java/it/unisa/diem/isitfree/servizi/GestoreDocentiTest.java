/**
 * @file GestoreDocentiTest.java
 * @brief Test di unità della classe GestoreDocenti.
 * @author Daniele Iannone
 * @date 13 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.servizi;

import it.unisa.diem.isitfree.dominio.Archivio;
import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.CriteriDocenti;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import it.unisa.diem.isitfree.supporto.DatiDiProva;
import it.unisa.diem.isitfree.supporto.DepositoDocentiInMemoria;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica i casi d'uso dei docenti (UC5-UC8).
 *
 * Casi di test: UTC32.1–UTC32.16 (modello della lezione 18).
 */
public class GestoreDocentiTest {

    private Archivio archivio;
    private DepositoDocentiInMemoria deposito;
    private GestoreDocenti gestore;

    /** Due prenotazioni: una futura e una passata. */
    private Docente rossi;
    /** Una sola prenotazione. */
    private Docente bianchi;
    /** Nessuna prenotazione. */
    private Docente verdi;

    /**
     * @brief Prepara archivio, deposito in memoria (con gli stessi docenti) e gestore.
     */
    @BeforeEach
    public void setUp() {
        Aula magna = DatiDiProva.aulaMagna();
        rossi = DatiDiProva.rossi();
        bianchi = DatiDiProva.bianchi();
        verdi = DatiDiProva.verdi();
        Prenotazione futuraRossi = DatiDiProva.prenotazione(magna, rossi,
                DatiDiProva.futuro(5, "09:00", "11:00"));
        Prenotazione passataRossi = DatiDiProva.prenotazione(magna, rossi,
                DatiDiProva.passato(2, "09:00", "11:00"));
        Prenotazione futuraBianchi = DatiDiProva.prenotazione(magna, bianchi,
                DatiDiProva.futuro(6, "09:00", "11:00"));
        archivio = new Archivio(Collections.singletonList(magna),
                Arrays.asList(rossi, bianchi, verdi),
                Arrays.asList(futuraRossi, passataRossi, futuraBianchi));
        deposito = new DepositoDocentiInMemoria();
        deposito.precarica(archivio.getDocenti());
        gestore = new GestoreDocenti(archivio, deposito);
    }

    // ----------------------------------------------------------------- cerca

    /**
     * @brief UTC32.1 Test GestoreDocenti – Ricerca senza criteri (FI2.11).
     *
     * @par Test items
     * class GestoreDocenti: cerca; class CriteriDocenti: costruttore
     * @par Input
     * criteri vuoti.
     * @par Oracle
     * tutti i docenti, ordinati per cognome.
     */
    @Test
    public void testCercaSenzaCriteri() {
        assertEquals(Arrays.asList(bianchi, rossi, verdi), gestore.cerca(new CriteriDocenti()));
    }

    /**
     * @brief UTC32.2 Test GestoreDocenti – Ricerca per parte del cognome, senza distinguere
     *        maiuscole (FI2.12).
     *
     * @par Test items
     * class GestoreDocenti: cerca; class CriteriDocenti: costruttore, setCognome
     * @par Input
     * cognome "ROS".
     * @par Oracle
     * [rossi].
     */
    @Test
    public void testCercaPerCognome() {
        CriteriDocenti criteri = new CriteriDocenti();
        criteri.setCognome("ROS");
        assertEquals(Collections.singletonList(rossi), gestore.cerca(criteri));
    }

    /**
     * @brief UTC32.3 Test GestoreDocenti – Nessun docente soddisfa i criteri.
     *
     * @par Test items
     * class GestoreDocenti: cerca; class CriteriDocenti: costruttore, setEmail
     * @par Input
     * e-mail "nessuno@unisa.it".
     * @par Oracle
     * lista vuota.
     */
    @Test
    public void testCercaNessunRisultato() {
        CriteriDocenti criteri = new CriteriDocenti();
        criteri.setEmail("nessuno@unisa.it");
        assertTrue(gestore.cerca(criteri).isEmpty());
    }

    // ------------------------------------------------------------- inserisci

    /**
     * @brief UTC32.4 Test GestoreDocenti – Inserimento valido (UC5).
     *
     * @par Test items
     * class GestoreDocenti: inserisci; class Archivio: trovaDocente
     * @par Input
     * giulia.neri@unisa.it, Giulia Neri.
     * @par Oracle
     * docente nell'archivio e nel deposito, una sola scrittura.
     */
    @Test
    public void testInserisci() throws DatiNonValidiException, PersistenzaException {
        Docente nuovo = gestore.inserisci("giulia.neri@unisa.it", "Giulia", "Neri");
        assertSame(nuovo, archivio.trovaDocente("giulia.neri@unisa.it").get());
        assertEquals("Neri", deposito.trova("giulia.neri@unisa.it").get().getCognome());
        assertEquals(1, deposito.getInserimenti());
    }

    /**
     * @brief UTC32.5 Test GestoreDocenti – Dati non validi (UC5 flusso 4a; FI2.3, FI2.13).
     *
     * @par Test items
     * class GestoreDocenti: inserisci; class DatiNonValidiException: getErrori; class Archivio:
     * getDocenti
     * @par Input
     * e-mail "mario.rossi@unisa" senza dominio di primo livello e cognome vuoto.
     * @par Oracle
     * DatiNonValidiException con i campi email e cognome; nulla salvato.
     */
    @Test
    public void testInserisciDatiNonValidi() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisci("mario.rossi@unisa", "Mario", " "));
        assertEquals(Arrays.asList("email", "cognome"),
                Arrays.asList(e.getErrori().keySet().toArray()));
        assertEquals(3, archivio.getDocenti().size());
        assertEquals(0, deposito.getInserimenti());
    }

    /**
     * @brief UTC32.6 Test GestoreDocenti – E-mail già presente, senza distinguere maiuscole
     *        (FI2.2).
     *
     * @par Test items
     * class GestoreDocenti: inserisci; class DatiNonValidiException: getErrori
     * @par Input
     * "Mario.ROSSI@unisa.it".
     * @par Oracle
     * DatiNonValidiException con il solo campo email, motivo «e-mail già presente»; il deposito
     * non è chiamato.
     */
    @Test
    public void testInserisciEmailDuplicata() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisci("Mario.ROSSI@unisa.it", "Mario", "Rossi"));
        assertEquals(Collections.singletonMap("email", "e-mail già presente"), e.getErrori());
        assertEquals(0, deposito.getInserimenti());
    }

    /**
     * @brief UTC32.7 Test GestoreDocenti – Salvataggio non riuscito (FI5.6).
     *
     * @par Test items
     * class GestoreDocenti: inserisci; class Archivio: trovaDocente
     * @par Input
     * deposito guasto.
     * @par Oracle
     * PersistenzaException; il docente non è nell'archivio.
     */
    @Test
    public void testInserisciDepositoNonRiuscito() {
        deposito.falliscaAlProssimo();
        assertThrows(PersistenzaException.class,
                () -> gestore.inserisci("giulia.neri@unisa.it", "Giulia", "Neri"));
        assertFalse(archivio.trovaDocente("giulia.neri@unisa.it").isPresent());
        assertFalse(deposito.trova("giulia.neri@unisa.it").isPresent());
    }

    // -------------------------------------------------------------- modifica

    /**
     * @brief UTC32.8 Test GestoreDocenti – Modifica di nome e cognome (UC6).
     *
     * @par Test items
     * class GestoreDocenti: modifica; class Archivio: trovaDocente; class Docente: getNome,
     * getCognome
     * @par Input
     * Rossi diventa "Marco Rossini".
     * @par Oracle
     * stesso oggetto con i nuovi dati, stessa e-mail; deposito aggiornato.
     */
    @Test
    public void testModifica() throws DatiNonValidiException, PersistenzaException {
        gestore.modifica(rossi, "Marco", "Rossini");
        assertSame(rossi, archivio.trovaDocente("mario.rossi@unisa.it").get());
        assertEquals("Marco", rossi.getNome());
        assertEquals("Rossini", rossi.getCognome());
        assertEquals("Rossini", deposito.trova("mario.rossi@unisa.it").get().getCognome());
        assertEquals(1, deposito.getAggiornamenti());
    }

    /**
     * @brief UTC32.9 Test GestoreDocenti – Dati non validi nella modifica (FI2.13).
     *
     * @par Test items
     * class GestoreDocenti: modifica; class DatiNonValidiException: getErrori; class Docente:
     * getNome
     * @par Input
     * nome vuoto.
     * @par Oracle
     * DatiNonValidiException sul campo nome; docente invariato.
     */
    @Test
    public void testModificaDatiNonValidi() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.modifica(rossi, "", "Rossi"));
        assertEquals(Collections.singletonMap("nome", "campo obbligatorio"), e.getErrori());
        assertEquals("Mario", rossi.getNome());
        assertEquals(0, deposito.getAggiornamenti());
    }

    /**
     * @brief UTC32.10 Test GestoreDocenti – Salvataggio della modifica non riuscito (FI5.6).
     *
     * @par Test items
     * class GestoreDocenti: modifica; class Docente: getCognome
     * @par Input
     * deposito guasto.
     * @par Oracle
     * PersistenzaException; docente in memoria e salvato invariati.
     */
    @Test
    public void testModificaDepositoNonRiuscito() {
        deposito.falliscaAlProssimo();
        assertThrows(PersistenzaException.class, () -> gestore.modifica(rossi, "Marco", "Rossini"));
        assertEquals("Rossi", rossi.getCognome());
        assertEquals("Rossi", deposito.trova("mario.rossi@unisa.it").get().getCognome());
    }

    // ------------------------------------------------------ contaPrenotazioni

    /**
     * @brief UTC32.11 Test GestoreDocenti – Conteggio delle prenotazioni passate e future
     *        (FI2.13).
     *
     * @par Test items
     * class GestoreDocenti: contaPrenotazioni
     * @par Input
     * i tre docenti.
     * @par Oracle
     * Rossi 2, Bianchi 1, Verdi 0.
     */
    @Test
    public void testContaPrenotazioni() {
        assertEquals(2, gestore.contaPrenotazioni(rossi));
        assertEquals(1, gestore.contaPrenotazioni(bianchi));
        assertEquals(0, gestore.contaPrenotazioni(verdi));
    }

    // ---------------------------------------------------------------- elimina

    /**
     * @brief UTC32.12 Test GestoreDocenti – Eliminazione di un docente senza prenotazioni
     *        (UC7).
     *
     * @par Test items
     * class GestoreDocenti: elimina; class Archivio: trovaDocente
     * @par Input
     * Verdi.
     * @par Oracle
     * non più nell'archivio né nel deposito.
     */
    @Test
    public void testElimina() throws OperazioneNonConsentitaException, PersistenzaException {
        gestore.elimina(verdi);
        assertFalse(archivio.trovaDocente("luca.verdi@unisa.it").isPresent());
        assertFalse(deposito.trova("luca.verdi@unisa.it").isPresent());
        assertEquals(1, deposito.getEliminazioni());
    }

    /**
     * @brief UTC32.13 Test GestoreDocenti – Eliminazione bloccata da prenotazioni (UC7 flusso
     *        2a, FI2.6).
     *
     * @par Test items
     * class GestoreDocenti: elimina; class OperazioneNonConsentitaException: getMessage; class
     * Archivio: trovaDocente
     * @par Input
     * Rossi (2 prenotazioni, una passata).
     * @par Oracle
     * OperazioneNonConsentitaException con cognome, nome e numero; nulla eliminato.
     */
    @Test
    public void testEliminaConPrenotazioni() {
        OperazioneNonConsentitaException e = assertThrows(OperazioneNonConsentitaException.class,
                () -> gestore.elimina(rossi));
        assertEquals("Il docente Rossi Mario ha 2 prenotazioni associate e non può essere eliminato.",
                e.getMessage());
        assertTrue(archivio.trovaDocente("mario.rossi@unisa.it").isPresent());
        assertEquals(0, deposito.getEliminazioni());
    }

    /**
     * @brief UTC32.14 Test GestoreDocenti – Eliminazione bloccata da una sola prenotazione
     *        (valore limite).
     *
     * @par Test items
     * class GestoreDocenti: elimina; class OperazioneNonConsentitaException: getMessage
     * @par Input
     * Bianchi.
     * @par Oracle
     * messaggio al singolare.
     */
    @Test
    public void testEliminaConUnaPrenotazione() {
        OperazioneNonConsentitaException e = assertThrows(OperazioneNonConsentitaException.class,
                () -> gestore.elimina(bianchi));
        assertEquals("Il docente Bianchi Anna ha 1 prenotazione associata e non può essere eliminato.",
                e.getMessage());
    }

    /**
     * @brief UTC32.15 Test GestoreDocenti – Eliminazione non riuscita nel deposito (FI5.6).
     *
     * @par Test items
     * class GestoreDocenti: elimina; class Archivio: trovaDocente
     * @par Input
     * Verdi, deposito guasto.
     * @par Oracle
     * PersistenzaException; Verdi resta nell'archivio e nel deposito.
     */
    @Test
    public void testEliminaDepositoNonRiuscito() {
        deposito.falliscaAlProssimo();
        assertThrows(PersistenzaException.class, () -> gestore.elimina(verdi));
        assertTrue(archivio.trovaDocente("luca.verdi@unisa.it").isPresent());
        assertTrue(deposito.trova("luca.verdi@unisa.it").isPresent());
    }

    /**
     * @brief UTC32.16 Test GestoreDocenti – Elenco delle prenotazioni di un docente (FI2.14).
     *
     * @par Test items
     * class GestoreDocenti: prenotazioniDi; class Prenotazione: getDocente
     * @par Input
     * i tre docenti.
     * @par Oracle
     * Rossi: la passata poi la futura, in ordine di data; Bianchi: una; Verdi: nessuna; la
     * lista restituita non è modificabile.
     */
    @Test
    public void testPrenotazioniDi() {
        List<Prenotazione> diRossi = gestore.prenotazioniDi(rossi);
        assertEquals(2, diRossi.size());
        assertTrue(diRossi.get(0).getIntervallo().getData().isBefore(diRossi.get(1).getIntervallo().getData()));
        assertEquals(rossi, diRossi.get(0).getDocente());
        assertEquals(1, gestore.prenotazioniDi(bianchi).size());
        assertTrue(gestore.prenotazioniDi(verdi).isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> diRossi.clear());
    }
}
