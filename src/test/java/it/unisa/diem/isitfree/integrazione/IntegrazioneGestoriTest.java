/**
 * @file IntegrazioneGestoriTest.java
 * @brief Test di integrazione dei tre gestori con depositi in memoria e posta finta.
 * @author Martina Magliulo
 * @date 13 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.integrazione;

import it.unisa.diem.isitfree.dominio.Archivio;
import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.CriteriAule;
import it.unisa.diem.isitfree.dominio.CriteriDocenti;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.FiltroPrenotazioni;
import it.unisa.diem.isitfree.dominio.PeriodoIndisponibilita;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.dominio.Settimana;
import it.unisa.diem.isitfree.dominio.TipoAttivita;
import it.unisa.diem.isitfree.notifiche.AvvisoStrumentazione;
import it.unisa.diem.isitfree.notifiche.CompositoreMessaggi;
import it.unisa.diem.isitfree.notifiche.EsitoInvio;
import it.unisa.diem.isitfree.notifiche.InvioPreparato;
import it.unisa.diem.isitfree.notifiche.Messaggio;
import it.unisa.diem.isitfree.notifiche.ServizioNotifiche;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import it.unisa.diem.isitfree.servizi.CaricatoreArchivio;
import it.unisa.diem.isitfree.servizi.ConflittoException;
import it.unisa.diem.isitfree.servizi.EsitoModificaAula;
import it.unisa.diem.isitfree.servizi.GestoreAule;
import it.unisa.diem.isitfree.servizi.GestoreDocenti;
import it.unisa.diem.isitfree.servizi.GestorePrenotazioni;
import it.unisa.diem.isitfree.servizi.OperazioneNonConsentitaException;
import it.unisa.diem.isitfree.supporto.DatiDiProva;
import it.unisa.diem.isitfree.supporto.DepositoAuleInMemoria;
import it.unisa.diem.isitfree.supporto.DepositoDocentiInMemoria;
import it.unisa.diem.isitfree.supporto.DepositoPrenotazioniInMemoria;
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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica che i gestori collaborino sullo stesso archivio, salvino nei depositi e notifichino i docenti.
 *
 * Gli oggetti sono collegati come in App: un solo Archivio, caricato da
 * CaricatoreArchivio, condiviso dai tre gestori; un solo ServizioNotifiche
 * con il vero CompositoreMessaggi. Al posto del database ci sono i depositi
 * in memoria, al posto del server SMTP la posta finta; l'orologio è fermo su
 * mercoledì 09/12/2026 ore 09:00.
 *
 * I dati sono inseriti attraverso i gestori, come farebbe l'interfaccia
 * grafica. Dopo ogni sequenza di operazioni si verifica che i depositi
 * contengano gli stessi dati della memoria, ricaricandoli con
 * CaricatoreArchivio.
 *
 * Casi di test: ITC1.1–ITC1.10 (modello della lezione 18).
 */
public class IntegrazioneGestoriTest {

    private static final String ROSSI = "mario.rossi@unisa.it";
    private static final String BIANCHI = "anna.bianchi@unisa.it";
    private static final String DENOMINAZIONE = "Ingegneria del Software";

    private DepositoAuleInMemoria depositoAule;
    private DepositoDocentiInMemoria depositoDocenti;
    private DepositoPrenotazioniInMemoria depositoPrenotazioni;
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
     * @brief Avvia il sistema su depositi vuoti e inserisce due aule e due docenti con i gestori.
     *
     * @throws Exception se un inserimento non riesce (il test fallisce).
     */
    @BeforeEach
    public void setUp() throws Exception {
        depositoAule = new DepositoAuleInMemoria();
        depositoDocenti = new DepositoDocentiInMemoria();
        depositoPrenotazioni = new DepositoPrenotazioniInMemoria();
        posta = new PostaFinta();
        archivio = new CaricatoreArchivio(depositoAule, depositoDocenti, depositoPrenotazioni)
                .carica();
        ServizioNotifiche notifiche = new ServizioNotifiche(posta, new CompositoreMessaggi(),
                DatiDiProva.OROLOGIO);
        gestoreAule = new GestoreAule(archivio, DatiDiProva.edifici(), depositoAule, notifiche,
                DatiDiProva.OROLOGIO);
        gestoreDocenti = new GestoreDocenti(archivio, depositoDocenti);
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
     * @brief Restituisce l'oggetto dell'ultima e-mail consegnata.
     *
     * @return L'oggetto del messaggio.
     */
    private String oggettoUltimaEmail() {
        List<Messaggio> inviati = posta.getInviati();
        return inviati.get(inviati.size() - 1).getOggetto();
    }

    /**
     * @brief Verifica che i depositi contengano gli stessi dati dell'archivio in memoria.
     *
     * @throws PersistenzaException se la rilettura non riesce (il test fallisce).
     */
    private void assertDepositiAllineati() throws PersistenzaException {
        Archivio riletto = new CaricatoreArchivio(depositoAule, depositoDocenti,
                depositoPrenotazioni).carica();
        ConfrontoArchivi.assertStessoContenuto(archivio, riletto);
    }

    /**
     * @brief ITC1.1 Test integrazione dei gestori con depositi in memoria – Inserimento e
     *        consultazione attraverso i tre gestori (UC1, UC5, UC9, UC4, UC8, UC11, UC15,
     *        UC16).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisci, elencoSettimana, cercaAuleLibere, elenco; class
     * EsitoInvio: completo, getRaggiunti; class CriteriAule: costruttore, setCapienzaMinima,
     * setDotazioni; class GestoreAule: cerca, contaPrenotazioni; class CriteriDocenti:
     * costruttore, setCognome; class GestoreDocenti: cerca, contaPrenotazioni; class Settimana:
     * costruttore; class FiltroPrenotazioni: costruttore, setDocente; class Messaggio:
     * getOggetto; class CaricatoreArchivio: costruttore
     * @par Input
     * prenotazione di Rossi in Aula Magna lunedì 14/12 09:00-11:00.
     * @par Oracle
     * e-mail di conferma a Rossi; ricerche, elenco, calendario e aule libere vedono la nuova
     * prenotazione; depositi allineati.
     *
     * @throws Exception se un'operazione non riesce (il test fallisce).
     */
    @Test
    public void testInserimentoEConsultazione() throws Exception {
        EsitoInvio esito = gestorePrenotazioni.inserisci(magna, rossi, TipoAttivita.LEZIONE,
                DENOMINAZIONE, DatiDiProva.futuro(5, "09:00", "11:00")).invia();

        assertTrue(esito.completo());
        assertEquals(Arrays.asList(ROSSI), esito.getRaggiunti());
        assertTrue(oggettoUltimaEmail().startsWith("Conferma prenotazione – E2-001"));

        CriteriAule criteriAule = new CriteriAule();
        criteriAule.setCapienzaMinima(100);
        criteriAule.setDotazioni(EnumSet.of(Dotazione.PROIETTORE));
        assertEquals(Arrays.asList(magna), gestoreAule.cerca(criteriAule));

        CriteriDocenti criteriDocenti = new CriteriDocenti();
        criteriDocenti.setCognome("bia");
        assertEquals(Arrays.asList(bianchi), gestoreDocenti.cerca(criteriDocenti));

        List<Prenotazione> diRossi = prenotazioniDi(rossi);
        assertEquals(1, diRossi.size());
        assertSame(magna, diRossi.get(0).getAula());
        assertEquals(diRossi, gestorePrenotazioni.elencoSettimana(
                new Settimana(DatiDiProva.OGGI.plusDays(5)), new FiltroPrenotazioni()));
        assertTrue(gestorePrenotazioni.elencoSettimana(new Settimana(DatiDiProva.OGGI),
                new FiltroPrenotazioni()).isEmpty());

        assertEquals(Arrays.asList(laboratorio), gestorePrenotazioni.cercaAuleLibere(
                DatiDiProva.futuro(5, "10:00", "12:00"), new CriteriAule()));
        assertEquals(1, gestoreAule.contaPrenotazioni(magna));
        assertEquals(1, gestoreDocenti.contaPrenotazioni(rossi));
        assertDepositiAllineati();
    }

    /**
     * @brief ITC1.2 Test integrazione dei gestori con depositi in memoria – Conflitti di aula,
     *        di docente e di serie (FI3.10, FI3.11, FI3.12).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisci, inserisciSerie, elenco; class ConflittoException:
     * getConflitti; class Archivio: getPrenotazioni; class EsitoInvio: getRaggiunti; class
     * FiltroPrenotazioni: costruttore, setDocente; class CaricatoreArchivio: costruttore
     * @par Input
     * Rossi in Aula Magna lunedì 21/12 09:00-11:00; poi Bianchi in Aula Magna 10:00-12:00,
     * Rossi nel laboratorio 10:00-12:00, una serie di Bianchi in Aula Magna dal 14/12 al 28/12
     * 10:00-12:00, infine Bianchi in Aula Magna 11:00-13:00 (intervallo contiguo, valore
     * limite).
     * @par Oracle
     * tre ConflittoException con la sola prenotazione di Rossi, nessun salvataggio né e-mail
     * per i tentativi rifiutati; l'intervallo contiguo è accettato.
     *
     * @throws Exception se un'operazione attesa non riesce (il test fallisce).
     */
    @Test
    public void testConflittiFraGestori() throws Exception {
        gestorePrenotazioni.inserisci(magna, rossi, TipoAttivita.LEZIONE, DENOMINAZIONE,
                DatiDiProva.futuro(12, "09:00", "11:00")).invia();
        Prenotazione esistente = prenotazioniDi(rossi).get(0);

        ConflittoException aula = assertThrows(ConflittoException.class,
                () -> gestorePrenotazioni.inserisci(magna, bianchi, TipoAttivita.SEMINARIO,
                        "Seminario", DatiDiProva.futuro(12, "10:00", "12:00")));
        assertEquals(Arrays.asList(esistente), aula.getConflitti());

        ConflittoException docente = assertThrows(ConflittoException.class,
                () -> gestorePrenotazioni.inserisci(laboratorio, rossi, TipoAttivita.LEZIONE,
                        DENOMINAZIONE, DatiDiProva.futuro(12, "10:00", "12:00")));
        assertEquals(Arrays.asList(esistente), docente.getConflitti());

        ConflittoException serie = assertThrows(ConflittoException.class,
                () -> gestorePrenotazioni.inserisciSerie(magna, bianchi, TipoAttivita.LEZIONE,
                        "Fisica", DatiDiProva.futuro(5, "10:00", "12:00"),
                        DatiDiProva.OGGI.plusDays(19)));
        assertEquals(Arrays.asList(esistente), serie.getConflitti());

        assertEquals(1, archivio.getPrenotazioni().size());
        assertEquals(1, depositoPrenotazioni.numeroSalvate());
        assertEquals(1, posta.getRicevuti().size());

        EsitoInvio contiguo = gestorePrenotazioni.inserisci(magna, bianchi,
                TipoAttivita.SEMINARIO, "Seminario", DatiDiProva.futuro(12, "11:00", "13:00")).invia();
        assertEquals(Arrays.asList(BIANCHI), contiguo.getRaggiunti());
        assertEquals(2, archivio.getPrenotazioni().size());
        assertDepositiAllineati();
    }

    /**
     * @brief ITC1.3 Test integrazione dei gestori con depositi in memoria – Modifica che cambia
     *        aula, orario e docente (UC12, FI6.4, FI6.5), poi eliminazione del docente (UC7).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisci, modifica, elenco; class EsitoInvio: getRaggiunti;
     * class Messaggio: getOggetto; class Prenotazione: getAula, getDocente; class
     * GestoreDocenti: contaPrenotazioni, elimina; class GestoreAule: contaPrenotazioni; class
     * Archivio: getDocenti; class FiltroPrenotazioni: costruttore, setDocente; class
     * CaricatoreArchivio: costruttore
     * @par Input
     * prenotazione di Rossi in Aula Magna lunedì 14/12, spostata nel laboratorio martedì 15/12
     * 14:00-16:00 e assegnata a Bianchi.
     * @par Oracle
     * e-mail a Bianchi (dati aggiornati) e poi a Rossi (riassegnazione); Rossi resta senza
     * prenotazioni e si può eliminare; depositi allineati.
     *
     * @throws Exception se un'operazione non riesce (il test fallisce).
     */
    @Test
    public void testModificaConCambioDocente() throws Exception {
        gestorePrenotazioni.inserisci(magna, rossi, TipoAttivita.LEZIONE, DENOMINAZIONE,
                DatiDiProva.futuro(5, "09:00", "11:00")).invia();
        Prenotazione prenotazione = prenotazioniDi(rossi).get(0);

        EsitoInvio esito = gestorePrenotazioni.modifica(prenotazione, laboratorio, bianchi,
                TipoAttivita.LEZIONE, DENOMINAZIONE, DatiDiProva.futuro(6, "14:00", "16:00")).invia();

        assertEquals(Arrays.asList(BIANCHI, ROSSI), esito.getRaggiunti());
        List<Messaggio> inviati = posta.getInviati();
        assertTrue(inviati.get(1).getOggetto().startsWith("Prenotazione modificata"));
        assertTrue(inviati.get(2).getOggetto().startsWith("Prenotazione non più assegnata"));
        assertSame(laboratorio, prenotazione.getAula());
        assertSame(bianchi, prenotazione.getDocente());
        assertEquals(Arrays.asList(prenotazione), prenotazioniDi(bianchi));
        assertEquals(0, gestoreDocenti.contaPrenotazioni(rossi));
        assertEquals(0, gestoreAule.contaPrenotazioni(magna));

        gestoreDocenti.elimina(rossi);
        assertEquals(Arrays.asList(bianchi), archivio.getDocenti());
        assertFalse(depositoDocenti.trova(ROSSI).isPresent());
        assertDepositiAllineati();
    }

    /**
     * @brief ITC1.4 Test integrazione dei gestori con depositi in memoria – Serie,
     *        cancellazione delle successive ed eliminazione dell'aula (UC10, UC13, UC3, FI1.6).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisciSerie, eliminaConSuccessive, elimina, elenco; class
     * EsitoInvio: getRaggiunti; class Prenotazione: getIntervallo; class Intervallo: getData;
     * class GestoreAule: elimina; class OperazioneNonConsentitaException: getMessage; class
     * Archivio: trovaAula; class Messaggio: getOggetto; class FiltroPrenotazioni: costruttore,
     * setDocente; class CaricatoreArchivio: costruttore
     * @par Input
     * serie di Bianchi nel laboratorio i martedì 15, 22 e 29/12; tentativi di eliminare l'aula
     * con 3 e con 1 prenotazione; cancellazione dal 22/12 in poi, poi del 15/12.
     * @par Oracle
     * l'aula non si elimina finché ha prenotazioni (messaggio con il numero, al singolare per
     * una); una e-mail per ogni operazione; alla fine aula e prenotazioni spariscono da memoria
     * e depositi.
     *
     * @throws Exception se un'operazione attesa non riesce (il test fallisce).
     */
    @Test
    public void testSerieECancellazioni() throws Exception {
        EsitoInvio conferma = gestorePrenotazioni.inserisciSerie(laboratorio, bianchi,
                TipoAttivita.LEZIONE, "Fondamenti di Informatica",
                DatiDiProva.futuro(6, "11:00", "13:00"), DatiDiProva.OGGI.plusDays(20)).invia();
        assertEquals(Arrays.asList(BIANCHI), conferma.getRaggiunti());
        assertEquals(1, posta.getInviati().size());
        assertTrue(oggettoUltimaEmail().startsWith("Conferma prenotazione ricorrente"));
        List<Prenotazione> occorrenze = prenotazioniDi(bianchi);
        assertEquals(3, occorrenze.size());
        assertEquals(DatiDiProva.OGGI.plusDays(20),
                occorrenze.get(2).getIntervallo().getData());

        OperazioneNonConsentitaException conTre = assertThrows(
                OperazioneNonConsentitaException.class, () -> gestoreAule.elimina(laboratorio));
        assertEquals("L'aula E1-105 ha 3 prenotazioni associate e non può essere eliminata.",
                conTre.getMessage());

        EsitoInvio successive = gestorePrenotazioni.eliminaConSuccessive(occorrenze.get(1)).invia();
        assertEquals(Arrays.asList(BIANCHI), successive.getRaggiunti());
        assertTrue(oggettoUltimaEmail().startsWith("Prenotazioni cancellate"));
        assertEquals(Arrays.asList(occorrenze.get(0)), prenotazioniDi(bianchi));

        OperazioneNonConsentitaException conUna = assertThrows(
                OperazioneNonConsentitaException.class, () -> gestoreAule.elimina(laboratorio));
        assertEquals("L'aula E1-105 ha 1 prenotazione associata e non può essere eliminata.",
                conUna.getMessage());

        gestorePrenotazioni.elimina(occorrenze.get(0)).invia();
        assertTrue(oggettoUltimaEmail().startsWith("Prenotazione cancellata"));
        gestoreAule.elimina(laboratorio);

        assertFalse(archivio.trovaAula("E1-105").isPresent());
        assertFalse(depositoAule.trova("E1-105").isPresent());
        assertEquals(0, depositoPrenotazioni.numeroSalvate());
        assertEquals(3, posta.getInviati().size());
        assertDepositiAllineati();
    }

    /**
     * @brief ITC1.5 Test integrazione dei gestori con depositi in memoria – Rimozione di
     *        strumentazione con prenotazioni future (UC2, FI1.9, FI6.8, FI6.12).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisci; class Archivio: aggiungiPrenotazioni; class
     * GestoreAule: modifica, inviaAvviso; class AvvisoStrumentazione: getDotazioniRimosse,
     * getDocenti, prenotazioniDi; class EsitoInvio: completo, getRaggiunti, getNonRaggiunti;
     * class Aula: getDotazioni; class Messaggio: getOggetto; class CaricatoreArchivio:
     * costruttore
     * @par Input
     * Aula Magna con una prenotazione futura di Rossi, una di Bianchi e una trascorsa; si
     * toglie il proiettore; l'invio a Rossi fallisce.
     * @par Oracle
     * l'avviso propone Bianchi e Rossi (non la prenotazione trascorsa); Bianchi è raggiunto,
     * Rossi no; la modifica resta salvata.
     *
     * @throws Exception se un'operazione non riesce (il test fallisce).
     */
    @Test
    public void testAvvisoStrumentazione() throws Exception {
        gestorePrenotazioni.inserisci(magna, rossi, TipoAttivita.LEZIONE, DENOMINAZIONE,
                DatiDiProva.futuro(5, "09:00", "11:00")).invia();
        gestorePrenotazioni.inserisci(magna, bianchi, TipoAttivita.ESAME, "Fisica I",
                DatiDiProva.futuro(6, "09:00", "11:00")).invia();
        List<Prenotazione> trascorsa = Collections.singletonList(DatiDiProva.prenotazione(
                magna, rossi, DatiDiProva.passato(2, "09:00", "11:00")));
        archivio.aggiungiPrenotazioni(trascorsa);
        depositoPrenotazioni.precarica(trascorsa);

        Optional<AvvisoStrumentazione> proposta = gestoreAule.modifica(magna, "Aula Magna", "E2",
                0, 300, EnumSet.of(Dotazione.IMPIANTO_AUDIO)).getAvvisoPerdita();
        assertTrue(proposta.isPresent());
        AvvisoStrumentazione avviso = proposta.get();
        assertEquals(EnumSet.of(Dotazione.PROIETTORE), avviso.getDotazioniRimosse());
        assertEquals(Arrays.asList(bianchi, rossi), avviso.getDocenti());
        assertEquals(1, avviso.prenotazioniDi(rossi).size());

        posta.fallisciPer(ROSSI);
        EsitoInvio esito = gestoreAule.inviaAvviso(avviso);

        assertFalse(esito.completo());
        assertEquals(Arrays.asList(BIANCHI), esito.getRaggiunti());
        assertEquals(Arrays.asList(ROSSI), esito.getNonRaggiunti());
        assertEquals("Avviso: strumentazione rimossa dall'aula E2-001", oggettoUltimaEmail());
        assertEquals(EnumSet.of(Dotazione.IMPIANTO_AUDIO), magna.getDotazioni());
        assertEquals(EnumSet.of(Dotazione.IMPIANTO_AUDIO),
                depositoAule.trova("E2-001").get().getDotazioni());
        assertDepositiAllineati();
    }

    /**
     * @brief ITC1.6 Test integrazione dei gestori con depositi in memoria – Docente non
     *        raggiunto dalla conferma (FI6.12, FI6.13).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisci, elenco; class EsitoInvio: completo,
     * getNonRaggiunti; class FiltroPrenotazioni: costruttore, setDocente; class
     * CaricatoreArchivio: costruttore
     * @par Input
     * invio a Rossi che fallisce; prenotazione di Rossi in Aula Magna.
     * @par Oracle
     * esito incompleto con Rossi tra i non raggiunti; la prenotazione è comunque salvata in
     * memoria e nel deposito.
     *
     * @throws Exception se un'operazione non riesce (il test fallisce).
     */
    @Test
    public void testInvioNonRiuscitoNonAnnullaLaPrenotazione() throws Exception {
        posta.fallisciPer(ROSSI);

        EsitoInvio esito = gestorePrenotazioni.inserisci(magna, rossi, TipoAttivita.LEZIONE,
                DENOMINAZIONE, DatiDiProva.futuro(5, "09:00", "11:00")).invia();

        assertFalse(esito.completo());
        assertEquals(Arrays.asList(ROSSI), esito.getNonRaggiunti());
        assertEquals(1, posta.getRicevuti().size());
        assertTrue(posta.getInviati().isEmpty());
        assertEquals(1, prenotazioniDi(rossi).size());
        assertEquals(1, depositoPrenotazioni.numeroSalvate());
        assertDepositiAllineati();
    }

    /**
     * @brief ITC1.7 Test integrazione dei gestori con depositi in memoria – Un guasto del
     *        deposito lascia invariati memoria e depositi (FI5.6, FI5.8).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisci, elimina, elenco; class GestoreAule: modifica; class
     * GestoreDocenti: inserisci; class Archivio: getPrenotazioni, trovaDocente; class Aula:
     * getNome, getDotazioni; class FiltroPrenotazioni: costruttore, setDocente; class
     * CaricatoreArchivio: costruttore
     * @par Input
     * una prenotazione salvata; poi un guasto a ciascun deposito durante un inserimento di
     * prenotazione, una modifica di aula, un inserimento di docente e una cancellazione.
     * @par Oracle
     * ogni operazione solleva PersistenzaException; archivio, depositi ed e-mail restano quelli
     * di prima.
     *
     * @throws Exception se un'operazione attesa non riesce (il test fallisce).
     */
    @Test
    public void testGuastoDelDepositoLasciaTuttoInvariato() throws Exception {
        gestorePrenotazioni.inserisci(magna, rossi, TipoAttivita.LEZIONE, DENOMINAZIONE,
                DatiDiProva.futuro(5, "09:00", "11:00")).invia();
        Prenotazione salvata = prenotazioniDi(rossi).get(0);

        depositoPrenotazioni.falliscaAlProssimo();
        assertThrows(PersistenzaException.class, () -> gestorePrenotazioni.inserisci(
                laboratorio, bianchi, TipoAttivita.LEZIONE, "Basi di Dati",
                DatiDiProva.futuro(5, "09:00", "11:00")));

        depositoAule.falliscaAlProssimo();
        assertThrows(PersistenzaException.class, () -> gestoreAule.modifica(magna,
                "Aula Magna Nuova", "E2", 0, 300, EnumSet.noneOf(Dotazione.class)));

        depositoDocenti.falliscaAlProssimo();
        assertThrows(PersistenzaException.class,
                () -> gestoreDocenti.inserisci("luca.verdi@unisa.it", "Luca", "Verdi"));

        depositoPrenotazioni.falliscaAlProssimo();
        assertThrows(PersistenzaException.class, () -> gestorePrenotazioni.elimina(salvata));

        assertEquals(Arrays.asList(salvata), archivio.getPrenotazioni());
        assertEquals("Aula Magna", magna.getNome());
        assertEquals(EnumSet.of(Dotazione.PROIETTORE, Dotazione.IMPIANTO_AUDIO),
                magna.getDotazioni());
        assertFalse(archivio.trovaDocente("luca.verdi@unisa.it").isPresent());
        assertEquals(1, posta.getRicevuti().size());
        assertDepositiAllineati();
    }

    /**
     * @brief ITC1.8 Test integrazione dei gestori con depositi in memoria – Avvio con dati già
     *        salvati e con il database non raggiungibile (UC14, FI5.5, FI5.7).
     *
     * @par Test items
     * class Archivio: getAule, getDocenti, getPrenotazioni, trovaAula, trovaDocente; class
     * CaricatoreArchivio: costruttore, carica; class GestorePrenotazioni: costruttore,
     * inserisci; class ServizioNotifiche: costruttore; class CompositoreMessaggi: costruttore;
     * class ConflittoException: getConflitti
     * @par Input
     * depositi con l'archivio di esempio (3 aule, 3 docenti, 6 prenotazioni di cui una serie);
     * poi un deposito che non si legge.
     * @par Oracle
     * l'archivio caricato ha lo stesso contenuto ed è ben collegato, tanto che un nuovo
     * inserimento vede il conflitto con una prenotazione caricata; con il guasto in lettura
     * carica() solleva PersistenzaException.
     *
     * @throws Exception se un'operazione attesa non riesce (il test fallisce).
     */
    @Test
    public void testAvvioConDatiSalvati() throws Exception {
        Archivio esempio = DatiDiProva.archivioDiEsempio();
        DepositoAuleInMemoria aule = new DepositoAuleInMemoria();
        DepositoDocentiInMemoria docenti = new DepositoDocentiInMemoria();
        DepositoPrenotazioniInMemoria prenotazioni = new DepositoPrenotazioniInMemoria();
        aule.precarica(esempio.getAule());
        docenti.precarica(esempio.getDocenti());
        prenotazioni.precarica(esempio.getPrenotazioni());
        CaricatoreArchivio caricatore = new CaricatoreArchivio(aule, docenti, prenotazioni);

        Archivio caricato = caricatore.carica();

        ConfrontoArchivi.assertStessoContenuto(esempio, caricato);
        GestorePrenotazioni gestore = new GestorePrenotazioni(caricato, prenotazioni,
                new ServizioNotifiche(posta, new CompositoreMessaggi(), DatiDiProva.OROLOGIO),
                DatiDiProva.OROLOGIO);
        ConflittoException conflitto = assertThrows(ConflittoException.class,
                () -> gestore.inserisci(caricato.trovaAula("E2-001").get(),
                        caricato.trovaDocente(BIANCHI).get(), TipoAttivita.SEMINARIO,
                        "Seminario", DatiDiProva.futuro(5, "10:00", "12:00")));
        assertEquals(ROSSI, conflitto.getConflitti().get(0).getDocente().getEmail());

        prenotazioni.falliscaLettura();
        assertThrows(PersistenzaException.class, caricatore::carica);
        assertTrue(posta.getRicevuti().isEmpty());
    }

    /**
     * @brief ITC1.9 Test integrazione dei gestori con depositi in memoria – Eliminazione di un
     *        docente insieme alle sue prenotazioni (UC7; FI2.15, FI6.17).
     *
     * @par Test items
     * class GestoreDocenti: contaPrenotazioni, prenotazioniDi, elimina; class
     * GestorePrenotazioni: inserisci, eliminaTutteDi; class ServizioNotifiche:
     * notificaCancellazione; class EsitoInvio: getRaggiunti; class CaricatoreArchivio: carica
     * @par Input
     * Rossi con due prenotazioni future e una trascorsa, Bianchi con una futura; si cancellano
     * tutte le prenotazioni di Rossi e poi si elimina Rossi.
     * @par Oracle
     * prima della cancellazione l'eliminazione è impedita; poi Rossi riceve una sola e-mail con
     * le due prenotazioni future, Rossi non è più nell'archivio né nei depositi, la prenotazione
     * di Bianchi resta e i depositi sono allineati alla memoria.
     *
     * @throws Exception se un'operazione non riesce (il test fallisce).
     */
    @Test
    public void testEliminaDocenteConPrenotazioni() throws Exception {
        gestorePrenotazioni.inserisci(magna, rossi, TipoAttivita.LEZIONE, DENOMINAZIONE,
                DatiDiProva.futuro(5, "09:00", "11:00")).invia();
        gestorePrenotazioni.inserisci(laboratorio, rossi, TipoAttivita.ESAME, "Basi di Dati",
                DatiDiProva.futuro(6, "14:00", "16:00")).invia();
        gestorePrenotazioni.inserisci(magna, bianchi, TipoAttivita.ESAME, "Fisica I",
                DatiDiProva.futuro(7, "09:00", "11:00")).invia();
        List<Prenotazione> trascorsa = Collections.singletonList(DatiDiProva.prenotazione(
                magna, rossi, DatiDiProva.passato(2, "09:00", "11:00")));
        archivio.aggiungiPrenotazioni(trascorsa);
        depositoPrenotazioni.precarica(trascorsa);
        int giaInviate = posta.getInviati().size();
        assertEquals(3, gestoreDocenti.contaPrenotazioni(rossi));
        assertEquals(3, gestoreDocenti.prenotazioniDi(rossi).size());
        assertThrows(OperazioneNonConsentitaException.class, () -> gestoreDocenti.elimina(rossi));

        EsitoInvio esito = gestorePrenotazioni.eliminaTutteDi(rossi).invia();
        gestoreDocenti.elimina(rossi);

        List<Messaggio> nuove = posta.getInviati().subList(giaInviate, posta.getInviati().size());
        assertEquals(Collections.singletonList(ROSSI), esito.getRaggiunti());
        assertEquals(1, nuove.size());
        assertEquals(ROSSI, nuove.get(0).getDestinatario());
        assertTrue(nuove.get(0).getCorpo().contains("Basi di Dati"));
        assertFalse(archivio.trovaDocente(ROSSI).isPresent());
        assertEquals(1, archivio.getPrenotazioni().size());
        assertEquals(bianchi, archivio.getPrenotazioni().get(0).getDocente());
        assertDepositiAllineati();
    }

    /**
     * @brief ITC1.10 Test integrazione dei gestori con depositi in memoria – Nuova
     *        strumentazione in un'aula prenotata con conferma dell'Operatore (UC2, UC18; FI6.15,
     *        FI6.16).
     *
     * @par Test items
     * class GestorePrenotazioni: inserisci; class GestoreAule: modifica, inviaAvviso; class
     * EsitoModificaAula: getAvvisoPerdita, getAvvisoNuovaStrumentazione; class
     * AvvisoStrumentazione: getTipo, getDotazioni, getDocenti; class ServizioNotifiche:
     * inviaAvvisoStrumentazione; class CompositoreMessaggi: nuovaStrumentazione; class
     * Messaggio: getOggetto; class CaricatoreArchivio: carica
     * @par Input
     * laboratorio con due prenotazioni future di Rossi e una di Bianchi; si aggiunge la lavagna
     * interattiva e l'Operatore conferma l'invio dell'avviso.
     * @par Oracle
     * modifica() non invia e-mail e restituisce la proposta di nuova strumentazione; dopo
     * inviaAvviso(), una sola e-mail per Bianchi e una per Rossi; la lavagna è salvata nel
     * deposito.
     *
     * @throws Exception se un'operazione non riesce (il test fallisce).
     */
    @Test
    public void testNuovaStrumentazione() throws Exception {
        gestorePrenotazioni.inserisci(laboratorio, rossi, TipoAttivita.LEZIONE, DENOMINAZIONE,
                DatiDiProva.futuro(5, "09:00", "11:00")).invia();
        gestorePrenotazioni.inserisci(laboratorio, rossi, TipoAttivita.LEZIONE, DENOMINAZIONE,
                DatiDiProva.futuro(12, "09:00", "11:00")).invia();
        gestorePrenotazioni.inserisci(laboratorio, bianchi, TipoAttivita.ESAME, "Fisica I",
                DatiDiProva.futuro(6, "09:00", "11:00")).invia();
        int giaInviate = posta.getInviati().size();

        EsitoModificaAula esito = gestoreAule.modifica(laboratorio, "Laboratorio di Informatica", "E1", 1,
                40, EnumSet.of(Dotazione.COMPUTER, Dotazione.PROIETTORE, Dotazione.PRESE_ELETTRICHE,
                        Dotazione.LAVAGNA_INTERATTIVA));

        assertFalse(esito.getAvvisoPerdita().isPresent());
        assertTrue(esito.getAvvisoNuovaStrumentazione().isPresent());
        assertEquals(giaInviate, posta.getInviati().size());
        AvvisoStrumentazione avviso = esito.getAvvisoNuovaStrumentazione().get();
        assertEquals(AvvisoStrumentazione.Tipo.AGGIUNTA, avviso.getTipo());
        assertEquals(EnumSet.of(Dotazione.LAVAGNA_INTERATTIVA), avviso.getDotazioni());
        assertEquals(Arrays.asList(bianchi, rossi), avviso.getDocenti());

        EsitoInvio invio = gestoreAule.inviaAvviso(avviso);
        assertEquals(Arrays.asList(BIANCHI, ROSSI), invio.getRaggiunti());
        assertEquals(Arrays.asList(BIANCHI, ROSSI),
                posta.getDestinatari().subList(giaInviate, posta.getDestinatari().size()));
        assertEquals("Avviso: nuova strumentazione nell'aula E1-105", oggettoUltimaEmail());
        assertTrue(depositoAule.trova("E1-105").get().getDotazioni()
                .contains(Dotazione.LAVAGNA_INTERATTIVA));
        assertDepositiAllineati();
    }

    /**
     * @brief ITC1.11 Test integrazione dei gestori – Cancellazione aula in due passaggi con causa «Aula Cancellata» (UC3; FI1.24, FI1.25, FI6.18).
     */
    @Test
    public void testCancellazioneAulaInDuePassaggi() throws Exception {
        gestorePrenotazioni.inserisci(laboratorio, rossi, TipoAttivita.LEZIONE, DENOMINAZIONE,
                DatiDiProva.futuro(5, "09:00", "11:00")).invia();
        gestorePrenotazioni.inserisci(laboratorio, bianchi, TipoAttivita.ESAME, "Fisica I",
                DatiDiProva.futuro(6, "14:00", "16:00")).invia();
        int inviatePrima = posta.getInviati().size();

        assertEquals(2, gestoreAule.prenotazioniDi(laboratorio).size());
        assertThrows(OperazioneNonConsentitaException.class, () -> gestoreAule.elimina(laboratorio));

        EsitoInvio esito = gestorePrenotazioni.eliminaTutteDi(laboratorio).invia();
        assertEquals(Arrays.asList(BIANCHI, ROSSI), esito.getRaggiunti());
        assertEquals(inviatePrima + 2, posta.getInviati().size());
        assertTrue(posta.getInviati().get(inviatePrima).getCorpo().contains("Aula Cancellata"));
        assertTrue(posta.getInviati().get(inviatePrima + 1).getCorpo().contains("Aula Cancellata"));

        gestoreAule.elimina(laboratorio);
        assertFalse(archivio.trovaAula("E1-105").isPresent());
        assertFalse(depositoAule.trova("E1-105").isPresent());
        assertDepositiAllineati();
    }

    /**
     * @brief ITC1.12 Test integrazione dei gestori – Ciclo completo dell'indisponibilità temporanea: impostazione, blocco nuove prenotazioni, prolungamento e scadenza automatica (UC19; FI1.26-FI1.29, FI6.19, FI6.20).
     */
    @Test
    public void testCicloIndisponibilitaTemporanea() throws Exception {
        gestorePrenotazioni.inserisci(magna, rossi, TipoAttivita.LEZIONE, DENOMINAZIONE,
                DatiDiProva.futuro(5, "09:00", "11:00")).invia();
        int inviatePrima = posta.getInviati().size();

        LocalDate inizio = DatiDiProva.OGGI.plusDays(4);
        LocalDate fine = DatiDiProva.OGGI.plusDays(7);
        EsitoInvio esitoImposta = gestoreAule.impostaIndisponibilita(magna, inizio, fine).invia();
        assertEquals(Collections.singletonList(ROSSI), esitoImposta.getRaggiunti());
        assertEquals(1, archivio.prenotazioniDi(magna).size());
        assertTrue(posta.getInviati().get(inviatePrima).getCorpo()
                .contains("Aula non disponibile tra 13/12/2026 e 16/12/2026"));

        assertFalse(gestorePrenotazioni.cercaAuleLibere(
                DatiDiProva.futuro(6, "09:00", "11:00"), new CriteriAule()).contains(magna));
        assertThrows(DatiNonValidiException.class, () -> gestorePrenotazioni.inserisci(
                magna, bianchi, TipoAttivita.ESAME, "Fisica", DatiDiProva.futuro(6, "09:00", "11:00")));

        LocalDate fineProlungata = DatiDiProva.OGGI.plusDays(9);
        EsitoInvio esitoProlunga = gestoreAule.impostaIndisponibilita(magna, inizio, fineProlungata).invia();
        assertEquals(Collections.singletonList(ROSSI), esitoProlunga.getRaggiunti());
        assertEquals(new PeriodoIndisponibilita(inizio, fineProlungata), magna.getIndisponibilita().get());
        assertTrue(posta.getInviati().get(inviatePrima + 1).getCorpo()
                .contains("Aula non disponibile tra 13/12/2026 e 18/12/2026"));
        assertDepositiAllineati();

        Clock dopoScadenza = Clock.fixed(Instant.parse("2026-12-19T08:00:00Z"), ZoneOffset.UTC);
        ServizioNotifiche notificheDopo = new ServizioNotifiche(posta, new CompositoreMessaggi(), dopoScadenza);
        GestoreAule gestoreDopo = new GestoreAule(archivio, gestoreAule.getEdifici(), depositoAule,
                notificheDopo, dopoScadenza);
        Map<Aula, InvioPreparato> ripristinate = gestoreDopo.verificaScadenzeIndisponibilita();
        assertEquals(1, ripristinate.size());
        assertFalse(magna.getIndisponibilita().isPresent());
        assertEquals(Collections.singletonList(ROSSI), ripristinate.get(magna).invia().getRaggiunti());
        assertTrue(posta.getInviati().get(inviatePrima + 2).getCorpo()
                .contains("tornata nuovamente disponibile"));
        assertDepositiAllineati();
    }
}
