/**
 * @file ModuloPrenotazioneController.java
 * @brief Definisce la classe ModuloPrenotazioneController.
 * @author Martina Magliulo
 * @date 14 dicembre 2026
 * @version 1.4
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.CriteriAule;
import it.unisa.diem.isitfree.dominio.CriteriDocenti;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Intervallo;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.dominio.Serie;
import it.unisa.diem.isitfree.dominio.TipoAttivita;
import it.unisa.diem.isitfree.notifiche.InvioPreparato;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import it.unisa.diem.isitfree.servizi.ConflittoException;
import it.unisa.diem.isitfree.servizi.GestoreAule;
import it.unisa.diem.isitfree.servizi.GestoreDocenti;
import it.unisa.diem.isitfree.servizi.GestorePrenotazioni;
import it.unisa.diem.isitfree.servizi.OperazioneNonConsentitaException;
import it.unisa.diem.isitfree.util.Formati;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

/**
 * @brief Controller del modulo di inserimento e modifica di una prenotazione (UC10, UC13, IU3.1).
 *
 * È aperto da due punti, l'elenco delle prenotazioni e la ricerca delle aule
 * disponibili (FI3.3), ma il percorso di inserimento è uno solo. Costruisce
 * l'Intervallo con data e orari digitati, chiama GestorePrenotazioni e mostra
 * l'esito: campo errato e motivo (IU2.2), prenotazioni in conflitto (IU3.3),
 * errore di salvataggio, oppure conferma della registrazione.
 *
 * Usa i gestori di aule e docenti solo per riempire gli elenchi di scelta.
 *
 * Il gestore salva la prenotazione e restituisce le e-mail da inviare: il
 * modulo si chiude subito e le e-mail partono in sottofondo con
 * Dialoghi#inviaInSottofondo(InvioPreparato), senza bloccare l'Operatore.
 *
 * @see GestorePrenotazioni
 * @see PrenotazioniController
 * @see DisponibilitaController
 */
public class ModuloPrenotazioneController {

    /** @brief Titolo del modulo di inserimento. */
    private static final String TITOLO_NUOVA = "Nuova prenotazione";

    /** @brief Titolo del modulo di modifica. */
    private static final String TITOLO_MODIFICA = "Modifica prenotazione";

    /** @brief Pulsante di conferma del modulo di inserimento. */
    private static final String PULSANTE_NUOVA = "Aggiungi prenotazione";

    /** @brief Pulsante di conferma del modulo di modifica. */
    private static final String PULSANTE_MODIFICA = "Salva modifiche";

    /** @brief Titolo del riquadro d'errore del modulo di inserimento. */
    private static final String ERRORE_NUOVA = "Impossibile aggiungere la prenotazione";

    /** @brief Titolo del riquadro d'errore del modulo di modifica. */
    private static final String ERRORE_MODIFICA = "Impossibile salvare le modifiche";

    /** @brief Titolo del riquadro dei conflitti quando è occupata solo l'aula. */
    private static final String CONFLITTO_AULA = "L'aula è già occupata";

    /** @brief Titolo del riquadro dei conflitti quando è impegnato solo il docente. */
    private static final String CONFLITTO_DOCENTE = "Il docente è già impegnato";

    /** @brief Titolo del riquadro dei conflitti quando sono occupati aula e docente. */
    private static final String CONFLITTO_ENTRAMBI = "Aula e docente già occupati";

    /** @brief Testo del riquadro dei conflitti con una sola prenotazione in conflitto. */
    private static final String SOVRAPPOSTA_UNA = "La fascia oraria si sovrappone a questa prenotazione:";

    /** @brief Testo del riquadro dei conflitti con più prenotazioni in conflitto. */
    private static final String SOVRAPPOSTA_PIU = "La fascia oraria si sovrappone a queste prenotazioni:";

    /** @brief Etichetta di un conflitto sull'aula. */
    private static final String ETICHETTA_AULA_OCCUPATA = "Aula";

    /** @brief Etichetta di un conflitto sul docente. */
    private static final String ETICHETTA_DOCENTE_IMPEGNATO = "Docente";

    /** @brief Numero massimo di conflitti elencati. */
    private static final int MASSIMO_CONFLITTI = 6;

    /** @brief Testo dei conflitti non elencati (es. "e altre 3"). */
    private static final String E_ALTRE = "e altre ";

    /** @brief Icona dell'intestazione del modulo di inserimento (calendario con +). */
    private static final String ICONA_NUOVA = "M5 4.5h14a2 2 0 0 1 2 2V19a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6.5"
            + "a2 2 0 0 1 2-2zM3 9.5h18M8 2.5v4M16 2.5v4M12 12.5v5M9.5 15h5";

    /** @brief Icona dell'intestazione del modulo di modifica (matita). */
    private static final String ICONA_MODIFICA = "M16 3.5a2.1 2.1 0 0 1 3 3L8 17.5l-4 1 1-4zM14 20h7";

    /** @brief Titolo dell'avviso dopo l'inserimento di una prenotazione singola. */
    private static final String PRENOTAZIONE_AGGIUNTA = "Prenotazione aggiunta";

    /** @brief Titolo dell'avviso dopo l'inserimento di una serie. */
    private static final String SERIE_AGGIUNTA = "Prenotazioni settimanali aggiunte";

    /** @brief Titolo dell'avviso dopo una modifica. */
    private static final String MODIFICHE_SALVATE = "Modifiche salvate";

    /** @brief Inizio del testo dell'avviso di una serie, prima del giorno della settimana. */
    private static final String OGNI = "ogni ";

    /** @brief Parola prima della data della prima occorrenza. */
    private static final String DAL = ", dal ";

    /** @brief Parola prima della data dell'ultima occorrenza. */
    private static final String AL = " al ";

    /** @brief Fine dell'avviso dopo una modifica. */
    private static final String AGGIORNATA = ": la prenotazione è stata aggiornata.";

    /** @brief Separatore tra le parti del testo. */
    private static final String PUNTO = " · ";

    /** @brief Spazio. */
    private static final String SPAZIO = " ";

    /** @brief Motivo di una data scritta in un formato non valido. */
    private static final String MOTIVO_DATA = "inserire una data nel formato gg/mm/aaaa";

    /** @brief Motivo di un orario scritto in un formato non valido. */
    private static final String MOTIVO_ORA = "inserire un orario nel formato hh:mm";

    /** @brief Testo dell'elenco dei docenti quando nessuno corrisponde a quanto scritto. */
    private static final String NESSUN_DOCENTE = "Nessun docente trovato";

    /** @brief Giorno feriale usato solo per controllare gli altri campi quando l'intervallo non è valido. */
    private static final LocalDate DATA_DI_PROVA = LocalDate.of(2026, 12, 14);

    /** @brief Ora di inizio usata solo per controllare gli altri campi quando l'intervallo non è valido. */
    private static final LocalTime INIZIO_DI_PROVA = LocalTime.of(8, 0);

    /** @brief Ora di fine usata solo per controllare gli altri campi quando l'intervallo non è valido. */
    private static final LocalTime FINE_DI_PROVA = LocalTime.of(9, 0);

    /** @brief Nome del campo dell'aula. */
    private static final String CAMPO_AULA = "aula";
    /** @brief Nome del campo del docente. */
    private static final String CAMPO_DOCENTE = "docente";
    /** @brief Nome del campo del tipo di attività. */
    private static final String CAMPO_TIPO = "tipo";
    /** @brief Nome del campo della denominazione. */
    private static final String CAMPO_DENOMINAZIONE = "denominazione";
    /** @brief Nome del campo della data. */
    private static final String CAMPO_DATA = "data";
    /** @brief Nome del campo dell'ora di inizio. */
    private static final String CAMPO_ORA_INIZIO = "oraInizio";
    /** @brief Nome del campo dell'ora di fine. */
    private static final String CAMPO_ORA_FINE = "oraFine";
    /** @brief Nome del campo della data di termine. */
    private static final String CAMPO_DATA_TERMINE = "dataTermine";

    /** @brief Etichette visibili dei campi, per nome del campo, nell'ordine del modulo. */
    private static final Map<String, String> ETICHETTE = creaEtichette();

    private GestorePrenotazioni gestore;
    private GestoreAule gestoreAule;
    private GestoreDocenti gestoreDocenti;
    private Prenotazione prenotazioneInModifica;

    /** @brief Tutti i docenti selezionabili; l'elenco `docente` ne mostra quelli che corrispondono alla ricerca. */
    private final ObservableList<Docente> docenti = FXCollections.observableArrayList();

    /** @brief Finestra modale del modulo, mentre è aperto. */
    private Stage finestra;
    /** @brief `true` se nell'ultima apertura una prenotazione è stata registrata. */
    private boolean registrata;

    /** @brief Scheda del modulo. */
    @FXML
    private VBox scheda;
    /** @brief Disegno dell'icona dell'intestazione. */
    @FXML
    private SVGPath iconaIntestazione;
    /** @brief Titolo del modulo. */
    @FXML
    private Label titolo;
    /** @brief Descrizione del modulo di inserimento. */
    @FXML
    private HBox descrizioneNuova;
    /** @brief Descrizione del modulo di modifica (data, orario e aula originali). */
    @FXML
    private Label descrizioneModifica;
    /** @brief Riquadro d'errore. */
    @FXML
    private HBox banner;
    /** @brief Titolo del riquadro d'errore. */
    @FXML
    private Label titoloBanner;
    /** @brief Testo del riquadro d'errore. */
    @FXML
    private Label testoBanner;
    /** @brief Elenco delle prenotazioni in conflitto (IU3.3). */
    @FXML
    private VBox elencoConflitti;
    /** @brief Aula da prenotare. */
    @FXML
    private ComboBox<Aula> aula;
    /** @brief Errore dell'aula. */
    @FXML
    private Label erroreAula;
    /** @brief Docente responsabile: si sceglie dall'elenco o scrivendo parte del nome o del cognome. */
    @FXML
    private ComboBox<Docente> docente;
    /** @brief Errore del docente. */
    @FXML
    private Label erroreDocente;
    /** @brief Tipo di attività. */
    @FXML
    private ComboBox<TipoAttivita> tipo;
    /** @brief Errore del tipo di attività. */
    @FXML
    private Label erroreTipo;
    /** @brief Denominazione dell'attività. */
    @FXML
    private TextField denominazione;
    /** @brief Errore della denominazione. */
    @FXML
    private Label erroreDenominazione;
    /** @brief Data. */
    @FXML
    private DatePicker data;
    /** @brief Errore della data. */
    @FXML
    private Label erroreData;
    /** @brief Ora di inizio: si scrive (es. "9", "930") o si sceglie tra gli orari proposti. */
    @FXML
    private ComboBox<String> oraInizio;
    /** @brief Errore dell'ora di inizio. */
    @FXML
    private Label erroreOraInizio;
    /** @brief Ora di fine: proposta dopo l'inizio, si scrive o si sceglie tra gli orari successivi. */
    @FXML
    private ComboBox<String> oraFine;
    /** @brief Errore dell'ora di fine. */
    @FXML
    private Label erroreOraFine;
    /** @brief Sezione della ricorrenza, solo per una nuova prenotazione. */
    @FXML
    private VBox sezioneRicorrenza;
    /** @brief Riquadro cliccabile dell'opzione di ricorrenza. */
    @FXML
    private HBox opzioneRicorrenza;
    /** @brief Ricorrenza settimanale (IU3.2). */
    @FXML
    private CheckBox ricorrente;
    /** @brief Riga della data di termine, visibile con la ricorrenza. */
    @FXML
    private GridPane grigliaTermine;
    /** @brief Data di termine della ricorrenza. */
    @FXML
    private DatePicker dataTermine;
    /** @brief Errore della data di termine. */
    @FXML
    private Label erroreDataTermine;
    /** @brief Suggerimento della data di termine. */
    @FXML
    private Label aiutoTermine;
    /** @brief Nota per la modifica di un'occorrenza di una serie. */
    @FXML
    private HBox notaSerie;
    /** @brief Pulsante di conferma. */
    @FXML
    private Button conferma;
    /** @brief Disegno dell'icona del pulsante di conferma. */
    @FXML
    private SVGPath iconaConferma;

    /**
     * @brief Prepara elenchi di scelta, selettori di data, orari e opzione di ricorrenza.
     *
     * Il docente si cerca scrivendo parte del nome o del cognome; data e
     * orari si scrivono senza separatori, e l'ora di fine è proposta dopo
     * l'ora di inizio (InserimentoRapido).
     *
     * È chiamato da JavaFX dopo il caricamento del file FXML.
     */
    @FXML
    private void initialize() {
        Dialoghi.descriviScelte(aula, a -> a.getCodice() + PUNTO + a.getNome(), null);
        Dialoghi.descriviScelte(docente, ModuloPrenotazioneController::descriviDocente, null);
        InserimentoRapido.cercaScrivendo(docente, docenti, ModuloPrenotazioneController::descriviDocente,
                NESSUN_DOCENTE);
        Dialoghi.descriviScelte(tipo, TipoAttivita::getEtichetta, null);
        tipo.getItems().setAll(TipoAttivita.values());
        Dialoghi.impostaData(data);
        Dialoghi.impostaData(dataTermine);
        InserimentoRapido.guidaOrari(oraInizio, oraFine);
        ricorrente.selectedProperty().addListener((o, prima, ora) -> {
            opzioneRicorrenza.getStyleClass().remove("selezionata");
            if (ora) {
                opzioneRicorrenza.getStyleClass().add("selezionata");
            }
            Dialoghi.mostra(grigliaTermine, ora);
            ridimensiona();
        });
        opzioneRicorrenza.setOnMouseClicked(e -> {
            if (!ricorrente.isHover()) {
                ricorrente.setSelected(!ricorrente.isSelected());
            }
        });
    }

    /**
     * @brief Collega il controller alla logica applicativa.
     *
     * @pre I tre gestori non sono `null`.
     *
     * @param[in] gestore Gestore delle prenotazioni.
     * @param[in] gestoreAule Gestore da cui leggere le aule selezionabili.
     * @param[in] gestoreDocenti Gestore da cui leggere i docenti selezionabili.
     * @see PrenotazioniController#collega(GestorePrenotazioni, GestoreAule, GestoreDocenti)
     */
    public void collega(GestorePrenotazioni gestore, GestoreAule gestoreAule,
            GestoreDocenti gestoreDocenti) {
        this.gestore = gestore;
        this.gestoreAule = gestoreAule;
        this.gestoreDocenti = gestoreDocenti;
    }

    /**
     * @brief Apre il modulo vuoto per inserire una nuova prenotazione.
     *
     * Il modulo è una finestra modale: il metodo ritorna quando l'Operatore
     * lo ha chiuso, con una conferma andata a buon fine o con un annullamento.
     *
     * @see #nuovaDa(Aula, Intervallo)
     * @see #onConferma()
     */
    public void nuova() {
        preparaNuova();
        apri(aula);
    }

    /**
     * @brief Apre il modulo con aula, data e orari già compilati (FI3.3).
     *
     * È usato dalla ricerca delle aule disponibili (UC9, punto di estensione
     * "Prenotazione aula"). Il metodo ritorna quando l'Operatore ha chiuso il
     * modulo.
     *
     * @pre `aula != null && intervallo != null`
     *
     * @param[in] aula Aula selezionata tra quelle libere.
     * @param[in] intervallo Data e fascia oraria della ricerca.
     * @see DisponibilitaController#onPrenota()
     * @see #onConferma()
     */
    public void nuovaDa(Aula aula, Intervallo intervallo) {
        preparaNuova();
        if (!this.aula.getItems().contains(aula)) {
            this.aula.getItems().add(aula);
        }
        this.aula.setValue(aula);
        scriviIntervallo(intervallo);
        apri(docente);
    }

    /**
     * @brief Apre il modulo con i dati di una prenotazione esistente, per modificarla.
     *
     * La ricorrenza non è modificabile: la modifica riguarda solo la
     * prenotazione indicata (FI4.9). "Salva modifiche" resta disattivato
     * finché i campi sono quelli della prenotazione, così non si invia
     * un'e-mail per una modifica che non cambia nulla. Il metodo ritorna
     * quando l'Operatore ha chiuso il modulo.
     *
     * @pre `prenotazione != null` ed è modificabile secondo
     *      GestorePrenotazioni#modificabile(Prenotazione).
     *
     * @param[in] prenotazione Prenotazione da modificare.
     * @see GestorePrenotazioni#modificabile(Prenotazione)
     * @see #onConferma()
     */
    public void modifica(Prenotazione prenotazione) {
        prenotazioneInModifica = prenotazione;
        prepara();
        titolo.setText(TITOLO_MODIFICA);
        iconaIntestazione.setContent(ICONA_MODIFICA);
        Dialoghi.mostra(descrizioneNuova, false);
        Dialoghi.mostra(descrizioneModifica, true);
        descrizioneModifica.setText(descrivi(prenotazione.getAula(), prenotazione.getIntervallo()));
        if (!aula.getItems().contains(prenotazione.getAula())) {
            aula.getItems().add(prenotazione.getAula());
        }
        if (!docenti.contains(prenotazione.getDocente())) {
            docenti.add(prenotazione.getDocente());
        }
        aula.setValue(prenotazione.getAula());
        docente.setValue(prenotazione.getDocente());
        tipo.setValue(prenotazione.getTipo());
        denominazione.setText(prenotazione.getDenominazione());
        scriviIntervallo(prenotazione.getIntervallo());
        Dialoghi.mostra(sezioneRicorrenza, false);
        Dialoghi.mostra(notaSerie, prenotazione.inSerie());
        conferma.setText(PULSANTE_MODIFICA);
        iconaConferma.setContent(Dialoghi.ICONA_SPUNTA);
        Dialoghi.confermaSoloConModifiche(conferma, aula.valueProperty(), docente.valueProperty(),
                tipo.valueProperty(), denominazione.textProperty(), data.getEditor().textProperty(),
                oraInizio.getEditor().textProperty(), oraFine.getEditor().textProperty());
        apri(denominazione);
    }

    /**
     * @brief Registra i dati del modulo.
     *
     * Chiama `inserisci`, `inserisciSerie` (se è attiva la ricorrenza
     * settimanale, IU3.2) o `modifica` del gestore. Con dati non validi
     * mostra campo e motivo; con un conflitto mostra le prenotazioni in
     * conflitto, con aula o docente, data e orario (IU3.3, FI3.18); con un
     * errore di salvataggio mostra il messaggio (FI5.8). In questi casi il
     * modulo resta aperto. Se tutto riesce chiude il modulo e fa partire in
     * sottofondo l'invio dell'e-mail: l'Operatore può continuare a lavorare
     * e l'esito compare in basso a destra.
     *
     * Data e orari sono letti con it.unisa.diem.isitfree.util.Formati, dopo
     * aver completato gli orari scritti in fretta (es. "9" diventa 09:00): un
     * testo non leggibile è segnalato nel campo come gli errori del dominio.
     * Se l'intervallo non si può costruire, gli altri campi sono controllati
     * con le regole di Prenotazione e il gestore non è chiamato.
     *
     * @see GestorePrenotazioni#inserisci
     * @see GestorePrenotazioni#inserisciSerie
     * @see GestorePrenotazioni#modifica
     * @see Dialoghi#inviaInSottofondo(InvioPreparato)
     */
    @FXML
    public void onConferma() {
        if (gestore == null) {
            return;
        }
        Map<String, String> conversione = new LinkedHashMap<>();
        LocalDate giorno = leggiData(data, CAMPO_DATA, conversione);
        LocalTime inizio = leggiOra(oraInizio, CAMPO_ORA_INIZIO, conversione);
        LocalTime fine = leggiOra(oraFine, CAMPO_ORA_FINE, conversione);
        final boolean serie = prenotazioneInModifica == null && ricorrente.isSelected();
        final LocalDate termine = serie ? leggiData(dataTermine, CAMPO_DATA_TERMINE, conversione) : null;

        Intervallo intervallo = null;
        Map<String, String> errori = new HashMap<>();
        try {
            intervallo = new Intervallo(giorno, inizio, fine);
        } catch (DatiNonValidiException e) {
            errori.putAll(e.getErrori());
        }
        if (intervallo == null || !conversione.isEmpty()) {
            errori.putAll(controllaAltriCampi());
            if (serie && termine == null) {
                errori.putAll(controllaTermine());
            }
            errori.putAll(conversione);
            mostraErrori(ordina(errori));
            return;
        }

        Aula sceltaAula = aula.getValue();
        Docente sceltoDocente = docente.getValue();
        TipoAttivita sceltoTipo = tipo.getValue();
        String testo = denominazione.getText();
        Prenotazione originale = prenotazioneInModifica;
        InvioPreparato invio;
        try {
            if (originale != null) {
                invio = gestore.modifica(originale, sceltaAula, sceltoDocente, sceltoTipo, testo, intervallo);
            } else if (serie) {
                invio = gestore.inserisciSerie(sceltaAula, sceltoDocente, sceltoTipo, testo, intervallo, termine);
            } else {
                invio = gestore.inserisci(sceltaAula, sceltoDocente, sceltoTipo, testo, intervallo);
            }
        } catch (Exception e) {
            // anche gli errori imprevisti sono mostrati all'Operatore, non solo quelli dei contratti
            fallita(e, sceltaAula, sceltoDocente);
            return;
        }
        riuscita(invio, sceltaAula, intervallo, serie ? termine : null);
    }

    /**
     * @brief Chiude il modulo senza registrare nulla.
     *
     * @see #onConferma()
     */
    @FXML
    public void onAnnulla() {
        registrata = false;
        chiudi();
    }

    /**
     * @brief Dice se nell'ultima apertura del modulo una prenotazione è stata registrata.
     *
     * @return `true` se l'Operatore ha confermato con successo.
     */
    boolean haRegistrato() {
        return registrata;
    }

    // ------------------------------------------------------------ parti private

    /**
     * @brief Prepara il modulo per una nuova prenotazione.
     */
    private void preparaNuova() {
        prenotazioneInModifica = null;
        prepara();
        titolo.setText(TITOLO_NUOVA);
        iconaIntestazione.setContent(ICONA_NUOVA);
        Dialoghi.mostra(descrizioneNuova, true);
        Dialoghi.mostra(descrizioneModifica, false);
        Dialoghi.mostra(sezioneRicorrenza, true);
        Dialoghi.mostra(notaSerie, false);
        conferma.setText(PULSANTE_NUOVA);
        iconaConferma.setContent(Dialoghi.ICONA_PIU);
    }

    /**
     * @brief Svuota il modulo, rilegge aule e docenti, toglie gli errori rimasti e riattiva la conferma.
     */
    private void prepara() {
        registrata = false;
        Dialoghi.confermaSempre(conferma);
        if (gestoreAule != null && gestoreDocenti != null) {
            aula.getItems().setAll(gestoreAule.cerca(new CriteriAule()));
            docenti.setAll(gestoreDocenti.cerca(new CriteriDocenti()));
        }
        InserimentoRapido.azzeraRicerca(docente);
        aula.setValue(null);
        docente.setValue(null);
        docente.getEditor().clear();
        tipo.setValue(null);
        denominazione.clear();
        data.setValue(null);
        data.getEditor().clear();
        InserimentoRapido.scriviOra(oraInizio, null);
        InserimentoRapido.scriviOra(oraFine, null);
        ricorrente.setSelected(false);
        dataTermine.setValue(null);
        dataTermine.getEditor().clear();
        mostraErrori(Collections.<String, String>emptyMap());
    }

    /**
     * @brief Scrive data e orari di un intervallo nei campi del modulo.
     *
     * @param[in] intervallo Intervallo da scrivere.
     */
    private void scriviIntervallo(Intervallo intervallo) {
        data.setValue(intervallo.getData());
        data.getEditor().setText(Formati.data(intervallo.getData()));
        InserimentoRapido.scriviOra(oraInizio, Formati.ora(intervallo.getOraInizio()));
        InserimentoRapido.scriviOra(oraFine, Formati.ora(intervallo.getOraFine()));
    }

    /**
     * @brief Mostra il modulo in una finestra modale e attende che venga chiuso.
     *
     * @param[in] primo Campo che riceve il cursore all'apertura.
     */
    private void apri(final Region primo) {
        finestra = Dialoghi.creaModale(scheda, this::onAnnulla);
        finestra.setOnShown(e -> primo.requestFocus());
        finestra.showAndWait();
        finestra = null;
    }

    /**
     * @brief Chiude la finestra del modulo, se è aperta.
     */
    private void chiudi() {
        if (finestra != null) {
            finestra.close();
        }
    }

    /**
     * @brief Conclude una registrazione riuscita: chiude il modulo, conferma e fa partire le e-mail in sottofondo.
     *
     * @param[in] invio E-mail da inviare, restituite dal gestore.
     * @param[in] sceltaAula Aula prenotata.
     * @param[in] intervallo Data e fascia oraria (della prima occorrenza, per una serie).
     * @param[in] termine Data di termine di una serie, oppure `null`.
     */
    private void riuscita(InvioPreparato invio, Aula sceltaAula, Intervallo intervallo, LocalDate termine) {
        boolean modificata = prenotazioneInModifica != null;
        registrata = true;
        chiudi();
        if (modificata) {
            Dialoghi.avviso(MODIFICHE_SALVATE, descrivi(sceltaAula, intervallo) + AGGIORNATA);
        } else if (termine != null) {
            Dialoghi.avviso(SERIE_AGGIUNTA, sceltaAula.getCodice() + PUNTO + OGNI
                    + Dialoghi.giorno(intervallo.getData()).toLowerCase() + SPAZIO
                    + Dialoghi.orario(intervallo) + DAL + Formati.data(intervallo.getData())
                    + AL + Formati.data(ultimaOccorrenza(intervallo.getData(), termine)) + ".");
        } else {
            Dialoghi.avviso(PRENOTAZIONE_AGGIUNTA, descrivi(sceltaAula, intervallo) + ".");
        }
        Dialoghi.inviaInSottofondo(invio);
    }

    /**
     * @brief Mostra nel modulo l'errore ricevuto dal gestore; il modulo resta aperto.
     *
     * @param[in] causa Eccezione sollevata dal gestore.
     * @param[in] sceltaAula Aula scelta, per riconoscere i conflitti sull'aula.
     * @param[in] sceltoDocente Docente scelto, per riconoscere i conflitti sul docente.
     */
    private void fallita(Throwable causa, Aula sceltaAula, Docente sceltoDocente) {
        if (causa instanceof DatiNonValidiException) {
            mostraErrori(ordina(((DatiNonValidiException) causa).getErrori()));
        } else if (causa instanceof ConflittoException) {
            mostraConflitti(((ConflittoException) causa).getConflitti(), sceltaAula, sceltoDocente);
        } else if (causa instanceof PersistenzaException || causa instanceof OperazioneNonConsentitaException) {
            mostraMessaggio(causa.getMessage());
        } else {
            Dialoghi.erroreImprevisto(causa);
        }
    }

    /**
     * @brief Legge una data da un selettore e registra il motivo se il testo non è una data.
     *
     * @param[in] selettore Selettore da leggere.
     * @param[in] campo Nome del campo.
     * @param[in,out] errori Errori di conversione.
     * @return La data, oppure `null` se il campo è vuoto o non valido.
     */
    private static LocalDate leggiData(DatePicker selettore, String campo, Map<String, String> errori) {
        if (Dialoghi.dataNonValida(selettore)) {
            errori.put(campo, MOTIVO_DATA);
            return null;
        }
        return Dialoghi.leggiData(selettore);
    }

    /**
     * @brief Legge un orario da un campo e registra il motivo se il testo non è un orario.
     *
     * Un orario scritto in fretta (es. "9" o "930") è prima completato nel
     * campo (InserimentoRapido#testoOra(ComboBox)).
     *
     * @param[in,out] campo Campo da leggere.
     * @param[in] nome Nome del campo.
     * @param[in,out] errori Errori di conversione.
     * @return L'orario, oppure `null` se il campo è vuoto o non valido.
     */
    private static LocalTime leggiOra(ComboBox<String> campo, String nome, Map<String, String> errori) {
        String testo = InserimentoRapido.testoOra(campo);
        if (testo == null || testo.trim().isEmpty()) {
            return null;
        }
        Optional<LocalTime> ora = Formati.leggiOra(testo);
        if (!ora.isPresent()) {
            errori.put(nome, MOTIVO_ORA);
            return null;
        }
        return ora.get();
    }

    /**
     * @brief Controlla aula, docente, tipo e denominazione con le regole di Prenotazione.
     *
     * Costruisce una prenotazione di prova, che non viene salvata, con un
     * intervallo valido al posto di quello del modulo.
     *
     * @return Gli errori dei quattro campi; vuota se sono validi.
     */
    private Map<String, String> controllaAltriCampi() {
        try {
            Intervallo prova = new Intervallo(DATA_DI_PROVA, INIZIO_DI_PROVA, FINE_DI_PROVA);
            new Prenotazione(aula.getValue(), docente.getValue(), tipo.getValue(), denominazione.getText(), prova, null);
            return Collections.emptyMap();
        } catch (DatiNonValidiException e) {
            return e.getErrori();
        }
    }

    /**
     * @brief Controlla la data di termine con le regole di Serie.
     *
     * @return L'errore della data di termine; vuota se è valida.
     */
    private Map<String, String> controllaTermine() {
        try {
            new Serie(Dialoghi.leggiData(dataTermine));
            return Collections.emptyMap();
        } catch (DatiNonValidiException e) {
            return e.getErrori();
        }
    }

    /**
     * @brief Calcola la data dell'ultima occorrenza di una serie, per l'avviso di conferma.
     *
     * @param[in] prima Data della prima occorrenza.
     * @param[in] termine Data di termine.
     * @return L'ultima data della serie, oppure `termine` se il calcolo non riesce.
     */
    private static LocalDate ultimaOccorrenza(LocalDate prima, LocalDate termine) {
        try {
            List<LocalDate> date = new Serie(termine).dateOccorrenze(prima);
            return date.get(date.size() - 1);
        } catch (DatiNonValidiException | IllegalArgumentException e) {
            return termine;
        }
    }

    /**
     * @brief Mostra gli errori sotto i campi e nel riquadro d'errore (IU2.2).
     *
     * Con una mappa vuota toglie tutti gli errori.
     *
     * @param[in] errori Campi errati e motivi, nell'ordine del modulo.
     */
    private void mostraErrori(Map<String, String> errori) {
        Dialoghi.segnaCampo(aula, erroreAula, null, errori.get(CAMPO_AULA));
        Dialoghi.segnaCampo(docente, erroreDocente, null, errori.get(CAMPO_DOCENTE));
        Dialoghi.segnaCampo(tipo, erroreTipo, null, errori.get(CAMPO_TIPO));
        Dialoghi.segnaCampo(denominazione, erroreDenominazione, null, errori.get(CAMPO_DENOMINAZIONE));
        Dialoghi.segnaCampo(data, erroreData, null, errori.get(CAMPO_DATA));
        Dialoghi.segnaCampo(oraInizio, erroreOraInizio, null, errori.get(CAMPO_ORA_INIZIO));
        Dialoghi.segnaCampo(oraFine, erroreOraFine, null, errori.get(CAMPO_ORA_FINE));
        Dialoghi.segnaCampo(dataTermine, erroreDataTermine, aiutoTermine, errori.get(CAMPO_DATA_TERMINE));
        Dialoghi.mostra(elencoConflitti, false);
        if (errori.isEmpty()) {
            Dialoghi.mostra(banner, false);
        } else {
            titoloBanner.setText(prenotazioneInModifica != null ? ERRORE_MODIFICA : ERRORE_NUOVA);
            testoBanner.setText(Dialoghi.testoErrori(errori, ETICHETTE));
            Dialoghi.mostra(testoBanner, true);
            Dialoghi.mostra(banner, true);
            campo(errori.keySet().iterator().next()).requestFocus();
        }
        ridimensiona();
    }

    /**
     * @brief Mostra le prenotazioni in conflitto, indicando se riguardano l'aula o il docente (IU3.3).
     *
     * @param[in] conflitti Prenotazioni in conflitto.
     * @param[in] sceltaAula Aula scelta nel modulo.
     * @param[in] sceltoDocente Docente scelto nel modulo.
     */
    private void mostraConflitti(List<Prenotazione> conflitti, Aula sceltaAula, Docente sceltoDocente) {
        mostraErrori(Collections.<String, String>emptyMap());
        boolean suAula = false;
        boolean suDocente = false;
        elencoConflitti.getChildren().clear();
        for (int i = 0; i < conflitti.size(); i++) {
            Prenotazione c = conflitti.get(i);
            boolean aulaOccupata = c.getAula().equals(sceltaAula);
            boolean docenteImpegnato = c.getDocente().equals(sceltoDocente);
            suAula |= aulaOccupata;
            suDocente |= docenteImpegnato;
            if (i < MASSIMO_CONFLITTI) {
                elencoConflitti.getChildren().add(voceConflitto(c, aulaOccupata, docenteImpegnato));
            }
        }
        if (conflitti.size() > MASSIMO_CONFLITTI) {
            Label altre = new Label(E_ALTRE + (conflitti.size() - MASSIMO_CONFLITTI));
            altre.getStyleClass().add("testo-banner");
            elencoConflitti.getChildren().add(altre);
        }
        titoloBanner.setText(suAula && suDocente ? CONFLITTO_ENTRAMBI
                : (suDocente ? CONFLITTO_DOCENTE : CONFLITTO_AULA));
        testoBanner.setText(conflitti.size() == 1 ? SOVRAPPOSTA_UNA : SOVRAPPOSTA_PIU);
        Dialoghi.mostra(testoBanner, true);
        Dialoghi.mostra(elencoConflitti, true);
        Dialoghi.mostra(banner, true);
        ridimensiona();
    }

    /**
     * @brief Crea la riga di una prenotazione in conflitto: chi è occupato, data, orario, aula, docente.
     *
     * @param[in] c Prenotazione in conflitto.
     * @param[in] aulaOccupata `true` se il conflitto riguarda l'aula.
     * @param[in] docenteImpegnato `true` se il conflitto riguarda il docente.
     * @return La riga.
     */
    private static HBox voceConflitto(Prenotazione c, boolean aulaOccupata, boolean docenteImpegnato) {
        HBox voce = new HBox();
        voce.getStyleClass().add("voce-conflitto");
        if (aulaOccupata) {
            voce.getChildren().add(etichettaConflitto(ETICHETTA_AULA_OCCUPATA));
        }
        if (docenteImpegnato) {
            voce.getChildren().add(etichettaConflitto(ETICHETTA_DOCENTE_IMPEGNATO));
        }
        Intervallo i = c.getIntervallo();
        Label testo = new Label(Dialoghi.giornoBreve(i.getData()) + SPAZIO + Formati.data(i.getData()) + PUNTO
                + Dialoghi.orario(i) + PUNTO + c.getAula().getCodice() + PUNTO
                + c.getDocente().getCognome() + SPAZIO + c.getDocente().getNome() + PUNTO + c.getDenominazione());
        testo.setWrapText(true);
        testo.setMinWidth(0);
        voce.getChildren().add(testo);
        return voce;
    }

    /**
     * @brief Crea l'etichetta che dice se un conflitto riguarda l'aula o il docente.
     *
     * @param[in] testo Testo dell'etichetta.
     * @return L'etichetta.
     */
    private static Label etichettaConflitto(String testo) {
        Label etichetta = new Label(testo);
        etichetta.getStyleClass().add("etichetta-conflitto");
        etichetta.setMinWidth(Region.USE_PREF_SIZE);
        return etichetta;
    }

    /**
     * @brief Mostra nel riquadro d'errore il messaggio di un salvataggio non riuscito o non consentito.
     *
     * @param[in] messaggio Messaggio dell'eccezione.
     */
    private void mostraMessaggio(String messaggio) {
        mostraErrori(Collections.<String, String>emptyMap());
        titoloBanner.setText(prenotazioneInModifica != null ? ERRORE_MODIFICA : ERRORE_NUOVA);
        testoBanner.setText(messaggio);
        Dialoghi.mostra(testoBanner, true);
        Dialoghi.mostra(banner, true);
        ridimensiona();
    }

    /**
     * @brief Restituisce il campo del modulo che corrisponde al nome di un campo del dominio.
     *
     * @param[in] nome Nome del campo.
     * @return Il campo, oppure la denominazione se il nome non è tra quelli del modulo.
     */
    private Region campo(String nome) {
        Map<String, Region> campi = new HashMap<>();
        campi.put(CAMPO_AULA, aula);
        campi.put(CAMPO_DOCENTE, docente);
        campi.put(CAMPO_TIPO, tipo);
        campi.put(CAMPO_DENOMINAZIONE, denominazione);
        campi.put(CAMPO_DATA, data);
        campi.put(CAMPO_ORA_INIZIO, oraInizio);
        campi.put(CAMPO_ORA_FINE, oraFine);
        campi.put(CAMPO_DATA_TERMINE, dataTermine);
        Region trovato = campi.get(nome);
        return trovato != null ? trovato : denominazione;
    }

    /**
     * @brief Riordina gli errori secondo l'ordine dei campi nel modulo.
     *
     * @param[in] errori Errori ricevuti.
     * @return Gli stessi errori, nell'ordine dei campi, poi gli altri.
     */
    private static Map<String, String> ordina(Map<String, String> errori) {
        Map<String, String> ordinati = new LinkedHashMap<>();
        for (String campo : ETICHETTE.keySet()) {
            if (errori.containsKey(campo)) {
                ordinati.put(campo, errori.get(campo));
            }
        }
        for (Map.Entry<String, String> errore : errori.entrySet()) {
            if (!ordinati.containsKey(errore.getKey())) {
                ordinati.put(errore.getKey(), errore.getValue());
            }
        }
        return ordinati;
    }

    /**
     * @brief Adatta l'altezza della finestra al contenuto.
     */
    private void ridimensiona() {
        if (finestra != null) {
            finestra.sizeToScene();
        }
    }

    /**
     * @brief Descrive brevemente aula, data e orario (es. "E1-101 · Lun 15/12/2026 · 09:00–11:00").
     *
     * @param[in] scelta Aula.
     * @param[in] intervallo Data e fascia oraria.
     * @return Il testo.
     */
    private static String descrivi(Aula scelta, Intervallo intervallo) {
        return scelta.getCodice() + PUNTO + Dialoghi.giornoBreve(intervallo.getData()) + SPAZIO
                + Formati.data(intervallo.getData()) + PUNTO + Dialoghi.orario(intervallo);
    }

    /**
     * @brief Descrive un docente nell'elenco di scelta e nel campo di ricerca (es. "Rossi Mario").
     *
     * @param[in] d Docente.
     * @return Cognome e nome.
     */
    private static String descriviDocente(Docente d) {
        return d.getCognome() + SPAZIO + d.getNome();
    }

    /**
     * @brief Prepara le etichette visibili dei campi, nell'ordine del modulo.
     *
     * @return Mappa non modificabile: nome del campo -> etichetta.
     */
    private static Map<String, String> creaEtichette() {
        Map<String, String> etichette = new LinkedHashMap<>();
        List<String> nomi = Arrays.asList(CAMPO_AULA, CAMPO_DOCENTE, CAMPO_TIPO, CAMPO_DENOMINAZIONE,
                CAMPO_DATA, CAMPO_ORA_INIZIO, CAMPO_ORA_FINE, CAMPO_DATA_TERMINE);
        List<String> testi = Arrays.asList("Aula", "Docente", "Tipo di attività", "Denominazione",
                "Data", "Ora di inizio", "Ora di fine", "Data di termine");
        for (int i = 0; i < nomi.size(); i++) {
            etichette.put(nomi.get(i), testi.get(i));
        }
        return Collections.unmodifiableMap(etichette);
    }
}
