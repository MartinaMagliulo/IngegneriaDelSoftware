/**
 * @file AuleController.java
 * @brief Definisce la classe AuleController.
 * @author Martina Magliulo
 * @date 14 dicembre 2026
 * @version 1.3
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.CriteriAule;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.PeriodoIndisponibilita;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.notifiche.InvioPreparato;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import it.unisa.diem.isitfree.servizi.GestoreAule;
import it.unisa.diem.isitfree.servizi.GestorePrenotazioni;
import it.unisa.diem.isitfree.servizi.OperazioneNonConsentitaException;
import it.unisa.diem.isitfree.util.Formati;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

/**
 * @brief Controller della sezione Aule: elenco, ricerca e comandi (UC1-UC4).
 *
 * Legge i campi di ricerca, chiama GestoreAule e mostra il risultato o
 * l'errore ricevuto. Non contiene regole: se un dato è valido o se un'aula si
 * può eliminare lo decide il gestore.
 *
 * La ricerca parte mentre l'Operatore scrive (IU1.3). Edificio, piano e
 * strumentazione (IU1.6, FI1.16) si scelgono nel pannello "Filtri"; i filtri
 * attivi compaiono come etichette nella riga di stato.
 *
 * @see GestoreAule
 * @see CriteriAule
 * @see ModuloAulaController
 * @see Dialoghi
 */
public class AuleController {

    /** @brief Messaggio dell'elenco vuoto quando l'archivio non ha aule. */
    private static final String NESSUNA_AULA_PRESENTE = "Nessuna aula presente";

    /** @brief Spiegazione dell'elenco vuoto quando l'archivio non ha aule. */
    private static final String TESTO_ARCHIVIO_VUOTO =
            "L'archivio non contiene ancora aule. Aggiungi la prima per poterla cercare e prenotare.";

    /** @brief Messaggio dell'elenco vuoto quando nessuna aula soddisfa i criteri (UC4). */
    private static final String NESSUNA_AULA_TROVATA = "Nessuna aula trovata";

    /** @brief Spiegazione dell'elenco vuoto quando nessuna aula soddisfa i criteri. */
    private static final String TESTO_NESSUN_RISULTATO = "Nessuna aula soddisfa tutti i criteri inseriti.";

    /** @brief Motivo mostrato se la capienza minima non è un numero intero (FI1.19). */
    private static final String MOTIVO_CAPIENZA = "inserire un numero intero maggiore di zero";

    /** @brief Nome del campo della capienza minima negli errori del dominio. */
    private static final String CAMPO_CAPIENZA_MINIMA = "capienzaMinima";

    /** @brief Voce "nessun filtro" degli elenchi di edificio e piano. */
    private static final String TUTTI = "Tutti";

    /** @brief Nome al singolare per il conteggio. */
    private static final String AULA = "aula";

    /** @brief Nome al plurale per il conteggio. */
    private static final String AULE = "aule";

    /** @brief Parola tra il numero di risultati e il totale (es. "4 di 12 aule"). */
    private static final String DI = " di ";

    /** @brief Testo della selezione vuota. */
    private static final String NESSUNA_SELEZIONE = "Nessuna aula selezionata";

    /** @brief Prefisso del testo della selezione. */
    private static final String SELEZIONATA = "Selezionata: ";

    /** @brief Separatore tra codice e nome di un'aula. */
    private static final String PUNTO = " · ";

    /** @brief Prefisso dell'etichetta del filtro per edificio. */
    private static final String EDIFICIO = "Edificio ";

    /** @brief Prefisso dell'etichetta del filtro per piano. */
    private static final String PIANO = "Piano ";

    /** @brief Unità della capienza. */
    private static final String POSTI = "posti";

    /** @brief Suggerimento del pulsante di modifica in una riga. */
    private static final String MODIFICA = "Modifica";

    /** @brief Suggerimento del pulsante di eliminazione in una riga. */
    private static final String ELIMINA = "Elimina";

    /** @brief Suggerimento del pulsante di indisponibilità quando l'aula è disponibile. */
    private static final String RENDI_NON_DISPONIBILE = "Rendi non disponibile";

    /** @brief Suggerimento del pulsante di indisponibilità quando l'aula è già non disponibile. */
    private static final String GESTISCI_INDISPONIBILITA = "Gestisci indisponibilità";

    /** @brief Testo del badge di un'aula temporaneamente indisponibile: data fine. */
    private static final String BADGE_NON_DISPONIBILE = "Non disponibile fino al %s";

    /** @brief Suggerimento del badge di indisponibilità: data inizio e data fine. */
    private static final String TOOLTIP_NON_DISPONIBILE = "Aula non disponibile tra %s e %s";

    /** @brief Titolo della conferma di eliminazione (IU4.1). */
    private static final String TITOLO_ELIMINA = "Eliminare l'aula?";

    /** @brief Descrizione della conferma di eliminazione. */
    private static final String DESCRIZIONE_ELIMINA =
            "L'aula verrà rimossa dall'archivio. L'operazione non si può annullare.";

    /** @brief Pulsante della conferma di eliminazione. */
    private static final String PULSANTE_ELIMINA = "Elimina aula";

    /** @brief Titolo del dialogo di blocco (FI1.18, FI1.24, IU4.5). */
    private static final String TITOLO_BLOCCO = "L'aula ha prenotazioni associate";

    /** @brief Descrizione del dialogo di blocco. */
    private static final String DESCRIZIONE_BLOCCO = "Finché ha prenotazioni, passate o future, l'aula "
            + "non si può eliminare. Puoi eliminarle tutte qui e procedere poi all'eliminazione dell'aula.";

    /** @brief Nota del dialogo di blocco con più prenotazioni future (FI6.18). */
    private static final String NOTA_BLOCCO = "Tutte le prenotazioni elencate saranno cancellate. Per le %d "
            + "non ancora iniziate i docenti riceveranno un'e-mail con causa «Aula Cancellata». Al termine "
            + "potrai confermare l'eliminazione dell'aula. L'operazione non si può annullare.";

    /** @brief Nota del dialogo di blocco con una sola prenotazione futura. */
    private static final String NOTA_BLOCCO_UNA = "Tutte le prenotazioni elencate saranno cancellate. Per "
            + "quella non ancora iniziata il docente riceverà un'e-mail con causa «Aula Cancellata». Al "
            + "termine potrai confermare l'eliminazione dell'aula. L'operazione non si può annullare.";

    /** @brief Nota del dialogo di blocco quando tutte le prenotazioni sono già iniziate o passate. */
    private static final String NOTA_BLOCCO_PASSATE = "Tutte le prenotazioni elencate, già passate, saranno "
            + "cancellate. Al termine potrai confermare l'eliminazione dell'aula. L'operazione non si può "
            + "annullare.";

    /** @brief Pulsante del dialogo di blocco (FI1.25). */
    private static final String PULSANTE_ELIMINA_PRENOTAZIONI = "Elimina tutte le prenotazioni";

    /** @brief Titolo dell'avviso dopo la cancellazione delle prenotazioni dell'aula. */
    private static final String PRENOTAZIONI_ELIMINATE = "Prenotazioni eliminate";

    /** @brief Testo dell'avviso dopo la cancellazione delle prenotazioni dell'aula. */
    private static final String PRENOTAZIONI_RIMOSSE = "Le prenotazioni dell'aula %s sono state cancellate.";

    /** @brief Titolo dell'errore quando le prenotazioni non si sono potute cancellare. */
    private static final String ERRORE_PRENOTAZIONI = "Impossibile cancellare le prenotazioni";

    /** @brief Intestazioni delle colonne della tabellina delle prenotazioni. */
    private static final String[] COLONNE_PRENOTAZIONI = {"Data", "Orario", "Docente", "Attività"};

    /** @brief Larghezze preferite delle colonne della tabellina delle prenotazioni. */
    private static final double[] LARGHEZZE_PRENOTAZIONI = {125, 105, 130, 175};

    /** @brief Righe della tabellina visibili senza scorrere. */
    private static final int RIGHE_VISIBILI = 5;

    /** @brief Altezza di una riga della tabellina (`tabella-compatta`). */
    private static final double ALTEZZA_RIGA = 34;

    /** @brief Spazio tra parole. */
    private static final String SPAZIO = " ";

    /** @brief Valore della riga "Prenotazioni" di un'aula eliminabile. */
    private static final String NESSUNA_ASSOCIATA = "Nessuna associata";

    /** @brief Titolo dell'avviso dopo l'eliminazione. */
    private static final String AULA_ELIMINATA = "Aula eliminata";

    /** @brief Fine del testo dell'avviso dopo l'eliminazione. */
    private static final String RIMOSSA = " è stata rimossa dall'archivio.";

    /** @brief Etichette della tabellina dei dialoghi. */
    private static final String ETICHETTA_CODICE = "Codice";
    /** @brief Etichetta del nome nei dialoghi. */
    private static final String ETICHETTA_NOME = "Nome";
    /** @brief Etichetta della posizione nei dialoghi. */
    private static final String ETICHETTA_POSIZIONE = "Posizione";
    /** @brief Etichetta della capienza nei dialoghi. */
    private static final String ETICHETTA_CAPIENZA = "Capienza";
    /** @brief Etichetta delle prenotazioni nei dialoghi. */
    private static final String ETICHETTA_PRENOTAZIONI = "Prenotazioni";

    /** @brief File FXML del modulo di inserimento e modifica. */
    private static final String FXML_MODULO = "ModuloAula.fxml";

    /** @brief File FXML del modulo di gestione dell'indisponibilità temporanea. */
    private static final String FXML_INDISPONIBILITA = "ModuloIndisponibilita.fxml";

    /** @brief Distanza verticale tra il pulsante "Filtri" e il pannello. */
    private static final double DISTANZA_PANNELLO = 8;

    /** @brief Pesi della larghezza dei campi Nome, Codice e Capienza nella banda di ricerca. */
    private static final double[] PESI_BANDA = {1.6, 1.4, 1};

    private GestoreAule gestore;
    private GestorePrenotazioni gestorePrenotazioni;
    private CriteriAule criteri;
    private ModuloAulaController modulo;
    private ModuloIndisponibilitaController moduloIndisponibilita;

    /** @brief Azione da eseguire dopo ogni modifica dell'archivio (contatori del menu). */
    private Runnable alCambiamento;
    /** @brief `true` mentre il controller aggiorna i campi, per non ripetere la ricerca. */
    private boolean inAggiornamento;
    /** @brief Caselle delle dotazioni del pannello dei filtri. */
    private final Map<Dotazione, CheckBox> caselleDotazioni = new EnumMap<>(Dotazione.class);
    /** @brief Filtro sugli eventi che chiude il pannello dei filtri con un clic fuori. */
    private EventHandler<MouseEvent> chiusuraPannello;
    /** @brief Filtro sugli eventi che chiude il pannello dei filtri con Esc. */
    private EventHandler<KeyEvent> chiusuraConEsc;

    /** @brief Radice della sezione. */
    @FXML
    private VBox radice;
    /** @brief Riquadro con banda di ricerca, riga di stato e tabella. */
    @FXML
    private VBox card;
    /** @brief Banda di ricerca. */
    @FXML
    private HBox banda;
    /** @brief Colonna del campo Nome. */
    @FXML
    private VBox colonnaNome;
    /** @brief Colonna del campo Codice. */
    @FXML
    private VBox colonnaCodice;
    /** @brief Colonna del campo Capienza minima. */
    @FXML
    private VBox colonnaCapienza;
    /** @brief Riquadro del campo Nome. */
    @FXML
    private HBox campoNome;
    /** @brief Riquadro del campo Codice. */
    @FXML
    private HBox campoCodice;
    /** @brief Riquadro del campo Capienza minima. */
    @FXML
    private HBox campoCapienza;
    /** @brief Testo cercato nel nome (ricerca parziale, FI1.8). */
    @FXML
    private TextField nome;
    /** @brief Codice cercato (ricerca esatta, FI1.9). */
    @FXML
    private TextField codice;
    /** @brief Capienza minima (FI1.10). */
    @FXML
    private TextField capienza;
    /** @brief Messaggio di errore della capienza minima (FI1.19). */
    @FXML
    private Label erroreCapienza;
    /** @brief Pulsante che apre il pannello dei filtri. */
    @FXML
    private Button bottoneFiltri;
    /** @brief Numero di filtri attivi del pannello. */
    @FXML
    private Label numeroFiltri;
    /** @brief Pulsante "Aggiungi aula" della banda di ricerca. */
    @FXML
    private Button aggiungiBanda;
    /** @brief Conteggio delle aule mostrate. */
    @FXML
    private Label conteggio;
    /** @brief Etichette dei filtri attivi. */
    @FXML
    private HBox chipFiltri;
    /** @brief Collegamento "Azzera tutto". */
    @FXML
    private Button azzeraTutto;
    /** @brief Testo della selezione corrente. */
    @FXML
    private Label infoSelezione;
    /** @brief Pulsante "Modifica" della riga di stato. */
    @FXML
    private Button modifica;
    /** @brief Pulsante "Indisponibilità" della riga di stato. */
    @FXML
    private Button indisponibilita;
    /** @brief Pulsante "Elimina" della riga di stato. */
    @FXML
    private Button elimina;
    /** @brief Tabella delle aule. */
    @FXML
    private TableView<Aula> tabella;
    /** @brief Colonna del codice. */
    @FXML
    private TableColumn<Aula, Aula> colonnaTabCodice;
    /** @brief Colonna del nome. */
    @FXML
    private TableColumn<Aula, Aula> colonnaTabNome;
    /** @brief Colonna dell'edificio. */
    @FXML
    private TableColumn<Aula, Aula> colonnaTabEdificio;
    /** @brief Colonna del piano. */
    @FXML
    private TableColumn<Aula, Aula> colonnaTabPiano;
    /** @brief Colonna della capienza. */
    @FXML
    private TableColumn<Aula, Aula> colonnaTabCapienza;
    /** @brief Colonna della strumentazione. */
    @FXML
    private TableColumn<Aula, Aula> colonnaTabStrumentazione;
    /** @brief Colonna dei comandi di riga. */
    @FXML
    private TableColumn<Aula, Aula> colonnaTabAzioni;
    /** @brief Titolo dell'elenco vuoto. */
    @FXML
    private Label titoloVuoto;
    /** @brief Spiegazione dell'elenco vuoto. */
    @FXML
    private Label testoVuoto;
    /** @brief Pulsante "Azzera tutto" dell'elenco vuoto. */
    @FXML
    private Button azzeraVuoto;
    /** @brief Pulsante "Aggiungi aula" dell'elenco vuoto. */
    @FXML
    private Button aggiungiVuoto;
    /** @brief Strato sopra la tabella che contiene il pannello dei filtri. */
    @FXML
    private Pane stratoFiltri;
    /** @brief Pannello dei filtri. */
    @FXML
    private VBox pannelloFiltri;
    /** @brief Edificio richiesto (FI1.11). */
    @FXML
    private ComboBox<String> edificio;
    /** @brief Piano richiesto (FI1.17). */
    @FXML
    private ComboBox<String> piano;
    /** @brief Contenitore delle caselle delle dotazioni. */
    @FXML
    private VBox opzioniDotazioni;

    /**
     * @brief Prepara tabella, campi di ricerca e pannello dei filtri.
     *
     * È chiamato da JavaFX dopo il caricamento del file FXML.
     */
    @FXML
    private void initialize() {
        Dialoghi.arrotonda(card, 10);
        configuraTabella();
        nome.textProperty().addListener((o, prima, ora) -> aggiornaSeLibero());
        codice.textProperty().addListener((o, prima, ora) -> aggiornaSeLibero());
        capienza.textProperty().addListener((o, prima, ora) -> aggiornaSeLibero());
        edificio.getItems().setAll(TUTTI);
        edificio.getSelectionModel().select(TUTTI);
        piano.getItems().setAll(TUTTI);
        piano.getSelectionModel().select(TUTTI);
        edificio.valueProperty().addListener((o, prima, ora) -> aggiornaSeLibero());
        piano.valueProperty().addListener((o, prima, ora) -> aggiornaSeLibero());
        for (Dotazione dotazione : Dotazione.values()) {
            opzioniDotazioni.getChildren().add(creaOpzioneDotazione(dotazione));
        }
        banda.widthProperty().addListener((o, prima, ora) -> proporzionaBanda());
        bottoneFiltri.widthProperty().addListener((o, prima, ora) -> proporzionaBanda());
        stratoFiltri.widthProperty().addListener((o, prima, ora) -> posizionaPannello());
        chiusuraPannello = e -> {
            Node bersaglio = e.getPickResult().getIntersectedNode();
            if (!contiene(pannelloFiltri, bersaglio) && !contiene(bottoneFiltri, bersaglio)) {
                onChiudiFiltri();
            }
        };
        chiusuraConEsc = e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                e.consume();
                onChiudiFiltri();
            }
        };
        mostraStatoVuoto(true);
        conteggio.setText(0 + " " + AULE);
        aggiornaSelezione();
    }

    /**
     * @brief Collega il controller alla logica applicativa.
     *
     * Carica anche il modulo di inserimento e modifica e lo collega allo
     * stesso gestore.
     *
     * @pre `gestore != null`
     * @post I criteri di ricerca sono vuoti e l'elenco mostra tutte le aule.
     *
     * @param[in] gestore Gestore della sezione Aule.
     * @see FinestraPrincipaleController#avvia
     */
    public void collega(GestoreAule gestore, GestorePrenotazioni gestorePrenotazioni) {
        this.gestore = gestore;
        this.gestorePrenotazioni = gestorePrenotazioni;
        this.criteri = new CriteriAule();
        FXMLLoader caricatore = new FXMLLoader(AuleController.class.getResource(FXML_MODULO));
        try {
            caricatore.load();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        modulo = caricatore.getController();
        modulo.collega(gestore);
        FXMLLoader caricatoreIndisp =
                new FXMLLoader(AuleController.class.getResource(FXML_INDISPONIBILITA));
        try {
            caricatoreIndisp.load();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        moduloIndisponibilita = caricatoreIndisp.getController();
        moduloIndisponibilita.collega(gestore);
        azzeraCampi();
        aggiornaElenco();
    }

    /**
     * @brief Ricalcola l'elenco delle aule con i criteri di ricerca impostati (UC4).
     *
     * Legge i campi di ricerca, aggiorna i criteri e chiede le aule al
     * gestore. Una capienza minima non valida è segnalata nel campo (FI1.19)
     * e non filtra l'elenco finché non è corretta. Se nessuna aula soddisfa i
     * criteri mostra un messaggio al posto dell'elenco.
     *
     * @see GestoreAule#cerca(CriteriAule)
     */
    @FXML
    public void aggiornaElenco() {
        if (gestore == null) {
            return;
        }
        inAggiornamento = true;
        try {
            List<Aula> tutte = gestore.cerca(new CriteriAule());
            aggiornaScelte(tutte);
            criteri.setNome(nome.getText());
            criteri.setCodice(codice.getText());
            impostaCapienzaMinima();
            criteri.setEdificio(TUTTI.equals(edificio.getValue()) ? null : edificio.getValue());
            criteri.setPiano(TUTTI.equals(piano.getValue()) || piano.getValue() == null
                    ? null : Integer.valueOf(piano.getValue()));
            Set<Dotazione> richieste = dotazioniSpuntate();
            criteri.setDotazioni(richieste.isEmpty() ? null : richieste);

            List<Aula> trovate = gestore.cerca(criteri);
            Aula selezionata = tabella.getSelectionModel().getSelectedItem();
            tabella.getItems().setAll(trovate);
            tabella.refresh();
            if (selezionata != null && trovate.contains(selezionata)) {
                tabella.getSelectionModel().select(selezionata);
            } else {
                tabella.getSelectionModel().clearSelection();
            }
            boolean criteriAttivi = criteriAttivi();
            String nomeTotale = tutte.size() == 1 ? AULA : AULE;
            conteggio.setText(criteriAttivi
                    ? trovate.size() + DI + tutte.size() + " " + nomeTotale
                    : tutte.size() + " " + nomeTotale);
            azzeraTutto.setVisible(criteriAttivi);
            azzeraTutto.setManaged(criteriAttivi);
            aggiornaEtichetteFiltri();
            mostraStatoVuoto(tutte.isEmpty());
            aggiornaSelezione();
        } finally {
            inAggiornamento = false;
        }
    }

    /**
     * @brief Apre il modulo per inserire una nuova aula (UC1) e poi aggiorna l'elenco.
     *
     * Dopo l'inserimento la nuova aula è selezionata, se soddisfa i criteri
     * di ricerca impostati.
     *
     * @see ModuloAulaController#nuova()
     */
    @FXML
    public void onAggiungi() {
        if (gestore == null) {
            return;
        }
        onChiudiFiltri();
        modulo.nuova();
        dopoModulo();
    }

    /**
     * @brief Apre il modulo per modificare l'aula selezionata (UC2) e poi aggiorna l'elenco.
     *
     * @see ModuloAulaController#modifica(Aula)
     */
    @FXML
    public void onModifica() {
        Aula aula = tabella.getSelectionModel().getSelectedItem();
        if (gestore == null || aula == null) {
            return;
        }
        modulo.modifica(aula);
        dopoModulo();
    }

    /**
     * @brief Apre il modulo di gestione dell'indisponibilità temporanea per l'aula selezionata (UC19).
     */
    @FXML
    public void onIndisponibilita() {
        Aula aula = tabella.getSelectionModel().getSelectedItem();
        if (gestore == null || aula == null) {
            return;
        }
        moduloIndisponibilita.apriPer(aula);
        if (moduloIndisponibilita.haModificato()) {
            aggiornaElenco();
            notificaCambiamento();
        }
    }

    /**
     * @brief Elimina l'aula selezionata, dopo i controlli e la conferma (UC3).
     *
     * Chiede al gestore quante prenotazioni ha l'aula: se ne ha, non la
     * elimina e mostra il numero con l'elenco delle prenotazioni (FI1.18,
     * FI1.24, IU4.5), offrendo un pulsante per cancellarle tutte con un clic
     * (FI1.25, con e-mail ai docenti con causa «Aula Cancellata», FI6.18) e
     * aprire poi la schermata di conferma dell'eliminazione dell'aula; se
     * invece non ha prenotazioni apre direttamente quella schermata (IU4.1).
     *
     * @see GestoreAule#contaPrenotazioni(Aula)
     * @see GestoreAule#elimina(Aula)
     */
    @FXML
    public void onElimina() {
        Aula aula = tabella.getSelectionModel().getSelectedItem();
        if (gestore == null || aula == null) {
            return;
        }
        int prenotazioni = gestore.contaPrenotazioni(aula);
        if (prenotazioni > 0) {
            proponiEliminazionePrenotazioni(aula);
            return;
        }
        confermaEdEliminaAula(aula);
    }

    /**
     * @brief Mostra le prenotazioni dell'aula e, se l'Operatore lo chiede, le cancella tutte per poi confermare l'eliminazione dell'aula (FI1.24, FI1.25).
     *
     * @param[in] aula Aula da eliminare, con almeno una prenotazione.
     */
    private void proponiEliminazionePrenotazioni(final Aula aula) {
        List<Prenotazione> prenotazioni = gestore.prenotazioniDi(aula);
        int future = 0;
        for (Prenotazione prenotazione : prenotazioni) {
            if (gestorePrenotazioni.modificabile(prenotazione)) {
                future++;
            }
        }
        String nota = future == 0 ? NOTA_BLOCCO_PASSATE
                : future == 1 ? NOTA_BLOCCO_UNA : String.format(NOTA_BLOCCO, future);
        if (!Dialoghi.bloccoConEliminazione(TITOLO_BLOCCO, DESCRIZIONE_BLOCCO, datiAula(aula),
                prenotazioni.size(), tabellaPrenotazioni(prenotazioni), nota,
                PULSANTE_ELIMINA_PRENOTAZIONI)) {
            return;
        }
        InvioPreparato invio;
        try {
            invio = gestorePrenotazioni.eliminaTutteDi(aula);
        } catch (PersistenzaException e) {
            Dialoghi.errore(ERRORE_PRENOTAZIONI, e.getMessage());
            aggiornaElenco();
            notificaCambiamento();
            return;
        } catch (RuntimeException e) {
            Dialoghi.erroreImprevisto(e);
            aggiornaElenco();
            notificaCambiamento();
            return;
        }
        dopoEliminazionePrenotazioni(aula, invio);
    }

    /**
     * @brief Aggiorna i contatori, fa partire le e-mail in sottofondo e apre la conferma di eliminazione dell'aula.
     *
     * @param[in] aula Aula da eliminare, ormai senza prenotazioni.
     * @param[in] invio E-mail di cancellazione con causa «Aula Cancellata».
     */
    private void dopoEliminazionePrenotazioni(final Aula aula, InvioPreparato invio) {
        aggiornaElenco();
        notificaCambiamento();
        Dialoghi.avviso(PRENOTAZIONI_ELIMINATE,
                String.format(PRENOTAZIONI_RIMOSSE, aula.getCodice()));
        Dialoghi.inviaInSottofondo(invio);
        Platform.runLater(() -> confermaEdEliminaAula(aula));
    }

    /**
     * @brief Mostra la schermata di conferma di un'aula senza prenotazioni e, se confermato, la elimina (UC3, IU4.1).
     *
     * @param[in] aula Aula priva di prenotazioni associate.
     */
    private void confermaEdEliminaAula(Aula aula) {
        Map<String, Node> dati = datiAula(aula);
        Circle pallino = new Circle(4);
        pallino.getStyleClass().add("pallino-successo");
        HBox libera = new HBox(8, pallino, Dialoghi.valore(NESSUNA_ASSOCIATA, "valore-successo"));
        libera.setAlignment(Pos.CENTER_LEFT);
        dati.put(ETICHETTA_PRENOTAZIONI, libera);
        if (!Dialoghi.confermaEliminazione(TITOLO_ELIMINA, DESCRIZIONE_ELIMINA, dati, PULSANTE_ELIMINA)) {
            return;
        }
        try {
            gestore.elimina(aula);
            Dialoghi.avviso(AULA_ELIMINATA, aula.getCodice() + PUNTO + aula.getNome() + RIMOSSA);
        } catch (OperazioneNonConsentitaException | PersistenzaException e) {
            Dialoghi.errore(e.getMessage());
        }
        aggiornaElenco();
        notificaCambiamento();
    }

    /**
     * @brief Costruisce la tabellina delle prenotazioni di un'aula (IU4.5).
     *
     * @param[in] prenotazioni Prenotazioni dell'aula, in ordine cronologico.
     * @return La tabellina, in un riquadro con il bordo.
     */
    private Node tabellaPrenotazioni(List<Prenotazione> prenotazioni) {
        TableView<Prenotazione> elenco = new TableView<>(FXCollections.observableArrayList(prenotazioni));
        elenco.getStyleClass().addAll("tabella", "tabella-compatta");
        elenco.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        elenco.setFixedCellSize(ALTEZZA_RIGA);
        elenco.setFocusTraversable(false);
        List<Function<Prenotazione, String>> testi = Arrays.<Function<Prenotazione, String>>asList(
            p -> Dialoghi.giornoBreve(p.getIntervallo().getData()) + SPAZIO + Formati.data(p.getIntervallo().getData()),
            p -> Dialoghi.orario(p.getIntervallo()),
            p -> p.getDocente().getCognome() + SPAZIO + p.getDocente().getNome(),
            Prenotazione::getDenominazione);
        for (int i = 0; i < COLONNE_PRENOTAZIONI.length; i++) {
            final Function<Prenotazione, String> testo = testi.get(i);
            TableColumn<Prenotazione, String> colonna = new TableColumn<>(COLONNE_PRENOTAZIONI[i]);
            colonna.setCellValueFactory(c -> new ReadOnlyStringWrapper(testo.apply(c.getValue())));
            colonna.setPrefWidth(LARGHEZZE_PRENOTAZIONI[i]);
            colonna.setSortable(false);
            colonna.setReorderable(false);
            if (i == COLONNE_PRENOTAZIONI.length - 1) {
                colonna.getStyleClass().add("colonna-senza-bordo");
            }
            elenco.getColumns().add(colonna);
        }
        elenco.setRowFactory(t -> new TableRow<Prenotazione>() {
            @Override
            protected void updateItem(Prenotazione p, boolean vuota) {
                super.updateItem(p, vuota);
                getStyleClass().remove("passata");
                if (!vuota && p != null && !gestorePrenotazioni.modificabile(p)) {
                    getStyleClass().add("passata");
                }
            }
        });
        double altezza = ALTEZZA_RIGA * (Math.min(prenotazioni.size(), RIGHE_VISIBILI) + 1) + 2;
        elenco.setMinHeight(altezza);
        elenco.setPrefHeight(altezza);
        elenco.setMaxHeight(altezza);
        VBox riquadro = new VBox(elenco);
        riquadro.getStyleClass().add("elenco-modale");
        Dialoghi.arrotonda(riquadro, 8);
        return riquadro;
    }

    /**
     * @brief Registra l'azione da eseguire dopo ogni modifica dell'archivio.
     *
     * La finestra principale la usa per aggiornare i contatori del menu.
     *
     * @param[in] azione Azione da eseguire; `null` per nessuna.
     */
    void alCambiamento(Runnable azione) {
        this.alCambiamento = azione;
    }

    // ---------------------------------------------------------------- comandi

    /**
     * @brief Apre o chiude il pannello dei filtri sotto il pulsante "Filtri".
     */
    @FXML
    private void onApriFiltri() {
        if (pannelloFiltri.isVisible()) {
            onChiudiFiltri();
            return;
        }
        posizionaPannello();
        pannelloFiltri.setVisible(true);
        bottoneFiltri.getStyleClass().add("aperto");
        Scene scena = radice.getScene();
        if (scena != null) {
            scena.addEventFilter(MouseEvent.MOUSE_PRESSED, chiusuraPannello);
            scena.addEventFilter(KeyEvent.KEY_PRESSED, chiusuraConEsc);
        }
    }

    /**
     * @brief Chiude il pannello dei filtri; i filtri scelti restano attivi.
     */
    @FXML
    private void onChiudiFiltri() {
        pannelloFiltri.setVisible(false);
        bottoneFiltri.getStyleClass().remove("aperto");
        Scene scena = radice.getScene();
        if (scena != null) {
            scena.removeEventFilter(MouseEvent.MOUSE_PRESSED, chiusuraPannello);
            scena.removeEventFilter(KeyEvent.KEY_PRESSED, chiusuraConEsc);
        }
    }

    /**
     * @brief Toglie i filtri del pannello (edificio, piano, strumentazione).
     */
    @FXML
    private void onAzzeraFiltri() {
        inAggiornamento = true;
        edificio.getSelectionModel().select(TUTTI);
        piano.getSelectionModel().select(TUTTI);
        for (CheckBox casella : caselleDotazioni.values()) {
            casella.setSelected(false);
        }
        inAggiornamento = false;
        aggiornaElenco();
    }

    /**
     * @brief Toglie tutti i criteri di ricerca e mostra di nuovo tutte le aule.
     */
    @FXML
    private void onAzzeraTutto() {
        azzeraCampi();
        aggiornaElenco();
    }

    // ------------------------------------------------------------ parti private

    /**
     * @brief Ripete la ricerca, se il cambiamento non è dovuto al controller stesso.
     */
    private void aggiornaSeLibero() {
        if (!inAggiornamento) {
            aggiornaElenco();
        }
    }

    /**
     * @brief Svuota campi di ricerca e filtri senza ripetere la ricerca.
     */
    private void azzeraCampi() {
        inAggiornamento = true;
        nome.clear();
        codice.clear();
        capienza.clear();
        edificio.getSelectionModel().select(TUTTI);
        piano.getSelectionModel().select(TUTTI);
        for (CheckBox casella : caselleDotazioni.values()) {
            casella.setSelected(false);
        }
        inAggiornamento = false;
    }

    /**
     * @brief Imposta la capienza minima dei criteri e segnala nel campo un valore non valido.
     *
     * Un testo che non è un numero intero, o un numero rifiutato da
     * CriteriAule, è segnalato sotto il campo e il criterio non è applicato.
     */
    private void impostaCapienzaMinima() {
        String testo = capienza.getText() == null ? "" : capienza.getText().trim();
        String motivo = null;
        Integer valore = null;
        if (!testo.isEmpty()) {
            Optional<Integer> letto = Formati.leggiIntero(testo);
            if (letto.isPresent()) {
                valore = letto.get();
            } else {
                motivo = MOTIVO_CAPIENZA;
            }
        }
        try {
            criteri.setCapienzaMinima(valore);
        } catch (DatiNonValidiException e) {
            motivo = e.getErrori().containsKey(CAMPO_CAPIENZA_MINIMA)
                    ? e.getErrori().get(CAMPO_CAPIENZA_MINIMA) : MOTIVO_CAPIENZA;
            try {
                criteri.setCapienzaMinima(null);
            } catch (DatiNonValidiException impossibile) {
                throw new IllegalStateException(impossibile);
            }
        }
        boolean errore = motivo != null;
        erroreCapienza.setText(errore ? Dialoghi.conMaiuscola(motivo) : "");
        erroreCapienza.setVisible(errore);
        erroreCapienza.setManaged(errore);
        if (errore) {
            if (!campoCapienza.getStyleClass().contains("errore")) {
                campoCapienza.getStyleClass().add("errore");
            }
        } else {
            campoCapienza.getStyleClass().remove("errore");
        }
    }

    /**
     * @brief Dice se almeno un criterio di ricerca è impostato.
     *
     * @return `true` se un campo o un filtro non è vuoto.
     */
    private boolean criteriAttivi() {
        return !nome.getText().trim().isEmpty() || !codice.getText().trim().isEmpty()
                || !capienza.getText().trim().isEmpty() || numeroFiltriPannello() > 0;
    }

    /**
     * @brief Conta i filtri attivi del pannello.
     *
     * @return Numero di filtri tra edificio, piano e dotazioni spuntate.
     */
    private int numeroFiltriPannello() {
        int numero = dotazioniSpuntate().size();
        if (!TUTTI.equals(edificio.getValue())) {
            numero++;
        }
        if (!TUTTI.equals(piano.getValue())) {
            numero++;
        }
        return numero;
    }

    /**
     * @brief Restituisce le dotazioni spuntate nel pannello dei filtri.
     *
     * @return Insieme, eventualmente vuoto, delle dotazioni richieste.
     */
    private Set<Dotazione> dotazioniSpuntate() {
        Set<Dotazione> spuntate = EnumSet.noneOf(Dotazione.class);
        for (Map.Entry<Dotazione, CheckBox> voce : caselleDotazioni.entrySet()) {
            if (voce.getValue().isSelected()) {
                spuntate.add(voce.getKey());
            }
        }
        return spuntate;
    }

    /**
     * @brief Aggiorna gli elenchi di edifici e piani con i valori presenti nell'archivio.
     *
     * @param[in] tutte Tutte le aule dell'archivio.
     */
    private void aggiornaScelte(List<Aula> tutte) {
        Map<String, String> edifici = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        Set<Integer> piani = new TreeSet<>();
        for (Aula aula : tutte) {
            if (!edifici.containsKey(aula.getEdificio())) {
                edifici.put(aula.getEdificio(), aula.getEdificio());
            }
            piani.add(aula.getPiano());
        }
        List<String> sceltaEdifici = new ArrayList<>();
        sceltaEdifici.add(TUTTI);
        sceltaEdifici.addAll(edifici.values());
        List<String> sceltaPiani = new ArrayList<>();
        sceltaPiani.add(TUTTI);
        for (Integer valore : piani) {
            sceltaPiani.add(String.valueOf(valore));
        }
        sostituisciScelte(edificio, sceltaEdifici);
        sostituisciScelte(piano, sceltaPiani);
    }

    /**
     * @brief Sostituisce le voci di un elenco di scelta mantenendo, se possibile, la scelta fatta.
     *
     * @param[in,out] elenco Elenco da aggiornare.
     * @param[in] voci Nuove voci; la prima è "Tutti".
     */
    private void sostituisciScelte(ComboBox<String> elenco, List<String> voci) {
        if (elenco.getItems().equals(voci)) {
            return;
        }
        String scelta = elenco.getValue();
        elenco.getItems().setAll(voci);
        elenco.getSelectionModel().select(voci.contains(scelta) ? scelta : TUTTI);
    }

    /**
     * @brief Ridisegna le etichette dei filtri attivi del pannello, ciascuna con il suo ×.
     */
    private void aggiornaEtichetteFiltri() {
        chipFiltri.getChildren().clear();
        if (!TUTTI.equals(edificio.getValue())) {
            chipFiltri.getChildren().add(chip(EDIFICIO + edificio.getValue(),
                () -> edificio.getSelectionModel().select(TUTTI)));
        }
        if (!TUTTI.equals(piano.getValue())) {
            chipFiltri.getChildren().add(chip(PIANO + piano.getValue(),
                () -> piano.getSelectionModel().select(TUTTI)));
        }
        for (final Map.Entry<Dotazione, CheckBox> voce : caselleDotazioni.entrySet()) {
            if (voce.getValue().isSelected()) {
                chipFiltri.getChildren().add(chip(voce.getKey().getEtichetta(),
                    () -> voce.getValue().setSelected(false)));
            }
        }
        int numero = numeroFiltriPannello();
        numeroFiltri.setText(String.valueOf(numero));
        numeroFiltri.setVisible(numero > 0);
        numeroFiltri.setManaged(numero > 0);
        if (numero > 0) {
            if (!bottoneFiltri.getStyleClass().contains("attivo")) {
                bottoneFiltri.getStyleClass().add("attivo");
            }
        } else {
            bottoneFiltri.getStyleClass().remove("attivo");
        }
    }

    /**
     * @brief Crea l'etichetta di un filtro attivo con il pulsante × che lo toglie.
     *
     * @param[in] testo Testo dell'etichetta.
     * @param[in] togli Azione che toglie il filtro.
     * @return L'etichetta.
     */
    private HBox chip(String testo, final Runnable togli) {
        Button chiudi = new Button();
        chiudi.getStyleClass().setAll("bottone-icona", "bottone-chiudi-piccolo");
        chiudi.setGraphic(Dialoghi.icona(Dialoghi.ICONA_CHIUDI, "icona-11", "tratto-grigio"));
        chiudi.getGraphic().lookup(".tratto").setStyle("-fx-stroke-width: 2.4;");
        chiudi.setFocusTraversable(false);
        chiudi.setOnAction(e -> togli.run());
        HBox chip = new HBox(new Label(testo), chiudi);
        chip.getStyleClass().add("chip-filtro");
        return chip;
    }

    /**
     * @brief Mostra il messaggio adatto quando l'elenco è vuoto.
     *
     * @param[in] archivioVuoto `true` se l'archivio non contiene aule,
     *                          `false` se nessuna aula soddisfa i criteri.
     */
    private void mostraStatoVuoto(boolean archivioVuoto) {
        titoloVuoto.setText(archivioVuoto ? NESSUNA_AULA_PRESENTE : NESSUNA_AULA_TROVATA);
        testoVuoto.setText(archivioVuoto ? TESTO_ARCHIVIO_VUOTO : TESTO_NESSUN_RISULTATO);
        aggiungiVuoto.setVisible(archivioVuoto);
        aggiungiVuoto.setManaged(archivioVuoto);
        azzeraVuoto.setVisible(!archivioVuoto);
        azzeraVuoto.setManaged(!archivioVuoto);
        HBox[] campi = {campoNome, campoCodice, campoCapienza};
        for (HBox campo : campi) {
            campo.setDisable(archivioVuoto);
            if (archivioVuoto) {
                if (!campo.getStyleClass().contains("disattivo")) {
                    campo.getStyleClass().add("disattivo");
                }
            } else {
                campo.getStyleClass().remove("disattivo");
            }
        }
        bottoneFiltri.setDisable(archivioVuoto);
    }

    /**
     * @brief Aggiorna il testo della selezione e lo stato dei pulsanti Modifica ed Elimina.
     */
    private void aggiornaSelezione() {
        Aula aula = tabella.getSelectionModel().getSelectedItem();
        infoSelezione.setText(aula == null ? NESSUNA_SELEZIONE
                : SELEZIONATA + aula.getCodice() + PUNTO + aula.getNome());
        modifica.setDisable(aula == null);
        indisponibilita.setDisable(aula == null);
        elimina.setDisable(aula == null);
    }

    /**
     * @brief Aggiorna l'elenco dopo la chiusura del modulo e seleziona l'aula registrata.
     */
    private void dopoModulo() {
        Aula registrata = modulo.getUltimaRegistrata();
        aggiornaElenco();
        if (registrata != null && tabella.getItems().contains(registrata)) {
            tabella.getSelectionModel().select(registrata);
            tabella.scrollTo(registrata);
            notificaCambiamento();
        }
    }

    /**
     * @brief Esegue l'azione registrata con alCambiamento(), se c'è.
     */
    private void notificaCambiamento() {
        if (alCambiamento != null) {
            alCambiamento.run();
        }
    }

    /**
     * @brief Prepara i dati di un'aula per i dialoghi di conferma e di blocco.
     *
     * @param[in] aula Aula da descrivere.
     * @return Righe etichetta | valore, nell'ordine delle tavole.
     */
    private Map<String, Node> datiAula(Aula aula) {
        Map<String, Node> dati = new LinkedHashMap<>();
        dati.put(ETICHETTA_CODICE, Dialoghi.chipCodice(aula.getCodice()));
        dati.put(ETICHETTA_NOME, Dialoghi.valore(aula.getNome(), "medio"));
        dati.put(ETICHETTA_POSIZIONE, Dialoghi.valore(EDIFICIO + aula.getEdificio() + PUNTO
                + PIANO + aula.getPiano()));
        dati.put(ETICHETTA_CAPIENZA, Dialoghi.valore(aula.getCapienza() + " " + POSTI));
        return dati;
    }

    /**
     * @brief Imposta le colonne della tabella, il doppio clic e la selezione.
     */
    private void configuraTabella() {
        tabella.getSelectionModel().selectedItemProperty().addListener((o, prima, ora) -> aggiornaSelezione());
        tabella.setRowFactory(t -> {
            final TableRow<Aula> riga = new TableRow<>();
            riga.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !riga.isEmpty()) {
                    onModifica();
                }
            });
            return riga;
        });
        impostaColonna(colonnaTabCodice, null, aula -> Dialoghi.chipCodice(aula.getCodice()));
        impostaColonna(colonnaTabNome, null, aula -> {
            Label testo = new Label(aula.getNome());
            testo.getStyleClass().add("testo-selezionabile");
            testo.setMinWidth(0);
            HBox contenuto = new HBox(8, testo);
            contenuto.setAlignment(Pos.CENTER_LEFT);
            Optional<PeriodoIndisponibilita> periodo = aula.getIndisponibilita();
            if (periodo.isPresent()) {
                Label badge = new Label(String.format(BADGE_NON_DISPONIBILE,
                        Formati.data(periodo.get().getDataFine())));
                badge.getStyleClass().add("badge-indisponibile");
                badge.setMinWidth(Region.USE_PREF_SIZE);
                Tooltip.install(badge, new Tooltip(String.format(TOOLTIP_NON_DISPONIBILE,
                        Formati.data(periodo.get().getDataInizio()),
                        Formati.data(periodo.get().getDataFine()))));
                contenuto.getChildren().add(badge);
            }
            return contenuto;
        });
        impostaColonna(colonnaTabEdificio, Aula::getEdificio, null);
        impostaColonna(colonnaTabPiano, aula -> String.valueOf(aula.getPiano()), null);
        impostaColonna(colonnaTabCapienza, null, aula -> {
            Label numero = new Label(String.valueOf(aula.getCapienza()));
            numero.getStyleClass().add("medio");
            Label unita = new Label(POSTI);
            unita.getStyleClass().add("posti");
            HBox valore = new HBox(5, numero, unita);
            valore.setAlignment(Pos.BASELINE_RIGHT);
            valore.setMaxHeight(Region.USE_PREF_SIZE);
            return valore;
        }, "cella-destra");
        impostaColonna(colonnaTabStrumentazione, null, aula -> Dialoghi.iconeStrumentazione(aula.getDotazioni()),
                "cella-senza-bordo");
        impostaColonna(colonnaTabAzioni, null, this::azioniRiga, "cella-azioni");
    }

    /**
     * @brief Imposta il contenuto delle celle di una colonna a partire dall'aula della riga.
     *
     * @param[in,out] colonna Colonna da impostare.
     * @param[in] testo Funzione che dà il testo della cella; `null` se la cella ha solo grafica.
     * @param[in] grafica Funzione che dà la grafica della cella; `null` se la cella ha solo testo.
     * @param[in] classi Classi di stile aggiuntive delle celle.
     */
    private void impostaColonna(TableColumn<Aula, Aula> colonna, final Function<Aula, String> testo,
            final Function<Aula, Node> grafica, final String... classi) {
        colonna.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        colonna.setCellFactory(c -> {
            TableCell<Aula, Aula> cella = new TableCell<Aula, Aula>() {
                @Override
                protected void updateItem(Aula aula, boolean vuota) {
                    super.updateItem(aula, vuota);
                    if (vuota || aula == null) {
                        setText(null);
                        setGraphic(null);
                        return;
                    }
                    setText(testo == null ? null : testo.apply(aula));
                    setGraphic(grafica == null ? null : grafica.apply(aula));
                }
            };
            cella.getStyleClass().addAll(classi);
            return cella;
        });
    }

    /**
     * @brief Crea i pulsanti Modifica ed Elimina di una riga.
     *
     * @param[in] aula Aula della riga.
     * @return La grafica della cella.
     */
    private Node azioniRiga(final Aula aula) {
        Button matita = new Button();
        matita.getStyleClass().setAll("bottone-azione");
        matita.setGraphic(Dialoghi.icona(Dialoghi.ICONA_MATITA, "icona-14"));
        matita.setTooltip(new Tooltip(MODIFICA));
        matita.setFocusTraversable(false);
        matita.setOnAction(e -> {
            tabella.getSelectionModel().select(aula);
            onModifica();
        });
        Button orologio = new Button();
        orologio.getStyleClass().setAll("bottone-azione");
        boolean nonDisponibile = aula.getIndisponibilita().isPresent();
        orologio.setGraphic(nonDisponibile
                ? Dialoghi.icona(Dialoghi.ICONA_OROLOGIO, "icona-14", "tratto-ambra")
                : Dialoghi.icona(Dialoghi.ICONA_OROLOGIO, "icona-14"));
        orologio.setTooltip(new Tooltip(nonDisponibile ? GESTISCI_INDISPONIBILITA : RENDI_NON_DISPONIBILE));
        orologio.setFocusTraversable(false);
        orologio.setOnAction(e -> {
            tabella.getSelectionModel().select(aula);
            onIndisponibilita();
        });
        Button cestino = new Button();
        cestino.getStyleClass().setAll("bottone-azione");
        cestino.setGraphic(Dialoghi.icona(Dialoghi.ICONA_CESTINO, "icona-14", "tratto-rosso"));
        cestino.setTooltip(new Tooltip(ELIMINA));
        cestino.setFocusTraversable(false);
        cestino.setOnAction(e -> {
            tabella.getSelectionModel().select(aula);
            onElimina();
        });
        HBox azioni = new HBox(2, matita, orologio, cestino);
        azioni.setAlignment(Pos.CENTER);
        return azioni;
    }

    /**
     * @brief Crea l'opzione di una dotazione nel pannello dei filtri (casella, icona, nome).
     *
     * @param[in] dotazione Dotazione dell'opzione.
     * @return L'opzione.
     */
    private HBox creaOpzioneDotazione(Dotazione dotazione) {
        final CheckBox casella = new CheckBox();
        caselleDotazioni.put(dotazione, casella);
        final HBox opzione = new HBox(casella, Dialoghi.iconaDotazione(dotazione),
                new Label(dotazione.getEtichetta()));
        opzione.getStyleClass().add("opzione-filtro");
        opzione.setOnMouseClicked(e -> {
            if (e.getTarget() != casella && !contiene(casella, e.getPickResult().getIntersectedNode())) {
                casella.setSelected(!casella.isSelected());
            }
        });
        casella.selectedProperty().addListener((o, prima, ora) -> {
            if (ora) {
                opzione.getStyleClass().add("selezionata");
            } else {
                opzione.getStyleClass().remove("selezionata");
            }
            aggiornaSeLibero();
        });
        return opzione;
    }

    /**
     * @brief Distribuisce la larghezza della banda tra i campi Nome, Codice e Capienza.
     *
     * Ogni campo riceve la larghezza della sua etichetta; lo spazio che resta
     * va alle caselle di testo secondo PESI_BANDA.
     */
    private void proporzionaBanda() {
        Insets margini = banda.getInsets();
        double fissi = bottoneFiltri.prefWidth(-1) + aggiungiBanda.prefWidth(-1);
        double spazi = banda.getSpacing() * (banda.getChildren().size() - 1);
        HBox[] campi = {campoNome, campoCodice, campoCapienza};
        VBox[] colonne = {colonnaNome, colonnaCodice, colonnaCapienza};
        double[] etichette = new double[campi.length];
        double libero = banda.getWidth() - margini.getLeft() - margini.getRight() - fissi - spazi;
        double somma = 0;
        for (int i = 0; i < campi.length; i++) {
            etichette[i] = Dialoghi.larghezzaEtichetta(campi[i]);
            libero -= etichette[i];
            somma += PESI_BANDA[i];
        }
        double unita = Math.max(0, libero) / somma;
        for (int i = 0; i < colonne.length; i++) {
            colonne[i].setPrefWidth(etichette[i] + unita * PESI_BANDA[i]);
        }
    }

    /**
     * @brief Posiziona il pannello dei filtri sotto il pulsante, allineato al suo bordo destro.
     */
    private void posizionaPannello() {
        if (bottoneFiltri.getScene() == null) {
            return;
        }
        Bounds limiti = bottoneFiltri.localToScene(bottoneFiltri.getBoundsInLocal());
        Point2D angolo = stratoFiltri.sceneToLocal(limiti.getMaxX(), limiti.getMaxY());
        double larghezza = pannelloFiltri.prefWidth(-1);
        pannelloFiltri.relocate(Math.max(0, angolo.getX() - larghezza), angolo.getY() + DISTANZA_PANNELLO);
    }

    /**
     * @brief Dice se un nodo è contenuto, anche indirettamente, in un altro.
     *
     * @param[in] contenitore Nodo che potrebbe contenere l'altro.
     * @param[in] nodo Nodo da cercare; può essere `null`.
     * @return `true` se `nodo` è `contenitore` o un suo discendente.
     */
    private static boolean contiene(Node contenitore, Node nodo) {
        Node corrente = nodo;
        while (corrente != null) {
            if (corrente == contenitore) {
                return true;
            }
            corrente = corrente.getParent();
        }
        return false;
    }
}
