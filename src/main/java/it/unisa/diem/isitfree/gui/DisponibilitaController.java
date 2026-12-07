/**
 * @file DisponibilitaController.java
 * @brief Definisce la classe DisponibilitaController.
 * @author Martina Magliulo
 * @date 2 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.servizi.GestorePrenotazioni;
import javafx.fxml.FXML;

/**
 * @brief Controller della schermata di ricerca delle aule disponibili (UC9, IU3.4).
 *
 * Raccoglie data, fascia oraria, capienza minima e dotazioni richieste,
 * costruisce Intervallo e CriteriAule e chiede le aule libere a
 * GestorePrenotazioni. Le regole su orari e capienza minima sono nelle classi
 * del dominio: il controller mostra solo l'errore ricevuto.
 *
 * @see GestorePrenotazioni
 * @see ModuloPrenotazioneController
 * @see PrenotazioniController
 */
public class DisponibilitaController {

    private GestorePrenotazioni gestore;
    private ModuloPrenotazioneController modulo;

    /**
     * @brief Collega il controller alla logica applicativa e al modulo di prenotazione.
     *
     * @pre `gestore != null && modulo != null`
     *
     * @param[in] gestore Gestore delle prenotazioni.
     * @param[in] modulo Modulo di prenotazione da aprire con "Prenota", lo
     *                   stesso usato dalla sezione Prenotazioni.
     * @see PrenotazioniController#collega(GestorePrenotazioni, GestoreAule, GestoreDocenti)
     */
    public void collega(GestorePrenotazioni gestore, ModuloPrenotazioneController modulo) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca le aule libere con i dati inseriti e ne mostra l'elenco.
     *
     * Segnala nel campo corrispondente un orario incoerente (FI3.6), una
     * data trascorsa (FI3.13) o una capienza minima non valida (FI3.17). Se
     * nessuna aula è libera mostra il messaggio "Nessuna aula disponibile".
     *
     * @see GestorePrenotazioni#cercaAuleLibere(Intervallo, CriteriAule)
     * @see it.unisa.diem.isitfree.util.Formati#leggiOra(String)
     */
    @FXML
    public void onCerca() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Avvia la prenotazione dell'aula selezionata nei risultati (FI3.3).
     *
     * Apre il modulo di prenotazione con aula, data e orari già compilati;
     * alla chiusura del modulo ripete la ricerca, perché l'aula potrebbe non
     * essere più libera.
     *
     * @see ModuloPrenotazioneController#nuovaDa(Aula, Intervallo)
     */
    @FXML
    public void onPrenota() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
