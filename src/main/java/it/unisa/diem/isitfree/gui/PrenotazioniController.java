/**
 * @file PrenotazioniController.java
 * @brief Definisce la classe PrenotazioniController.
 * @author Martina Magliulo
 * @date 11 dicembre 2026
 * @version 1.3
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.CriteriAule;
import it.unisa.diem.isitfree.dominio.CriteriDocenti;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.FiltroPrenotazioni;
import it.unisa.diem.isitfree.dominio.Intervallo;
import it.unisa.diem.isitfree.dominio.PeriodoIndisponibilita;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.dominio.Serie;
import it.unisa.diem.isitfree.notifiche.EsitoInvio;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import it.unisa.diem.isitfree.servizi.GestoreAule;
import it.unisa.diem.isitfree.servizi.GestoreDocenti;
import it.unisa.diem.isitfree.servizi.GestorePrenotazioni;
import it.unisa.diem.isitfree.util.Formati;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.Function;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * @brief Controller della sezione Prenotazioni: tabella, filtri e comandi (UC10-UC13).
 *
 * Possiede l'oggetto FiltroPrenotazioni e lo passa a CalendarioController:
 * le due viste usano lo stesso filtro (FI4.15). Legge i filtri, chiama
 * GestorePrenotazioni e mostra il risultato o l'errore ricevuto. Non contiene
 * regole: se una prenotazione è modificabile o in conflitto lo decide il
 * gestore.
 *
 * @see GestorePrenotazioni
 * @see FiltroPrenotazioni
 * @see CalendarioController
 * @see DisponibilitaController
 * @see ModuloPrenotazioneController
 */
public class PrenotazioniController {

    /** @brief Messaggio dell'elenco vuoto quando l'archivio non ha prenotazioni. */
    private static final String NESSUNA_PRENOTAZIONE_PRESENTE = "Nessuna prenotazione presente";

    /** @brief Spiegazione dell'elenco vuoto quando l'archivio non ha prenotazioni. */
    private static final String TESTO_ARCHIVIO_VUOTO = "L'archivio non contiene ancora prenotazioni. "
            + "Aggiungi la prima indicando aula, docente, data e fascia oraria.";

    /** @brief Messaggio dell'elenco vuoto quando nessuna prenotazione soddisfa i filtri (UC11). */
    private static final String NESSUNA_PRENOTAZIONE_TROVATA = "Nessuna prenotazione trovata";

    /** @brief Spiegazione dell'elenco vuoto quando nessuna prenotazione soddisfa i filtri. */
    private static final String TESTO_NESSUN_RISULTATO = "Nessuna prenotazione soddisfa tutti i filtri inseriti.";

    /** @brief Voce "nessun filtro" dell'elenco delle aule. */
    private static final String TUTTE_LE_AULE = "Tutte le aule";

    /** @brief Voce "nessun filtro" dell'elenco dei docenti. */
    private static final String TUTTI_I_DOCENTI = "Tutti i docenti";

    /** @brief Nome al singolare per il conteggio. */
    private static final String PRENOTAZIONE = "prenotazione";

    /** @brief Nome al plurale per il conteggio. */
    private static final String PRENOTAZIONI = "prenotazioni";

    /** @brief Parola tra il numero di risultati e il totale. */
    private static final String DI = " di ";

    /** @brief Testo della selezione vuota. */
    private static final String NESSUNA_SELEZIONE = "Nessuna prenotazione selezionata";

    /** @brief Prefisso del testo della selezione. */
    private static final String SELEZIONATA = "Selezionata: ";

    /** @brief Separatore tra le parti del testo. */
    private static final String PUNTO = " · ";

    /** @brief Spazio. */
    private static final String SPAZIO = " ";

    /** @brief Suggerimento del pulsante di modifica in una riga. */
    private static final String MODIFICA = "Modifica";

    /** @brief Suggerimento del pulsante di modifica di una prenotazione già iniziata o passata. */
    private static final String SOLO_CANCELLARE = "Già iniziata o trascorsa: si può solo cancellare";

    /** @brief Suggerimento del pulsante di eliminazione in una riga. */
    private static final String ELIMINA = "Elimina";

    /** @brief Inizio del suggerimento dell'icona di una prenotazione in serie. */
    private static final String SERIE_FINO_AL = "Ricorrenza settimanale fino al ";

    /** @brief Titolo del dialogo che segnala una prenotazione non modificabile (FI4.11). */
    private static final String TITOLO_NON_MODIFICABILE = "Impossibile modificare la prenotazione";

    /** @brief Messaggio del dialogo che segnala una prenotazione non modificabile (FI4.11). */
    private static final String MESSAGGIO_NON_MODIFICABILE =
            "La prenotazione è già iniziata o trascorsa: si può solo cancellare.";

    /** @brief Titolo della conferma di eliminazione di una prenotazione singola (IU4.1). */
    private static final String TITOLO_ELIMINA = "Eliminare la prenotazione?";

    /** @brief Descrizione della conferma di eliminazione di una prenotazione singola. */
    private static final String DESCRIZIONE_ELIMINA = "Il docente riceverà un'e-mail di avviso. "
            + "L'operazione non si può annullare.";

    /** @brief Pulsante della conferma di eliminazione. */
    private static final String PULSANTE_ELIMINA = "Elimina prenotazione";

    /** @brief Titolo dell'avviso dopo l'eliminazione di una prenotazione. */
    private static final String PRENOTAZIONE_ELIMINATA = "Prenotazione eliminata";

    /** @brief Titolo dell'avviso dopo l'eliminazione di più occorrenze. */
    private static final String PRENOTAZIONI_ELIMINATE = "Prenotazioni eliminate";

    /** @brief Fine del testo dell'avviso dopo l'eliminazione di più occorrenze. */
    private static final String E_SUCCESSIVE = " e le occorrenze successive della serie.";

    /** @brief Etichette della tabellina dei dialoghi. */
    private static final String ETICHETTA_DATA = "Data";
    /** @brief Etichetta dell'orario nei dialoghi. */
    private static final String ETICHETTA_ORARIO = "Orario";
    /** @brief Etichetta dell'aula nei dialoghi. */
    private static final String ETICHETTA_AULA = "Aula";
    /** @brief Etichetta del docente nei dialoghi. */
    private static final String ETICHETTA_DOCENTE = "Docente";
    /** @brief Etichetta dell'attività nei dialoghi. */
    private static final String ETICHETTA_ATTIVITA = "Attività";
    /** @brief Etichetta della ricorrenza nei dialoghi. */
    private static final String ETICHETTA_RICORRENZA = "Ricorrenza";
    /** @brief Valore della ricorrenza nei dialoghi. */
    private static final String OGNI_SETTIMANA_FINO_AL = "Ogni settimana fino al ";

    /** @brief File FXML della vista calendario. */
    private static final String FXML_CALENDARIO = "Calendario.fxml";

    /** @brief File FXML del modulo di prenotazione. */
    private static final String FXML_MODULO = "ModuloPrenotazione.fxml";

    /** @brief File FXML della ricerca delle aule disponibili. */
    private static final String FXML_DISPONIBILITA = "Disponibilita.fxml";

    /** @brief Pesi della larghezza dei filtri Aula, Docente e Denominazione nella banda. */
    private static final double[] PESI_BANDA = {1.2, 1.2, 1};

    /** @brief Durata dello scorrimento del riquadro bianco tra "Tabella" e "Calendario". */
    private static final Duration DURATA_SCORRIMENTO_VISTA = Duration.millis(200);

    private GestorePrenotazioni gestore;
    private FiltroPrenotazioni filtro;
    private CalendarioController calendario;
    private DisponibilitaController disponibilita;
    private ModuloPrenotazioneController modulo;

    /** @brief Gestore delle aule, per l'elenco di scelta del filtro. */
    private GestoreAule gestoreAule;
    /** @brief Gestore dei docenti, per l'elenco di scelta del filtro. */
    private GestoreDocenti gestoreDocenti;
    /** @brief Radice della vista calendario. */
    private Node vistaSettimana;
    /** @brief Azione da eseguire dopo ogni modifica dell'archivio (contatori del menu). */
    private Runnable alCambiamento;
    /** @brief `true` mentre il controller aggiorna i campi, per non ripetere la ricerca. */
    private boolean inAggiornamento;

    /** @brief Interruttore della vista tabellare. */
    @FXML
    private ToggleButton vistaTabella;
    /** @brief Interruttore della vista calendario. */
    @FXML
    private ToggleButton vistaCalendario;
    /** @brief Riquadro bianco dietro l'interruttore della vista attiva. */
    @FXML
    private Region indicatoreVista;
    /** @brief Larghezza del riquadro della vista attiva, animata insieme alla sua posizione. */
    private final DoubleProperty larghezzaIndicatore = new SimpleDoubleProperty();
    /** @brief Scorrimento in corso del riquadro della vista attiva, `null` se non ce n'è mai stato uno. */
    private Timeline scorrimentoIndicatore;
    /** @brief Riquadro con filtri, riga di stato e vista. */
    @FXML
    private VBox card;
    /** @brief Banda dei filtri. */
    @FXML
    private HBox banda;
    /** @brief Riquadro del filtro per aula. */
    @FXML
    private HBox campoAula;
    /** @brief Riquadro del filtro per docente. */
    @FXML
    private HBox campoDocente;
    /** @brief Riquadro del filtro per denominazione. */
    @FXML
    private HBox campoDenominazione;
    /** @brief Aula richiesta (FI4.2). */
    @FXML
    private ComboBox<Aula> aula;
    /** @brief Docente richiesto (FI4.3). */
    @FXML
    private ComboBox<Docente> docente;
    /** @brief Testo cercato nella denominazione (FI4.4). */
    @FXML
    private TextField denominazione;
    /** @brief Pulsante "Aggiungi prenotazione" della banda. */
    @FXML
    private Button aggiungiBanda;
    /** @brief Conteggio delle prenotazioni. */
    @FXML
    private Label conteggio;
    /** @brief Collegamento "Azzera tutto". */
    @FXML
    private Button azzeraTutto;
    /** @brief Testo della selezione corrente. */
    @FXML
    private Label infoSelezione;
    /** @brief Pulsante "Modifica" della riga di stato. */
    @FXML
    private Button modifica;
    /** @brief Pulsante "Elimina" della riga di stato. */
    @FXML
    private Button elimina;
    /** @brief Contenitore delle due viste. */
    @FXML
    private StackPane viste;
    /** @brief Tabella delle prenotazioni. */
    @FXML
    private TableView<Prenotazione> tabella;
    /** @brief Colonna della data. */
    @FXML
    private TableColumn<Prenotazione, Prenotazione> colonnaTabData;
    /** @brief Colonna dell'orario. */
    @FXML
    private TableColumn<Prenotazione, Prenotazione> colonnaTabOrario;
    /** @brief Colonna dell'aula. */
    @FXML
    private TableColumn<Prenotazione, Prenotazione> colonnaTabAula;
    /** @brief Colonna del docente. */
    @FXML
    private TableColumn<Prenotazione, Prenotazione> colonnaTabDocente;
    /** @brief Colonna del tipo di attività. */
    @FXML
    private TableColumn<Prenotazione, Prenotazione> colonnaTabTipo;
    /** @brief Colonna della denominazione. */
    @FXML
    private TableColumn<Prenotazione, Prenotazione> colonnaTabDenominazione;
    /** @brief Colonna dei comandi di riga. */
    @FXML
    private TableColumn<Prenotazione, Prenotazione> colonnaTabAzioni;
    /** @brief Titolo dell'elenco vuoto. */
    @FXML
    private Label titoloVuoto;
    /** @brief Spiegazione dell'elenco vuoto. */
    @FXML
    private Label testoVuoto;
    /** @brief Pulsante "Azzera tutto" dell'elenco vuoto. */
    @FXML
    private Button azzeraVuoto;
    /** @brief Pulsante "Aggiungi prenotazione" dell'elenco vuoto. */
    @FXML
    private Button aggiungiVuoto;

    /**
     * @brief Prepara tabella, filtri e vista calendario.
     *
     * È chiamato da JavaFX dopo il caricamento del file FXML.
     */
    @FXML
    private void initialize() {
        Dialoghi.arrotonda(card, 10);
        configuraTabella();
        Dialoghi.descriviScelte(aula, a -> a.getCodice() + PUNTO + a.getNome(), TUTTE_LE_AULE);
        Dialoghi.descriviScelte(docente, d -> d.getCognome() + SPAZIO + d.getNome(), TUTTI_I_DOCENTI);
        aula.getItems().setAll((Aula) null);
        docente.getItems().setAll((Docente) null);
        aula.valueProperty().addListener((o, prima, ora) -> aggiornaSeLibero());
        docente.valueProperty().addListener((o, prima, ora) -> aggiornaSeLibero());
        denominazione.textProperty().addListener((o, prima, ora) -> aggiornaSeLibero());
        banda.widthProperty().addListener((o, prima, ora) -> proporzionaBanda());
        collegaIndicatoreVista();

        FXMLLoader caricatore = new FXMLLoader(PrenotazioniController.class.getResource(FXML_CALENDARIO));
        try {
            caricatore.load();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        calendario = caricatore.getController();
        vistaSettimana = calendario.getRadice();
        vistaSettimana.setVisible(false);
        viste.getChildren().add(vistaSettimana);
        calendario.alCambioSelezione(this::aggiornaSelezione);
        calendario.alDoppioClic(this::onModifica);
        calendario.alElimina(this::onElimina);

        mostraStatoVuoto(true);
        conteggio.setText(0 + SPAZIO + PRENOTAZIONI);
        aggiornaSelezione();
    }

    /**
     * @brief Collega il controller alla logica applicativa.
     *
     * I gestori di aule e docenti servono per riempire gli elenchi di scelta
     * dei filtri e del modulo di prenotazione.
     *
     * @pre I tre gestori non sono `null`.
     * @post Il filtro è vuoto e la tabella mostra tutte le prenotazioni.
     *
     * @param[in] gestore Gestore delle prenotazioni.
     * @param[in] gestoreAule Gestore della sezione Aule.
     * @param[in] gestoreDocenti Gestore della sezione Docenti.
     * @see FinestraPrincipaleController#avvia
     */
    public void collega(GestorePrenotazioni gestore, GestoreAule gestoreAule,
            GestoreDocenti gestoreDocenti) {
        this.gestore = gestore;
        this.gestoreAule = gestoreAule;
        this.gestoreDocenti = gestoreDocenti;
        this.filtro = new FiltroPrenotazioni();
        calendario.collega(gestore);

        FXMLLoader caricatoreModulo = new FXMLLoader(PrenotazioniController.class.getResource(FXML_MODULO));
        FXMLLoader caricatoreDisponibilita =
                new FXMLLoader(PrenotazioniController.class.getResource(FXML_DISPONIBILITA));
        try {
            caricatoreModulo.load();
            caricatoreDisponibilita.load();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        modulo = caricatoreModulo.getController();
        modulo.collega(gestore, gestoreAule, gestoreDocenti);
        disponibilita = caricatoreDisponibilita.getController();
        disponibilita.collega(gestore, modulo);

        inAggiornamento = true;
        aula.setValue(null);
        docente.setValue(null);
        denominazione.clear();
        inAggiornamento = false;
        aggiornaScelte();
        aggiornaElenco();
    }

    /**
     * @brief Ricalcola la vista mostrata con i filtri impostati (UC11).
     *
     * Legge i campi di filtro, aggiorna il filtro e aggiorna la tabella,
     * oppure il calendario se è la vista attiva. Le prenotazioni arrivano
     * dal gestore già ordinate per data e ora di inizio (FI4.1).
     *
     * @see GestorePrenotazioni#elenco(FiltroPrenotazioni)
     */
    @FXML
    public void aggiornaElenco() {
        if (gestore == null) {
            return;
        }
        filtro.setAula(aula.getValue());
        filtro.setDocente(docente.getValue());
        filtro.setDenominazione(denominazione.getText());
        int totale = gestore.elenco(new FiltroPrenotazioni()).size();
        List<Prenotazione> trovate = gestore.elenco(filtro);
        Prenotazione selezionata = tabella.getSelectionModel().getSelectedItem();
        tabella.getItems().setAll(trovate);
        tabella.refresh();
        if (selezionata != null && trovate.contains(selezionata)) {
            tabella.getSelectionModel().select(selezionata);
        } else {
            tabella.getSelectionModel().clearSelection();
        }
        boolean filtriAttivi = filtriAttivi();
        String parola = totale == 1 ? PRENOTAZIONE : PRENOTAZIONI;
        conteggio.setText(filtriAttivi
                ? trovate.size() + DI + totale + SPAZIO + parola
                : totale + SPAZIO + parola);
        Dialoghi.mostra(azzeraTutto, filtriAttivi);
        mostraStatoVuoto(totale == 0);
        if (inCalendario()) {
            calendario.mostra(filtro);
        }
        aggiornaSelezione();
    }

    /**
     * @brief Apre il modulo per inserire una nuova prenotazione (UC10) e poi aggiorna la vista.
     *
     * @see ModuloPrenotazioneController#nuova()
     */
    @FXML
    public void onAggiungi() {
        if (gestore == null) {
            return;
        }
        modulo.nuova();
        dopoModulo();
    }

    /**
     * @brief Apre il modulo per modificare la prenotazione selezionata (UC13).
     *
     * Chiede prima al gestore se la prenotazione è modificabile: se è già
     * iniziata o passata lo segnala e non apre il modulo (FI4.11).
     *
     * @see GestorePrenotazioni#modificabile(Prenotazione)
     * @see ModuloPrenotazioneController#modifica(Prenotazione)
     */
    @FXML
    public void onModifica() {
        Prenotazione prenotazione = selezionata();
        if (gestore == null || prenotazione == null) {
            return;
        }
        if (!gestore.modificabile(prenotazione)) {
            Dialoghi.errore(TITOLO_NON_MODIFICABILE, MESSAGGIO_NON_MODIFICABILE);
            return;
        }
        modulo.modifica(prenotazione);
        dopoModulo();
    }

    /**
     * @brief Cancella la prenotazione selezionata, dopo la conferma (UC12).
     *
     * Per una prenotazione singola chiede conferma (IU4.1). Per
     * un'occorrenza di una serie chiede se cancellare solo quella o anche le
     * successive (IU4.2) e chiama il metodo corrispondente del gestore.
     * Mostra poi l'esito dell'invio delle e-mail e aggiorna la vista.
     *
     * La cancellazione invia e-mail: è eseguita in sottofondo con
     * l'indicatore "Invio e-mail in corso…".
     *
     * @see Dialoghi#ambitoCancellazione()
     * @see GestorePrenotazioni#elimina(Prenotazione)
     * @see GestorePrenotazioni#eliminaConSuccessive(Prenotazione)
     */
    @FXML
    public void onElimina() {
        final Prenotazione prenotazione = selezionata();
        if (gestore == null || prenotazione == null) {
            return;
        }
        Map<String, Node> dati = datiPrenotazione(prenotazione);
        final boolean conSuccessive;
        if (prenotazione.inSerie()) {
            AmbitoCancellazione ambito = Dialoghi.ambitoCancellazione(dati);
            if (ambito == AmbitoCancellazione.ANNULLA) {
                return;
            }
            conSuccessive = ambito == AmbitoCancellazione.QUESTA_E_SUCCESSIVE;
        } else {
            if (!Dialoghi.confermaEliminazione(TITOLO_ELIMINA, DESCRIZIONE_ELIMINA, dati, PULSANTE_ELIMINA)) {
                return;
            }
            conSuccessive = false;
        }
        Callable<EsitoInvio> operazione = conSuccessive
                ? () -> gestore.eliminaConSuccessive(prenotazione)
                : () -> gestore.elimina(prenotazione);
        Dialoghi.inSottofondo(operazione, esito -> {
            String descrizione = descrivi(prenotazione);
            if (conSuccessive) {
                Dialoghi.avviso(PRENOTAZIONI_ELIMINATE, descrizione + E_SUCCESSIVE);
            } else {
                Dialoghi.avviso(PRENOTAZIONE_ELIMINATA, descrizione + ".");
            }
            aggiornaElenco();
            notificaCambiamento();
            Dialoghi.esitoInvio(esito);
        }, causa -> {
            if (causa instanceof PersistenzaException) {
                Dialoghi.errore(causa.getMessage());
            } else {
                Dialoghi.erroreImprevisto(causa);
            }
            aggiornaElenco();
        });
    }

    /**
     * @brief Apre la schermata di ricerca delle aule disponibili (UC9, IU3.4).
     *
     * @see DisponibilitaController
     */
    @FXML
    public void onCercaDisponibilita() {
        if (gestore == null) {
            return;
        }
        disponibilita.apri();
        aggiornaScelte();
        aggiornaElenco();
        notificaCambiamento();
    }

    /**
     * @brief Passa dalla vista tabellare alla vista calendario e viceversa (UC15, IU1.8).
     *
     * I filtri impostati restano validi nella nuova vista (FI4.15).
     *
     * @see CalendarioController#mostra(FiltroPrenotazioni)
     */
    @FXML
    public void onCambiaVista() {
        if (!vistaTabella.isSelected() && !vistaCalendario.isSelected()) {
            // Un clic sull'interruttore già attivo non deve lasciare senza vista.
            if (vistaSettimana.isVisible()) {
                vistaCalendario.setSelected(true);
            } else {
                vistaTabella.setSelected(true);
            }
            return;
        }
        boolean calendarioAttivo = vistaCalendario.isSelected();
        tabella.setVisible(!calendarioAttivo);
        vistaSettimana.setVisible(calendarioAttivo);
        if (calendarioAttivo && filtro != null) {
            calendario.mostra(filtro);
        }
        aggiornaSelezione();
    }

    /**
     * @brief Rilegge aule e docenti per gli elenchi di scelta dei filtri.
     *
     * Va chiamato quando la sezione diventa visibile, perché aule e docenti
     * possono essere cambiati nelle altre sezioni. Un'aula o un docente
     * scelto che non esiste più è tolto dal filtro.
     */
    void aggiornaScelte() {
        if (gestore == null) {
            return;
        }
        inAggiornamento = true;
        Aula sceltaAula = aula.getValue();
        Docente sceltoDocente = docente.getValue();
        List<Aula> aule = new ArrayList<>();
        aule.add(null);
        aule.addAll(gestoreAule.cerca(new CriteriAule()));
        List<Docente> docenti = new ArrayList<>();
        docenti.add(null);
        docenti.addAll(gestoreDocenti.cerca(new CriteriDocenti()));
        aula.getItems().setAll(aule);
        docente.getItems().setAll(docenti);
        aula.setValue(aule.contains(sceltaAula) ? sceltaAula : null);
        docente.setValue(docenti.contains(sceltoDocente) ? sceltoDocente : null);
        inAggiornamento = false;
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

    /**
     * @brief Toglie tutti i filtri e mostra di nuovo tutte le prenotazioni.
     */
    @FXML
    private void onAzzeraTutto() {
        inAggiornamento = true;
        aula.setValue(null);
        docente.setValue(null);
        denominazione.clear();
        inAggiornamento = false;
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
     * @brief Dice se è attiva la vista calendario.
     *
     * @return `true` se è mostrato il calendario.
     */
    private boolean inCalendario() {
        return vistaCalendario.isSelected();
    }

    /**
     * @brief Fa seguire al riquadro bianco dell'interruttore la vista attiva.
     *
     * Il riquadro ha la larghezza della variabile larghezzaIndicatore e si
     * sposta con translateX: a riposo coincide con il pulsante scelto e lo
     * segue quando questo cambia misura (caratteri, scala dello schermo).
     * Quando l'Operatore sceglie l'altra vista scorre sotto di essa.
     *
     * @see #scorriIndicatore(ToggleButton)
     */
    private void collegaIndicatoreVista() {
        indicatoreVista.minWidthProperty().bind(larghezzaIndicatore);
        indicatoreVista.prefWidthProperty().bind(larghezzaIndicatore);
        indicatoreVista.maxWidthProperty().bind(larghezzaIndicatore);
        for (final ToggleButton pulsante : new ToggleButton[] {vistaTabella, vistaCalendario}) {
            pulsante.boundsInParentProperty().addListener((o, prima, ora) -> {
                boolean scorre = scorrimentoIndicatore != null
                        && scorrimentoIndicatore.getStatus() == Animation.Status.RUNNING;
                if (pulsante.isSelected() && !scorre) {
                    indicatoreVista.setTranslateX(pulsante.getLayoutX());
                    larghezzaIndicatore.set(pulsante.getWidth());
                }
            });
            pulsante.selectedProperty().addListener((o, prima, ora) -> {
                if (ora) {
                    scorriIndicatore(pulsante);
                }
            });
        }
    }

    /**
     * @brief Fa scorrere il riquadro bianco dell'interruttore fino al pulsante indicato.
     *
     * Se un altro scorrimento è in corso, il nuovo parte dal punto raggiunto.
     *
     * @param[in] pulsante Pulsante della vista appena scelta.
     */
    private void scorriIndicatore(ToggleButton pulsante) {
        if (scorrimentoIndicatore != null) {
            scorrimentoIndicatore.stop();
        }
        scorrimentoIndicatore = new Timeline(new KeyFrame(DURATA_SCORRIMENTO_VISTA,
                new KeyValue(indicatoreVista.translateXProperty(), pulsante.getLayoutX(), Interpolator.EASE_BOTH),
                new KeyValue(larghezzaIndicatore, pulsante.getWidth(), Interpolator.EASE_BOTH)));
        scorrimentoIndicatore.play();
    }

    /**
     * @brief Restituisce la prenotazione selezionata nella vista attiva.
     *
     * @return La prenotazione selezionata, oppure `null`.
     */
    private Prenotazione selezionata() {
        return inCalendario() ? calendario.getSelezionata() : tabella.getSelectionModel().getSelectedItem();
    }

    /**
     * @brief Dice se almeno un filtro è impostato.
     *
     * @return `true` se aula, docente o denominazione sono impostati.
     */
    private boolean filtriAttivi() {
        return aula.getValue() != null || docente.getValue() != null || !denominazione.getText().trim().isEmpty();
    }

    /**
     * @brief Mostra il messaggio adatto quando l'elenco è vuoto.
     *
     * @param[in] archivioVuoto `true` se l'archivio non contiene prenotazioni,
     *                          `false` se nessuna prenotazione soddisfa i filtri.
     */
    private void mostraStatoVuoto(boolean archivioVuoto) {
        titoloVuoto.setText(archivioVuoto ? NESSUNA_PRENOTAZIONE_PRESENTE : NESSUNA_PRENOTAZIONE_TROVATA);
        testoVuoto.setText(archivioVuoto ? TESTO_ARCHIVIO_VUOTO : TESTO_NESSUN_RISULTATO);
        Dialoghi.mostra(aggiungiVuoto, archivioVuoto);
        Dialoghi.mostra(azzeraVuoto, !archivioVuoto);
    }

    /**
     * @brief Aggiorna il testo della selezione e lo stato dei pulsanti Modifica ed Elimina.
     */
    private void aggiornaSelezione() {
        Prenotazione p = selezionata();
        infoSelezione.setText(p == null ? NESSUNA_SELEZIONE : SELEZIONATA + descrivi(p));
        modifica.setDisable(p == null);
        elimina.setDisable(p == null);
    }

    /**
     * @brief Aggiorna la vista dopo la chiusura del modulo.
     */
    private void dopoModulo() {
        aggiornaScelte();
        aggiornaElenco();
        if (modulo.haRegistrato()) {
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
     * @brief Descrive brevemente una prenotazione (es. "Lun 15/12/2026 · 09:00–11:00 · E1-101").
     *
     * @param[in] p Prenotazione.
     * @return Il testo.
     */
    private static String descrivi(Prenotazione p) {
        Intervallo i = p.getIntervallo();
        return Dialoghi.giornoBreve(i.getData()) + SPAZIO + Formati.data(i.getData()) + PUNTO
                + Dialoghi.orario(i) + PUNTO + p.getAula().getCodice();
    }

    /**
     * @brief Prepara i dati di una prenotazione per i dialoghi di conferma.
     *
     * @param[in] p Prenotazione da descrivere.
     * @return Righe etichetta | valore.
     */
    private static Map<String, Node> datiPrenotazione(Prenotazione p) {
        Intervallo i = p.getIntervallo();
        Map<String, Node> dati = new LinkedHashMap<>();
        dati.put(ETICHETTA_DATA, Dialoghi.valore(Dialoghi.giorno(i.getData()) + SPAZIO + Formati.data(i.getData()),
                "medio"));
        dati.put(ETICHETTA_ORARIO, Dialoghi.valore(Dialoghi.orario(i)));
        HBox aulaPrenotata = new HBox(8, Dialoghi.chipCodice(p.getAula().getCodice()),
                Dialoghi.valore(p.getAula().getNome()));
        aulaPrenotata.setAlignment(Pos.CENTER_LEFT);
        dati.put(ETICHETTA_AULA, aulaPrenotata);
        dati.put(ETICHETTA_DOCENTE, Dialoghi.valore(p.getDocente().getCognome() + SPAZIO + p.getDocente().getNome()));
        dati.put(ETICHETTA_ATTIVITA, Dialoghi.valore(p.getTipo().getEtichetta() + PUNTO + p.getDenominazione()));
        if (p.getSerie().isPresent()) {
            Serie serie = p.getSerie().get();
            dati.put(ETICHETTA_RICORRENZA,
                    Dialoghi.valore(OGNI_SETTIMANA_FINO_AL + Formati.data(serie.getDataTermine())));
        }
        return dati;
    }

    /**
     * @brief Imposta le colonne della tabella, il doppio clic, la selezione e le righe passate.
     */
    private void configuraTabella() {
        tabella.getSelectionModel().selectedItemProperty().addListener((o, prima, ora) -> aggiornaSelezione());
        tabella.setRowFactory(t -> {
            final TableRow<Prenotazione> riga = new TableRow<Prenotazione>() {
                @Override
                protected void updateItem(Prenotazione p, boolean vuota) {
                    super.updateItem(p, vuota);
                    getStyleClass().remove("passata");
                    if (!vuota && p != null && gestore != null && !gestore.modificabile(p)) {
                        getStyleClass().add("passata");
                    }
                }
            };
            riga.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !riga.isEmpty()) {
                    onModifica();
                }
            });
            return riga;
        });
        impostaColonna(colonnaTabData, p -> {
            Label giorno = new Label(Dialoghi.giornoBreve(p.getIntervallo().getData()));
            giorno.getStyleClass().add("giorno-settimana");
            giorno.setMinWidth(Region.USE_PREF_SIZE);
            Label data = new Label(Formati.data(p.getIntervallo().getData()));
            data.getStyleClass().add("testo-selezionabile");
            HBox valore = new HBox(6, giorno, data);
            valore.setAlignment(Pos.CENTER_LEFT);
            return valore;
        });
        impostaColonna(colonnaTabOrario, p -> new Label(Dialoghi.orario(p.getIntervallo())));
        impostaColonna(colonnaTabAula, p -> {
            Label nome = new Label(p.getAula().getNome());
            nome.setMinWidth(0);
            HBox valore = new HBox(8, Dialoghi.chipCodice(p.getAula().getCodice()), nome);
            valore.setAlignment(Pos.CENTER_LEFT);
            return valore;
        });
        impostaColonna(colonnaTabDocente,
            p -> new Label(p.getDocente().getCognome() + SPAZIO + p.getDocente().getNome()));
        impostaColonna(colonnaTabTipo, p -> {
            Label badge = new Label(p.getTipo().getEtichetta());
            badge.getStyleClass().addAll("badge-tipo", "tipo-" + p.getTipo().name());
            badge.setMinWidth(Region.USE_PREF_SIZE);
            return badge;
        });
        impostaColonna(colonnaTabDenominazione, p -> {
            Label testo = new Label(p.getDenominazione());
            testo.setMinWidth(0);
            HBox valore = new HBox(8, testo);
            valore.setAlignment(Pos.CENTER_LEFT);
            if (p.getSerie().isPresent()) {
                StackPane icona = Dialoghi.icona(Dialoghi.ICONA_SERIE, "icona-14", "tratto-grigio");
                icona.setMouseTransparent(false);
                Tooltip.install(icona, new Tooltip(SERIE_FINO_AL + Formati.data(p.getSerie().get().getDataTermine())));
                valore.getChildren().add(icona);
            }
            if (p.getAula().isIndisponibileIn(p.getIntervallo().getData())) {
                PeriodoIndisponibilita periodo = p.getAula().getIndisponibilita().get();
                Label badgeTimeout = new Label("In timeout");
                badgeTimeout.getStyleClass().add("badge-indisponibile");
                badgeTimeout.setMinWidth(Region.USE_PREF_SIZE);
                Tooltip.install(badgeTimeout, new Tooltip(String.format(
                        "Aula non disponibile tra %s e %s: prenotazione non cancellata (in timeout).",
                        Formati.data(periodo.getDataInizio()),
                        Formati.data(periodo.getDataFine()))));
                valore.getChildren().add(badgeTimeout);
            }
            return valore;
        }, "cella-senza-bordo");
        impostaColonna(colonnaTabAzioni, this::azioniRiga, "cella-azioni");
    }

    /**
     * @brief Imposta il contenuto delle celle di una colonna a partire dalla prenotazione della riga.
     *
     * @param[in,out] colonna Colonna da impostare.
     * @param[in] grafica Funzione che dà il contenuto della cella.
     * @param[in] classi Classi di stile aggiuntive delle celle.
     */
    private static void impostaColonna(TableColumn<Prenotazione, Prenotazione> colonna,
            final Function<Prenotazione, Node> grafica, final String... classi) {
        colonna.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        colonna.setCellFactory(c -> {
            TableCell<Prenotazione, Prenotazione> cella = new TableCell<Prenotazione, Prenotazione>() {
                @Override
                protected void updateItem(Prenotazione p, boolean vuota) {
                    super.updateItem(p, vuota);
                    setText(null);
                    setGraphic(vuota || p == null ? null : grafica.apply(p));
                }
            };
            cella.getStyleClass().addAll(classi);
            return cella;
        });
    }

    /**
     * @brief Crea i pulsanti Modifica ed Elimina di una riga.
     *
     * La matita di una prenotazione già iniziata o passata resta visibile
     * ma attenuata: un clic spiega perché non si può modificare.
     *
     * @param[in] p Prenotazione della riga.
     * @return La grafica della cella.
     */
    private Node azioniRiga(final Prenotazione p) {
        boolean modificabile = gestore == null || gestore.modificabile(p);
        Button matita = new Button();
        matita.getStyleClass().setAll("bottone-azione");
        if (!modificabile) {
            matita.getStyleClass().add("attenuato");
        }
        matita.setGraphic(Dialoghi.icona(Dialoghi.ICONA_MATITA, "icona-14"));
        matita.setTooltip(new Tooltip(modificabile ? MODIFICA : SOLO_CANCELLARE));
        matita.setFocusTraversable(false);
        matita.setOnAction(e -> {
            tabella.getSelectionModel().select(p);
            onModifica();
        });
        Button cestino = new Button();
        cestino.getStyleClass().setAll("bottone-azione");
        cestino.setGraphic(Dialoghi.icona(Dialoghi.ICONA_CESTINO, "icona-14", "tratto-rosso"));
        cestino.setTooltip(new Tooltip(ELIMINA));
        cestino.setFocusTraversable(false);
        cestino.setOnAction(e -> {
            tabella.getSelectionModel().select(p);
            onElimina();
        });
        HBox azioni = new HBox(2, matita, cestino);
        azioni.setAlignment(Pos.CENTER);
        return azioni;
    }

    /**
     * @brief Distribuisce la larghezza della banda tra i filtri Aula, Docente e Denominazione.
     *
     * Ogni filtro riceve la larghezza della sua etichetta; lo spazio che
     * resta va alle caselle secondo PESI_BANDA.
     */
    private void proporzionaBanda() {
        Insets margini = banda.getInsets();
        double spazi = banda.getSpacing() * (banda.getChildren().size() - 1);
        HBox[] campi = {campoAula, campoDocente, campoDenominazione};
        double[] etichette = new double[campi.length];
        double libero = banda.getWidth() - margini.getLeft() - margini.getRight()
                - aggiungiBanda.prefWidth(-1) - spazi - 2 * banda.getSpacing();
        double somma = 0;
        for (int i = 0; i < campi.length; i++) {
            etichette[i] = Dialoghi.larghezzaEtichetta(campi[i]);
            libero -= etichette[i];
            somma += PESI_BANDA[i];
        }
        double unita = Math.max(0, libero) / somma;
        for (int i = 0; i < campi.length; i++) {
            campi[i].setPrefWidth(etichette[i] + unita * PESI_BANDA[i]);
        }
    }
}
