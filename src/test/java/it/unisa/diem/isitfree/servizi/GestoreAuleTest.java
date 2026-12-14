/**
 * @file GestoreAuleTest.java
 * @brief Test di unità della classe GestoreAule.
 * @author Daniele Iannone
 * @date 13 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.servizi;

import it.unisa.diem.isitfree.dominio.Archivio;
import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.CriteriAule;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.Edificio;
import it.unisa.diem.isitfree.dominio.PeriodoIndisponibilita;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.notifiche.AvvisoStrumentazione;
import it.unisa.diem.isitfree.notifiche.CompositoreMessaggi;
import it.unisa.diem.isitfree.notifiche.EsitoInvio;
import it.unisa.diem.isitfree.notifiche.InvioPreparato;
import it.unisa.diem.isitfree.notifiche.Messaggio;
import it.unisa.diem.isitfree.notifiche.ServizioNotifiche;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import it.unisa.diem.isitfree.supporto.DatiDiProva;
import it.unisa.diem.isitfree.supporto.DepositoAuleInMemoria;
import it.unisa.diem.isitfree.supporto.PostaFinta;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica i casi d'uso delle aule (UC1-UC4), la proposta di avviso di UC16 e l'avviso di nuova strumentazione di UC18.
 *
 * L'orologio è fermo su mercoledì 09/12/2026 ore 09:00. Gli edifici
 * registrati sono quelli di DatiDiProva#edifici(): E1 (piani da -1 a 2), E2
 * (da -1 a 1), F3 (da -1 a 1) e G1 (da -2 a 2).
 *
 * Casi di test: UTC33.1–UTC33.33 (modello della lezione 18).
 */
public class GestoreAuleTest {

    private Archivio archivio;
    private DepositoAuleInMemoria deposito;
    private PostaFinta posta;
    private GestoreAule gestore;

    /** E2-001, proiettore e impianto audio; due prenotazioni future e una passata. */
    private Aula magna;
    /** E1-105, computer, proiettore e prese; una sola prenotazione, passata. */
    private Aula laboratorio;
    /** F3-012, lavagna interattiva; nessuna prenotazione. */
    private Aula seminari;
    private Docente rossi;
    private Docente bianchi;
    private Docente verdi;
    /** Rossi, Aula Magna, lunedì 14/12/2026 09:00-11:00. */
    private Prenotazione futuraRossi;

    /**
     * @brief Prepara archivio, deposito in memoria (con le stesse aule), posta finta e gestore.
     */
    @BeforeEach
    public void setUp() {
        magna = DatiDiProva.aulaMagna();
        laboratorio = DatiDiProva.laboratorio();
        seminari = DatiDiProva.aulaSeminari();
        rossi = DatiDiProva.rossi();
        bianchi = DatiDiProva.bianchi();
        verdi = DatiDiProva.verdi();
        futuraRossi = DatiDiProva.prenotazione(magna, rossi, DatiDiProva.futuro(5, "09:00", "11:00"));
        Prenotazione futuraBianchi = DatiDiProva.prenotazione(magna, bianchi,
                DatiDiProva.futuro(6, "09:00", "11:00"));
        Prenotazione passataVerdi = DatiDiProva.prenotazione(magna, verdi,
                DatiDiProva.passato(2, "09:00", "11:00"));
        Prenotazione passataLaboratorio = DatiDiProva.prenotazione(laboratorio, rossi,
                DatiDiProva.passato(2, "14:00", "16:00"));
        archivio = new Archivio(Arrays.asList(magna, laboratorio, seminari),
                Arrays.asList(rossi, bianchi, verdi),
                Arrays.asList(futuraRossi, futuraBianchi, passataVerdi, passataLaboratorio));
        deposito = new DepositoAuleInMemoria();
        deposito.precarica(archivio.getAule());
        posta = new PostaFinta();
        ServizioNotifiche notifiche = new ServizioNotifiche(posta, new CompositoreMessaggi(),
                DatiDiProva.OROLOGIO);
        gestore = new GestoreAule(archivio, DatiDiProva.edifici(), deposito, notifiche, DatiDiProva.OROLOGIO);
    }

    /**
     * @brief Crea un insieme di dotazioni.
     *
     * @param[in] dotazioni Dotazioni dell'insieme (anche nessuna).
     * @return L'insieme.
     */
    private static Set<Dotazione> dotazioni(Dotazione... dotazioni) {
        Set<Dotazione> insieme = EnumSet.noneOf(Dotazione.class);
        insieme.addAll(Arrays.asList(dotazioni));
        return insieme;
    }

    // ----------------------------------------------------------------- cerca

    /**
     * @brief UTC33.1 Test GestoreAule – Ricerca senza criteri (FI1.7).
     *
     * @par Test items
     * class GestoreAule: cerca; class CriteriAule: costruttore
     * @par Input
     * criteri vuoti.
     * @par Oracle
     * tutte le aule, ordinate per codice.
     */
    @Test
    public void testCercaSenzaCriteri() {
        assertEquals(Arrays.asList(laboratorio, magna, seminari), gestore.cerca(new CriteriAule()));
    }

    /**
     * @brief UTC33.2 Test GestoreAule – Ricerca con più criteri (FI1.14).
     *
     * @par Test items
     * class GestoreAule: cerca; class CriteriAule: costruttore, setCapienzaMinima, setDotazioni
     * @par Input
     * capienza minima 35 e proiettore.
     * @par Oracle
     * [laboratorio, magna].
     */
    @Test
    public void testCercaConCriteri() throws DatiNonValidiException {
        CriteriAule criteri = new CriteriAule();
        criteri.setCapienzaMinima(35);
        criteri.setDotazioni(dotazioni(Dotazione.PROIETTORE));
        assertEquals(Arrays.asList(laboratorio, magna), gestore.cerca(criteri));
    }

    /**
     * @brief UTC33.3 Test GestoreAule – Nessuna aula soddisfa i criteri.
     *
     * @par Test items
     * class GestoreAule: cerca; class CriteriAule: costruttore, setCodice
     * @par Input
     * codice "Z9-999".
     * @par Oracle
     * lista vuota.
     */
    @Test
    public void testCercaNessunRisultato() {
        CriteriAule criteri = new CriteriAule();
        criteri.setCodice("Z9-999");
        assertTrue(gestore.cerca(criteri).isEmpty());
    }

    // ------------------------------------------------------------- inserisci

    /**
     * @brief UTC33.4 Test GestoreAule – Inserimento valido con capienza 1 (valore limite, UC1).
     *
     * @par Test items
     * class GestoreAule: inserisci; class Aula: getCodice, getCapienza; class Archivio:
     * trovaAula
     * @par Input
     * G1-001, capienza 1, nessuna dotazione.
     * @par Oracle
     * aula restituita presente nell'archivio e salvata nel deposito con una sola chiamata.
     */
    @Test
    public void testInserisci() throws DatiNonValidiException, PersistenzaException {
        Aula nuova = gestore.inserisci("G1-001", "Aula Nuova", "G1", 2, 1, dotazioni());
        assertEquals("G1-001", nuova.getCodice());
        assertSame(nuova, archivio.trovaAula("G1-001").get());
        assertEquals(1, deposito.getInserimenti());
        assertEquals(1, deposito.trova("G1-001").get().getCapienza());
    }

    /**
     * @brief UTC33.5 Test GestoreAule – Inserimento al piano più basso dell'edificio (seminterrato, valore limite).
     *
     * @par Test items
     * class GestoreAule: inserisci; class Archivio: trovaAula; class Aula: getDotazioni
     * @par Input
     * G1-002, edificio G1 (piani da -2 a 2), piano -2.
     * @par Oracle
     * aula inserita con piano -2.
     */
    @Test
    public void testInserisciPianoNegativo() throws DatiNonValidiException, PersistenzaException {
        Aula nuova = gestore.inserisci("G1-002", "Aula Interrata", "G1", -2, 20,
                dotazioni(Dotazione.PROIETTORE));
        assertEquals(-2, archivio.trovaAula("G1-002").get().getPiano());
        assertEquals(dotazioni(Dotazione.PROIETTORE), nuova.getDotazioni());
    }

    /**
     * @brief UTC33.6 Test GestoreAule – Dati non validi (UC1 flusso 4a; FI1.3, FI1.13).
     *
     * @par Test items
     * class GestoreAule: inserisci; class DatiNonValidiException: getErrori; class Archivio:
     * getAule
     * @par Input
     * nome vuoto e capienza 0.
     * @par Oracle
     * DatiNonValidiException con i campi nome e capienza; archivio e deposito invariati.
     */
    @Test
    public void testInserisciDatiNonValidi() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisci("G1-001", "", "G1", 0, 0, dotazioni()));
        assertEquals(Arrays.asList("nome", "capienza"),
                Arrays.asList(e.getErrori().keySet().toArray()));
        assertEquals(3, archivio.getAule().size());
        assertEquals(0, deposito.getInserimenti());
    }

    /**
     * @brief UTC33.7 Test GestoreAule – Codice già presente, senza distinguere maiuscole e
     *        minuscole (FI1.2).
     *
     * @par Test items
     * class GestoreAule: inserisci; class DatiNonValidiException: getErrori; class Archivio:
     * getAule
     * @par Input
     * " e2-001 ".
     * @par Oracle
     * DatiNonValidiException con il solo campo codice, motivo «codice già presente»; il
     * deposito non è chiamato.
     */
    @Test
    public void testInserisciCodiceDuplicato() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisci(" e2-001 ", "Altra Aula", "E2", 1, 50, dotazioni()));
        assertEquals(Collections.singletonMap("codice", "codice già presente"), e.getErrori());
        assertEquals(0, deposito.getInserimenti());
        assertEquals(3, archivio.getAule().size());
    }

    /**
     * @brief UTC33.8 Test GestoreAule – Salvataggio non riuscito (FI5.6).
     *
     * @par Test items
     * class GestoreAule: inserisci; class Archivio: trovaAula
     * @par Input
     * deposito guasto.
     * @par Oracle
     * PersistenzaException; l'aula non è nell'archivio né nel deposito.
     */
    @Test
    public void testInserisciDepositoNonRiuscito() {
        deposito.falliscaAlProssimo();
        assertThrows(PersistenzaException.class,
                () -> gestore.inserisci("G1-001", "Aula Nuova", "G1", 2, 10, dotazioni()));
        assertFalse(archivio.trovaAula("G1-001").isPresent());
        assertFalse(deposito.trova("G1-001").isPresent());
    }

    // -------------------------------------------------------------- modifica

    /**
     * @brief UTC33.9 Test GestoreAule – Modifica senza cambi di strumentazione, con prenotazioni
     *        future (UC2).
     *
     * @par Test items
     * class GestoreAule: modifica; class EsitoModificaAula: getAvvisoPerdita,
     * getAvvisoNuovaStrumentazione; class Archivio: trovaAula; class Aula: getNome, getCapienza
     * @par Input
     * Aula Magna, nuovo nome e capienza, stessa strumentazione.
     * @par Oracle
     * nessun avviso proposto; stesso oggetto con i nuovi dati; deposito aggiornato; nessuna e-mail.
     */
    @Test
    public void testModificaSenzaRimozioni() throws DatiNonValidiException, PersistenzaException {
        EsitoModificaAula esito = gestore.modifica(magna, "Aula Magna Nuova", "E2", 0, 250,
                dotazioni(Dotazione.PROIETTORE, Dotazione.IMPIANTO_AUDIO));
        assertFalse(esito.getAvvisoPerdita().isPresent());
        assertFalse(esito.getAvvisoNuovaStrumentazione().isPresent());
        assertSame(magna, archivio.trovaAula("E2-001").get());
        assertEquals("Aula Magna Nuova", magna.getNome());
        assertEquals(250, magna.getCapienza());
        assertEquals("Aula Magna Nuova", deposito.trova("E2-001").get().getNome());
        assertEquals(1, deposito.getAggiornamenti());
        assertTrue(posta.getRicevuti().isEmpty());
    }

    /**
     * @brief UTC33.10 Test GestoreAule – Dotazione rimossa e prenotazioni future: avviso
     *        proposto (UC16, FI6.8).
     *
     * @par Test items
     * class GestoreAule: modifica; class EsitoModificaAula: getAvvisoPerdita; class
     * AvvisoStrumentazione: getAula, getDotazioniRimosse, getDocenti, prenotazioniDi; class
     * Aula: getDotazioni
     * @par Input
     * Aula Magna senza proiettore.
     * @par Oracle
     * avviso con l'aula, {PROIETTORE}, i docenti Bianchi e Rossi (non Verdi, che ha solo una
     * prenotazione passata); nessuna e-mail inviata.
     */
    @Test
    public void testModificaAvvisoProposto() throws DatiNonValidiException, PersistenzaException {
        Optional<AvvisoStrumentazione> proposta = gestore.modifica(magna, "Aula Magna", "E2", 0, 300,
                dotazioni(Dotazione.IMPIANTO_AUDIO)).getAvvisoPerdita();
        assertTrue(proposta.isPresent());
        AvvisoStrumentazione avviso = proposta.get();
        assertSame(magna, avviso.getAula());
        assertEquals(dotazioni(Dotazione.PROIETTORE), avviso.getDotazioniRimosse());
        assertEquals(Arrays.asList(bianchi, rossi), avviso.getDocenti());
        assertEquals(Collections.singletonList(futuraRossi), avviso.prenotazioniDi(rossi));
        assertEquals(dotazioni(Dotazione.IMPIANTO_AUDIO), magna.getDotazioni());
        assertTrue(posta.getRicevuti().isEmpty());
    }

    /**
     * @brief UTC33.11 Test GestoreAule – Dotazione rimossa ma solo prenotazioni passate.
     *
     * @par Test items
     * class GestoreAule: modifica; class Aula: getDotazioni
     * @par Input
     * laboratorio senza computer.
     * @par Oracle
     * nessun avviso; modifica salvata.
     */
    @Test
    public void testModificaRimozioniSenzaPrenotazioniFuture()
            throws DatiNonValidiException, PersistenzaException {
        Optional<AvvisoStrumentazione> avviso = gestore.modifica(laboratorio, "Laboratorio di Informatica",
                "E1", 1, 40, dotazioni(Dotazione.PROIETTORE, Dotazione.PRESE_ELETTRICHE)).getAvvisoPerdita();
        assertFalse(avviso.isPresent());
        assertFalse(laboratorio.getDotazioni().contains(Dotazione.COMPUTER));
    }

    /**
     * @brief UTC33.12 Test GestoreAule – Nessuna dotazione rimossa e nessuna prenotazione.
     *
     * @par Test items
     * class GestoreAule: modifica; class Aula: getNome
     * @par Input
     * aula seminari con un nuovo nome.
     * @par Oracle
     * nessun avviso.
     */
    @Test
    public void testModificaSenzaRimozioniSenzaPrenotazioni()
            throws DatiNonValidiException, PersistenzaException {
        assertFalse(gestore.modifica(seminari, "Sala Seminari", "F3", -1, 30,
                dotazioni(Dotazione.LAVAGNA_INTERATTIVA)).getAvvisoPerdita().isPresent());
        assertEquals("Sala Seminari", seminari.getNome());
    }

    /**
     * @brief UTC33.13 Test GestoreAule – Prenotazione che inizia esattamente adesso (valore
     *        limite).
     *
     * @par Test items
     * class GestoreAule: modifica; class Archivio: aggiungiPrenotazioni; class
     * AvvisoStrumentazione: getDocenti
     * @par Input
     * aula seminari con una prenotazione oggi alle 09:00, lavagna rimossa.
     * @par Oracle
     * la prenotazione è futura, quindi l'avviso è proposto.
     */
    @Test
    public void testModificaPrenotazioneCheIniziaAdesso()
            throws DatiNonValidiException, PersistenzaException {
        Prenotazione adesso = DatiDiProva.prenotazione(seminari, verdi,
                DatiDiProva.oggi("09:00", "10:00"));
        archivio.aggiungiPrenotazioni(Collections.singletonList(adesso));
        Optional<AvvisoStrumentazione> proposta = gestore.modifica(seminari, "Aula Seminari", "F3", -1, 30,
                dotazioni()).getAvvisoPerdita();
        assertTrue(proposta.isPresent());
        AvvisoStrumentazione avviso = proposta.get();
        assertEquals(Collections.singletonList(verdi), avviso.getDocenti());
    }

    /**
     * @brief UTC33.14 Test GestoreAule – Prenotazione già iniziata (valore limite).
     *
     * @par Test items
     * class GestoreAule: modifica; class Archivio: aggiungiPrenotazioni
     * @par Input
     * aula seminari con una prenotazione oggi dalle 08:00, lavagna rimossa.
     * @par Oracle
     * nessuna prenotazione futura, quindi nessun avviso.
     */
    @Test
    public void testModificaPrenotazioneGiaIniziata()
            throws DatiNonValidiException, PersistenzaException {
        Prenotazione iniziata = DatiDiProva.prenotazione(seminari, verdi,
                DatiDiProva.oggi("08:00", "10:00"));
        archivio.aggiungiPrenotazioni(Collections.singletonList(iniziata));
        assertFalse(gestore.modifica(seminari, "Aula Seminari", "F3", -1, 30, dotazioni())
                .getAvvisoPerdita().isPresent());
    }

    /**
     * @brief UTC33.15 Test GestoreAule – Dati non validi nella modifica (UC2; FI1.13).
     *
     * @par Test items
     * class GestoreAule: modifica; class DatiNonValidiException: getErrori; class Aula:
     * getCapienza, getDotazioni
     * @par Input
     * capienza -1.
     * @par Oracle
     * DatiNonValidiException sul campo capienza; aula e deposito invariati.
     */
    @Test
    public void testModificaDatiNonValidi() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.modifica(magna, "Aula Magna", "E2", 0, -1, dotazioni()));
        assertTrue(e.getErrori().containsKey("capienza"));
        assertEquals(300, magna.getCapienza());
        assertEquals(dotazioni(Dotazione.PROIETTORE, Dotazione.IMPIANTO_AUDIO), magna.getDotazioni());
        assertEquals(0, deposito.getAggiornamenti());
    }

    /**
     * @brief UTC33.16 Test GestoreAule – Salvataggio della modifica non riuscito (FI5.6).
     *
     * @par Test items
     * class GestoreAule: modifica; class Aula: getNome, getDotazioni
     * @par Input
     * proiettore rimosso, deposito guasto.
     * @par Oracle
     * PersistenzaException; aula in memoria e dati salvati invariati; nessun avviso né e-mail.
     */
    @Test
    public void testModificaDepositoNonRiuscito() {
        deposito.falliscaAlProssimo();
        assertThrows(PersistenzaException.class, () -> gestore.modifica(magna, "Nuovo Nome", "E2",
                0, 300, dotazioni(Dotazione.IMPIANTO_AUDIO)));
        assertEquals("Aula Magna", magna.getNome());
        assertTrue(magna.getDotazioni().contains(Dotazione.PROIETTORE));
        assertEquals("Aula Magna", deposito.trova("E2-001").get().getNome());
        assertTrue(posta.getRicevuti().isEmpty());
    }

    // ----------------------------------------------------------- inviaAvviso

    /**
     * @brief UTC33.17 Test GestoreAule – Invio dell'avviso confermato dall'Operatore (UC16,
     *        FI6.9).
     *
     * @par Test items
     * class GestoreAule: modifica, inviaAvviso; class Docente: getEmail; class EsitoInvio:
     * getRaggiunti, completo
     * @par Input
     * avviso della rimozione del proiettore.
     * @par Oracle
     * una e-mail per docente, Bianchi poi Rossi; esito completo; nessuna nuova scrittura nel
     * deposito.
     */
    @Test
    public void testInviaAvviso() throws DatiNonValidiException, PersistenzaException {
        AvvisoStrumentazione avviso = gestore.modifica(magna, "Aula Magna", "E2", 0, 300,
                dotazioni(Dotazione.IMPIANTO_AUDIO)).getAvvisoPerdita().get();
        EsitoInvio esito = gestore.inviaAvviso(avviso);
        assertEquals(Arrays.asList(bianchi.getEmail(), rossi.getEmail()), posta.getDestinatari());
        assertEquals(Arrays.asList(bianchi.getEmail(), rossi.getEmail()), esito.getRaggiunti());
        assertTrue(esito.completo());
        assertEquals(1, deposito.getScritture());
    }

    /**
     * @brief UTC33.18 Test GestoreAule – Avviso con un docente non raggiungibile (FI6.13).
     *
     * @par Test items
     * class GestoreAule: modifica, inviaAvviso; class Docente: getEmail; class EsitoInvio:
     * getNonRaggiunti, getRaggiunti
     * @par Input
     * posta che fallisce per Rossi.
     * @par Oracle
     * Rossi tra i non raggiunti, Bianchi tra i raggiunti.
     */
    @Test
    public void testInviaAvvisoDocenteNonRaggiunto()
            throws DatiNonValidiException, PersistenzaException {
        AvvisoStrumentazione avviso = gestore.modifica(magna, "Aula Magna", "E2", 0, 300,
                dotazioni(Dotazione.IMPIANTO_AUDIO)).getAvvisoPerdita().get();
        posta.fallisciPer(rossi.getEmail());
        EsitoInvio esito = gestore.inviaAvviso(avviso);
        assertEquals(Collections.singletonList(rossi.getEmail()), esito.getNonRaggiunti());
        assertEquals(Collections.singletonList(bianchi.getEmail()), esito.getRaggiunti());
    }

    // ------------------------------------------------------ contaPrenotazioni

    /**
     * @brief UTC33.19 Test GestoreAule – Conteggio delle prenotazioni passate e future
     *        (FI1.18).
     *
     * @par Test items
     * class GestoreAule: contaPrenotazioni
     * @par Input
     * le tre aule.
     * @par Oracle
     * magna 3, laboratorio 1, seminari 0.
     */
    @Test
    public void testContaPrenotazioni() {
        assertEquals(3, gestore.contaPrenotazioni(magna));
        assertEquals(1, gestore.contaPrenotazioni(laboratorio));
        assertEquals(0, gestore.contaPrenotazioni(seminari));
    }

    // ---------------------------------------------------------------- elimina

    /**
     * @brief UTC33.20 Test GestoreAule – Eliminazione di un'aula senza prenotazioni (UC3).
     *
     * @par Test items
     * class GestoreAule: elimina; class Archivio: trovaAula
     * @par Input
     * aula seminari.
     * @par Oracle
     * non più nell'archivio né nel deposito.
     */
    @Test
    public void testElimina() throws OperazioneNonConsentitaException, PersistenzaException {
        gestore.elimina(seminari);
        assertFalse(archivio.trovaAula("F3-012").isPresent());
        assertFalse(deposito.trova("F3-012").isPresent());
        assertEquals(1, deposito.getEliminazioni());
    }

    /**
     * @brief UTC33.21 Test GestoreAule – Eliminazione bloccata da prenotazioni (UC3 flusso 2a,
     *        FI1.6).
     *
     * @par Test items
     * class GestoreAule: elimina; class OperazioneNonConsentitaException: getMessage; class
     * Archivio: trovaAula
     * @par Input
     * Aula Magna (3 prenotazioni).
     * @par Oracle
     * OperazioneNonConsentitaException con codice e numero; archivio e deposito invariati.
     */
    @Test
    public void testEliminaConPrenotazioni() {
        OperazioneNonConsentitaException e = assertThrows(OperazioneNonConsentitaException.class,
                () -> gestore.elimina(magna));
        assertEquals("L'aula E2-001 ha 3 prenotazioni associate e non può essere eliminata.",
                e.getMessage());
        assertTrue(archivio.trovaAula("E2-001").isPresent());
        assertEquals(0, deposito.getEliminazioni());
    }

    /**
     * @brief UTC33.22 Test GestoreAule – Eliminazione bloccata da una sola prenotazione passata
     *        (valore limite).
     *
     * @par Test items
     * class GestoreAule: elimina; class OperazioneNonConsentitaException: getMessage
     * @par Input
     * laboratorio.
     * @par Oracle
     * OperazioneNonConsentitaException con il messaggio al singolare.
     */
    @Test
    public void testEliminaConUnaPrenotazione() {
        OperazioneNonConsentitaException e = assertThrows(OperazioneNonConsentitaException.class,
                () -> gestore.elimina(laboratorio));
        assertEquals("L'aula E1-105 ha 1 prenotazione associata e non può essere eliminata.",
                e.getMessage());
    }

    /**
     * @brief UTC33.23 Test GestoreAule – Eliminazione non riuscita nel deposito (FI5.6).
     *
     * @par Test items
     * class GestoreAule: elimina; class Archivio: trovaAula
     * @par Input
     * aula seminari, deposito guasto.
     * @par Oracle
     * PersistenzaException; l'aula è ancora nell'archivio e nel deposito.
     */
    @Test
    public void testEliminaDepositoNonRiuscito() {
        deposito.falliscaAlProssimo();
        assertThrows(PersistenzaException.class, () -> gestore.elimina(seminari));
        assertTrue(archivio.trovaAula("F3-012").isPresent());
        assertTrue(deposito.trova("F3-012").isPresent());
    }

    // ------------------------------------------- nuova strumentazione (UC18)

    /**
     * @brief UTC33.24 Test GestoreAule – Dotazione aggiunta e prenotazioni future: proposta di
     *        avviso restituita e inviata solo dopo conferma (UC18; FI6.15, FI6.16).
     *
     * @par Test items
     * class GestoreAule: modifica, inviaAvviso; class EsitoModificaAula: getAvvisoPerdita,
     * getAvvisoNuovaStrumentazione; class AvvisoStrumentazione: getTipo, getDotazioni,
     * getDocenti; class EsitoInvio: getRaggiunti, completo; class Messaggio: getOggetto, getCorpo
     * @par Input
     * Aula Magna con in più il computer.
     * @par Oracle
     * modifica() non invia e-mail e restituisce la proposta di tipo AGGIUNTA per Bianchi e Rossi
     * (non per Verdi, che ha solo una prenotazione passata); inviaAvviso() invia una sola e-mail
     * per Bianchi e una per Rossi con il computer nel testo; esito completo; modifica salvata.
     */
    @Test
    public void testModificaNuovaStrumentazione() throws DatiNonValidiException, PersistenzaException {
        EsitoModificaAula esito = gestore.modifica(magna, "Aula Magna", "E2", 0, 300,
                dotazioni(Dotazione.PROIETTORE, Dotazione.IMPIANTO_AUDIO, Dotazione.COMPUTER));
        assertFalse(esito.getAvvisoPerdita().isPresent());
        assertTrue(esito.getAvvisoNuovaStrumentazione().isPresent());
        assertTrue(posta.getRicevuti().isEmpty());
        AvvisoStrumentazione avviso = esito.getAvvisoNuovaStrumentazione().get();
        assertEquals(AvvisoStrumentazione.Tipo.AGGIUNTA, avviso.getTipo());
        assertEquals(dotazioni(Dotazione.COMPUTER), avviso.getDotazioni());
        assertEquals(Arrays.asList(bianchi, rossi), avviso.getDocenti());
        assertTrue(magna.getDotazioni().contains(Dotazione.COMPUTER));
        assertEquals(1, deposito.getAggiornamenti());

        EsitoInvio invio = gestore.inviaAvviso(avviso);
        assertEquals(Arrays.asList(bianchi.getEmail(), rossi.getEmail()), posta.getDestinatari());
        assertEquals(Arrays.asList(bianchi.getEmail(), rossi.getEmail()), invio.getRaggiunti());
        assertTrue(invio.completo());
        Messaggio messaggio = posta.getInviati().get(1);
        assertEquals("Avviso: nuova strumentazione nell'aula E2-001", messaggio.getOggetto());
        assertTrue(messaggio.getCorpo().contains("- " + Dotazione.COMPUTER.getEtichetta()));
    }

    /**
     * @brief UTC33.25 Test GestoreAule – Dotazione aggiunta ma solo prenotazioni passate.
     *
     * @par Test items
     * class GestoreAule: modifica; class EsitoModificaAula: getAvvisoPerdita,
     * getAvvisoNuovaStrumentazione
     * @par Input
     * laboratorio con in più la lavagna interattiva.
     * @par Oracle
     * nessuna e-mail e nessuna proposta di avviso; modifica salvata.
     */
    @Test
    public void testModificaNuovaStrumentazioneSenzaPrenotazioniFuture()
            throws DatiNonValidiException, PersistenzaException {
        EsitoModificaAula esito = gestore.modifica(laboratorio, "Laboratorio di Informatica", "E1", 1, 40,
                dotazioni(Dotazione.COMPUTER, Dotazione.PROIETTORE, Dotazione.PRESE_ELETTRICHE,
                        Dotazione.LAVAGNA_INTERATTIVA));
        assertTrue(posta.getRicevuti().isEmpty());
        assertFalse(esito.getAvvisoPerdita().isPresent());
        assertFalse(esito.getAvvisoNuovaStrumentazione().isPresent());
        assertTrue(laboratorio.getDotazioni().contains(Dotazione.LAVAGNA_INTERATTIVA));
    }

    /**
     * @brief UTC33.26 Test GestoreAule – Dotazione sostituita: proposte di avviso di perdita e
     *        di nuova strumentazione entrambe restituite senza invio automatico (UC16, UC18).
     *
     * @par Test items
     * class GestoreAule: modifica; class EsitoModificaAula: getAvvisoPerdita,
     * getAvvisoNuovaStrumentazione; class AvvisoStrumentazione: getTipo, getDotazioni, getDocenti
     * @par Input
     * Aula Magna con il computer al posto del proiettore.
     * @par Oracle
     * nessuna e-mail inviata da modifica(); proposta di perdita per il proiettore e proposta di
     * nuova strumentazione per il computer agli stessi docenti (Bianchi, Rossi).
     */
    @Test
    public void testModificaStrumentazioneSostituita() throws DatiNonValidiException, PersistenzaException {
        EsitoModificaAula esito = gestore.modifica(magna, "Aula Magna", "E2", 0, 300,
                dotazioni(Dotazione.IMPIANTO_AUDIO, Dotazione.COMPUTER));
        assertTrue(posta.getRicevuti().isEmpty());
        AvvisoStrumentazione perdita = esito.getAvvisoPerdita().get();
        assertEquals(AvvisoStrumentazione.Tipo.PERDITA, perdita.getTipo());
        assertEquals(dotazioni(Dotazione.PROIETTORE), perdita.getDotazioni());
        assertEquals(Arrays.asList(bianchi, rossi), perdita.getDocenti());
        AvvisoStrumentazione nuova = esito.getAvvisoNuovaStrumentazione().get();
        assertEquals(AvvisoStrumentazione.Tipo.AGGIUNTA, nuova.getTipo());
        assertEquals(dotazioni(Dotazione.COMPUTER), nuova.getDotazioni());
        assertEquals(Arrays.asList(bianchi, rossi), nuova.getDocenti());
    }

    /**
     * @brief UTC33.27 Test GestoreAule – Avviso di nuova strumentazione con un docente non
     *        raggiungibile (FI6.12, FI6.13).
     *
     * @par Test items
     * class GestoreAule: modifica, inviaAvviso; class EsitoInvio: getRaggiunti, getNonRaggiunti;
     * class Aula: getDotazioni
     * @par Input
     * Aula Magna con in più il computer, posta che fallisce per Rossi.
     * @par Oracle
     * Rossi tra i non raggiunti, Bianchi tra i raggiunti; la modifica resta salvata.
     */
    @Test
    public void testModificaNuovaStrumentazioneDocenteNonRaggiunto()
            throws DatiNonValidiException, PersistenzaException {
        posta.fallisciPer(rossi.getEmail());
        AvvisoStrumentazione avviso = gestore.modifica(magna, "Aula Magna", "E2", 0, 300,
                dotazioni(Dotazione.PROIETTORE, Dotazione.IMPIANTO_AUDIO, Dotazione.COMPUTER))
                .getAvvisoNuovaStrumentazione().get();
        EsitoInvio invio = gestore.inviaAvviso(avviso);
        assertEquals(Collections.singletonList(rossi.getEmail()), invio.getNonRaggiunti());
        assertEquals(Collections.singletonList(bianchi.getEmail()), invio.getRaggiunti());
        assertTrue(magna.getDotazioni().contains(Dotazione.COMPUTER));
        assertTrue(deposito.trova("E2-001").get().getDotazioni().contains(Dotazione.COMPUTER));
    }

    // ------------------------------------- formato, omonimie, edifici e piani

    /**
     * @brief UTC33.28 Test GestoreAule – Codice nel formato sbagliato (FI1.20).
     *
     * @par Test items
     * class GestoreAule: inserisci; class DatiNonValidiException: getErrori
     * @par Input
     * "G1001", "g1-001", "G1-01", "G1-0011", "1G-001", "GG-001".
     * @par Oracle
     * per ognuno DatiNonValidiException con il solo campo codice e il motivo del formato; nessun
     * inserimento.
     */
    @Test
    public void testInserisciCodiceFormatoNonValido() {
        for (final String codice : Arrays.asList("G1001", "g1-001", "G1-01", "G1-0011", "1G-001", "GG-001")) {
            DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                    () -> gestore.inserisci(codice, "Aula Nuova", "G1", 0, 10, dotazioni()), codice);
            assertEquals(Collections.singletonMap("codice",
                    "inserire una lettera maiuscola, una cifra, il trattino e tre cifre (es. E1-103)"),
                    e.getErrori(), codice);
        }
        assertEquals(0, deposito.getInserimenti());
    }

    /**
     * @brief UTC33.29 Test GestoreAule – Nome già usato nello stesso edificio (FI1.21).
     *
     * @par Test items
     * class GestoreAule: inserisci, modifica; class DatiNonValidiException: getErrori
     * @par Input
     * inserimento di " aula magna " nell'edificio E2; modifica del laboratorio con nome
     * "Aula Magna" e spostamento in E2.
     * @par Oracle
     * DatiNonValidiException con il solo campo nome e il motivo che cita l'edificio E2; archivio
     * e deposito invariati.
     */
    @Test
    public void testNomeDuplicatoNelloStessoEdificio() {
        Map<String, String> atteso = Collections.singletonMap("nome",
                "nome già usato da un'altra aula dell'edificio E2");
        DatiNonValidiException inserimento = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisci("E2-002", " aula magna ", "E2", 0, 50, dotazioni()));
        assertEquals(atteso, inserimento.getErrori());
        DatiNonValidiException modifica = assertThrows(DatiNonValidiException.class,
                () -> gestore.modifica(laboratorio, "Aula Magna", "E2", 1, 40, dotazioni()));
        assertEquals(atteso, modifica.getErrori());
        assertEquals(3, archivio.getAule().size());
        assertEquals("E1", laboratorio.getEdificio());
        assertEquals(0, deposito.getScritture());
    }

    /**
     * @brief UTC33.30 Test GestoreAule – Stesso nome in un altro edificio (FI1.21).
     *
     * @par Test items
     * class GestoreAule: inserisci; class Archivio: trovaAula
     * @par Input
     * "Aula Magna" nell'edificio E1.
     * @par Oracle
     * aula inserita: il nome deve essere unico solo dentro lo stesso edificio.
     */
    @Test
    public void testNomeUgualeInAltroEdificio() throws DatiNonValidiException, PersistenzaException {
        gestore.inserisci("E1-001", "Aula Magna", "E1", 0, 200, dotazioni());
        assertTrue(archivio.trovaAula("E1-001").isPresent());
    }

    /**
     * @brief UTC33.31 Test GestoreAule – Edificio non registrato e codice dell'edificio scritto
     *        in minuscolo (FI1.22).
     *
     * @par Test items
     * class GestoreAule: inserisci, modifica; class DatiNonValidiException: getErrori; class
     * Aula: getEdificio
     * @par Input
     * inserimento nell'edificio "Z9"; inserimento nell'edificio " g1 "; modifica di un'aula
     * esistente dell'edificio H1, che non è tra quelli registrati, lasciando H1.
     * @par Oracle
     * "Z9" e H1 rifiutati con il solo campo edificio; " g1 " accettato e salvato come "G1".
     */
    @Test
    public void testEdificioNonRegistrato() throws DatiNonValidiException, PersistenzaException {
        Map<String, String> atteso = Collections.singletonMap("edificio", "scegliere un edificio dell'elenco");
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisci("Z9-001", "Aula Z", "Z9", 0, 10, dotazioni()));
        assertEquals(atteso, e.getErrori());
        Aula nuova = gestore.inserisci("G1-003", "Aula Tre", " g1 ", 1, 10, dotazioni());
        assertEquals("G1", nuova.getEdificio());
        final Aula vecchia = DatiDiProva.aula("H1-001", "Aula Vecchia", "H1", 0, 20);
        archivio.aggiungiAula(vecchia);
        DatiNonValidiException modifica = assertThrows(DatiNonValidiException.class,
                () -> gestore.modifica(vecchia, "Aula Vecchia", "H1", 0, 25, dotazioni()));
        assertEquals(atteso, modifica.getErrori());
        assertEquals(20, vecchia.getCapienza());
    }

    /**
     * @brief UTC33.32 Test GestoreAule – Piano fuori dai piani dell'edificio (FI1.23, valori
     *        limite).
     *
     * @par Test items
     * class GestoreAule: inserisci; class DatiNonValidiException: getErrori
     * @par Input
     * edificio E1 (piani da -1 a 2): piani 3 e -2 rifiutati, piani -1 e 2 accettati.
     * @par Oracle
     * DatiNonValidiException con il solo campo piano e il motivo con i piani dell'edificio; i
     * piani agli estremi sono accettati.
     */
    @Test
    public void testPianoFuoriEdificio() throws DatiNonValidiException, PersistenzaException {
        Map<String, String> atteso = Collections.singletonMap("piano", "l'edificio E1 ha i piani da -1 a 2");
        for (final int piano : new int[] {3, -2}) {
            DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                    () -> gestore.inserisci("E1-300", "Aula Alta", "E1", piano, 10, dotazioni()));
            assertEquals(atteso, e.getErrori());
        }
        assertEquals(2, gestore.inserisci("E1-201", "Aula 201", "E1", 2, 10, dotazioni()).getPiano());
        assertEquals(-1, gestore.inserisci("E1-001", "Aula S1", "E1", -1, 10, dotazioni()).getPiano());
    }

    /**
     * @brief UTC33.33 Test GestoreAule – Elenco degli edifici registrati (IU2.5).
     *
     * @par Test items
     * class GestoreAule: getEdifici, trovaEdificio; class Edificio: getCodice
     * @par Input
     * edifici di prova; ricerche di " e2 " e "Z9".
     * @par Oracle
     * edifici ordinati per codice, elenco non modificabile; " e2 " trova E2, "Z9" nessun
     * edificio.
     */
    @Test
    public void testElencoEdifici() {
        List<Edificio> edifici = gestore.getEdifici();
        assertEquals(Arrays.asList("E1", "E2", "F3", "G1"),
                Arrays.asList(edifici.get(0).getCodice(), edifici.get(1).getCodice(),
                        edifici.get(2).getCodice(), edifici.get(3).getCodice()));
        assertThrows(UnsupportedOperationException.class, () -> edifici.remove(0));
        assertEquals("E2", gestore.trovaEdificio(" e2 ").get().getCodice());
        assertFalse(gestore.trovaEdificio("Z9").isPresent());
    }

    // ----------------------------------------- indisponibilità temporanea (UC19)

    /**
     * @brief UTC33.34 Test GestoreAule – prenotazioniDi() restituisce le prenotazioni dell'aula (FI1.24).
     */
    @Test
    public void testPrenotazioniDiAula() {
        assertEquals(3, gestore.prenotazioniDi(magna).size());
        assertEquals(1, gestore.prenotazioniDi(laboratorio).size());
        assertTrue(gestore.prenotazioniDi(seminari).isEmpty());
    }

    /**
     * @brief UTC33.35 Test GestoreAule – Impostazione indisponibilità temporanea: salva, non cancella prenotazioni e invia e-mail con timeout (UC19, FI1.26, FI6.19).
     */
    @Test
    public void testImpostaIndisponibilita() throws Exception {
        LocalDate inizio = DatiDiProva.OGGI.plusDays(1);
        LocalDate fine = DatiDiProva.OGGI.plusDays(10);
        EsitoInvio esito = gestore.impostaIndisponibilita(magna, inizio, fine).invia();
        assertEquals(new PeriodoIndisponibilita(inizio, fine), magna.getIndisponibilita().get());
        assertEquals(new PeriodoIndisponibilita(inizio, fine),
                deposito.trova("E2-001").get().getIndisponibilita().get());
        assertEquals(3, archivio.prenotazioniDi(magna).size());
        assertEquals(Arrays.asList(bianchi.getEmail(), rossi.getEmail()), esito.getRaggiunti());
        assertEquals(Arrays.asList(bianchi.getEmail(), rossi.getEmail()), posta.getDestinatari());
        String corpoRossi = posta.getInviati().get(1).getCorpo();
        assertTrue(corpoRossi.contains("Aula non disponibile tra 10/12/2026 e 19/12/2026"));
        assertTrue(corpoRossi.contains("non sono state cancellate"));
        assertTrue(corpoRossi.contains("timeout"));
    }

    /**
     * @brief UTC33.36 Test GestoreAule – Modifica (prolungamento) del periodo di indisponibilità: accetta la data di inizio originaria già trascorsa e rinvia e-mail (UC19, FI1.29, FI6.19).
     */
    @Test
    public void testModificaPeriodoIndisponibilita() throws Exception {
        LocalDate inizioPrecedente = DatiDiProva.OGGI.minusDays(1);
        LocalDate finePrecedente = DatiDiProva.OGGI.plusDays(3);
        PeriodoIndisponibilita attivo = new PeriodoIndisponibilita(inizioPrecedente, finePrecedente);
        magna.aggiornaDa(magna.conIndisponibilita(attivo));
        deposito.aggiorna(magna);

        LocalDate nuovaFine = DatiDiProva.OGGI.plusDays(12);
        EsitoInvio esito = gestore.impostaIndisponibilita(magna, inizioPrecedente, nuovaFine).invia();
        assertEquals(new PeriodoIndisponibilita(inizioPrecedente, nuovaFine),
                magna.getIndisponibilita().get());
        assertEquals(Arrays.asList(bianchi.getEmail(), rossi.getEmail()), esito.getRaggiunti());
        assertTrue(posta.getInviati().get(0).getCorpo()
                .contains("Aula non disponibile tra 08/12/2026 e 21/12/2026"));
    }

    /**
     * @brief UTC33.37 Test GestoreAule – Date non valide per indisponibilità rifiutate senza modifiche né e-mail.
     */
    @Test
    public void testImpostaIndisponibilitaDateNonValide() {
        DatiNonValidiException passata = assertThrows(DatiNonValidiException.class,
                () -> gestore.impostaIndisponibilita(magna,
                        DatiDiProva.OGGI.minusDays(2), DatiDiProva.OGGI.minusDays(1)));
        assertTrue(passata.getErrori().containsKey(PeriodoIndisponibilita.CAMPO_DATA_INIZIO));
        assertTrue(passata.getErrori().containsKey(PeriodoIndisponibilita.CAMPO_DATA_FINE));
        assertFalse(magna.getIndisponibilita().isPresent());
        assertTrue(posta.getRicevuti().isEmpty());
    }

    /**
     * @brief UTC33.38 Test GestoreAule – Ripristino anticipato manuale (UC19, FI1.28, FI6.20).
     */
    @Test
    public void testRendiDisponibileAnticipato() throws Exception {
        gestore.impostaIndisponibilita(magna, DatiDiProva.OGGI, DatiDiProva.OGGI.plusDays(10)).invia();
        int inviatePrima = posta.getInviati().size();

        EsitoInvio esito = gestore.rendiDisponibile(magna).invia();
        assertFalse(magna.getIndisponibilita().isPresent());
        assertFalse(deposito.trova("E2-001").get().getIndisponibilita().isPresent());
        assertEquals(Arrays.asList(bianchi.getEmail(), rossi.getEmail()), esito.getRaggiunti());
        assertEquals(inviatePrima + 2, posta.getInviati().size());
        assertTrue(posta.getInviati().get(inviatePrima).getCorpo()
                .contains("tornata nuovamente disponibile"));
    }

    /**
     * @brief UTC33.39 Test GestoreAule – Ripristino manuale su aula già disponibile rifiutato.
     */
    @Test
    public void testRendiDisponibileAulaGiaDisponibile() {
        assertThrows(OperazioneNonConsentitaException.class, () -> gestore.rendiDisponibile(magna));
        assertTrue(posta.getRicevuti().isEmpty());
    }

    /**
     * @brief UTC33.40 Test GestoreAule – Scadenza automatica dell'indisponibilità e invio automatico delle e-mail (UC19, FI1.27, FI6.20).
     */
    @Test
    public void testVerificaScadenzeIndisponibilita() throws Exception {
        gestore.impostaIndisponibilita(magna, DatiDiProva.OGGI, DatiDiProva.OGGI.plusDays(6)).invia();
        assertFalse(gestore.hasIndisponibilitaScadute());
        assertTrue(gestore.verificaScadenzeIndisponibilita().isEmpty());

        Clock dopoScadenza = Clock.fixed(Instant.parse("2026-12-16T08:00:00Z"), ZoneOffset.UTC);
        ServizioNotifiche notificheDopo = new ServizioNotifiche(posta, new CompositoreMessaggi(), dopoScadenza);
        GestoreAule gestoreDopo = new GestoreAule(archivio, gestore.getEdifici(), deposito,
                notificheDopo, dopoScadenza);
        int inviatePrima = posta.getInviati().size();

        assertTrue(gestoreDopo.hasIndisponibilitaScadute());
        Map<Aula, InvioPreparato> ripristinate = gestoreDopo.verificaScadenzeIndisponibilita();
        assertEquals(1, ripristinate.size());
        assertTrue(ripristinate.containsKey(magna));
        assertFalse(magna.getIndisponibilita().isPresent());
        assertFalse(deposito.trova("E2-001").get().getIndisponibilita().isPresent());
        assertEquals(inviatePrima, posta.getInviati().size());
        assertEquals(Arrays.asList(bianchi.getEmail(), rossi.getEmail()),
                ripristinate.get(magna).invia().getRaggiunti());
        assertEquals(inviatePrima + 2, posta.getInviati().size());
        assertTrue(posta.getInviati().get(inviatePrima).getCorpo()
                .contains("tornata nuovamente disponibile"));
    }

    /**
     * @brief UTC33.41 Test GestoreAule – Modifica anagrafica dell'aula preserva l'indisponibilità attiva.
     */
    @Test
    public void testModificaPreservaIndisponibilita() throws Exception {
        PeriodoIndisponibilita periodo = new PeriodoIndisponibilita(
                DatiDiProva.OGGI, DatiDiProva.OGGI.plusDays(5));
        gestore.impostaIndisponibilita(magna, periodo.getDataInizio(), periodo.getDataFine()).invia();

        gestore.modifica(magna, "Aula Magna Nuova", "E2", 0, 280,
                dotazioni(Dotazione.PROIETTORE, Dotazione.IMPIANTO_AUDIO));
        assertEquals(periodo, magna.getIndisponibilita().get());
        assertEquals(periodo, deposito.trova("E2-001").get().getIndisponibilita().get());
    }
}
