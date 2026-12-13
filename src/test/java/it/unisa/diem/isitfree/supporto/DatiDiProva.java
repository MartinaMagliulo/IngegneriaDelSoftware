/**
 * @file DatiDiProva.java
 * @brief Definisce la classe di supporto ai test DatiDiProva.
 * @author Daniele Iannone
 * @date 13 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.supporto;

import it.unisa.diem.isitfree.dominio.Archivio;
import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.Edificio;
import it.unisa.diem.isitfree.dominio.Intervallo;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.dominio.Serie;
import it.unisa.diem.isitfree.dominio.TipoAttivita;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * @brief Dati e orologio comuni ai test: edifici, aule, docenti, intervalli e un archivio di esempio.
 *
 * Tutti i test che dipendono dal momento attuale usano l'orologio fermo
 * OROLOGIO, che segna mercoledì 9 dicembre 2026 alle 09:00 (ora di Roma):
 * così i risultati non dipendono dal giorno in cui i test sono eseguiti.
 * Gli intervalli «futuri» e «passati» sono calcolati rispetto a questo
 * istante.
 *
 * I metodi di fabbrica restituiscono ogni volta oggetti nuovi, così i test
 * non si influenzano a vicenda. I dati sono validi: se un costruttore del
 * dominio li rifiutasse, l'errore sarebbe nei dati di prova e il metodo
 * solleva `IllegalStateException`.
 *
 * La classe può essere usata anche dai test di integrazione e dal launcher
 * di anteprima dell'interfaccia grafica. Non può essere istanziata.
 *
 * @see DepositoAuleInMemoria
 * @see DepositoDocentiInMemoria
 * @see DepositoPrenotazioniInMemoria
 * @see PostaFinta
 */
public final class DatiDiProva {

    /** @brief Fuso orario dell'orologio di prova. */
    public static final ZoneId FUSO = ZoneId.of("Europe/Rome");

    /** @brief Momento attuale dei test: mercoledì 09/12/2026 ore 09:00. */
    public static final LocalDateTime ADESSO = LocalDateTime.of(2026, 12, 9, 9, 0);

    /** @brief Data odierna dei test: mercoledì 09/12/2026. */
    public static final LocalDate OGGI = ADESSO.toLocalDate();

    /** @brief Orologio fermo su ADESSO, nel fuso FUSO. */
    public static final Clock OROLOGIO = Clock.fixed(ADESSO.atZone(FUSO).toInstant(), FUSO);

    /** @brief Denominazione usata dalle prenotazioni create senza indicarla. */
    public static final String DENOMINAZIONE = "Ingegneria del Software";

    /** @brief Messaggio dell'eccezione per dati di prova rifiutati dal dominio. */
    private static final String MESSAGGIO_DATI_NON_VALIDI = "Dati di prova non validi: ";

    /**
     * @brief Costruzione di un oggetto del dominio che può rifiutare i dati.
     *
     * @param <T> Tipo dell'oggetto costruito.
     */
    private interface Costruzione<T> {

        /**
         * @brief Costruisce l'oggetto.
         * @return L'oggetto costruito.
         * @throws DatiNonValidiException se i dati sono rifiutati.
         */
        T esegui() throws DatiNonValidiException;
    }

    /**
     * @brief Costruttore privato: la classe non deve essere istanziata.
     */
    private DatiDiProva() {
        throw new UnsupportedOperationException("Classe di utilità: non istanziabile");
    }

    /**
     * @brief Esegue una costruzione che, con dati di prova validi, non può fallire.
     *
     * @param <T> Tipo dell'oggetto costruito.
     * @param[in] costruzione Costruzione da eseguire.
     * @return L'oggetto costruito.
     * @throws IllegalStateException se il dominio rifiuta i dati di prova.
     */
    private static <T> T valido(Costruzione<T> costruzione) {
        try {
            return costruzione.esegui();
        } catch (DatiNonValidiException e) {
            throw new IllegalStateException(MESSAGGIO_DATI_NON_VALIDI + e.getErrori(), e);
        }
    }

    // ------------------------------------------------------------------ aule

    /**
     * @brief Crea un'aula.
     *
     * @param[in] codice Codice dell'aula.
     * @param[in] nome Nome dell'aula.
     * @param[in] edificio Edificio.
     * @param[in] piano Piano.
     * @param[in] capienza Numero di posti, maggiore di zero.
     * @param[in] dotazioni Dotazioni dell'aula (anche nessuna).
     * @return L'aula creata.
     */
    public static Aula aula(String codice, String nome, String edificio, int piano, int capienza,
            Dotazione... dotazioni) {
        Set<Dotazione> insieme = EnumSet.noneOf(Dotazione.class);
        insieme.addAll(Arrays.asList(dotazioni));
        return valido(() -> new Aula(codice, nome, edificio, piano, capienza, insieme));
    }

    /**
     * @brief Aula Magna: E2-001, edificio E2, piano 0, 300 posti, proiettore e impianto audio.
     * @return Una nuova aula.
     */
    public static Aula aulaMagna() {
        return aula("E2-001", "Aula Magna", "E2", 0, 300, Dotazione.PROIETTORE,
                Dotazione.IMPIANTO_AUDIO);
    }

    /**
     * @brief Laboratorio: E1-105, edificio E1, piano 1, 40 posti, computer, proiettore e prese.
     * @return Una nuova aula.
     */
    public static Aula laboratorio() {
        return aula("E1-105", "Laboratorio di Informatica", "E1", 1, 40, Dotazione.COMPUTER,
                Dotazione.PROIETTORE, Dotazione.PRESE_ELETTRICHE);
    }

    /**
     * @brief Aula seminari: F3-012, edificio F3, piano -1, 30 posti, lavagna interattiva.
     * @return Una nuova aula.
     */
    public static Aula aulaSeminari() {
        return aula("F3-012", "Aula Seminari", "F3", -1, 30, Dotazione.LAVAGNA_INTERATTIVA);
    }

    // --------------------------------------------------------------- edifici

    /**
     * @brief Edifici registrati dei test: E1 (piani da -1 a 2), E2 (da -1 a 1), F3 (da -1 a 1), G1 (da -2 a 2).
     *
     * Comprendono gli edifici delle aule di prova e l'edificio G1, che non
     * ha aule, usato dai test di inserimento.
     *
     * @return Un nuovo elenco modificabile, ordinato per codice.
     */
    public static List<Edificio> edifici() {
        return new ArrayList<>(Arrays.asList(new Edificio("E1", 4, -1), new Edificio("E2", 3, -1),
                new Edificio("F3", 3, -1), new Edificio("G1", 5, -2)));
    }

    // --------------------------------------------------------------- docenti

    /**
     * @brief Crea un docente.
     *
     * @param[in] email Indirizzo e-mail valido.
     * @param[in] nome Nome.
     * @param[in] cognome Cognome.
     * @return Il docente creato.
     */
    public static Docente docente(String email, String nome, String cognome) {
        return valido(() -> new Docente(email, nome, cognome));
    }

    /**
     * @brief Mario Rossi, mario.rossi@unisa.it.
     * @return Un nuovo docente.
     */
    public static Docente rossi() {
        return docente("mario.rossi@unisa.it", "Mario", "Rossi");
    }

    /**
     * @brief Anna Bianchi, anna.bianchi@unisa.it.
     * @return Un nuovo docente.
     */
    public static Docente bianchi() {
        return docente("anna.bianchi@unisa.it", "Anna", "Bianchi");
    }

    /**
     * @brief Luca Verdi, luca.verdi@unisa.it.
     * @return Un nuovo docente.
     */
    public static Docente verdi() {
        return docente("luca.verdi@unisa.it", "Luca", "Verdi");
    }

    // ------------------------------------------------------------- intervalli

    /**
     * @brief Crea un intervallo.
     *
     * @param[in] data Giorno.
     * @param[in] inizio Ora di inizio nel formato "hh:mm".
     * @param[in] fine Ora di fine nel formato "hh:mm", successiva all'inizio.
     * @return L'intervallo creato.
     */
    public static Intervallo intervallo(LocalDate data, String inizio, String fine) {
        return valido(() -> new Intervallo(data, LocalTime.parse(inizio), LocalTime.parse(fine)));
    }

    /**
     * @brief Crea un intervallo in un giorno successivo a OGGI.
     *
     * @param[in] giorni Numero di giorni dopo OGGI (es. 5 per lunedì 14/12/2026).
     * @param[in] inizio Ora di inizio nel formato "hh:mm".
     * @param[in] fine Ora di fine nel formato "hh:mm".
     * @return L'intervallo creato.
     */
    public static Intervallo futuro(int giorni, String inizio, String fine) {
        return intervallo(OGGI.plusDays(giorni), inizio, fine);
    }

    /**
     * @brief Crea un intervallo in un giorno precedente a OGGI.
     *
     * @param[in] giorni Numero di giorni prima di OGGI (es. 2 per lunedì 07/12/2026).
     * @param[in] inizio Ora di inizio nel formato "hh:mm".
     * @param[in] fine Ora di fine nel formato "hh:mm".
     * @return L'intervallo creato.
     */
    public static Intervallo passato(int giorni, String inizio, String fine) {
        return intervallo(OGGI.minusDays(giorni), inizio, fine);
    }

    /**
     * @brief Crea un intervallo nella data OGGI.
     *
     * @param[in] inizio Ora di inizio nel formato "hh:mm" ("09:00" coincide con ADESSO).
     * @param[in] fine Ora di fine nel formato "hh:mm".
     * @return L'intervallo creato.
     */
    public static Intervallo oggi(String inizio, String fine) {
        return intervallo(OGGI, inizio, fine);
    }

    // ----------------------------------------------------------- prenotazioni

    /**
     * @brief Crea una serie con la data di termine indicata.
     *
     * @param[in] dataTermine Data di termine, non `null`.
     * @return La serie creata.
     */
    public static Serie serie(LocalDate dataTermine) {
        return valido(() -> new Serie(dataTermine));
    }

    /**
     * @brief Crea una prenotazione.
     *
     * @param[in] aula Aula prenotata.
     * @param[in] docente Docente responsabile.
     * @param[in] tipo Tipo di attività.
     * @param[in] denominazione Denominazione non vuota.
     * @param[in] intervallo Data e fascia oraria.
     * @param[in] serie Serie di appartenenza, oppure `null`.
     * @return La prenotazione creata.
     */
    public static Prenotazione prenotazione(Aula aula, Docente docente, TipoAttivita tipo,
            String denominazione, Intervallo intervallo, Serie serie) {
        return valido(() -> new Prenotazione(aula, docente, tipo, denominazione, intervallo, serie));
    }

    /**
     * @brief Crea una prenotazione singola di una lezione di DENOMINAZIONE.
     *
     * @param[in] aula Aula prenotata.
     * @param[in] docente Docente responsabile.
     * @param[in] intervallo Data e fascia oraria.
     * @return La prenotazione creata.
     */
    public static Prenotazione prenotazione(Aula aula, Docente docente, Intervallo intervallo) {
        return prenotazione(aula, docente, TipoAttivita.LEZIONE, DENOMINAZIONE, intervallo, null);
    }

    /**
     * @brief Crea le occorrenze settimanali di una lezione di DENOMINAZIONE, collegate alla stessa serie.
     *
     * @param[in] aula Aula prenotata.
     * @param[in] docente Docente responsabile.
     * @param[in] primo Intervallo della prima occorrenza.
     * @param[in] dataTermine Data di termine, non precedente alla data di `primo`.
     * @return Le occorrenze, in ordine di data.
     */
    public static List<Prenotazione> occorrenze(Aula aula, Docente docente, Intervallo primo,
            LocalDate dataTermine) {
        Serie serie = serie(dataTermine);
        List<Prenotazione> occorrenze = new ArrayList<>();
        for (LocalDate data : serie.dateOccorrenze(primo.getData())) {
            occorrenze.add(prenotazione(aula, docente, TipoAttivita.LEZIONE, DENOMINAZIONE,
                    primo.conData(data), serie));
        }
        return occorrenze;
    }

    // -------------------------------------------------------------- archivio

    /**
     * @brief Crea un archivio vuoto.
     * @return Un nuovo archivio senza dati.
     */
    public static Archivio archivioVuoto() {
        return new Archivio(new ArrayList<Aula>(), new ArrayList<Docente>(),
                new ArrayList<Prenotazione>());
    }

    /**
     * @brief Crea un archivio di esempio con dati passati e futuri.
     *
     * Contiene le aule aulaMagna(), laboratorio() e aulaSeminari(), i docenti
     * rossi(), bianchi() e verdi() e queste prenotazioni:
     * - Rossi, Aula Magna, lunedì 14/12/2026 09:00-11:00, Lezione «Ingegneria del Software»;
     * - Bianchi, Laboratorio, giovedì 10/12/2026 14:00-16:00, Lezione «Basi di Dati»;
     * - Verdi, Aula Magna, lunedì 07/12/2026 09:00-11:00 (passata), Esame «Analisi Matematica I»;
     * - Rossi, Laboratorio, serie di lunedì 14/12, 21/12 e 28/12/2026 11:00-13:00,
     *   Lezione «Ingegneria del Software».
     *
     * @return Un nuovo archivio.
     */
    public static Archivio archivioDiEsempio() {
        Aula magna = aulaMagna();
        Aula laboratorio = laboratorio();
        Aula seminari = aulaSeminari();
        Docente rossi = rossi();
        Docente bianchi = bianchi();
        Docente verdi = verdi();
        List<Prenotazione> prenotazioni = new ArrayList<>();
        prenotazioni.add(prenotazione(magna, rossi, futuro(5, "09:00", "11:00")));
        prenotazioni.add(prenotazione(laboratorio, bianchi, TipoAttivita.LEZIONE, "Basi di Dati",
                futuro(1, "14:00", "16:00"), null));
        prenotazioni.add(prenotazione(magna, verdi, TipoAttivita.ESAME, "Analisi Matematica I",
                passato(2, "09:00", "11:00"), null));
        prenotazioni.addAll(occorrenze(laboratorio, rossi, futuro(5, "11:00", "13:00"),
                OGGI.plusDays(19)));
        return new Archivio(Arrays.asList(magna, laboratorio, seminari),
                Arrays.asList(rossi, bianchi, verdi), prenotazioni);
    }
}
