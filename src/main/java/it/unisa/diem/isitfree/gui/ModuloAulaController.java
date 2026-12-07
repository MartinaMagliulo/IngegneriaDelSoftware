/**
 * @file ModuloAulaController.java
 * @brief Definisce la classe ModuloAulaController.
 * @author Martina Magliulo
 * @date 2 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.servizi.GestoreAule;
import javafx.fxml.FXML;

/**
 * @brief Controller del modulo di inserimento e modifica di un'aula (UC1, UC2, IU2.1).
 *
 * Converte i testi digitati con it.unisa.diem.isitfree.util.Formati, chiama
 * GestoreAule e, se riceve un errore, indica il campo errato e il motivo
 * (IU2.2). Dopo una modifica che rimuove dotazioni propone l'avviso ai
 * docenti tramite AvvisoStrumentazioneController (UC16).
 *
 * @see GestoreAule
 * @see AuleController
 * @see AvvisoStrumentazioneController
 */
public class ModuloAulaController {

    private GestoreAule gestore;
    private AvvisoStrumentazioneController avvisoController;
    private Aula aulaInModifica;

    /**
     * @brief Collega il controller alla logica applicativa.
     *
     * @pre `gestore != null`
     *
     * @param[in] gestore Gestore della sezione Aule.
     * @see AuleController#collega(GestoreAule)
     */
    public void collega(GestoreAule gestore) {
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Apre il modulo con i dati di un'aula esistente, per modificarla.
     *
     * Il codice è mostrato ma non è modificabile (FI1.4, IU2.4). Il metodo
     * ritorna quando l'Operatore ha chiuso il modulo.
     *
     * @pre `aula != null`
     *
     * @param[in] aula Aula da modificare.
     * @see #onConferma()
     * @see GestoreAule#modifica
     */
    public void modifica(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra i dati del modulo.
     *
     * Se piano o capienza non sono numeri interi segnala il campo (FI1.12,
     * FI1.13). Altrimenti chiama `inserisci` o `modifica` del gestore: con
     * dati non validi mostra campo e motivo e lascia il modulo aperto; con un
     * errore di salvataggio mostra il messaggio (FI5.8); se tutto riesce
     * chiude il modulo. Dopo una modifica, se il gestore restituisce un
     * avviso lo propone all'Operatore e, se accetta, lo fa inviare e mostra
     * l'esito (UC16).
     *
     * @see GestoreAule#inserisci
     * @see GestoreAule#modifica
     * @see AvvisoStrumentazioneController#chiedi(AvvisoStrumentazione)
     * @see it.unisa.diem.isitfree.util.Formati#leggiIntero(String)
     */
    @FXML
    public void onConferma() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Chiude il modulo senza registrare nulla.
     *
     * @see #onConferma()
     */
    @FXML
    public void onAnnulla() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
