/**
 * @file PrenotazioniController.java
 * @brief Definisce la classe PrenotazioniController.
 * @author Martina Magliulo
 * @date 2 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.FiltroPrenotazioni;
import it.unisa.diem.isitfree.servizi.GestoreAule;
import it.unisa.diem.isitfree.servizi.GestoreDocenti;
import it.unisa.diem.isitfree.servizi.GestorePrenotazioni;
import javafx.fxml.FXML;

/**
 * @brief Controller della sezione Prenotazioni: tabella, filtri e comandi (UC10-UC13).
 *
 * Possiede l'oggetto FiltroPrenotazioni e lo passa a CalendarioController:
 * le due viste usano lo stesso filtro (FI4.15). Legge i filtri, chiama
 * GestorePrenotazioni e mostra il risultato o l'errore ricevuto. Non contiene
 * regole: se una prenotazione è modificabile o in conflitto lo decide il
 * gestore.
 *
 * @see GestorePrenotazioni
 * @see FiltroPrenotazioni
 * @see CalendarioController
 * @see DisponibilitaController
 * @see ModuloPrenotazioneController
 */
public class PrenotazioniController {

    private GestorePrenotazioni gestore;
    private FiltroPrenotazioni filtro;
    private CalendarioController calendario;
    private DisponibilitaController disponibilita;
    private ModuloPrenotazioneController modulo;

    /**
     * @brief Collega il controller alla logica applicativa.
     *
     * I gestori di aule e docenti servono per riempire gli elenchi di scelta
     * dei filtri e del modulo di prenotazione.
     *
     * @pre I tre gestori non sono `null`.
     * @post Il filtro è vuoto e la tabella mostra tutte le prenotazioni.
     *
     * @param[in] gestore Gestore delle prenotazioni.
     * @param[in] gestoreAule Gestore della sezione Aule.
     * @param[in] gestoreDocenti Gestore della sezione Docenti.
     * @see FinestraPrincipaleController#avvia
     */
    public void collega(GestorePrenotazioni gestore, GestoreAule gestoreAule,
            GestoreDocenti gestoreDocenti) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Ricalcola la vista mostrata con i filtri impostati (UC11).
     *
     * Legge i campi di filtro, aggiorna il filtro e aggiorna la tabella,
     * oppure il calendario se è la vista attiva. Le prenotazioni arrivano
     * dal gestore già ordinate per data e ora di inizio (FI4.1).
     *
     * @see GestorePrenotazioni#elenco(FiltroPrenotazioni)
     */
    @FXML
    public void aggiornaElenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Apre il modulo per inserire una nuova prenotazione (UC10) e poi aggiorna la vista.
     *
     * @see ModuloPrenotazioneController#nuova()
     */
    @FXML
    public void onAggiungi() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Apre il modulo per modificare la prenotazione selezionata (UC13).
     *
     * Chiede prima al gestore se la prenotazione è modificabile: se è già
     * iniziata o passata lo segnala e non apre il modulo (FI4.11).
     *
     * @see GestorePrenotazioni#modificabile(Prenotazione)
     * @see ModuloPrenotazioneController#modifica(Prenotazione)
     */
    @FXML
    public void onModifica() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cancella la prenotazione selezionata, dopo la conferma (UC12).
     *
     * Per una prenotazione singola chiede conferma (IU4.1). Per
     * un'occorrenza di una serie chiede se cancellare solo quella o anche le
     * successive (IU4.2) e chiama il metodo corrispondente del gestore.
     * Mostra poi l'esito dell'invio delle e-mail e aggiorna la vista.
     *
     * @see Dialoghi#ambitoCancellazione()
     * @see GestorePrenotazioni#elimina(Prenotazione)
     * @see GestorePrenotazioni#eliminaConSuccessive(Prenotazione)
     */
    @FXML
    public void onElimina() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Apre la schermata di ricerca delle aule disponibili (UC9, IU3.4).
     *
     * @see DisponibilitaController
     */
    @FXML
    public void onCercaDisponibilita() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Passa dalla vista tabellare alla vista calendario e viceversa (UC15, IU1.8).
     *
     * I filtri impostati restano validi nella nuova vista (FI4.15).
     *
     * @see CalendarioController#mostra(FiltroPrenotazioni)
     */
    @FXML
    public void onCambiaVista() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
