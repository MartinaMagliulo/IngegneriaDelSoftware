/**
 * @file CalendarioController.java
 * @brief Definisce la classe CalendarioController.
 * @author Martina Magliulo
 * @date 11 dicembre 2026
 * @version 1.2
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.FiltroPrenotazioni;
import it.unisa.diem.isitfree.dominio.Intervallo;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.dominio.Settimana;
import it.unisa.diem.isitfree.dominio.TipoAttivita;
import it.unisa.diem.isitfree.servizi.GestorePrenotazioni;
import it.unisa.diem.isitfree.util.Formati;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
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

    /** @brief Spostamento verticale dell'etichetta di un'ora rispetto alla sua riga. */
    private static final double SPOSTAMENTO_ETICHETTA = 8;

    /** @brief Prima ora mostrata, se nessuna prenotazione inizia prima. */
    private static final int PRIMA_ORA = 8;

    /** @brief Ultima ora mostrata, se nessuna prenotazione finisce dopo. */
    private static final int ULTIMA_ORA = 20;

    /** @brief Minuti in un'ora. */
    private static final double MINUTI_ORA = 60;

    /** @brief Altezza sotto la quale un blocco mostra solo aula e orario. */
    private static final double ALTEZZA_BLOCCO_COMPLETO = 50;

    /** @brief Giorni della settimana. */
    private static final int GIORNI = 7;

    /** @brief Separatore tra le parti del testo. */
    private static final String PUNTO = " · ";

    /** @brief Separatore tra le due date del titolo della settimana. */
    private static final String TRATTINO = " – ";

    /** @brief Spiegazione del calendario vuoto. */
    private static final String TESTO_VUOTO = "Usa le frecce per spostarti tra le settimane.";

    /** @brief Spiegazione del calendario vuoto quando ci sono filtri. */
    private static final String TESTO_VUOTO_FILTRI =
            "Nessuna prenotazione della settimana soddisfa i filtri inseriti.";

    /** @brief Testo del numero di prenotazioni della settimana, al singolare. */
    private static final String UNA_NELLA_SETTIMANA = "1 prenotazione nella settimana";

    /** @brief Fine del testo del numero di prenotazioni della settimana, al plurale. */
    private static final String NELLA_SETTIMANA = " prenotazioni nella settimana";

    private GestorePrenotazioni gestore;
    private Settimana settimana;
    private FiltroPrenotazioni filtro;

    /** @brief Prenotazioni della settimana mostrata. */
    private List<Prenotazione> mostrate = new ArrayList<>();
    /** @brief Prenotazione selezionata, o `null`. */
    private Prenotazione selezionata;
    /** @brief Azione da eseguire quando cambia la selezione. */
    private Runnable alCambioSelezione;
    /** @brief Azione da eseguire con un doppio clic su una prenotazione. */
    private Runnable alDoppioClic;
    /** @brief `true` se un ridisegno è già stato rimandato a dopo l'impaginazione. */
    private boolean ridisegnoInAttesa;

    /** @brief Radice della vista. */
    @FXML
    private VBox radice;
    /** @brief Titolo con le date della settimana. */
    @FXML
    private Label titoloSettimana;
    /** @brief Legenda dei colori dei tipi di attività. */
    @FXML
    private HBox legenda;
    /** @brief Numero di prenotazioni della settimana. */
    @FXML
    private Label numeroSettimana;
    /** @brief Intestazione con i giorni della settimana. */
    @FXML
    private HBox intestazioneGiorni;
    /** @brief Scorrimento verticale della griglia. */
    @FXML
    private ScrollPane scorrimento;
    /** @brief Griglia delle ore e dei giorni, con i blocchi delle prenotazioni. */
    @FXML
    private Pane griglia;
    /** @brief Riquadro del calendario vuoto. */
    @FXML
    private VBox vuoto;
    /** @brief Spiegazione del calendario vuoto. */
    @FXML
    private Label testoVuoto;

    /**
     * @brief Prepara la legenda e ridisegna la griglia quando cambia la larghezza.
     *
     * Conta solo la larghezza della parte visibile: l'altezza della griglia
     * dipende dalle ore mostrate, non dalla finestra.
     *
     * È chiamato da JavaFX dopo il caricamento del file FXML.
     *
     * @see #richiediRidisegno()
     */
    @FXML
    private void initialize() {
        for (TipoAttivita tipo : TipoAttivita.values()) {
            Region quadrato = new Region();
            quadrato.getStyleClass().addAll("quadrato-legenda", "tipo-" + tipo.name());
            HBox voce = new HBox(quadrato, new Label(tipo.getEtichetta()));
            voce.getStyleClass().add("voce-legenda");
            legenda.getChildren().add(voce);
        }
        scorrimento.viewportBoundsProperty().addListener((o, prima, ora) -> {
            if (prima == null || prima.getWidth() != ora.getWidth()) {
                richiediRidisegno();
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
     * già visualizzata.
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
     * @see Settimana#precedente()
     */
    @FXML
    public void onSettimanaPrecedente() {
        if (settimana == null) {
            return;
        }
        settimana = settimana.precedente();
        aggiorna();
    }

    /**
     * @brief Mostra la settimana successiva a quella visualizzata (FI4.13, IU1.9).
     *
     * @see Settimana#successiva()
     */
    @FXML
    public void onSettimanaSuccessiva() {
        if (settimana == null) {
            return;
        }
        settimana = settimana.successiva();
        aggiorna();
    }

    /**
     * @brief Seleziona una prenotazione disegnata nel calendario (FI4.14).
     *
     * La prenotazione selezionata diventa quella su cui agiscono i comandi
     * di consultazione, modifica e cancellazione della sezione Prenotazioni.
     *
     * @pre `prenotazione != null` ed è una di quelle mostrate nella settimana.
     *
     * @param[in] prenotazione Prenotazione su cui l'Operatore ha fatto clic.
     * @see PrenotazioniController#onModifica()
     * @see PrenotazioniController#onElimina()
     */
    public void onSeleziona(Prenotazione prenotazione) {
        selezionata = prenotazione;
        ridisegna();
        if (alCambioSelezione != null) {
            alCambioSelezione.run();
        }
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
     * @param[in] azione Azione da eseguire.
     */
    void alDoppioClic(Runnable azione) {
        this.alDoppioClic = azione;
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
     * @brief Torna alla settimana corrente.
     */
    @FXML
    private void onSettimanaCorrente() {
        if (filtro == null) {
            return;
        }
        settimana = new Settimana(LocalDate.now());
        aggiorna();
    }

    // ------------------------------------------------------------ parti private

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
     * Se la prenotazione selezionata non è più tra quelle mostrate, la
     * selezione si svuota.
     */
    private void aggiorna() {
        if (gestore == null || filtro == null) {
            return;
        }
        mostrate = new ArrayList<>(gestore.elencoSettimana(settimana, filtro));
        List<LocalDate> giorni = settimana.getGiorni();
        titoloSettimana.setText(Formati.data(giorni.get(0)) + TRATTINO + Formati.data(giorni.get(giorni.size() - 1)));
        numeroSettimana.setText(mostrate.size() == 1 ? UNA_NELLA_SETTIMANA : mostrate.size() + NELLA_SETTIMANA);
        boolean conFiltri = filtro.getAula() != null || filtro.getDocente() != null
                || (filtro.getDenominazione() != null && !filtro.getDenominazione().trim().isEmpty());
        testoVuoto.setText(conFiltri ? TESTO_VUOTO_FILTRI : TESTO_VUOTO);
        vuoto.setVisible(mostrate.isEmpty());
        if (selezionata != null && !mostrate.contains(selezionata)) {
            selezionata = null;
            if (alCambioSelezione != null) {
                alCambioSelezione.run();
            }
        }
        ridisegna();
    }

    /**
     * @brief Disegna intestazione dei giorni, griglia delle ore e blocchi delle prenotazioni.
     */
    private void ridisegna() {
        if (settimana == null) {
            return;
        }
        Bounds vista = scorrimento.getViewportBounds();
        double larghezza = vista.getWidth();
        if (larghezza <= LARGHEZZA_ORE) {
            return;
        }
        double colonna = (larghezza - LARGHEZZA_ORE) / GIORNI;
        List<LocalDate> giorni = settimana.getGiorni();
        LocalDate oggi = LocalDate.now();
        disegnaIntestazione(giorni, oggi, colonna, scorrimento.getWidth() - larghezza);

        int primaOra = PRIMA_ORA;
        int ultimaOra = ULTIMA_ORA;
        for (Prenotazione p : mostrate) {
            primaOra = Math.min(primaOra, p.getIntervallo().getOraInizio().getHour());
            LocalTime fine = p.getIntervallo().getOraFine();
            ultimaOra = Math.max(ultimaOra, fine.getMinute() > 0 ? fine.getHour() + 1 : fine.getHour());
        }
        double altezza = MARGINE_ALTO + (ultimaOra - primaOra) * ALTEZZA_ORA + MARGINE_BASSO;
        griglia.getChildren().clear();
        griglia.setPrefSize(larghezza, altezza);
        griglia.setMinHeight(altezza);

        int indiceOggi = giorni.indexOf(oggi);
        if (indiceOggi >= 0) {
            Rectangle sfondo = new Rectangle(LARGHEZZA_ORE + indiceOggi * colonna, 0, colonna, altezza);
            sfondo.getStyleClass().add("colonna-oggi");
            griglia.getChildren().add(sfondo);
        }
        for (int ora = primaOra; ora <= ultimaOra; ora++) {
            double y = MARGINE_ALTO + (ora - primaOra) * ALTEZZA_ORA;
            Line riga = new Line(LARGHEZZA_ORE, y, larghezza, y);
            riga.getStyleClass().add("linea-ora");
            Label etichetta = new Label(Formati.ora(LocalTime.of(ora % 24, 0)));
            etichetta.getStyleClass().add("etichetta-ora");
            etichetta.relocate(10, y - SPOSTAMENTO_ETICHETTA);
            griglia.getChildren().addAll(riga, etichetta);
        }
        for (int g = 0; g <= GIORNI; g++) {
            double x = LARGHEZZA_ORE + g * colonna;
            Line linea = new Line(x, 0, x, altezza);
            linea.getStyleClass().add("linea-giorno");
            griglia.getChildren().add(linea);
        }
        for (int g = 0; g < GIORNI; g++) {
            disegnaGiorno(prenotazioniDel(giorni.get(g)), LARGHEZZA_ORE + g * colonna, colonna, primaOra);
        }
    }

    /**
     * @brief Disegna l'intestazione con nome e data di ogni giorno, allineata alle colonne.
     *
     * @param[in] giorni Giorni della settimana.
     * @param[in] oggi Data di oggi, evidenziata.
     * @param[in] colonna Larghezza della colonna di un giorno.
     * @param[in] barra Larghezza della barra di scorrimento verticale, da lasciare libera.
     */
    private void disegnaIntestazione(List<LocalDate> giorni, LocalDate oggi, double colonna, double barra) {
        intestazioneGiorni.getChildren().clear();
        Region angolo = new Region();
        angolo.setMinWidth(LARGHEZZA_ORE);
        angolo.setPrefWidth(LARGHEZZA_ORE);
        intestazioneGiorni.getChildren().add(angolo);
        for (LocalDate giorno : giorni) {
            Label nome = new Label(Dialoghi.giornoBreve(giorno).toUpperCase());
            nome.getStyleClass().add("giorno-nome");
            Label data = new Label(Formati.data(giorno));
            data.getStyleClass().add("giorno-data");
            VBox intestazione = new VBox(nome, data);
            intestazione.getStyleClass().add("giorno-intestazione");
            if (giorno.equals(oggi)) {
                intestazione.getStyleClass().add("oggi");
            }
            // nessuna larghezza minima: l'intestazione segue la griglia senza imporre la propria
            // larghezza alla sezione, altrimenti ogni ridisegno potrebbe allargare la finestra
            intestazione.setMinWidth(0);
            intestazione.setPrefWidth(colonna);
            intestazione.setMaxWidth(colonna);
            intestazioneGiorni.getChildren().add(intestazione);
        }
        intestazioneGiorni.setPadding(new Insets(0, Math.max(0, barra), 0, 0));
    }

    /**
     * @brief Restituisce le prenotazioni mostrate che si svolgono in un giorno.
     *
     * @param[in] giorno Giorno richiesto.
     * @return Le prenotazioni del giorno, nell'ordine ricevuto dal gestore.
     */
    private List<Prenotazione> prenotazioniDel(LocalDate giorno) {
        List<Prenotazione> delGiorno = new ArrayList<>();
        for (Prenotazione p : mostrate) {
            if (p.getIntervallo().getData().equals(giorno)) {
                delGiorno.add(p);
            }
        }
        return delGiorno;
    }

    /**
     * @brief Disegna i blocchi delle prenotazioni di un giorno.
     *
     * Le prenotazioni che si sovrappongono nel tempo (per esempio in aule
     * diverse) sono affiancate in corsie della stessa larghezza.
     *
     * @param[in] prenotazioni Prenotazioni del giorno, per ora di inizio.
     * @param[in] x Bordo sinistro della colonna del giorno.
     * @param[in] colonna Larghezza della colonna.
     * @param[in] primaOra Prima ora disegnata nella griglia.
     */
    private void disegnaGiorno(List<Prenotazione> prenotazioni, double x, double colonna, int primaOra) {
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
            double larghezzaCorsia = (colonna - 2 * SPAZIO_BLOCCO) / fineCorsie.size();
            for (int k = 0; k < gruppo.size(); k++) {
                disegnaBlocco(gruppo.get(k), x + SPAZIO_BLOCCO + corsie.get(k) * larghezzaCorsia,
                        larghezzaCorsia - (fineCorsie.size() > 1 ? 2 : 0), primaOra);
            }
            inizioGruppo = i;
        }
    }

    /**
     * @brief Disegna il blocco di una prenotazione: orario, aula e denominazione.
     *
     * @param[in] p Prenotazione da disegnare.
     * @param[in] x Bordo sinistro del blocco.
     * @param[in] larghezza Larghezza del blocco.
     * @param[in] primaOra Prima ora disegnata nella griglia.
     */
    private void disegnaBlocco(final Prenotazione p, double x, double larghezza, int primaOra) {
        Intervallo intervallo = p.getIntervallo();
        double inizio = (intervallo.getOraInizio().toSecondOfDay() / MINUTI_ORA / MINUTI_ORA) - primaOra;
        double fine = (intervallo.getOraFine().toSecondOfDay() / MINUTI_ORA / MINUTI_ORA) - primaOra;
        double y = MARGINE_ALTO + inizio * ALTEZZA_ORA + 1;
        double altezza = Math.max(18, (fine - inizio) * ALTEZZA_ORA - 2);

        Label aula = new Label(p.getAula().getCodice());
        aula.getStyleClass().add("testo-blocco-aula");
        Label orario = new Label(Dialoghi.orario(intervallo));
        orario.getStyleClass().add("testo-blocco-ora");
        VBox blocco = new VBox(aula);
        if (altezza >= ALTEZZA_BLOCCO_COMPLETO) {
            Label denominazione = new Label(p.getDenominazione());
            denominazione.getStyleClass().add("testo-blocco");
            blocco.getChildren().addAll(denominazione, orario);
        } else {
            blocco.getChildren().add(orario);
        }
        blocco.getStyleClass().addAll("blocco-prenotazione", "tipo-" + p.getTipo().name());
        if (gestore != null && !gestore.modificabile(p)) {
            blocco.getStyleClass().add("passata");
        }
        if (p.equals(selezionata)) {
            blocco.getStyleClass().add("selezionato");
        }
        blocco.setMinSize(larghezza, altezza);
        blocco.setPrefSize(larghezza, altezza);
        blocco.setMaxSize(larghezza, altezza);
        blocco.relocate(x, y);
        Rectangle ritaglio = new Rectangle(larghezza, altezza);
        ritaglio.setArcWidth(12);
        ritaglio.setArcHeight(12);
        blocco.setClip(ritaglio);
        Tooltip.install(blocco, new Tooltip(descrizione(p)));
        blocco.setOnMouseClicked(e -> {
            if (!p.equals(selezionata)) {
                onSeleziona(p);
            }
            if (e.getClickCount() == 2 && alDoppioClic != null) {
                alDoppioClic.run();
            }
        });
        griglia.getChildren().add(blocco);
    }

    /**
     * @brief Descrive per intero una prenotazione, per il suggerimento del suo blocco.
     *
     * @param[in] p Prenotazione.
     * @return Data e orario, aula, docente, tipo e denominazione, su più righe.
     */
    private static String descrizione(Prenotazione p) {
        Intervallo intervallo = p.getIntervallo();
        List<String> righe = new ArrayList<>();
        Collections.addAll(righe,
                Dialoghi.giornoBreve(intervallo.getData()) + " " + Formati.data(intervallo.getData())
                        + PUNTO + Dialoghi.orario(intervallo),
                p.getAula().getCodice() + PUNTO + p.getAula().getNome(),
                p.getDocente().getCognome() + " " + p.getDocente().getNome(),
                p.getTipo().getEtichetta() + PUNTO + p.getDenominazione());
        return String.join("\n", righe);
    }
}
