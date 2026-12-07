/**
 * @file App.java
 * @brief Definisce la classe App, punto di ingresso dell'applicazione.
 * @author Martina Magliulo
 * @date 2 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.avvio;

import javafx.application.Application;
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

    /**
     * @brief Avvia l'applicazione JavaFX.
     *
     * @param[in] args Argomenti della riga di comando; non sono usati.
     * @see #start(Stage)
     */
    public static void main(String[] args) {
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
    }
}
