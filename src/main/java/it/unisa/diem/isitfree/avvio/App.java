/**
 * @file App.java
 * @brief Definisce la classe App, punto di ingresso dell'applicazione.
 * @author Martina Magliulo
 * @date 13 dicembre 2026
 * @version 1.3
 */
package it.unisa.diem.isitfree.avvio;

import it.unisa.diem.isitfree.configurazione.Configurazione;
import it.unisa.diem.isitfree.dominio.Archivio;
import it.unisa.diem.isitfree.dominio.Edificio;
import it.unisa.diem.isitfree.gui.FinestraPrincipaleController;
import it.unisa.diem.isitfree.notifiche.CompositoreMessaggi;
import it.unisa.diem.isitfree.notifiche.ServizioNotifiche;
import it.unisa.diem.isitfree.notifiche.smtp.PostaSmtp;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import it.unisa.diem.isitfree.persistenza.jdbc.Database;
import it.unisa.diem.isitfree.persistenza.jdbc.DepositoAuleJdbc;
import it.unisa.diem.isitfree.persistenza.jdbc.DepositoDocentiJdbc;
import it.unisa.diem.isitfree.persistenza.jdbc.DepositoEdificiJdbc;
import it.unisa.diem.isitfree.persistenza.jdbc.DepositoPrenotazioniJdbc;
import it.unisa.diem.isitfree.servizi.CaricatoreArchivio;
import it.unisa.diem.isitfree.servizi.GestoreAule;
import it.unisa.diem.isitfree.servizi.GestoreDocenti;
import it.unisa.diem.isitfree.servizi.GestorePrenotazioni;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Clock;
import java.util.List;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * @brief Punto di ingresso dell'applicazione e radice di composizione (UC14).
 *
 * È l'unica classe che crea gli oggetti concreti e li collega tra loro, e
 * l'unica che nomina le classi dei meccanismi (JDBC e SMTP). Non contiene
 * altra logica.
 *
 * All'avvio:
 * -# legge it.unisa.diem.isitfree.configurazione.Configurazione dal file
 *    `configurazione.properties`, cercato nella cartella da cui è avviata
 *    l'applicazione;
 * -# crea `Database`, i tre depositi JDBC e `PostaSmtp` con i parametri letti;
 * -# prepara lo schema e carica l'archivio con `CaricatoreArchivio`;
 * -# crea `ServizioNotifiche` e i tre gestori, passando a ciascuno archivio,
 *    deposito e orologio di sistema;
 * -# apre la finestra principale e le passa i gestori.
 *
 * Se la configurazione non è leggibile o il database non è raggiungibile, i
 * gestori non vengono creati e la finestra mostra solo l'errore (FI5.5, FI5.7).
 *
 * Fa parte dell'interfaccia grafica e non è soggetta a test automatici (NF2).
 *
 * @see it.unisa.diem.isitfree.configurazione.Configurazione
 * @see it.unisa.diem.isitfree.gui.FinestraPrincipaleController
 * @see it.unisa.diem.isitfree.servizi.CaricatoreArchivio
 * @see it.unisa.diem.isitfree.persistenza.jdbc.Database
 * @see it.unisa.diem.isitfree.notifiche.smtp.PostaSmtp
 */
public class App extends Application {

    /** Nome del file di configurazione, cercato nella cartella di avvio. */
    private static final String FILE_CONFIGURAZIONE = "configurazione.properties";

    /** @brief File FXML della finestra principale. */
    private static final String FXML_FINESTRA = "/it/unisa/diem/isitfree/gui/FinestraPrincipale.fxml";

    /** @brief Titolo della finestra principale. */
    private static final String TITOLO = "IsItFree? – Uni Room Booking";

    /** @brief Percorso delle icone della finestra (il simbolo del logo), con la misura in pixel al posto di `%d`. */
    private static final String ICONA = "/it/unisa/diem/isitfree/gui/logo/simbolo-%d.png";

    /** @brief Misure dell'icona in pixel: il sistema operativo sceglie la più adatta. */
    private static final int[] MISURE_ICONA = {16, 24, 32, 48, 64, 128, 256};

    /** @brief Larghezza minima della finestra principale. */
    private static final double LARGHEZZA_MINIMA = 1100;

    /** @brief Altezza minima della finestra principale. */
    private static final double ALTEZZA_MINIMA = 700;

    /** @brief Spiegazione mostrata quando il file di configurazione non esiste (UC14). */
    private static final String CONFIGURAZIONE_ASSENTE = "Il file di configurazione \"%s\" non è stato "
            + "trovato nella cartella %s. Copia \"configurazione-esempio.properties\" con il nome "
            + "\"%s\" e inserisci i dati del database e del server di posta, oppure esegui "
            + "scripts/db-locale.ps1 per preparare un database locale.";

    /** @brief Inizio del messaggio quando il file di configurazione non si può leggere. */
    private static final String CONFIGURAZIONE_ILLEGGIBILE = "Il file di configurazione non si può leggere: ";

    /** @brief Inizio del messaggio quando il database non è raggiungibile o non si carica. */
    private static final String DATABASE_NON_DISPONIBILE = "Il database non è raggiungibile: ";

    /**
     * @brief Avvia l'applicazione JavaFX.
     *
     * @param[in] args Argomenti della riga di comando; non sono usati.
     * @see #start(Stage)
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * @brief Compone l'applicazione e mostra la finestra principale.
     *
     * È chiamato da JavaFX dopo main().
     *
     * @pre `finestra != null`
     * @post La finestra principale è visibile: con i dati caricati e i
     *       gestori collegati, oppure con il solo messaggio di errore se
     *       l'avvio non è riuscito.
     *
     * @param[in] finestra Finestra principale fornita da JavaFX.
     * @see it.unisa.diem.isitfree.configurazione.Configurazione#carica(Path)
     * @see it.unisa.diem.isitfree.persistenza.jdbc.Database#preparaSchema()
     * @see it.unisa.diem.isitfree.servizi.CaricatoreArchivio#carica()
     * @see it.unisa.diem.isitfree.gui.FinestraPrincipaleController#avvia
     * @see it.unisa.diem.isitfree.gui.FinestraPrincipaleController#mostraErroreAvvio(String)
     */
    @Override
    public void start(Stage finestra) {
        FXMLLoader caricatore = new FXMLLoader(App.class.getResource(FXML_FINESTRA));
        Parent radice;
        try {
            radice = caricatore.load();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        FinestraPrincipaleController controller = caricatore.getController();
        finestra.setTitle(TITOLO);
        for (int misura : MISURE_ICONA) {
            finestra.getIcons().add(new Image(App.class.getResource(String.format(ICONA, misura)).toExternalForm()));
        }
        finestra.setScene(new Scene(radice));
        finestra.setMinWidth(LARGHEZZA_MINIMA);
        finestra.setMinHeight(ALTEZZA_MINIMA);
        finestra.show();

        Path percorso = Paths.get(FILE_CONFIGURAZIONE);
        if (!Files.exists(percorso)) {
            controller.mostraErroreAvvio(String.format(CONFIGURAZIONE_ASSENTE, FILE_CONFIGURAZIONE,
                    percorso.toAbsolutePath().getParent(), FILE_CONFIGURAZIONE));
            return;
        }
        try {
            Configurazione configurazione = Configurazione.carica(percorso);
            Database database = new Database(configurazione.getUrlDatabase(),
                    configurazione.getUtenteDatabase(), configurazione.getPasswordDatabase());
            database.preparaSchema();
            DepositoAuleJdbc depositoAule = new DepositoAuleJdbc(database);
            DepositoDocentiJdbc depositoDocenti = new DepositoDocentiJdbc(database);
            DepositoPrenotazioniJdbc depositoPrenotazioni = new DepositoPrenotazioniJdbc(database);
            PostaSmtp posta = new PostaSmtp(configurazione.getHostSmtp(), configurazione.getPortaSmtp(),
                    configurazione.getUtenteSmtp(), configurazione.getPasswordSmtp(),
                    configurazione.getMittente());
            Clock orologio = Clock.systemDefaultZone();
            ServizioNotifiche notifiche = new ServizioNotifiche(posta, new CompositoreMessaggi(), orologio);
            Archivio archivio = new CaricatoreArchivio(depositoAule, depositoDocenti, depositoPrenotazioni).carica();
            List<Edificio> edifici = new DepositoEdificiJdbc(database).caricaTutti();
            GestoreAule gestoreAule = new GestoreAule(archivio, edifici, depositoAule, notifiche, orologio);
            GestoreDocenti gestoreDocenti = new GestoreDocenti(archivio, depositoDocenti);
            GestorePrenotazioni gestorePrenotazioni =
                    new GestorePrenotazioni(archivio, depositoPrenotazioni, notifiche, orologio);
            controller.avvia(gestoreAule, gestoreDocenti, gestorePrenotazioni);
        } catch (IOException e) {
            controller.mostraErroreAvvio(CONFIGURAZIONE_ILLEGGIBILE + e.getMessage());
        } catch (PersistenzaException e) {
            controller.mostraErroreAvvio(DATABASE_NON_DISPONIBILE + e.getMessage());
        }
    }
}
