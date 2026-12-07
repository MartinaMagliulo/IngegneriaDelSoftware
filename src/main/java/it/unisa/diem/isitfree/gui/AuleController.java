/**
 * @file AuleController.java
 * @brief Definisce la classe AuleController.
 * @author Martina Magliulo
 * @date 2 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.CriteriAule;
import it.unisa.diem.isitfree.servizi.GestoreAule;
import javafx.fxml.FXML;

/**
 * @brief Controller della sezione Aule: elenco, ricerca e comandi (UC1-UC4).
 *
 * Legge i campi di ricerca, chiama GestoreAule e mostra il risultato o
 * l'errore ricevuto. Non contiene regole: se un dato è valido o se un'aula si
 * può eliminare lo decide il gestore.
 *
 * @see GestoreAule
 * @see CriteriAule
 * @see ModuloAulaController
 * @see Dialoghi
 */
public class AuleController {

    private GestoreAule gestore;
    private CriteriAule criteri;
    private ModuloAulaController modulo;

    /**
     * @brief Collega il controller alla logica applicativa.
     *
     * @pre `gestore != null`
     * @post I criteri di ricerca sono vuoti e l'elenco mostra tutte le aule.
     *
     * @param[in] gestore Gestore della sezione Aule.
     * @see FinestraPrincipaleController#avvia
     */
    public void collega(GestoreAule gestore) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Ricalcola l'elenco delle aule con i criteri di ricerca impostati (UC4).
     *
     * Legge i campi di ricerca, aggiorna i criteri e chiede le aule al
     * gestore. Una capienza minima non valida è segnalata nel campo (FI1.19).
     * Se nessuna aula soddisfa i criteri mostra un messaggio al posto
     * dell'elenco.
     *
     * @see GestoreAule#cerca(CriteriAule)
     */
    @FXML
    public void aggiornaElenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Apre il modulo per inserire una nuova aula (UC1) e poi aggiorna l'elenco.
     *
     * @see ModuloAulaController#nuova()
     */
    @FXML
    public void onAggiungi() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Apre il modulo per modificare l'aula selezionata (UC2) e poi aggiorna l'elenco.
     *
     * @see ModuloAulaController#modifica(Aula)
     */
    @FXML
    public void onModifica() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina l'aula selezionata, dopo i controlli e la conferma (UC3).
     *
     * Chiede al gestore quante prenotazioni ha l'aula: se ne ha, mostra il
     * numero e non procede (FI1.18); altrimenti chiede conferma (IU4.1) e, se
     * l'Operatore conferma, chiama il gestore e aggiorna l'elenco. Un errore
     * di salvataggio è mostrato con Dialoghi#errore(String).
     *
     * @see GestoreAule#contaPrenotazioni(Aula)
     * @see GestoreAule#elimina(Aula)
     * @see Dialoghi#conferma(String)
     */
    @FXML
    public void onElimina() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
