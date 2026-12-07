/**
 * @file DocentiController.java
 * @brief Definisce la classe DocentiController.
 * @author Martina Magliulo
 * @date 2 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.CriteriDocenti;
import it.unisa.diem.isitfree.servizi.GestoreDocenti;
import javafx.fxml.FXML;

/**
 * @brief Controller della sezione Docenti: elenco, ricerca e comandi (UC5-UC8).
 *
 * Legge i campi di ricerca, chiama GestoreDocenti e mostra il risultato o
 * l'errore ricevuto. Non contiene regole.
 *
 * @see GestoreDocenti
 * @see CriteriDocenti
 * @see ModuloDocenteController
 * @see Dialoghi
 */
public class DocentiController {

    private GestoreDocenti gestore;
    private CriteriDocenti criteri;
    private ModuloDocenteController modulo;

    /**
     * @brief Collega il controller alla logica applicativa.
     *
     * @pre `gestore != null`
     * @post I criteri di ricerca sono vuoti e l'elenco mostra tutti i docenti.
     *
     * @param[in] gestore Gestore della sezione Docenti.
     * @see FinestraPrincipaleController#avvia
     */
    public void collega(GestoreDocenti gestore) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Ricalcola l'elenco dei docenti con i criteri di ricerca impostati (UC8).
     *
     * Legge i campi di ricerca, aggiorna i criteri e chiede i docenti al
     * gestore, che li restituisce ordinati per cognome e nome (FI2.7). Se
     * nessun docente soddisfa i criteri mostra un messaggio al posto
     * dell'elenco.
     *
     * @see GestoreDocenti#cerca(CriteriDocenti)
     */
    @FXML
    public void aggiornaElenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Apre il modulo per inserire un nuovo docente (UC5) e poi aggiorna l'elenco.
     *
     * @see ModuloDocenteController#nuovo()
     */
    @FXML
    public void onAggiungi() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Apre il modulo per modificare il docente selezionato (UC6) e poi aggiorna l'elenco.
     *
     * @see ModuloDocenteController#modifica(Docente)
     */
    @FXML
    public void onModifica() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina il docente selezionato, dopo i controlli e la conferma (UC7).
     *
     * Chiede al gestore quante prenotazioni ha il docente: se ne ha, mostra
     * il numero e non procede (FI2.13); altrimenti chiede conferma (IU4.1) e,
     * se l'Operatore conferma, chiama il gestore e aggiorna l'elenco. Un
     * errore di salvataggio è mostrato con Dialoghi#errore(String).
     *
     * @see GestoreDocenti#contaPrenotazioni(Docente)
     * @see GestoreDocenti#elimina(Docente)
     * @see Dialoghi#conferma(String)
     */
    @FXML
    public void onElimina() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
