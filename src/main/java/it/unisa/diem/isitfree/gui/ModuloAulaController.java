/**
 * @file ModuloAulaController.java
 * @brief Definisce la classe ModuloAulaController.
 * @author Martina Magliulo
 * @date 13 dicembre 2026
 * @version 1.3
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.Edificio;
import it.unisa.diem.isitfree.notifiche.AvvisoStrumentazione;
import it.unisa.diem.isitfree.notifiche.EsitoInvio;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import it.unisa.diem.isitfree.servizi.EsitoModificaAula;
import it.unisa.diem.isitfree.servizi.GestoreAule;
import it.unisa.diem.isitfree.util.Formati;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

/**
 * @brief Controller del modulo di inserimento e modifica di un'aula (UC1, UC2, IU2.1).
 *
 * Guida la scrittura del codice e del nome con CampiAula (IU2.7, IU2.8),
 * fa scegliere edificio e piano da due elenchi (IU2.5, IU2.6), converte la
 * capienza con it.unisa.diem.isitfree.util.Formati, chiama GestoreAule e, se
 * riceve un errore, indica il campo errato e il motivo (IU2.2). Una modifica
 * è registrata in sottofondo, perché il gestore può inviare l'avviso della
 * nuova strumentazione (UC18); se la modifica rimuove dotazioni il modulo
 * propone poi l'avviso ai docenti tramite AvvisoStrumentazioneController
 * (UC16).
 *
 * @see GestoreAule
 * @see CampiAula
 * @see AuleController
 * @see AvvisoStrumentazioneController
 */
public class ModuloAulaController {

    /** @brief Titolo del modulo di inserimento. */
    private static final String TITOLO_NUOVA = "Nuova aula";

    /** @brief Titolo del modulo di modifica. */
    private static final String TITOLO_MODIFICA = "Modifica aula";

    /** @brief Pulsante di conferma del modulo di inserimento. */
    private static final String PULSANTE_NUOVA = "Aggiungi aula";

    /** @brief Pulsante di conferma del modulo di modifica. */
    private static final String PULSANTE_MODIFICA = "Salva modifiche";

    /** @brief Titolo del riquadro d'errore del modulo di inserimento. */
    private static final String ERRORE_NUOVA = "Impossibile aggiungere l'aula";

    /** @brief Titolo del riquadro d'errore del modulo di modifica. */
    private static final String ERRORE_MODIFICA = "Impossibile salvare le modifiche";

    /** @brief Suggerimento del codice nel modulo di inserimento (IU2.7). */
    private static final String AIUTO_CODICE_NUOVA =
            "Univoco, nella forma E1-103: il trattino si scrive da solo. Non si potrà modificare.";

    /** @brief Suggerimento del codice nel modulo di modifica (FI1.4). */
    private static final String AIUTO_CODICE_MODIFICA = "Identifica l'aula: non si può modificare.";

    /** @brief Icona dell'intestazione del modulo di inserimento (edificio con +). */
    private static final String ICONA_NUOVA = "M5 21V4a1 1 0 0 1 1-1h8M3 21h18M19 13v8M15 12h.01M19 3v6M16 6h6";

    /** @brief Icona dell'intestazione del modulo di modifica (matita). */
    private static final String ICONA_MODIFICA = "M16 3.5a2.1 2.1 0 0 1 3 3L8 17.5l-4 1 1-4zM14 20h7";

    /** @brief Titolo dell'avviso dopo un inserimento. */
    private static final String AULA_AGGIUNTA = "Aula aggiunta";

    /** @brief Fine del testo dell'avviso dopo un inserimento. */
    private static final String SALVATA = " è stata salvata nell'archivio.";

    /** @brief Titolo dell'avviso dopo una modifica. */
    private static final String MODIFICHE_SALVATE = "Modifiche salvate";

    /** @brief Fine del testo dell'avviso dopo una modifica. */
    private static final String AGGIORNATA = " è stata aggiornata.";

    /** @brief Separatore tra codice e nome. */
    private static final String PUNTO = " · ";

    /** @brief Motivo di un campo obbligatorio lasciato vuoto. */
    private static final String MOTIVO_OBBLIGATORIO = "campo obbligatorio";

    /** @brief Motivo di un piano non scelto perché manca l'edificio (IU2.6). */
    private static final String MOTIVO_PIANO_SENZA_EDIFICIO = "scegliere prima l'edificio";

    /** @brief Suggerimento del piano finché l'edificio non è scelto (IU2.6). */
    private static final String AIUTO_PIANO_SENZA_EDIFICIO = "Scegli prima l'edificio.";

    /** @brief Suggerimento del piano con l'edificio scelto: codice, piano più basso e più alto. */
    private static final String AIUTO_PIANO_EDIFICIO = "L'edificio %s ha i piani da %d a %d.";

    /** @brief Suggerimento del piano di un'aula registrata su un piano che l'edificio non ha. */
    private static final String AIUTO_PIANO_ASSENTE = "Il piano %d non è tra quelli dell'edificio: scegline uno.";

    /** @brief Suggerimento dell'edificio di un'aula registrata con un edificio non in elenco (FI1.22). */
    private static final String AIUTO_EDIFICIO_ASSENTE = "\"%s\" non è tra gli edifici registrati: scegline uno.";

    /** @brief Motivo di una capienza che non è un numero intero positivo (FI1.13). */
    private static final String MOTIVO_CAPIENZA = "inserire un numero intero maggiore di zero";

    /** @brief Piano usato solo per controllare gli altri campi quando il piano non è un numero. */
    private static final int PIANO_DI_PROVA = 0;

    /** @brief Capienza usata solo per controllare gli altri campi quando la capienza non è un numero. */
    private static final int CAPIENZA_DI_PROVA = 1;

    /** @brief Nome del campo del codice. */
    private static final String CAMPO_CODICE = "codice";
    /** @brief Nome del campo del nome. */
    private static final String CAMPO_NOME = "nome";
    /** @brief Nome del campo dell'edificio. */
    private static final String CAMPO_EDIFICIO = "edificio";
    /** @brief Nome del campo del piano. */
    private static final String CAMPO_PIANO = "piano";
    /** @brief Nome del campo della capienza. */
    private static final String CAMPO_CAPIENZA = "capienza";
    /** @brief Nome del campo della strumentazione. */
    private static final String CAMPO_DOTAZIONI = "dotazioni";

    /** @brief Etichette visibili dei campi, per nome del campo. */
    private static final Map<String, String> ETICHETTE = creaEtichette();

    /** @brief File FXML della proposta di avviso. */
    private static final String FXML_AVVISO = "AvvisoStrumentazione.fxml";

    private GestoreAule gestore;
    private AvvisoStrumentazioneController avvisoController;
    private Aula aulaInModifica;

    /** @brief Finestra modale del modulo, mentre è aperto. */
    private Stage finestra;
    /** @brief Aula registrata nell'ultima apertura, o `null` se l'Operatore ha annullato. */
    private Aula ultimaRegistrata;
    /** @brief Caselle della strumentazione. */
    private final Map<Dotazione, CheckBox> caselle = new EnumMap<>(Dotazione.class);

    /** @brief Scheda del modulo. */
    @FXML
    private VBox scheda;
    /** @brief Disegno dell'icona dell'intestazione. */
    @FXML
    private SVGPath iconaIntestazione;
    /** @brief Titolo del modulo. */
    @FXML
    private Label titolo;
    /** @brief Descrizione del modulo di inserimento. */
    @FXML
    private HBox descrizioneNuova;
    /** @brief Descrizione del modulo di modifica (codice e nome dell'aula). */
    @FXML
    private HBox descrizioneModifica;
    /** @brief Codice dell'aula nell'intestazione del modulo di modifica. */
    @FXML
    private Label codiceIntestazione;
    /** @brief Nome dell'aula nell'intestazione del modulo di modifica. */
    @FXML
    private Label nomeIntestazione;
    /** @brief Riquadro d'errore. */
    @FXML
    private HBox banner;
    /** @brief Titolo del riquadro d'errore. */
    @FXML
    private Label titoloBanner;
    /** @brief Testo del riquadro d'errore. */
    @FXML
    private Label testoBanner;
    /** @brief Asterisco del codice, nascosto in modifica. */
    @FXML
    private Label asteriscoCodice;
    /** @brief Codice della nuova aula. */
    @FXML
    private TextField codice;
    /** @brief Codice non modificabile dell'aula in modifica (IU2.4). */
    @FXML
    private HBox codiceBloccato;
    /** @brief Testo del codice non modificabile. */
    @FXML
    private Label codiceFisso;
    /** @brief Errore del codice. */
    @FXML
    private Label erroreCodice;
    /** @brief Suggerimento del codice. */
    @FXML
    private Label aiutoCodice;
    /** @brief Nome dell'aula. */
    @FXML
    private TextField nome;
    /** @brief Errore del nome. */
    @FXML
    private Label erroreNome;
    /** @brief Elenco degli edifici registrati (IU2.5). */
    @FXML
    private ComboBox<Edificio> edificio;
    /** @brief Errore dell'edificio. */
    @FXML
    private Label erroreEdificio;
    /** @brief Suggerimento dell'edificio, mostrato se l'aula in modifica ha un edificio non in elenco. */
    @FXML
    private Label aiutoEdificio;
    /** @brief Elenco dei piani dell'edificio scelto (IU2.6). */
    @FXML
    private ComboBox<Integer> piano;
    /** @brief Errore del piano. */
    @FXML
    private Label errorePiano;
    /** @brief Suggerimento del piano. */
    @FXML
    private Label aiutoPiano;
    /** @brief Riquadro della capienza con il suffisso "posti". */
    @FXML
    private HBox campoCapienza;
    /** @brief Capienza dell'aula. */
    @FXML
    private TextField capienza;
    /** @brief Errore della capienza. */
    @FXML
    private Label erroreCapienza;
    /** @brief Griglia delle caselle della strumentazione. */
    @FXML
    private GridPane grigliaDotazioni;
    /** @brief Errore della strumentazione. */
    @FXML
    private Label erroreDotazioni;
    /** @brief Pulsante di conferma. */
    @FXML
    private Button conferma;
    /** @brief Disegno dell'icona del pulsante di conferma. */
    @FXML
    private SVGPath iconaConferma;

    /**
     * @brief Crea le caselle della strumentazione, due per riga, e prepara i campi guidati.
     *
     * Il codice prende la forma E1-103 mentre l'Operatore scrive (IU2.7), il
     * nome l'iniziale maiuscola (IU2.8); l'elenco dei piani segue l'edificio
     * scelto (IU2.6). È chiamato da JavaFX dopo il caricamento del file FXML.
     *
     * @see CampiAula#guidaCodice(TextField)
     * @see CampiAula#guidaNome(TextField)
     */
    @FXML
    private void initialize() {
        Dotazione[] dotazioni = Dotazione.values();
        for (int i = 0; i < dotazioni.length; i++) {
            grigliaDotazioni.add(creaCasella(dotazioni[i]), i % 2, i / 2);
        }
        CampiAula.guidaCodice(codice);
        CampiAula.guidaNome(nome);
        Dialoghi.descriviScelte(edificio, CampiAula::descriviEdificio, null);
        Dialoghi.descriviScelte(piano, CampiAula::descriviPiano, null);
        edificio.valueProperty().addListener((o, prima, ora) -> aggiornaPiani(ora));
        aggiornaPiani(null);
    }

    /**
     * @brief Collega il controller alla logica applicativa.
     *
     * Riempie l'elenco degli edifici con quelli registrati, che l'Operatore
     * non può modificare (IU2.5), e carica la finestra della proposta di
     * avviso (UC16).
     *
     * @pre `gestore != null`
     *
     * @param[in] gestore Gestore della sezione Aule.
     * @see AuleController#collega(GestoreAule)
     */
    public void collega(GestoreAule gestore) {
        this.gestore = gestore;
        edificio.getItems().setAll(gestore.getEdifici());
        FXMLLoader caricatore = new FXMLLoader(ModuloAulaController.class.getResource(FXML_AVVISO));
        try {
            caricatore.load();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        avvisoController = caricatore.getController();
    }

    /**
     * @brief Apre il modulo vuoto per inserire una nuova aula.
     *
     * Il modulo è una finestra modale: il metodo ritorna quando l'Operatore
     * lo ha chiuso, con una conferma andata a buon fine o con un annullamento.
     *
     * @see #onConferma()
     * @see GestoreAule#inserisci
     */
    public void nuova() {
        aulaInModifica = null;
        prepara();
        titolo.setText(TITOLO_NUOVA);
        iconaIntestazione.setContent(ICONA_NUOVA);
        Dialoghi.mostra(descrizioneNuova, true);
        Dialoghi.mostra(descrizioneModifica, false);
        codice.setVisible(true);
        codiceBloccato.setVisible(false);
        Dialoghi.mostra(asteriscoCodice, true);
        aiutoCodice.setText(AIUTO_CODICE_NUOVA);
        conferma.setText(PULSANTE_NUOVA);
        iconaConferma.setContent(Dialoghi.ICONA_PIU);
        apri(codice);
    }

    /**
     * @brief Apre il modulo con i dati di un'aula esistente, per modificarla.
     *
     * Il codice è mostrato ma non è modificabile (FI1.4, IU2.4). Se l'aula
     * ha un edificio che non è tra quelli registrati, o un piano che
     * l'edificio non ha, il campo resta da scegliere e un suggerimento lo
     * spiega (FI1.22, FI1.23). "Salva modifiche" resta disattivato finché i
     * campi e la strumentazione sono quelli dell'aula. Il metodo ritorna
     * quando l'Operatore ha chiuso il modulo.
     *
     * @pre `aula != null`
     *
     * @param[in] aula Aula da modificare.
     * @see #onConferma()
     * @see GestoreAule#modifica
     */
    public void modifica(Aula aula) {
        aulaInModifica = aula;
        prepara();
        titolo.setText(TITOLO_MODIFICA);
        iconaIntestazione.setContent(ICONA_MODIFICA);
        Dialoghi.mostra(descrizioneNuova, false);
        Dialoghi.mostra(descrizioneModifica, true);
        codiceIntestazione.setText(aula.getCodice());
        nomeIntestazione.setText(aula.getNome());
        codice.setVisible(false);
        codiceBloccato.setVisible(true);
        codiceFisso.setText(aula.getCodice());
        Dialoghi.mostra(asteriscoCodice, false);
        aiutoCodice.setText(AIUTO_CODICE_MODIFICA);
        nome.setText(aula.getNome());
        mostraEdificioDi(aula);
        capienza.setText(String.valueOf(aula.getCapienza()));
        for (Map.Entry<Dotazione, CheckBox> voce : caselle.entrySet()) {
            voce.getValue().setSelected(aula.getDotazioni().contains(voce.getKey()));
        }
        conferma.setText(PULSANTE_MODIFICA);
        iconaConferma.setContent(Dialoghi.ICONA_SPUNTA);
        List<ObservableValue<?>> valori = new ArrayList<>(Arrays.asList(nome.textProperty(),
                edificio.valueProperty(), piano.valueProperty(), capienza.textProperty()));
        for (CheckBox casella : caselle.values()) {
            valori.add(casella.selectedProperty());
        }
        Dialoghi.confermaSoloConModifiche(conferma, valori.toArray(new ObservableValue<?>[0]));
        apri(nome);
    }

    /**
     * @brief Registra i dati del modulo.
     *
     * Se il piano non è scelto o la capienza non è un numero intero segnala
     * il campo (IU2.6, FI1.13). Altrimenti chiama `inserisci` o `modifica`
     * del gestore: con dati non validi (es. codice nel formato sbagliato o
     * nome già usato nell'edificio, FI1.20, FI1.21) mostra campo e motivo e
     * lascia il modulo aperto; con un errore di salvataggio mostra il
     * messaggio (FI5.8); se tutto riesce chiude il modulo.
     *
     * La modifica è eseguita in sottofondo, perché il gestore invia da sé
     * l'avviso della nuova strumentazione ai docenti con prenotazioni future
     * (UC18): al termine il modulo mostra l'esito dell'invio e, se il gestore
     * restituisce anche l'avviso di una dotazione rimossa, lo propone
     * all'Operatore e, se accetta, lo fa inviare (UC16).
     *
     * Quando piano o capienza mancano, gli altri campi sono controllati con
     * le regole di Aula, così l'Operatore vede subito tutti gli errori; il
     * gestore non è chiamato.
     *
     * @see GestoreAule#inserisci
     * @see GestoreAule#modifica
     * @see AvvisoStrumentazioneController#chiedi(AvvisoStrumentazione)
     * @see it.unisa.diem.isitfree.util.Formati#leggiIntero(String)
     */
    @FXML
    public void onConferma() {
        if (gestore == null) {
            return;
        }
        Map<String, String> conversione = new LinkedHashMap<>();
        Integer valorePiano = piano.getValue();
        if (valorePiano == null) {
            conversione.put(CAMPO_PIANO, edificio.getValue() == null ? MOTIVO_PIANO_SENZA_EDIFICIO
                    : MOTIVO_OBBLIGATORIO);
        }
        Integer valoreCapienza = leggiIntero(capienza.getText(), CAMPO_CAPIENZA, MOTIVO_CAPIENZA,
                conversione);
        Set<Dotazione> dotazioni = dotazioniSpuntate();
        if (!conversione.isEmpty()) {
            mostraErrori(unisciControlli(conversione, valorePiano, valoreCapienza, dotazioni));
            return;
        }
        final String sceltoEdificio = codiceEdificio();
        if (aulaInModifica != null) {
            final Aula aula = aulaInModifica;
            final String testoNome = nome.getText();
            final int nuovoPiano = valorePiano;
            final int nuovaCapienza = valoreCapienza;
            Dialoghi.inSottofondo(
                () -> gestore.modifica(aula, testoNome, sceltoEdificio, nuovoPiano, nuovaCapienza, dotazioni),
                esito -> modificata(aula, esito), this::fallita);
            return;
        }
        try {
            Aula nuova = gestore.inserisci(codice.getText(), nome.getText(), sceltoEdificio,
                    valorePiano, valoreCapienza, dotazioni);
            chiudi(nuova);
            Dialoghi.avviso(AULA_AGGIUNTA, nuova.getCodice() + PUNTO + nuova.getNome() + SALVATA);
        } catch (DatiNonValidiException e) {
            mostraErrori(e.getErrori());
        } catch (PersistenzaException e) {
            mostraErroreSalvataggio(e.getMessage());
        }
    }

    /**
     * @brief Chiude il modulo senza registrare nulla.
     *
     * @see #onConferma()
     */
    @FXML
    public void onAnnulla() {
        chiudi(null);
    }

    /**
     * @brief Restituisce l'aula registrata nell'ultima apertura del modulo.
     *
     * @return L'aula inserita o modificata, oppure `null` se l'Operatore ha annullato.
     */
    Aula getUltimaRegistrata() {
        return ultimaRegistrata;
    }

    // ------------------------------------------------------------ parti private

    /**
     * @brief Svuota il modulo, toglie gli errori rimasti da un'apertura precedente e riattiva la conferma.
     */
    private void prepara() {
        ultimaRegistrata = null;
        Dialoghi.confermaSempre(conferma);
        codice.clear();
        nome.clear();
        edificio.setValue(null);
        piano.setValue(null);
        nascondiAiutoEdificio();
        capienza.clear();
        for (CheckBox casella : caselle.values()) {
            casella.setSelected(false);
        }
        mostraErrori(Collections.<String, String>emptyMap());
    }

    /**
     * @brief Mostra il modulo in una finestra modale e attende che venga chiuso.
     *
     * @param[in] primo Campo che riceve il cursore all'apertura.
     */
    private void apri(final TextField primo) {
        finestra = Dialoghi.creaModale(scheda, this::onAnnulla);
        finestra.setOnShown(e -> primo.requestFocus());
        finestra.showAndWait();
        finestra = null;
    }

    /**
     * @brief Chiude la finestra del modulo.
     *
     * @param[in] registrata Aula registrata, oppure `null` se l'Operatore ha annullato.
     */
    private void chiudi(Aula registrata) {
        ultimaRegistrata = registrata;
        if (finestra != null) {
            finestra.close();
        }
    }

    /**
     * @brief Conclude una modifica riuscita: chiude il modulo, conferma e mostra l'esito delle e-mail.
     *
     * Mostra prima l'esito dell'avviso della nuova strumentazione, inviato
     * dal gestore (UC18), poi, se c'è, propone l'avviso di una dotazione
     * rimossa (UC16).
     *
     * @param[in] aula Aula modificata.
     * @param[in] esito Esito restituito dal gestore.
     */
    private void modificata(Aula aula, EsitoModificaAula esito) {
        chiudi(aula);
        Dialoghi.avviso(MODIFICHE_SALVATE, aula.getCodice() + PUNTO + aula.getNome() + AGGIORNATA);
        final EsitoInvio invio = esito.getInvioNuovaStrumentazione();
        final Optional<AvvisoStrumentazione> avviso = esito.getAvvisoPerdita();
        Platform.runLater(() -> {
            Dialoghi.esitoInvio(invio);
            if (avviso.isPresent()) {
                proponiAvviso(avviso.get());
            }
        });
    }

    /**
     * @brief Mostra nel modulo l'errore di una modifica non riuscita; il modulo resta aperto.
     *
     * @param[in] causa Eccezione sollevata dal gestore.
     */
    private void fallita(Throwable causa) {
        if (causa instanceof DatiNonValidiException) {
            mostraErrori(((DatiNonValidiException) causa).getErrori());
        } else if (causa instanceof PersistenzaException) {
            mostraErroreSalvataggio(causa.getMessage());
        } else {
            Dialoghi.erroreImprevisto(causa);
        }
    }

    /**
     * @brief Restituisce il codice dell'edificio scelto.
     *
     * @return Il codice, oppure il testo vuoto se nessun edificio è scelto.
     */
    private String codiceEdificio() {
        Edificio scelto = edificio.getValue();
        return scelto != null ? scelto.getCodice() : "";
    }

    /**
     * @brief Mostra edificio e piano dell'aula in modifica, se sono tra quelli registrati.
     *
     * Un edificio non in elenco, o un piano che l'edificio non ha, resta da
     * scegliere e il suggerimento sotto il campo lo spiega (FI1.22, FI1.23).
     *
     * @param[in] aula Aula in modifica.
     */
    private void mostraEdificioDi(Aula aula) {
        Optional<Edificio> registrato = gestore != null
                ? gestore.trovaEdificio(aula.getEdificio()) : Optional.<Edificio>empty();
        if (!registrato.isPresent()) {
            edificio.setValue(null);
            aiutoEdificio.setText(String.format(AIUTO_EDIFICIO_ASSENTE, aula.getEdificio()));
            Dialoghi.mostra(aiutoEdificio, true);
            return;
        }
        edificio.setValue(registrato.get());
        if (registrato.get().haPiano(aula.getPiano())) {
            piano.setValue(aula.getPiano());
        } else {
            piano.setValue(null);
            aiutoPiano.setText(String.format(AIUTO_PIANO_ASSENTE, aula.getPiano()));
        }
    }

    /**
     * @brief Riempie l'elenco dei piani con quelli dell'edificio scelto (IU2.6).
     *
     * Senza edificio l'elenco è vuoto e disattivato. Il piano già scelto
     * resta se anche il nuovo edificio lo ha.
     *
     * @param[in] scelto Edificio scelto, oppure `null`.
     */
    private void aggiornaPiani(Edificio scelto) {
        Integer attuale = piano.getValue();
        if (scelto == null) {
            piano.getItems().clear();
            piano.setValue(null);
            piano.setDisable(true);
            aiutoPiano.setText(AIUTO_PIANO_SENZA_EDIFICIO);
            return;
        }
        piano.getItems().setAll(scelto.getPiani());
        piano.setValue(attuale != null && scelto.haPiano(attuale) ? attuale : null);
        piano.setDisable(false);
        aiutoPiano.setText(String.format(AIUTO_PIANO_EDIFICIO, scelto.getCodice(),
                scelto.getPianoMinimo(), scelto.getPianoMassimo()));
        nascondiAiutoEdificio();
    }

    /**
     * @brief Toglie il suggerimento dell'edificio non in elenco, che non serve più.
     */
    private void nascondiAiutoEdificio() {
        aiutoEdificio.setText("");
        Dialoghi.mostra(aiutoEdificio, false);
    }

    /**
     * @brief Propone l'avviso ai docenti e, se l'Operatore accetta, lo fa inviare in sottofondo (UC16).
     *
     * @param[in] avviso Proposta restituita dal gestore.
     */
    private void proponiAvviso(final AvvisoStrumentazione avviso) {
        if (!avvisoController.chiedi(avviso)) {
            return;
        }
        Dialoghi.inSottofondo(() -> gestore.inviaAvviso(avviso), Dialoghi::esitoInvio,
            Dialoghi::erroreImprevisto);
    }

    /**
     * @brief Legge un numero intero da un campo e registra il motivo se non ci riesce.
     *
     * @param[in] testo Testo del campo.
     * @param[in] campo Nome del campo.
     * @param[in] motivo Motivo da registrare se il testo non è un numero intero.
     * @param[in,out] errori Errori di conversione, a cui aggiungere quello del campo.
     * @return Il numero letto, oppure `null` se il campo è vuoto o non valido.
     */
    private static Integer leggiIntero(String testo, String campo, String motivo, Map<String, String> errori) {
        if (testo == null || testo.trim().isEmpty()) {
            errori.put(campo, MOTIVO_OBBLIGATORIO);
            return null;
        }
        Optional<Integer> numero = Formati.leggiIntero(testo);
        if (!numero.isPresent()) {
            errori.put(campo, motivo);
            return null;
        }
        return numero.get();
    }

    /**
     * @brief Aggiunge agli errori di conversione quelli degli altri campi, secondo le regole di Aula.
     *
     * Costruisce un'aula di prova, che non viene salvata, con valori validi
     * al posto dei numeri non letti.
     *
     * @param[in] conversione Errori di conversione di piano e capienza.
     * @param[in] valorePiano Piano letto, o `null`.
     * @param[in] valoreCapienza Capienza letta, o `null`.
     * @param[in] dotazioni Strumentazione spuntata.
     * @return Tutti gli errori, nell'ordine dei campi del modulo.
     */
    private Map<String, String> unisciControlli(Map<String, String> conversione, Integer valorePiano,
            Integer valoreCapienza, Set<Dotazione> dotazioni) {
        Map<String, String> dominio = new HashMap<>();
        try {
            new Aula(aulaInModifica != null ? aulaInModifica.getCodice() : codice.getText(), nome.getText(),
                    codiceEdificio(),
                    valorePiano != null ? valorePiano : PIANO_DI_PROVA,
                    valoreCapienza != null ? valoreCapienza : CAPIENZA_DI_PROVA, dotazioni);
        } catch (DatiNonValidiException e) {
            dominio.putAll(e.getErrori());
        }
        Map<String, String> tutti = new LinkedHashMap<>();
        for (String campo : ETICHETTE.keySet()) {
            if (conversione.containsKey(campo)) {
                tutti.put(campo, conversione.get(campo));
            } else if (dominio.containsKey(campo)) {
                tutti.put(campo, dominio.get(campo));
            }
        }
        return tutti;
    }

    /**
     * @brief Mostra gli errori sotto i campi e nel riquadro d'errore (IU2.2).
     *
     * Con una mappa vuota toglie tutti gli errori.
     *
     * @param[in] errori Campi errati e motivi.
     */
    private void mostraErrori(Map<String, String> errori) {
        boolean inModifica = aulaInModifica != null;
        Dialoghi.segnaCampo(inModifica ? codiceBloccato : codice, erroreCodice, aiutoCodice,
                errori.get(CAMPO_CODICE));
        Dialoghi.segnaCampo(nome, erroreNome, null, errori.get(CAMPO_NOME));
        Dialoghi.segnaCampo(edificio, erroreEdificio, aiutoEdificio.getText().isEmpty() ? null : aiutoEdificio,
                errori.get(CAMPO_EDIFICIO));
        Dialoghi.segnaCampo(piano, errorePiano, aiutoPiano, errori.get(CAMPO_PIANO));
        Dialoghi.segnaCampo(campoCapienza, erroreCapienza, null, errori.get(CAMPO_CAPIENZA));
        Dialoghi.segnaCampo(grigliaDotazioni, erroreDotazioni, null, errori.get(CAMPO_DOTAZIONI));
        if (errori.isEmpty()) {
            Dialoghi.mostra(banner, false);
        } else {
            titoloBanner.setText(inModifica ? ERRORE_MODIFICA : ERRORE_NUOVA);
            testoBanner.setText(Dialoghi.testoErrori(errori, ETICHETTE));
            Dialoghi.mostra(banner, true);
            primoCampoErrato(errori).requestFocus();
        }
        ridimensiona();
    }

    /**
     * @brief Mostra nel riquadro d'errore il messaggio di un salvataggio non riuscito (FI5.8).
     *
     * @param[in] messaggio Messaggio dell'eccezione.
     */
    private void mostraErroreSalvataggio(String messaggio) {
        mostraErrori(Collections.<String, String>emptyMap());
        titoloBanner.setText(aulaInModifica != null ? ERRORE_MODIFICA : ERRORE_NUOVA);
        testoBanner.setText(messaggio);
        Dialoghi.mostra(banner, true);
        ridimensiona();
    }

    /**
     * @brief Restituisce il campo da cui l'Operatore deve iniziare a correggere.
     *
     * @param[in] errori Campi errati.
     * @return Il primo campo errato nell'ordine del modulo.
     */
    private Region primoCampoErrato(Map<String, String> errori) {
        if (errori.containsKey(CAMPO_CODICE) && aulaInModifica == null) {
            return codice;
        }
        if (errori.containsKey(CAMPO_NOME)) {
            return nome;
        }
        if (errori.containsKey(CAMPO_EDIFICIO)) {
            return edificio;
        }
        if (errori.containsKey(CAMPO_PIANO)) {
            return piano;
        }
        if (errori.containsKey(CAMPO_CAPIENZA)) {
            return capienza;
        }
        return nome;
    }

    /**
     * @brief Adatta l'altezza della finestra al contenuto dopo un cambiamento degli errori.
     */
    private void ridimensiona() {
        if (finestra != null) {
            finestra.sizeToScene();
        }
    }

    /**
     * @brief Restituisce le dotazioni spuntate.
     *
     * @return Insieme, eventualmente vuoto, delle dotazioni spuntate.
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
     * @brief Crea la casella di una dotazione (casella, icona, nome); un clic in qualsiasi punto la spunta.
     *
     * @param[in] dotazione Dotazione della casella.
     * @return La casella.
     */
    private HBox creaCasella(Dotazione dotazione) {
        final CheckBox casella = new CheckBox();
        casella.setFocusTraversable(true);
        caselle.put(dotazione, casella);
        Label testo = new Label(dotazione.getEtichetta());
        final HBox riquadro = new HBox(casella, Dialoghi.iconaDotazione(dotazione), testo);
        riquadro.getStyleClass().add("casella-dotazione");
        riquadro.setMaxWidth(Double.MAX_VALUE);
        riquadro.setOnMouseClicked(e -> {
            if (e.getTarget() != casella && !casella.isHover()) {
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
     * @brief Prepara le etichette visibili dei campi, nell'ordine del modulo.
     *
     * @return Mappa non modificabile: nome del campo -> etichetta.
     */
    private static Map<String, String> creaEtichette() {
        Map<String, String> etichette = new LinkedHashMap<>();
        etichette.put(CAMPO_CODICE, "Codice");
        etichette.put(CAMPO_NOME, "Nome");
        etichette.put(CAMPO_EDIFICIO, "Edificio");
        etichette.put(CAMPO_PIANO, "Piano");
        etichette.put(CAMPO_CAPIENZA, "Capienza");
        etichette.put(CAMPO_DOTAZIONI, "Strumentazione");
        return Collections.unmodifiableMap(etichette);
    }
}
