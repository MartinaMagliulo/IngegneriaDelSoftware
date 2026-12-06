/**
 * @file CompositoreMessaggi.java
 * @brief Definisce la classe CompositoreMessaggi.
 * @author Daniele Iannone
 * @date 6 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.notifiche;

import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import java.util.List;

/**
 * @brief Scrive il testo delle e-mail destinate ai docenti.
 *
 * Ha una sola responsabilità: dato ciò che è successo, produrre destinatario,
 * oggetto e corpo del messaggio. Non decide se e a chi scrivere (lo fa
 * {@link ServizioNotifiche}) e non invia (lo fa {@link ServizioPosta}). Se cambia il testo di
 * un'e-mail si modifica solo questa classe.
 *
 * I messaggi sono in italiano (NF12); date e orari sono formattati tramite
 * {@link it.unisa.diem.isitfree.util.Formati} (NF15). La classe non mantiene
 * stato e i suoi metodi producono un nuovo {@link Messaggio} a partire dai
 * dati ricevuti.
 *
 * @invariant La classe non mantiene stato mutabile tra una chiamata e l'altra.
 * @see Messaggio
 * @see ServizioNotifiche
 * @see it.unisa.diem.isitfree.util.Formati
 */
public class CompositoreMessaggi {

    /**
     * @brief Scrive l'e-mail di conferma di una nuova prenotazione o di una nuova serie.
     *
     * Per una prenotazione singola il corpo riporta aula, tipo di attività,
     * denominazione, data, ora di inizio e ora di fine (FI6.1). Per una serie
     * riporta i dati comuni e le date di tutte le occorrenze, in un solo
     * messaggio (FI6.2).
     *
     * @pre `prenotazioni != null`, la lista non è vuota.
     * @pre  tutte le prenotazioni hanno lo stesso docente 
     *       (una prenotazione singola oppure le occorrenze di una stessa serie).
     *
     * @param[in] prenotazioni Prenotazione appena registrata, oppure tutte le
     *                         occorrenze della serie appena registrata,
     *                         nell'ordine in cui devono comparire nel messaggio.
     * @return Messaggio indirizzato al docente responsabile, con i dati
     *         della prenotazione o di tutte le occorrenze della serie.
     * @see ServizioNotifiche#notificaInserimento(List<Prenotazione>)
     */
    public Messaggio confermaInserimento(List<Prenotazione> prenotazioni) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Scrive l'e-mail con i dati aggiornati di una prenotazione modificata (FI6.3).
     *
     * @pre `prenotazione != null`
     *
     * @param[in] prenotazione Prenotazione nello stato risultante dalla modifica.
     * @return Messaggio indirizzato al docente attualmente responsabile della 
     *         prenotazione, contenente i dati aggiornati.
     * @see ServizioNotifiche#notificaModifica(Prenotazione, Docente)
     * @see #riassegnazione(Prenotazione, Docente)
     */
    public Messaggio aggiornamento(Prenotazione prenotazione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Scrive l'e-mail che informa un docente che una prenotazione non gli è più assegnata (FI6.4).
     *
     * @pre `prenotazione != null && precedente != null`
     *
     * @param[in] prenotazione Prenotazione dopo la modifica, ora assegnata a
     *                         un altro docente.
     * @param[in] precedente Docente che ne era responsabile prima della modifica.
     * @return Messaggio indirizzato a `precedente`, che lo informa della riassegnazione
     *         della prenotazione.
     * @see ServizioNotifiche#notificaModifica(Prenotazione, Docente)
     * @see #aggiornamento(Prenotazione)
     */
    public Messaggio riassegnazione(Prenotazione prenotazione, Docente precedente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Scrive l'e-mail che informa un docente della cancellazione di sue prenotazioni.
     *
     * Per una sola prenotazione il corpo ne riporta i dati (FI6.5); per più
     * occorrenze di una serie riporta le date cancellate, in un solo
     * messaggio (FI6.6).
     *
     * @pre `docente != null`; `prenotazioni != null` e la lista non è vuota
     * @pre  Tutte le prenotazioni hanno `docente` come responsabile.
     *
     * @param[in] docente Docente da informare della cancellazione.
     * @param[in] prenotazioni Prenotazioni cancellate appartenenti al docente,
     *                         nell'ordine in cui devono essere riportate nel messaggio.
     * @return Messaggio indirizzato a `docente`, con i dati della prenotazione
     *         cancellata oppure delle occorrenze cancellate dalla serie.
     * @see ServizioNotifiche#notificaCancellazione(List<Prenotazione>)
     */
    public Messaggio cancellazione(Docente docente, List<Prenotazione> prenotazioni) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Scrive l'e-mail che avvisa un docente della perdita di strumentazione di un'aula (FI6.9).
     *
     * Il corpo riporta l'aula, le dotazioni rimosse e l'elenco delle
     * prenotazioni future del docente in quell'aula.
     *
     * @pre `avviso != null && docente != null` 
     * @pre `docente` è presente tra i docenti restituiti da
     *      `avviso.getDocenti()`.
     *
     * @param[in] avviso Dati della modifica dell'aula, comprese le dotazioni
     *                   rimosse e le prenotazioni future interessate.
     * @param[in] docente Docente da informare della perdita di strumentazione.
     * @return Il messaggio indirizzato a `docente`.
     * @see ServizioNotifiche#inviaAvvisoStrumentazione(AvvisoStrumentazione)
     * @see AvvisoStrumentazione#prenotazioniDi(Docente)
     */
    public Messaggio perditaStrumentazione(AvvisoStrumentazione avviso, Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
