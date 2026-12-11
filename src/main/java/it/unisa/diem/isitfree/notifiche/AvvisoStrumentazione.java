/**
 * @file AvvisoStrumentazione.java
 * @brief Definisce la classe AvvisoStrumentazione.
 * @author Daniele Iannone
 * @date 10 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.notifiche;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashSet;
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
 * È un oggetto immutabile: le collezioni ricevute sono copiate e quelle
 * restituite non sono modificabili. Le liste sono ordinate al momento della
 * lettura, come quelle dell'archivio.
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

    /** @brief Messaggio dell'eccezione per dati dell'avviso mancanti o incoerenti. */
    private static final String MESSAGGIO_AVVISO_NON_VALIDO =
            "L'avviso richiede l'aula, almeno una dotazione rimossa e almeno una "
            + "prenotazione futura in quell'aula";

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
        if (aula == null || dotazioniRimosse == null || dotazioniRimosse.isEmpty()
                || prenotazioniFuture == null || prenotazioniFuture.isEmpty()
                || !tutteNellAula(prenotazioniFuture, aula)) {
            throw new IllegalArgumentException(MESSAGGIO_AVVISO_NON_VALIDO);
        }
        Set<Dotazione> copia = EnumSet.noneOf(Dotazione.class);
        copia.addAll(dotazioniRimosse);
        this.aula = aula;
        this.dotazioniRimosse = Collections.unmodifiableSet(copia);
        this.prenotazioniFuture = new ArrayList<>(prenotazioniFuture);
    }

    /**
     * @brief Verifica che tutte le prenotazioni siano presenti e riferiscano l'aula indicata.
     *
     * @param[in] prenotazioni Prenotazioni da controllare.
     * @param[in] aula Aula dell'avviso.
     * @return `true` se nessuna prenotazione è `null` e tutte sono nell'aula.
     */
    private static boolean tutteNellAula(List<Prenotazione> prenotazioni, Aula aula) {
        for (Prenotazione p : prenotazioni) {
            if (p == null || !aula.equals(p.getAula())) {
                return false;
            }
        }
        return true;
    }

    /**
     * @brief Restituisce l'aula che ha perso strumentazione.
     * @return L'aula, mai `null`.
     * @see Aula
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce le dotazioni che l'aula non ha più.
     * @return Insieme non modificabile, con almeno un elemento.
     * @see Dotazione
     */
    public Set<Dotazione> getDotazioniRimosse() {
        return dotazioniRimosse;
    }

    /**
     * @brief Restituisce i docenti da avvisare.
     * @return Lista non modificabile dei docenti che hanno almeno una
     *         prenotazione futura nell'aula, ciascuno una sola volta,
     *         ordinati per cognome e nome; contiene almeno un docente.
     * @see #prenotazioniDi(Docente)
     */
    public List<Docente> getDocenti() {
        Set<Docente> distinti = new LinkedHashSet<>();
        for (Prenotazione p : prenotazioniFuture) {
            distinti.add(p.getDocente());
        }
        List<Docente> docenti = new ArrayList<>(distinti);
        docenti.sort(Comparator.<Docente>naturalOrder());
        return Collections.unmodifiableList(docenti);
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
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : prenotazioniFuture) {
            if (p.getDocente().equals(docente)) {
                risultato.add(p);
            }
        }
        risultato.sort(Comparator.<Prenotazione>naturalOrder());
        return Collections.unmodifiableList(risultato);
    }
}
