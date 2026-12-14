/**
 * @file GestorePrenotazioniTest.java
 * @brief Test di unità della classe GestorePrenotazioni.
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
import it.unisa.diem.isitfree.dominio.FiltroPrenotazioni;
import it.unisa.diem.isitfree.dominio.Intervallo;
import it.unisa.diem.isitfree.dominio.PeriodoIndisponibilita;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.dominio.Serie;
import it.unisa.diem.isitfree.dominio.Settimana;
import it.unisa.diem.isitfree.dominio.TipoAttivita;
import it.unisa.diem.isitfree.notifiche.CompositoreMessaggi;
import it.unisa.diem.isitfree.notifiche.EsitoInvio;
import it.unisa.diem.isitfree.notifiche.Messaggio;
import it.unisa.diem.isitfree.notifiche.ServizioNotifiche;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import it.unisa.diem.isitfree.supporto.DatiDiProva;
import it.unisa.diem.isitfree.supporto.DepositoPrenotazioniInMemoria;
import it.unisa.diem.isitfree.supporto.PostaFinta;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica i casi d'uso delle prenotazioni (UC9-UC13, UC17), la cancellazione di quelle di un docente da eliminare (UC7) e le notifiche che producono.
 *
 * L'orologio è fermo su mercoledì 09/12/2026 ore 09:00. Il gestore usa il vero
 * ServizioNotifiche con una posta finta, così ogni test controlla anche le e-mail.
 *
 * Casi di test: UTC34.1–UTC34.55 (modello della lezione 18).
 */
public class GestorePrenotazioniTest {

    private static final String DATA_TRASCORSA = "la data è già trascorsa";
    private static final String ORA_TRASCORSA = "l'ora di inizio è già trascorsa";
    private static final String GIA_INIZIATA =
            "La prenotazione è già iniziata o trascorsa: si può solo cancellare.";

    private Archivio archivio;
    private DepositoPrenotazioniInMemoria deposito;
    private PostaFinta posta;
    private GestorePrenotazioni gestore;

    private Aula magna;
    private Aula laboratorio;
    private Aula seminari;
    private Docente rossi;
    private Docente bianchi;
    private Docente verdi;
    /** Rossi, Aula Magna, lunedì 14/12/2026 09:00-11:00. */
    private Prenotazione esistente;
    /** Bianchi, laboratorio, lunedì 07/12/2026 09:00-11:00 (trascorsa). */
    private Prenotazione passata;

    /**
     * @brief Prepara archivio e deposito con le stesse due prenotazioni, posta finta e gestore.
     */
    @BeforeEach
    public void setUp() {
        magna = DatiDiProva.aulaMagna();
        laboratorio = DatiDiProva.laboratorio();
        seminari = DatiDiProva.aulaSeminari();
        rossi = DatiDiProva.rossi();
        bianchi = DatiDiProva.bianchi();
        verdi = DatiDiProva.verdi();
        esistente = DatiDiProva.prenotazione(magna, rossi, DatiDiProva.futuro(5, "09:00", "11:00"));
        passata = DatiDiProva.prenotazione(laboratorio, bianchi, TipoAttivita.ESAME,
                "Analisi Matematica I", DatiDiProva.passato(2, "09:00", "11:00"), null);
        archivio = new Archivio(Arrays.asList(magna, laboratorio, seminari),
                Arrays.asList(rossi, bianchi, verdi), Arrays.asList(esistente, passata));
        deposito = new DepositoPrenotazioniInMemoria();
        deposito.precarica(archivio.getPrenotazioni());
        posta = new PostaFinta();
        ServizioNotifiche notifiche = new ServizioNotifiche(posta, new CompositoreMessaggi(),
                DatiDiProva.OROLOGIO);
        gestore = new GestorePrenotazioni(archivio, deposito, notifiche, DatiDiProva.OROLOGIO);
    }

    /**
     * @brief Aggiunge prenotazioni sia all'archivio sia al deposito, come se fossero già salvate.
     *
     * @param[in] nuove Prenotazioni da aggiungere.
     */
    private void aggiungi(List<Prenotazione> nuove) {
        archivio.aggiungiPrenotazioni(nuove);
        deposito.precarica(nuove);
    }

    /**
     * @brief Aggiunge una prenotazione ricorrente di Verdi nel laboratorio, il martedì 11:00-13:00.
     *
     * @return Le tre occorrenze del 15, 22 e 29/12/2026, in ordine di data.
     */
    private List<Prenotazione> serieVerdi() {
        List<Prenotazione> occorrenze = DatiDiProva.occorrenze(laboratorio, verdi,
                DatiDiProva.futuro(6, "11:00", "13:00"), DatiDiProva.OGGI.plusDays(20));
        aggiungi(occorrenze);
        return occorrenze;
    }

    /**
     * @brief Restituisce i campi segnalati da un'eccezione, nell'ordine in cui sono riportati.
     *
     * @param[in] e Eccezione da esaminare.
     * @return I nomi dei campi.
     */
    private static List<String> campi(DatiNonValidiException e) {
        return new ArrayList<>(e.getErrori().keySet());
    }

    /**
     * @brief Restituisce l'unica e-mail inviata, dopo aver verificato che sia una sola.
     *
     * @return Il messaggio inviato.
     */
    private Messaggio unicaEmail() {
        assertEquals(1, posta.getInviati().size());
        return posta.getInviati().get(0);
    }

    // ---------------------------------------------------------------- elenchi

    /**
     * @brief UTC34.1 Test GestorePrenotazioni – Elenco senza filtri, passate comprese (FI4.1).
     *
     * @par Test items
     * class GestorePrenotazioni: elenco; class FiltroPrenotazioni: costruttore
     * @par Input
     * filtro vuoto.
     * @par Oracle
     * [passata, esistente], in ordine di data.
     */
    @Test
    public void testElencoSenzaFiltri() {
        assertEquals(Arrays.asList(passata, esistente), gestore.elenco(new FiltroPrenotazioni()));
    }

    /**
     * @brief UTC34.2 Test GestorePrenotazioni – Elenco filtrato per aula (FI4.2).
     *
     * @par Test items
     * class GestorePrenotazioni: elenco; class FiltroPrenotazioni: costruttore, setAula
     * @par Input
     * filtro sull'Aula Magna.
     * @par Oracle
     * [esistente].
     */
    @Test
    public void testElencoFiltroAula() {
        FiltroPrenotazioni filtro = new FiltroPrenotazioni();
        filtro.setAula(magna);
        assertEquals(Collections.singletonList(esistente), gestore.elenco(filtro));
    }

    /**
     * @brief UTC34.3 Test GestorePrenotazioni – Vista settimanale (FI4.3).
     *
     * @par Test items
     * class GestorePrenotazioni: elencoSettimana; class Settimana: costruttore, successiva;
     * class FiltroPrenotazioni: costruttore
     * @par Input
     * settimana corrente (7-13/12) e successiva.
     * @par Oracle
     * [passata] e [esistente].
     */
    @Test
    public void testElencoSettimana() {
        Settimana corrente = new Settimana(DatiDiProva.OGGI);
        FiltroPrenotazioni tutte = new FiltroPrenotazioni();
        assertEquals(Collections.singletonList(passata), gestore.elencoSettimana(corrente, tutte));
        assertEquals(Collections.singletonList(esistente),
                gestore.elencoSettimana(corrente.successiva(), tutte));
    }

    /**
     * @brief UTC34.4 Test GestorePrenotazioni – Vista settimanale con filtro sul docente.
     *
     * @par Test items
     * class GestorePrenotazioni: elencoSettimana; class FiltroPrenotazioni: costruttore,
     * setDocente; class Settimana: costruttore, successiva
     * @par Input
     * settimana successiva, docente Bianchi.
     * @par Oracle
     * lista vuota.
     */
    @Test
    public void testElencoSettimanaConFiltro() {
        FiltroPrenotazioni filtro = new FiltroPrenotazioni();
        filtro.setDocente(bianchi);
        assertTrue(gestore.elencoSettimana(new Settimana(DatiDiProva.OGGI).successiva(), filtro)
                .isEmpty());
    }

    // -------------------------------------------------------- cercaAuleLibere

    /**
     * @brief UTC34.5 Test GestorePrenotazioni – Aule libere in un intervallo (UC9, FI3.1).
     *
     * @par Test items
     * class GestorePrenotazioni: cercaAuleLibere; class CriteriAule: costruttore
     * @par Input
     * 14/12 10:00-12:00, nessun criterio.
     * @par Oracle
     * [laboratorio, seminari].
     */
    @Test
    public void testCercaAuleLibere() throws DatiNonValidiException {
        assertEquals(Arrays.asList(laboratorio, seminari), gestore.cercaAuleLibere(
                DatiDiProva.futuro(5, "10:00", "12:00"), new CriteriAule()));
    }

    /**
     * @brief UTC34.6 Test GestorePrenotazioni – Aule libere con capienza minima (FI3.2).
     *
     * @par Test items
     * class GestorePrenotazioni: cercaAuleLibere; class CriteriAule: costruttore,
     * setCapienzaMinima
     * @par Input
     * 14/12 10:00-12:00, capienza minima 35.
     * @par Oracle
     * [laboratorio].
     */
    @Test
    public void testCercaAuleLibereConCriteri() throws DatiNonValidiException {
        CriteriAule criteri = new CriteriAule();
        criteri.setCapienzaMinima(35);
        assertEquals(Collections.singletonList(laboratorio),
                gestore.cercaAuleLibere(DatiDiProva.futuro(5, "10:00", "12:00"), criteri));
    }

    /**
     * @brief UTC34.7 Test GestorePrenotazioni – Intervallo contiguo a una prenotazione
     *        (FI3.14).
     *
     * @par Test items
     * class GestorePrenotazioni: cercaAuleLibere; class CriteriAule: costruttore
     * @par Input
     * 14/12 11:00-13:00.
     * @par Oracle
     * tutte e tre le aule, Aula Magna compresa.
     */
    @Test
    public void testCercaAuleLibereIntervalloContiguo() throws DatiNonValidiException {
        assertEquals(Arrays.asList(laboratorio, magna, seminari), gestore.cercaAuleLibere(
                DatiDiProva.futuro(5, "11:00", "13:00"), new CriteriAule()));
    }

    /**
     * @brief UTC34.8 Test GestorePrenotazioni – Data trascorsa (FI3.13).
     *
     * @par Test items
     * class GestorePrenotazioni: cercaAuleLibere; class CriteriAule: costruttore; class
     * DatiNonValidiException: getErrori
     * @par Input
     * ieri.
     * @par Oracle
     * DatiNonValidiException {data: «la data è già trascorsa»}.
     */
    @Test
    public void testCercaAuleLibereDataTrascorsa() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.cercaAuleLibere(DatiDiProva.passato(1, "10:00", "12:00"),
                        new CriteriAule()));
        assertEquals(Collections.singletonMap("data", DATA_TRASCORSA), e.getErrori());
    }

    /**
     * @brief UTC34.9 Test GestorePrenotazioni – Oggi, ora di inizio trascorsa (FI3.13).
     *
     * @par Test items
     * class GestorePrenotazioni: cercaAuleLibere; class CriteriAule: costruttore; class
     * DatiNonValidiException: getErrori
     * @par Input
     * oggi 08:59-10:00.
     * @par Oracle
     * DatiNonValidiException {oraInizio: «l'ora di inizio è già trascorsa»}.
     */
    @Test
    public void testCercaAuleLibereOraTrascorsa() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.cercaAuleLibere(DatiDiProva.oggi("08:59", "10:00"),
                        new CriteriAule()));
        assertEquals(Collections.singletonMap("oraInizio", ORA_TRASCORSA), e.getErrori());
    }

    /**
     * @brief UTC34.10 Test GestorePrenotazioni – Inizio uguale ad adesso (valore limite).
     *
     * @par Test items
     * class GestorePrenotazioni: cercaAuleLibere; class CriteriAule: costruttore
     * @par Input
     * oggi 09:00-10:00.
     * @par Oracle
     * ricerca accettata, tre aule libere.
     */
    @Test
    public void testCercaAuleLibereInizioAdesso() throws DatiNonValidiException {
        assertEquals(3, gestore.cercaAuleLibere(DatiDiProva.oggi("09:00", "10:00"),
                new CriteriAule()).size());
    }

    // ------------------------------------------------------------- inserisci

    /**
     * @brief UTC34.11 Test GestorePrenotazioni – Inserimento valido (UC10, FI3.3, FI6.1).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisci; class Archivio: prenotazioniDi; class Prenotazione:
     * getAula, inSerie; class Docente: getEmail; class Messaggio: getDestinatario, getOggetto;
     * class EsitoInvio: getRaggiunti, completo
     * @par Input
     * aula seminari, Verdi, seminario giovedì 10/12 14:00-16:00.
     * @par Oracle
     * prenotazione nell'archivio e nel deposito (una scrittura); una e-mail di conferma a
     * Verdi; esito completo.
     */
    @Test
    public void testInserisci() throws Exception {
        EsitoInvio esito = gestore.inserisci(seminari, verdi, TipoAttivita.SEMINARIO,
                "Sicurezza informatica", DatiDiProva.futuro(1, "14:00", "16:00")).invia();
        List<Prenotazione> diVerdi = archivio.prenotazioniDi(verdi);
        assertEquals(1, diVerdi.size());
        Prenotazione nuova = diVerdi.get(0);
        assertSame(seminari, nuova.getAula());
        assertFalse(nuova.inSerie());
        assertTrue(deposito.contiene(nuova));
        assertEquals(1, deposito.getInserimenti());
        Messaggio email = unicaEmail();
        assertEquals(verdi.getEmail(), email.getDestinatario());
        assertTrue(email.getOggetto().startsWith("Conferma prenotazione"));
        assertEquals(Collections.singletonList(verdi.getEmail()), esito.getRaggiunti());
        assertTrue(esito.completo());
    }

    /**
     * @brief UTC34.12 Test GestorePrenotazioni – Campi obbligatori mancanti (UC10 flusso 5a,
     *        FI3.12).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisci; class Archivio: getPrenotazioni; class
     * DatiNonValidiException: getErrori
     * @par Input
     * aula null, denominazione di soli spazi.
     * @par Oracle
     * DatiNonValidiException con i campi aula e denominazione; nulla salvato, nessuna e-mail.
     */
    @Test
    public void testInserisciCampiMancanti() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisci(null, verdi, TipoAttivita.LEZIONE, "   ",
                        DatiDiProva.futuro(1, "14:00", "16:00")));
        assertEquals(Arrays.asList("aula", "denominazione"), campi(e));
        assertEquals(2, archivio.getPrenotazioni().size());
        assertEquals(0, deposito.getInserimenti());
        assertTrue(posta.getRicevuti().isEmpty());
    }

    /**
     * @brief UTC34.13 Test GestorePrenotazioni – Più errori segnalati insieme.
     *
     * @par Test items
     * class GestorePrenotazioni: inserisci; class DatiNonValidiException: getErrori
     * @par Input
     * tipo null e data di ieri.
     * @par Oracle
     * DatiNonValidiException con i campi tipo e data.
     */
    @Test
    public void testInserisciErroriUniti() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisci(seminari, verdi, null, "Seminario",
                        DatiDiProva.passato(1, "14:00", "16:00")));
        assertEquals(Arrays.asList("tipo", "data"), campi(e));
        assertEquals(DATA_TRASCORSA, e.getErrori().get("data"));
    }

    /**
     * @brief UTC34.14 Test GestorePrenotazioni – Ora di inizio già trascorsa oggi (FI3.13).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisci; class DatiNonValidiException: getErrori
     * @par Input
     * oggi 08:00-10:00.
     * @par Oracle
     * DatiNonValidiException {oraInizio}; nulla salvato.
     */
    @Test
    public void testInserisciOraTrascorsa() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisci(seminari, verdi, TipoAttivita.LEZIONE, "Fisica",
                        DatiDiProva.oggi("08:00", "10:00")));
        assertEquals(Collections.singletonMap("oraInizio", ORA_TRASCORSA), e.getErrori());
        assertEquals(0, deposito.getInserimenti());
    }

    /**
     * @brief UTC34.15 Test GestorePrenotazioni – Inizio uguale ad adesso (valore limite).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisci; class Archivio: prenotazioniDi
     * @par Input
     * oggi 09:00-10:00.
     * @par Oracle
     * prenotazione inserita.
     */
    @Test
    public void testInserisciInizioAdesso() throws Exception {
        gestore.inserisci(seminari, verdi, TipoAttivita.LEZIONE, "Fisica",
                DatiDiProva.oggi("09:00", "10:00")).invia();
        assertEquals(1, archivio.prenotazioniDi(seminari).size());
    }

    /**
     * @brief UTC34.16 Test GestorePrenotazioni – Conflitto sull'aula (UC10 flusso 6a, FI3.4).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisci; class ConflittoException: getConflitti; class
     * Archivio: getPrenotazioni
     * @par Input
     * Aula Magna, Verdi, 14/12 10:00-12:00.
     * @par Oracle
     * ConflittoException con [esistente]; nulla salvato, nessuna e-mail.
     */
    @Test
    public void testInserisciConflittoAula() {
        ConflittoException e = assertThrows(ConflittoException.class,
                () -> gestore.inserisci(magna, verdi, TipoAttivita.LEZIONE, "Fisica",
                        DatiDiProva.futuro(5, "10:00", "12:00")));
        assertEquals(Collections.singletonList(esistente), e.getConflitti());
        assertEquals(2, archivio.getPrenotazioni().size());
        assertEquals(0, deposito.getInserimenti());
        assertTrue(posta.getRicevuti().isEmpty());
    }

    /**
     * @brief UTC34.17 Test GestorePrenotazioni – Conflitto sul docente in un'altra aula
     *        (FI3.5).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisci; class ConflittoException: getConflitti
     * @par Input
     * laboratorio, Rossi, 14/12 10:00-12:00.
     * @par Oracle
     * ConflittoException con [esistente].
     */
    @Test
    public void testInserisciConflittoDocente() {
        ConflittoException e = assertThrows(ConflittoException.class,
                () -> gestore.inserisci(laboratorio, rossi, TipoAttivita.LEZIONE, "Fisica",
                        DatiDiProva.futuro(5, "10:00", "12:00")));
        assertEquals(Collections.singletonList(esistente), e.getConflitti());
    }

    /**
     * @brief UTC34.18 Test GestorePrenotazioni – Prenotazione contigua (valore limite, FI3.14).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisci; class Archivio: prenotazioniDi
     * @par Input
     * Aula Magna, Verdi, 14/12 11:00-13:00.
     * @par Oracle
     * inserita, nessun conflitto.
     */
    @Test
    public void testInserisciContigua() throws Exception {
        gestore.inserisci(magna, verdi, TipoAttivita.LEZIONE, "Fisica",
                DatiDiProva.futuro(5, "11:00", "13:00")).invia();
        assertEquals(2, archivio.prenotazioniDi(magna).size());
    }

    /**
     * @brief UTC34.19 Test GestorePrenotazioni – Salvataggio non riuscito (FI5.6).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisci; class Archivio: getPrenotazioni
     * @par Input
     * deposito guasto.
     * @par Oracle
     * PersistenzaException; archivio invariato, nessuna e-mail.
     */
    @Test
    public void testInserisciDepositoNonRiuscito() {
        deposito.falliscaAlProssimo();
        assertThrows(PersistenzaException.class,
                () -> gestore.inserisci(seminari, verdi, TipoAttivita.LEZIONE, "Fisica",
                        DatiDiProva.futuro(1, "14:00", "16:00")));
        assertEquals(2, archivio.getPrenotazioni().size());
        assertEquals(2, deposito.numeroSalvate());
        assertTrue(posta.getRicevuti().isEmpty());
    }

    /**
     * @brief UTC34.20 Test GestorePrenotazioni – E-mail di conferma non inviata (FI6.13).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisci; class Docente: getEmail; class Archivio:
     * getPrenotazioni; class EsitoInvio: getNonRaggiunti, completo
     * @par Input
     * posta che fallisce per Verdi.
     * @par Oracle
     * prenotazione comunque salvata; Verdi tra i non raggiunti.
     */
    @Test
    public void testInserisciInvioNonRiuscito() throws Exception {
        posta.fallisciPer(verdi.getEmail());
        EsitoInvio esito = gestore.inserisci(seminari, verdi, TipoAttivita.LEZIONE, "Fisica",
                DatiDiProva.futuro(1, "14:00", "16:00")).invia();
        assertEquals(3, archivio.getPrenotazioni().size());
        assertEquals(3, deposito.numeroSalvate());
        assertEquals(Collections.singletonList(verdi.getEmail()), esito.getNonRaggiunti());
        assertFalse(esito.completo());
    }

    // --------------------------------------------------------- inserisciSerie

    /**
     * @brief UTC34.21 Test GestorePrenotazioni – Prenotazione ricorrente (UC17, FI3.8).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisciSerie; class Archivio: prenotazioniDi; class
     * Prenotazione: getSerie, getIntervallo; class Serie: getDataTermine; class Intervallo:
     * getData; class Messaggio: getOggetto; class EsitoInvio: completo
     * @par Input
     * laboratorio, Verdi, martedì 15/12 11:00-13:00, termine 29/12.
     * @par Oracle
     * tre occorrenze (15, 22, 29/12) della stessa serie, salvate con una sola scrittura; una
     * sola e-mail di conferma.
     */
    @Test
    public void testInserisciSerie() throws Exception {
        LocalDate termine = DatiDiProva.OGGI.plusDays(20);
        EsitoInvio esito = gestore.inserisciSerie(laboratorio, verdi, TipoAttivita.LEZIONE,
                "Fisica", DatiDiProva.futuro(6, "11:00", "13:00"), termine).invia();
        List<Prenotazione> occorrenze = archivio.prenotazioniDi(verdi);
        assertEquals(3, occorrenze.size());
        Serie serie = occorrenze.get(0).getSerie().get();
        assertEquals(termine, serie.getDataTermine());
        for (int i = 0; i < occorrenze.size(); i++) {
            Prenotazione p = occorrenze.get(i);
            assertEquals(DatiDiProva.OGGI.plusDays(6 + 7 * i), p.getIntervallo().getData());
            assertEquals(serie, p.getSerie().get());
            assertTrue(deposito.contiene(p));
        }
        assertEquals(1, deposito.getInserimenti());
        Messaggio email = unicaEmail();
        assertTrue(email.getOggetto().startsWith("Conferma prenotazione ricorrente"));
        assertTrue(esito.completo());
    }

    /**
     * @brief UTC34.22 Test GestorePrenotazioni – Termine uguale alla data (valore limite).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisciSerie; class Archivio: prenotazioniDi; class
     * Prenotazione: inSerie
     * @par Input
     * termine 15/12.
     * @par Oracle
     * una sola occorrenza, che fa parte di una serie.
     */
    @Test
    public void testInserisciSerieTermineUgualeAllaData() throws Exception {
        gestore.inserisciSerie(laboratorio, verdi, TipoAttivita.LEZIONE, "Fisica",
                DatiDiProva.futuro(6, "11:00", "13:00"), DatiDiProva.OGGI.plusDays(6)).invia();
        List<Prenotazione> occorrenze = archivio.prenotazioniDi(verdi);
        assertEquals(1, occorrenze.size());
        assertTrue(occorrenze.get(0).inSerie());
    }

    /**
     * @brief UTC34.23 Test GestorePrenotazioni – Termine precedente alla data (valore limite,
     *        FI3.8).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisciSerie; class DatiNonValidiException: getErrori
     * @par Input
     * data 15/12, termine 14/12.
     * @par Oracle
     * DatiNonValidiException {dataTermine: «deve essere uguale o successiva alla data della
     * prenotazione»}; nulla salvato.
     */
    @Test
    public void testInserisciSerieTerminePrecedente() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisciSerie(laboratorio, verdi, TipoAttivita.LEZIONE, "Fisica",
                        DatiDiProva.futuro(6, "11:00", "13:00"), DatiDiProva.OGGI.plusDays(5)));
        assertEquals(Collections.singletonMap("dataTermine",
                "deve essere uguale o successiva alla data della prenotazione"), e.getErrori());
        assertEquals(0, deposito.getInserimenti());
    }

    /**
     * @brief UTC34.24 Test GestorePrenotazioni – Termine mancante.
     *
     * @par Test items
     * class GestorePrenotazioni: inserisciSerie; class DatiNonValidiException: getErrori
     * @par Input
     * termine null.
     * @par Oracle
     * DatiNonValidiException {dataTermine: «campo obbligatorio»}.
     */
    @Test
    public void testInserisciSerieTermineMancante() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisciSerie(laboratorio, verdi, TipoAttivita.LEZIONE, "Fisica",
                        DatiDiProva.futuro(6, "11:00", "13:00"), null));
        assertEquals(Collections.singletonMap("dataTermine", "campo obbligatorio"), e.getErrori());
    }

    /**
     * @brief UTC34.25 Test GestorePrenotazioni – Errori della prima occorrenza e del termine
     *        uniti.
     *
     * @par Test items
     * class GestorePrenotazioni: inserisciSerie; class DatiNonValidiException: getErrori
     * @par Input
     * denominazione vuota e termine precedente.
     * @par Oracle
     * campi [denominazione, dataTermine].
     */
    @Test
    public void testInserisciSerieErroriUniti() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisciSerie(laboratorio, verdi, TipoAttivita.LEZIONE, "",
                        DatiDiProva.futuro(6, "11:00", "13:00"), DatiDiProva.OGGI.plusDays(1)));
        assertEquals(Arrays.asList("denominazione", "dataTermine"), campi(e));
    }

    /**
     * @brief UTC34.26 Test GestorePrenotazioni – Prima occorrenza nel passato (FI3.13).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisciSerie; class DatiNonValidiException: getErrori
     * @par Input
     * data 07/12.
     * @par Oracle
     * DatiNonValidiException {data}.
     */
    @Test
    public void testInserisciSeriePrimaOccorrenzaPassata() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisciSerie(seminari, verdi, TipoAttivita.LEZIONE, "Fisica",
                        DatiDiProva.passato(2, "11:00", "13:00"), DatiDiProva.OGGI.plusDays(20)));
        assertEquals(Collections.singletonMap("data", DATA_TRASCORSA), e.getErrori());
    }

    /**
     * @brief UTC34.27 Test GestorePrenotazioni – Una sola occorrenza in conflitto (UC17 flusso
     *        5a, FI3.9).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisciSerie; class ConflittoException: getConflitti; class
     * Archivio: prenotazioniDi
     * @par Input
     * Aula Magna, Verdi, lunedì 14/12 10:00-12:00, termine 28/12.
     * @par Oracle
     * ConflittoException con [esistente]; nessuna occorrenza salvata.
     */
    @Test
    public void testInserisciSerieUnConflitto() {
        ConflittoException e = assertThrows(ConflittoException.class,
                () -> gestore.inserisciSerie(magna, verdi, TipoAttivita.LEZIONE, "Fisica",
                        DatiDiProva.futuro(5, "10:00", "12:00"), DatiDiProva.OGGI.plusDays(19)));
        assertEquals(Collections.singletonList(esistente), e.getConflitti());
        assertTrue(archivio.prenotazioniDi(verdi).isEmpty());
        assertEquals(0, deposito.getInserimenti());
        assertTrue(posta.getRicevuti().isEmpty());
    }

    /**
     * @brief UTC34.28 Test GestorePrenotazioni – Più occorrenze in conflitto, elenco ordinato.
     *
     * @par Test items
     * class GestorePrenotazioni: inserisciSerie; class ConflittoException: getConflitti; class
     * Archivio: getPrenotazioni, aggiungiPrenotazioni
     * @par Input
     * Bianchi in Aula Magna il 28/12 e il 21/12 (aggiunte in quest'ordine); serie di Rossi in
     * Aula Magna dal 14/12 al 28/12, 10:00-12:00.
     * @par Oracle
     * [esistente, 21/12, 28/12], ordinate e senza ripetizioni, anche se esistente è in
     * conflitto sia per aula sia per docente.
     */
    @Test
    public void testInserisciSeriePiuConflitti() {
        Prenotazione ventotto = DatiDiProva.prenotazione(magna, bianchi,
                DatiDiProva.futuro(19, "09:00", "11:00"));
        Prenotazione ventuno = DatiDiProva.prenotazione(magna, bianchi,
                DatiDiProva.futuro(12, "09:00", "11:00"));
        aggiungi(Arrays.asList(ventotto, ventuno));
        ConflittoException e = assertThrows(ConflittoException.class,
                () -> gestore.inserisciSerie(magna, rossi, TipoAttivita.LEZIONE, "Fisica",
                        DatiDiProva.futuro(5, "10:00", "12:00"), DatiDiProva.OGGI.plusDays(19)));
        assertEquals(Arrays.asList(esistente, ventuno, ventotto), e.getConflitti());
        assertEquals(4, archivio.getPrenotazioni().size());
    }

    /**
     * @brief UTC34.29 Test GestorePrenotazioni – Salvataggio della serie non riuscito (FI5.6).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisciSerie; class Archivio: prenotazioniDi
     * @par Input
     * deposito guasto.
     * @par Oracle
     * PersistenzaException; nessuna occorrenza nell'archivio, nessuna e-mail.
     */
    @Test
    public void testInserisciSerieDepositoNonRiuscito() {
        deposito.falliscaAlProssimo();
        assertThrows(PersistenzaException.class,
                () -> gestore.inserisciSerie(laboratorio, verdi, TipoAttivita.LEZIONE, "Fisica",
                        DatiDiProva.futuro(6, "11:00", "13:00"), DatiDiProva.OGGI.plusDays(20)));
        assertTrue(archivio.prenotazioniDi(verdi).isEmpty());
        assertEquals(2, deposito.numeroSalvate());
        assertTrue(posta.getRicevuti().isEmpty());
    }

    // ----------------------------------------------------------- modificabile

    /**
     * @brief UTC34.30 Test GestorePrenotazioni – Modificabilità rispetto all'istante attuale
     *        (FI4.6).
     *
     * @par Test items
     * class GestorePrenotazioni: modificabile
     * @par Input
     * futura, passata, inizio oggi alle 09:00, inizio oggi alle 08:59.
     * @par Oracle
     * true, false, true (valore limite), false.
     */
    @Test
    public void testModificabile() {
        Prenotazione adesso = DatiDiProva.prenotazione(seminari, verdi,
                DatiDiProva.oggi("09:00", "10:00"));
        Prenotazione appenaIniziata = DatiDiProva.prenotazione(seminari, verdi,
                DatiDiProva.oggi("08:59", "10:00"));
        assertTrue(gestore.modificabile(esistente));
        assertFalse(gestore.modificabile(passata));
        assertTrue(gestore.modificabile(adesso));
        assertFalse(gestore.modificabile(appenaIniziata));
    }

    // -------------------------------------------------------------- modifica

    /**
     * @brief UTC34.31 Test GestorePrenotazioni – Modifica valida, sovrapposta alla vecchia
     *        fascia (UC11).
     *
     * @par Test items
     * class GestorePrenotazioni: modifica; class Archivio: getPrenotazioni; class Prenotazione:
     * getIntervallo, getDenominazione, getId; class Docente: getEmail; class Messaggio:
     * getDestinatario, getOggetto; class EsitoInvio: completo
     * @par Input
     * esistente spostata alle 10:00-12:00 con nuova denominazione.
     * @par Oracle
     * stesso oggetto aggiornato, nessun conflitto con se stessa; deposito aggiornato; una
     * e-mail a Rossi.
     */
    @Test
    public void testModifica() throws Exception {
        Intervallo nuovo = DatiDiProva.futuro(5, "10:00", "12:00");
        EsitoInvio esito = gestore.modifica(esistente, magna, rossi, TipoAttivita.LEZIONE,
                "Ingegneria del Software 2", nuovo).invia();
        assertSame(esistente, archivio.getPrenotazioni().get(1));
        assertEquals(nuovo, esistente.getIntervallo());
        assertEquals("Ingegneria del Software 2", esistente.getDenominazione());
        assertEquals(nuovo, deposito.trova(esistente.getId()).get().getIntervallo());
        assertEquals(1, deposito.getAggiornamenti());
        Messaggio email = unicaEmail();
        assertEquals(rossi.getEmail(), email.getDestinatario());
        assertTrue(email.getOggetto().startsWith("Prenotazione modificata"));
        assertTrue(esito.completo());
    }

    /**
     * @brief UTC34.32 Test GestorePrenotazioni – Prenotazione trascorsa (UC11 flusso 1a,
     *        FI4.6).
     *
     * @par Test items
     * class GestorePrenotazioni: modifica; class ConflittoException: getMessage; class
     * Prenotazione: getIntervallo; class Intervallo: getData
     * @par Input
     * passata.
     * @par Oracle
     * OperazioneNonConsentitaException con il messaggio previsto; nulla cambiato, nessuna
     * e-mail.
     */
    @Test
    public void testModificaPrenotazioneTrascorsa() {
        OperazioneNonConsentitaException e = assertThrows(OperazioneNonConsentitaException.class,
                () -> gestore.modifica(passata, laboratorio, bianchi, TipoAttivita.ESAME,
                        "Analisi Matematica I", DatiDiProva.futuro(1, "09:00", "11:00")));
        assertEquals(GIA_INIZIATA, e.getMessage());
        assertEquals(DatiDiProva.OGGI.minusDays(2), passata.getIntervallo().getData());
        assertEquals(0, deposito.getAggiornamenti());
        assertTrue(posta.getRicevuti().isEmpty());
    }

    /**
     * @brief UTC34.33 Test GestorePrenotazioni – Prenotazione in corso (valore limite).
     *
     * @par Test items
     * class GestorePrenotazioni: modifica; class Archivio: aggiungiPrenotazioni
     * @par Input
     * prenotazione di oggi 08:00-10:00.
     * @par Oracle
     * OperazioneNonConsentitaException.
     */
    @Test
    public void testModificaPrenotazioneInCorso() {
        Prenotazione inCorso = DatiDiProva.prenotazione(seminari, verdi,
                DatiDiProva.oggi("08:00", "10:00"));
        aggiungi(Collections.singletonList(inCorso));
        assertThrows(OperazioneNonConsentitaException.class,
                () -> gestore.modifica(inCorso, seminari, verdi, TipoAttivita.LEZIONE, "Fisica",
                        DatiDiProva.futuro(1, "08:00", "10:00")));
    }

    /**
     * @brief UTC34.34 Test GestorePrenotazioni – Prenotazione che inizia adesso (valore
     *        limite).
     *
     * @par Test items
     * class GestorePrenotazioni: modifica; class Prenotazione: getIntervallo; class Archivio:
     * aggiungiPrenotazioni
     * @par Input
     * prenotazione di oggi 09:00-10:00 prolungata fino alle 11:00.
     * @par Oracle
     * modifica accettata.
     */
    @Test
    public void testModificaPrenotazioneCheIniziaAdesso() throws Exception {
        Prenotazione adesso = DatiDiProva.prenotazione(seminari, verdi,
                DatiDiProva.oggi("09:00", "10:00"));
        aggiungi(Collections.singletonList(adesso));
        gestore.modifica(adesso, seminari, verdi, TipoAttivita.LEZIONE, "Fisica",
                DatiDiProva.oggi("09:00", "11:00")).invia();
        assertEquals(DatiDiProva.oggi("09:00", "11:00"), adesso.getIntervallo());
    }

    /**
     * @brief UTC34.35 Test GestorePrenotazioni – Dati non validi (UC11; FI3.12).
     *
     * @par Test items
     * class GestorePrenotazioni: modifica; class Prenotazione: getDocente; class
     * DatiNonValidiException: getErrori
     * @par Input
     * denominazione vuota e docente null.
     * @par Oracle
     * DatiNonValidiException con i campi docente e denominazione; prenotazione invariata,
     * nessuna scrittura.
     */
    @Test
    public void testModificaDatiNonValidi() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.modifica(esistente, magna, null, TipoAttivita.LEZIONE, "",
                        DatiDiProva.futuro(5, "09:00", "11:00")));
        assertEquals(Arrays.asList("docente", "denominazione"), campi(e));
        assertSame(rossi, esistente.getDocente());
        assertEquals(0, deposito.getAggiornamenti());
    }

    /**
     * @brief UTC34.36 Test GestorePrenotazioni – Nuova data già trascorsa (FI3.13).
     *
     * @par Test items
     * class GestorePrenotazioni: modifica; class DatiNonValidiException: getErrori
     * @par Input
     * esistente spostata a ieri.
     * @par Oracle
     * DatiNonValidiException {data}.
     */
    @Test
    public void testModificaDataTrascorsa() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.modifica(esistente, magna, rossi, TipoAttivita.LEZIONE,
                        DatiDiProva.DENOMINAZIONE, DatiDiProva.passato(1, "09:00", "11:00")));
        assertEquals(Collections.singletonMap("data", DATA_TRASCORSA), e.getErrori());
    }

    /**
     * @brief UTC34.37 Test GestorePrenotazioni – Conflitto con un'altra prenotazione (UC11
     *        flusso 4a, FI4.8).
     *
     * @par Test items
     * class GestorePrenotazioni: modifica; class ConflittoException: getConflitti; class
     * Prenotazione: getAula; class Archivio: aggiungiPrenotazioni
     * @par Input
     * Bianchi nel laboratorio il 14/12 09:00-11:00; esistente spostata nel laboratorio.
     * @par Oracle
     * ConflittoException con la prenotazione di Bianchi; esistente ancora in Aula Magna.
     */
    @Test
    public void testModificaConflitto() {
        Prenotazione altra = DatiDiProva.prenotazione(laboratorio, bianchi,
                DatiDiProva.futuro(5, "09:00", "11:00"));
        aggiungi(Collections.singletonList(altra));
        ConflittoException e = assertThrows(ConflittoException.class,
                () -> gestore.modifica(esistente, laboratorio, rossi, TipoAttivita.LEZIONE,
                        DatiDiProva.DENOMINAZIONE, DatiDiProva.futuro(5, "09:00", "11:00")));
        assertEquals(Collections.singletonList(altra), e.getConflitti());
        assertSame(magna, esistente.getAula());
        assertEquals(0, deposito.getAggiornamenti());
        assertTrue(posta.getRicevuti().isEmpty());
    }

    /**
     * @brief UTC34.38 Test GestorePrenotazioni – Cambio di docente (FI6.3).
     *
     * @par Test items
     * class GestorePrenotazioni: modifica; class Prenotazione: getDocente; class Docente:
     * getEmail; class Messaggio: getOggetto; class EsitoInvio: getRaggiunti
     * @par Input
     * esistente assegnata a Bianchi.
     * @par Oracle
     * due e-mail, prima a Bianchi (modifica) poi a Rossi (non più assegnata); entrambi
     * raggiunti.
     */
    @Test
    public void testModificaCambioDocente() throws Exception {
        EsitoInvio esito = gestore.modifica(esistente, magna, bianchi, TipoAttivita.LEZIONE,
                DatiDiProva.DENOMINAZIONE, DatiDiProva.futuro(5, "09:00", "11:00")).invia();
        assertSame(bianchi, esistente.getDocente());
        assertEquals(Arrays.asList(bianchi.getEmail(), rossi.getEmail()), posta.getDestinatari());
        assertTrue(posta.getInviati().get(0).getOggetto().startsWith("Prenotazione modificata"));
        assertTrue(posta.getInviati().get(1).getOggetto()
                .startsWith("Prenotazione non più assegnata"));
        assertEquals(Arrays.asList(bianchi.getEmail(), rossi.getEmail()), esito.getRaggiunti());
    }

    /**
     * @brief UTC34.39 Test GestorePrenotazioni – Cambio di docente con un'e-mail non inviata
     *        (FI6.13).
     *
     * @par Test items
     * class GestorePrenotazioni: modifica; class Docente: getEmail; class Prenotazione:
     * getDocente, getId; class EsitoInvio: getRaggiunti, getNonRaggiunti
     * @par Input
     * posta che fallisce per Rossi.
     * @par Oracle
     * modifica salvata; Rossi tra i non raggiunti, Bianchi tra i raggiunti.
     */
    @Test
    public void testModificaCambioDocenteInvioNonRiuscito() throws Exception {
        posta.fallisciPer(rossi.getEmail());
        EsitoInvio esito = gestore.modifica(esistente, magna, bianchi, TipoAttivita.LEZIONE,
                DatiDiProva.DENOMINAZIONE, DatiDiProva.futuro(5, "09:00", "11:00")).invia();
        assertSame(bianchi, esistente.getDocente());
        assertEquals(bianchi, deposito.trova(esistente.getId()).get().getDocente());
        assertEquals(Collections.singletonList(bianchi.getEmail()), esito.getRaggiunti());
        assertEquals(Collections.singletonList(rossi.getEmail()), esito.getNonRaggiunti());
    }

    /**
     * @brief UTC34.40 Test GestorePrenotazioni – Modifica di una sola occorrenza di una serie
     *        (FI4.9).
     *
     * @par Test items
     * class GestorePrenotazioni: modifica; class Prenotazione: getSerie, getIntervallo; class
     * Intervallo: getData; class Messaggio: getCorpo
     * @par Input
     * occorrenza del 22/12 spostata a mercoledì 23/12.
     * @par Oracle
     * resta nella stessa serie; le altre occorrenze sono invariate; l'e-mail precisa che la
     * modifica riguarda solo quella data.
     */
    @Test
    public void testModificaOccorrenzaSerie() throws Exception {
        List<Prenotazione> occorrenze = serieVerdi();
        Prenotazione seconda = occorrenze.get(1);
        Serie serie = seconda.getSerie().get();
        gestore.modifica(seconda, laboratorio, verdi, TipoAttivita.LEZIONE,
                DatiDiProva.DENOMINAZIONE, DatiDiProva.futuro(14, "11:00", "13:00")).invia();
        assertEquals(serie, seconda.getSerie().get());
        assertEquals(DatiDiProva.OGGI.plusDays(14), seconda.getIntervallo().getData());
        assertEquals(DatiDiProva.OGGI.plusDays(6), occorrenze.get(0).getIntervallo().getData());
        assertEquals(DatiDiProva.OGGI.plusDays(20), occorrenze.get(2).getIntervallo().getData());
        assertTrue(unicaEmail().getCorpo().contains("La modifica riguarda solo questa data"));
    }

    /**
     * @brief UTC34.41 Test GestorePrenotazioni – Salvataggio della modifica non riuscito
     *        (FI5.6).
     *
     * @par Test items
     * class GestorePrenotazioni: modifica; class Prenotazione: getDocente, getIntervallo, getId
     * @par Input
     * deposito guasto.
     * @par Oracle
     * PersistenzaException; prenotazione in memoria e salvata invariate; nessuna e-mail.
     */
    @Test
    public void testModificaDepositoNonRiuscito() {
        deposito.falliscaAlProssimo();
        assertThrows(PersistenzaException.class,
                () -> gestore.modifica(esistente, magna, bianchi, TipoAttivita.LEZIONE,
                        DatiDiProva.DENOMINAZIONE, DatiDiProva.futuro(5, "10:00", "12:00")));
        assertSame(rossi, esistente.getDocente());
        assertEquals(DatiDiProva.futuro(5, "09:00", "11:00"), esistente.getIntervallo());
        assertEquals(rossi, deposito.trova(esistente.getId()).get().getDocente());
        assertTrue(posta.getRicevuti().isEmpty());
    }

    // ---------------------------------------------------------------- elimina

    /**
     * @brief UTC34.42 Test GestorePrenotazioni – Cancellazione di una prenotazione futura
     *        (UC12, FI6.4).
     *
     * @par Test items
     * class GestorePrenotazioni: elimina; class Archivio: getPrenotazioni; class Docente:
     * getEmail; class Messaggio: getDestinatario, getOggetto; class EsitoInvio: completo
     * @par Input
     * esistente.
     * @par Oracle
     * tolta da archivio e deposito; una e-mail a Rossi.
     */
    @Test
    public void testElimina() throws PersistenzaException {
        EsitoInvio esito = gestore.elimina(esistente).invia();
        assertEquals(Collections.singletonList(passata), archivio.getPrenotazioni());
        assertFalse(deposito.contiene(esistente));
        Messaggio email = unicaEmail();
        assertEquals(rossi.getEmail(), email.getDestinatario());
        assertTrue(email.getOggetto().startsWith("Prenotazione cancellata"));
        assertTrue(esito.completo());
    }

    /**
     * @brief UTC34.43 Test GestorePrenotazioni – Cancellazione di una prenotazione trascorsa
     *        (FI4.7).
     *
     * @par Test items
     * class GestorePrenotazioni: elimina; class Archivio: getPrenotazioni; class EsitoInvio:
     * getRaggiunti, completo
     * @par Input
     * passata.
     * @par Oracle
     * tolta; nessuna e-mail; esito vuoto e completo.
     */
    @Test
    public void testEliminaPassata() throws PersistenzaException {
        EsitoInvio esito = gestore.elimina(passata).invia();
        assertEquals(Collections.singletonList(esistente), archivio.getPrenotazioni());
        assertFalse(deposito.contiene(passata));
        assertTrue(posta.getRicevuti().isEmpty());
        assertTrue(esito.getRaggiunti().isEmpty());
        assertTrue(esito.completo());
    }

    /**
     * @brief UTC34.44 Test GestorePrenotazioni – Cancellazione di una sola occorrenza (UC13,
     *        FI4.10).
     *
     * @par Test items
     * class GestorePrenotazioni: elimina; class Archivio: prenotazioniDi
     * @par Input
     * occorrenza del 22/12.
     * @par Oracle
     * restano le occorrenze del 15 e del 29/12.
     */
    @Test
    public void testEliminaOccorrenza() throws PersistenzaException {
        List<Prenotazione> occorrenze = serieVerdi();
        gestore.elimina(occorrenze.get(1)).invia();
        assertEquals(Arrays.asList(occorrenze.get(0), occorrenze.get(2)),
                archivio.prenotazioniDi(verdi));
        assertEquals(1, posta.getInviati().size());
    }

    /**
     * @brief UTC34.45 Test GestorePrenotazioni – Cancellazione non riuscita nel deposito
     *        (FI5.6).
     *
     * @par Test items
     * class GestorePrenotazioni: elimina; class Archivio: getPrenotazioni
     * @par Input
     * deposito guasto.
     * @par Oracle
     * PersistenzaException; prenotazione ancora presente, nessuna e-mail.
     */
    @Test
    public void testEliminaDepositoNonRiuscito() {
        deposito.falliscaAlProssimo();
        assertThrows(PersistenzaException.class, () -> gestore.elimina(esistente));
        assertEquals(2, archivio.getPrenotazioni().size());
        assertTrue(deposito.contiene(esistente));
        assertTrue(posta.getRicevuti().isEmpty());
    }

    /**
     * @brief UTC34.46 Test GestorePrenotazioni – E-mail di cancellazione non inviata (FI6.13).
     *
     * @par Test items
     * class GestorePrenotazioni: elimina; class Docente: getEmail; class EsitoInvio:
     * getNonRaggiunti
     * @par Input
     * posta che fallisce per Rossi.
     * @par Oracle
     * prenotazione comunque tolta; Rossi tra i non raggiunti.
     */
    @Test
    public void testEliminaInvioNonRiuscito() throws PersistenzaException {
        posta.fallisciPer(rossi.getEmail());
        EsitoInvio esito = gestore.elimina(esistente).invia();
        assertFalse(deposito.contiene(esistente));
        assertEquals(Collections.singletonList(rossi.getEmail()), esito.getNonRaggiunti());
    }

    // --------------------------------------------------- eliminaConSuccessive

    /**
     * @brief UTC34.47 Test GestorePrenotazioni – Cancellazione di un'occorrenza e delle
     *        successive (UC13, FI4.11).
     *
     * @par Test items
     * class GestorePrenotazioni: eliminaConSuccessive; class Archivio: prenotazioniDi; class
     * Docente: getEmail; class Messaggio: getDestinatario, getCorpo
     * @par Input
     * occorrenza del 22/12.
     * @par Oracle
     * tolte 22 e 29/12, resta il 15/12; una sola e-mail a Verdi con le due date cancellate.
     */
    @Test
    public void testEliminaConSuccessive() throws PersistenzaException {
        List<Prenotazione> occorrenze = serieVerdi();
        gestore.eliminaConSuccessive(occorrenze.get(1)).invia();
        assertEquals(Collections.singletonList(occorrenze.get(0)), archivio.prenotazioniDi(verdi));
        assertFalse(deposito.contiene(occorrenze.get(1)));
        assertFalse(deposito.contiene(occorrenze.get(2)));
        assertEquals(1, deposito.getEliminazioni());
        Messaggio email = unicaEmail();
        assertEquals(verdi.getEmail(), email.getDestinatario());
        assertTrue(email.getCorpo().contains("22/12/2026"));
        assertTrue(email.getCorpo().contains("29/12/2026"));
        assertFalse(email.getCorpo().contains("15/12/2026"));
    }

    /**
     * @brief UTC34.48 Test GestorePrenotazioni – Dalla prima occorrenza: tutta la serie.
     *
     * @par Test items
     * class GestorePrenotazioni: eliminaConSuccessive; class Archivio: prenotazioniDi
     * @par Input
     * occorrenza del 15/12.
     * @par Oracle
     * nessuna prenotazione di Verdi rimasta.
     */
    @Test
    public void testEliminaConSuccessiveDallaPrima() throws PersistenzaException {
        List<Prenotazione> occorrenze = serieVerdi();
        gestore.eliminaConSuccessive(occorrenze.get(0)).invia();
        assertTrue(archivio.prenotazioniDi(verdi).isEmpty());
        assertEquals(2, deposito.numeroSalvate());
    }

    /**
     * @brief UTC34.49 Test GestorePrenotazioni – Occorrenza successiva modificata (FI4.9,
     *        FI4.11).
     *
     * @par Test items
     * class GestorePrenotazioni: eliminaConSuccessive; class Archivio: getPrenotazioni,
     * aggiungiPrenotazioni; class Docente: getEmail; class EsitoInvio: getRaggiunti
     * @par Input
     * serie del laboratorio in cui l'occorrenza del 29/12 è stata assegnata a Bianchi alle
     * 14:00-16:00; cancellazione dal 22/12.
     * @par Oracle
     * tolte entrambe; due e-mail, prima a Bianchi poi a Verdi.
     */
    @Test
    public void testEliminaConSuccessiveOccorrenzaModificata() throws PersistenzaException {
        Serie serie = DatiDiProva.serie(DatiDiProva.OGGI.plusDays(20));
        Prenotazione prima = DatiDiProva.prenotazione(laboratorio, verdi, TipoAttivita.LEZIONE,
                "Fisica", DatiDiProva.futuro(6, "11:00", "13:00"), serie);
        Prenotazione seconda = DatiDiProva.prenotazione(laboratorio, verdi, TipoAttivita.LEZIONE,
                "Fisica", DatiDiProva.futuro(13, "11:00", "13:00"), serie);
        Prenotazione terza = DatiDiProva.prenotazione(laboratorio, bianchi, TipoAttivita.LEZIONE,
                "Fisica", DatiDiProva.futuro(20, "14:00", "16:00"), serie);
        aggiungi(Arrays.asList(prima, seconda, terza));
        EsitoInvio esito = gestore.eliminaConSuccessive(seconda).invia();
        assertEquals(Arrays.asList(passata, esistente, prima), archivio.getPrenotazioni());
        assertEquals(Arrays.asList(bianchi.getEmail(), verdi.getEmail()), posta.getDestinatari());
        assertEquals(Arrays.asList(bianchi.getEmail(), verdi.getEmail()), esito.getRaggiunti());
    }

    /**
     * @brief UTC34.50 Test GestorePrenotazioni – Prenotazione non ricorrente: come elimina().
     *
     * @par Test items
     * class GestorePrenotazioni: eliminaConSuccessive; class Archivio: getPrenotazioni; class
     * Docente: getEmail; class Messaggio: getDestinatario
     * @par Input
     * esistente.
     * @par Oracle
     * tolta solo lei; una e-mail a Rossi.
     */
    @Test
    public void testEliminaConSuccessiveNonInSerie() throws PersistenzaException {
        gestore.eliminaConSuccessive(esistente).invia();
        assertEquals(Collections.singletonList(passata), archivio.getPrenotazioni());
        assertEquals(rossi.getEmail(), unicaEmail().getDestinatario());
    }

    /**
     * @brief UTC34.51 Test GestorePrenotazioni – Serie con occorrenze già trascorse.
     *
     * @par Test items
     * class GestorePrenotazioni: eliminaConSuccessive; class Archivio: prenotazioniDi,
     * aggiungiPrenotazioni; class Messaggio: getCorpo
     * @par Input
     * serie di Verdi nel laboratorio, lunedì dal 07/12 al 21/12 11:00-13:00; cancellazione
     * dalla prima occorrenza (trascorsa).
     * @par Oracle
     * tolte tutte e tre; l'e-mail riporta solo il 14 e il 21/12.
     */
    @Test
    public void testEliminaConSuccessiveConOccorrenzePassate() throws PersistenzaException {
        List<Prenotazione> occorrenze = DatiDiProva.occorrenze(laboratorio, verdi,
                DatiDiProva.passato(2, "11:00", "13:00"), DatiDiProva.OGGI.plusDays(12));
        aggiungi(occorrenze);
        assertEquals(3, occorrenze.size());
        gestore.eliminaConSuccessive(occorrenze.get(0)).invia();
        assertTrue(archivio.prenotazioniDi(verdi).isEmpty());
        String corpo = unicaEmail().getCorpo();
        assertFalse(corpo.contains("07/12/2026"));
        assertTrue(corpo.contains("14/12/2026"));
        assertTrue(corpo.contains("21/12/2026"));
    }

    /**
     * @brief UTC34.52 Test GestorePrenotazioni – Cancellazione della serie non riuscita nel
     *        deposito (FI5.6).
     *
     * @par Test items
     * class GestorePrenotazioni: eliminaConSuccessive; class Archivio: prenotazioniDi
     * @par Input
     * deposito guasto.
     * @par Oracle
     * PersistenzaException; le tre occorrenze restano, nessuna e-mail.
     */
    @Test
    public void testEliminaConSuccessiveDepositoNonRiuscito() {
        List<Prenotazione> occorrenze = serieVerdi();
        deposito.falliscaAlProssimo();
        assertThrows(PersistenzaException.class,
                () -> gestore.eliminaConSuccessive(occorrenze.get(0)));
        assertEquals(occorrenze, archivio.prenotazioniDi(verdi));
        assertEquals(5, deposito.numeroSalvate());
        assertTrue(posta.getRicevuti().isEmpty());
    }

    // ---------------------------------------------------------- eliminaTutteDi

    /**
     * @brief UTC34.53 Test GestorePrenotazioni – Cancellazione di tutte le prenotazioni di un
     *        docente (UC7; FI2.15, FI6.17).
     *
     * @par Test items
     * class GestorePrenotazioni: eliminaTutteDi; class Archivio: prenotazioniDi; class
     * EsitoInvio: getRaggiunti
     * @par Input
     * Bianchi con la prenotazione passata e una futura nell'Aula Magna; Rossi con la sua.
     * @par Oracle
     * Bianchi non ha più prenotazioni né in memoria né nel deposito, cancellate con una sola
     * chiamata; una sola e-mail a Bianchi, con la sola prenotazione futura; la prenotazione di
     * Rossi resta.
     */
    @Test
    public void testEliminaTutteDi() throws PersistenzaException {
        Prenotazione futuraBianchi = DatiDiProva.prenotazione(magna, bianchi, TipoAttivita.ESAME, "Fisica I",
                DatiDiProva.futuro(6, "14:00", "16:00"), null);
        aggiungi(Collections.singletonList(futuraBianchi));
        EsitoInvio esito = gestore.eliminaTutteDi(bianchi).invia();
        assertTrue(archivio.prenotazioniDi(bianchi).isEmpty());
        assertFalse(deposito.contiene(passata));
        assertFalse(deposito.contiene(futuraBianchi));
        assertEquals(1, deposito.getEliminazioni());
        assertEquals(Collections.singletonList(bianchi.getEmail()), esito.getRaggiunti());
        Messaggio inviato = unicaEmail();
        assertTrue(inviato.getCorpo().contains("Fisica I"));
        assertFalse(inviato.getCorpo().contains("Analisi Matematica I"));
        assertTrue(deposito.contiene(esistente));
    }

    /**
     * @brief UTC34.54 Test GestorePrenotazioni – Docente con sole prenotazioni passate o senza
     *        prenotazioni (valori limite).
     *
     * @par Test items
     * class GestorePrenotazioni: eliminaTutteDi; class InvioPreparato: isVuoto
     * @par Input
     * Bianchi (solo la prenotazione passata); poi Verdi (nessuna prenotazione).
     * @par Oracle
     * la prenotazione di Bianchi è cancellata senza e-mail; per Verdi il deposito non è
     * chiamato; invii vuoti.
     */
    @Test
    public void testEliminaTutteDiSenzaFuture() throws PersistenzaException {
        assertTrue(gestore.eliminaTutteDi(bianchi).isVuoto());
        assertFalse(deposito.contiene(passata));
        assertTrue(gestore.eliminaTutteDi(verdi).isVuoto());
        assertEquals(1, deposito.getEliminazioni());
        assertTrue(posta.getRicevuti().isEmpty());
    }

    /**
     * @brief UTC34.55 Test GestorePrenotazioni – Cancellazione non riuscita nel deposito (FI5.6).
     *
     * @par Test items
     * class GestorePrenotazioni: eliminaTutteDi; class Archivio: prenotazioniDi
     * @par Input
     * Rossi, deposito guasto.
     * @par Oracle
     * PersistenzaException; la prenotazione di Rossi resta in memoria e nel deposito; nessuna
     * e-mail.
     */
    @Test
    public void testEliminaTutteDiDepositoNonRiuscito() {
        deposito.falliscaAlProssimo();
        assertThrows(PersistenzaException.class, () -> gestore.eliminaTutteDi(rossi));
        assertEquals(Collections.singletonList(esistente), archivio.prenotazioniDi(rossi));
        assertTrue(deposito.contiene(esistente));
        assertTrue(posta.getRicevuti().isEmpty());
    }

    // -------------------------------------- eliminaTutteDi(Aula) e indisponibilità

    /**
     * @brief UTC34.56 Test GestorePrenotazioni – Cancellazione di tutte le prenotazioni di un'aula con causa «Aula Cancellata» (UC3; FI1.25, FI6.18).
     */
    @Test
    public void testEliminaTutteDiAula() throws PersistenzaException {
        Prenotazione futuraBianchi = DatiDiProva.prenotazione(magna, bianchi, TipoAttivita.ESAME,
                "Fisica I", DatiDiProva.futuro(6, "14:00", "16:00"), null);
        Prenotazione inLab = DatiDiProva.prenotazione(laboratorio, verdi, TipoAttivita.LEZIONE,
                "Basi di dati", DatiDiProva.futuro(7, "09:00", "11:00"), null);
        aggiungi(Arrays.asList(futuraBianchi, inLab));

        EsitoInvio esito = gestore.eliminaTutteDi(magna).invia();
        assertTrue(archivio.prenotazioniDi(magna).isEmpty());
        assertEquals(Arrays.asList(passata, inLab), archivio.getPrenotazioni());
        assertFalse(deposito.contiene(esistente));
        assertFalse(deposito.contiene(futuraBianchi));
        assertTrue(deposito.contiene(inLab));
        assertEquals(1, deposito.getEliminazioni());
        assertEquals(Arrays.asList(bianchi.getEmail(), rossi.getEmail()), esito.getRaggiunti());
        assertEquals(2, posta.getInviati().size());
        assertTrue(posta.getInviati().get(0).getCorpo().contains("Aula Cancellata"));
        assertTrue(posta.getInviati().get(1).getCorpo().contains("Aula Cancellata"));
        assertTrue(posta.getInviati().get(0).getOggetto().contains("Aula Cancellata"));
    }

    /**
     * @brief UTC34.57 Test GestorePrenotazioni – Aula con sole prenotazioni passate o senza prenotazioni.
     */
    @Test
    public void testEliminaTutteDiAulaSenzaFuture() throws PersistenzaException {
        assertTrue(gestore.eliminaTutteDi(laboratorio).isVuoto());
        assertFalse(deposito.contiene(passata));
        assertTrue(gestore.eliminaTutteDi(laboratorio).isVuoto());
        assertEquals(1, deposito.getEliminazioni());
        assertTrue(posta.getRicevuti().isEmpty());
    }

    /**
     * @brief UTC34.58 Test GestorePrenotazioni – Inserimento singolo rifiutato se l'aula è indisponibile nella data (FI1.26).
     */
    @Test
    public void testInserisciInAulaIndisponibile() throws DatiNonValidiException {
        PeriodoIndisponibilita periodo = new PeriodoIndisponibilita(
                DatiDiProva.OGGI.plusDays(4), DatiDiProva.OGGI.plusDays(8));
        laboratorio.aggiornaDa(laboratorio.conIndisponibilita(periodo));

        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisci(laboratorio, verdi, TipoAttivita.LEZIONE, "Fisica",
                        DatiDiProva.futuro(6, "09:00", "11:00")));
        assertTrue(e.getErrori().containsKey("aula"));
        assertEquals(0, deposito.getInserimenti());
        assertTrue(posta.getRicevuti().isEmpty());
    }

    /**
     * @brief UTC34.59 Test GestorePrenotazioni – Serie ricorrente rifiutata se un'occorrenza ricade in un periodo di indisponibilità (FI1.26).
     */
    @Test
    public void testInserisciSerieInAulaIndisponibile() throws DatiNonValidiException {
        PeriodoIndisponibilita periodo = new PeriodoIndisponibilita(
                DatiDiProva.OGGI.plusDays(12), DatiDiProva.OGGI.plusDays(15));
        laboratorio.aggiornaDa(laboratorio.conIndisponibilita(periodo));

        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisciSerie(laboratorio, verdi, TipoAttivita.LEZIONE, "Fisica",
                        DatiDiProva.futuro(6, "09:00", "11:00"), DatiDiProva.OGGI.plusDays(20)));
        assertTrue(e.getErrori().containsKey("aula"));
        assertEquals(0, deposito.getInserimenti());
    }

    /**
     * @brief UTC34.60 Test GestorePrenotazioni – Modifica rifiutata se spostata su un'aula indisponibile nella data (FI1.26).
     */
    @Test
    public void testModificaVersoAulaIndisponibile() throws DatiNonValidiException {
        PeriodoIndisponibilita periodo = new PeriodoIndisponibilita(
                DatiDiProva.OGGI.plusDays(5), DatiDiProva.OGGI.plusDays(7));
        laboratorio.aggiornaDa(laboratorio.conIndisponibilita(periodo));

        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> gestore.modifica(esistente, laboratorio, rossi, TipoAttivita.LEZIONE,
                        DatiDiProva.DENOMINAZIONE, DatiDiProva.futuro(5, "09:00", "11:00")));
        assertTrue(e.getErrori().containsKey("aula"));
        assertEquals(0, deposito.getAggiornamenti());
    }
}
