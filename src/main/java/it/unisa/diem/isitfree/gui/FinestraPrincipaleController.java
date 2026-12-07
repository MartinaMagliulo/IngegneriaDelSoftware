/**
 * @file FinestraPrincipaleController.java
 * @brief Definisce la classe FinestraPrincipaleController.
 * @author Martina Magliulo
 * @date 2 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.servizi.GestoreAule;
import it.unisa.diem.isitfree.servizi.GestoreDocenti;
import it.unisa.diem.isitfree.servizi.GestorePrenotazioni;
import javafx.fxml.FXML;

/**
 * @brief Controller della finestra principale, con le sezioni Aule, Docenti e Prenotazioni (IU1.1).
 *
 * Riceve i tre gestori dalla radice di composizione
 * (it.unisa.diem.isitfree.avvio.App) e li distribuisce ai controller delle
 * sezioni. Non contiene regole: mostra la sezione scelta dall'Operatore.
 *
 * Come tutte le classi del package `gui`, non è soggetta a test automatici (NF2).
 *
 * @see AuleController
 * @see DocentiController
 * @see PrenotazioniController
 */
public class FinestraPrincipaleController {

    private AuleController auleController;
    private DocentiController docentiController;
    private PrenotazioniController prenotazioniController;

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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra l'errore di avvio e lascia la finestra senza operazioni disponibili.
     *
     * Va chiamato al posto di avvia() quando la configurazione non è
     * leggibile o il database non è raggiungibile (FI5.5, FI5.7).
     *
     * @pre `messaggio != null`
     * @post Nessuna sezione consente operazioni sull'archivio.
     *
     * @param[in] messaggio Spiegazione dell'errore da mostrare all'Operatore.
     * @see Dialoghi#errore(String)
     */
    public void mostraErroreAvvio(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra la sezione Aule con l'elenco aggiornato.
     *
     * @see AuleController#aggiornaElenco()
     */
    @FXML
    public void mostraAule() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra la sezione Docenti con l'elenco aggiornato.
     *
     * @see DocentiController#aggiornaElenco()
     */
    @FXML
    public void mostraDocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra la sezione Prenotazioni con l'elenco aggiornato.
     *
     * @see PrenotazioniController#aggiornaElenco()
     */
    @FXML
    public void mostraPrenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
