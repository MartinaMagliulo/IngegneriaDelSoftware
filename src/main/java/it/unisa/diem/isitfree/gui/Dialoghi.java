/**
 * @file Dialoghi.java
 * @brief Definisce la classe di utilità Dialoghi.
 * @author Martina Magliulo
 * @date 14 dicembre 2026
 * @version 1.6
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.Intervallo;
import it.unisa.diem.isitfree.notifiche.EsitoInvio;
import it.unisa.diem.isitfree.notifiche.InvioPreparato;
import it.unisa.diem.isitfree.util.Formati;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.format.TextStyle;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.stage.WindowEvent;
import javafx.util.Duration;
import javafx.util.StringConverter;

/**
 * @brief Finestre di dialogo comuni a tutte le sezioni dell'interfaccia grafica.
 *
 * Conferme, errori ed esiti dell'invio delle e-mail hanno lo stesso aspetto
 * in tutta l'applicazione e sono scritti qui una volta sola. I metodi di
 * conferma e di errore aprono una finestra modale e ritornano quando
 * l'Operatore l'ha chiusa. I testi sono in italiano (NF12).
 *
 * Oltre ai dialoghi la classe offre, al solo package `gui`, gli elementi
 * comuni a tutte le finestre: la creazione delle finestre modali con il velo
 * sulla finestra principale, gli avvisi ("toast") in basso a destra, l'invio
 * in sottofondo delle e-mail, con l'avviso "Invio e-mail in corso…" seguito
 * da quello con l'esito, e le icone lineari.
 *
 * La classe non può essere istanziata: offre solo metodi statici, da chiamare
 * dal thread dell'interfaccia grafica. Lo stato che conserva è l'elenco delle
 * finestre aperte, che serve a scegliere il proprietario di ogni nuova
 * finestra modale, e la coda degli invii di e-mail.
 *
 * @see AmbitoCancellazione
 * @see EsitoInvio
 * @see InvioPreparato
 */
public final class Dialoghi {

    // ------------------------------------------------------------ icone

    /** @brief Icona "chiudi" (×), viewBox 24. */
    static final String ICONA_CHIUDI = "M6 6l12 12M18 6 6 18";

    /** @brief Icona "modifica" (matita), viewBox 24. */
    static final String ICONA_MATITA = "M16 3.5a2.1 2.1 0 0 1 3 3L8 17.5l-4 1 1-4z";

    /** @brief Icona "elimina" (cestino), viewBox 24. */
    static final String ICONA_CESTINO = "M4 7h16M10 11v6M14 11v6M6 7l1 13h10l1-13M9 7V4h6v3";

    /** @brief Icona "informazioni" (i nel cerchio), viewBox 24. */
    static final String ICONA_INFO = "M2.5 12a9.5 9.5 0 1 0 19 0a9.5 9.5 0 1 0 -19 0M12 11v6M12 7.5h.01";

    /** @brief Icona di errore (punto esclamativo nel cerchio), viewBox 24. */
    static final String ICONA_ERRORE = "M2.5 12a9.5 9.5 0 1 0 19 0a9.5 9.5 0 1 0 -19 0M12 7.5v5.5M12 16.5h.01";

    /** @brief Icona di attenzione (triangolo), viewBox 24. */
    static final String ICONA_ATTENZIONE = "M10.3 3.9L2.4 17.5A2 2 0 0 0 4.1 20.5h15.8a2 2 0 0 0 1.7-3L13.7 3.9a2 2 0 0 0-3.4 0zM12 9.5v4M12 17h.01";

    /** @brief Icona "fatto" (spunta), viewBox 24. */
    static final String ICONA_SPUNTA = "M5 12.5l4.5 4.5L19 7.5";

    /** @brief Icona "aggiungi" (più), viewBox 24. */
    static final String ICONA_PIU = "M12 5v14M5 12h14";

    /** @brief Icona della posta (busta), viewBox 24. */
    static final String ICONA_POSTA = "M5 5h14a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2zM3.5 7.5l8.5 6 8.5-6";

    /** @brief Icona delle aule (edificio), viewBox 24. */
    static final String ICONA_AULA = "M5 21V4a1 1 0 0 1 1-1h12a1 1 0 0 1 1 1v17M3 21h18M15 12h.01";

    /** @brief Icona dei docenti (persone), viewBox 24. */
    static final String ICONA_DOCENTI = "M5.5 8a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0 -7 0M2.5 20a6.5 6.5 0 0 1 13 0M16 4.5a3.5 3.5 0 0 1 0 7M18 14.5a6.5 6.5 0 0 1 3.5 5.5";

    /** @brief Icona delle prenotazioni (calendario), viewBox 24. */
    static final String ICONA_CALENDARIO = "M5 4.5h14a2 2 0 0 1 2 2V19a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6.5a2 2 0 0 1 2-2zM3 9.5h18M8 2.5v4M16 2.5v4";

    /** @brief Icona di una prenotazione ricorrente (frecce circolari), viewBox 24. */
    static final String ICONA_SERIE = "M17 2.5l3.5 3.5L17 9.5M3.5 11.5V10a4 4 0 0 1 4-4h13M7 21.5L3.5 18 7 14.5M20.5 12.5V14a4 4 0 0 1-4 4h-13";

    /** @brief Icona dell'indisponibilità temporanea (orologio), viewBox 24. */
    static final String ICONA_OROLOGIO = "M2.5 12a9.5 9.5 0 1 0 19 0a9.5 9.5 0 1 0 -19 0M12 7v5l3 2";

    /** @brief Icona generica per una dotazione senza disegno dedicato (viewBox 16). */
    private static final String ICONA_DOTAZIONE_GENERICA = "M3 3h10v10H3zM5.5 8l2 2 3-4";

    /**
     * @brief Disegni delle dotazioni (viewBox 16), per nome del valore.
     *
     * Una dotazione aggiunta all'enumerazione senza disegno usa l'icona
     * generica: l'interfaccia non deve cambiare (ED1.2).
     */
    private static final Map<String, String> ICONE_DOTAZIONI = creaIconeDotazioni();

    // ----------------------------------------------------------- testi

    /** @brief Nome del foglio di stile, nella stessa cartella delle risorse FXML. */
    private static final String FOGLIO_STILE = "stile.css";

    /** @brief Larghezza dei dialoghi di conferma, di blocco e di errore. */
    private static final double LARGHEZZA_DIALOGO = 480;

    /** @brief Larghezza del dialogo di blocco con l'elenco delle prenotazioni (IU4.4). */
    private static final double LARGHEZZA_DIALOGO_ELENCO = 600;

    /** @brief Descrizione predefinita della conferma di un'eliminazione. */
    private static final String DESCRIZIONE_CONFERMA = "L'operazione non si può annullare.";

    /** @brief Testo del pulsante che conferma un'eliminazione. */
    private static final String PULSANTE_ELIMINA = "Elimina";

    /** @brief Testo del pulsante che annulla un dialogo. */
    private static final String PULSANTE_ANNULLA = "Annulla";

    /** @brief Testo del pulsante che chiude un dialogo informativo. */
    private static final String PULSANTE_HO_CAPITO = "Ho capito";

    /** @brief Titolo del dialogo di errore. */
    private static final String TITOLO_ERRORE = "Operazione non riuscita";

    /** @brief Titolo del dialogo di cancellazione di un'occorrenza (IU4.2). */
    private static final String TITOLO_AMBITO = "Eliminare la prenotazione?";

    /** @brief Descrizione del dialogo di cancellazione di un'occorrenza (IU4.2). */
    private static final String DESCRIZIONE_AMBITO =
            "La prenotazione fa parte di una serie settimanale. Scegli che cosa eliminare.";

    /** @brief Prima scelta del dialogo IU4.2. */
    private static final String SCELTA_SOLO_QUESTA = "Solo questa";

    /** @brief Spiegazione della prima scelta del dialogo IU4.2. */
    private static final String SPIEGAZIONE_SOLO_QUESTA = "Le altre occorrenze della serie restano.";

    /** @brief Seconda scelta del dialogo IU4.2. */
    private static final String SCELTA_SUCCESSIVE = "Questa e tutte le successive";

    /** @brief Spiegazione della seconda scelta del dialogo IU4.2. */
    private static final String SPIEGAZIONE_SUCCESSIVE =
            "Restano solo le occorrenze con data precedente.";

    /** @brief Etichetta della riga che riporta le prenotazioni associate nel dialogo di blocco. */
    private static final String ETICHETTA_PRENOTAZIONI = "Prenotazioni";

    /** @brief Testo del numero di prenotazioni associate, al singolare. */
    private static final String UNA_ASSOCIATA = "1 associata";

    /** @brief Suffisso del numero di prenotazioni associate, al plurale. */
    private static final String SUFFISSO_ASSOCIATE = " associate";

    /** @brief Titolo dell'esito quando nessuna e-mail è partita (FI6.13). */
    private static final String TITOLO_INVIO_FALLITO = "E-mail non inviata";

    /** @brief Titolo dell'esito quando solo una parte delle e-mail è partita (FI6.13). */
    private static final String TITOLO_INVIO_PARZIALE = "Alcune e-mail non sono state inviate";

    /** @brief Spiegazione dell'esito non completo: l'operazione resta salvata (FI6.12). */
    private static final String DESCRIZIONE_INVIO_FALLITO =
            "L'operazione è stata salvata, ma non è stato possibile inviare l'e-mail a questi indirizzi.";

    /** @brief Intestazione dell'elenco degli indirizzi non raggiunti. */
    private static final String ETICHETTA_NON_RAGGIUNTI = "Non raggiunti";

    /** @brief Intestazione dell'elenco degli indirizzi raggiunti (FI6.14). */
    private static final String ETICHETTA_RAGGIUNTI = "Inviata a";

    /** @brief Titolo dell'avviso di invio riuscito (FI6.14). */
    private static final String TITOLO_INVIO_RIUSCITO = "E-mail inviata";

    /** @brief Prefisso del testo dell'avviso di invio riuscito. */
    private static final String PREFISSO_INVIATA_A = "Inviata a ";

    /** @brief Titolo dell'avviso mostrato durante l'invio delle e-mail. */
    private static final String TITOLO_INVIO_IN_CORSO = "Invio e-mail in corso…";

    /** @brief Spiegazione dell'avviso mostrato durante l'invio delle e-mail. */
    private static final String TESTO_INVIO_IN_CORSO =
            "Puoi continuare a lavorare: l'esito comparirà qui.";

    /** @brief Prefisso dell'elenco dei destinatari nell'avviso di invio in corso. */
    private static final String PREFISSO_DESTINATARI = "Destinatari: ";

    /** @brief Spiegazione dell'avviso di invio interrotto da un errore imprevisto. */
    private static final String DESCRIZIONE_ERRORE_INVIO =
            "L'operazione è stata salvata, ma l'invio delle e-mail si è interrotto per un errore imprevisto: ";

    /** @brief Messaggio per un errore imprevisto durante un'operazione in sottofondo. */
    private static final String ERRORE_IMPREVISTO = "Si è verificato un errore imprevisto: ";

    /** @brief Testo alternativo del pulsante di chiusura. */
    private static final String TESTO_CHIUDI = "Chiudi";

    /** @brief Inizio del testo del riquadro d'errore con più campi errati. */
    private static final String PREFISSO_CORREGGI = "Correggi i ";

    /** @brief Fine del testo del riquadro d'errore con più campi errati. */
    private static final String SUFFISSO_CORREGGI = " campi evidenziati.";

    /** @brief Classe di stile di un campo errato. */
    private static final String CLASSE_ERRORE = "errore";

    /** @brief Classe di stile delle icone (i) che spiegano un campo con un suggerimento. */
    private static final String CLASSE_INFO = "info";

    /** @brief Distanza verticale tra un'icona (i) e il suo suggerimento. */
    private static final double DISTANZA_SUGGERIMENTO = 6;

    /**
     * @brief Discesa dell'icona accanto al messaggio d'errore di un campo, rispetto al centro della riga.
     *
     * Un'icona centrata sulla riga di testo sembra più alta delle lettere,
     * perché le lettere stanno nella parte bassa della riga: l'icona scende
     * fino a metà tra il centro delle maiuscole e quello delle minuscole
     * (misurato a 100% e a 150%).
     */
    private static final double SPOSTAMENTO_OTTICO_ICONA = 1.5;

    /** @brief Testo con cui misurare l'altezza di una riga: una maiuscola e una lettera discendente. */
    private static final String PROVA_RIGA = "Ag";

    /** @brief Lingua dei nomi dei giorni. */
    private static final Locale ITALIANO = Locale.ITALIAN;

    /** @brief Separatore tra ora di inizio e ora di fine. */
    private static final String TRATTINO_ORARIO = "–";

    /** @brief Prefisso del suggerimento di una dotazione assente. */
    private static final String SENZA = "Senza ";

    /** @brief Classe di stile del testo segnaposto di un elenco di scelta. */
    private static final String CLASSE_SEGNAPOSTO = "segnaposto";

    /** @brief Testo segnaposto dei selettori di data. */
    private static final String SEGNAPOSTO_DATA = "gg/mm/aaaa";

    /** @brief Formato di lettura delle date digitate: giorno/mese/anno, con controllo rigoroso. */
    private static final DateTimeFormatter LETTURA_DATA =
            DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);

    // ------------------------------------------------------------ tempi

    /** @brief Durata di un avviso temporaneo. */
    private static final Duration DURATA_AVVISO = Duration.seconds(5);

    /** @brief Durata di un avviso temporaneo che riporta gli indirizzi raggiunti. */
    private static final Duration DURATA_AVVISO_POSTA = Duration.seconds(9);

    /** @brief Durata della dissolvenza di un avviso temporaneo. */
    private static final Duration DISSOLVENZA = Duration.millis(250);

    /** @brief Attesa del mouse fermo su un'icona (i) prima di mostrarne il suggerimento. */
    private static final Duration RITARDO_SUGGERIMENTO = Duration.millis(250);

    /** @brief Chiave, tra le proprietà di una finestra, che segna che la finestra segue già la scala dello schermo. */
    private static final String SEGUE_SCALA = "isitfree.segueScala";

    // ------------------------------------------------------------- stato

    /** @brief Finestre aperte, dalla più recente: la prima è la proprietaria del prossimo dialogo. */
    private static final Deque<Stage> FINESTRE = new ArrayDeque<>();

    /** @brief Finestra principale dell'applicazione, o `null` se non è ancora registrata. */
    private static Stage finestraPrincipale;

    /** @brief Radice della finestra principale, su cui si posano velo e avvisi. */
    private static StackPane radicePrincipale;

    /** @brief Velo scuro mostrato sulla finestra principale mentre è aperto un modale. */
    private static Region velo;

    /** @brief Contenitore degli avvisi temporanei, in basso a destra. */
    private static VBox stratoAvvisi;

    /** @brief Numero di modali aperti direttamente sopra la finestra principale. */
    private static int modaliSullaPrincipale;

    /** @brief Secondi dopo i quali il thread degli invii, se non ha nulla da fare, termina. */
    private static final long ATTESA_THREAD_POSTA = 5;

    /**
     * @brief Coda degli invii di e-mail, eseguiti uno alla volta su un thread separato.
     *
     * Il thread non è un demone: se l'Operatore chiude l'applicazione mentre
     * un invio è in corso, il programma termina solo dopo aver completato gli
     * invii già chiesti, ciascuno limitato dal tempo limite di PostaSmtp
     * (NF18). Quando la coda è vuota il thread termina da solo.
     */
    private static final ThreadPoolExecutor CODA_POSTA = creaCodaPosta();

    /**
     * @brief Costruttore privato: la classe non deve essere istanziata.
     */
    private Dialoghi() {
        throw new UnsupportedOperationException("Classe di utilità: non istanziabile");
    }

    /**
     * @brief Crea la coda degli invii di e-mail: un solo thread, che termina quando non ha nulla da fare.
     *
     * @return La coda, ancora senza thread.
     */
    private static ThreadPoolExecutor creaCodaPosta() {
        ThreadPoolExecutor coda = new ThreadPoolExecutor(1, 1, ATTESA_THREAD_POSTA, TimeUnit.SECONDS,
                new LinkedBlockingQueue<Runnable>(), compito -> {
                    Thread thread = new Thread(compito, "isitfree-posta");
                    thread.setDaemon(false);
                    return thread;
                });
        coda.allowCoreThreadTimeOut(true);
        return coda;
    }

    // ================================================== dialoghi pubblici

    /**
     * @brief Chiede all'Operatore di confermare un'operazione (IU4.1).
     *
     * Tutte le conferme dell'applicazione riguardano cancellazioni: il
     * pulsante di conferma è quindi quello distruttivo, rosso.
     *
     * @pre `messaggio != null`
     *
     * @param[in] messaggio Domanda da mostrare
     *                      (es. `"Eliminare l'aula A1?"`).
     * @return `true` se l'Operatore ha confermato, `false` se ha annullato o
     *         chiuso la finestra.
     * @see #ambitoCancellazione()
     */
    public static boolean conferma(String messaggio) {
        return confermaEliminazione(messaggio, DESCRIZIONE_CONFERMA,
                Collections.<String, Node>emptyMap(), PULSANTE_ELIMINA);
    }

    /**
     * @brief Chiede se cancellare solo un'occorrenza o anche le successive (IU4.2).
     *
     * @return La scelta dell'Operatore; AmbitoCancellazione#ANNULLA se ha
     *         annullato o chiuso la finestra.
     * @see AmbitoCancellazione
     * @see #conferma(String)
     */
    public static AmbitoCancellazione ambitoCancellazione() {
        return ambitoCancellazione(Collections.<String, Node>emptyMap());
    }

    /**
     * @brief Mostra un messaggio di errore (FI5.7, FI5.8).
     *
     * @pre `messaggio != null`
     *
     * @param[in] messaggio Testo dell'errore da mostrare.
     * @see #esitoInvio(EsitoInvio)
     */
    public static void errore(String messaggio) {
        errore(TITOLO_ERRORE, messaggio);
    }

    /**
     * @brief Mostra in basso a destra a chi è stata inviata l'e-mail e chi non è stato raggiunto.
     *
     * Non interrompe mai il lavoro dell'Operatore: l'esito compare come avviso
     * in basso a destra, sopra gli altri avvisi.
     * - Se tutti gli invii sono riusciti, l'avviso elenca gli indirizzi
     *   raggiunti (FI6.14) e scompare da solo dopo alcuni secondi.
     * - Se almeno un invio non è riuscito, l'avviso ricorda che l'operazione
     *   è comunque salvata (FI6.12), elenca in evidenza gli indirizzi non
     *   raggiunti (FI6.13) e, se ce ne sono, quelli raggiunti; resta visibile
     *   finché l'Operatore non lo chiude, così l'errore non passa inosservato.
     * - Se l'esito è vuoto non mostra nulla.
     *
     * @pre `esito != null`
     *
     * @param[in] esito Esito dell'invio delle e-mail.
     * @see EsitoInvio#completo()
     * @see EsitoInvio#getNonRaggiunti()
     * @see #inviaInSottofondo(InvioPreparato)
     */
    public static void esitoInvio(EsitoInvio esito) {
        List<String> raggiunti = esito.getRaggiunti();
        List<String> nonRaggiunti = esito.getNonRaggiunti();
        if (raggiunti.isEmpty() && nonRaggiunti.isEmpty()) {
            return;
        }
        if (nonRaggiunti.isEmpty()) {
            avviso(TITOLO_INVIO_RIUSCITO, PREFISSO_INVIATA_A + String.join(", ", raggiunti),
                    ICONA_POSTA, DURATA_AVVISO_POSTA);
            return;
        }
        boolean nessuno = raggiunti.isEmpty();
        List<Node> righe = new ArrayList<>();
        righe.add(testoAvviso(DESCRIZIONE_INVIO_FALLITO));
        righe.add(testoAvviso(ETICHETTA_NON_RAGGIUNTI + ": " + String.join(", ", nonRaggiunti),
                "toast-non-raggiunti"));
        if (!nessuno) {
            righe.add(testoAvviso(ETICHETTA_RAGGIUNTI + ": " + String.join(", ", raggiunti)));
        }
        mostraAvviso(simboloAvviso(ICONA_POSTA, nessuno ? "errore" : "attenzione"),
                nessuno ? TITOLO_INVIO_FALLITO : TITOLO_INVIO_PARZIALE, righe, null);
    }

    // ============================================ dialoghi del package

    /**
     * @brief Chiede conferma di un'eliminazione mostrando i dati dell'elemento (IU4.1).
     *
     * @pre Nessun parametro è `null`.
     *
     * @param[in] titolo Domanda (es. "Eliminare l'aula?").
     * @param[in] descrizione Spiegazione sotto il titolo.
     * @param[in] dati Righe etichetta | valore da mostrare, nell'ordine; può essere vuota.
     * @param[in] pulsante Testo del pulsante distruttivo (es. "Elimina aula").
     * @return `true` se l'Operatore ha confermato.
     */
    static boolean confermaEliminazione(String titolo, String descrizione, Map<String, Node> dati,
            String pulsante) {
        final boolean[] confermato = {false};
        Button annulla = pulsante(PULSANTE_ANNULLA, "bottone");
        Button elimina = pulsante(pulsante, "bottone", "bottone-distruttivo", "bottone-con-icona");
        elimina.setGraphic(icona(ICONA_CESTINO, "icona-16", "tratto-bianco"));
        VBox corpo = dati.isEmpty() ? null : tabellaDati(dati, null, false);
        VBox scheda = scheda(LARGHEZZA_DIALOGO, iconaModale(ICONA_CESTINO, "pericolo"),
                titolo, descrizione, corpo, annulla, elimina);
        Stage finestra = creaModale(scheda, null);
        chiudiCon(finestra, scheda);
        annulla.setOnAction(e -> finestra.close());
        annulla.setCancelButton(true);
        elimina.setOnAction(e -> {
            confermato[0] = true;
            finestra.close();
        });
        finestra.setOnShown(e -> annulla.requestFocus());
        finestra.showAndWait();
        return confermato[0];
    }

    /**
     * @brief Spiega che un elemento non si può eliminare perché ha prenotazioni (FI1.18, FI2.13).
     *
     * @pre Nessun parametro è `null`; `prenotazioni > 0`.
     *
     * @param[in] titolo Titolo del dialogo (es. "Impossibile eliminare l'aula").
     * @param[in] descrizione Spiegazione sotto il titolo.
     * @param[in] dati Righe etichetta | valore che identificano l'elemento.
     * @param[in] prenotazioni Numero di prenotazioni associate, da mettere in evidenza.
     * @param[in] nota Suggerimento mostrato sotto la tabella.
     */
    static void blocco(String titolo, String descrizione, Map<String, Node> dati,
            int prenotazioni, String nota) {
        String numero = prenotazioni == 1 ? UNA_ASSOCIATA : prenotazioni + SUFFISSO_ASSOCIATE;
        VBox corpo = new VBox(14);
        corpo.getChildren().add(tabellaDati(dati, numero, true));
        corpo.getChildren().add(nota(nota));
        mostraInformazione(iconaModale(ICONA_ATTENZIONE, "attenzione"), titolo, descrizione, corpo);
    }

    /**
     * @brief Spiega che un elemento ha prenotazioni, le elenca e propone di cancellarle (FI2.14, FI2.15, IU4.4).
     *
     * Come blocco(), mostra i dati dell'elemento con il numero di
     * prenotazioni in evidenza; sotto aggiunge l'elenco delle prenotazioni e
     * una nota con le conseguenze. Il pulsante distruttivo conferma la
     * cancellazione di tutte le prenotazioni (dopo la quale chi chiama può
     * proseguire con la normale conferma di eliminazione dell'elemento); il
     * dialogo non cancella nulla: riporta solo la scelta a chi l'ha chiamato.
     *
     * @pre Nessun parametro è `null`; `prenotazioni > 0`.
     *
     * @param[in] titolo Titolo del dialogo (es. "Il docente ha prenotazioni associate").
     * @param[in] descrizione Spiegazione sotto il titolo.
     * @param[in] dati Righe etichetta | valore che identificano l'elemento.
     * @param[in] prenotazioni Numero di prenotazioni associate, da mettere in evidenza.
     * @param[in] elenco Elenco delle prenotazioni (es. una tabellina), costruito da chi chiama.
     * @param[in] nota Conseguenze della cancellazione, mostrate sotto l'elenco.
     * @param[in] pulsante Testo del pulsante distruttivo (es. "Elimina tutte le prenotazioni").
     * @return `true` se l'Operatore ha scelto il pulsante distruttivo; `false`
     *         se ha annullato o chiuso la finestra.
     * @see #blocco(String, String, Map, int, String)
     */
    static boolean bloccoConEliminazione(String titolo, String descrizione, Map<String, Node> dati,
            int prenotazioni, Node elenco, String nota, String pulsante) {
        final boolean[] confermato = {false};
        String numero = prenotazioni == 1 ? UNA_ASSOCIATA : prenotazioni + SUFFISSO_ASSOCIATE;
        VBox corpo = new VBox(14);
        corpo.getChildren().addAll(tabellaDati(dati, numero, true), elenco, nota(nota));
        Button annulla = pulsante(PULSANTE_ANNULLA, "bottone");
        Button elimina = pulsante(pulsante, "bottone", "bottone-distruttivo", "bottone-con-icona");
        elimina.setGraphic(icona(ICONA_CESTINO, "icona-16", "tratto-bianco"));
        VBox scheda = scheda(LARGHEZZA_DIALOGO_ELENCO, iconaModale(ICONA_ATTENZIONE, "attenzione"),
                titolo, descrizione, corpo, annulla, elimina);
        Stage finestra = creaModale(scheda, null);
        chiudiCon(finestra, scheda);
        annulla.setOnAction(e -> finestra.close());
        annulla.setCancelButton(true);
        elimina.setOnAction(e -> {
            confermato[0] = true;
            finestra.close();
        });
        finestra.setOnShown(e -> annulla.requestFocus());
        finestra.showAndWait();
        return confermato[0];
    }

    /**
     * @brief Chiede l'ambito della cancellazione di un'occorrenza, mostrandone i dati (IU4.2).
     *
     * @pre `dati != null` (può essere vuota).
     *
     * @param[in] dati Righe etichetta | valore che identificano l'occorrenza.
     * @return La scelta dell'Operatore; AmbitoCancellazione#ANNULLA se ha
     *         annullato o chiuso la finestra.
     */
    static AmbitoCancellazione ambitoCancellazione(Map<String, Node> dati) {
        final AmbitoCancellazione[] scelta = {AmbitoCancellazione.ANNULLA};
        ToggleGroup gruppo = new ToggleGroup();
        VBox soloQuesta = opzione(gruppo, SCELTA_SOLO_QUESTA, SPIEGAZIONE_SOLO_QUESTA,
                AmbitoCancellazione.SOLO_QUESTA);
        VBox successive = opzione(gruppo, SCELTA_SUCCESSIVE, SPIEGAZIONE_SUCCESSIVE,
                AmbitoCancellazione.QUESTA_E_SUCCESSIVE);
        gruppo.selectToggle(gruppo.getToggles().get(0));
        VBox corpo = new VBox(14);
        if (!dati.isEmpty()) {
            corpo.getChildren().add(tabellaDati(dati, null, false));
        }
        VBox opzioni = new VBox(8, soloQuesta, successive);
        corpo.getChildren().add(opzioni);

        Button annulla = pulsante(PULSANTE_ANNULLA, "bottone");
        Button elimina = pulsante(PULSANTE_ELIMINA, "bottone", "bottone-distruttivo", "bottone-con-icona");
        elimina.setGraphic(icona(ICONA_CESTINO, "icona-16", "tratto-bianco"));
        VBox scheda = scheda(LARGHEZZA_DIALOGO + 40, iconaModale(ICONA_CESTINO, "pericolo"),
                TITOLO_AMBITO, DESCRIZIONE_AMBITO, corpo, annulla, elimina);
        Stage finestra = creaModale(scheda, null);
        chiudiCon(finestra, scheda);
        annulla.setOnAction(e -> finestra.close());
        annulla.setCancelButton(true);
        elimina.setOnAction(e -> {
            scelta[0] = (AmbitoCancellazione) gruppo.getSelectedToggle().getUserData();
            finestra.close();
        });
        finestra.showAndWait();
        return scelta[0];
    }

    /**
     * @brief Mostra un errore con un titolo scelto da chi chiama.
     *
     * @pre `titolo != null && messaggio != null`
     *
     * @param[in] titolo Titolo del dialogo.
     * @param[in] messaggio Testo dell'errore.
     */
    static void errore(String titolo, String messaggio) {
        mostraInformazione(iconaModale(ICONA_ERRORE, "pericolo"), titolo, messaggio, null);
    }

    /**
     * @brief Mostra un avviso temporaneo di operazione riuscita, in basso a destra.
     *
     * Se la finestra principale non è ancora registrata non mostra nulla.
     *
     * @pre `titolo != null && testo != null`
     *
     * @param[in] titolo Titolo dell'avviso (es. "Aula aggiunta").
     * @param[in] testo Dettaglio dell'avviso.
     */
    static void avviso(String titolo, String testo) {
        avviso(titolo, testo, ICONA_SPUNTA, DURATA_AVVISO);
    }

    // ========================================== finestre modali del package

    /**
     * @brief Registra la finestra principale, proprietaria di tutti i modali.
     *
     * @pre `finestra != null && radice != null`; `radice` è la radice della
     *      scena della finestra.
     *
     * @param[in] finestra Finestra principale.
     * @param[in] radice Radice della finestra, su cui posare velo e avvisi.
     */
    static void registraFinestraPrincipale(Stage finestra, StackPane radice) {
        finestraPrincipale = finestra;
        radicePrincipale = radice;
        FINESTRE.remove(finestra);
        FINESTRE.addLast(finestra);
        seguiScalaSchermo(finestra);
    }

    /**
     * @brief Ricalcola l'impaginazione di una finestra quando passa su uno schermo con un'altra scala.
     *
     * JavaFX arrotonda posizioni e misure ai pixel dello schermo e conserva le
     * misure già calcolate. Se la finestra passa da uno schermo al 100% a uno
     * al 150% (o viceversa) restano gli arrotondamenti della scala precedente:
     * un testo che ci stava per una frazione di pixel viene troncato ("No…")
     * e le icone si spostano di un pixel. Al cambio di scala ogni nodo della
     * scena ricalcola quindi le proprie misure.
     *
     * Chiamarlo più volte sulla stessa finestra non ha altri effetti.
     *
     * @pre `finestra != null`
     *
     * @param[in,out] finestra Finestra da seguire.
     */
    static void seguiScalaSchermo(final Window finestra) {
        if (finestra.getProperties().putIfAbsent(SEGUE_SCALA, Boolean.TRUE) != null) {
            return;
        }
        finestra.renderScaleXProperty().addListener((o, prima, ora) -> ridisponi(finestra.getScene()));
        finestra.renderScaleYProperty().addListener((o, prima, ora) -> ridisponi(finestra.getScene()));
    }

    /**
     * @brief Chiede a tutti i nodi di una scena di ricalcolare misure e impaginazione.
     *
     * @param[in] scena Scena da ridisporre; può essere `null`.
     */
    private static void ridisponi(Scene scena) {
        if (scena == null) {
            return;
        }
        Deque<Node> daVisitare = new ArrayDeque<>();
        daVisitare.push(scena.getRoot());
        while (!daVisitare.isEmpty()) {
            Node nodo = daVisitare.pop();
            if (nodo instanceof Parent) {
                Parent genitore = (Parent) nodo;
                genitore.requestLayout();
                for (Node figlio : genitore.getChildrenUnmodifiable()) {
                    daVisitare.push(figlio);
                }
            }
        }
    }

    /**
     * @brief Crea una finestra modale senza bordi che contiene la scheda indicata.
     *
     * La finestra ha come proprietaria l'ultima finestra aperta (la principale
     * o un altro modale) e la blocca finché è aperta. Mentre un modale è aperto
     * sopra la finestra principale, questa è coperta da un velo scuro. Il tasto
     * Esc e la chiusura dal sistema eseguono `allAnnullamento`. La scheda si
     * può trascinare dall'intestazione.
     *
     * La finestra va creata a ogni apertura: la stessa scheda può essere
     * riusata, perché viene spostata nella nuova finestra.
     *
     * @pre `scheda != null`
     *
     * @param[in] scheda Contenuto del modale (stile `modale`).
     * @param[in] allAnnullamento Azione eseguita con Esc o con la chiusura dal
     *                            sistema; `null` per chiudere la finestra.
     * @return La finestra, non ancora mostrata.
     */
    static Stage creaModale(Region scheda, Runnable allAnnullamento) {
        final Stage finestra = new Stage(StageStyle.TRANSPARENT);
        Stage proprietaria = FINESTRE.peekFirst();
        if (proprietaria != null) {
            finestra.initOwner(proprietaria);
            finestra.initModality(Modality.WINDOW_MODAL);
        } else {
            finestra.initModality(Modality.APPLICATION_MODAL);
        }
        final boolean sullaPrincipale = proprietaria != null && proprietaria == finestraPrincipale;
        if (proprietaria != null && proprietaria.getTitle() != null) {
            finestra.setTitle(proprietaria.getTitle());
        }

        StackPane ombra = new StackPane(scheda);
        ombra.getStyleClass().add("ombra-modale");
        final StackPane ombraProprietaria = (!sullaPrincipale && proprietaria != null
                && proprietaria.getScene() != null
                && proprietaria.getScene().getRoot() instanceof StackPane)
                ? (StackPane) proprietaria.getScene().getRoot() : null;
        final Region veloModale;
        if (ombraProprietaria != null && !ombraProprietaria.getChildren().isEmpty()
                && ombraProprietaria.getChildren().get(0) instanceof Region) {
            Region schedaProprietaria = (Region) ombraProprietaria.getChildren().get(0);
            veloModale = new Region();
            veloModale.getStyleClass().add("velo");
            veloModale.maxWidthProperty().bind(schedaProprietaria.widthProperty());
            veloModale.maxHeightProperty().bind(schedaProprietaria.heightProperty());
            arrotonda(veloModale, 12);
        } else {
            veloModale = null;
        }
        Scene scena = new Scene(ombra);
        scena.setFill(Color.TRANSPARENT);
        scena.getStylesheets().add(foglioStile());
        finestra.setScene(scena);
        seguiScalaSchermo(finestra);

        final Runnable annulla = allAnnullamento != null ? allAnnullamento : finestra::close;
        scena.addEventHandler(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                e.consume();
                annulla.run();
            }
        });
        finestra.setOnCloseRequest(e -> {
            e.consume();
            annulla.run();
        });
        rendiTrascinabile(finestra, scheda);

        finestra.addEventHandler(WindowEvent.WINDOW_SHOWING, e -> {
            FINESTRE.remove(finestra);
            FINESTRE.addFirst(finestra);
            if (sullaPrincipale) {
                mostraVelo(true);
            } else if (veloModale != null && !ombraProprietaria.getChildren().contains(veloModale)) {
                ombraProprietaria.getChildren().add(veloModale);
            }
        });
        finestra.addEventHandler(WindowEvent.WINDOW_SHOWN, e -> {
            finestra.sizeToScene();
            Platform.runLater(() -> centra(finestra));
        });
        finestra.addEventHandler(WindowEvent.WINDOW_HIDDEN, e -> {
            FINESTRE.remove(finestra);
            if (sullaPrincipale) {
                mostraVelo(false);
            } else if (veloModale != null) {
                ombraProprietaria.getChildren().remove(veloModale);
            }
        });
        return finestra;
    }

    /**
     * @brief Invia in sottofondo le e-mail preparate da un gestore, senza bloccare l'Operatore.
     *
     * Il server SMTP è remoto e può impiegare fino a 10 secondi per
     * messaggio (NF18). L'operazione è già salvata (FI6.11): mentre le
     * e-mail partono l'Operatore può continuare a lavorare. In basso a destra
     * compare subito l'avviso "Invio e-mail in corso…" con i destinatari; al
     * termine è sostituito dall'avviso con l'esito (esitoInvio()).
     *
     * Gli invii sono eseguiti uno alla volta, nell'ordine in cui sono
     * chiesti, su un thread separato. Se l'Operatore chiude l'applicazione
     * mentre un invio è in corso, gli invii già chiesti sono completati prima
     * che il programma termini.
     *
     * Se l'invio è vuoto non mostra nulla.
     *
     * @pre `invio != null` e invia() non è ancora stato chiamato.
     *
     * @param[in] invio E-mail restituite dal gestore dopo il salvataggio.
     * @see #esitoInvio(EsitoInvio)
     * @see InvioPreparato#invia()
     */
    static void inviaInSottofondo(InvioPreparato invio) {
        if (invio.isVuoto()) {
            return;
        }
        inviaInSottofondo(invio.getDestinatari(), invio::invia);
    }

    /**
     * @brief Esegue in sottofondo un invio di e-mail, mostrando l'avviso "in corso" e poi quello con l'esito.
     *
     * Versione di inviaInSottofondo(InvioPreparato) per gli invii che non
     * seguono un salvataggio, come l'avviso di variazione della
     * strumentazione (UC16, UC18): `invio` è l'intera chiamata al gestore.
     *
     * Se `invio` solleva un'eccezione imprevista, l'avviso "in corso" è
     * sostituito da un avviso di errore che resta finché l'Operatore non lo
     * chiude.
     *
     * @pre Nessun parametro è `null`; `destinatari` non è vuota; `invio` non
     *      tocca l'interfaccia grafica.
     *
     * @param[in] destinatari Indirizzi da mostrare mentre l'invio è in corso.
     * @param[in] invio Invio da eseguire; restituisce l'esito.
     * @see #esitoInvio(EsitoInvio)
     */
    static void inviaInSottofondo(List<String> destinatari, final Callable<EsitoInvio> invio) {
        final Runnable togliInCorso = avvisoInvioInCorso(destinatari);
        CODA_POSTA.execute(() -> {
            EsitoInvio esito = null;
            Throwable errore = null;
            try {
                esito = invio.call();
            } catch (Exception | Error e) {
                errore = e;
            }
            final EsitoInvio risultato = esito;
            final Throwable causa = errore;
            sulThreadGrafico(() -> {
                togliInCorso.run();
                if (causa == null) {
                    esitoInvio(risultato);
                } else {
                    avvisoErroreInvio(causa);
                }
            });
        });
    }

    /**
     * @brief Mostra un errore imprevisto (eccezione non prevista dai contratti).
     *
     * @pre `causa != null`
     *
     * @param[in] causa Eccezione ricevuta.
     */
    static void erroreImprevisto(Throwable causa) {
        errore(ERRORE_IMPREVISTO + causa);
    }

    // ============================================ elementi grafici comuni

    /**
     * @brief Restituisce l'indirizzo del foglio di stile dell'applicazione.
     *
     * @return L'URL del file `stile.css`.
     */
    static String foglioStile() {
        return Dialoghi.class.getResource(FOGLIO_STILE).toExternalForm();
    }

    /**
     * @brief Crea un'icona lineare in un riquadro di dimensione fissa.
     *
     * @pre `percorso != null && dimensione != null`
     *
     * @param[in] percorso Dati del percorso SVG (viewBox 24).
     * @param[in] dimensione Classe di stile della dimensione (es. `icona-16`).
     * @param[in] classiTratto Classi di stile aggiuntive del tratto (colore, spessore).
     * @return Il riquadro con l'icona.
     */
    static StackPane icona(String percorso, String dimensione, String... classiTratto) {
        SVGPath tratto = new SVGPath();
        tratto.setContent(percorso);
        tratto.getStyleClass().add("tratto");
        tratto.getStyleClass().addAll(classiTratto);
        StackPane riquadro = new StackPane(tratto);
        riquadro.getStyleClass().add(dimensione);
        riquadro.setMouseTransparent(true);
        return riquadro;
    }

    /**
     * @brief Fa comparire il suggerimento delle icone (i) sia lasciandoci sopra il mouse sia con un clic.
     *
     * Il suggerimento standard di JavaFX (Tooltip) compare solo tenendo il
     * mouse fermo sul nodo, e il clic lo chiude subito: chi fa clic sulla (i)
     * non vede nulla. Per ogni icona con la classe `info` sotto la radice, il
     * suggerimento scritto nel file FXML è tolto dal meccanismo standard e
     * mostrato subito sotto l'icona, dopo una breve attesa del mouse oppure al
     * clic; sparisce quando il mouse esce dall'icona.
     *
     * @pre `radice != null`
     *
     * @param[in] radice Nodo che contiene le icone (i), anche in pannelli nascosti.
     */
    static void attivaInfo(Node radice) {
        for (Node nodo : radice.lookupAll("." + CLASSE_INFO)) {
            if (nodo instanceof Control && ((Control) nodo).getTooltip() != null) {
                collegaSuggerimento((Control) nodo);
            }
        }
    }

    /**
     * @brief Mostra il suggerimento di un'icona (i) al passaggio del mouse e al clic.
     *
     * @param[in,out] icona Icona con il suggerimento, che le viene tolto per gestirlo qui.
     */
    private static void collegaSuggerimento(final Control icona) {
        final Tooltip suggerimento = icona.getTooltip();
        icona.setTooltip(null);
        final PauseTransition attesa = new PauseTransition(RITARDO_SUGGERIMENTO);
        attesa.setOnFinished(e -> mostraSuggerimento(icona, suggerimento));
        icona.setOnMouseEntered(e -> attesa.playFromStart());
        icona.setOnMouseClicked(e -> {
            attesa.stop();
            mostraSuggerimento(icona, suggerimento);
        });
        icona.setOnMouseExited(e -> {
            attesa.stop();
            suggerimento.hide();
        });
    }

    /**
     * @brief Mostra il suggerimento sotto l'icona, allineato al suo bordo sinistro.
     *
     * @param[in] icona Icona a cui appartiene il suggerimento.
     * @param[in,out] suggerimento Suggerimento da mostrare.
     */
    private static void mostraSuggerimento(Control icona, Tooltip suggerimento) {
        Bounds limiti = icona.localToScreen(icona.getBoundsInLocal());
        if (limiti != null && !suggerimento.isShowing()) {
            suggerimento.show(icona, limiti.getMinX(), limiti.getMaxY() + DISTANZA_SUGGERIMENTO);
        }
    }

    /**
     * @brief Crea l'icona di una dotazione (16 px), come nelle tavole.
     *
     * @pre `dotazione != null`
     *
     * @param[in] dotazione Dotazione da disegnare.
     * @return Il riquadro con l'icona.
     */
    static StackPane iconaDotazione(Dotazione dotazione) {
        String percorso = ICONE_DOTAZIONI.get(dotazione.name());
        SVGPath tratto = new SVGPath();
        tratto.setContent(percorso != null ? percorso : ICONA_DOTAZIONE_GENERICA);
        tratto.getStyleClass().add("tratto-dotazione");
        StackPane riquadro = new StackPane(tratto);
        riquadro.getStyleClass().add("icona-16");
        riquadro.setMouseTransparent(true);
        return riquadro;
    }

    /**
     * @brief Ritaglia una regione con angoli arrotondati, così il contenuto non esce dal bordo.
     *
     * @pre `regione != null && raggio >= 0`
     *
     * @param[in,out] regione Regione da ritagliare.
     * @param[in] raggio Raggio degli angoli.
     */
    static void arrotonda(Region regione, double raggio) {
        Rectangle ritaglio = new Rectangle();
        ritaglio.setArcWidth(raggio * 2);
        ritaglio.setArcHeight(raggio * 2);
        ritaglio.widthProperty().bind(regione.widthProperty());
        ritaglio.heightProperty().bind(regione.heightProperty());
        regione.setClip(ritaglio);
    }

    /**
     * @brief Crea l'etichetta del codice di un'aula in un riquadrino grigio.
     *
     * @pre `codice != null`
     *
     * @param[in] codice Testo da mostrare.
     * @return L'etichetta.
     */
    static Label chipCodice(String codice) {
        Label chip = new Label(codice);
        chip.getStyleClass().add("chip-codice");
        chip.setMinWidth(Region.USE_PREF_SIZE);
        return chip;
    }

    /**
     * @brief Crea l'etichetta di un valore per le tabelle dei dialoghi.
     *
     * @pre `testo != null`
     *
     * @param[in] testo Testo da mostrare.
     * @param[in] classi Classi di stile aggiuntive.
     * @return L'etichetta.
     */
    static Label valore(String testo, String... classi) {
        Label etichetta = new Label(testo);
        etichetta.getStyleClass().addAll(classi);
        etichetta.setWrapText(true);
        return etichetta;
    }

    /**
     * @brief Scrive un testo con l'iniziale maiuscola (i motivi degli errori sono in minuscolo).
     *
     * @param[in] testo Testo da trasformare; può essere vuoto.
     * @return Il testo con il primo carattere maiuscolo.
     */
    static String conMaiuscola(String testo) {
        if (testo == null || testo.isEmpty()) {
            return testo;
        }
        return Character.toUpperCase(testo.charAt(0)) + testo.substring(1);
    }

    /**
     * @brief Crea un pulsante con le classi di stile indicate.
     *
     * @param[in] testo Testo del pulsante.
     * @param[in] classi Classi di stile.
     * @return Il pulsante.
     */
    static Button pulsante(String testo, String... classi) {
        Button bottone = new Button(testo);
        bottone.getStyleClass().setAll(classi);
        bottone.setMinWidth(Region.USE_PREF_SIZE);
        return bottone;
    }

    /**
     * @brief Mostra o nasconde un nodo, togliendolo anche dall'impaginazione quando è nascosto.
     *
     * @param[in,out] nodo Nodo da mostrare o nascondere.
     * @param[in] visibile `true` per mostrarlo.
     */
    static void mostra(Node nodo, boolean visibile) {
        nodo.setVisible(visibile);
        nodo.setManaged(visibile);
    }

    /**
     * @brief Restituisce la larghezza occupata dall'etichetta di un campo di una banda di ricerca.
     *
     * Le bande distribuiscono tra le caselle di testo solo lo spazio che
     * resta dopo le etichette, così un'etichetta non viene mai troncata.
     *
     * @pre Il primo figlio di `campo` è l'etichetta.
     *
     * @param[in] campo Riquadro del campo: etichetta seguita dalla casella.
     * @return La larghezza preferita dell'etichetta più i margini interni del riquadro.
     */
    static double larghezzaEtichetta(HBox campo) {
        Insets margini = campo.getInsets();
        return campo.getChildren().get(0).prefWidth(-1) + margini.getLeft() + margini.getRight();
    }

    /**
     * @brief Tiene disattivato il pulsante di conferma di un modulo di modifica finché i campi hanno i valori di partenza.
     *
     * I valori di partenza sono quelli dei campi al momento della chiamata:
     * va chiamato dopo aver scritto nel modulo i dati dell'elemento. Il
     * pulsante si attiva appena un campo cambia e torna disattivato se tutti
     * i campi riprendono il valore di partenza. I testi sono confrontati
     * senza gli spazi iniziali e finali, che il dominio non registra.
     *
     * @pre `conferma != null`; nessun valore è `null`.
     *
     * @param[in,out] conferma Pulsante "Salva modifiche" del modulo.
     * @param[in] valori Valori dei campi modificabili: testi, scelte, caselle.
     * @see #confermaSempre(Button)
     */
    static void confermaSoloConModifiche(Button conferma, final ObservableValue<?>... valori) {
        final Object[] partenza = new Object[valori.length];
        for (int i = 0; i < valori.length; i++) {
            partenza[i] = senzaSpazi(valori[i].getValue());
        }
        conferma.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            for (int i = 0; i < valori.length; i++) {
                if (!Objects.equals(partenza[i], senzaSpazi(valori[i].getValue()))) {
                    return false;
                }
            }
            return true;
        }, valori));
    }

    /**
     * @brief Lascia sempre attivo il pulsante di conferma di un modulo (moduli di inserimento).
     *
     * Annulla l'effetto di confermaSoloConModifiche(), perché lo stesso
     * modulo serve sia per inserire sia per modificare.
     *
     * @pre `conferma != null`
     *
     * @param[in,out] conferma Pulsante di conferma del modulo.
     * @see #confermaSoloConModifiche(Button, ObservableValue...)
     */
    static void confermaSempre(Button conferma) {
        conferma.disableProperty().unbind();
        conferma.setDisable(false);
    }

    /**
     * @brief Toglie gli spazi iniziali e finali da un testo; gli altri valori restano uguali.
     *
     * @param[in] valore Valore di un campo; può essere `null`.
     * @return Il testo senza spazi iniziali e finali, oppure `valore` se non è un testo.
     */
    private static Object senzaSpazi(Object valore) {
        return valore instanceof String ? ((String) valore).trim() : valore;
    }

    /**
     * @brief Segna un campo di un modulo come errato, oppure lo riporta allo stato normale (IU2.2).
     *
     * Con un motivo, il bordo del campo diventa rosso e sotto il campo compare
     * il motivo al posto del suggerimento, preceduto dall'icona di errore
     * allineata alla prima riga; senza motivo tutto torna normale.
     *
     * @param[in,out] campo Riquadro del campo (prende la classe `errore`).
     * @param[in,out] messaggio Etichetta sotto il campo che riporta il motivo.
     * @param[in,out] aiuto Suggerimento sotto il campo, nascosto durante l'errore; può essere `null`.
     * @param[in] motivo Motivo dell'errore, in minuscolo; `null` se il campo è valido.
     */
    static void segnaCampo(Region campo, Label messaggio, Node aiuto, String motivo) {
        boolean errore = motivo != null;
        campo.getStyleClass().remove(CLASSE_ERRORE);
        if (errore) {
            campo.getStyleClass().add(CLASSE_ERRORE);
            messaggio.setText(conMaiuscola(motivo));
            if (messaggio.getGraphic() == null) {
                StackPane icona = icona(ICONA_ERRORE, "icona-13", "tratto-rosso");
                allineaAllaPrimaRiga(icona, messaggio);
                messaggio.setGraphic(icona);
            }
        }
        mostra(messaggio, errore);
        if (aiuto != null) {
            mostra(aiuto, !errore);
        }
    }

    /**
     * @brief Tiene l'icona di un'etichetta all'altezza della prima riga del testo, anche quando il testo va a capo.
     *
     * Un'etichetta (Label) centra l'icona sull'intero testo: con due righe
     * l'icona resterebbe a metà tra le due. Lo spostamento verticale
     * dell'icona segue l'altezza dell'etichetta e la riporta sulla prima riga;
     * vi si aggiunge la correzione ottica SPOSTAMENTO_OTTICO_ICONA.
     *
     * @param[in,out] icona Icona dell'etichetta.
     * @param[in] etichetta Etichetta con il testo, anche su più righe.
     */
    private static void allineaAllaPrimaRiga(Node icona, final Label etichetta) {
        icona.translateYProperty().bind(Bindings.createDoubleBinding(() -> {
            Text riga = new Text(PROVA_RIGA);
            riga.setFont(etichetta.getFont());
            double altezzaRiga = riga.getLayoutBounds().getHeight();
            double altezzaTesto = etichetta.getHeight() - etichetta.snappedTopInset()
                    - etichetta.snappedBottomInset();
            long righe = Math.max(1, Math.round(altezzaTesto / altezzaRiga));
            return SPOSTAMENTO_OTTICO_ICONA - (righe - 1) * altezzaRiga / 2;
        }, etichetta.heightProperty(), etichetta.fontProperty()));
    }

    /**
     * @brief Compone il testo del riquadro d'errore di un modulo.
     *
     * Con un solo campo errato riporta "Etichetta: motivo." (IU2.2); con più
     * campi invita a correggere quelli evidenziati.
     *
     * @pre `errori` non è vuota.
     *
     * @param[in] errori Campi errati e motivi, come in DatiNonValidiException.
     * @param[in] etichette Etichette visibili dei campi, per nome del campo.
     * @return Il testo.
     */
    static String testoErrori(Map<String, String> errori, Map<String, String> etichette) {
        if (errori.size() == 1) {
            Map.Entry<String, String> errore = errori.entrySet().iterator().next();
            return etichetta(errore.getKey(), etichette) + ": " + errore.getValue() + ".";
        }
        return PREFISSO_CORREGGI + errori.size() + SUFFISSO_CORREGGI;
    }

    /**
     * @brief Restituisce l'etichetta visibile di un campo (es. `oraInizio` -> "Ora di inizio").
     *
     * @param[in] campo Nome del campo usato dal dominio.
     * @param[in] etichette Etichette visibili dei campi, per nome del campo.
     * @return L'etichetta, oppure il nome con l'iniziale maiuscola se non è tra le etichette.
     */
    static String etichetta(String campo, Map<String, String> etichette) {
        String testo = etichette.get(campo);
        return testo != null ? testo : conMaiuscola(campo);
    }

    /**
     * @brief Restituisce il nome breve del giorno della settimana (es. "Lun").
     *
     * @pre `data != null`
     *
     * @param[in] data Giorno.
     * @return Il nome breve, in italiano, con l'iniziale maiuscola.
     */
    static String giornoBreve(LocalDate data) {
        return conMaiuscola(data.getDayOfWeek().getDisplayName(TextStyle.SHORT, ITALIANO));
    }

    /**
     * @brief Restituisce il nome intero del giorno della settimana (es. "Lunedì").
     *
     * @pre `data != null`
     *
     * @param[in] data Giorno.
     * @return Il nome, in italiano, con l'iniziale maiuscola.
     */
    static String giorno(LocalDate data) {
        return conMaiuscola(data.getDayOfWeek().getDisplayName(TextStyle.FULL, ITALIANO));
    }

    /**
     * @brief Scrive la fascia oraria di un intervallo (es. "09:00–11:00").
     *
     * @pre `intervallo != null`
     *
     * @param[in] intervallo Intervallo da scrivere.
     * @return Ora di inizio e ora di fine nel formato hh:mm (IU1.9).
     */
    static String orario(Intervallo intervallo) {
        return Formati.ora(intervallo.getOraInizio()) + TRATTINO_ORARIO + Formati.ora(intervallo.getOraFine());
    }

    /**
     * @brief Disegna la strumentazione di un'aula: un'icona per dotazione presente, un punto per quella assente.
     *
     * Ogni dotazione occupa sempre lo stesso posto, così le colonne restano
     * allineate tra le righe; il suggerimento dice il nome della dotazione.
     *
     * @pre `presenti != null`
     *
     * @param[in] presenti Dotazioni dell'aula.
     * @return La fila di icone.
     */
    static HBox iconeStrumentazione(Set<Dotazione> presenti) {
        HBox icone = new HBox(10);
        icone.setAlignment(Pos.CENTER_LEFT);
        for (Dotazione dotazione : Dotazione.values()) {
            StackPane posto = new StackPane();
            posto.getStyleClass().add("icona-16");
            String etichetta = dotazione.getEtichetta();
            if (presenti.contains(dotazione)) {
                posto.getChildren().add(iconaDotazione(dotazione));
                Tooltip.install(posto, new Tooltip(etichetta));
            } else {
                Circle punto = new Circle(2);
                punto.getStyleClass().add("punto-assente");
                posto.getChildren().add(punto);
                Tooltip.install(posto, new Tooltip(SENZA + etichetta.toLowerCase()));
            }
            icone.getChildren().add(posto);
        }
        return icone;
    }

    /**
     * @brief Imposta come sono scritte le voci di un elenco di scelta.
     *
     * La voce `null` (es. "Tutte le aule") è scritta con `testoNullo`; se
     * `testoNullo` è `null`, a elenco vuoto compare in grigio il testo
     * segnaposto dell'elenco.
     *
     * @pre `elenco != null && testo != null`
     *
     * @tparam T Tipo delle voci.
     * @param[in,out] elenco Elenco da impostare.
     * @param[in] testo Funzione che scrive una voce non `null`.
     * @param[in] testoNullo Testo della voce `null`; può essere `null`.
     */
    static <T> void descriviScelte(final ComboBox<T> elenco, final Function<T, String> testo,
            final String testoNullo) {
        elenco.setCellFactory(l -> new ListCell<T>() {
            @Override
            protected void updateItem(T voce, boolean vuota) {
                super.updateItem(voce, vuota);
                setText(vuota ? null : (voce == null ? testoNullo : testo.apply(voce)));
            }
        });
        elenco.setButtonCell(new ListCell<T>() {
            @Override
            protected void updateItem(T voce, boolean vuota) {
                super.updateItem(voce, vuota);
                getStyleClass().remove(CLASSE_SEGNAPOSTO);
                if (voce != null && !vuota) {
                    setText(testo.apply(voce));
                } else if (testoNullo != null) {
                    setText(testoNullo);
                } else {
                    setText(elenco.getPromptText());
                    getStyleClass().add(CLASSE_SEGNAPOSTO);
                }
            }
        });
    }

    /**
     * @brief Imposta un selettore di data perché scriva e legga le date nel formato gg/mm/aaaa (IU1.9).
     *
     * Le barre della data si scrivono da sole mentre l'Operatore digita
     * (InserimentoRapido#guidaData(DatePicker)). Il calendario non mostra la
     * colonna dei numeri della settimana, che la lingua italiana attiverebbe.
     *
     * @pre `selettore != null`
     *
     * @param[in,out] selettore Selettore da impostare.
     */
    static void impostaData(DatePicker selettore) {
        selettore.setShowWeekNumbers(false);
        InserimentoRapido.guidaData(selettore);
        selettore.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate data) {
                return data == null ? "" : Formati.data(data);
            }

            @Override
            public LocalDate fromString(String testo) {
                return leggiData(testo);
            }
        });
        selettore.setPromptText(SEGNAPOSTO_DATA);
    }

    /**
     * @brief Legge la data scritta in un selettore, anche se l'Operatore non ha ancora confermato il testo.
     *
     * @pre `selettore != null`
     *
     * @param[in] selettore Selettore da leggere.
     * @return La data, oppure `null` se il testo è vuoto o non è una data valida.
     */
    static LocalDate leggiData(DatePicker selettore) {
        return leggiData(selettore.getEditor().getText());
    }

    /**
     * @brief Dice se il testo di un selettore di data è scritto ma non è una data valida.
     *
     * @pre `selettore != null`
     *
     * @param[in] selettore Selettore da controllare.
     * @return `true` se il testo non è vuoto e non è una data nel formato gg/mm/aaaa.
     */
    static boolean dataNonValida(DatePicker selettore) {
        String testo = selettore.getEditor().getText();
        return testo != null && !testo.trim().isEmpty() && leggiData(testo) == null;
    }

    /**
     * @brief Legge una data nel formato gg/mm/aaaa (sono ammessi giorno e mese di una cifra).
     *
     * @param[in] testo Testo da leggere; può essere `null`.
     * @return La data, oppure `null` se il testo è vuoto o non è una data valida.
     */
    private static LocalDate leggiData(String testo) {
        if (testo == null || testo.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(testo.trim(), LETTURA_DATA);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    // ======================================================= parti private

    /**
     * @brief Prepara la tabella dei disegni delle dotazioni (viewBox 16).
     *
     * @return Mappa non modificabile: nome del valore -> percorso SVG.
     */
    private static Map<String, String> creaIconeDotazioni() {
        Map<String, String> icone = new HashMap<>();
        icone.put("PROIETTORE", "M3 4.5h10a1.5 1.5 0 0 1 1.5 1.5v4a1.5 1.5 0 0 1-1.5 1.5H3"
                + "A1.5 1.5 0 0 1 1.5 10V6A1.5 1.5 0 0 1 3 4.5zM8.7 8a1.8 1.8 0 1 0 3.6 0"
                + "a1.8 1.8 0 1 0 -3.6 0M4 8h2.5M4 11.5v2M12 11.5v2");
        icone.put("PRESE_ELETTRICHE", "M5.5 1.5v3.5M10.5 1.5v3.5M3.5 5h9v2.5a4.5 4.5 0 0 1-9 0z"
                + "M8 12v2.5");
        icone.put("COMPUTER", "M2.7 2.5h10.6a1.2 1.2 0 0 1 1.2 1.2v6.1a1.2 1.2 0 0 1-1.2 1.2H2.7"
                + "a1.2 1.2 0 0 1-1.2-1.2V3.7a1.2 1.2 0 0 1 1.2-1.2zM6 14h4M8 11v3");
        icone.put("LAVAGNA_INTERATTIVA", "M2.5 1.5h11a1 1 0 0 1 1 1v7a1 1 0 0 1-1 1h-11"
                + "a1 1 0 0 1-1-1v-7a1 1 0 0 1 1-1zM4.5 7.5l2-2 2 2 3-3M5 14.5l1.5-4M11 14.5l-1.5-4");
        icone.put("IMPIANTO_AUDIO", "M2 6h2.5L8 3v10L4.5 10H2zM10.5 5.5a3.5 3.5 0 0 1 0 5"
                + "M12.5 3.5a6.5 6.5 0 0 1 0 9");
        return Collections.unmodifiableMap(icone);
    }

    /**
     * @brief Crea il riquadro colorato con l'icona dell'intestazione di un modale.
     *
     * @param[in] percorso Icona (viewBox 24).
     * @param[in] variante Classe di stile del colore (`pericolo`, `attenzione`) o `null`.
     * @return Il riquadro.
     */
    static StackPane iconaModale(String percorso, String variante) {
        StackPane riquadro = new StackPane(icona(percorso, "icona-18"));
        riquadro.getStyleClass().add("icona-modale");
        if (variante != null) {
            riquadro.getStyleClass().add(variante);
        }
        return riquadro;
    }

    /**
     * @brief Costruisce la scheda di un dialogo: intestazione, corpo e piede con i pulsanti.
     *
     * Il pulsante × dell'intestazione ha l'identificativo `chiudiScheda`.
     *
     * @param[in] larghezza Larghezza della scheda.
     * @param[in] iconaModale Riquadro con l'icona dell'intestazione.
     * @param[in] titolo Titolo.
     * @param[in] descrizione Testo sotto il titolo; può essere `null`.
     * @param[in] corpo Contenuto tra intestazione e piede; può essere `null`.
     * @param[in] pulsanti Pulsanti del piede, da sinistra a destra.
     * @return La scheda.
     */
    private static VBox scheda(double larghezza, StackPane iconaModale, String titolo,
            String descrizione, Node corpo, Button... pulsanti) {
        Label etichettaTitolo = new Label(titolo);
        etichettaTitolo.getStyleClass().add("titolo-modale");
        etichettaTitolo.setWrapText(true);
        VBox testi = new VBox(4, etichettaTitolo);
        if (descrizione != null) {
            Label etichettaDescrizione = new Label(descrizione);
            etichettaDescrizione.getStyleClass().add("descrizione-modale");
            etichettaDescrizione.setWrapText(true);
            testi.getChildren().add(etichettaDescrizione);
        }
        HBox.setHgrow(testi, Priority.ALWAYS);
        testi.setMinWidth(0);

        Button chiudi = new Button();
        chiudi.setId("chiudiScheda");
        chiudi.getStyleClass().setAll("bottone-icona");
        chiudi.setGraphic(icona(ICONA_CHIUDI, "icona-16", "tratto-spesso"));
        chiudi.setAccessibleText(TESTO_CHIUDI);
        chiudi.setFocusTraversable(false);

        HBox intestazione = new HBox(iconaModale, testi, chiudi);
        intestazione.getStyleClass().add("intestazione-modale");

        VBox scheda = new VBox(intestazione);
        scheda.getStyleClass().add("modale");
        scheda.setPrefWidth(larghezza);
        scheda.setMaxWidth(larghezza);
        if (corpo != null) {
            VBox contenitore = new VBox(corpo);
            contenitore.getStyleClass().add("corpo-modale");
            scheda.getChildren().add(contenitore);
        }
        HBox piede = new HBox(pulsanti);
        piede.getStyleClass().add("piede-modale");
        scheda.getChildren().add(piede);
        return scheda;
    }

    /**
     * @brief Collega il pulsante × di una scheda alla chiusura della finestra.
     *
     * @param[in] finestra Finestra che contiene la scheda.
     * @param[in] scheda Scheda costruita con scheda().
     */
    private static void chiudiCon(final Stage finestra, VBox scheda) {
        Node chiudi = scheda.lookup("#chiudiScheda");
        if (chiudi instanceof Button) {
            ((Button) chiudi).setOnAction(e -> finestra.close());
        }
    }

    /**
     * @brief Mostra un dialogo informativo con il solo pulsante "Ho capito".
     *
     * @param[in] iconaModale Riquadro con l'icona.
     * @param[in] titolo Titolo.
     * @param[in] descrizione Descrizione; può essere `null`.
     * @param[in] corpo Contenuto; può essere `null`.
     */
    private static void mostraInformazione(StackPane iconaModale, String titolo, String descrizione,
            Node corpo) {
        Button ok = pulsante(PULSANTE_HO_CAPITO, "bottone", "bottone-primario");
        ok.setDefaultButton(true);
        VBox scheda = scheda(LARGHEZZA_DIALOGO, iconaModale, titolo, descrizione, corpo, ok);
        Stage finestra = creaModale(scheda, null);
        chiudiCon(finestra, scheda);
        ok.setOnAction(e -> finestra.close());
        finestra.setOnShown(e -> ok.requestFocus());
        finestra.showAndWait();
    }

    /**
     * @brief Costruisce la tabellina etichetta | valore dei dialoghi (`<dl>` delle tavole).
     *
     * @param[in] dati Righe da mostrare.
     * @param[in] prenotazioni Testo dell'ultima riga "Prenotazioni", o `null` per ometterla.
     * @param[in] evidenza `true` per evidenziare in ambra l'ultima riga.
     * @return La tabella.
     */
    private static VBox tabellaDati(Map<String, Node> dati, String prenotazioni, boolean evidenza) {
        VBox tabella = new VBox();
        tabella.getStyleClass().add("tabella-dati");
        Iterator<Map.Entry<String, Node>> voci = dati.entrySet().iterator();
        while (voci.hasNext()) {
            Map.Entry<String, Node> voce = voci.next();
            boolean ultima = !voci.hasNext() && prenotazioni == null;
            tabella.getChildren().add(rigaDati(voce.getKey(), voce.getValue(), ultima));
        }
        if (prenotazioni != null) {
            Circle pallino = new Circle(4);
            pallino.getStyleClass().add("pallino-ambra");
            Label numero = valore(prenotazioni, "valore-avviso");
            HBox valore = new HBox(8, pallino, numero);
            valore.setAlignment(Pos.CENTER_LEFT);
            HBox riga = rigaDati(ETICHETTA_PRENOTAZIONI, valore, true);
            if (evidenza) {
                riga.getStyleClass().add("evidenza-avviso");
            }
            tabella.getChildren().add(riga);
        }
        arrotonda(tabella, 8);
        return tabella;
    }

    /**
     * @brief Costruisce una riga della tabellina dei dialoghi.
     *
     * @param[in] chiave Etichetta della riga.
     * @param[in] contenuto Valore della riga.
     * @param[in] ultima `true` se è l'ultima riga (senza bordo inferiore).
     * @return La riga.
     */
    private static HBox rigaDati(String chiave, Node contenuto, boolean ultima) {
        Label etichetta = new Label(chiave);
        StackPane cellaChiave = new StackPane(etichetta);
        StackPane.setAlignment(etichetta, Pos.CENTER_LEFT);
        cellaChiave.getStyleClass().add("chiave-dati");
        HBox cellaValore = new HBox(contenuto);
        cellaValore.getStyleClass().add("valore-dati");
        HBox.setHgrow(cellaValore, Priority.ALWAYS);
        HBox riga = new HBox(cellaChiave, cellaValore);
        riga.getStyleClass().add("riga-dati");
        if (ultima) {
            riga.getStyleClass().add("ultima");
        }
        return riga;
    }

    /**
     * @brief Crea una nota con l'icona (i) e il testo indicato.
     *
     * @param[in] testo Testo della nota.
     * @return La nota.
     */
    private static HBox nota(String testo) {
        Label etichetta = valore(testo);
        HBox nota = new HBox(8, icona(ICONA_INFO, "icona-14", "tratto-spesso", "tratto-grigio"), etichetta);
        nota.getStyleClass().add("nota");
        return nota;
    }

    /**
     * @brief Crea una delle opzioni a scelta del dialogo IU4.2.
     *
     * @param[in] gruppo Gruppo delle opzioni.
     * @param[in] titolo Testo dell'opzione.
     * @param[in] spiegazione Spiegazione sotto il testo.
     * @param[in] valore Scelta corrispondente.
     * @return Il riquadro dell'opzione, che si seleziona con un clic.
     */
    private static VBox opzione(ToggleGroup gruppo, String titolo, String spiegazione,
            AmbitoCancellazione valore) {
        final RadioButton radio = new RadioButton();
        radio.setToggleGroup(gruppo);
        radio.setUserData(valore);
        Label etichettaTitolo = new Label(titolo);
        etichettaTitolo.getStyleClass().add("titolo-opzione");
        Label etichettaSpiegazione = new Label(spiegazione);
        etichettaSpiegazione.getStyleClass().add("testo-opzione");
        VBox testi = new VBox(2, etichettaTitolo, etichettaSpiegazione);
        HBox riga = new HBox(12, radio, testi);
        riga.setAlignment(Pos.TOP_LEFT);
        final VBox riquadro = new VBox(riga);
        riquadro.getStyleClass().add("opzione-scelta");
        riquadro.setOnMouseClicked(e -> radio.setSelected(true));
        radio.selectedProperty().addListener((o, prima, ora) -> {
            if (ora) {
                riquadro.getStyleClass().add("selezionata");
            } else {
                riquadro.getStyleClass().remove("selezionata");
            }
        });
        return riquadro;
    }

    /**
     * @brief Mostra un avviso temporaneo con l'icona e la durata indicate.
     *
     * @param[in] titolo Titolo dell'avviso.
     * @param[in] testo Dettaglio dell'avviso.
     * @param[in] percorsoIcona Icona (viewBox 24).
     * @param[in] durata Tempo dopo il quale l'avviso scompare.
     */
    private static void avviso(String titolo, String testo, String percorsoIcona, Duration durata) {
        String classe = percorsoIcona.equals(ICONA_POSTA) ? "posta" : null;
        mostraAvviso(simboloAvviso(percorsoIcona, classe), titolo,
                Collections.<Node>singletonList(testoAvviso(testo)), durata);
    }

    /**
     * @brief Mostra l'avviso "Invio e-mail in corso…" con i destinatari, finché non viene tolto.
     *
     * @param[in] destinatari Indirizzi a cui si sta scrivendo.
     * @return L'azione che toglie l'avviso; non fa nulla se l'avviso è già
     *         stato chiuso dall'Operatore.
     */
    private static Runnable avvisoInvioInCorso(List<String> destinatari) {
        ProgressIndicator rotella = new ProgressIndicator();
        // dimensione fissa: altrimenti la riga la allarga per far posto al testo
        rotella.setMinSize(20, 20);
        rotella.setPrefSize(20, 20);
        rotella.setMaxSize(20, 20);
        StackPane simbolo = new StackPane(rotella);
        simbolo.getStyleClass().addAll("toast-icona", "in-corso");
        List<Node> righe = new ArrayList<>();
        righe.add(testoAvviso(PREFISSO_DESTINATARI + String.join(", ", destinatari)));
        righe.add(testoAvviso(TESTO_INVIO_IN_CORSO));
        return mostraAvviso(simbolo, TITOLO_INVIO_IN_CORSO, righe, null);
    }

    /**
     * @brief Mostra l'avviso di un invio interrotto da un errore imprevisto; resta finché l'Operatore non lo chiude.
     *
     * @param[in] causa Eccezione sollevata durante l'invio.
     */
    private static void avvisoErroreInvio(Throwable causa) {
        List<Node> righe = Collections.<Node>singletonList(
                testoAvviso(DESCRIZIONE_ERRORE_INVIO + causa));
        mostraAvviso(simboloAvviso(ICONA_POSTA, "errore"), TITOLO_INVIO_FALLITO, righe, null);
    }

    /**
     * @brief Crea il simbolo tondo a sinistra di un avviso.
     *
     * @param[in] percorsoIcona Icona (viewBox 24).
     * @param[in] classe Classe di stile del colore (`posta`, `attenzione`,
     *                   `errore`); `null` per il verde delle operazioni riuscite.
     * @return Il simbolo.
     */
    private static StackPane simboloAvviso(String percorsoIcona, String classe) {
        StackPane simbolo = new StackPane(icona(percorsoIcona, "icona-14"));
        simbolo.getStyleClass().add("toast-icona");
        if (classe != null) {
            simbolo.getStyleClass().add(classe);
        }
        return simbolo;
    }

    /**
     * @brief Crea una riga di testo di un avviso, che va a capo se serve.
     *
     * @param[in] testo Testo della riga.
     * @param[in] classi Classi di stile aggiuntive.
     * @return L'etichetta.
     */
    private static Label testoAvviso(String testo, String... classi) {
        Label etichetta = new Label(testo);
        etichetta.getStyleClass().add("toast-testo");
        etichetta.getStyleClass().addAll(classi);
        etichetta.setWrapText(true);
        return etichetta;
    }

    /**
     * @brief Esegue un'azione sul thread dell'interfaccia grafica.
     *
     * Se l'applicazione è già stata chiusa non esegue nulla: un invio
     * terminato dopo la chiusura non ha più nulla da mostrare.
     *
     * @param[in] azione Azione da eseguire.
     */
    private static void sulThreadGrafico(Runnable azione) {
        try {
            Platform.runLater(azione);
        } catch (IllegalStateException chiusa) {
            // interfaccia grafica già terminata: l'esito non si può più mostrare
        }
    }

    /**
     * @brief Mostra un avviso in basso a destra, sopra gli altri.
     *
     * Se la finestra principale non è ancora registrata non mostra nulla.
     * L'avviso si chiude con la ×; con una durata scompare anche da solo,
     * ma non mentre il mouse ci passa sopra.
     *
     * @param[in] simbolo Simbolo tondo a sinistra.
     * @param[in] titolo Titolo dell'avviso.
     * @param[in] righe Righe di testo sotto il titolo.
     * @param[in] durata Tempo dopo il quale l'avviso scompare; `null` perché
     *                   resti finché non viene chiuso.
     * @return L'azione che toglie l'avviso; chiamarla più volte non ha altri effetti.
     */
    private static Runnable mostraAvviso(Node simbolo, String titolo, List<Node> righe,
            Duration durata) {
        if (radicePrincipale == null) {
            return () -> { };
        }
        if (stratoAvvisi == null) {
            stratoAvvisi = new VBox();
            stratoAvvisi.getStyleClass().add("strato-avvisi");
            stratoAvvisi.setPickOnBounds(false);
            stratoAvvisi.setAlignment(Pos.BOTTOM_RIGHT);
            stratoAvvisi.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
            StackPane.setAlignment(stratoAvvisi, Pos.BOTTOM_RIGHT);
            radicePrincipale.getChildren().add(stratoAvvisi);
        }
        stratoAvvisi.toFront();

        Label etichettaTitolo = new Label(titolo);
        etichettaTitolo.getStyleClass().add("toast-titolo");
        etichettaTitolo.setWrapText(true);
        VBox testi = new VBox(2, etichettaTitolo);
        testi.getChildren().addAll(righe);
        HBox.setHgrow(testi, Priority.ALWAYS);
        testi.setMinWidth(0);
        Button chiudi = new Button();
        chiudi.getStyleClass().setAll("bottone-icona");
        chiudi.setPrefSize(26, 26);
        chiudi.setMinSize(26, 26);
        chiudi.setMaxSize(26, 26);
        chiudi.setGraphic(icona(ICONA_CHIUDI, "icona-14", "tratto-spesso", "tratto-grigio"));
        chiudi.setFocusTraversable(false);
        final HBox toast = new HBox(simbolo, testi, chiudi);
        toast.getStyleClass().add("toast");
        stratoAvvisi.getChildren().add(toast);

        final PauseTransition attesa = durata != null ? new PauseTransition(durata) : null;
        final boolean[] tolto = {false};
        final Runnable togli = () -> {
            if (tolto[0]) {
                return;
            }
            tolto[0] = true;
            if (attesa != null) {
                attesa.stop();
            }
            FadeTransition dissolvenza = new FadeTransition(DISSOLVENZA, toast);
            dissolvenza.setToValue(0);
            dissolvenza.setOnFinished(e -> stratoAvvisi.getChildren().remove(toast));
            dissolvenza.play();
        };
        chiudi.setOnAction(e -> togli.run());
        if (attesa != null) {
            attesa.setOnFinished(e -> togli.run());
            toast.setOnMouseEntered(e -> attesa.pause());
            toast.setOnMouseExited(e -> attesa.play());
            attesa.play();
        }
        return togli;
    }

    /**
     * @brief Mostra o toglie il velo scuro sulla finestra principale.
     *
     * @param[in] visibile `true` all'apertura di un modale, `false` alla chiusura.
     */
    private static void mostraVelo(boolean visibile) {
        if (radicePrincipale == null) {
            return;
        }
        modaliSullaPrincipale += visibile ? 1 : -1;
        if (modaliSullaPrincipale < 0) {
            modaliSullaPrincipale = 0;
        }
        if (velo == null) {
            velo = new Region();
            velo.getStyleClass().add("velo");
            velo.setManaged(true);
        }
        if (modaliSullaPrincipale > 0 && !radicePrincipale.getChildren().contains(velo)) {
            radicePrincipale.getChildren().add(velo);
            if (stratoAvvisi != null) {
                stratoAvvisi.toFront();
            }
        } else if (modaliSullaPrincipale == 0) {
            radicePrincipale.getChildren().remove(velo);
        }
    }

    /**
     * @brief Posiziona un modale al centro della sua proprietaria (o dello schermo).
     *
     * @param[in] finestra Modale appena mostrato.
     */
    private static void centra(Stage finestra) {
        Window proprietaria = finestra.getOwner();
        if (proprietaria == null
                || Double.isNaN(finestra.getWidth())
                || Double.isNaN(finestra.getHeight())) {
            finestra.centerOnScreen();
            return;
        }
        finestra.setX(proprietaria.getX() + (proprietaria.getWidth() - finestra.getWidth()) / 2);
        finestra.setY(proprietaria.getY() + (proprietaria.getHeight() - finestra.getHeight()) / 2);
    }

    /**
     * @brief Permette di spostare un modale trascinandone l'intestazione.
     *
     * @param[in] finestra Modale da spostare.
     * @param[in] scheda Scheda del modale.
     */
    private static void rendiTrascinabile(final Stage finestra, Region scheda) {
        final Node maniglia = scheda.lookup(".intestazione-modale");
        if (maniglia == null) {
            return;
        }
        final double[] inizio = new double[2];
        maniglia.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            inizio[0] = e.getScreenX() - finestra.getX();
            inizio[1] = e.getScreenY() - finestra.getY();
        });
        maniglia.addEventHandler(MouseEvent.MOUSE_DRAGGED, e -> {
            finestra.setX(e.getScreenX() - inizio[0]);
            finestra.setY(e.getScreenY() - inizio[1]);
        });
    }
}
