/**
 * @file AvvisoStrumentazioneController.java
 * @brief Definisce la classe AvvisoStrumentazioneController.
 * @author Martina Magliulo
 * @date 13 dicembre 2026
 * @version 1.2
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.notifiche.AvvisoStrumentazione;
import it.unisa.diem.isitfree.util.Formati;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * @brief Controller della finestra che propone l'avviso di variazione della strumentazione (UC16, UC18, IU4.3).
 *
 * Mostra le dotazioni rimosse o aggiunte, i docenti coinvolti e le loro
 * prenotazioni future nell'aula, con i pulsanti "Invia avviso" e
 * "Non inviare". Non invia nulla: riporta solo la scelta dell'Operatore a chi
 * l'ha chiamato.
 *
 * @see AvvisoStrumentazione
 * @see ModuloAulaController
 * @see it.unisa.diem.isitfree.servizi.GestoreAule#inviaAvviso(AvvisoStrumentazione)
 */
public class AvvisoStrumentazioneController {

    /** @brief Inizio della descrizione per rimozione di strumentazione, prima dell'aula. */
    private static final String DESCRIZIONE_PERDITA = "Hai rimosso strumentazione dall'aula ";

    /** @brief Inizio della descrizione per aggiunta di strumentazione, prima dell'aula. */
    private static final String DESCRIZIONE_AGGIUNTA = "Hai aggiunto strumentazione all'aula ";

    /** @brief Fine della descrizione, dopo l'aula. */
    private static final String DESCRIZIONE_FINE =
            ". Questi docenti vi hanno prenotazioni non ancora iniziate.";

    /** @brief Etichetta della sezione delle dotazioni rimosse. */
    private static final String TITOLO_PERDITA = "Strumentazione rimossa";

    /** @brief Etichetta della sezione delle dotazioni aggiunte. */
    private static final String TITOLO_AGGIUNTA = "Nuova strumentazione";

    /** @brief Nota informativa per perdita di strumentazione. */
    private static final String NOTA_PERDITA =
            "Ogni docente riceverà un'e-mail con la strumentazione rimossa e le sue prenotazioni "
            + "in quest'aula. Le prenotazioni restano valide.";

    /** @brief Nota informativa per nuova strumentazione. */
    private static final String NOTA_AGGIUNTA =
            "Ogni docente riceverà un'e-mail con la nuova strumentazione disponibile e le sue "
            + "prenotazioni in quest'aula. Le prenotazioni restano valide.";

    /** @brief Inizio del titolo dell'elenco dei docenti. */
    private static final String DOCENTI_DA_AVVISARE = "Docenti da avvisare (";

    /** @brief Separatore tra codice e nome dell'aula e tra le parti di una prenotazione. */
    private static final String PUNTO = " · ";

    /** @brief Spazio tra cognome e nome. */
    private static final String SPAZIO = " ";

    /** @brief Scelta fatta nell'ultima apertura: `true` se "Invia avviso". */
    private boolean scelta;
    /** @brief Finestra modale, mentre è aperta. */
    private Stage finestra;

    /** @brief Scheda della finestra. */
    @FXML
    private VBox scheda;
    /** @brief Contenitore dell'icona nell'intestazione (ambra per perdita, verde per aggiunta). */
    @FXML
    private StackPane iconaContenitore;
    /** @brief Descrizione con l'aula modificata. */
    @FXML
    private Label descrizione;
    /** @brief Etichetta della sezione delle dotazioni rimosse o aggiunte. */
    @FXML
    private Label titoloDotazioni;
    /** @brief Etichette delle dotazioni variate. */
    @FXML
    private FlowPane dotazioni;
    /** @brief Titolo dell'elenco dei docenti, con il loro numero. */
    @FXML
    private Label titoloDocenti;
    /** @brief Scorrimento dell'elenco dei docenti. */
    @FXML
    private ScrollPane scorrimento;
    /** @brief Elenco dei docenti con le loro prenotazioni. */
    @FXML
    private VBox elencoDocenti;
    /** @brief Nota informativa nel riquadro in fondo al corpo. */
    @FXML
    private Label notaBanner;
    /** @brief Pulsante "Invia avviso". */
    @FXML
    private Button invia;

    /**
     * @brief Mostra la proposta di avviso e attende la scelta dell'Operatore (FI6.8, FI6.15).
     *
     * La finestra è modale: il metodo ritorna quando l'Operatore ha scelto.
     * Adatta testi e stile al tipo di avviso ({@link AvvisoStrumentazione.Tipo#PERDITA}
     * oppure {@link AvvisoStrumentazione.Tipo#AGGIUNTA}).
     *
     * @pre `avviso != null`
     *
     * @param[in] avviso Proposta di avviso restituita da
     *                   it.unisa.diem.isitfree.servizi.GestoreAule#modifica.
     * @return `true` se l'Operatore ha scelto "Invia avviso"; `false` se ha
     *         scelto "Non inviare" o ha chiuso la finestra (FI6.10, FI6.15).
     * @see it.unisa.diem.isitfree.servizi.GestoreAule#inviaAvviso(AvvisoStrumentazione)
     * @see AvvisoStrumentazione#getDocenti()
     */
    public boolean chiedi(AvvisoStrumentazione avviso) {
        Map<Docente, List<Prenotazione>> perDocente = new LinkedHashMap<>();
        for (Docente docente : avviso.getDocenti()) {
            perDocente.put(docente, avviso.prenotazioniDi(docente));
        }
        prepara(avviso.getAula(), avviso.getTipo(), avviso.getDotazioni(), perDocente);
        return attendiScelta();
    }

    /**
     * @brief Riempie la finestra con aula, dotazioni variate e docenti da avvisare.
     *
     * @param[in] aula Aula modificata.
     * @param[in] tipo Tipo di variazione (perdita o aggiunta).
     * @param[in] variate Dotazioni rimosse o aggiunte.
     * @param[in] perDocente Docenti da avvisare, ciascuno con le sue prenotazioni coinvolte.
     */
    private void prepara(Aula aula, AvvisoStrumentazione.Tipo tipo, Set<Dotazione> variate,
            Map<Docente, List<Prenotazione>> perDocente) {
        boolean aggiunta = tipo == AvvisoStrumentazione.Tipo.AGGIUNTA;
        iconaContenitore.getStyleClass().removeAll("attenzione", "successo");
        iconaContenitore.getStyleClass().add(aggiunta ? "successo" : "attenzione");
        descrizione.setText((aggiunta ? DESCRIZIONE_AGGIUNTA : DESCRIZIONE_PERDITA)
                + aula.getCodice() + PUNTO + aula.getNome() + DESCRIZIONE_FINE);
        titoloDotazioni.setText(aggiunta ? TITOLO_AGGIUNTA : TITOLO_PERDITA);
        notaBanner.setText(aggiunta ? NOTA_AGGIUNTA : NOTA_PERDITA);
        dotazioni.getChildren().clear();
        for (Dotazione dotazione : variate) {
            HBox chip = new HBox(Dialoghi.iconaDotazione(dotazione), new Label(dotazione.getEtichetta()));
            chip.getStyleClass().add("chip-dotazione");
            if (aggiunta) {
                chip.getStyleClass().add("aggiunta");
            }
            dotazioni.getChildren().add(chip);
        }
        titoloDocenti.setText(DOCENTI_DA_AVVISARE + perDocente.size() + ")");
        elencoDocenti.getChildren().clear();
        int indice = 0;
        for (Map.Entry<Docente, List<Prenotazione>> voce : perDocente.entrySet()) {
            VBox riga = voceDocente(voce.getKey(), voce.getValue());
            indice++;
            if (indice == perDocente.size()) {
                riga.getStyleClass().add("ultima");
            }
            elencoDocenti.getChildren().add(riga);
        }
        scorrimento.setVvalue(0);
    }

    /**
     * @brief Mostra la finestra modale e attende la scelta dell'Operatore.
     *
     * @return `true` se l'Operatore ha scelto "Invia avviso".
     */
    private boolean attendiScelta() {
        scelta = false;
        finestra = Dialoghi.creaModale(scheda, this::onNonInviare);
        finestra.setOnShown(e -> invia.requestFocus());
        finestra.showAndWait();
        finestra = null;
        return scelta;
    }

    /**
     * @brief Registra la scelta "Invia avviso" e chiude la finestra.
     */
    @FXML
    private void onInvia() {
        scelta = true;
        chiudi();
    }

    /**
     * @brief Registra la scelta "Non inviare" e chiude la finestra (FI6.10).
     */
    @FXML
    private void onNonInviare() {
        scelta = false;
        chiudi();
    }

    /**
     * @brief Chiude la finestra, se è aperta.
     */
    private void chiudi() {
        if (finestra != null) {
            finestra.close();
        }
    }

    /**
     * @brief Crea la voce di un docente: nome, e-mail e prenotazioni non ancora iniziate nell'aula.
     *
     * @param[in] docente Docente da avvisare.
     * @param[in] prenotazioni Sue prenotazioni coinvolte.
     * @return La voce dell'elenco.
     */
    private static VBox voceDocente(Docente docente, List<Prenotazione> prenotazioni) {
        Label nome = new Label(docente.getCognome() + SPAZIO + docente.getNome());
        nome.getStyleClass().add("titolo-voce");
        Label email = new Label(docente.getEmail());
        email.getStyleClass().add("testo-voce-secondario");
        HBox intestazione = new HBox(10, nome, email);
        intestazione.setAlignment(Pos.BASELINE_LEFT);
        VBox voce = new VBox(intestazione);
        voce.getStyleClass().add("voce-elenco");
        for (Prenotazione prenotazione : prenotazioni) {
            Label riga = new Label(Dialoghi.giornoBreve(prenotazione.getIntervallo().getData()) + SPAZIO
                    + Formati.data(prenotazione.getIntervallo().getData()) + PUNTO
                    + Dialoghi.orario(prenotazione.getIntervallo()) + PUNTO
                    + prenotazione.getDenominazione());
            riga.getStyleClass().add("testo-voce-secondario");
            riga.setGraphic(Dialoghi.icona(Dialoghi.ICONA_CALENDARIO, "icona-13", "tratto-grigio"));
            riga.setGraphicTextGap(8);
            voce.getChildren().add(riga);
        }
        return voce;
    }
}
