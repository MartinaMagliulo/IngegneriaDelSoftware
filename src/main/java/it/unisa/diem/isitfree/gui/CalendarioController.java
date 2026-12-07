/**
 * @file CalendarioController.java
 * @brief Definisce la classe CalendarioController.
 * @author Martina Magliulo
 * @date 2 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.FiltroPrenotazioni;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.dominio.Settimana;
import it.unisa.diem.isitfree.servizi.GestorePrenotazioni;
import javafx.fxml.FXML;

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

    private GestorePrenotazioni gestore;
    private Settimana settimana;
    private FiltroPrenotazioni filtro;

    /**
     * @brief Collega il controller alla logica applicativa.
     *
     * @pre `gestore != null`
     *
     * @param[in] gestore Gestore delle prenotazioni.
     * @see PrenotazioniController#collega(GestorePrenotazioni, GestoreAule, GestoreDocenti)
     */
    public void collega(GestorePrenotazioni gestore) {
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra la settimana precedente a quella visualizzata (FI4.13, IU1.9).
     *
     * @see Settimana#precedente()
     */
    @FXML
    public void onSettimanaPrecedente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra la settimana successiva a quella visualizzata (FI4.13, IU1.9).
     *
     * @see Settimana#successiva()
     */
    @FXML
    public void onSettimanaSuccessiva() {
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
    }
}
