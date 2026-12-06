/**
 * @file AvvisoStrumentazione.java
 * @brief Definisce la classe AvvisoStrumentazione.
 * @author Daniele Iannone
 * @date 6 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.notifiche;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import java.util.List;
import java.util.Set;

/**
 * @brief Proposta di avviso ai docenti per la perdita di strumentazione di un'aula (UC16).
 *
 * È creata da it.unisa.diem.isitfree.servizi.GestoreAule quando la modifica
 * di un'aula rimuove almeno una dotazione e l'aula ha prenotazioni future
 * (FI6.8). Contiene tutto ciò che serve sia per mostrare la proposta
 * all'Operatore (IU4.3) sia per inviare le e-mail (FI6.9): chi invia non deve
 * consultare l'archivio.
 *
 * È un oggetto immutabile.
 *
 * @invariant L'aula non è `null`.
 * @invariant Le dotazioni rimosse sono almeno una.
 * @invariant Le prenotazioni future sono almeno una e sono tutte nell'aula
 *            dell'avviso.
 * @see Aula#dotazioniRimosseIn(Aula)
 * @see ServizioNotifiche#inviaAvvisoStrumentazione(AvvisoStrumentazione)
 * @see CompositoreMessaggi#perditaStrumentazione(AvvisoStrumentazione, Docente)
 */
public class AvvisoStrumentazione {

    private final Aula aula;
    private final Set<Dotazione> dotazioniRimosse;
    private final List<Prenotazione> prenotazioniFuture;

    /**
     * @brief Crea la proposta di avviso.
     *
     * @pre `aula != null`; `dotazioniRimosse` e `prenotazioniFuture` non sono
     *      `null` né vuoti; tutte le prenotazioni sono nell'aula indicata.
     * @post L'avviso rispetta le invarianti della classe; modifiche
     *       successive alle collezioni passate come parametro non hanno
     *       effetto sull'avviso.
     *
     * @param[in] aula Aula che è stata modificata.
     * @param[in] dotazioniRimosse Dotazioni che l'aula non ha più.
     * @param[in] prenotazioniFuture Prenotazioni dell'aula non ancora iniziate
     *                               al momento della modifica.
     * @throws IllegalArgumentException se la precondizione non è rispettata.
     * @see Aula#dotazioniRimosseIn(Aula)
     */
    public AvvisoStrumentazione(Aula aula, Set<Dotazione> dotazioniRimosse,
            List<Prenotazione> prenotazioniFuture) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'aula che ha perso strumentazione.
     * @return L'aula, mai `null`.
     * @see Aula
     */
    public Aula getAula() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce le dotazioni che l'aula non ha più.
     * @return Insieme non modificabile, con almeno un elemento.
     * @see Dotazione
     */
    public Set<Dotazione> getDotazioniRimosse() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce i docenti da avvisare.
     * @return Lista non modificabile dei docenti che hanno almeno una
     *         prenotazione futura nell'aula, ciascuno una sola volta,
     *         ordinati per cognome e nome; contiene almeno un docente.
     * @see #prenotazioniDi(Docente)
     */
    public List<Docente> getDocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce le prenotazioni future di un docente nell'aula.
     *
     * @pre `docente != null`
     *
     * @param[in] docente Uno dei docenti restituiti da getDocenti().
     * @return Lista non modificabile delle prenotazioni future del docente
     *         nell'aula, ordinate per data e ora di inizio; vuota se il
     *         docente non è tra quelli da avvisare.
     * @see #getDocenti()
     */
    public List<Prenotazione> prenotazioniDi(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
