/**
 * @file FinestraPrincipaleController.java
 * @brief Definisce la classe FinestraPrincipaleController.
 * @author Martina Magliulo
 * @date 14 dicembre 2026
 * @version 1.4
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.CriteriAule;
import it.unisa.diem.isitfree.dominio.CriteriDocenti;
import it.unisa.diem.isitfree.dominio.FiltroPrenotazioni;
import it.unisa.diem.isitfree.notifiche.EsitoInvio;
import it.unisa.diem.isitfree.servizi.GestoreAule;
import it.unisa.diem.isitfree.servizi.GestoreDocenti;
import it.unisa.diem.isitfree.servizi.GestorePrenotazioni;
import java.util.Map;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.binding.DoubleBinding;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * @brief Controller della finestra principale, con le sezioni Aule, Docenti e Prenotazioni (IU1.1).
 *
 * Riceve i tre gestori dalla radice di composizione
 * (it.unisa.diem.isitfree.avvio.App) e li distribuisce ai controller delle
 * sezioni. Non contiene regole: mostra la sezione scelta dall'Operatore.
 *
 * La finestra ha un menu laterale comprimibile, con il numero di elementi di
 * ogni sezione, e una barra superiore con il nome della sezione attiva. Il
 * pulsante "Aggiungi …" sta nella banda di ricerca di ogni sezione.
 *
 * Il menu si comprime e si espande con una breve animazione che parte subito
 * al clic: il menu scorre fino alla nuova larghezza mentre i testi svaniscono
 * o ricompaiono. Logo e icone non si spostano: il foglio di stile li mette
 * già al centro del menu compresso.
 *
 * Come tutte le classi del package `gui`, non è soggetta a test automatici (NF2).
 *
 * @see AuleController
 * @see DocentiController
 * @see PrenotazioniController
 */
public class FinestraPrincipaleController {

    /** @brief Larghezza del menu laterale espanso. */
    private static final double LARGHEZZA_MENU = 240;

    /** @brief Larghezza del menu laterale compresso. */
    private static final double LARGHEZZA_MENU_COMPRESSO = 64;

    /**
     * @brief Spazio orizzontale interno delle voci del menu (14 + 10 px).
     *
     * A sinistra ci sono 14 px perché l'icona stia al centro del menu
     * compresso (vedi `.voce-menu` nel foglio di stile).
     */
    private static final double MARGINE_VOCI = 24;

    /** @brief Durata dello scorrimento del menu tra le due larghezze. */
    private static final Duration DURATA_SCORRIMENTO = Duration.millis(220);

    /**
     * @brief Durata della dissolvenza dei testi quando il menu si comprime.
     *
     * È breve perché i testi spariscano prima che il menu, stringendosi, li
     * debba troncare.
     */
    private static final Duration DURATA_SCOMPARSA = Duration.millis(70);

    /**
     * @brief Istante in cui i testi ricompaiono mentre il menu si espande.
     *
     * A quel punto dello scorrimento il menu è già largo più di 210 px e i
     * testi ci stanno interi.
     */
    private static final Duration INIZIO_COMPARSA = Duration.millis(170);

    /** @brief Durata della comparsa dei testi quando il menu si espande. */
    private static final Duration DURATA_COMPARSA = Duration.millis(100);

    /** @brief Suggerimento del pulsante che comprime il menu. */
    private static final String COMPRIMI_MENU = "Comprimi menu";

    /** @brief Suggerimento del pulsante che espande il menu. */
    private static final String ESPANDI_MENU = "Espandi menu";

    /** @brief Stato del database quando l'archivio non è stato caricato. */
    private static final String DATABASE_NON_COLLEGATO = "Database non collegato";

    /** @brief Classe di stile della voce di menu attiva. */
    private static final String ATTIVA = "attiva";

    /** @brief Intervallo del controllo periodico delle indisponibilità scadute (FI1.27). */
    private static final Duration INTERVALLO_SCADENZE = Duration.seconds(60);

    /** @brief Titolo dell'avviso quando un'aula torna automaticamente disponibile. */
    private static final String TITOLO_AULA_DISPONIBILE = "Aula nuovamente disponibile";

    /** @brief Testo dell'avviso quando un'aula torna automaticamente disponibile. */
    private static final String TESTO_AULA_DISPONIBILE =
            "%s · %s è tornata automaticamente disponibile.";

    @FXML
    private AuleController auleController;
    @FXML
    private DocentiController docentiController;
    @FXML
    private PrenotazioniController prenotazioniController;

    /** @brief Radice della finestra, su cui si posano velo e avvisi. */
    @FXML
    private StackPane radice;
    /** @brief Menu laterale. */
    @FXML
    private VBox menu;
    /** @brief Nome e sottotitolo dell'applicazione accanto al logo. */
    @FXML
    private VBox testoLogo;
    /** @brief Voce di menu della sezione Aule. */
    @FXML
    private Button voceAule;
    /** @brief Voce di menu della sezione Docenti. */
    @FXML
    private Button voceDocenti;
    /** @brief Voce di menu della sezione Prenotazioni. */
    @FXML
    private Button vocePrenotazioni;
    /** @brief Contenuto della voce Aule (icona, testo, contatore). */
    @FXML
    private HBox graficaAule;
    /** @brief Contenuto della voce Docenti. */
    @FXML
    private HBox graficaDocenti;
    /** @brief Contenuto della voce Prenotazioni. */
    @FXML
    private HBox graficaPrenotazioni;
    /** @brief Testo della voce Aule. */
    @FXML
    private Label testoAule;
    /** @brief Testo della voce Docenti. */
    @FXML
    private Label testoDocenti;
    /** @brief Testo della voce Prenotazioni. */
    @FXML
    private Label testoPrenotazioni;
    /** @brief Numero di aule nell'archivio. */
    @FXML
    private Label contatoreAule;
    /** @brief Numero di docenti nell'archivio. */
    @FXML
    private Label contatoreDocenti;
    /** @brief Numero di prenotazioni nell'archivio. */
    @FXML
    private Label contatorePrenotazioni;
    /** @brief Testi dello stato del database. */
    @FXML
    private VBox testoDatabase;
    /** @brief Titolo dello stato del database. */
    @FXML
    private Label titoloDatabase;
    /** @brief Pallino verde o rosso dello stato del database. */
    @FXML
    private Circle pallinoDatabase;
    /** @brief Pulsante che comprime o espande il menu. */
    @FXML
    private Button comprimi;
    /** @brief Nome della sezione attiva, nella barra superiore. */
    @FXML
    private Label titoloSezione;
    /** @brief Radice della sezione Aule. */
    @FXML
    private Node aule;
    /** @brief Radice della sezione Docenti. */
    @FXML
    private Node docenti;
    /** @brief Radice della sezione Prenotazioni. */
    @FXML
    private Node prenotazioni;
    /** @brief Pannello dell'errore di avvio (UC14). */
    @FXML
    private VBox erroreAvvio;
    /** @brief Testo dell'errore di avvio. */
    @FXML
    private Label messaggioErroreAvvio;

    /** @brief Gestore delle aule, `null` finché l'applicazione non è avviata. */
    private GestoreAule gestoreAule;
    /** @brief Gestore dei docenti, `null` finché l'applicazione non è avviata. */
    private GestoreDocenti gestoreDocenti;
    /** @brief Gestore delle prenotazioni, `null` finché l'applicazione non è avviata. */
    private GestorePrenotazioni gestorePrenotazioni;
    /** @brief `true` se il menu laterale è compresso, o si sta comprimendo. */
    private boolean menuCompresso;
    /**
     * @brief Avanzamento della compressione del menu: 0 espanso, 1 compresso.
     *
     * La larghezza del menu e lo spostamento di logo e icone sono legati a
     * questo valore, così l'animazione deve far variare solo lui.
     */
    private final DoubleProperty compressione = new SimpleDoubleProperty(0);
    /** @brief Animazione del menu in corso, `null` se non ce n'è mai stata una. */
    private Timeline animazioneMenu;
    /** @brief Controllo periodico delle indisponibilità temporanee scadute (FI1.27). */
    private Timeline controlloScadenze;
    /** @brief `true` mentre è in corso la verifica in sottofondo delle scadenze. */
    private boolean scadenzeInCorso;

    /**
     * @brief Prepara la finestra: mostra la sezione Aule e collega gli aggiornamenti dei contatori.
     *
     * È chiamato da JavaFX dopo il caricamento del file FXML.
     */
    @FXML
    private void initialize() {
        graficaAule.prefWidthProperty().bind(voceAule.widthProperty().subtract(MARGINE_VOCI));
        graficaDocenti.prefWidthProperty().bind(voceDocenti.widthProperty().subtract(MARGINE_VOCI));
        graficaPrenotazioni.prefWidthProperty().bind(
                vocePrenotazioni.widthProperty().subtract(MARGINE_VOCI));
        collegaCompressione();
        Dialoghi.attivaInfo(radice);
        comprimi.setTooltip(new Tooltip(COMPRIMI_MENU));
        voceAule.setTooltip(new Tooltip(testoAule.getText()));
        voceDocenti.setTooltip(new Tooltip(testoDocenti.getText()));
        vocePrenotazioni.setTooltip(new Tooltip(testoPrenotazioni.getText()));

        auleController.alCambiamento(this::aggiornaContatori);
        docentiController.alCambiamento(this::aggiornaContatori);
        prenotazioniController.alCambiamento(this::aggiornaContatori);

        radice.sceneProperty().addListener((o, prima, scena) -> {
            if (scena != null) {
                scena.windowProperty().addListener((o2, primaFinestra, finestra) -> registra());
                registra();
            }
        });
        attiva(aule, voceAule, testoAule);
    }

    /**
     * @brief Collega la finestra alla logica applicativa e mostra i dati caricati.
     *
     * Va chiamato una sola volta, dopo il caricamento dell'archivio (UC14).
     *
     * @pre I tre gestori non sono `null`.
     * @post I controller delle tre sezioni sono collegati ai rispettivi
     *       gestori ed è mostrata la sezione Aule con i dati dell'archivio.
     *
     * @param[in] gestoreAule Gestore della sezione Aule.
     * @param[in] gestoreDocenti Gestore della sezione Docenti.
     * @param[in] gestorePrenotazioni Gestore della sezione Prenotazioni.
     * @see AuleController#collega(GestoreAule)
     * @see DocentiController#collega(GestoreDocenti)
     * @see PrenotazioniController#collega(GestorePrenotazioni, GestoreAule, GestoreDocenti)
     */
    public void avvia(GestoreAule gestoreAule, GestoreDocenti gestoreDocenti,
            GestorePrenotazioni gestorePrenotazioni) {
        this.gestoreAule = gestoreAule;
        this.gestoreDocenti = gestoreDocenti;
        this.gestorePrenotazioni = gestorePrenotazioni;
        auleController.collega(gestoreAule, gestorePrenotazioni);
        docentiController.collega(gestoreDocenti, gestorePrenotazioni);
        prenotazioniController.collega(gestorePrenotazioni, gestoreAule, gestoreDocenti);
        mostraAule();
        avviaControlloScadenze();
    }

    /**
     * @brief Esegue subito il controllo delle indisponibilità scadute e lo ripete periodicamente (FI1.27).
     */
    private void avviaControlloScadenze() {
        controllaScadenzeIndisponibilita();
        if (controlloScadenze != null) {
            controlloScadenze.stop();
        }
        controlloScadenze = new Timeline(
                new KeyFrame(INTERVALLO_SCADENZE, e -> controllaScadenzeIndisponibilita()));
        controlloScadenze.setCycleCount(Animation.INDEFINITE);
        controlloScadenze.play();
    }

    /**
     * @brief Se esistono aule con indisponibilità scaduta, le ripristina in sottofondo e notifica i docenti (FI1.27, FI6.20).
     */
    private void controllaScadenzeIndisponibilita() {
        if (gestoreAule == null || scadenzeInCorso || !gestoreAule.hasIndisponibilitaScadute()) {
            return;
        }
        scadenzeInCorso = true;
        Task<Map<Aula, EsitoInvio>> compito = new Task<Map<Aula, EsitoInvio>>() {
            @Override
            protected Map<Aula, EsitoInvio> call() throws Exception {
                return gestoreAule.verificaScadenzeIndisponibilita();
            }
        };
        compito.setOnSucceeded(e -> {
            scadenzeInCorso = false;
            Map<Aula, EsitoInvio> ripristinate = compito.getValue();
            if (ripristinate == null || ripristinate.isEmpty()) {
                return;
            }
            auleController.aggiornaElenco();
            prenotazioniController.aggiornaElenco();
            aggiornaContatori();
            for (Map.Entry<Aula, EsitoInvio> voce : ripristinate.entrySet()) {
                Aula aula = voce.getKey();
                Dialoghi.avviso(TITOLO_AULA_DISPONIBILE,
                        String.format(TESTO_AULA_DISPONIBILE, aula.getCodice(), aula.getNome()));
                final EsitoInvio esito = voce.getValue();
                Platform.runLater(() -> Dialoghi.esitoInvio(esito));
            }
        });
        compito.setOnFailed(e -> scadenzeInCorso = false);
        Thread thread = new Thread(compito, "isitfree-scadenze-indisponibilita");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * @brief Mostra l'errore di avvio e lascia la finestra senza operazioni disponibili.
     *
     * Va chiamato al posto di avvia() quando la configurazione non è
     * leggibile o il database non è raggiungibile (FI5.5, FI5.7). L'errore è
     * mostrato in evidenza al posto delle sezioni, le voci del menu sono
     * disattivate, la barra superiore non nomina alcuna sezione e lo stato del
     * database in fondo al menu diventa rosso.
     *
     * @pre `messaggio != null`
     * @post Nessuna sezione consente operazioni sull'archivio.
     *
     * @param[in] messaggio Spiegazione dell'errore da mostrare all'Operatore.
     * @see Dialoghi#errore(String)
     */
    public void mostraErroreAvvio(String messaggio) {
        gestoreAule = null;
        gestoreDocenti = null;
        gestorePrenotazioni = null;
        messaggioErroreAvvio.setText(messaggio);
        aule.setVisible(false);
        docenti.setVisible(false);
        prenotazioni.setVisible(false);
        erroreAvvio.setManaged(true);
        erroreAvvio.setVisible(true);
        voceAule.getStyleClass().remove(ATTIVA);
        voceAule.setDisable(true);
        voceDocenti.setDisable(true);
        vocePrenotazioni.setDisable(true);
        contatoreAule.setText("");
        contatoreDocenti.setText("");
        contatorePrenotazioni.setText("");
        titoloSezione.setText("");
        titoloDatabase.setText(DATABASE_NON_COLLEGATO);
        pallinoDatabase.getStyleClass().setAll("pallino-rosso");
    }

    /**
     * @brief Mostra la sezione Aule con l'elenco aggiornato.
     *
     * @see AuleController#aggiornaElenco()
     */
    @FXML
    public void mostraAule() {
        attiva(aule, voceAule, testoAule);
        auleController.aggiornaElenco();
        aggiornaContatori();
    }

    /**
     * @brief Mostra la sezione Docenti con l'elenco aggiornato.
     *
     * @see DocentiController#aggiornaElenco()
     */
    @FXML
    public void mostraDocenti() {
        attiva(docenti, voceDocenti, testoDocenti);
        docentiController.aggiornaElenco();
        aggiornaContatori();
    }

    /**
     * @brief Mostra la sezione Prenotazioni con l'elenco aggiornato.
     *
     * Prima ricarica gli elenchi di scelta dei filtri, perché aule e docenti
     * possono essere cambiati nelle altre sezioni.
     *
     * @see PrenotazioniController#aggiornaElenco()
     */
    @FXML
    public void mostraPrenotazioni() {
        attiva(prenotazioni, vocePrenotazioni, testoPrenotazioni);
        prenotazioniController.aggiornaScelte();
        prenotazioniController.aggiornaElenco();
        aggiornaContatori();
    }

    /**
     * @brief Comprime il menu laterale alle sole icone, oppure lo espande, con un'animazione.
     *
     * Il menu comincia a scorrere subito. In compressione i testi svaniscono
     * nei primi istanti, prima che il menu li debba troncare; in espansione
     * ricompaiono verso la fine, quando c'è di nuovo posto. Un nuovo clic
     * durante l'animazione la inverte a partire dal punto raggiunto.
     */
    @FXML
    private void onComprimiMenu() {
        menuCompresso = !menuCompresso;
        if (animazioneMenu != null) {
            animazioneMenu.stop();
        }
        animazioneMenu = menuCompresso ? animazioneCompressione() : animazioneEspansione();
        animazioneMenu.play();
        comprimi.getTooltip().setText(menuCompresso ? ESPANDI_MENU : COMPRIMI_MENU);
    }

    /**
     * @brief Lega la larghezza del menu all'avanzamento della compressione.
     */
    private void collegaCompressione() {
        DoubleBinding larghezza = compressione.multiply(LARGHEZZA_MENU_COMPRESSO - LARGHEZZA_MENU)
                .add(LARGHEZZA_MENU);
        menu.minWidthProperty().bind(larghezza);
        menu.prefWidthProperty().bind(larghezza);
        menu.maxWidthProperty().bind(larghezza);
    }

    /**
     * @brief Crea l'animazione che comprime il menu: lo scorrimento e, nello stesso momento, la dissolvenza dei testi.
     *
     * Alla fine della dissolvenza i testi escono dall'impaginazione.
     *
     * @return L'animazione, da avviare.
     */
    private Timeline animazioneCompressione() {
        Node[] testi = testiMenu();
        KeyValue[] trasparenti = new KeyValue[testi.length];
        for (int i = 0; i < testi.length; i++) {
            trasparenti[i] = new KeyValue(testi[i].opacityProperty(), 0);
        }
        return new Timeline(
                new KeyFrame(DURATA_SCOMPARSA, e -> mostraTestiMenu(false), trasparenti),
                new KeyFrame(DURATA_SCORRIMENTO, new KeyValue(compressione, 1, Interpolator.EASE_BOTH)));
    }

    /**
     * @brief Crea l'animazione che espande il menu: lo scorrimento e, verso la fine, la comparsa dei testi.
     *
     * Fino a INIZIO_COMPARSA i testi restano fuori dall'impaginazione con la
     * loro trasparenza attuale; poi rientrano e diventano opachi.
     *
     * @return L'animazione, da avviare.
     */
    private Timeline animazioneEspansione() {
        Node[] testi = testiMenu();
        KeyValue[] fermi = new KeyValue[testi.length];
        KeyValue[] opachi = new KeyValue[testi.length];
        for (int i = 0; i < testi.length; i++) {
            fermi[i] = new KeyValue(testi[i].opacityProperty(), testi[i].getOpacity());
            opachi[i] = new KeyValue(testi[i].opacityProperty(), 1);
        }
        return new Timeline(
                new KeyFrame(INIZIO_COMPARSA, e -> mostraTestiMenu(true), fermi),
                new KeyFrame(DURATA_SCORRIMENTO, new KeyValue(compressione, 0, Interpolator.EASE_BOTH)),
                new KeyFrame(INIZIO_COMPARSA.add(DURATA_COMPARSA), opachi));
    }

    /**
     * @brief Restituisce i testi del menu, che il menu compresso nasconde.
     *
     * @return Nome dell'applicazione, testi e contatori delle voci, stato del database.
     */
    private Node[] testiMenu() {
        return new Node[] {testoLogo, testoAule, testoDocenti, testoPrenotazioni, contatoreAule,
            contatoreDocenti, contatorePrenotazioni, testoDatabase};
    }

    /**
     * @brief Mostra i testi del menu, oppure li nasconde togliendoli dall'impaginazione.
     *
     * @param[in] visibili `true` per mostrarli.
     */
    private void mostraTestiMenu(boolean visibili) {
        for (Node testo : testiMenu()) {
            Dialoghi.mostra(testo, visibili);
        }
    }

    /**
     * @brief Rende visibile una sezione, evidenzia la sua voce di menu e ne scrive il nome nella barra superiore.
     *
     * @param[in] sezione Radice della sezione da mostrare.
     * @param[in] voce Voce del menu corrispondente.
     * @param[in] nome Testo della voce, cioè il nome della sezione.
     */
    private void attiva(Node sezione, Button voce, Label nome) {
        if (erroreAvvio.isVisible()) {
            return;
        }
        Node[] sezioni = {aule, docenti, prenotazioni};
        for (Node altra : sezioni) {
            altra.setVisible(altra == sezione);
        }
        Button[] voci = {voceAule, voceDocenti, vocePrenotazioni};
        for (Button altra : voci) {
            altra.getStyleClass().remove(ATTIVA);
        }
        voce.getStyleClass().add(ATTIVA);
        titoloSezione.setText(nome.getText());
    }

    /**
     * @brief Aggiorna i contatori del menu con il numero di aule, docenti e prenotazioni.
     */
    private void aggiornaContatori() {
        if (gestoreAule == null || gestoreDocenti == null || gestorePrenotazioni == null) {
            return;
        }
        contatoreAule.setText(String.valueOf(gestoreAule.cerca(new CriteriAule()).size()));
        contatoreDocenti.setText(String.valueOf(gestoreDocenti.cerca(new CriteriDocenti()).size()));
        contatorePrenotazioni.setText(String.valueOf(
                gestorePrenotazioni.elenco(new FiltroPrenotazioni()).size()));
    }

    /**
     * @brief Registra la finestra principale presso Dialoghi, quando la finestra esiste.
     */
    private void registra() {
        if (radice.getScene() != null && radice.getScene().getWindow() instanceof Stage) {
            Dialoghi.registraFinestraPrincipale((Stage) radice.getScene().getWindow(), radice);
        }
    }
}
