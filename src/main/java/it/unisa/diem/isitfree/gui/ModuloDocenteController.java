/**
 * @file ModuloDocenteController.java
 * @brief Definisce la classe ModuloDocenteController.
 * @author Martina Magliulo
 * @date 2 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.servizi.GestoreDocenti;
import javafx.fxml.FXML;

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

    private GestoreDocenti gestore;
    private Docente docenteInModifica;

    /**
     * @brief Collega il controller alla logica applicativa.
     *
     * @pre `gestore != null`
     *
     * @param[in] gestore Gestore della sezione Docenti.
     * @see DocentiController#collega(GestoreDocenti)
     */
    public void collega(GestoreDocenti gestore) {
        throw new UnsupportedOperationException("Da implementare");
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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Apre il modulo con i dati di un docente esistente, per modificarlo.
     *
     * L'indirizzo e-mail è mostrato ma non è modificabile (FI2.4, IU2.4). Il
     * metodo ritorna quando l'Operatore ha chiuso il modulo.
     *
     * @pre `docente != null`
     *
     * @param[in] docente Docente da modificare.
     * @see #onConferma()
     * @see GestoreDocenti#modifica(Docente, String, String)
     */
    public void modifica(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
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
