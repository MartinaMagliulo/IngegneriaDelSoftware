/**
 * @file DocentiController.java
 * @brief Definisce la classe DocentiController.
 * @author Martina Magliulo
 * @date 14 dicembre 2026
 * @version 1.4
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.CriteriDocenti;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.notifiche.InvioPreparato;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import it.unisa.diem.isitfree.servizi.GestoreDocenti;
import it.unisa.diem.isitfree.servizi.GestorePrenotazioni;
import it.unisa.diem.isitfree.servizi.OperazioneNonConsentitaException;
import it.unisa.diem.isitfree.util.Formati;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

/**
 * @brief Controller della sezione Docenti: elenco, ricerca e comandi (UC5-UC8).
 *
 * Legge i campi di ricerca, chiama GestoreDocenti e mostra il risultato o
 * l'errore ricevuto. Quando un docente da eliminare ha prenotazioni, le
 * elenca e, su richiesta, le fa cancellare da GestorePrenotazioni prima di
 * eliminare il docente (FI2.14, FI2.15). Non contiene regole.
 *
 * @see GestoreDocenti
 * @see GestorePrenotazioni
 * @see CriteriDocenti
 * @see ModuloDocenteController
 * @see Dialoghi
 */
public class DocentiController {

    /** @brief Messaggio dell'elenco vuoto quando l'archivio non ha docenti. */
    private static final String NESSUN_DOCENTE_PRESENTE = "Nessun docente presente";

    /** @brief Spiegazione dell'elenco vuoto quando l'archivio non ha docenti. */
    private static final String TESTO_ARCHIVIO_VUOTO = "L'archivio non contiene ancora docenti. "
            + "Aggiungi il primo per poterlo associare alle prenotazioni.";

    /** @brief Messaggio dell'elenco vuoto quando nessun docente soddisfa i criteri (UC8). */
    private static final String NESSUN_DOCENTE_TROVATO = "Nessun docente trovato";

    /** @brief Spiegazione dell'elenco vuoto quando nessun docente soddisfa i criteri. */
    private static final String TESTO_NESSUN_RISULTATO = "Nessun docente soddisfa tutti i criteri inseriti.";

    /** @brief Nome al singolare per il conteggio. */
    private static final String DOCENTE = "docente";

    /** @brief Nome al plurale per il conteggio. */
    private static final String DOCENTI = "docenti";

    /** @brief Parola tra il numero di risultati e il totale. */
    private static final String DI = " di ";

    /** @brief Testo della selezione vuota. */
    private static final String NESSUNA_SELEZIONE = "Nessun docente selezionato";

    /** @brief Prefisso del testo della selezione. */
    private static final String SELEZIONATO = "Selezionato: ";

    /** @brief Spazio tra cognome e nome. */
    private static final String SPAZIO = " ";

    /** @brief Suggerimento del pulsante di modifica in una riga. */
    private static final String MODIFICA = "Modifica";

    /** @brief Suggerimento del pulsante di eliminazione in una riga. */
    private static final String ELIMINA = "Elimina";

    /** @brief Titolo della conferma di eliminazione (IU4.1). */
    private static final String TITOLO_ELIMINA = "Eliminare il docente?";

    /** @brief Descrizione della conferma di eliminazione. */
    private static final String DESCRIZIONE_ELIMINA =
            "Il docente verrà rimosso dall'archivio. L'operazione non si può annullare.";

    /** @brief Pulsante della conferma di eliminazione. */
    private static final String PULSANTE_ELIMINA = "Elimina docente";

    /** @brief Titolo del dialogo di blocco (FI2.13, IU4.4). */
    private static final String TITOLO_BLOCCO = "Il docente ha prenotazioni associate";

    /** @brief Descrizione del dialogo di blocco. */
    private static final String DESCRIZIONE_BLOCCO = "Finché ha prenotazioni, passate o future, il docente "
            + "non si può eliminare. Puoi eliminarle tutte qui e procedere poi all'eliminazione del docente.";

    /** @brief Nota del dialogo di blocco: numero delle prenotazioni non ancora iniziate (FI6.17). */
    private static final String NOTA_BLOCCO = "Tutte le prenotazioni elencate saranno cancellate. Per le %d "
            + "non ancora iniziate il docente riceverà un'e-mail di cancellazione. Al termine potrai "
            + "confermare l'eliminazione del docente. L'operazione non si può annullare.";

    /** @brief Nota del dialogo di blocco con una sola prenotazione non ancora iniziata. */
    private static final String NOTA_BLOCCO_UNA = "Tutte le prenotazioni elencate saranno cancellate. Per "
            + "quella non ancora iniziata il docente riceverà un'e-mail di cancellazione. Al termine "
            + "potrai confermare l'eliminazione del docente. L'operazione non si può annullare.";

    /** @brief Nota del dialogo di blocco quando tutte le prenotazioni sono già iniziate o passate. */
    private static final String NOTA_BLOCCO_PASSATE = "Tutte le prenotazioni elencate, già passate, saranno "
            + "cancellate. Al termine potrai confermare l'eliminazione del docente. L'operazione non si può "
            + "annullare.";

    /** @brief Pulsante del dialogo di blocco (FI2.15). */
    private static final String PULSANTE_ELIMINA_PRENOTAZIONI = "Elimina tutte le prenotazioni";

    /** @brief Titolo dell'avviso dopo la cancellazione delle prenotazioni del docente. */
    private static final String PRENOTAZIONI_ELIMINATE = "Prenotazioni eliminate";

    /** @brief Testo dell'avviso dopo la cancellazione delle prenotazioni del docente. */
    private static final String PRENOTAZIONI_RIMOSSE = "Le prenotazioni di %s sono state cancellate.";

    /** @brief Titolo dell'errore quando le prenotazioni non si sono potute cancellare. */
    private static final String ERRORE_PRENOTAZIONI = "Impossibile cancellare le prenotazioni";

    /** @brief Intestazioni delle colonne della tabellina delle prenotazioni. */
    private static final String[] COLONNE_PRENOTAZIONI = {"Data", "Orario", "Aula", "Attività"};

    /** @brief Larghezze preferite delle colonne della tabellina delle prenotazioni. */
    private static final double[] LARGHEZZE_PRENOTAZIONI = {130, 110, 80, 200};

    /** @brief Righe della tabellina visibili senza scorrere. */
    private static final int RIGHE_VISIBILI = 5;

    /** @brief Altezza di una riga e dell'intestazione della tabellina (classe `tabella-compatta`). */
    private static final double ALTEZZA_RIGA = 34;

    /** @brief Valore della riga "Prenotazioni" di un docente eliminabile. */
    private static final String NESSUNA_ASSOCIATA = "Nessuna associata";

    /** @brief Titolo dell'avviso dopo l'eliminazione. */
    private static final String DOCENTE_ELIMINATO = "Docente eliminato";

    /** @brief Fine del testo dell'avviso dopo l'eliminazione. */
    private static final String RIMOSSO = " è stato rimosso dall'archivio.";

    /** @brief Etichetta del cognome e del nome nei dialoghi. */
    private static final String ETICHETTA_DOCENTE = "Docente";
    /** @brief Etichetta dell'e-mail nei dialoghi. */
    private static final String ETICHETTA_EMAIL = "E-mail";
    /** @brief Etichetta delle prenotazioni nei dialoghi. */
    private static final String ETICHETTA_PRENOTAZIONI = "Prenotazioni";

    /** @brief File FXML del modulo di inserimento e modifica. */
    private static final String FXML_MODULO = "ModuloDocente.fxml";

    /** @brief Pesi della larghezza dei campi Cognome, Nome ed E-mail nella banda di ricerca. */
    private static final double[] PESI_BANDA = {1, 1, 1.4};

    private GestoreDocenti gestore;
    /** @brief Gestore delle prenotazioni, per cancellare quelle del docente da eliminare. */
    private GestorePrenotazioni gestorePrenotazioni;
    private CriteriDocenti criteri;
    private ModuloDocenteController modulo;

    /** @brief Azione da eseguire dopo ogni modifica dell'archivio (contatori del menu). */
    private Runnable alCambiamento;
    /** @brief `true` mentre il controller aggiorna i campi, per non ripetere la ricerca. */
    private boolean inAggiornamento;

    /** @brief Riquadro con banda di ricerca, riga di stato e tabella. */
    @FXML
    private VBox card;
    /** @brief Banda di ricerca. */
    @FXML
    private HBox banda;
    /** @brief Riquadro del campo Cognome. */
    @FXML
    private HBox campoCognome;
    /** @brief Riquadro del campo Nome. */
    @FXML
    private HBox campoNome;
    /** @brief Riquadro del campo E-mail. */
    @FXML
    private HBox campoEmail;
    /** @brief Testo cercato nel cognome (ricerca parziale, FI2.8). */
    @FXML
    private TextField cognome;
    /** @brief Testo cercato nel nome (ricerca parziale, FI2.9). */
    @FXML
    private TextField nome;
    /** @brief E-mail cercata (ricerca esatta, FI2.10). */
    @FXML
    private TextField email;
    /** @brief Pulsante "Aggiungi docente" della banda di ricerca. */
    @FXML
    private Button aggiungiBanda;
    /** @brief Conteggio dei docenti mostrati. */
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
    /** @brief Tabella dei docenti. */
    @FXML
    private TableView<Docente> tabella;
    /** @brief Colonna del cognome. */
    @FXML
    private TableColumn<Docente, Docente> colonnaTabCognome;
    /** @brief Colonna del nome. */
    @FXML
    private TableColumn<Docente, Docente> colonnaTabNome;
    /** @brief Colonna dell'e-mail. */
    @FXML
    private TableColumn<Docente, Docente> colonnaTabEmail;
    /** @brief Colonna dei comandi di riga. */
    @FXML
    private TableColumn<Docente, Docente> colonnaTabAzioni;
    /** @brief Titolo dell'elenco vuoto. */
    @FXML
    private Label titoloVuoto;
    /** @brief Spiegazione dell'elenco vuoto. */
    @FXML
    private Label testoVuoto;
    /** @brief Pulsante "Azzera tutto" dell'elenco vuoto. */
    @FXML
    private Button azzeraVuoto;
    /** @brief Pulsante "Aggiungi docente" dell'elenco vuoto. */
    @FXML
    private Button aggiungiVuoto;

    /**
     * @brief Prepara tabella e campi di ricerca.
     *
     * È chiamato da JavaFX dopo il caricamento del file FXML.
     */
    @FXML
    private void initialize() {
        Dialoghi.arrotonda(card, 10);
        configuraTabella();
        cognome.textProperty().addListener((o, prima, ora) -> aggiornaSeLibero());
        nome.textProperty().addListener((o, prima, ora) -> aggiornaSeLibero());
        email.textProperty().addListener((o, prima, ora) -> aggiornaSeLibero());
        banda.widthProperty().addListener((o, prima, ora) -> proporzionaBanda());
        mostraStatoVuoto(true);
        conteggio.setText(0 + SPAZIO + DOCENTI);
        aggiornaSelezione();
    }

    /**
     * @brief Collega il controller alla logica applicativa.
     *
     * @pre `gestore != null && gestorePrenotazioni != null`
     * @post I criteri di ricerca sono vuoti e l'elenco mostra tutti i docenti.
     *
     * @param[in] gestore Gestore della sezione Docenti.
     * @param[in] gestorePrenotazioni Gestore delle prenotazioni, per cancellare
     *            quelle di un docente prima di eliminarlo (FI2.15).
     * @see FinestraPrincipaleController#avvia
     */
    public void collega(GestoreDocenti gestore, GestorePrenotazioni gestorePrenotazioni) {
        this.gestore = gestore;
        this.gestorePrenotazioni = gestorePrenotazioni;
        this.criteri = new CriteriDocenti();
        FXMLLoader caricatore = new FXMLLoader(DocentiController.class.getResource(FXML_MODULO));
        try {
            caricatore.load();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        modulo = caricatore.getController();
        modulo.collega(gestore);
        azzeraCampi();
        aggiornaElenco();
    }

    /**
     * @brief Ricalcola l'elenco dei docenti con i criteri di ricerca impostati (UC8).
     *
     * Legge i campi di ricerca, aggiorna i criteri e chiede i docenti al
     * gestore, che li restituisce ordinati per cognome e nome (FI2.7). Se
     * nessun docente soddisfa i criteri mostra un messaggio al posto
     * dell'elenco.
     *
     * @see GestoreDocenti#cerca(CriteriDocenti)
     */
    @FXML
    public void aggiornaElenco() {
        if (gestore == null) {
            return;
        }
        int totale = gestore.cerca(new CriteriDocenti()).size();
        criteri.setCognome(cognome.getText());
        criteri.setNome(nome.getText());
        criteri.setEmail(email.getText());
        List<Docente> trovati = gestore.cerca(criteri);
        Docente selezionato = tabella.getSelectionModel().getSelectedItem();
        tabella.getItems().setAll(trovati);
        tabella.refresh();
        if (selezionato != null && trovati.contains(selezionato)) {
            tabella.getSelectionModel().select(selezionato);
        } else {
            tabella.getSelectionModel().clearSelection();
        }
        boolean criteriAttivi = criteriAttivi();
        String parola = totale == 1 ? DOCENTE : DOCENTI;
        conteggio.setText(criteriAttivi
                ? trovati.size() + DI + totale + SPAZIO + parola
                : totale + SPAZIO + parola);
        Dialoghi.mostra(azzeraTutto, criteriAttivi);
        mostraStatoVuoto(totale == 0);
        aggiornaSelezione();
    }

    /**
     * @brief Apre il modulo per inserire un nuovo docente (UC5) e poi aggiorna l'elenco.
     *
     * @see ModuloDocenteController#nuovo()
     */
    @FXML
    public void onAggiungi() {
        if (gestore == null) {
            return;
        }
        modulo.nuovo();
        dopoModulo();
    }

    /**
     * @brief Apre il modulo per modificare il docente selezionato (UC6) e poi aggiorna l'elenco.
     *
     * @see ModuloDocenteController#modifica(Docente)
     */
    @FXML
    public void onModifica() {
        Docente docente = tabella.getSelectionModel().getSelectedItem();
        if (gestore == null || docente == null) {
            return;
        }
        modulo.modifica(docente);
        dopoModulo();
    }

    /**
     * @brief Elimina il docente selezionato, dopo i controlli e la conferma (UC7).
     *
     * Chiede al gestore quante prenotazioni ha il docente: se ne ha, non lo
     * elimina e mostra il numero con l'elenco delle prenotazioni (FI2.13,
     * FI2.14, IU4.4), offrendo un pulsante per cancellarle tutte con un clic
     * (FI2.15) e aprire poi la schermata di conferma dell'eliminazione del
     * docente; se invece non ha prenotazioni apre direttamente quella
     * schermata (IU4.1). Un errore di salvataggio è mostrato con
     * Dialoghi#errore(String).
     *
     * @see GestoreDocenti#contaPrenotazioni(Docente)
     * @see GestoreDocenti#elimina(Docente)
     * @see #proponiEliminazionePrenotazioni(Docente)
     * @see #confermaEdEliminaDocente(Docente)
     */
    @FXML
    public void onElimina() {
        Docente docente = tabella.getSelectionModel().getSelectedItem();
        if (gestore == null || docente == null) {
            return;
        }
        int prenotazioni = gestore.contaPrenotazioni(docente);
        if (prenotazioni > 0) {
            proponiEliminazionePrenotazioni(docente);
            return;
        }
        confermaEdEliminaDocente(docente);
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
     * @brief Toglie tutti i criteri di ricerca e mostra di nuovo tutti i docenti.
     */
    @FXML
    private void onAzzeraTutto() {
        azzeraCampi();
        aggiornaElenco();
    }

    // ------------------------------------------------------------ parti private

    /**
     * @brief Mostra le prenotazioni del docente e, se l'Operatore lo chiede, le cancella tutte per poi aprire la conferma di eliminazione del docente (FI2.14, FI2.15).
     *
     * La cancellazione delle prenotazioni gira in sottofondo, perché il
     * gestore invia al docente l'e-mail con quelle non ancora iniziate
     * (FI6.17). Al termine l'archivio e i contatori sono aggiornati, viene
     * mostrato l'esito dell'e-mail e si apre la stessa schermata di conferma
     * usata per un docente senza prenotazioni (IU4.1).
     *
     * @param[in] docente Docente da eliminare, con almeno una prenotazione.
     * @see GestorePrenotazioni#eliminaTutteDi(Docente)
     * @see Dialoghi#bloccoConEliminazione
     * @see #confermaEdEliminaDocente(Docente)
     */
    private void proponiEliminazionePrenotazioni(final Docente docente) {
        List<Prenotazione> prenotazioni = gestore.prenotazioniDi(docente);
        int future = 0;
        for (Prenotazione prenotazione : prenotazioni) {
            if (gestorePrenotazioni.modificabile(prenotazione)) {
                future++;
            }
        }
        String nota = future == 0 ? NOTA_BLOCCO_PASSATE
                : future == 1 ? NOTA_BLOCCO_UNA : String.format(NOTA_BLOCCO, future);
        if (!Dialoghi.bloccoConEliminazione(TITOLO_BLOCCO, DESCRIZIONE_BLOCCO, datiDocente(docente),
                prenotazioni.size(), tabellaPrenotazioni(prenotazioni), nota,
                PULSANTE_ELIMINA_PRENOTAZIONI)) {
            return;
        }
        InvioPreparato invio;
        try {
            invio = gestorePrenotazioni.eliminaTutteDi(docente);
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
        dopoEliminazionePrenotazioni(docente, invio);
    }

    /**
     * @brief Aggiorna i contatori, fa partire l'e-mail in sottofondo e apre la conferma di eliminazione del docente.
     *
     * @param[in] docente Docente da eliminare, ormai senza prenotazioni.
     * @param[in] invio E-mail di cancellazione da inviare al docente.
     */
    private void dopoEliminazionePrenotazioni(final Docente docente, InvioPreparato invio) {
        aggiornaElenco();
        notificaCambiamento();
        Dialoghi.avviso(PRENOTAZIONI_ELIMINATE,
                String.format(PRENOTAZIONI_RIMOSSE, nomeCompleto(docente)));
        Dialoghi.inviaInSottofondo(invio);
        Platform.runLater(() -> confermaEdEliminaDocente(docente));
    }

    /**
     * @brief Mostra la schermata di conferma di un docente senza prenotazioni e, se confermato, lo elimina (UC7, IU4.1).
     *
     * È usata sia direttamente quando il docente non ha prenotazioni associate,
     * sia dopo la cancellazione in blocco di tutte le sue prenotazioni
     * (FI2.15).
     *
     * @param[in] docente Docente privo di prenotazioni associate.
     * @see GestoreDocenti#elimina(Docente)
     */
    private void confermaEdEliminaDocente(Docente docente) {
        Map<String, Node> dati = datiDocente(docente);
        Circle pallino = new Circle(4);
        pallino.getStyleClass().add("pallino-successo");
        HBox libero = new HBox(8, pallino, Dialoghi.valore(NESSUNA_ASSOCIATA, "valore-successo"));
        libero.setAlignment(Pos.CENTER_LEFT);
        dati.put(ETICHETTA_PRENOTAZIONI, libero);
        if (!Dialoghi.confermaEliminazione(TITOLO_ELIMINA, DESCRIZIONE_ELIMINA, dati, PULSANTE_ELIMINA)) {
            return;
        }
        try {
            gestore.elimina(docente);
            Dialoghi.avviso(DOCENTE_ELIMINATO, nomeCompleto(docente) + RIMOSSO);
        } catch (OperazioneNonConsentitaException | PersistenzaException e) {
            Dialoghi.errore(e.getMessage());
        }
        aggiornaElenco();
        notificaCambiamento();
    }

    /**
     * @brief Costruisce la tabellina delle prenotazioni di un docente (IU4.4).
     *
     * Colonne Data, Orario, Aula e Attività; le prenotazioni già iniziate o
     * passate sono in grigio. Senza scorrere si vedono al più RIGHE_VISIBILI
     * righe.
     *
     * @param[in] prenotazioni Prenotazioni del docente, in ordine cronologico.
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
            p -> p.getAula().getCodice(),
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
     * @brief Ripete la ricerca, se il cambiamento non è dovuto al controller stesso.
     */
    private void aggiornaSeLibero() {
        if (!inAggiornamento) {
            aggiornaElenco();
        }
    }

    /**
     * @brief Svuota i campi di ricerca senza ripetere la ricerca.
     */
    private void azzeraCampi() {
        inAggiornamento = true;
        cognome.clear();
        nome.clear();
        email.clear();
        inAggiornamento = false;
    }

    /**
     * @brief Dice se almeno un criterio di ricerca è impostato.
     *
     * @return `true` se un campo di ricerca non è vuoto.
     */
    private boolean criteriAttivi() {
        return !cognome.getText().trim().isEmpty() || !nome.getText().trim().isEmpty()
                || !email.getText().trim().isEmpty();
    }

    /**
     * @brief Mostra il messaggio adatto quando l'elenco è vuoto.
     *
     * @param[in] archivioVuoto `true` se l'archivio non contiene docenti,
     *                          `false` se nessun docente soddisfa i criteri.
     */
    private void mostraStatoVuoto(boolean archivioVuoto) {
        titoloVuoto.setText(archivioVuoto ? NESSUN_DOCENTE_PRESENTE : NESSUN_DOCENTE_TROVATO);
        testoVuoto.setText(archivioVuoto ? TESTO_ARCHIVIO_VUOTO : TESTO_NESSUN_RISULTATO);
        Dialoghi.mostra(aggiungiVuoto, archivioVuoto);
        Dialoghi.mostra(azzeraVuoto, !archivioVuoto);
        HBox[] campi = {campoCognome, campoNome, campoEmail};
        for (HBox campo : campi) {
            campo.setDisable(archivioVuoto);
            campo.getStyleClass().remove("disattivo");
            if (archivioVuoto) {
                campo.getStyleClass().add("disattivo");
            }
        }
    }

    /**
     * @brief Aggiorna il testo della selezione e lo stato dei pulsanti Modifica ed Elimina.
     */
    private void aggiornaSelezione() {
        Docente docente = tabella.getSelectionModel().getSelectedItem();
        infoSelezione.setText(docente == null ? NESSUNA_SELEZIONE : SELEZIONATO + nomeCompleto(docente));
        modifica.setDisable(docente == null);
        elimina.setDisable(docente == null);
    }

    /**
     * @brief Aggiorna l'elenco dopo la chiusura del modulo e seleziona il docente registrato.
     */
    private void dopoModulo() {
        Docente registrato = modulo.getUltimoRegistrato();
        aggiornaElenco();
        if (registrato != null) {
            if (tabella.getItems().contains(registrato)) {
                tabella.getSelectionModel().select(registrato);
                tabella.scrollTo(registrato);
            }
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
     * @brief Prepara i dati di un docente per i dialoghi di conferma e di blocco.
     *
     * @param[in] docente Docente da descrivere.
     * @return Righe etichetta | valore.
     */
    private static Map<String, Node> datiDocente(Docente docente) {
        Map<String, Node> dati = new LinkedHashMap<>();
        Label avatar = avatar(docente);
        HBox persona = new HBox(10, avatar, Dialoghi.valore(nomeCompleto(docente), "medio"));
        persona.setAlignment(Pos.CENTER_LEFT);
        dati.put(ETICHETTA_DOCENTE, persona);
        dati.put(ETICHETTA_EMAIL, Dialoghi.valore(docente.getEmail()));
        return dati;
    }

    /**
     * @brief Scrive cognome e nome di un docente.
     *
     * @param[in] docente Docente.
     * @return "Cognome Nome".
     */
    private static String nomeCompleto(Docente docente) {
        return docente.getCognome() + SPAZIO + docente.getNome();
    }

    /**
     * @brief Crea il cerchietto con le iniziali di un docente (prima del nome, poi del cognome).
     *
     * @param[in] docente Docente.
     * @return L'etichetta con le iniziali.
     */
    private static Label avatar(Docente docente) {
        Label avatar = new Label(iniziale(docente.getNome()) + iniziale(docente.getCognome()));
        avatar.getStyleClass().add("avatar");
        avatar.setMinWidth(Region.USE_PREF_SIZE);
        return avatar;
    }

    /**
     * @brief Restituisce la prima lettera di un testo, in maiuscolo.
     *
     * @param[in] testo Testo; può essere vuoto.
     * @return La prima lettera, oppure una stringa vuota se il testo non contiene lettere.
     */
    private static String iniziale(String testo) {
        for (int i = 0; i < testo.length(); i++) {
            if (Character.isLetter(testo.charAt(i))) {
                return String.valueOf(Character.toUpperCase(testo.charAt(i)));
            }
        }
        return "";
    }

    /**
     * @brief Imposta le colonne della tabella, il doppio clic e la selezione.
     */
    private void configuraTabella() {
        tabella.getSelectionModel().selectedItemProperty().addListener((o, prima, ora) -> aggiornaSelezione());
        tabella.setRowFactory(t -> {
            final TableRow<Docente> riga = new TableRow<>();
            riga.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !riga.isEmpty()) {
                    onModifica();
                }
            });
            return riga;
        });
        impostaColonna(colonnaTabCognome, docente -> {
            Label testo = new Label(docente.getCognome());
            testo.getStyleClass().add("testo-selezionabile");
            testo.setMinWidth(0);
            HBox persona = new HBox(10, avatar(docente), testo);
            persona.setAlignment(Pos.CENTER_LEFT);
            return persona;
        });
        impostaColonna(colonnaTabNome, docente -> new Label(docente.getNome()));
        impostaColonna(colonnaTabEmail, docente -> {
            Label testo = new Label(docente.getEmail());
            testo.getStyleClass().add("testo-secondario-tabella");
            return testo;
        }, "cella-senza-bordo");
        impostaColonna(colonnaTabAzioni, this::azioniRiga, "cella-azioni");
    }

    /**
     * @brief Imposta il contenuto delle celle di una colonna a partire dal docente della riga.
     *
     * @param[in,out] colonna Colonna da impostare.
     * @param[in] grafica Funzione che dà il contenuto della cella.
     * @param[in] classi Classi di stile aggiuntive delle celle.
     */
    private static void impostaColonna(TableColumn<Docente, Docente> colonna,
            final Function<Docente, Node> grafica, final String... classi) {
        colonna.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        colonna.setCellFactory(c -> {
            TableCell<Docente, Docente> cella = new TableCell<Docente, Docente>() {
                @Override
                protected void updateItem(Docente docente, boolean vuota) {
                    super.updateItem(docente, vuota);
                    setText(null);
                    setGraphic(vuota || docente == null ? null : grafica.apply(docente));
                }
            };
            cella.getStyleClass().addAll(classi);
            return cella;
        });
    }

    /**
     * @brief Crea i pulsanti Modifica ed Elimina di una riga.
     *
     * @param[in] docente Docente della riga.
     * @return La grafica della cella.
     */
    private Node azioniRiga(final Docente docente) {
        Button matita = new Button();
        matita.getStyleClass().setAll("bottone-azione");
        matita.setGraphic(Dialoghi.icona(Dialoghi.ICONA_MATITA, "icona-14"));
        matita.setTooltip(new Tooltip(MODIFICA));
        matita.setFocusTraversable(false);
        matita.setOnAction(e -> {
            tabella.getSelectionModel().select(docente);
            onModifica();
        });
        Button cestino = new Button();
        cestino.getStyleClass().setAll("bottone-azione");
        cestino.setGraphic(Dialoghi.icona(Dialoghi.ICONA_CESTINO, "icona-14", "tratto-rosso"));
        cestino.setTooltip(new Tooltip(ELIMINA));
        cestino.setFocusTraversable(false);
        cestino.setOnAction(e -> {
            tabella.getSelectionModel().select(docente);
            onElimina();
        });
        HBox azioni = new HBox(2, matita, cestino);
        azioni.setAlignment(Pos.CENTER);
        return azioni;
    }

    /**
     * @brief Distribuisce la larghezza della banda tra i campi Cognome, Nome ed E-mail.
     *
     * Ogni campo riceve la larghezza della sua etichetta; lo spazio che resta
     * va alle caselle di testo in proporzione 1 : 1 : 1,4.
     */
    private void proporzionaBanda() {
        Insets margini = banda.getInsets();
        double spazi = banda.getSpacing() * (banda.getChildren().size() - 1);
        HBox[] campi = {campoCognome, campoNome, campoEmail};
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
