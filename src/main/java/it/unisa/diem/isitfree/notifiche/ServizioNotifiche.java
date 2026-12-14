/**
 * @file ServizioNotifiche.java
 * @brief Definisce la classe ServizioNotifiche.
 * @author Daniele Iannone
 * @date 14 dicembre 2026
 * @version 1.4
 **/
package it.unisa.diem.isitfree.notifiche;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.PeriodoIndisponibilita;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief Decide a chi scrivere dopo un'operazione e raccoglie l'esito degli invii (BF6).
 *
 * Contiene le decisioni: chi deve ricevere un'e-mail, quante e-mail servono,
 * in quali casi non si invia nulla. Il testo è affidato a {@link CompositoreMessaggi}
 * e la consegna a {@link ServizioPosta}: il servizio dipende solo da questa
 * interfaccia, quindi le decisioni possono essere verificate senza un server
 * di posta reale.
 *
 * I gestori chiamano questi metodi solo dopo aver salvato l'operazione
 * (FI6.11). Nessun metodo solleva eccezioni per un invio non riuscito:
 * l'errore di {@link ServizioPosta} è intercettato e l'indirizzo è registrato tra i
 * non raggiunti del {@link EsitoInvio} restituito (FI6.12, FI6.13). Un indirizzo che
 * fallisce non impedisce l'invio agli altri.
 *
 * Il momento attuale è letto da un orologio (`java.time.Clock`) ricevuto nel
 * costruttore, così nei test si può usare un orologio controllabile.
 *
 * @see ServizioPosta
 * @see CompositoreMessaggi
 * @see EsitoInvio
 * @see AvvisoStrumentazione
 */
public class ServizioNotifiche {

    private final ServizioPosta posta;
    private final CompositoreMessaggi compositore;
    private final Clock orologio;

    /**
     * @brief Crea il servizio.
     *
     * @pre `posta != null && compositore != null && orologio != null`
     *
     * @param[in] posta Dipendenza utilizzata per consegnare i messaggi
     *                  ai destinatari.
     * @param[in] compositore Dipendenza utilizzata per comporre oggetto,
     *                        destinatario e corpo delle e-mail.
     * @param[in] orologio Orologio da cui leggere il momento attuale. Sorgente
     *                     temporale utilizzata per determinare quali prenotazioni
     *                     sono future o già iniziate.
     * @see ServizioPosta
     * @see CompositoreMessaggi
     */
    public ServizioNotifiche(ServizioPosta posta, CompositoreMessaggi compositore,
            Clock orologio) {
        this.posta = posta;
        this.compositore = compositore;
        this.orologio = orologio;
    }

    /**
     * @brief Invia la conferma di una nuova prenotazione o di una nuova serie (FI6.1, FI6.2).
     *
     * Invia una sola e-mail al docente responsabile, anche quando la lista
     * contiene tutte le occorrenze di una serie.
     *
     * @pre `prenotazioni != null`, la lista non è vuota.
     * @pre  Le prenotazioni sono già salvate e hanno tutte lo stesso docente.
     * @post Le prenotazioni ricevute non sono modificate.
     *
     * @param[in] prenotazioni Prenotazione appena registrata, oppure tutte le
     *                         occorrenze della serie appena registrata, nell'ordine
     *                         previsto per la composizione del messaggio.
     * @return Esito dell'invio, con l'indirizzo del docente tra i raggiunti oppure tra
     *         i non raggiunti.
     * @see CompositoreMessaggi#confermaInserimento(List<Prenotazione>)
     * @see EsitoInvio
     */
    public EsitoInvio notificaInserimento(List<Prenotazione> prenotazioni) {
        return invia(Collections.singletonList(compositore.confermaInserimento(prenotazioni)));
    }

    /**
     * @brief Invia le e-mail dovute dopo la modifica di una prenotazione (FI6.3, FI6.4).
     *
     * Invia al docente responsabile attuale i dati aggiornati. Se la modifica
     * ha cambiato il docente, invia anche al docente precedente un'e-mail che
     * lo informa che la prenotazione non gli è più assegnata.
     *
     * @pre `prenotazione != null && docentePrecedente != null`.
     * @pre  La modifica è già salvata e `prenotazione` contiene i dati aggiornati.
     * @pre  `docentePrecedente` è il docente responsabile della prenotazione
     *       prima della modifica.
     * @post La prenotazione non è modificata.
     *
     * @param[in] prenotazione Prenotazione dopo la modifica.
     * @param[in] docentePrecedente Docente responsabile prima della modifica;
     *                              coincide con quello attuale se la modifica
     *                              non ha cambiato il docente.
     * @return L'esito, con un indirizzo se il docente non è cambiato e due
     *         indirizzi se è cambiato: prima quello del docente attuale, poi
     *         quello del docente precedente.
     * @see CompositoreMessaggi#aggiornamento(Prenotazione)
     * @see CompositoreMessaggi#riassegnazione(Prenotazione, Docente)
     * @see EsitoInvio
     */
    public EsitoInvio notificaModifica(Prenotazione prenotazione, Docente docentePrecedente) {
        List<Messaggio> messaggi = new ArrayList<>();
        messaggi.add(compositore.aggiornamento(prenotazione));
        if (!prenotazione.getDocente().equals(docentePrecedente)) {
            messaggi.add(compositore.riassegnazione(prenotazione, docentePrecedente));
        }
        return invia(messaggi);
    }

    /**
     * @brief Invia le e-mail dovute dopo la cancellazione di una o più prenotazioni (FI6.5, FI6.6).
     *
     * Le prenotazioni già iniziate o passate al momento attuale sono escluse
     * (FI6.7). Le altre sono raggruppate per docente: ogni docente coinvolto
     * riceve una sola e-mail con le proprie prenotazioni cancellate, in ordine
     * di data e ora di inizio. Le e-mail sono inviate nell'ordine dei docenti
     * (per cognome e nome).
     *
     * @pre `prenotazioni != null`; la cancellazione è già salvata.
     * @post Le prenotazioni non sono modificate.
     *
     * @param[in] prenotazioni Prenotazioni cancellate: una sola, oppure più
     *                         occorrenze di una serie.
     * @return L'esito, con un indirizzo per ogni docente coinvolto; esito
     *         vuoto se tutte le prenotazioni erano già iniziate o passate.
     * @see CompositoreMessaggi#cancellazione(Docente, List<Prenotazione>)
     * @see EsitoInvio
     */
    public EsitoInvio notificaCancellazione(List<Prenotazione> prenotazioni) {
        Map<Docente, List<Prenotazione>> perDocente = futurePerDocente(prenotazioni);
        List<Messaggio> messaggi = new ArrayList<>();
        for (Map.Entry<Docente, List<Prenotazione>> voce : perDocente.entrySet()) {
            messaggi.add(compositore.cancellazione(voce.getKey(), voce.getValue()));
        }
        return invia(messaggi);
    }

    /**
     * @brief Invia le e-mail dovute dopo la cancellazione delle prenotazioni di un'aula da eliminare (UC3, FI6.18).
     *
     * Esclude le prenotazioni già iniziate o passate (FI6.7) e invia una sola
     * e-mail per docente con causa «Aula Cancellata».
     *
     * @pre `prenotazioni != null`; la cancellazione è già salvata.
     * @post Le prenotazioni non sono modificate.
     *
     * @param[in] prenotazioni Prenotazioni cancellate dell'aula.
     * @return L'esito, con un indirizzo per ogni docente coinvolto; esito
     *         vuoto se tutte le prenotazioni erano già iniziate o passate.
     * @see CompositoreMessaggi#cancellazioneAula(Docente, List)
     */
    public EsitoInvio notificaCancellazioneAula(List<Prenotazione> prenotazioni) {
        Map<Docente, List<Prenotazione>> perDocente = futurePerDocente(prenotazioni);
        List<Messaggio> messaggi = new ArrayList<>();
        for (Map.Entry<Docente, List<Prenotazione>> voce : perDocente.entrySet()) {
            messaggi.add(compositore.cancellazioneAula(voce.getKey(), voce.getValue()));
        }
        return invia(messaggi);
    }

    /**
     * @brief Invia automaticamente l'avviso di indisponibilità temporanea ai docenti con prenotazioni future nell'aula (FI6.19).
     *
     * Usato sia all'impostazione iniziale del periodo sia quando il periodo
     * viene modificato (es. prolungato). Ogni docente con almeno una
     * prenotazione non ancora iniziata nell'aula riceve una sola e-mail.
     *
     * @pre `aula != null && periodo != null && prenotazioni != null`; la modifica è già salvata.
     *
     * @param[in] aula Aula resa non disponibile.
     * @param[in] periodo Periodo di indisponibilità impostato o aggiornato.
     * @param[in] prenotazioni Prenotazioni associate all'aula.
     * @return Esito degli invii; vuoto se non ci sono prenotazioni future.
     * @see CompositoreMessaggi#indisponibilitaAula(Aula, PeriodoIndisponibilita, Docente, List)
     */
    public EsitoInvio notificaIndisponibilitaAula(Aula aula, PeriodoIndisponibilita periodo,
            List<Prenotazione> prenotazioni) {
        Map<Docente, List<Prenotazione>> perDocente = futurePerDocente(prenotazioni);
        List<Messaggio> messaggi = new ArrayList<>();
        for (Map.Entry<Docente, List<Prenotazione>> voce : perDocente.entrySet()) {
            messaggi.add(compositore.indisponibilitaAula(
                    aula, periodo, voce.getKey(), voce.getValue()));
        }
        return invia(messaggi);
    }

    /**
     * @brief Invia automaticamente l'avviso di ritorno alla disponibilità dell'aula (FI6.20).
     *
     * Usato sia allo scadere automatico del periodo sia in caso di ripristino
     * anticipato manuale. Coinvolge i docenti che hanno prenotazioni non ancora
     * iniziate nell'aula oppure prenotazioni che ricadevano nel periodo appena
     * concluso, inviando una sola e-mail per docente.
     *
     * @pre `aula != null && periodoTerminato != null && prenotazioni != null`;
     *      il ripristino della disponibilità è già salvato.
     *
     * @param[in] aula Aula tornata disponibile.
     * @param[in] periodoTerminato Periodo di indisponibilità concluso.
     * @param[in] prenotazioni Prenotazioni associate all'aula.
     * @return Esito degli invii; vuoto se nessun docente è coinvolto.
     * @see CompositoreMessaggi#aulaDisponibile(Aula, PeriodoIndisponibilita, Docente, List)
     */
    public EsitoInvio notificaAulaDisponibile(Aula aula, PeriodoIndisponibilita periodoTerminato,
            List<Prenotazione> prenotazioni) {
        LocalDateTime adesso = LocalDateTime.now(orologio);
        List<Prenotazione> coinvolte = new ArrayList<>();
        for (Prenotazione p : prenotazioni) {
            if (!p.iniziataPrimaDi(adesso)
                    || periodoTerminato.contiene(p.getIntervallo().getData())) {
                coinvolte.add(p);
            }
        }
        Map<Docente, List<Prenotazione>> perDocente = raggruppaPerDocente(coinvolte);
        List<Messaggio> messaggi = new ArrayList<>();
        for (Map.Entry<Docente, List<Prenotazione>> voce : perDocente.entrySet()) {
            messaggi.add(compositore.aulaDisponibile(
                    aula, periodoTerminato, voce.getKey(), voce.getValue()));
        }
        return invia(messaggi);
    }

    /**
     * @brief Raggruppa per docente le prenotazioni non ancora iniziate.
     *
     * È usato dagli invii che scrivono una sola e-mail per docente con le
     * prenotazioni non ancora iniziate (FI6.6, FI6.7).
     *
     * @param[in] prenotazioni Prenotazioni da raggruppare, in ordine qualsiasi.
     * @return Per ogni docente con almeno una prenotazione che non inizia
     *         prima del momento attuale, le sue prenotazioni in ordine di data
     *         e ora di inizio; i docenti sono in ordine di cognome e nome.
     */
    private Map<Docente, List<Prenotazione>> futurePerDocente(List<Prenotazione> prenotazioni) {
        LocalDateTime adesso = LocalDateTime.now(orologio);
        List<Prenotazione> future = new ArrayList<>();
        for (Prenotazione p : prenotazioni) {
            if (!p.iniziataPrimaDi(adesso)) {
                future.add(p);
            }
        }
        return raggruppaPerDocente(future);
    }

    /**
     * @brief Ordina le prenotazioni cronologicamente e le raggruppa per docente ordinato.
     *
     * @param[in] selezionate Prenotazioni già filtrate.
     * @return Mappa ordinata per cognome e nome del docente, con le sue prenotazioni ordinate.
     */
    private static Map<Docente, List<Prenotazione>> raggruppaPerDocente(
            List<Prenotazione> selezionate) {
        List<Prenotazione> ordinate = new ArrayList<>(selezionate);
        ordinate.sort(Comparator.<Prenotazione>naturalOrder());
        Map<Docente, List<Prenotazione>> perDocente = new LinkedHashMap<>();
        for (Prenotazione p : ordinate) {
            perDocente.computeIfAbsent(p.getDocente(), d -> new ArrayList<>()).add(p);
        }
        List<Docente> docenti = new ArrayList<>(perDocente.keySet());
        docenti.sort(Comparator.<Docente>naturalOrder());
        Map<Docente, List<Prenotazione>> ordinati = new LinkedHashMap<>();
        for (Docente docente : docenti) {
            ordinati.put(docente, perDocente.get(docente));
        }
        return ordinati;
    }

    /**
     * @brief Invia l'avviso di variazione della strumentazione ai docenti coinvolti (FI6.9, FI6.16).
     *
     * Va chiamato solo dopo che l'Operatore ha confermato l'invio (FI6.8,
     * FI6.10, FI6.15). Ogni docente di `avviso.getDocenti()` riceve una sola
     * e-mail con le dotazioni rimosse o aggiunte (in base a `avviso.getTipo()`)
     * e le proprie prenotazioni future nell'aula.
     *
     * @pre `avviso != null`; la modifica dell'aula è già salvata.
     * @post L'avviso ricevuto non viene modificato.
     *
     * @param[in] avviso Dati della modifica dell'aula, inclusi il tipo di
     *            variazione, i docenti interessati, le dotazioni variate e le
     *            prenotazioni future da comunicare.
     * @return Esito degli invii, con un indirizzo per ogni docente dell'avviso;
     *         è vuoto se non ci sono docenti da avvisare.
     * @see CompositoreMessaggi#perditaStrumentazione(AvvisoStrumentazione, Docente)
     * @see CompositoreMessaggi#nuovaStrumentazione(AvvisoStrumentazione, Docente)
     * @see AvvisoStrumentazione#getDocenti()
     * @see EsitoInvio
     */
    public EsitoInvio inviaAvvisoStrumentazione(AvvisoStrumentazione avviso) {
        List<Messaggio> messaggi = new ArrayList<>();
        for (Docente docente : avviso.getDocenti()) {
            messaggi.add(avviso.getTipo() == AvvisoStrumentazione.Tipo.AGGIUNTA
                    ? compositore.nuovaStrumentazione(avviso, docente)
                    : compositore.perditaStrumentazione(avviso, docente));
        }
        return invia(messaggi);
    }

    /**
     * @brief Invia i messaggi uno alla volta e registra l'esito di ciascuno.
     *
     * È la parte comune a tutte le notifiche. Se un invio non riesce,
     * l'indirizzo è registrato tra i non raggiunti e si prosegue con i
     * messaggi successivi.
     *
     * @pre `messaggi != null`
     * @pre I destinatari dei messaggi sono tutti distinti.
     * @post Viene registrato nell'esito un risultato per ciascun messaggio
     *       ricevuto, senza interrompere l'elaborazione in caso di invio
     *       non riuscito.
     *
     * @param[in] messaggi Messaggi da inviare; può essere vuota.
     * @return L'esito con un destinatario tra i raggiunti e i non
     *         raggiunti per ogni messaggio elaborato; vuoto se la
     *         lista ricevuta non contiene messaggi.
     * @see ServizioPosta#invia(Messaggio)
     * @see EsitoInvio#registraInviato(String)
     * @see EsitoInvio#registraNonRaggiunto(String)
     */
    private EsitoInvio invia(List<Messaggio> messaggi) {
        EsitoInvio esito = new EsitoInvio();
        for (Messaggio messaggio : messaggi) {
            try {
                posta.invia(messaggio);
                esito.registraInviato(messaggio.getDestinatario());
            } catch (InvioNonRiuscitoException e) {
                // l'operazione è già salvata: l'errore diventa un dato dell'esito (FI6.12)
                esito.registraNonRaggiunto(messaggio.getDestinatario());
            }
        }
        return esito;
    }
}
