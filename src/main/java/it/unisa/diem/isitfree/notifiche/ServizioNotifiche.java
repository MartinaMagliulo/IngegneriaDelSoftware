/**
 * @file ServizioNotifiche.java
 * @brief Definisce la classe ServizioNotifiche.
 * @author Daniele Iannone
 * @date 13 dicembre 2026
 * @version 1.2
 **/
package it.unisa.diem.isitfree.notifiche;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
     * @brief Invia l'avviso di nuova strumentazione ai docenti con prenotazioni future nell'aula (FI6.15, FI6.16).
     *
     * È chiamato da it.unisa.diem.isitfree.servizi.GestoreAule dopo aver
     * salvato una modifica che aggiunge dotazioni, senza chiedere conferma
     * all'Operatore (UC18). Le prenotazioni già iniziate o passate al
     * momento attuale sono escluse. Le altre sono raggruppate per docente:
     * ogni docente riceve una sola e-mail con le dotazioni aggiunte e le
     * proprie prenotazioni future nell'aula, in ordine di data e ora di
     * inizio. Le e-mail sono inviate nell'ordine dei docenti (per cognome e
     * nome).
     *
     * @pre `aula != null`; `aggiunte != null` e non è vuoto;
     *      `prenotazioni != null` e tutte le prenotazioni sono nell'aula.
     * @pre La modifica dell'aula è già salvata (FI6.11).
     * @post Aula e prenotazioni non sono modificate.
     *
     * @param[in] aula Aula modificata, con i dati aggiornati.
     * @param[in] aggiunte Dotazioni che l'aula ha acquistato con la modifica.
     * @param[in] prenotazioni Prenotazioni dell'aula da considerare.
     * @return L'esito, con un indirizzo per ogni docente avvisato; esito
     *         vuoto se nessuna prenotazione è futura.
     * @see CompositoreMessaggi#nuovaStrumentazione(Aula, Set<Dotazione>, Docente, List<Prenotazione>)
     * @see EsitoInvio
     */
    public EsitoInvio notificaNuovaStrumentazione(Aula aula, Set<Dotazione> aggiunte,
            List<Prenotazione> prenotazioni) {
        Map<Docente, List<Prenotazione>> perDocente = futurePerDocente(prenotazioni);
        List<Messaggio> messaggi = new ArrayList<>();
        for (Map.Entry<Docente, List<Prenotazione>> voce : perDocente.entrySet()) {
            messaggi.add(compositore.nuovaStrumentazione(aula, aggiunte, voce.getKey(),
                    voce.getValue()));
        }
        return invia(messaggi);
    }

    /**
     * @brief Raggruppa per docente le prenotazioni non ancora iniziate.
     *
     * È la parte comune agli invii che scrivono una sola e-mail per docente
     * (FI6.6, FI6.7, FI6.16).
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
        future.sort(Comparator.<Prenotazione>naturalOrder());
        Map<Docente, List<Prenotazione>> perDocente = new LinkedHashMap<>();
        for (Prenotazione p : future) {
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
     * @brief Invia l'avviso di perdita di strumentazione ai docenti coinvolti (FI6.9).
     *
     * Va chiamato solo dopo che l'Operatore ha confermato l'invio (FI6.8,
     * FI6.10). Ogni docente di `avviso.getDocenti()` riceve una sola e-mail
     * con le dotazioni rimosse e le proprie prenotazioni future nell'aula.
     *
     * @pre `avviso != null`; la modifica dell'aula è già salvata.
     * @post L'avviso ricevuto non viene modificato.
     *
     * @param[in] avviso Dati della modifica dell'aula, inclusi i docenti
     *            interessati, le dotazioni rimosse e le prenotazioni 
     *            future da comunicare.
     * @return Esito degli invii, con un indirizzo per ogni docente dell'avviso;
     *         è vuoto se non ci sono docenti da avvisare.
     * @see CompositoreMessaggi#perditaStrumentazione(AvvisoStrumentazione, Docente)
     * @see AvvisoStrumentazione#getDocenti()
     * @see EsitoInvio
     */
    public EsitoInvio inviaAvvisoStrumentazione(AvvisoStrumentazione avviso) {
        List<Messaggio> messaggi = new ArrayList<>();
        for (Docente docente : avviso.getDocenti()) {
            messaggi.add(compositore.perditaStrumentazione(avviso, docente));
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
