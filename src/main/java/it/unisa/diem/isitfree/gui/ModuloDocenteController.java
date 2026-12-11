/**
 * @file ModuloDocenteController.java
 * @brief Definisce la classe ModuloDocenteController.
 * @author Martina Magliulo
 * @date 11 dicembre 2026
 * @version 1.2
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import it.unisa.diem.isitfree.servizi.GestoreDocenti;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

/**
 * @brief Controller del modulo di inserimento e modifica di un docente (UC5, UC6, IU2.1).
 *
 * Chiama GestoreDocenti con i dati digitati e, se riceve un errore, indica il
 * campo errato e il motivo (IU2.2).
 *
 * @see GestoreDocenti
 * @see DocentiController
 */
public class ModuloDocenteController {

    /** @brief Titolo del modulo di inserimento. */
    private static final String TITOLO_NUOVO = "Nuovo docente";

    /** @brief Titolo del modulo di modifica. */
    private static final String TITOLO_MODIFICA = "Modifica docente";

    /** @brief Pulsante di conferma del modulo di inserimento. */
    private static final String PULSANTE_NUOVO = "Aggiungi docente";

    /** @brief Pulsante di conferma del modulo di modifica. */
    private static final String PULSANTE_MODIFICA = "Salva modifiche";

    /** @brief Titolo del riquadro d'errore del modulo di inserimento. */
    private static final String ERRORE_NUOVO = "Impossibile aggiungere il docente";

    /** @brief Titolo del riquadro d'errore del modulo di modifica. */
    private static final String ERRORE_MODIFICA = "Impossibile salvare le modifiche";

    /** @brief Suggerimento dell'e-mail nel modulo di inserimento. */
    private static final String AIUTO_EMAIL_NUOVO =
            "Identifica il docente: non si potrà modificare dopo il salvataggio.";

    /** @brief Suggerimento dell'e-mail nel modulo di modifica (FI2.4). */
    private static final String AIUTO_EMAIL_MODIFICA = "Identifica il docente: non si può modificare.";

    /** @brief Icona dell'intestazione del modulo di inserimento (persona con +). */
    private static final String ICONA_NUOVO =
            "M5.5 8a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0 -7 0M2.5 20a6.5 6.5 0 0 1 13 0M19 8v6M16 11h6";

    /** @brief Icona dell'intestazione del modulo di modifica (matita). */
    private static final String ICONA_MODIFICA = "M16 3.5a2.1 2.1 0 0 1 3 3L8 17.5l-4 1 1-4zM14 20h7";

    /** @brief Titolo dell'avviso dopo un inserimento. */
    private static final String DOCENTE_AGGIUNTO = "Docente aggiunto";

    /** @brief Fine del testo dell'avviso dopo un inserimento. */
    private static final String SALVATO = " è stato salvato nell'archivio.";

    /** @brief Titolo dell'avviso dopo una modifica. */
    private static final String MODIFICHE_SALVATE = "Modifiche salvate";

    /** @brief Fine del testo dell'avviso dopo una modifica. */
    private static final String AGGIORNATO = " è stato aggiornato.";

    /** @brief Spazio tra cognome e nome. */
    private static final String SPAZIO = " ";

    /** @brief Nome del campo dell'e-mail. */
    private static final String CAMPO_EMAIL = "email";
    /** @brief Nome del campo del cognome. */
    private static final String CAMPO_COGNOME = "cognome";
    /** @brief Nome del campo del nome. */
    private static final String CAMPO_NOME = "nome";

    /** @brief Etichette visibili dei campi, per nome del campo. */
    private static final Map<String, String> ETICHETTE = creaEtichette();

    private GestoreDocenti gestore;
    private Docente docenteInModifica;

    /** @brief Finestra modale del modulo, mentre è aperto. */
    private Stage finestra;
    /** @brief Docente registrato nell'ultima apertura, o `null` se l'Operatore ha annullato. */
    private Docente ultimoRegistrato;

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
    private HBox descrizioneNuovo;
    /** @brief Descrizione del modulo di modifica (iniziali, cognome e nome). */
    @FXML
    private HBox descrizioneModifica;
    /** @brief Iniziali del docente in modifica. */
    @FXML
    private Label avatarIntestazione;
    /** @brief Cognome e nome del docente in modifica. */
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
    /** @brief Asterisco dell'e-mail, nascosto in modifica. */
    @FXML
    private Label asteriscoEmail;
    /** @brief E-mail del nuovo docente. */
    @FXML
    private TextField email;
    /** @brief E-mail non modificabile del docente in modifica (IU2.4). */
    @FXML
    private HBox emailBloccata;
    /** @brief Testo dell'e-mail non modificabile. */
    @FXML
    private Label emailFissa;
    /** @brief Errore dell'e-mail. */
    @FXML
    private Label erroreEmail;
    /** @brief Suggerimento dell'e-mail. */
    @FXML
    private Label aiutoEmail;
    /** @brief Cognome. */
    @FXML
    private TextField cognome;
    /** @brief Errore del cognome. */
    @FXML
    private Label erroreCognome;
    /** @brief Nome. */
    @FXML
    private TextField nome;
    /** @brief Errore del nome. */
    @FXML
    private Label erroreNome;
    /** @brief Pulsante di conferma. */
    @FXML
    private Button conferma;
    /** @brief Disegno dell'icona del pulsante di conferma. */
    @FXML
    private SVGPath iconaConferma;

    /**
     * @brief Collega il controller alla logica applicativa.
     *
     * @pre `gestore != null`
     *
     * @param[in] gestore Gestore della sezione Docenti.
     * @see DocentiController#collega(GestoreDocenti)
     */
    public void collega(GestoreDocenti gestore) {
        this.gestore = gestore;
    }

    /**
     * @brief Apre il modulo vuoto per inserire un nuovo docente.
     *
     * Il modulo è una finestra modale: il metodo ritorna quando l'Operatore
     * lo ha chiuso, con una conferma andata a buon fine o con un annullamento.
     *
     * @see #onConferma()
     * @see GestoreDocenti#inserisci(String, String, String)
     */
    public void nuovo() {
        docenteInModifica = null;
        prepara();
        titolo.setText(TITOLO_NUOVO);
        iconaIntestazione.setContent(ICONA_NUOVO);
        Dialoghi.mostra(descrizioneNuovo, true);
        Dialoghi.mostra(descrizioneModifica, false);
        email.setVisible(true);
        emailBloccata.setVisible(false);
        Dialoghi.mostra(asteriscoEmail, true);
        aiutoEmail.setText(AIUTO_EMAIL_NUOVO);
        conferma.setText(PULSANTE_NUOVO);
        iconaConferma.setContent(Dialoghi.ICONA_PIU);
        apri(email);
    }

    /**
     * @brief Apre il modulo con i dati di un docente esistente, per modificarlo.
     *
     * L'indirizzo e-mail è mostrato ma non è modificabile (FI2.4, IU2.4).
     * "Salva modifiche" resta disattivato finché cognome e nome sono quelli
     * del docente. Il metodo ritorna quando l'Operatore ha chiuso il modulo.
     *
     * @pre `docente != null`
     *
     * @param[in] docente Docente da modificare.
     * @see #onConferma()
     * @see GestoreDocenti#modifica(Docente, String, String)
     */
    public void modifica(Docente docente) {
        docenteInModifica = docente;
        prepara();
        titolo.setText(TITOLO_MODIFICA);
        iconaIntestazione.setContent(ICONA_MODIFICA);
        Dialoghi.mostra(descrizioneNuovo, false);
        Dialoghi.mostra(descrizioneModifica, true);
        avatarIntestazione.setText(iniziale(docente.getNome()) + iniziale(docente.getCognome()));
        nomeIntestazione.setText(docente.getCognome() + SPAZIO + docente.getNome());
        email.setText(docente.getEmail());
        email.setVisible(false);
        emailBloccata.setVisible(true);
        emailFissa.setText(docente.getEmail());
        Dialoghi.mostra(asteriscoEmail, false);
        aiutoEmail.setText(AIUTO_EMAIL_MODIFICA);
        cognome.setText(docente.getCognome());
        nome.setText(docente.getNome());
        conferma.setText(PULSANTE_MODIFICA);
        iconaConferma.setContent(Dialoghi.ICONA_SPUNTA);
        Dialoghi.confermaSoloConModifiche(conferma, cognome.textProperty(), nome.textProperty());
        apri(cognome);
    }

    /**
     * @brief Registra i dati del modulo.
     *
     * Chiama `inserisci` o `modifica` del gestore: con dati non validi mostra
     * campo e motivo e lascia il modulo aperto; con un errore di salvataggio
     * mostra il messaggio (FI5.8); se tutto riesce chiude il modulo.
     *
     * @see GestoreDocenti#inserisci(String, String, String)
     * @see GestoreDocenti#modifica(Docente, String, String)
     */
    @FXML
    public void onConferma() {
        if (gestore == null) {
            return;
        }
        try {
            if (docenteInModifica == null) {
                Docente nuovo = gestore.inserisci(email.getText(), nome.getText(), cognome.getText());
                chiudi(nuovo);
                Dialoghi.avviso(DOCENTE_AGGIUNTO, nuovo.getCognome() + SPAZIO + nuovo.getNome() + SALVATO);
            } else {
                Docente docente = docenteInModifica;
                gestore.modifica(docente, nome.getText(), cognome.getText());
                chiudi(docente);
                Dialoghi.avviso(MODIFICHE_SALVATE, docente.getCognome() + SPAZIO + docente.getNome() + AGGIORNATO);
            }
        } catch (DatiNonValidiException e) {
            mostraErrori(e.getErrori());
        } catch (PersistenzaException e) {
            mostraErrori(Collections.<String, String>emptyMap());
            titoloBanner.setText(docenteInModifica != null ? ERRORE_MODIFICA : ERRORE_NUOVO);
            testoBanner.setText(e.getMessage());
            Dialoghi.mostra(banner, true);
            ridimensiona();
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
     * @brief Restituisce il docente registrato nell'ultima apertura del modulo.
     *
     * @return Il docente inserito o modificato, oppure `null` se l'Operatore ha annullato.
     */
    Docente getUltimoRegistrato() {
        return ultimoRegistrato;
    }

    // ------------------------------------------------------------ parti private

    /**
     * @brief Svuota il modulo, toglie gli errori rimasti da un'apertura precedente e riattiva la conferma.
     */
    private void prepara() {
        ultimoRegistrato = null;
        Dialoghi.confermaSempre(conferma);
        email.clear();
        cognome.clear();
        nome.clear();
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
     * @param[in] registrato Docente registrato, oppure `null` se l'Operatore ha annullato.
     */
    private void chiudi(Docente registrato) {
        ultimoRegistrato = registrato;
        if (finestra != null) {
            finestra.close();
        }
    }

    /**
     * @brief Mostra gli errori sotto i campi e nel riquadro d'errore (IU2.2).
     *
     * Con una mappa vuota toglie tutti gli errori.
     *
     * @param[in] errori Campi errati e motivi.
     */
    private void mostraErrori(Map<String, String> errori) {
        boolean inModifica = docenteInModifica != null;
        Dialoghi.segnaCampo(inModifica ? emailBloccata : email, erroreEmail, aiutoEmail, errori.get(CAMPO_EMAIL));
        Dialoghi.segnaCampo(cognome, erroreCognome, null, errori.get(CAMPO_COGNOME));
        Dialoghi.segnaCampo(nome, erroreNome, null, errori.get(CAMPO_NOME));
        if (errori.isEmpty()) {
            Dialoghi.mostra(banner, false);
        } else {
            titoloBanner.setText(inModifica ? ERRORE_MODIFICA : ERRORE_NUOVO);
            testoBanner.setText(Dialoghi.testoErrori(ordina(errori), ETICHETTE));
            Dialoghi.mostra(banner, true);
            if (errori.containsKey(CAMPO_EMAIL) && !inModifica) {
                email.requestFocus();
            } else if (errori.containsKey(CAMPO_COGNOME)) {
                cognome.requestFocus();
            } else {
                nome.requestFocus();
            }
        }
        ridimensiona();
    }

    /**
     * @brief Riordina gli errori secondo l'ordine dei campi nel modulo.
     *
     * @param[in] errori Errori ricevuti.
     * @return Gli stessi errori, nell'ordine e-mail, cognome, nome, poi gli altri.
     */
    private static Map<String, String> ordina(Map<String, String> errori) {
        Map<String, String> ordinati = new LinkedHashMap<>();
        for (String campo : ETICHETTE.keySet()) {
            if (errori.containsKey(campo)) {
                ordinati.put(campo, errori.get(campo));
            }
        }
        for (Map.Entry<String, String> errore : errori.entrySet()) {
            if (!ordinati.containsKey(errore.getKey())) {
                ordinati.put(errore.getKey(), errore.getValue());
            }
        }
        return ordinati;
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
     * @brief Prepara le etichette visibili dei campi, nell'ordine del modulo.
     *
     * @return Mappa non modificabile: nome del campo -> etichetta.
     */
    private static Map<String, String> creaEtichette() {
        Map<String, String> etichette = new LinkedHashMap<>();
        etichette.put(CAMPO_EMAIL, "E-mail");
        etichette.put(CAMPO_COGNOME, "Cognome");
        etichette.put(CAMPO_NOME, "Nome");
        return Collections.unmodifiableMap(etichette);
    }
}
