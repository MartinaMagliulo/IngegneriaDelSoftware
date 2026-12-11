/**
 * @file FinestraPrincipaleController.java
 * @brief Definisce la classe FinestraPrincipaleController.
 * @author Martina Magliulo
 * @date 11 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.CriteriAule;
import it.unisa.diem.isitfree.dominio.CriteriDocenti;
import it.unisa.diem.isitfree.dominio.FiltroPrenotazioni;
import it.unisa.diem.isitfree.servizi.GestoreAule;
import it.unisa.diem.isitfree.servizi.GestoreDocenti;
import it.unisa.diem.isitfree.servizi.GestorePrenotazioni;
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

/**
 * @brief Controller della finestra principale, con le sezioni Aule, Docenti e Prenotazioni (IU1.1).
 *
 * Riceve i tre gestori dalla radice di composizione
 * (it.unisa.diem.isitfree.avvio.App) e li distribuisce ai controller delle
 * sezioni. Non contiene regole: mostra la sezione scelta dall'Operatore.
 *
 * La finestra ha un menu laterale comprimibile, con il numero di elementi di
 * ogni sezione, e una barra superiore con il pulsante "Aggiungi …" della
 * sezione attiva.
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

    /** @brief Spazio orizzontale interno delle voci del menu (10 + 10 px). */
    private static final double MARGINE_VOCI = 20;

    /** @brief Testo del pulsante principale nella sezione Aule. */
    private static final String AGGIUNGI_AULA = "Aggiungi aula";

    /** @brief Testo del pulsante principale nella sezione Docenti. */
    private static final String AGGIUNGI_DOCENTE = "Aggiungi docente";

    /** @brief Testo del pulsante principale nella sezione Prenotazioni. */
    private static final String AGGIUNGI_PRENOTAZIONE = "Aggiungi prenotazione";

    /** @brief Suggerimento del pulsante che comprime il menu. */
    private static final String COMPRIMI_MENU = "Comprimi menu";

    /** @brief Suggerimento del pulsante che espande il menu. */
    private static final String ESPANDI_MENU = "Espandi menu";

    /** @brief Stato del database quando l'archivio non è stato caricato. */
    private static final String DATABASE_NON_COLLEGATO = "Database non collegato";

    /** @brief Classe di stile della voce di menu attiva. */
    private static final String ATTIVA = "attiva";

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
    /** @brief Pulsante "Aggiungi …" della sezione attiva. */
    @FXML
    private Button aggiungi;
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
    /** @brief Azione del pulsante "Aggiungi …" nella sezione attiva. */
    private Runnable azioneAggiungi;
    /** @brief `true` se il menu laterale è compresso. */
    private boolean menuCompresso;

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
        attiva(aule, voceAule, AGGIUNGI_AULA, auleController::onAggiungi);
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
        auleController.collega(gestoreAule);
        docentiController.collega(gestoreDocenti);
        prenotazioniController.collega(gestorePrenotazioni, gestoreAule, gestoreDocenti);
        mostraAule();
    }

    /**
     * @brief Mostra l'errore di avvio e lascia la finestra senza operazioni disponibili.
     *
     * Va chiamato al posto di avvia() quando la configurazione non è
     * leggibile o il database non è raggiungibile (FI5.5, FI5.7). L'errore è
     * mostrato in evidenza al posto delle sezioni, le voci del menu e il
     * pulsante "Aggiungi …" sono disattivati e lo stato del database in fondo
     * al menu diventa rosso.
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
        aggiungi.setVisible(false);
        azioneAggiungi = null;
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
        attiva(aule, voceAule, AGGIUNGI_AULA, auleController::onAggiungi);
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
        attiva(docenti, voceDocenti, AGGIUNGI_DOCENTE, docentiController::onAggiungi);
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
        attiva(prenotazioni, vocePrenotazioni, AGGIUNGI_PRENOTAZIONE,
                prenotazioniController::onAggiungi);
        prenotazioniController.aggiornaScelte();
        prenotazioniController.aggiornaElenco();
        aggiornaContatori();
    }

    /**
     * @brief Esegue il comando "Aggiungi …" della sezione attiva.
     */
    @FXML
    private void onAggiungi() {
        if (azioneAggiungi != null) {
            azioneAggiungi.run();
        }
    }

    /**
     * @brief Comprime il menu laterale alle sole icone, oppure lo espande.
     */
    @FXML
    private void onComprimiMenu() {
        menuCompresso = !menuCompresso;
        double larghezza = menuCompresso ? LARGHEZZA_MENU_COMPRESSO : LARGHEZZA_MENU;
        menu.setMinWidth(larghezza);
        menu.setPrefWidth(larghezza);
        menu.setMaxWidth(larghezza);
        boolean testiVisibili = !menuCompresso;
        Node[] testi = {testoLogo, testoAule, testoDocenti, testoPrenotazioni, contatoreAule,
            contatoreDocenti, contatorePrenotazioni, testoDatabase};
        for (Node testo : testi) {
            testo.setVisible(testiVisibili);
            testo.setManaged(testiVisibili);
        }
        if (menuCompresso) {
            menu.getStyleClass().add("compresso");
        } else {
            menu.getStyleClass().remove("compresso");
        }
        comprimi.getTooltip().setText(menuCompresso ? ESPANDI_MENU : COMPRIMI_MENU);
    }

    /**
     * @brief Rende visibile una sezione ed evidenzia la sua voce di menu.
     *
     * @param[in] sezione Radice della sezione da mostrare.
     * @param[in] voce Voce del menu corrispondente.
     * @param[in] testoAggiungi Testo del pulsante "Aggiungi …".
     * @param[in] azione Azione del pulsante "Aggiungi …".
     */
    private void attiva(Node sezione, Button voce, String testoAggiungi, Runnable azione) {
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
        aggiungi.setText(testoAggiungi);
        azioneAggiungi = azione;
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
