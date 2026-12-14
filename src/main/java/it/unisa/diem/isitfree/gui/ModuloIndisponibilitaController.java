/**
 * @file ModuloIndisponibilitaController.java
 * @brief Definisce la classe ModuloIndisponibilitaController.
 * @author Federica Salerno
 * @date 14 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.PeriodoIndisponibilita;
import it.unisa.diem.isitfree.notifiche.EsitoInvio;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import it.unisa.diem.isitfree.servizi.GestoreAule;
import it.unisa.diem.isitfree.servizi.OperazioneNonConsentitaException;
import it.unisa.diem.isitfree.util.Formati;
import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * @brief Controller del modulo di gestione dell'indisponibilità temporanea di un'aula (UC19, IU2.10).
 *
 * Consente all'Operatore di:
 * - rendere un'aula temporaneamente non disponibile tra una data di inizio e
 *   una data di fine (estremi inclusi), inviando automaticamente l'e-mail di
 *   avviso con timeout ai docenti coinvolti (FI1.26, FI6.19);
 * - modificare (es. prolungare) il periodo di indisponibilità già attivo,
 *   inviando automaticamente una nuova e-mail con lo stesso formato (FI1.29, FI6.19);
 * - rendere nuovamente disponibile l'aula prima della scadenza, inviando
 *   automaticamente l'e-mail di ritorno alla disponibilità (FI1.28, FI6.20).
 *
 * Le operazioni che inviano e-mail sono eseguite in sottofondo con
 * Dialoghi#inSottofondo.
 *
 * @see GestoreAule#impostaIndisponibilita(Aula, LocalDate, LocalDate)
 * @see GestoreAule#rendiDisponibile(Aula)
 * @see AuleController
 */
public class ModuloIndisponibilitaController {

    /** @brief Titolo quando l'aula è attualmente disponibile. */
    private static final String TITOLO_NUOVA = "Rendi aula non disponibile";

    /** @brief Titolo quando l'aula ha già un periodo di indisponibilità attivo. */
    private static final String TITOLO_MODIFICA = "Gestisci indisponibilità aula";

    /** @brief Pulsante di conferma per impostare una nuova indisponibilità. */
    private static final String PULSANTE_IMPOSTA = "Imposta indisponibilità";

    /** @brief Pulsante di conferma per aggiornare il periodo esistente. */
    private static final String PULSANTE_AGGIORNA = "Aggiorna periodo";

    /** @brief Titolo del riquadro d'errore. */
    private static final String TITOLO_ERRORE = "Impossibile aggiornare la disponibilità";

    /** @brief Testo del banner di stato attivo. */
    private static final String TESTO_ATTIVO =
            "Aula non disponibile tra %s e %s. Puoi modificare le date del periodo oppure renderla disponibile subito.";

    /** @brief Nota informativa sul timeout e sull'invio automatico delle e-mail. */
    private static final String NOTA_INFO =
            "Le prenotazioni associate non saranno cancellate, ma messe temporaneamente in timeout. "
            + "I docenti con prenotazioni future nell'aula riceveranno automaticamente un'e-mail di avviso, "
            + "e una seconda e-mail quando l'aula tornerà disponibile (alla scadenza o in anticipo).";

    /** @brief Motivo di una data in formato non valido. */
    private static final String MOTIVO_DATA = "inserire una data nel formato gg/mm/aaaa";

    /** @brief Motivo di un campo obbligatorio vuoto. */
    private static final String MOTIVO_OBBLIGATORIO = "campo obbligatorio";

    /** @brief Titolo dell'avviso dopo l'impostazione o l'aggiornamento dell'indisponibilità. */
    private static final String TITOLO_IMPOSTATA = "Aula resa non disponibile";

    /** @brief Testo dell'avviso dopo l'impostazione o l'aggiornamento dell'indisponibilità. */
    private static final String TESTO_IMPOSTATA = "%s · Aula non disponibile tra %s e %s.";

    /** @brief Titolo dell'avviso dopo il ripristino anticipato. */
    private static final String TITOLO_DISPONIBILE = "Aula nuovamente disponibile";

    /** @brief Testo dell'avviso dopo il ripristino anticipato. */
    private static final String TESTO_DISPONIBILE = "%s · %s è tornata disponibile.";

    /** @brief Etichette visibili dei campi per i messaggi di errore. */
    private static final Map<String, String> ETICHETTE = creaEtichette();

    private GestoreAule gestore;
    private Aula aulaCorrente;
    private Stage finestra;
    private boolean modificata;

    @FXML
    private VBox scheda;
    @FXML
    private Label titolo;
    @FXML
    private Label codiceIntestazione;
    @FXML
    private Label nomeIntestazione;
    @FXML
    private HBox banner;
    @FXML
    private Label titoloBanner;
    @FXML
    private Label testoBanner;
    @FXML
    private HBox statoAttivo;
    @FXML
    private Label testoStatoAttivo;
    @FXML
    private DatePicker dataInizio;
    @FXML
    private Label erroreDataInizio;
    @FXML
    private DatePicker dataFine;
    @FXML
    private Label erroreDataFine;
    @FXML
    private Label notaInformativa;
    @FXML
    private Button rendiDisponibile;
    @FXML
    private Button conferma;

    /**
     * @brief Imposta il formato italiano delle date sui selettori.
     */
    @FXML
    private void initialize() {
        Dialoghi.impostaData(dataInizio);
        Dialoghi.impostaData(dataFine);
        notaInformativa.setText(NOTA_INFO);
    }

    /**
     * @brief Collega il controller al gestore delle aule.
     *
     * @pre `gestore != null`
     * @param[in] gestore Gestore della sezione Aule.
     */
    public void collega(GestoreAule gestore) {
        this.gestore = gestore;
    }

    /**
     * @brief Apre il modulo modale per gestire l'indisponibilità dell'aula indicata (UC19).
     *
     * @pre `aula != null`
     * @param[in] aula Aula da rendere non disponibile o di cui gestire il periodo.
     */
    public void apriPer(Aula aula) {
        this.aulaCorrente = aula;
        this.modificata = false;
        Dialoghi.confermaSempre(conferma);
        mostraErrori(Collections.<String, String>emptyMap());
        codiceIntestazione.setText(aula.getCodice());
        nomeIntestazione.setText(aula.getNome());
        Optional<PeriodoIndisponibilita> esistente = aula.getIndisponibilita();
        if (esistente.isPresent()) {
            PeriodoIndisponibilita p = esistente.get();
            titolo.setText(TITOLO_MODIFICA);
            testoStatoAttivo.setText(String.format(TESTO_ATTIVO,
                    Formati.data(p.getDataInizio()), Formati.data(p.getDataFine())));
            Dialoghi.mostra(statoAttivo, true);
            Dialoghi.mostra(rendiDisponibile, true);
            impostaValore(dataInizio, p.getDataInizio());
            impostaValore(dataFine, p.getDataFine());
            conferma.setText(PULSANTE_AGGIORNA);
            Dialoghi.confermaSoloConModifiche(conferma,
                    dataInizio.getEditor().textProperty(), dataFine.getEditor().textProperty());
        } else {
            titolo.setText(TITOLO_NUOVA);
            Dialoghi.mostra(statoAttivo, false);
            Dialoghi.mostra(rendiDisponibile, false);
            impostaValore(dataInizio, LocalDate.now());
            impostaValore(dataFine, null);
            conferma.setText(PULSANTE_IMPOSTA);
        }
        finestra = Dialoghi.creaModale(scheda, this::onAnnulla);
        finestra.setOnShown(e -> (esistente.isPresent() ? dataFine : dataFine).requestFocus());
        finestra.showAndWait();
        finestra = null;
    }

    /**
     * @brief Dice se nell'ultima apertura la disponibilità dell'aula è stata modificata.
     *
     * @return `true` se l'indisponibilità è stata impostata, modificata o rimossa.
     */
    boolean haModificato() {
        return modificata;
    }

    /**
     * @brief Salva o aggiorna il periodo di indisponibilità e invia automaticamente le e-mail.
     */
    @FXML
    public void onConferma() {
        if (gestore == null || aulaCorrente == null) {
            return;
        }
        Map<String, String> errori = new LinkedHashMap<>();
        final LocalDate inizio = leggiData(dataInizio, PeriodoIndisponibilita.CAMPO_DATA_INIZIO, errori);
        final LocalDate fine = leggiData(dataFine, PeriodoIndisponibilita.CAMPO_DATA_FINE, errori);
        if (!errori.isEmpty()) {
            mostraErrori(errori);
            return;
        }
        final Aula aula = aulaCorrente;
        Dialoghi.inSottofondo(() -> gestore.impostaIndisponibilita(aula, inizio, fine),
            esito -> dopoImpostazione(aula, inizio, fine, esito),
            causa -> {
                if (causa instanceof DatiNonValidiException) {
                    mostraErrori(((DatiNonValidiException) causa).getErrori());
                } else if (causa instanceof PersistenzaException) {
                    mostraErroreSalvataggio(causa.getMessage());
                } else {
                    Dialoghi.erroreImprevisto(causa);
                }
            });
    }

    /**
     * @brief Ripristina anticipatamente la disponibilità dell'aula e invia automaticamente le e-mail.
     */
    @FXML
    public void onRendiDisponibile() {
        if (gestore == null || aulaCorrente == null) {
            return;
        }
        final Aula aula = aulaCorrente;
        Dialoghi.inSottofondo(() -> gestore.rendiDisponibile(aula),
            esito -> dopoRipristino(aula, esito),
            causa -> {
                if (causa instanceof OperazioneNonConsentitaException
                        || causa instanceof PersistenzaException) {
                    mostraErroreSalvataggio(causa.getMessage());
                } else {
                    Dialoghi.erroreImprevisto(causa);
                }
            });
    }

    /**
     * @brief Chiude il modulo senza salvare modifiche.
     */
    @FXML
    public void onAnnulla() {
        chiudi(false);
    }

    // ------------------------------------------------------------ parti private

    private void dopoImpostazione(Aula aula, LocalDate inizio, LocalDate fine, EsitoInvio esito) {
        chiudi(true);
        Dialoghi.avviso(TITOLO_IMPOSTATA, String.format(TESTO_IMPOSTATA,
                aula.getCodice(), Formati.data(inizio), Formati.data(fine)));
        Platform.runLater(() -> Dialoghi.esitoInvio(esito));
    }

    private void dopoRipristino(Aula aula, EsitoInvio esito) {
        chiudi(true);
        Dialoghi.avviso(TITOLO_DISPONIBILE,
                String.format(TESTO_DISPONIBILE, aula.getCodice(), aula.getNome()));
        Platform.runLater(() -> Dialoghi.esitoInvio(esito));
    }

    private void chiudi(boolean salvato) {
        modificata = salvato;
        if (finestra != null) {
            finestra.close();
        }
    }

    private static void impostaValore(DatePicker selettore, LocalDate data) {
        selettore.setValue(data);
        selettore.getEditor().setText(data == null ? "" : Formati.data(data));
    }

    private static LocalDate leggiData(DatePicker selettore, String campo,
            Map<String, String> errori) {
        if (Dialoghi.dataNonValida(selettore)) {
            errori.put(campo, MOTIVO_DATA);
            return null;
        }
        LocalDate data = Dialoghi.leggiData(selettore);
        if (data == null) {
            errori.put(campo, MOTIVO_OBBLIGATORIO);
        }
        return data;
    }

    private void mostraErrori(Map<String, String> errori) {
        Dialoghi.segnaCampo(dataInizio, erroreDataInizio, null,
                errori.get(PeriodoIndisponibilita.CAMPO_DATA_INIZIO));
        Dialoghi.segnaCampo(dataFine, erroreDataFine, null,
                errori.get(PeriodoIndisponibilita.CAMPO_DATA_FINE));
        if (errori.isEmpty()) {
            Dialoghi.mostra(banner, false);
        } else {
            titoloBanner.setText(TITOLO_ERRORE);
            testoBanner.setText(Dialoghi.testoErrori(errori, ETICHETTE));
            Dialoghi.mostra(banner, true);
            primoCampoErrato(errori).requestFocus();
        }
        ridimensiona();
    }

    private void mostraErroreSalvataggio(String messaggio) {
        mostraErrori(Collections.<String, String>emptyMap());
        titoloBanner.setText(TITOLO_ERRORE);
        testoBanner.setText(messaggio);
        Dialoghi.mostra(banner, true);
        ridimensiona();
    }

    private Region primoCampoErrato(Map<String, String> errori) {
        if (errori.containsKey(PeriodoIndisponibilita.CAMPO_DATA_INIZIO)) {
            return dataInizio;
        }
        return dataFine;
    }

    private void ridimensiona() {
        if (finestra != null) {
            finestra.sizeToScene();
        }
    }

    private static Map<String, String> creaEtichette() {
        Map<String, String> etichette = new LinkedHashMap<>();
        etichette.put(PeriodoIndisponibilita.CAMPO_DATA_INIZIO, "Data di inizio");
        etichette.put(PeriodoIndisponibilita.CAMPO_DATA_FINE, "Data di fine");
        return Collections.unmodifiableMap(etichette);
    }
}
