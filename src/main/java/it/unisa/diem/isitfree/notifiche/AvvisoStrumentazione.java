/**
 * @file AvvisoStrumentazione.java
 * @brief Definisce la classe AvvisoStrumentazione.
 * @author Daniele Iannone
 * @date 13 dicembre 2026
 * @version 1.2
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
 * @brief Proposta di avviso ai docenti per una variazione della strumentazione di un'aula (UC16, UC18).
 *
 * È creata da it.unisa.diem.isitfree.servizi.GestoreAule quando la modifica
 * di un'aula rimuove o aggiunge almeno una dotazione e l'aula ha prenotazioni
 * future (FI6.8, FI6.15). Contiene tutto ciò che serve sia per mostrare la
 * proposta all'Operatore (IU4.3) sia per inviare le e-mail (FI6.9, FI6.16):
 * chi invia non deve consultare l'archivio.
 *
 * È un oggetto immutabile: le collezioni ricevute sono copiate e quelle
 * restituite non sono modificabili. Le liste sono ordinate al momento della
 * lettura, come quelle dell'archivio.
 *
 * @invariant L'aula e il tipo di avviso non sono `null`.
 * @invariant Le dotazioni variate sono almeno una.
 * @invariant Le prenotazioni future sono almeno una e sono tutte nell'aula
 *            dell'avviso.
 * @see Aula#dotazioniRimosseIn(Aula)
 * @see Aula#dotazioniAggiunteIn(Aula)
 * @see ServizioNotifiche#inviaAvvisoStrumentazione(AvvisoStrumentazione)
 * @see CompositoreMessaggi#perditaStrumentazione(AvvisoStrumentazione, Docente)
 * @see CompositoreMessaggi#nuovaStrumentazione(AvvisoStrumentazione, Docente)
 */
public class AvvisoStrumentazione {

    /**
     * @brief Tipo di variazione della strumentazione segnalata dall'avviso.
     */
    public enum Tipo {
        /** @brief Rimozione di una o più dotazioni dall'aula (UC16). */
        PERDITA,
        /** @brief Aggiunta di una o più dotazioni all'aula (UC18). */
        AGGIUNTA
    }

    /** @brief Messaggio dell'eccezione per dati dell'avviso mancanti o incoerenti. */
    private static final String MESSAGGIO_AVVISO_NON_VALIDO =
            "L'avviso richiede l'aula, il tipo, almeno una dotazione e almeno una "
            + "prenotazione futura in quell'aula";

    private final Aula aula;
    private final Tipo tipo;
    private final Set<Dotazione> dotazioni;
    private final List<Prenotazione> prenotazioniFuture;

    /**
     * @brief Crea una proposta di avviso per la perdita di strumentazione (UC16).
     *
     * @pre `aula != null`; `dotazioniRimosse` e `prenotazioniFuture` non sono
     *      `null` né vuoti; tutte le prenotazioni sono nell'aula indicata.
     * @post L'avviso ha tipo {@link Tipo#PERDITA} e rispetta le invarianti
     *       della classe; modifiche successive alle collezioni passate come
     *       parametro non hanno effetto sull'avviso.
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
        this(aula, Tipo.PERDITA, dotazioniRimosse, prenotazioniFuture);
    }

    /**
     * @brief Crea una proposta di avviso per rimozione o aggiunta di strumentazione (UC16, UC18).
     *
     * @pre `aula != null`; `tipo != null`; `dotazioni` e `prenotazioniFuture`
     *      non sono `null` né vuoti; tutte le prenotazioni sono nell'aula indicata.
     * @post L'avviso rispetta le invarianti della classe; modifiche successive
     *       alle collezioni passate come parametro non hanno effetto sull'avviso.
     *
     * @param[in] aula Aula che è stata modificata.
     * @param[in] tipo Tipo di variazione ({@link Tipo#PERDITA} o {@link Tipo#AGGIUNTA}).
     * @param[in] dotazioni Dotazioni rimosse o aggiunte.
     * @param[in] prenotazioniFuture Prenotazioni dell'aula non ancora iniziate
     *                               al momento della modifica.
     * @throws IllegalArgumentException se la precondizione non è rispettata.
     * @see Aula#dotazioniRimosseIn(Aula)
     * @see Aula#dotazioniAggiunteIn(Aula)
     */
    public AvvisoStrumentazione(Aula aula, Tipo tipo, Set<Dotazione> dotazioni,
            List<Prenotazione> prenotazioniFuture) {
        if (aula == null || tipo == null || dotazioni == null || dotazioni.isEmpty()
                || prenotazioniFuture == null || prenotazioniFuture.isEmpty()
                || !tutteNellAula(prenotazioniFuture, aula)) {
            throw new IllegalArgumentException(MESSAGGIO_AVVISO_NON_VALIDO);
        }
        Set<Dotazione> copia = EnumSet.noneOf(Dotazione.class);
        copia.addAll(dotazioni);
        this.aula = aula;
        this.tipo = tipo;
        this.dotazioni = Collections.unmodifiableSet(copia);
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
     * @brief Restituisce l'aula la cui strumentazione è cambiata.
     * @return L'aula, mai `null`.
     * @see Aula
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce il tipo di variazione della strumentazione.
     * @return {@link Tipo#PERDITA} oppure {@link Tipo#AGGIUNTA}, mai `null`.
     * @see Tipo
     */
    public Tipo getTipo() {
        return tipo;
    }

    /**
     * @brief Restituisce le dotazioni variate (rimosse o aggiunte secondo il tipo).
     * @return Insieme non modificabile, con almeno un elemento.
     * @see Dotazione
     * @see #getTipo()
     */
    public Set<Dotazione> getDotazioni() {
        return dotazioni;
    }

    /**
     * @brief Restituisce le dotazioni che l'aula non ha più.
     * @return Insieme non modificabile delle dotazioni rimosse, oppure insieme
     *         vuoto se il tipo è {@link Tipo#AGGIUNTA}.
     * @see Dotazione
     * @see #getDotazioni()
     */
    public Set<Dotazione> getDotazioniRimosse() {
        return tipo == Tipo.PERDITA ? dotazioni : Collections.emptySet();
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
