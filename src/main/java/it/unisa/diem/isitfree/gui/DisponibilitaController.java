/**
 * @file DisponibilitaController.java
 * @brief Definisce la classe DisponibilitaController.
 * @author Martina Magliulo
 * @date 11 dicembre 2026
 * @version 1.2
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.CriteriAule;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.Intervallo;
import it.unisa.diem.isitfree.servizi.GestorePrenotazioni;
import it.unisa.diem.isitfree.util.Formati;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

/**
 * @brief Controller della schermata di ricerca delle aule disponibili (UC9, IU3.4).
 *
 * Raccoglie data, fascia oraria, capienza minima e dotazioni richieste,
 * costruisce Intervallo e CriteriAule e chiede le aule libere a
 * GestorePrenotazioni. Le regole su orari e capienza minima sono nelle classi
 * del dominio: il controller mostra solo l'errore ricevuto.
 *
 * @see GestorePrenotazioni
 * @see ModuloPrenotazioneController
 * @see PrenotazioniController
 */
public class DisponibilitaController {

    /** @brief Titolo dei risultati prima della prima ricerca. */
    private static final String TITOLO_ATTESA = "Nessuna ricerca eseguita";

    /** @brief Spiegazione dei risultati prima della prima ricerca. */
    private static final String TESTO_ATTESA = "Inserisci data e fascia oraria, poi premi Cerca.";

    /** @brief Titolo dei risultati quando nessuna aula è libera (UC9). */
    private static final String NESSUNA_AULA_DISPONIBILE = "Nessuna aula disponibile";

    /** @brief Spiegazione dei risultati quando nessuna aula è libera. */
    private static final String TESTO_NESSUNA_DISPONIBILE =
            "Nessuna aula libera soddisfa tutti i requisiti in questa fascia oraria.";

    /** @brief Titolo dei risultati quando i dati della ricerca non sono validi. */
    private static final String TITOLO_DATI_NON_VALIDI = "Ricerca non eseguita";

    /** @brief Spiegazione dei risultati quando i dati della ricerca non sono validi. */
    private static final String TESTO_DATI_NON_VALIDI = "Correggi i campi evidenziati e premi di nuovo Cerca.";

    /** @brief Icona dei risultati in attesa (orologio). */
    private static final String ICONA_ATTESA = "M2.5 12a9.5 9.5 0 1 0 19 0a9.5 9.5 0 1 0 -19 0M12 7v5l3 2";

    /** @brief Icona dei risultati vuoti (edificio). */
    private static final String ICONA_NESSUNA = "M5 21V4a1 1 0 0 1 1-1h12a1 1 0 0 1 1 1v17M3 21h18M15 12h.01";

    /** @brief Conteggio dei risultati al singolare. */
    private static final String UNA_LIBERA = "1 aula libera";

    /** @brief Fine del conteggio dei risultati al plurale. */
    private static final String LIBERE = " aule libere";

    /** @brief Testo della selezione vuota nel piede. */
    private static final String NESSUNA_SELEZIONE = "Seleziona un'aula per prenotarla.";

    /** @brief Prefisso del testo della selezione. */
    private static final String SELEZIONATA = "Selezionata: ";

    /** @brief Separatore tra le parti del testo. */
    private static final String PUNTO = " · ";

    /** @brief Spazio. */
    private static final String SPAZIO = " ";

    /** @brief Prefisso del piano nella colonna della posizione. */
    private static final String PIANO = "Piano ";

    /** @brief Unità della capienza. */
    private static final String POSTI = "posti";

    /** @brief Testo del pulsante di prenotazione in una riga. */
    private static final String PRENOTA = "Prenota";

    /** @brief Motivo di una data scritta in un formato non valido. */
    private static final String MOTIVO_DATA = "inserire una data nel formato gg/mm/aaaa";

    /** @brief Motivo di un orario scritto in un formato non valido. */
    private static final String MOTIVO_ORA = "inserire un orario nel formato hh:mm";

    /** @brief Motivo di una capienza minima che non è un numero intero (FI3.17). */
    private static final String MOTIVO_CAPIENZA = "inserire un numero intero maggiore di zero";

    /** @brief Nome del campo della data. */
    private static final String CAMPO_DATA = "data";
    /** @brief Nome del campo dell'ora di inizio. */
    private static final String CAMPO_ORA_INIZIO = "oraInizio";
    /** @brief Nome del campo dell'ora di fine. */
    private static final String CAMPO_ORA_FINE = "oraFine";
    /** @brief Nome del campo della capienza minima. */
    private static final String CAMPO_CAPIENZA_MINIMA = "capienzaMinima";

    private GestorePrenotazioni gestore;
    private ModuloPrenotazioneController modulo;

    /** @brief Finestra modale, mentre è aperta. */
    private Stage finestra;
    /** @brief Intervallo dell'ultima ricerca riuscita, usato da "Prenota". */
    private Intervallo intervalloCercato;
    /** @brief Caselle delle dotazioni richieste. */
    private final Map<Dotazione, CheckBox> caselle = new EnumMap<>(Dotazione.class);

    /** @brief Scheda della finestra. */
    @FXML
    private VBox scheda;
    /** @brief Data della ricerca. */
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
    /** @brief Riquadro della capienza minima con il suffisso "posti". */
    @FXML
    private HBox campoCapienza;
    /** @brief Capienza minima. */
    @FXML
    private TextField capienza;
    /** @brief Errore della capienza minima. */
    @FXML
    private Label erroreCapienza;
    /** @brief Pulsante "Cerca". */
    @FXML
    private Button cerca;
    /** @brief Caselle delle dotazioni richieste. */
    @FXML
    private FlowPane dotazioni;
    /** @brief Numero di aule libere trovate. */
    @FXML
    private Label conteggio;
    /** @brief Data e fascia oraria dell'ultima ricerca. */
    @FXML
    private Label fascia;
    /** @brief Riquadro della tabella dei risultati. */
    @FXML
    private VBox riquadroRisultati;
    /** @brief Aule libere trovate. */
    @FXML
    private TableView<Aula> risultati;
    /** @brief Colonna del codice. */
    @FXML
    private TableColumn<Aula, Aula> colonnaCodice;
    /** @brief Colonna del nome. */
    @FXML
    private TableColumn<Aula, Aula> colonnaNome;
    /** @brief Colonna della posizione. */
    @FXML
    private TableColumn<Aula, Aula> colonnaPosizione;
    /** @brief Colonna della capienza. */
    @FXML
    private TableColumn<Aula, Aula> colonnaCapienza;
    /** @brief Colonna della strumentazione. */
    @FXML
    private TableColumn<Aula, Aula> colonnaStrumentazione;
    /** @brief Colonna del pulsante "Prenota". */
    @FXML
    private TableColumn<Aula, Aula> colonnaAzioni;
    /** @brief Icona dei risultati vuoti. */
    @FXML
    private SVGPath iconaVuoto;
    /** @brief Titolo dei risultati vuoti. */
    @FXML
    private Label titoloVuoto;
    /** @brief Spiegazione dei risultati vuoti. */
    @FXML
    private Label testoVuoto;
    /** @brief Testo della selezione nel piede. */
    @FXML
    private Label infoSelezione;
    /** @brief Pulsante "Prenota aula". */
    @FXML
    private Button prenota;

    /**
     * @brief Prepara caselle delle dotazioni, selettore di data, orari e tabella dei risultati.
     *
     * Data e orari si scrivono come nel modulo di prenotazione
     * (InserimentoRapido): senza separatori, con l'ora di fine proposta
     * dopo l'ora di inizio.
     *
     * È chiamato da JavaFX dopo il caricamento del file FXML.
     */
    @FXML
    private void initialize() {
        Dialoghi.impostaData(data);
        InserimentoRapido.guidaOrari(oraInizio, oraFine);
        Dialoghi.arrotonda(riquadroRisultati, 8);
        for (Dotazione dotazione : Dotazione.values()) {
            dotazioni.getChildren().add(creaCasella(dotazione));
        }
        configuraTabella();
        mostraAttesa(TITOLO_ATTESA, TESTO_ATTESA);
    }

    /**
     * @brief Collega il controller alla logica applicativa e al modulo di prenotazione.
     *
     * @pre `gestore != null && modulo != null`
     *
     * @param[in] gestore Gestore delle prenotazioni.
     * @param[in] modulo Modulo di prenotazione da aprire con "Prenota", lo
     *                   stesso usato dalla sezione Prenotazioni.
     * @see PrenotazioniController#collega(GestorePrenotazioni, GestoreAule, GestoreDocenti)
     */
    public void collega(GestorePrenotazioni gestore, ModuloPrenotazioneController modulo) {
        this.gestore = gestore;
        this.modulo = modulo;
    }

    /**
     * @brief Cerca le aule libere con i dati inseriti e ne mostra l'elenco.
     *
     * Segnala nel campo corrispondente un orario incoerente (FI3.6), una
     * data trascorsa (FI3.13) o una capienza minima non valida (FI3.17). Se
     * nessuna aula è libera mostra il messaggio "Nessuna aula disponibile".
     *
     * @see GestorePrenotazioni#cercaAuleLibere(Intervallo, CriteriAule)
     * @see it.unisa.diem.isitfree.util.Formati#leggiOra(String)
     */
    @FXML
    public void onCerca() {
        if (gestore == null) {
            return;
        }
        Map<String, String> errori = new HashMap<>();
        LocalDate giorno = null;
        if (Dialoghi.dataNonValida(data)) {
            errori.put(CAMPO_DATA, MOTIVO_DATA);
        } else {
            giorno = Dialoghi.leggiData(data);
        }
        LocalTime inizio = leggiOra(oraInizio, CAMPO_ORA_INIZIO, errori);
        LocalTime fine = leggiOra(oraFine, CAMPO_ORA_FINE, errori);

        Intervallo intervallo = null;
        try {
            intervallo = new Intervallo(giorno, inizio, fine);
        } catch (DatiNonValidiException e) {
            aggiungiSeAssente(errori, e.getErrori());
        }
        CriteriAule criteri = new CriteriAule();
        String testoCapienza = capienza.getText() == null ? "" : capienza.getText().trim();
        if (!testoCapienza.isEmpty()) {
            Optional<Integer> minimo = Formati.leggiIntero(testoCapienza);
            if (!minimo.isPresent()) {
                errori.put(CAMPO_CAPIENZA_MINIMA, MOTIVO_CAPIENZA);
            } else {
                try {
                    criteri.setCapienzaMinima(minimo.get());
                } catch (DatiNonValidiException e) {
                    aggiungiSeAssente(errori, e.getErrori());
                }
            }
        }
        Set<Dotazione> richieste = dotazioniSpuntate();
        criteri.setDotazioni(richieste.isEmpty() ? null : richieste);

        if (errori.isEmpty()) {
            try {
                List<Aula> libere = gestore.cercaAuleLibere(intervallo, criteri);
                mostraErrori(Collections.<String, String>emptyMap());
                mostraRisultati(intervallo, libere);
                return;
            } catch (DatiNonValidiException e) {
                errori.putAll(e.getErrori());
            }
        }
        mostraErrori(errori);
        intervalloCercato = null;
        risultati.getItems().clear();
        conteggio.setText("");
        fascia.setText("");
        mostraAttesa(TITOLO_DATI_NON_VALIDI, TESTO_DATI_NON_VALIDI);
        aggiornaSelezione();
    }

    /**
     * @brief Avvia la prenotazione dell'aula selezionata nei risultati (FI3.3).
     *
     * Apre il modulo di prenotazione con aula, data e orari già compilati;
     * alla chiusura del modulo ripete la ricerca, perché l'aula potrebbe non
     * essere più libera.
     *
     * @see ModuloPrenotazioneController#nuovaDa(Aula, Intervallo)
     */
    @FXML
    public void onPrenota() {
        Aula aula = risultati.getSelectionModel().getSelectedItem();
        if (modulo == null || aula == null || intervalloCercato == null) {
            return;
        }
        modulo.nuovaDa(aula, intervalloCercato);
        onCerca();
    }

    /**
     * @brief Apre la finestra della ricerca, vuota, e attende che venga chiusa.
     *
     * @see PrenotazioniController#onCercaDisponibilita()
     */
    void apri() {
        data.setValue(null);
        data.getEditor().clear();
        InserimentoRapido.scriviOra(oraInizio, null);
        InserimentoRapido.scriviOra(oraFine, null);
        capienza.clear();
        for (CheckBox casella : caselle.values()) {
            casella.setSelected(false);
        }
        mostraErrori(Collections.<String, String>emptyMap());
        intervalloCercato = null;
        risultati.getItems().clear();
        conteggio.setText("");
        fascia.setText("");
        mostraAttesa(TITOLO_ATTESA, TESTO_ATTESA);
        aggiornaSelezione();
        finestra = Dialoghi.creaModale(scheda, this::onChiudi);
        finestra.setOnShown(e -> data.requestFocus());
        finestra.showAndWait();
        finestra = null;
    }

    /**
     * @brief Chiude la finestra della ricerca.
     */
    @FXML
    private void onChiudi() {
        if (finestra != null) {
            finestra.close();
        }
    }

    // ------------------------------------------------------------ parti private

    /**
     * @brief Mostra le aule libere trovate per un intervallo.
     *
     * @param[in] intervallo Intervallo cercato.
     * @param[in] libere Aule libere.
     */
    private void mostraRisultati(Intervallo intervallo, List<Aula> libere) {
        intervalloCercato = intervallo;
        Aula selezionata = risultati.getSelectionModel().getSelectedItem();
        risultati.getItems().setAll(libere);
        if (selezionata != null && libere.contains(selezionata)) {
            risultati.getSelectionModel().select(selezionata);
        } else {
            risultati.getSelectionModel().clearSelection();
        }
        conteggio.setText(libere.size() == 1 ? UNA_LIBERA : libere.size() + LIBERE);
        fascia.setText(Dialoghi.giornoBreve(intervallo.getData()) + SPAZIO + Formati.data(intervallo.getData())
                + PUNTO + Dialoghi.orario(intervallo));
        iconaVuoto.setContent(ICONA_NESSUNA);
        titoloVuoto.setText(NESSUNA_AULA_DISPONIBILE);
        testoVuoto.setText(TESTO_NESSUNA_DISPONIBILE);
        aggiornaSelezione();
    }

    /**
     * @brief Mostra al posto dei risultati un messaggio di attesa o di dati da correggere.
     *
     * @param[in] titoloMessaggio Titolo del messaggio.
     * @param[in] testo Spiegazione.
     */
    private void mostraAttesa(String titoloMessaggio, String testo) {
        iconaVuoto.setContent(ICONA_ATTESA);
        titoloVuoto.setText(titoloMessaggio);
        testoVuoto.setText(testo);
    }

    /**
     * @brief Mostra gli errori sotto i campi; con una mappa vuota li toglie.
     *
     * @param[in] errori Campi errati e motivi.
     */
    private void mostraErrori(Map<String, String> errori) {
        Dialoghi.segnaCampo(data, erroreData, null, errori.get(CAMPO_DATA));
        Dialoghi.segnaCampo(oraInizio, erroreOraInizio, null, errori.get(CAMPO_ORA_INIZIO));
        Dialoghi.segnaCampo(oraFine, erroreOraFine, null, errori.get(CAMPO_ORA_FINE));
        Dialoghi.segnaCampo(campoCapienza, erroreCapienza, null, errori.get(CAMPO_CAPIENZA_MINIMA));
        if (finestra != null) {
            finestra.sizeToScene();
        }
    }

    /**
     * @brief Aggiorna il testo della selezione e lo stato del pulsante "Prenota aula".
     */
    private void aggiornaSelezione() {
        Aula aula = risultati.getSelectionModel().getSelectedItem();
        infoSelezione.setText(aula == null ? NESSUNA_SELEZIONE
                : SELEZIONATA + aula.getCodice() + PUNTO + aula.getNome());
        prenota.setDisable(aula == null);
    }

    /**
     * @brief Aggiunge degli errori a quelli già trovati, senza sostituire quelli di conversione.
     *
     * @param[in,out] errori Errori già trovati.
     * @param[in] nuovi Errori da aggiungere.
     */
    private static void aggiungiSeAssente(Map<String, String> errori, Map<String, String> nuovi) {
        for (Map.Entry<String, String> errore : nuovi.entrySet()) {
            if (!errori.containsKey(errore.getKey())) {
                errori.put(errore.getKey(), errore.getValue());
            }
        }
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
     * @brief Restituisce le dotazioni spuntate.
     *
     * @return Insieme, eventualmente vuoto, delle dotazioni richieste.
     */
    private Set<Dotazione> dotazioniSpuntate() {
        Set<Dotazione> spuntate = EnumSet.noneOf(Dotazione.class);
        for (Map.Entry<Dotazione, CheckBox> voce : caselle.entrySet()) {
            if (voce.getValue().isSelected()) {
                spuntate.add(voce.getKey());
            }
        }
        return spuntate;
    }

    /**
     * @brief Crea la casella compatta di una dotazione (casella, icona, nome).
     *
     * @param[in] dotazione Dotazione della casella.
     * @return La casella.
     */
    private HBox creaCasella(Dotazione dotazione) {
        final CheckBox casella = new CheckBox();
        caselle.put(dotazione, casella);
        final HBox riquadro = new HBox(casella, Dialoghi.iconaDotazione(dotazione),
                new Label(dotazione.getEtichetta()));
        riquadro.getStyleClass().addAll("casella-dotazione", "compatta");
        riquadro.setOnMouseClicked(e -> {
            if (!casella.isHover()) {
                casella.setSelected(!casella.isSelected());
            }
        });
        casella.selectedProperty().addListener((o, prima, ora) -> {
            riquadro.getStyleClass().remove("selezionata");
            if (ora) {
                riquadro.getStyleClass().add("selezionata");
            }
        });
        return riquadro;
    }

    /**
     * @brief Imposta le colonne della tabella dei risultati, il doppio clic e la selezione.
     */
    private void configuraTabella() {
        risultati.getSelectionModel().selectedItemProperty().addListener((o, prima, ora) -> aggiornaSelezione());
        risultati.setRowFactory(t -> {
            final TableRow<Aula> riga = new TableRow<>();
            riga.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !riga.isEmpty()) {
                    onPrenota();
                }
            });
            return riga;
        });
        impostaColonna(colonnaCodice, aula -> Dialoghi.chipCodice(aula.getCodice()));
        impostaColonna(colonnaNome, aula -> {
            Label nome = new Label(aula.getNome());
            nome.getStyleClass().add("testo-selezionabile");
            return nome;
        });
        impostaColonna(colonnaPosizione, aula -> new Label(aula.getEdificio() + PUNTO + PIANO + aula.getPiano()));
        impostaColonna(colonnaCapienza, aula -> {
            Label numero = new Label(String.valueOf(aula.getCapienza()));
            numero.getStyleClass().add("medio");
            Label unita = new Label(POSTI);
            unita.getStyleClass().add("posti");
            HBox valore = new HBox(5, numero, unita);
            valore.setAlignment(Pos.BASELINE_RIGHT);
            valore.setMaxHeight(Region.USE_PREF_SIZE);
            return valore;
        }, "cella-destra");
        impostaColonna(colonnaStrumentazione, aula -> Dialoghi.iconeStrumentazione(aula.getDotazioni()),
                "cella-senza-bordo");
        impostaColonna(colonnaAzioni, aula -> {
            Button bottone = Dialoghi.pulsante(PRENOTA, "bottone", "bottone-piccolo");
            bottone.setFocusTraversable(false);
            bottone.setOnAction(e -> {
                risultati.getSelectionModel().select(aula);
                onPrenota();
            });
            return bottone;
        }, "cella-azioni");
    }

    /**
     * @brief Imposta il contenuto delle celle di una colonna a partire dall'aula della riga.
     *
     * @param[in,out] colonna Colonna da impostare.
     * @param[in] grafica Funzione che dà il contenuto della cella.
     * @param[in] classi Classi di stile aggiuntive delle celle.
     */
    private static void impostaColonna(TableColumn<Aula, Aula> colonna, final Function<Aula, Node> grafica,
            final String... classi) {
        colonna.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        colonna.setCellFactory(c -> {
            TableCell<Aula, Aula> cella = new TableCell<Aula, Aula>() {
                @Override
                protected void updateItem(Aula aula, boolean vuota) {
                    super.updateItem(aula, vuota);
                    setText(null);
                    setGraphic(vuota || aula == null ? null : grafica.apply(aula));
                }
            };
            cella.getStyleClass().addAll(classi);
            return cella;
        });
    }
}
