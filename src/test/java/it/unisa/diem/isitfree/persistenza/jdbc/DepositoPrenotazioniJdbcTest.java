/**
 * @file DepositoPrenotazioniJdbcTest.java
 * @brief Test di unità della classe DepositoPrenotazioniJdbc.
 * @author Federica Salerno
 * @date 10 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.persistenza.jdbc;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.Intervallo;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.dominio.Serie;
import it.unisa.diem.isitfree.dominio.TipoAttivita;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @brief Verifica salvataggio, rilettura, modifica e cancellazione delle prenotazioni e delle serie.
 *
 * Richiede il database di prova (DatabaseDiProva): senza, i test sono saltati.
 * Prima di ogni test le tabelle sono svuotate e vi sono salvate due aule e
 * due docenti. Le date sono fisse: il database non controlla se sono passate.
 *
 * Casi di test: UTC21.1–UTC21.15 (modello della lezione 18).
 */
public class DepositoPrenotazioniJdbcTest {

    private Database database;
    private DepositoAuleJdbc depositoAule;
    private DepositoDocentiJdbc depositoDocenti;
    private DepositoPrenotazioniJdbc deposito;
    private Aula aula1;
    private Aula aula2;
    private Docente rossi;
    private Docente esposito;
    private List<Aula> aule;
    private List<Docente> docenti;
    private Prenotazione singola;
    private Serie serie;
    private List<Prenotazione> occorrenze;

    /**
     * @brief Salva due aule e due docenti e prepara una prenotazione singola e una serie di tre occorrenze.
     */
    @BeforeEach
    public void setUp() throws Exception {
        database = DatabaseDiProva.prepara();
        depositoAule = new DepositoAuleJdbc(database);
        depositoDocenti = new DepositoDocentiJdbc(database);
        deposito = new DepositoPrenotazioniJdbc(database);

        aula1 = new Aula("E1-001", "Aula 1", "E1", 0, 120, EnumSet.of(Dotazione.PROIETTORE));
        aula2 = new Aula("E2-010", "Laboratorio di Informatica 1", "E2", 0, 60,
                EnumSet.of(Dotazione.COMPUTER));
        rossi = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        esposito = new Docente("giulia.esposito@unisa.it", "Giulia", "Esposito");
        depositoAule.inserisci(aula1);
        depositoAule.inserisci(aula2);
        depositoDocenti.inserisci(rossi);
        depositoDocenti.inserisci(esposito);
        aule = Arrays.asList(aula1, aula2);
        docenti = Arrays.asList(rossi, esposito);

        singola = new Prenotazione(aula1, rossi, TipoAttivita.LEZIONE, "Ingegneria del Software",
                new Intervallo(LocalDate.of(2026, 12, 14), LocalTime.of(9, 0), LocalTime.of(11, 0)),
                null);
        serie = new Serie(LocalDate.of(2026, 12, 29));
        occorrenze = new ArrayList<>();
        for (int giorno = 15; giorno <= 29; giorno += 7) {
            occorrenze.add(new Prenotazione(aula2, esposito, TipoAttivita.ESAME, "Basi di dati",
                    new Intervallo(LocalDate.of(2026, 12, giorno), LocalTime.of(14, 0),
                            LocalTime.of(16, 0)), serie));
        }
    }

    /**
     * @brief Cerca in una lista la prenotazione con l'identificativo indicato.
     *
     * @param[in] prenotazioni Prenotazioni in cui cercare.
     * @param[in] id Identificativo cercato.
     * @return La prenotazione trovata, oppure `null`.
     */
    private static Prenotazione trova(List<Prenotazione> prenotazioni, UUID id) {
        for (Prenotazione prenotazione : prenotazioni) {
            if (prenotazione.getId().equals(id)) {
                return prenotazione;
            }
        }
        return null;
    }

    /**
     * @brief Verifica che la prenotazione riletta abbia gli stessi dati dell'attesa, campo per campo.
     *
     * Aula e docente devono essere gli stessi oggetti, non solo oggetti uguali.
     *
     * @param[in] attesa Prenotazione con i dati attesi.
     * @param[in] letta Prenotazione riletta dal database.
     */
    private static void assertStessiDati(Prenotazione attesa, Prenotazione letta) {
        assertNotNull(letta);
        assertEquals(attesa.getId(), letta.getId());
        assertSame(attesa.getAula(), letta.getAula());
        assertSame(attesa.getDocente(), letta.getDocente());
        assertEquals(attesa.getTipo(), letta.getTipo());
        assertEquals(attesa.getDenominazione(), letta.getDenominazione());
        assertEquals(attesa.getIntervallo().getData(), letta.getIntervallo().getData());
        assertEquals(attesa.getIntervallo().getOraInizio(), letta.getIntervallo().getOraInizio());
        assertEquals(attesa.getIntervallo().getOraFine(), letta.getIntervallo().getOraFine());
        assertEquals(attesa.inSerie(), letta.inSerie());
    }

    /**
     * @brief UTC21.1 Test DepositoPrenotazioniJdbc – Lettura di un archivio senza prenotazioni
     *        (FI5.4).
     *
     * @par Test items
     * class DepositoPrenotazioniJdbc: caricaTutte
     * @par Input
     * aule e docenti salvati, nessuna prenotazione.
     * @par Oracle
     * lista vuota.
     */
    @Test
    public void testCaricaTutteArchivioVuoto() throws PersistenzaException {
        assertTrue(deposito.caricaTutte(aule, docenti).isEmpty());
    }

    /**
     * @brief UTC21.2 Test DepositoPrenotazioniJdbc – Inserimento e rilettura di una
     *        prenotazione singola (ED4.1).
     *
     * @par Test items
     * class DepositoPrenotazioniJdbc: inserisci, caricaTutte; class Prenotazione: getSerie,
     * getId, getAula, getDocente, getTipo, getDenominazione, getIntervallo, inSerie; class
     * Serie: getId; class Intervallo: getData, getOraInizio, getOraFine
     * @par Input
     * lista con la sola prenotazione singola.
     * @par Oracle
     * caricaTutte() restituisce una prenotazione con gli stessi dati, collegata agli stessi
     * oggetti aula e docente delle liste, senza serie; la tabella `serie` è vuota.
     */
    @Test
    public void testInserisciSingolaECaricaTutte() throws PersistenzaException {
        deposito.inserisci(Collections.singletonList(singola));

        List<Prenotazione> lette = deposito.caricaTutte(aule, docenti);

        assertEquals(1, lette.size());
        assertStessiDati(singola, lette.get(0));
        assertFalse(lette.get(0).getSerie().isPresent());
        assertEquals(0, DatabaseDiProva.conta(database, "serie"));
    }

    /**
     * @brief UTC21.3 Test DepositoPrenotazioniJdbc – Inserimento e rilettura di una serie
     *        (ED3.2).
     *
     * @par Test items
     * class DepositoPrenotazioniJdbc: inserisci, caricaTutte; class Prenotazione: getSerie,
     * getId, getAula, getDocente, getTipo, getDenominazione, getIntervallo, inSerie; class
     * Serie: getId, getDataTermine; class Intervallo: getData, getOraInizio, getOraFine
     * @par Input
     * le tre occorrenze della serie.
     * @par Oracle
     * tre prenotazioni con gli stessi dati; tutte riferiscono lo stesso oggetto Serie, con
     * l'identificativo e la data di termine salvati; una sola riga in `serie`.
     */
    @Test
    public void testInserisciSerieECaricaTutte() throws PersistenzaException {
        deposito.inserisci(occorrenze);

        List<Prenotazione> lette = deposito.caricaTutte(aule, docenti);

        assertEquals(3, lette.size());
        Serie letta = trova(lette, occorrenze.get(0).getId()).getSerie().get();
        assertEquals(serie.getId(), letta.getId());
        assertEquals(serie.getDataTermine(), letta.getDataTermine());
        for (Prenotazione occorrenza : occorrenze) {
            Prenotazione riletta = trova(lette, occorrenza.getId());
            assertStessiDati(occorrenza, riletta);
            assertSame(letta, riletta.getSerie().get());
        }
        assertEquals(1, DatabaseDiProva.conta(database, "serie"));
    }

    /**
     * @brief UTC21.4 Test DepositoPrenotazioniJdbc – Nuove occorrenze di una serie già salvata.
     *
     * @par Test items
     * class DepositoPrenotazioniJdbc: inserisci, caricaTutte; class Prenotazione: getSerie
     * @par Input
     * prime due occorrenze salvate, poi la terza in un secondo inserimento.
     * @par Oracle
     * tre prenotazioni che condividono lo stesso oggetto Serie e una sola riga in `serie`.
     */
    @Test
    public void testInserisciSerieGiaSalvata() throws PersistenzaException {
        deposito.inserisci(occorrenze.subList(0, 2));

        deposito.inserisci(occorrenze.subList(2, 3));

        List<Prenotazione> lette = deposito.caricaTutte(aule, docenti);
        assertEquals(3, lette.size());
        assertSame(lette.get(0).getSerie().get(), lette.get(1).getSerie().get());
        assertSame(lette.get(0).getSerie().get(), lette.get(2).getSerie().get());
        assertEquals(1, DatabaseDiProva.conta(database, "serie"));
    }

    /**
     * @brief UTC21.5 Test DepositoPrenotazioniJdbc – Tutto o niente: la lista contiene un
     *        elemento che il database rifiuta (NF9, FI3.12).
     *
     * @par Test items
     * class DepositoPrenotazioniJdbc: inserisci, caricaTutte; class Aula: costruttore; class
     * Prenotazione: costruttore; class Intervallo: costruttore
     * @par Input
     * le tre occorrenze della serie seguite da una quarta occorrenza su un'aula mai salvata
     * (simula un errore a metà salvataggio).
     * @par Oracle
     * PersistenzaException; nessuna prenotazione e nessuna serie sono salvate.
     */
    @Test
    public void testInserisciTuttoONiente() throws Exception {
        Aula nonSalvata = new Aula("E9-999", "Aula inesistente", "E9", 0, 10,
                EnumSet.noneOf(Dotazione.class));
        List<Prenotazione> lista = new ArrayList<>(occorrenze);
        lista.add(new Prenotazione(nonSalvata, esposito, TipoAttivita.ESAME, "Basi di dati",
                new Intervallo(LocalDate.of(2026, 12, 29), LocalTime.of(9, 0), LocalTime.of(10, 0)),
                serie));

        assertThrows(PersistenzaException.class, () -> deposito.inserisci(lista));

        assertTrue(deposito.caricaTutte(aule, docenti).isEmpty());
        assertEquals(0, DatabaseDiProva.conta(database, "serie"));
    }

    /**
     * @brief UTC21.6 Test DepositoPrenotazioniJdbc – Rilettura con un'aula assente dalla lista.
     *
     * @par Test items
     * class DepositoPrenotazioniJdbc: inserisci, caricaTutte
     * @par Input
     * prenotazione singola salvata su `E1-001`; lista delle aule con la sola `E2-010`.
     * @par Oracle
     * PersistenzaException.
     */
    @Test
    public void testCaricaTutteAulaAssente() throws PersistenzaException {
        deposito.inserisci(Collections.singletonList(singola));

        assertThrows(PersistenzaException.class,
                () -> deposito.caricaTutte(Collections.singletonList(aula2), docenti));
    }

    /**
     * @brief UTC21.7 Test DepositoPrenotazioniJdbc – Rilettura con un docente assente dalla
     *        lista.
     *
     * @par Test items
     * class DepositoPrenotazioniJdbc: inserisci, caricaTutte
     * @par Input
     * prenotazione singola di Rossi salvata; lista dei docenti con la sola Esposito.
     * @par Oracle
     * PersistenzaException.
     */
    @Test
    public void testCaricaTutteDocenteAssente() throws PersistenzaException {
        deposito.inserisci(Collections.singletonList(singola));

        assertThrows(PersistenzaException.class,
                () -> deposito.caricaTutte(aule, Collections.singletonList(esposito)));
    }

    /**
     * @brief UTC21.8 Test DepositoPrenotazioniJdbc – Rilettura di un tipo di attività
     *        sconosciuto.
     *
     * @par Test items
     * class DepositoPrenotazioniJdbc: inserisci, caricaTutte; class OperazioneSql: esegui
     * @par Input
     * prenotazione singola salvata, poi tipo cambiato in `GITA` direttamente nel database.
     * @par Oracle
     * PersistenzaException.
     */
    @Test
    public void testCaricaTutteTipoSconosciuto() throws PersistenzaException {
        deposito.inserisci(Collections.singletonList(singola));
        DatabaseDiProva.esegui(database, "UPDATE prenotazione SET tipo = 'GITA'");

        assertThrows(PersistenzaException.class, () -> deposito.caricaTutte(aule, docenti));
    }

    /**
     * @brief UTC21.9 Test DepositoPrenotazioniJdbc – Modifica di tutti i dati di una
     *        prenotazione singola (FI4.7).
     *
     * @par Test items
     * class DepositoPrenotazioniJdbc: inserisci, aggiorna, caricaTutte; class Prenotazione:
     * costruttore, getId, getAula, getDocente, getTipo, getDenominazione, getIntervallo,
     * inSerie; class Intervallo: costruttore, getData, getOraInizio, getOraFine; class Serie:
     * getId
     * @par Input
     * prenotazione singola salvata, poi aggiorna() con aula, docente, tipo, denominazione, data
     * e orari diversi.
     * @par Oracle
     * la prenotazione riletta ha i nuovi dati e lo stesso identificativo.
     */
    @Test
    public void testAggiorna() throws Exception {
        deposito.inserisci(Collections.singletonList(singola));
        Prenotazione modificata = new Prenotazione(singola.getId(), aula2, esposito,
                TipoAttivita.SEMINARIO, "Seminario di sicurezza",
                new Intervallo(LocalDate.of(2026, 12, 16), LocalTime.of(8, 30), LocalTime.of(18, 30)),
                null);

        deposito.aggiorna(modificata);

        List<Prenotazione> lette = deposito.caricaTutte(aule, docenti);
        assertEquals(1, lette.size());
        assertStessiDati(modificata, lette.get(0));
    }

    /**
     * @brief UTC21.10 Test DepositoPrenotazioniJdbc – La modifica di un'occorrenza non cambia
     *        la serie (FI4.9).
     *
     * @par Test items
     * class DepositoPrenotazioniJdbc: inserisci, aggiorna, caricaTutte; class Prenotazione:
     * costruttore, getId, getIntervallo, inSerie, getSerie; class Intervallo: costruttore,
     * getData, getOraInizio
     * @par Input
     * serie salvata; aggiorna() della seconda occorrenza con una candidata senza serie, con
     * data e orario diversi.
     * @par Oracle
     * l'occorrenza riletta ha i nuovi data e orario e appartiene ancora alla stessa serie delle
     * altre.
     */
    @Test
    public void testAggiornaOccorrenzaConservaLaSerie() throws Exception {
        deposito.inserisci(occorrenze);
        Prenotazione seconda = occorrenze.get(1);
        Prenotazione modificata = new Prenotazione(seconda.getId(), aula2, esposito,
                TipoAttivita.ESAME, "Basi di dati",
                new Intervallo(LocalDate.of(2026, 12, 23), LocalTime.of(10, 0), LocalTime.of(12, 0)),
                null);

        deposito.aggiorna(modificata);

        List<Prenotazione> lette = deposito.caricaTutte(aule, docenti);
        Prenotazione riletta = trova(lette, seconda.getId());
        assertEquals(LocalDate.of(2026, 12, 23), riletta.getIntervallo().getData());
        assertEquals(LocalTime.of(10, 0), riletta.getIntervallo().getOraInizio());
        assertTrue(riletta.inSerie());
        assertSame(trova(lette, occorrenze.get(0).getId()).getSerie().get(),
                riletta.getSerie().get());
    }

    /**
     * @brief UTC21.11 Test DepositoPrenotazioniJdbc – Cancellazione di una prenotazione singola
     *        (FI4.5).
     *
     * @par Test items
     * class DepositoPrenotazioniJdbc: inserisci, elimina, caricaTutte; class Prenotazione:
     * getId
     * @par Input
     * prenotazione singola e serie salvate; cancellazione della singola.
     * @par Oracle
     * restano le tre occorrenze e la riga della serie.
     */
    @Test
    public void testEliminaSingola() throws PersistenzaException {
        deposito.inserisci(Collections.singletonList(singola));
        deposito.inserisci(occorrenze);

        deposito.elimina(Collections.singletonList(singola));

        List<Prenotazione> lette = deposito.caricaTutte(aule, docenti);
        assertEquals(3, lette.size());
        assertNull(trova(lette, singola.getId()));
        assertEquals(1, DatabaseDiProva.conta(database, "serie"));
    }

    /**
     * @brief UTC21.12 Test DepositoPrenotazioniJdbc – Cancellazione di una parte della serie
     *        (FI4.6).
     *
     * @par Test items
     * class DepositoPrenotazioniJdbc: inserisci, elimina, caricaTutte; class Prenotazione:
     * inSerie
     * @par Input
     * serie salvata; cancellazione della seconda e della terza occorrenza.
     * @par Oracle
     * resta la prima occorrenza, ancora nella serie, e la riga della serie.
     */
    @Test
    public void testEliminaParteDellaSerie() throws PersistenzaException {
        deposito.inserisci(occorrenze);

        deposito.elimina(occorrenze.subList(1, 3));

        List<Prenotazione> lette = deposito.caricaTutte(aule, docenti);
        assertEquals(1, lette.size());
        assertEquals(occorrenze.get(0).getId(), lette.get(0).getId());
        assertTrue(lette.get(0).inSerie());
        assertEquals(1, DatabaseDiProva.conta(database, "serie"));
    }

    /**
     * @brief UTC21.13 Test DepositoPrenotazioniJdbc – Cancellazione di tutta la serie: la riga
     *        della serie è tolta.
     *
     * @par Test items
     * class DepositoPrenotazioniJdbc: inserisci, elimina, caricaTutte; class Prenotazione:
     * getId
     * @par Input
     * serie e prenotazione singola salvate; cancellazione delle tre occorrenze.
     * @par Oracle
     * resta la sola prenotazione singola e la tabella `serie` è vuota.
     */
    @Test
    public void testEliminaSerieIntera() throws PersistenzaException {
        deposito.inserisci(Collections.singletonList(singola));
        deposito.inserisci(occorrenze);

        deposito.elimina(occorrenze);

        List<Prenotazione> lette = deposito.caricaTutte(aule, docenti);
        assertEquals(1, lette.size());
        assertEquals(singola.getId(), lette.get(0).getId());
        assertEquals(0, DatabaseDiProva.conta(database, "serie"));
    }

    /**
     * @brief UTC21.14 Test DepositoPrenotazioniJdbc – Il database impedisce di eliminare
     *        un'aula con prenotazioni (NF7, seconda linea di difesa).
     *
     * @par Test items
     * class DepositoPrenotazioniJdbc: inserisci, caricaTutte; class DepositoAuleJdbc: elimina,
     * caricaTutte
     * @par Input
     * prenotazione singola su `E1-001`; DepositoAuleJdbc.elimina di `E1-001`.
     * @par Oracle
     * PersistenzaException; l'aula e la prenotazione sono ancora salvate.
     */
    @Test
    public void testEliminaAulaConPrenotazioni() throws PersistenzaException {
        deposito.inserisci(Collections.singletonList(singola));

        assertThrows(PersistenzaException.class, () -> depositoAule.elimina(aula1));

        assertEquals(2, depositoAule.caricaTutte().size());
        assertEquals(1, deposito.caricaTutte(aule, docenti).size());
    }

    /**
     * @brief UTC21.15 Test DepositoPrenotazioniJdbc – Il database impedisce di eliminare un
     *        docente con prenotazioni (NF7, seconda linea di difesa).
     *
     * @par Test items
     * class DepositoPrenotazioniJdbc: inserisci, caricaTutte; class DepositoDocentiJdbc:
     * elimina, caricaTutti
     * @par Input
     * serie di Esposito salvata; DepositoDocentiJdbc.elimina di Esposito.
     * @par Oracle
     * PersistenzaException; il docente e le occorrenze sono ancora salvati.
     */
    @Test
    public void testEliminaDocenteConPrenotazioni() throws PersistenzaException {
        deposito.inserisci(occorrenze);

        assertThrows(PersistenzaException.class, () -> depositoDocenti.elimina(esposito));

        assertEquals(2, depositoDocenti.caricaTutti().size());
        assertEquals(3, deposito.caricaTutte(aule, docenti).size());
    }
}
