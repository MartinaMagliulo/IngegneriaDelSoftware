/**
 * @file CalendarioController.java
 * @brief Definisce la classe CalendarioController.
 * @author Martina Magliulo
 * @date 11 dicembre 2026
 * @version 1.3
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.FiltroPrenotazioni;
import it.unisa.diem.isitfree.dominio.Intervallo;
import it.unisa.diem.isitfree.dominio.PeriodoIndisponibilita;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.dominio.Serie;
import it.unisa.diem.isitfree.dominio.Settimana;
import it.unisa.diem.isitfree.dominio.TipoAttivita;
import it.unisa.diem.isitfree.servizi.GestorePrenotazioni;
import it.unisa.diem.isitfree.util.Formati;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;

/**
 * @brief Controller della vista calendario settimanale delle prenotazioni (UC15, IU1.8).
 *
 * Disegna le prenotazioni di una settimana, da lunedì a domenica, ciascuna
 * nel giorno e nella fascia oraria in cui si svolge (FI4.12). I calcoli sulle
 * date sono affidati a it.unisa.diem.isitfree.dominio.Settimana; il
 * controller disegna soltanto.
 *
 * Oltre alla settimana, la vista mostra un giorno alla volta con una colonna
 * per aula ("giorno per aula"), che si apre con un clic sul nome del giorno.
 * La legenda nasconde e mostra i tipi di attività. Il clic su una
 * prenotazione la seleziona (FI4.14) e apre accanto al blocco una scheda con
 * i dati e i comandi Modifica ed Elimina.
 *
 * @see GestorePrenotazioni
 * @see Settimana
 * @see FiltroPrenotazioni
 * @see PrenotazioniController
 */
public class CalendarioController {

    /** @brief Larghezza della colonna con le ore, a sinistra della griglia. */
    private static final double LARGHEZZA_ORE = 56;

    /** @brief Altezza di un'ora nella griglia. */
    private static final double ALTEZZA_ORA = 52;

    /** @brief Margine sopra la prima riga, perché l'etichetta della prima ora non sia tagliata. */
    private static final double MARGINE_ALTO = 10;

    /** @brief Margine sotto l'ultima riga. */
    private static final double MARGINE_BASSO = 12;

    /** @brief Spazio tra un blocco e il bordo della colonna del giorno. */
    private static final double SPAZIO_BLOCCO = 3;

    /** @brief Spazio tra due corsie affiancate. */
    private static final double SPAZIO_CORSIE = 2;

    /** @brief Spostamento verticale dell'etichetta di un'ora rispetto alla sua riga. */
    private static final double SPOSTAMENTO_ETICHETTA = 8;

    /** @brief Distanza dell'etichetta di un'ora dal bordo sinistro. */
    private static final double RIENTRO_ETICHETTA = 10;

    /** @brief Prima ora mostrata, se nessuna prenotazione inizia prima. */
    private static final int PRIMA_ORA = 8;

    /** @brief Ultima ora mostrata, se nessuna prenotazione finisce dopo. */
    private static final int ULTIMA_ORA = 20;

    /** @brief Minuti in un'ora. */
    private static final double MINUTI_ORA = 60;

    /** @brief Altezza sotto la quale un blocco mostra solo due righe di testo. */
    private static final double ALTEZZA_BLOCCO_COMPLETO = 50;

    /** @brief Altezza dalla quale un blocco del giorno per aula mostra anche il docente. */
    private static final double ALTEZZA_BLOCCO_CON_DOCENTE = 66;

    /** @brief Altezza minima di un blocco. */
    private static final double ALTEZZA_MINIMA_BLOCCO = 18;

    /** @brief Raggio degli angoli dei blocchi. */
    private static final double RAGGIO_BLOCCO = 6;

    /** @brief Larghezza minima di una corsia: oltre, le prenotazioni finiscono nel riquadro "+N altre". */
    private static final double LARGHEZZA_MINIMA_CORSIA = 80;

    /** @brief Larghezza minima della colonna di un'aula: oltre, la griglia scorre in orizzontale. */
    private static final double LARGHEZZA_MINIMA_AULA = 130;

    /** @brief Altezza del riquadro "+N altre". */
    private static final double ALTEZZA_ALTRE = 20;

    /** @brief Larghezza della scheda di una prenotazione. */
    private static final double LARGHEZZA_SCHEDA = 320;

    /** @brief Larghezza dell'elenco delle prenotazioni sovrapposte. */
    private static final double LARGHEZZA_ELENCO = 280;

    /** @brief Distanza tra la scheda (o l'elenco) e ciò a cui si riferisce. */
    private static final double DISTANZA_SCHEDA = 8;

    /** @brief Distanza minima della scheda (o dell'elenco) dai bordi della parte visibile. */
    private static final double MARGINE_SCHEDA = 8;

    /** @brief Spazio orizzontale tra etichette e valori della scheda. */
    private static final double SPAZIO_DATI = 14;

    /** @brief Spazio verticale tra le righe dei dati della scheda. */
    private static final double RIGHE_DATI = 8;

    /** @brief Spazio tra gli elementi di una riga. */
    private static final double SPAZIO_RIGA = 8;

    /** @brief Giorni della settimana. */
    private static final int GIORNI = 7;

    /** @brief Separatore tra le parti del testo. */
    private static final String PUNTO = " · ";

    /** @brief Spazio. */
    private static final String SPAZIO = " ";

    /** @brief Separatore tra le due date del titolo della settimana. */
    private static final String TRATTINO = " – ";

    /** @brief Prefisso delle classi di stile dei tipi di attività. */
    private static final String CLASSE_TIPO = "tipo-";

    /** @brief Fine del titolo del giorno per aula. */
    private static final String PER_AULA = " · per aula";

    /** @brief Testo del pulsante che torna alla settimana corrente. */
    private static final String QUESTA_SETTIMANA = "Questa settimana";

    /** @brief Testo del pulsante che torna al giorno corrente. */
    private static final String OGGI = "Oggi";

    /** @brief Suggerimento della freccia indietro nella settimana. */
    private static final String SETTIMANA_PRECEDENTE = "Settimana precedente";

    /** @brief Suggerimento della freccia avanti nella settimana. */
    private static final String SETTIMANA_SUCCESSIVA = "Settimana successiva";

    /** @brief Suggerimento della freccia indietro nel giorno per aula. */
    private static final String GIORNO_PRECEDENTE = "Giorno precedente";

    /** @brief Suggerimento della freccia avanti nel giorno per aula. */
    private static final String GIORNO_SUCCESSIVO = "Giorno successivo";

    /** @brief Suggerimento dell'intestazione di un giorno. */
    private static final String APRI_GIORNO = "Apri il giorno per aula";

    /** @brief Inizio del suggerimento di una voce della legenda attiva. */
    private static final String NASCONDI = "Nascondi dal calendario: ";

    /** @brief Inizio del suggerimento di una voce della legenda nascosta. */
    private static final String MOSTRA = "Mostra di nuovo nel calendario: ";

    /** @brief Titolo del calendario vuoto nella settimana. */
    private static final String NESSUNA_NELLA_SETTIMANA = "Nessuna prenotazione in questa settimana";

    /** @brief Titolo del calendario vuoto nel giorno per aula. */
    private static final String NESSUNA_NEL_GIORNO = "Nessuna prenotazione in questo giorno";

    /** @brief Spiegazione del calendario vuoto. */
    private static final String TESTO_VUOTO = "Usa le frecce per spostarti tra le settimane.";

    /** @brief Spiegazione del giorno per aula vuoto. */
    private static final String TESTO_VUOTO_GIORNO = "Usa le frecce per spostarti tra i giorni.";

    /** @brief Spiegazione del calendario vuoto quando ci sono filtri. */
    private static final String TESTO_VUOTO_FILTRI =
            "Nessuna prenotazione della settimana soddisfa i filtri inseriti.";

    /** @brief Spiegazione del giorno per aula vuoto quando ci sono filtri. */
    private static final String TESTO_VUOTO_FILTRI_GIORNO =
            "Nessuna prenotazione del giorno soddisfa i filtri inseriti.";

    /** @brief Spiegazione del calendario vuoto quando le prenotazioni sono di tipi nascosti. */
    private static final String TESTO_VUOTO_TIPI =
            "Le prenotazioni sono di tipi nascosti: riattivali dalla legenda.";

    /** @brief Nome al singolare per il conteggio. */
    private static final String PRENOTAZIONE = " prenotazione";

    /** @brief Nome al plurale per il conteggio. */
    private static final String PRENOTAZIONI = " prenotazioni";

    /** @brief Parola tra il numero di prenotazioni visibili e il totale. */
    private static final String DI = " di ";

    /** @brief Fine del conteggio nella settimana. */
    private static final String NELLA_SETTIMANA = " nella settimana";

    /** @brief Fine del conteggio nel giorno per aula. */
    private static final String NEL_GIORNO = " nel giorno";

    /** @brief Inizio del testo del riquadro "+N altre". */
    private static final String PIU = "+";

    /** @brief Fine del testo del riquadro con una sola prenotazione nascosta. */
    private static final String ALTRA = " altra";

    /** @brief Fine del testo del riquadro con più prenotazioni nascoste. */
    private static final String ALTRE = " altre";

    /** @brief Suggerimento del riquadro "+N altre". */
    private static final String MOSTRA_TUTTE = "Mostra tutte le prenotazioni di questa fascia";

    /** @brief Collegamento dell'elenco delle sovrapposte al giorno per aula. */
    private static final String VEDI_GIORNO = "Vedi il giorno per aula";

    /** @brief Etichetta della data e dell'orario nella scheda. */
    private static final String QUANDO = "Quando";

    /** @brief Etichetta dell'aula nella scheda. */
    private static final String AULA = "Aula";

    /** @brief Etichetta del docente nella scheda. */
    private static final String DOCENTE = "Docente";

    /** @brief Etichetta della ricorrenza nella scheda. */
    private static final String RICORRENZA = "Ricorrenza";

    /** @brief Inizio del valore della ricorrenza nella scheda. */
    private static final String OGNI_SETTIMANA_FINO_AL = "Ogni settimana fino al ";

    /** @brief Indicazione di una prenotazione in serie nella scheda. */
    private static final String SERIE_SETTIMANALE = "Serie settimanale";

    /** @brief Testo del pulsante di modifica della scheda. */
    private static final String MODIFICA = "Modifica";

    /** @brief Testo del pulsante di eliminazione della scheda. */
    private static final String ELIMINA = "Elimina";

    /** @brief Suggerimento del pulsante di chiusura della scheda. */
    private static final String CHIUDI = "Chiudi (Esc)";

    /** @brief Nota della scheda di una prenotazione già iniziata o trascorsa (FI4.11). */
    private static final String SOLO_CANCELLARE = "Già iniziata o trascorsa: si può solo cancellare.";

    private GestorePrenotazioni gestore;
    private Settimana settimana;
    private FiltroPrenotazioni filtro;

    /** @brief Prenotazioni della settimana mostrata, senza quelle dei tipi nascosti. */
    private List<Prenotazione> mostrate = new ArrayList<>();
    /** @brief Prenotazione selezionata, o `null`: la sua scheda è aperta. */
    private Prenotazione selezionata;
    /**
     * @brief Serie della prenotazione selezionata per ultima, o `null`.
     *
     * Le occorrenze di una serie sono una per settimana: la serie resta in
     * evidenza anche quando si cambia settimana, così si vede subito
     * l'occorrenza della settimana mostrata.
     */
    private Serie serieEvidenziata;
    /** @brief `true` se le prenotazioni non selezionate né della serie in evidenza vanno attenuate. */
    private boolean attenuaAltre;
    /** @brief Azione da eseguire quando cambia la selezione. */
    private Runnable alCambioSelezione;
    /** @brief Azione da eseguire con un doppio clic su una prenotazione o con "Modifica" della scheda. */
    private Runnable alDoppioClic;
    /** @brief Azione da eseguire con "Elimina" della scheda. */
    private Runnable alElimina;
    /** @brief `true` se un ridisegno è già stato rimandato a dopo l'impaginazione. */
    private boolean ridisegnoInAttesa;
    /** @brief Tipi di attività nascosti dalla legenda. */
    private final Set<TipoAttivita> tipiNascosti = EnumSet.noneOf(TipoAttivita.class);
    /** @brief Voci della legenda, per tipo. */
    private final Map<TipoAttivita, HBox> vociLegenda = new EnumMap<>(TipoAttivita.class);
    /** @brief Suggerimenti delle voci della legenda, per tipo. */
    private final Map<TipoAttivita, Tooltip> suggerimentiLegenda = new EnumMap<>(TipoAttivita.class);
    /** @brief Giorno mostrato per aula, oppure `null` se è mostrata la settimana. */
    private LocalDate giornoAperto;
    /** @brief Prima prenotazione del gruppo di cui è aperto l'elenco "+N altre", oppure `null`. */
    private Prenotazione elencoAperto;
    /** @brief Gruppo con l'elenco "+N altre" aperto, trovato durante il ridisegno; altrimenti `null`. */
    private List<Prenotazione> gruppoElenco;
    /** @brief Rettangolo del riquadro "+N altre" del gruppo con l'elenco aperto. */
    private Bounds riquadroElenco;
    /** @brief Rettangolo del blocco di ogni prenotazione disegnata, o del suo "+N altre" se è nascosta. */
    private final Map<Prenotazione, Bounds> ancore = new HashMap<>();
    /** @brief `true` se al prossimo ridisegno la scheda va portata nella parte visibile. */
    private boolean scorriAllaScheda;
    /** @brief Larghezza della griglia disegnata. */
    private double larghezzaGriglia;
    /** @brief Colonna delle ore, ferma a sinistra quando la griglia scorre in orizzontale. */
    private Pane colonnaOre;
    /** @brief Riquadro ritagliato che contiene le celle dell'intestazione. */
    private final Pane finestraIntestazione = new Pane();
    /** @brief Celle dell'intestazione: i giorni oppure le aule. */
    private final HBox celleIntestazione = new HBox();
    /** @brief Gestore del tasto Esc, registrato sulla scena. */
    private final EventHandler<KeyEvent> gestoreEsc = this::onTasto;

    /** @brief Radice della vista. */
    @FXML
    private VBox radice;
    /** @brief Pulsante che torna dal giorno per aula alla settimana. */
    @FXML
    private Button tornaSettimana;
    /** @brief Freccia indietro: settimana o giorno precedente. */
    @FXML
    private Button precedente;
    /** @brief Freccia avanti: settimana o giorno successivo. */
    @FXML
    private Button successivo;
    /** @brief Pulsante che torna alla settimana o al giorno corrente. */
    @FXML
    private Button settimanaCorrente;
    /** @brief Titolo con le date della settimana, o con il giorno per aula. */
    @FXML
    private Label titoloSettimana;
    /** @brief Legenda dei colori dei tipi di attività. */
    @FXML
    private HBox legenda;
    /** @brief Numero di prenotazioni della settimana o del giorno. */
    @FXML
    private Label numeroSettimana;
    /** @brief Intestazione con i giorni della settimana o con le aule. */
    @FXML
    private HBox intestazioneGiorni;
    /** @brief Scorrimento della griglia. */
    @FXML
    private ScrollPane scorrimento;
    /** @brief Griglia delle ore e dei giorni, con i blocchi delle prenotazioni. */
    @FXML
    private Pane griglia;
    /** @brief Riquadro del calendario vuoto. */
    @FXML
    private VBox vuoto;
    /** @brief Titolo del calendario vuoto. */
    @FXML
    private Label titoloVuoto;
    /** @brief Spiegazione del calendario vuoto. */
    @FXML
    private Label testoVuoto;

    /**
     * @brief Prepara legenda e intestazione, e ridisegna la griglia quando cambia la larghezza.
     *
     * Conta solo la larghezza della parte visibile: l'altezza della griglia
     * dipende dalle ore mostrate, non dalla finestra. Registra anche il
     * clic sulla parte vuota della griglia e il tasto Esc, che chiudono
     * elenco e scheda.
     *
     * È chiamato da JavaFX dopo il caricamento del file FXML.
     *
     * @see #richiediRidisegno()
     */
    @FXML
    private void initialize() {
        for (final TipoAttivita tipo : TipoAttivita.values()) {
            Region quadrato = new Region();
            quadrato.getStyleClass().addAll("quadrato-legenda", CLASSE_TIPO + tipo.name());
            HBox voce = new HBox(quadrato, new Label(tipo.getEtichetta()));
            voce.getStyleClass().add("voce-legenda");
            Tooltip suggerimento = new Tooltip();
            Tooltip.install(voce, suggerimento);
            voce.setOnMouseClicked(e -> onCambiaTipo(tipo));
            vociLegenda.put(tipo, voce);
            suggerimentiLegenda.put(tipo, suggerimento);
            legenda.getChildren().add(voce);
        }
        aggiornaLegenda();
        ((Region) legenda.getParent()).widthProperty().addListener((o, prima, ora) -> adattaLegenda());

        Region angolo = new Region();
        angolo.setMinWidth(LARGHEZZA_ORE);
        angolo.setPrefWidth(LARGHEZZA_ORE);
        // le celle scorrono dentro un riquadro ritagliato, insieme alla griglia; il riquadro
        // non impone la propria larghezza alla sezione, altrimenti allargherebbe la finestra
        finestraIntestazione.getChildren().add(celleIntestazione);
        finestraIntestazione.setMinWidth(0);
        finestraIntestazione.setPrefWidth(0);
        HBox.setHgrow(finestraIntestazione, Priority.ALWAYS);
        Dialoghi.arrotonda(finestraIntestazione, 0);
        celleIntestazione.minHeightProperty().bind(finestraIntestazione.heightProperty());
        celleIntestazione.prefHeightProperty().bind(finestraIntestazione.heightProperty());
        intestazioneGiorni.getChildren().setAll(angolo, finestraIntestazione);

        scorrimento.viewportBoundsProperty().addListener((o, prima, ora) -> {
            if (prima == null || prima.getWidth() != ora.getWidth()) {
                richiediRidisegno();
            }
        });
        scorrimento.hvalueProperty().addListener((o, prima, ora) -> allineaScorrimento());
        griglia.widthProperty().addListener((o, prima, ora) -> allineaScorrimento());
        griglia.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                chiudi();
            }
        });
        radice.sceneProperty().addListener((o, prima, ora) -> {
            if (prima != null) {
                prima.removeEventFilter(KeyEvent.KEY_PRESSED, gestoreEsc);
            }
            if (ora != null) {
                ora.addEventFilter(KeyEvent.KEY_PRESSED, gestoreEsc);
            }
        });
    }

    /**
     * @brief Collega il controller alla logica applicativa.
     *
     * @pre `gestore != null`
     *
     * @param[in] gestore Gestore delle prenotazioni.
     * @see PrenotazioniController#collega(GestorePrenotazioni, GestoreAule, GestoreDocenti)
     */
    public void collega(GestorePrenotazioni gestore) {
        this.gestore = gestore;
    }

    /**
     * @brief Mostra il calendario con i filtri della vista tabellare.
     *
     * Alla prima apertura mostra la settimana corrente (FI4.16); nelle
     * aperture successive e dopo un cambio dei filtri mantiene la settimana
     * (o il giorno per aula) già visualizzata.
     *
     * @pre `filtro != null`
     * @post Il calendario usa lo stesso oggetto `filtro` della vista
     *       tabellare (FI4.15) e mostra le prenotazioni della settimana che
     *       lo soddisfano.
     *
     * @param[in] filtro Filtro condiviso con PrenotazioniController.
     * @see GestorePrenotazioni#elencoSettimana(Settimana, FiltroPrenotazioni)
     */
    public void mostra(FiltroPrenotazioni filtro) {
        this.filtro = filtro;
        if (settimana == null) {
            settimana = new Settimana(LocalDate.now());
        }
        aggiorna();
    }

    /**
     * @brief Mostra la settimana precedente a quella visualizzata (FI4.13, IU1.9).
     *
     * Nel giorno per aula mostra lo stesso giorno della settimana precedente.
     *
     * @see Settimana#precedente()
     */
    public void onSettimanaPrecedente() {
        if (settimana == null) {
            return;
        }
        settimana = settimana.precedente();
        if (giornoAperto != null) {
            giornoAperto = giornoAperto.minusWeeks(1);
        }
        aggiorna();
    }

    /**
     * @brief Mostra la settimana successiva a quella visualizzata (FI4.13, IU1.9).
     *
     * Nel giorno per aula mostra lo stesso giorno della settimana successiva.
     *
     * @see Settimana#successiva()
     */
    public void onSettimanaSuccessiva() {
        if (settimana == null) {
            return;
        }
        settimana = settimana.successiva();
        if (giornoAperto != null) {
            giornoAperto = giornoAperto.plusWeeks(1);
        }
        aggiorna();
    }

    /**
     * @brief Seleziona una prenotazione disegnata nel calendario (FI4.14).
     *
     * La prenotazione selezionata diventa quella su cui agiscono i comandi
     * di consultazione, modifica e cancellazione della sezione Prenotazioni.
     * Accanto al suo blocco si apre la scheda con i dati e i comandi
     * Modifica ed Elimina; le occorrenze della stessa serie restano in
     * evidenza, anche cambiando settimana, e le altre prenotazioni si
     * attenuano.
     *
     * @pre `prenotazione != null` ed è una di quelle mostrate nella settimana.
     *
     * @param[in] prenotazione Prenotazione su cui l'Operatore ha fatto clic.
     * @see PrenotazioniController#onModifica()
     * @see PrenotazioniController#onElimina()
     */
    public void onSeleziona(Prenotazione prenotazione) {
        selezionata = prenotazione;
        serieEvidenziata = prenotazione.getSerie().orElse(null);
        elencoAperto = null;
        scorriAllaScheda = true;
        ridisegna();
        notificaSelezione();
    }

    /**
     * @brief Restituisce la prenotazione selezionata nel calendario.
     *
     * @return La prenotazione selezionata, oppure `null`.
     */
    Prenotazione getSelezionata() {
        return selezionata;
    }

    /**
     * @brief Registra l'azione da eseguire quando cambia la selezione.
     *
     * @param[in] azione Azione da eseguire.
     */
    void alCambioSelezione(Runnable azione) {
        this.alCambioSelezione = azione;
    }

    /**
     * @brief Registra l'azione da eseguire con un doppio clic su una prenotazione (modifica).
     *
     * È eseguita anche dal pulsante "Modifica" della scheda.
     *
     * @param[in] azione Azione da eseguire.
     */
    void alDoppioClic(Runnable azione) {
        this.alDoppioClic = azione;
    }

    /**
     * @brief Registra l'azione da eseguire con il pulsante "Elimina" della scheda.
     *
     * @param[in] azione Azione da eseguire.
     */
    void alElimina(Runnable azione) {
        this.alElimina = azione;
    }

    /**
     * @brief Restituisce la radice della vista, da inserire nella sezione Prenotazioni.
     *
     * @return La radice.
     */
    VBox getRadice() {
        return radice;
    }

    /**
     * @brief Torna alla settimana corrente, o al giorno corrente nel giorno per aula.
     */
    @FXML
    private void onSettimanaCorrente() {
        if (filtro == null) {
            return;
        }
        LocalDate oggi = LocalDate.now();
        settimana = new Settimana(oggi);
        if (giornoAperto != null) {
            giornoAperto = oggi;
        }
        aggiorna();
    }

    /**
     * @brief Freccia indietro: giorno precedente nel giorno per aula, altrimenti settimana precedente.
     */
    @FXML
    private void onPrecedente() {
        if (giornoAperto != null) {
            spostaGiorno(-1);
        } else {
            onSettimanaPrecedente();
        }
    }

    /**
     * @brief Freccia avanti: giorno successivo nel giorno per aula, altrimenti settimana successiva.
     */
    @FXML
    private void onSuccessivo() {
        if (giornoAperto != null) {
            spostaGiorno(1);
        } else {
            onSettimanaSuccessiva();
        }
    }

    /**
     * @brief Torna dal giorno per aula alla settimana che lo contiene.
     */
    @FXML
    private void onTornaSettimana() {
        giornoAperto = null;
        elencoAperto = null;
        scorrimento.setHvalue(0);
        aggiorna();
    }

    // ------------------------------------------------------------ parti private

    /**
     * @brief Apre un giorno con una colonna per aula.
     *
     * @param[in] giorno Giorno da aprire.
     */
    private void apriGiorno(LocalDate giorno) {
        giornoAperto = giorno;
        elencoAperto = null;
        if (!settimana.getGiorni().contains(giorno)) {
            settimana = new Settimana(giorno);
        }
        scorrimento.setHvalue(0);
        aggiorna();
    }

    /**
     * @brief Sposta il giorno per aula avanti o indietro, cambiando settimana se serve.
     *
     * @param[in] giorni Giorni di cui spostarsi: negativo per tornare indietro.
     */
    private void spostaGiorno(int giorni) {
        apriGiorno(giornoAperto.plusDays(giorni));
    }

    /**
     * @brief Nasconde o mostra di nuovo nel calendario le prenotazioni di un tipo.
     *
     * Vale solo per il calendario e per tutte le settimane; il filtro della
     * sezione non cambia.
     *
     * @param[in] tipo Tipo di attività della voce della legenda su cui l'Operatore ha fatto clic.
     */
    private void onCambiaTipo(TipoAttivita tipo) {
        if (!tipiNascosti.remove(tipo)) {
            tipiNascosti.add(tipo);
        }
        aggiornaLegenda();
        aggiorna();
    }

    /**
     * @brief Aggiorna aspetto e suggerimento delle voci della legenda.
     */
    private void aggiornaLegenda() {
        for (TipoAttivita tipo : TipoAttivita.values()) {
            boolean nascosto = tipiNascosti.contains(tipo);
            HBox voce = vociLegenda.get(tipo);
            voce.getStyleClass().remove("nascosta");
            if (nascosto) {
                voce.getStyleClass().add("nascosta");
            }
            suggerimentiLegenda.get(tipo).setText((nascosto ? MOSTRA : NASCONDI) + tipo.getEtichetta());
        }
    }

    /**
     * @brief Ridisegna il calendario appena finita l'impaginazione in corso.
     *
     * La larghezza dello scorrimento cambia mentre JavaFX impagina la
     * finestra, e JavaFX applica gli stili prima di impaginare: i nodi creati
     * in quel momento verrebbero mostrati senza stile, cioè linee nere e
     * testi invisibili, e durante il ridimensionamento della finestra si
     * vedrebbe solo una griglia vuota. Il ridisegno è quindi rimandato a dopo
     * l'impaginazione; più richieste ravvicinate ne producono uno solo.
     */
    private void richiediRidisegno() {
        if (ridisegnoInAttesa) {
            return;
        }
        ridisegnoInAttesa = true;
        Platform.runLater(() -> {
            ridisegnoInAttesa = false;
            ridisegna();
        });
    }

    /**
     * @brief Chiede al gestore le prenotazioni della settimana e ridisegna il calendario.
     *
     * Toglie le prenotazioni dei tipi nascosti. Se la prenotazione selezionata
     * non è più tra quelle mostrate (o, nel giorno per aula, non è del giorno
     * aperto), la selezione si svuota ma la sua serie resta in evidenza;
     * altrimenti è sostituita dalla versione appena letta, così la scheda
     * mostra i dati aggiornati dopo una modifica.
     */
    private void aggiorna() {
        if (gestore == null || filtro == null) {
            return;
        }
        List<Prenotazione> tutte = gestore.elencoSettimana(settimana, filtro);
        mostrate = new ArrayList<>();
        for (Prenotazione p : tutte) {
            if (!tipiNascosti.contains(p.getTipo())) {
                mostrate.add(p);
            }
        }
        int totale = giornoAperto == null ? tutte.size() : delGiorno(tutte, giornoAperto).size();
        int visibili = giornoAperto == null ? mostrate.size() : delGiorno(mostrate, giornoAperto).size();
        aggiornaBarra(totale, visibili);
        aggiornaVuoto(totale, visibili);
        elencoAperto = null;
        if (selezionata != null) {
            int indice = mostrate.indexOf(selezionata);
            if (indice >= 0 && (giornoAperto == null
                    || mostrate.get(indice).getIntervallo().getData().equals(giornoAperto))) {
                selezionata = mostrate.get(indice);
                serieEvidenziata = selezionata.getSerie().orElse(null);
            } else {
                selezionata = null;
                notificaSelezione();
            }
        }
        ridisegna();
    }

    /**
     * @brief Aggiorna titolo, conteggio, pulsanti e suggerimenti della barra del calendario.
     *
     * @param[in] totale Prenotazioni della settimana (o del giorno) che soddisfano i filtri.
     * @param[in] visibili Quelle che non sono di un tipo nascosto.
     */
    private void aggiornaBarra(int totale, int visibili) {
        boolean perAula = giornoAperto != null;
        List<LocalDate> giorni = settimana.getGiorni();
        titoloSettimana.setText(perAula
                ? Dialoghi.giorno(giornoAperto) + SPAZIO + Formati.data(giornoAperto) + PER_AULA
                : Formati.data(giorni.get(0)) + TRATTINO + Formati.data(giorni.get(giorni.size() - 1)));
        String nome = totale == 1 ? PRENOTAZIONE : PRENOTAZIONI;
        String dove = perAula ? NEL_GIORNO : NELLA_SETTIMANA;
        numeroSettimana.setText(visibili == totale ? totale + nome + dove : visibili + DI + totale + nome + dove);
        Dialoghi.mostra(tornaSettimana, perAula);
        settimanaCorrente.setText(perAula ? OGGI : QUESTA_SETTIMANA);
        impostaFreccia(precedente, perAula ? GIORNO_PRECEDENTE : SETTIMANA_PRECEDENTE);
        impostaFreccia(successivo, perAula ? GIORNO_SUCCESSIVO : SETTIMANA_SUCCESSIVA);
        adattaLegenda();
    }

    /**
     * @brief Nasconde i nomi dei tipi nella legenda quando la barra non ha posto per tutto.
     *
     * Restano i quadratini colorati, con il nome del tipo nel suggerimento;
     * così pulsanti, titolo e conteggio non vengono troncati. Mostra o
     * nasconde soltanto nodi già disegnati: si può chiamare anche mentre
     * JavaFX impagina.
     */
    private void adattaLegenda() {
        HBox barra = (HBox) legenda.getParent();
        if (barra.getWidth() <= 0) {
            return;
        }
        double necessaria = barra.snappedLeftInset() + barra.snappedRightInset();
        int figli = 0;
        for (Node figlio : barra.getChildren()) {
            if (!figlio.isManaged()) {
                continue;
            }
            if (figli++ > 0) {
                necessaria += barra.getSpacing();
            }
            necessaria += figlio == legenda ? larghezzaLegenda()
                    : Math.max(figlio.minWidth(-1), figlio.prefWidth(-1));
        }
        boolean compatta = necessaria > barra.getWidth();
        for (HBox voce : vociLegenda.values()) {
            Node nome = voce.getChildren().get(1);
            if (nome.isManaged() == compatta) {
                Dialoghi.mostra(nome, !compatta);
            }
        }
    }

    /**
     * @brief Restituisce la larghezza della legenda con i nomi dei tipi.
     *
     * @return La larghezza, anche se ora i nomi sono nascosti.
     */
    private double larghezzaLegenda() {
        double larghezza = legenda.getSpacing() * (vociLegenda.size() - 1);
        for (HBox voce : vociLegenda.values()) {
            larghezza += voce.snappedLeftInset() + voce.snappedRightInset() + voce.getSpacing();
            for (Node figlio : voce.getChildren()) {
                larghezza += figlio.prefWidth(-1);
            }
        }
        return larghezza;
    }

    /**
     * @brief Scrive suggerimento e testo per l'accessibilità di una freccia della barra.
     *
     * @param[in,out] freccia Pulsante della freccia.
     * @param[in] testo Testo da scrivere.
     */
    private static void impostaFreccia(Button freccia, String testo) {
        freccia.setAccessibleText(testo);
        if (freccia.getTooltip() != null) {
            freccia.getTooltip().setText(testo);
        }
    }

    /**
     * @brief Mostra il riquadro del calendario vuoto, con la spiegazione adatta, se non c'è nulla da disegnare.
     *
     * @param[in] totale Prenotazioni della settimana (o del giorno) che soddisfano i filtri.
     * @param[in] visibili Quelle che non sono di un tipo nascosto.
     */
    private void aggiornaVuoto(int totale, int visibili) {
        boolean perAula = giornoAperto != null;
        boolean conFiltri = filtro.getAula() != null || filtro.getDocente() != null
                || (filtro.getDenominazione() != null && !filtro.getDenominazione().trim().isEmpty());
        titoloVuoto.setText(perAula ? NESSUNA_NEL_GIORNO : NESSUNA_NELLA_SETTIMANA);
        if (totale > 0) {
            testoVuoto.setText(TESTO_VUOTO_TIPI);
        } else if (conFiltri) {
            testoVuoto.setText(perAula ? TESTO_VUOTO_FILTRI_GIORNO : TESTO_VUOTO_FILTRI);
        } else {
            testoVuoto.setText(perAula ? TESTO_VUOTO_GIORNO : TESTO_VUOTO);
        }
        vuoto.setVisible(visibili == 0);
    }

    /**
     * @brief Disegna intestazione, griglia delle ore e blocchi delle prenotazioni, poi elenco e scheda aperti.
     *
     * Nella settimana le colonne sono i sette giorni e riempiono la larghezza
     * disponibile. Nel giorno per aula le colonne sono le aule con almeno una
     * prenotazione nel giorno, larghe almeno LARGHEZZA_MINIMA_AULA: se non
     * ci stanno, la griglia scorre in orizzontale e intestazione e colonna
     * delle ore la seguono.
     */
    private void ridisegna() {
        if (settimana == null) {
            return;
        }
        Bounds vista = scorrimento.getViewportBounds();
        double disponibile = vista.getWidth();
        if (disponibile <= LARGHEZZA_ORE) {
            return;
        }
        boolean perAula = giornoAperto != null;
        List<LocalDate> giorni = settimana.getGiorni();
        List<Prenotazione> inVista = perAula ? delGiorno(mostrate, giornoAperto) : mostrate;
        List<Aula> aule = perAula ? auleDi(inVista) : Collections.<Aula>emptyList();
        int colonne = perAula ? aule.size() : GIORNI;
        double colonna = (disponibile - LARGHEZZA_ORE) / Math.max(1, colonne);
        if (perAula) {
            colonna = Math.max(colonna, LARGHEZZA_MINIMA_AULA);
        }
        double larghezza = Math.max(disponibile, LARGHEZZA_ORE + colonne * colonna);
        boolean scorre = larghezza > disponibile;
        scorrimento.setFitToWidth(!scorre);
        scorrimento.setHbarPolicy(scorre ? ScrollPane.ScrollBarPolicy.AS_NEEDED : ScrollPane.ScrollBarPolicy.NEVER);
        larghezzaGriglia = larghezza;
        LocalDate oggi = LocalDate.now();
        if (perAula) {
            disegnaIntestazioneAule(aule, colonna);
        } else {
            disegnaIntestazioneGiorni(giorni, oggi, colonna);
        }
        intestazioneGiorni.setPadding(new Insets(0, Math.max(0, scorrimento.getWidth() - disponibile), 0, 0));

        int primaOra = PRIMA_ORA;
        int ultimaOra = ULTIMA_ORA;
        for (Prenotazione p : inVista) {
            primaOra = Math.min(primaOra, p.getIntervallo().getOraInizio().getHour());
            LocalTime fine = p.getIntervallo().getOraFine();
            ultimaOra = Math.max(ultimaOra, fine.getMinute() > 0 ? fine.getHour() + 1 : fine.getHour());
        }
        double altezza = MARGINE_ALTO + (ultimaOra - primaOra) * ALTEZZA_ORA + MARGINE_BASSO;
        griglia.getChildren().clear();
        ancore.clear();
        attenuaAltre = selezionata != null;
        for (Prenotazione p : inVista) {
            attenuaAltre = attenuaAltre || inSerieEvidenziata(p);
        }
        griglia.setMinSize(scorre ? larghezza : 0, altezza);
        griglia.setPrefSize(larghezza, altezza);

        int indiceOggi = giorni.indexOf(oggi);
        if (!perAula && indiceOggi >= 0) {
            Rectangle sfondo = new Rectangle(LARGHEZZA_ORE + indiceOggi * colonna, 0, colonna, altezza);
            sfondo.getStyleClass().add("colonna-oggi");
            griglia.getChildren().add(sfondo);
        }
        for (int ora = primaOra; ora <= ultimaOra; ora++) {
            double y = MARGINE_ALTO + (ora - primaOra) * ALTEZZA_ORA;
            Line riga = new Line(LARGHEZZA_ORE, y, larghezza, y);
            riga.getStyleClass().add("linea-ora");
            griglia.getChildren().add(riga);
        }
        for (int c = 0; c <= colonne; c++) {
            double x = LARGHEZZA_ORE + c * colonna;
            Line linea = new Line(x, 0, x, altezza);
            linea.getStyleClass().add("linea-giorno");
            griglia.getChildren().add(linea);
        }
        gruppoElenco = null;
        riquadroElenco = null;
        for (int c = 0; c < colonne; c++) {
            List<Prenotazione> diColonna = perAula ? dellAula(inVista, aule.get(c)) : delGiorno(mostrate, giorni.get(c));
            disegnaColonna(diColonna, LARGHEZZA_ORE + c * colonna, colonna, primaOra, perAula);
        }
        disegnaColonnaOre(primaOra, ultimaOra, altezza);
        if (gruppoElenco != null) {
            disegnaElenco(gruppoElenco, riquadroElenco, altezza, perAula);
        } else {
            // il gruppo non ha più un "+N altre" (colonna più larga, prenotazione eliminata)
            elencoAperto = null;
        }
        if (selezionata != null) {
            disegnaScheda(altezza);
        }
        allineaScorrimento();
    }

    /**
     * @brief Disegna la colonna delle ore, che resta ferma quando la griglia scorre in orizzontale.
     *
     * @param[in] primaOra Prima ora disegnata.
     * @param[in] ultimaOra Ultima ora disegnata.
     * @param[in] altezza Altezza della griglia.
     */
    private void disegnaColonnaOre(int primaOra, int ultimaOra, double altezza) {
        colonnaOre = new Pane();
        Rectangle sfondo = new Rectangle(0, 0, LARGHEZZA_ORE, altezza);
        sfondo.getStyleClass().add("sfondo-ore");
        Line bordo = new Line(LARGHEZZA_ORE, 0, LARGHEZZA_ORE, altezza);
        bordo.getStyleClass().add("linea-giorno");
        colonnaOre.getChildren().addAll(sfondo, bordo);
        for (int ora = primaOra; ora <= ultimaOra; ora++) {
            Label etichetta = new Label(Formati.ora(LocalTime.of(ora % 24, 0)));
            etichetta.getStyleClass().add("etichetta-ora");
            etichetta.relocate(RIENTRO_ETICHETTA, MARGINE_ALTO + (ora - primaOra) * ALTEZZA_ORA - SPOSTAMENTO_ETICHETTA);
            colonnaOre.getChildren().add(etichetta);
        }
        griglia.getChildren().add(colonnaOre);
    }

    /**
     * @brief Sposta intestazione e colonna delle ore insieme allo scorrimento orizzontale della griglia.
     *
     * Sposta soltanto nodi già disegnati: si può chiamare anche mentre JavaFX impagina.
     */
    private void allineaScorrimento() {
        double scarto = scarto();
        celleIntestazione.setTranslateX(-scarto);
        if (colonnaOre != null) {
            colonnaOre.setTranslateX(scarto);
        }
    }

    /**
     * @brief Restituisce di quanto la griglia è scorsa verso sinistra.
     *
     * @return Lo scorrimento orizzontale, in pixel; 0 se la griglia non scorre.
     */
    private double scarto() {
        double vista = scorrimento.getViewportBounds().getWidth();
        return Math.max(0, larghezzaGriglia - vista) * scorrimento.getHvalue();
    }

    /**
     * @brief Disegna l'intestazione con nome e data di ogni giorno, allineata alle colonne.
     *
     * Un clic sull'intestazione apre il giorno per aula.
     *
     * @param[in] giorni Giorni della settimana.
     * @param[in] oggi Data di oggi, evidenziata.
     * @param[in] colonna Larghezza della colonna di un giorno.
     */
    private void disegnaIntestazioneGiorni(List<LocalDate> giorni, LocalDate oggi, double colonna) {
        celleIntestazione.getChildren().clear();
        for (final LocalDate giorno : giorni) {
            Label nome = new Label(Dialoghi.giornoBreve(giorno).toUpperCase());
            nome.getStyleClass().add("giorno-nome");
            Label data = new Label(Formati.data(giorno));
            data.getStyleClass().add("giorno-data");
            VBox intestazione = cellaIntestazione(colonna, nome, data);
            intestazione.getStyleClass().add("apribile");
            if (giorno.equals(oggi)) {
                intestazione.getStyleClass().add("oggi");
            }
            Tooltip.install(intestazione, new Tooltip(APRI_GIORNO));
            intestazione.setOnMouseClicked(e -> {
                if (e.getButton() == MouseButton.PRIMARY) {
                    apriGiorno(giorno);
                }
            });
            celleIntestazione.getChildren().add(intestazione);
        }
    }

    /**
     * @brief Disegna l'intestazione del giorno per aula: codice e nome di ogni aula.
     *
     * @param[in] aule Aule delle colonne, in ordine.
     * @param[in] colonna Larghezza della colonna di un'aula.
     */
    private void disegnaIntestazioneAule(List<Aula> aule, double colonna) {
        celleIntestazione.getChildren().clear();
        for (Aula aula : aule) {
            Label codice = new Label(aula.getCodice());
            codice.getStyleClass().add("aula-codice");
            Label nome = new Label(aula.getNome());
            nome.getStyleClass().add("aula-nome");
            VBox intestazione = cellaIntestazione(colonna, codice, nome);
            intestazione.getStyleClass().add("aula");
            Tooltip.install(intestazione, new Tooltip(aula.getCodice() + PUNTO + aula.getNome()));
            celleIntestazione.getChildren().add(intestazione);
        }
    }

    /**
     * @brief Crea una cella dell'intestazione con due righe di testo.
     *
     * La cella non ha larghezza minima: segue la griglia senza imporre la
     * propria larghezza alla sezione, altrimenti ogni ridisegno potrebbe
     * allargare la finestra. I testi troppo lunghi finiscono con "…".
     *
     * @param[in] colonna Larghezza della colonna.
     * @param[in] sopra Testo della prima riga.
     * @param[in] sotto Testo della seconda riga.
     * @return La cella.
     */
    private static VBox cellaIntestazione(double colonna, Label sopra, Label sotto) {
        sopra.setMinWidth(0);
        sotto.setMinWidth(0);
        VBox intestazione = new VBox(sopra, sotto);
        intestazione.getStyleClass().add("giorno-intestazione");
        intestazione.setMinWidth(0);
        intestazione.setPrefWidth(colonna);
        intestazione.setMaxWidth(colonna);
        return intestazione;
    }

    /**
     * @brief Restituisce le prenotazioni di un elenco che si svolgono in un giorno.
     *
     * @param[in] prenotazioni Prenotazioni tra cui cercare.
     * @param[in] giorno Giorno richiesto.
     * @return Le prenotazioni del giorno, nell'ordine ricevuto.
     */
    private static List<Prenotazione> delGiorno(List<Prenotazione> prenotazioni, LocalDate giorno) {
        List<Prenotazione> delGiorno = new ArrayList<>();
        for (Prenotazione p : prenotazioni) {
            if (p.getIntervallo().getData().equals(giorno)) {
                delGiorno.add(p);
            }
        }
        return delGiorno;
    }

    /**
     * @brief Restituisce le prenotazioni di un elenco che occupano un'aula.
     *
     * @param[in] prenotazioni Prenotazioni tra cui cercare.
     * @param[in] aula Aula richiesta.
     * @return Le prenotazioni dell'aula, nell'ordine ricevuto.
     */
    private static List<Prenotazione> dellAula(List<Prenotazione> prenotazioni, Aula aula) {
        List<Prenotazione> dellAula = new ArrayList<>();
        for (Prenotazione p : prenotazioni) {
            if (p.getAula().equals(aula)) {
                dellAula.add(p);
            }
        }
        return dellAula;
    }

    /**
     * @brief Restituisce le aule occupate da un elenco di prenotazioni, ordinate per codice.
     *
     * @param[in] prenotazioni Prenotazioni del giorno.
     * @return Le aule, senza ripetizioni.
     */
    private static List<Aula> auleDi(List<Prenotazione> prenotazioni) {
        Map<String, Aula> perCodice = new TreeMap<>();
        for (Prenotazione p : prenotazioni) {
            perCodice.put(p.getAula().getCodice(), p.getAula());
        }
        return new ArrayList<>(perCodice.values());
    }

    /**
     * @brief Disegna i blocchi delle prenotazioni di una colonna (un giorno, o un'aula del giorno per aula).
     *
     * Le prenotazioni che si sovrappongono nel tempo (per esempio in aule
     * diverse) formano un gruppo e sono affiancate in corsie della stessa
     * larghezza. Le corsie sono al massimo quante ne stanno con una
     * larghezza di LARGHEZZA_MINIMA_CORSIA: le prenotazioni delle corsie in
     * più non sono disegnate, e in fondo all'ultima corsia del gruppo
     * compare il riquadro "+N altre" che le elenca tutte.
     *
     * @param[in] prenotazioni Prenotazioni della colonna, per ora di inizio.
     * @param[in] x Bordo sinistro della colonna.
     * @param[in] colonna Larghezza della colonna.
     * @param[in] primaOra Prima ora disegnata nella griglia.
     * @param[in] perAula `true` nel giorno per aula.
     * @post Se il gruppo con l'elenco aperto è in questa colonna, gruppoElenco
     *       e riquadroElenco lo indicano.
     */
    private void disegnaColonna(List<Prenotazione> prenotazioni, double x, double colonna, int primaOra,
            boolean perAula) {
        int corsieMassime = Math.max(1, (int) ((colonna - 2 * SPAZIO_BLOCCO) / LARGHEZZA_MINIMA_CORSIA));
        int inizioGruppo = 0;
        while (inizioGruppo < prenotazioni.size()) {
            List<Prenotazione> gruppo = new ArrayList<>();
            List<LocalTime> fineCorsie = new ArrayList<>();
            List<Integer> corsie = new ArrayList<>();
            LocalTime fineGruppo = null;
            int i = inizioGruppo;
            while (i < prenotazioni.size()) {
                Intervallo intervallo = prenotazioni.get(i).getIntervallo();
                if (fineGruppo != null && !intervallo.getOraInizio().isBefore(fineGruppo)) {
                    break;
                }
                int corsia = 0;
                while (corsia < fineCorsie.size() && intervallo.getOraInizio().isBefore(fineCorsie.get(corsia))) {
                    corsia++;
                }
                if (corsia == fineCorsie.size()) {
                    fineCorsie.add(intervallo.getOraFine());
                } else {
                    fineCorsie.set(corsia, intervallo.getOraFine());
                }
                gruppo.add(prenotazioni.get(i));
                corsie.add(corsia);
                fineGruppo = fineGruppo == null || intervallo.getOraFine().isAfter(fineGruppo)
                        ? intervallo.getOraFine() : fineGruppo;
                i++;
            }
            int visibili = Math.min(fineCorsie.size(), corsieMassime);
            double larghezzaCorsia = (colonna - 2 * SPAZIO_BLOCCO) / visibili;
            double spazio = visibili > 1 ? SPAZIO_CORSIE : 0;
            List<Prenotazione> nascoste = new ArrayList<>();
            for (int k = 0; k < gruppo.size(); k++) {
                if (corsie.get(k) >= visibili) {
                    nascoste.add(gruppo.get(k));
                }
            }
            double limite = Double.MAX_VALUE;
            Bounds altre = null;
            if (!nascoste.isEmpty()) {
                double fine = y(fineGruppo, primaOra);
                altre = new BoundingBox(x + SPAZIO_BLOCCO + (visibili - 1) * larghezzaCorsia,
                        fine - ALTEZZA_ALTRE - 1, larghezzaCorsia - spazio, ALTEZZA_ALTRE);
                limite = altre.getMinY() - SPAZIO_CORSIE;
            }
            for (int k = 0; k < gruppo.size(); k++) {
                int corsia = corsie.get(k);
                if (corsia < visibili) {
                    disegnaBlocco(gruppo.get(k), x + SPAZIO_BLOCCO + corsia * larghezzaCorsia,
                            larghezzaCorsia - spazio, primaOra, corsia == visibili - 1 ? limite : Double.MAX_VALUE,
                            perAula);
                } else {
                    ancore.put(gruppo.get(k), altre);
                }
            }
            if (altre != null) {
                boolean aperto = gruppo.get(0).equals(elencoAperto);
                disegnaAltre(gruppo, nascoste, altre, aperto);
                if (aperto) {
                    gruppoElenco = gruppo;
                    riquadroElenco = altre;
                }
            }
            inizioGruppo = i;
        }
    }

    /**
     * @brief Restituisce la posizione verticale di un'ora nella griglia.
     *
     * @param[in] ora Ora.
     * @param[in] primaOra Prima ora disegnata nella griglia.
     * @return La coordinata y.
     */
    private static double y(LocalTime ora, int primaOra) {
        return MARGINE_ALTO + (ora.toSecondOfDay() / MINUTI_ORA / MINUTI_ORA - primaOra) * ALTEZZA_ORA;
    }

    /**
     * @brief Disegna il blocco di una prenotazione.
     *
     * Nella settimana mostra aula, denominazione e orario; nel giorno per
     * aula, dove l'aula è nell'intestazione, denominazione, orario e docente.
     * Le occorrenze della serie in evidenza hanno il contorno tratteggiato;
     * se c'è una prenotazione selezionata o un'occorrenza in evidenza, le
     * altre prenotazioni sono attenuate.
     *
     * @param[in] p Prenotazione da disegnare.
     * @param[in] x Bordo sinistro del blocco.
     * @param[in] larghezza Larghezza del blocco.
     * @param[in] primaOra Prima ora disegnata nella griglia.
     * @param[in] limite Coordinata y oltre la quale il blocco non deve scendere
     *                   (sopra il riquadro "+N altre").
     * @param[in] perAula `true` nel giorno per aula.
     */
    private void disegnaBlocco(final Prenotazione p, double x, double larghezza, int primaOra, double limite,
            boolean perAula) {
        Intervallo intervallo = p.getIntervallo();
        double y = y(intervallo.getOraInizio(), primaOra) + 1;
        double altezza = Math.max(ALTEZZA_MINIMA_BLOCCO, y(intervallo.getOraFine(), primaOra) - y - 1);
        if (y + altezza > limite) {
            altezza = Math.max(ALTEZZA_MINIMA_BLOCCO, limite - y);
        }

        Label primo = new Label(perAula ? p.getDenominazione() : p.getAula().getCodice());
        primo.getStyleClass().add("testo-blocco-aula");
        Label badgeTimeout = badgeTimeout(p, true);
        javafx.scene.Node intestazioneBlocco = primo;
        if (badgeTimeout != null) {
            primo.setMinWidth(0);
            HBox riga = new HBox(4, primo, badgeTimeout);
            riga.setAlignment(Pos.CENTER_LEFT);
            HBox.setHgrow(primo, Priority.ALWAYS);
            intestazioneBlocco = riga;
        }
        Label orario = new Label(Dialoghi.orario(intervallo));
        orario.getStyleClass().add("testo-blocco-ora");
        VBox blocco = new VBox(intestazioneBlocco);
        if (badgeTimeout != null) {
            blocco.getStyleClass().add("in-timeout");
        }
        if (perAula) {
            blocco.getChildren().add(orario);
            if (altezza >= ALTEZZA_BLOCCO_CON_DOCENTE) {
                Label docente = new Label(p.getDocente().getCognome() + SPAZIO + p.getDocente().getNome());
                docente.getStyleClass().add("testo-blocco");
                blocco.getChildren().add(docente);
            }
        } else if (altezza >= ALTEZZA_BLOCCO_COMPLETO) {
            Label denominazione = new Label(p.getDenominazione());
            denominazione.getStyleClass().add("testo-blocco");
            blocco.getChildren().addAll(denominazione, orario);
        } else {
            blocco.getChildren().add(orario);
        }
        blocco.getStyleClass().addAll("blocco-prenotazione", CLASSE_TIPO + p.getTipo().name());
        if (gestore != null && !gestore.modificabile(p)) {
            blocco.getStyleClass().add("passata");
        }
        if (p.equals(selezionata)) {
            blocco.getStyleClass().add("selezionato");
        } else if (inSerieEvidenziata(p)) {
            blocco.getStyleClass().add("stessa-serie");
        } else if (attenuaAltre) {
            blocco.getStyleClass().add("attenuata");
        }
        blocco.setMinSize(larghezza, altezza);
        blocco.setPrefSize(larghezza, altezza);
        blocco.setMaxSize(larghezza, altezza);
        blocco.relocate(x, y);
        Rectangle ritaglio = new Rectangle(larghezza, altezza);
        ritaglio.setArcWidth(2 * RAGGIO_BLOCCO);
        ritaglio.setArcHeight(2 * RAGGIO_BLOCCO);
        blocco.setClip(ritaglio);
        if (!p.equals(selezionata)) {
            Tooltip.install(blocco, new Tooltip(descrizione(p)));
        }
        blocco.setOnMouseClicked(e -> {
            e.consume();
            if (e.getButton() != MouseButton.PRIMARY) {
                return;
            }
            if (!p.equals(selezionata)) {
                onSeleziona(p);
            }
            if (e.getClickCount() == 2 && alDoppioClic != null) {
                alDoppioClic.run();
            }
        });
        ancore.put(p, new BoundingBox(x, y, larghezza, altezza));
        griglia.getChildren().add(blocco);
    }

    /**
     * @brief Disegna il riquadro "+N altre" di un gruppo con prenotazioni non disegnate.
     *
     * Il riquadro è evidenziato come un blocco se tra le prenotazioni non
     * disegnate c'è quella selezionata (la sua scheda vi è accanto) o
     * un'occorrenza della serie in evidenza. Un clic apre l'elenco di tutte le
     * prenotazioni del gruppo, chiudendo la scheda eventualmente aperta, o lo
     * chiude se è già aperto.
     *
     * @param[in] gruppo Prenotazioni del gruppo, per ora di inizio.
     * @param[in] nascoste Prenotazioni del gruppo non disegnate.
     * @param[in] rettangolo Posizione e misure del riquadro.
     * @param[in] aperto `true` se l'elenco del gruppo è aperto.
     */
    private void disegnaAltre(final List<Prenotazione> gruppo, List<Prenotazione> nascoste, Bounds rettangolo,
            boolean aperto) {
        Label altre = new Label(PIU + nascoste.size() + (nascoste.size() == 1 ? ALTRA : ALTRE));
        altre.getStyleClass().add("altre-prenotazioni");
        boolean conSerie = false;
        for (Prenotazione p : nascoste) {
            conSerie = conSerie || inSerieEvidenziata(p);
        }
        if (aperto) {
            altre.getStyleClass().add("aperto");
        } else if (nascoste.contains(selezionata)) {
            altre.getStyleClass().add("selezionato");
        } else if (conSerie) {
            altre.getStyleClass().add("stessa-serie");
        } else if (attenuaAltre && !gruppo.contains(selezionata)) {
            altre.getStyleClass().add("attenuata");
        }
        altre.setMinSize(rettangolo.getWidth(), rettangolo.getHeight());
        altre.setPrefSize(rettangolo.getWidth(), rettangolo.getHeight());
        altre.setMaxSize(rettangolo.getWidth(), rettangolo.getHeight());
        altre.relocate(rettangolo.getMinX(), rettangolo.getMinY());
        Tooltip.install(altre, new Tooltip(MOSTRA_TUTTE));
        altre.setOnMouseClicked(e -> {
            e.consume();
            if (e.getButton() != MouseButton.PRIMARY) {
                return;
            }
            boolean deseleziona = !aperto && selezionata != null;
            elencoAperto = aperto ? null : gruppo.get(0);
            if (!aperto) {
                selezionata = null;
                serieEvidenziata = null;
            }
            ridisegna();
            if (deseleziona) {
                notificaSelezione();
            }
        });
        griglia.getChildren().add(altre);
    }

    /**
     * @brief Disegna l'elenco di tutte le prenotazioni di un gruppo, sotto il suo "+N altre".
     *
     * Il clic su una riga seleziona la prenotazione e ne apre la scheda.
     * Nella settimana, in fondo c'è il collegamento al giorno per aula, dove
     * le prenotazioni del gruppo stanno in colonne diverse.
     *
     * @param[in] gruppo Prenotazioni del gruppo, per ora di inizio.
     * @param[in] altre Rettangolo del riquadro "+N altre".
     * @param[in] altezzaGriglia Altezza della griglia.
     * @param[in] perAula `true` nel giorno per aula.
     */
    private void disegnaElenco(List<Prenotazione> gruppo, Bounds altre, double altezzaGriglia, boolean perAula) {
        VBox elenco = new VBox();
        elenco.getStyleClass().add("elenco-sovrapposte");
        LocalTime inizio = gruppo.get(0).getIntervallo().getOraInizio();
        LocalTime fine = inizio;
        for (Prenotazione p : gruppo) {
            fine = p.getIntervallo().getOraFine().isAfter(fine) ? p.getIntervallo().getOraFine() : fine;
        }
        Label titolo = new Label(gruppo.size() + PRENOTAZIONI + PUNTO + Formati.ora(inizio) + "–" + Formati.ora(fine));
        titolo.getStyleClass().add("titolo-elenco");
        elenco.getChildren().add(titolo);
        for (final Prenotazione p : gruppo) {
            Region barra = new Region();
            barra.getStyleClass().addAll("barra-tipo", "barra-" + p.getTipo().name());
            Label sopra = new Label(p.getAula().getCodice() + PUNTO + Dialoghi.orario(p.getIntervallo()));
            sopra.getStyleClass().add("riga-elenco-titolo");
            Label sotto = new Label(p.getDenominazione());
            sotto.getStyleClass().add("riga-elenco-testo");
            sopra.setMinWidth(0);
            sotto.setMinWidth(0);
            VBox testi = new VBox(sopra, sotto);
            testi.setMinWidth(0);
            HBox.setHgrow(testi, Priority.ALWAYS);
            HBox riga = new HBox(SPAZIO_RIGA, barra, testi);
            riga.getStyleClass().add("riga-elenco");
            if (p.equals(selezionata)) {
                riga.getStyleClass().add("selezionata");
            }
            riga.setOnMouseClicked(e -> {
                e.consume();
                onSeleziona(p);
            });
            elenco.getChildren().add(riga);
        }
        if (!perAula) {
            final LocalDate giorno = gruppo.get(0).getIntervallo().getData();
            Button vedi = new Button(VEDI_GIORNO);
            vedi.getStyleClass().setAll("link", "link-elenco");
            vedi.setMnemonicParsing(false);
            vedi.setOnAction(e -> apriGiorno(giorno));
            elenco.getChildren().add(vedi);
        }
        sovrapponi(elenco, LARGHEZZA_ELENCO);
        double altezza = elenco.prefHeight(LARGHEZZA_ELENCO);
        double[] limiti = limitiOrizzontali(LARGHEZZA_ELENCO);
        double x = Math.max(limiti[0], Math.min(altre.getMinX(), limiti[1]));
        double y = altre.getMaxY() + DISTANZA_SCHEDA;
        if (y + altezza > altezzaGriglia - MARGINE_SCHEDA) {
            y = Math.max(MARGINE_SCHEDA, altre.getMinY() - DISTANZA_SCHEDA - altezza);
        }
        elenco.relocate(x, y);
    }

    /**
     * @brief Disegna, accanto al blocco della prenotazione selezionata, la sua scheda.
     *
     * La scheda sta a destra del blocco se c'è posto nella parte visibile,
     * altrimenti a sinistra; in verticale parte dall'altezza del blocco senza
     * uscire dalla griglia. Appena aperta, se serve, la griglia scorre perché
     * la scheda si veda tutta.
     *
     * @param[in] altezzaGriglia Altezza della griglia.
     */
    private void disegnaScheda(double altezzaGriglia) {
        Bounds blocco = ancore.get(selezionata);
        if (blocco == null) {
            return;
        }
        VBox scheda = creaScheda(selezionata);
        sovrapponi(scheda, LARGHEZZA_SCHEDA);
        double altezza = scheda.prefHeight(LARGHEZZA_SCHEDA);
        double[] limiti = limitiOrizzontali(LARGHEZZA_SCHEDA);
        double x = blocco.getMaxX() + DISTANZA_SCHEDA;
        if (x > limiti[1]) {
            x = blocco.getMinX() - DISTANZA_SCHEDA - LARGHEZZA_SCHEDA;
        }
        if (x < limiti[0]) {
            x = Math.max(limiti[0], Math.min(blocco.getMaxX() + DISTANZA_SCHEDA, limiti[1]));
        }
        double y = Math.max(MARGINE_SCHEDA, Math.min(blocco.getMinY(), altezzaGriglia - altezza - MARGINE_SCHEDA));
        scheda.relocate(x, y);
        if (scorriAllaScheda) {
            scorriAllaScheda = false;
            mostraInAltezza(y, altezza, altezzaGriglia);
        }
    }

    /**
     * @brief Aggiunge sopra la griglia un riquadro (scheda o elenco) e ne applica lo stile, per poterlo misurare.
     *
     * I clic sul riquadro non arrivano alla griglia, dove chiuderebbero scheda ed elenco.
     *
     * @param[in,out] riquadro Riquadro da aggiungere.
     * @param[in] larghezza Larghezza del riquadro.
     */
    private void sovrapponi(Region riquadro, double larghezza) {
        riquadro.setMinWidth(larghezza);
        riquadro.setPrefWidth(larghezza);
        riquadro.setMaxWidth(larghezza);
        riquadro.setOnMouseClicked(Event::consume);
        griglia.getChildren().add(riquadro);
        riquadro.applyCss();
    }

    /**
     * @brief Restituisce le posizioni orizzontali possibili per un riquadro sopra la griglia.
     *
     * Il riquadro deve stare nella parte visibile della griglia, a destra
     * della colonna delle ore.
     *
     * @param[in] larghezza Larghezza del riquadro.
     * @return Posizione minima e massima del bordo sinistro.
     */
    private double[] limitiOrizzontali(double larghezza) {
        double scarto = scarto();
        double vista = Math.min(scorrimento.getViewportBounds().getWidth(), larghezzaGriglia);
        double minimo = scarto + LARGHEZZA_ORE + MARGINE_SCHEDA;
        double massimo = Math.max(minimo, scarto + vista - larghezza - MARGINE_SCHEDA);
        return new double[] {minimo, massimo};
    }

    /**
     * @brief Fa scorrere la griglia in verticale perché un riquadro si veda tutto.
     *
     * @param[in] y Bordo superiore del riquadro.
     * @param[in] altezza Altezza del riquadro.
     * @param[in] altezzaGriglia Altezza della griglia.
     */
    private void mostraInAltezza(double y, double altezza, double altezzaGriglia) {
        double vista = scorrimento.getViewportBounds().getHeight();
        double eccesso = altezzaGriglia - vista;
        if (eccesso <= 0) {
            return;
        }
        double inizio = scorrimento.getVvalue() * eccesso;
        double nuovo = inizio;
        if (y + altezza + MARGINE_SCHEDA > inizio + vista) {
            nuovo = y + altezza + MARGINE_SCHEDA - vista;
        }
        if (y - MARGINE_SCHEDA < nuovo) {
            nuovo = y - MARGINE_SCHEDA;
        }
        scorrimento.setVvalue(Math.max(0, Math.min(eccesso, nuovo)) / eccesso);
    }

    /**
     * @brief Crea la scheda di una prenotazione: tipo, denominazione, dati e comandi.
     *
     * Per una prenotazione già iniziata o trascorsa il pulsante Modifica è
     * attenuato e una nota spiega che si può solo cancellare (FI4.11).
     *
     * @param[in] p Prenotazione selezionata.
     * @return La scheda.
     */
    private VBox creaScheda(Prenotazione p) {
        Intervallo intervallo = p.getIntervallo();
        Label tipo = new Label(p.getTipo().getEtichetta());
        tipo.getStyleClass().addAll("badge-tipo", CLASSE_TIPO + p.getTipo().name());
        tipo.setMinWidth(Region.USE_PREF_SIZE);
        HBox testa = new HBox(SPAZIO_RIGA, tipo);
        testa.setAlignment(Pos.CENTER_LEFT);
        Label badgeTimeout = badgeTimeout(p, false);
        if (badgeTimeout != null) {
            testa.getChildren().add(badgeTimeout);
        }
        if (p.getSerie().isPresent()) {
            Label serie = new Label(SERIE_SETTIMANALE,
                    Dialoghi.icona(Dialoghi.ICONA_SERIE, "icona-14", "tratto-grigio"));
            serie.getStyleClass().add("serie-scheda");
            testa.getChildren().add(serie);
        }
        Region spazio = new Region();
        HBox.setHgrow(spazio, Priority.ALWAYS);
        Button chiudi = new Button();
        chiudi.getStyleClass().setAll("bottone-azione");
        chiudi.setGraphic(Dialoghi.icona(Dialoghi.ICONA_CHIUDI, "icona-14", "tratto-grigio"));
        chiudi.setTooltip(new Tooltip(CHIUDI));
        chiudi.setFocusTraversable(false);
        chiudi.setOnAction(e -> deseleziona());
        testa.getChildren().addAll(spazio, chiudi);

        Label titolo = new Label(p.getDenominazione());
        titolo.getStyleClass().add("titolo-scheda");
        titolo.setWrapText(true);

        GridPane dati = new GridPane();
        dati.setHgap(SPAZIO_DATI);
        dati.setVgap(RIGHE_DATI);
        ColumnConstraints chiavi = new ColumnConstraints();
        chiavi.setMinWidth(Region.USE_PREF_SIZE);
        ColumnConstraints valori = new ColumnConstraints();
        valori.setHgrow(Priority.ALWAYS);
        valori.setFillWidth(true);
        dati.getColumnConstraints().addAll(chiavi, valori);
        LocalDate data = intervallo.getData();
        aggiungiDato(dati, QUANDO, new VBox(
                Dialoghi.valore(Dialoghi.giorno(data) + SPAZIO + Formati.data(data), "valore-scheda"),
                Dialoghi.valore(Dialoghi.orario(intervallo), "valore-scheda-secondario")));
        Label codice = Dialoghi.chipCodice(p.getAula().getCodice());
        codice.getStyleClass().add("chip-codice-piccolo");
        Label nomeAula = Dialoghi.valore(p.getAula().getNome(), "valore-scheda");
        nomeAula.setMinWidth(0);
        HBox aula = new HBox(SPAZIO_RIGA, codice, nomeAula);
        aula.setAlignment(Pos.CENTER_LEFT);
        aggiungiDato(dati, AULA, aula);
        aggiungiDato(dati, DOCENTE, new VBox(
                Dialoghi.valore(p.getDocente().getCognome() + SPAZIO + p.getDocente().getNome(), "valore-scheda"),
                Dialoghi.valore(p.getDocente().getEmail(), "valore-scheda-secondario")));
        if (p.getSerie().isPresent()) {
            aggiungiDato(dati, RICORRENZA, Dialoghi.valore(
                    OGNI_SETTIMANA_FINO_AL + Formati.data(p.getSerie().get().getDataTermine()), "valore-scheda"));
        }

        VBox scheda = new VBox(testa, titolo, dati);
        scheda.getStyleClass().add("scheda-prenotazione");
        boolean modificabile = gestore == null || gestore.modificabile(p);
        if (!modificabile) {
            Label nota = Dialoghi.valore(SOLO_CANCELLARE, "nota-scheda");
            nota.setMaxWidth(Double.MAX_VALUE);
            scheda.getChildren().add(nota);
        }
        Button modifica = new Button(MODIFICA, Dialoghi.icona(Dialoghi.ICONA_MATITA, "icona-14", "tratto-scuro"));
        modifica.getStyleClass().addAll("bottone", "bottone-piccolo");
        if (!modificabile) {
            modifica.getStyleClass().add("attenuato");
            modifica.setTooltip(new Tooltip(SOLO_CANCELLARE));
        }
        modifica.setMnemonicParsing(false);
        modifica.setMinWidth(Region.USE_PREF_SIZE);
        modifica.setOnAction(e -> {
            if (alDoppioClic != null) {
                alDoppioClic.run();
            }
        });
        Button elimina = new Button(ELIMINA, Dialoghi.icona(Dialoghi.ICONA_CESTINO, "icona-14", "tratto-rosso"));
        elimina.getStyleClass().addAll("bottone", "bottone-piccolo", "bottone-testo-rosso");
        elimina.setMnemonicParsing(false);
        elimina.setMinWidth(Region.USE_PREF_SIZE);
        elimina.setOnAction(e -> {
            if (alElimina != null) {
                alElimina.run();
            }
        });
        HBox piede = new HBox(SPAZIO_RIGA, modifica, elimina);
        piede.getStyleClass().add("piede-scheda");
        scheda.getChildren().add(piede);
        return scheda;
    }

    /**
     * @brief Aggiunge una riga etichetta | valore ai dati della scheda.
     *
     * @param[in,out] dati Griglia dei dati.
     * @param[in] etichetta Etichetta della riga.
     * @param[in] valore Valore della riga.
     */
    private static void aggiungiDato(GridPane dati, String etichetta, Node valore) {
        Label chiave = new Label(etichetta);
        chiave.getStyleClass().add("chiave-dettaglio");
        chiave.setMinWidth(Region.USE_PREF_SIZE);
        GridPane.setValignment(chiave, VPos.TOP);
        dati.addRow(dati.getRowCount(), chiave, valore);
    }

    /**
     * @brief Chiude elenco e scheda, togliendo selezione ed evidenza della serie: clic sulla parte vuota della griglia.
     */
    private void chiudi() {
        if (selezionata != null || elencoAperto != null || serieEvidenziata != null) {
            deseleziona();
        }
    }

    /**
     * @brief Toglie la selezione e l'evidenza della serie, e chiude scheda ed elenco.
     */
    private void deseleziona() {
        boolean cambia = selezionata != null;
        selezionata = null;
        serieEvidenziata = null;
        elencoAperto = null;
        ridisegna();
        if (cambia) {
            notificaSelezione();
        }
    }

    /**
     * @brief Dice se una prenotazione è un'occorrenza della serie in evidenza.
     *
     * @param[in] p Prenotazione.
     * @return `true` se c'è una serie in evidenza e `p` ne fa parte.
     */
    private boolean inSerieEvidenziata(Prenotazione p) {
        return serieEvidenziata != null && serieEvidenziata.equals(p.getSerie().orElse(null));
    }

    /**
     * @brief Tasto Esc: chiude l'elenco, poi la scheda (e l'evidenza della serie), poi torna dal giorno per aula alla settimana.
     *
     * Agisce solo mentre il calendario è visibile.
     *
     * @param[in,out] e Evento del tasto; è consumato se il tasto ha avuto effetto.
     */
    private void onTasto(KeyEvent e) {
        if (e.getCode() != KeyCode.ESCAPE || !visibile()) {
            return;
        }
        if (elencoAperto != null) {
            elencoAperto = null;
            ridisegna();
        } else if (selezionata != null || serieEvidenziata != null) {
            deseleziona();
        } else if (giornoAperto != null) {
            onTornaSettimana();
        } else {
            return;
        }
        e.consume();
    }

    /**
     * @brief Dice se il calendario è visibile: lui e tutti i nodi che lo contengono.
     *
     * @return `true` se il calendario è mostrato nella finestra.
     */
    private boolean visibile() {
        if (radice.getScene() == null) {
            return false;
        }
        for (Node nodo = radice; nodo != null; nodo = nodo.getParent()) {
            if (!nodo.isVisible()) {
                return false;
            }
        }
        return true;
    }

    /**
     * @brief Esegue l'azione registrata per il cambio della selezione, se c'è.
     */
    private void notificaSelezione() {
        if (alCambioSelezione != null) {
            alCambioSelezione.run();
        }
    }

    /**
     * @brief Descrive per intero una prenotazione, per il suggerimento del suo blocco.
     *
     * @param[in] p Prenotazione.
     * @return Data e orario, aula, docente, tipo e denominazione, su più righe.
     */
    /**
     * @brief Crea il badge "In timeout" se l'aula della prenotazione è indisponibile nella sua data.
     *
     * @param[in] p Prenotazione da verificare.
     * @param[in] compatto `true` per il formato ridotto dentro i blocchi del calendario.
     * @return Il badge configurato, oppure `null` se l'aula è disponibile.
     */
    private static Label badgeTimeout(Prenotazione p, boolean compatto) {
        if (!p.getAula().isIndisponibileIn(p.getIntervallo().getData())) {
            return null;
        }
        PeriodoIndisponibilita periodo = p.getAula().getIndisponibilita().get();
        Label badge = new Label("In timeout");
        badge.getStyleClass().add("badge-indisponibile");
        if (compatto) {
            badge.getStyleClass().add("badge-indisponibile-calendario");
        }
        badge.setMinWidth(Region.USE_PREF_SIZE);
        Tooltip.install(badge, new Tooltip(String.format(
                "Aula non disponibile tra %s e %s: prenotazione non cancellata (in timeout).",
                Formati.data(periodo.getDataInizio()), Formati.data(periodo.getDataFine()))));
        return badge;
    }

    private static String descrizione(Prenotazione p) {
        Intervallo intervallo = p.getIntervallo();
        List<String> righe = new ArrayList<>();
        Collections.addAll(righe,
                Dialoghi.giornoBreve(intervallo.getData()) + SPAZIO + Formati.data(intervallo.getData())
                        + PUNTO + Dialoghi.orario(intervallo),
                p.getAula().getCodice() + PUNTO + p.getAula().getNome(),
                p.getDocente().getCognome() + SPAZIO + p.getDocente().getNome(),
                p.getTipo().getEtichetta() + PUNTO + p.getDenominazione());
        if (p.getAula().isIndisponibileIn(intervallo.getData())) {
            PeriodoIndisponibilita periodo = p.getAula().getIndisponibilita().get();
            righe.add(String.format("In timeout (aula non disponibile %s – %s)",
                    Formati.data(periodo.getDataInizio()), Formati.data(periodo.getDataFine())));
        }
        return String.join("\n", righe);
    }
}
