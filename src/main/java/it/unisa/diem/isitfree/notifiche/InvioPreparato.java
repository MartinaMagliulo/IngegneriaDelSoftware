/**
 * @file InvioPreparato.java
 * @brief Definisce la classe InvioPreparato.
 * @author Massimiliano Spadoni
 * @date 14 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.notifiche;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief E-mail già decise e composte dopo un'operazione, pronte per essere consegnate.
 *
 * Separa il momento in cui si decide che cosa scrivere da quello in cui si
 * scrive al server di posta. ServizioNotifiche decide i destinatari e fa
 * comporre i messaggi subito dopo il salvataggio dell'operazione (FI6.11),
 * leggendo i dati appena salvati; la consegna, che con un server SMTP remoto
 * può richiedere fino a 10 secondi per messaggio (NF18), avviene quando chi
 * ha ricevuto l'oggetto chiama invia(). L'interfaccia grafica la esegue su un
 * thread separato, così l'Operatore può continuare a lavorare.
 *
 * I messaggi sono oggetti valore immutabili e sono copiati alla costruzione:
 * invia() si può chiamare da un thread diverso da quello che ha creato
 * l'oggetto, anche se nel frattempo l'archivio cambia.
 *
 * Come in ServizioNotifiche, un invio non riuscito non solleva eccezioni:
 * l'indirizzo è registrato tra i non raggiunti dell'EsitoInvio (FI6.12,
 * FI6.13) e i messaggi successivi sono inviati comunque.
 *
 * @invariant La lista dei messaggi non cambia dopo la costruzione e i
 *            destinatari sono tutti distinti.
 * @see ServizioNotifiche
 * @see EsitoInvio
 * @see ServizioPosta
 */
public final class InvioPreparato {

    /** @brief Messaggio dell'eccezione per un invio già eseguito. */
    private static final String MESSAGGIO_GIA_INVIATO = "Le e-mail sono già state inviate";

    /** @brief Servizio che consegna i messaggi; `null` solo per l'invio vuoto. */
    private final ServizioPosta posta;

    /** @brief Messaggi da consegnare, nell'ordine di invio. */
    private final List<Messaggio> messaggi;

    /** @brief `true` dopo la prima chiamata a invia(). */
    private boolean inviato;

    /**
     * @brief Crea un invio con i messaggi indicati.
     *
     * È usato da ServizioNotifiche, che garantisce destinatari distinti.
     *
     * @pre `messaggi != null`; se `messaggi` non è vuota, `posta != null`.
     * @pre I destinatari dei messaggi sono tutti distinti.
     * @post getDestinatari() riporta i destinatari nell'ordine di `messaggi`.
     *
     * @param[in] posta Servizio che consegnerà i messaggi.
     * @param[in] messaggi Messaggi da consegnare; la lista è copiata.
     */
    InvioPreparato(ServizioPosta posta, List<Messaggio> messaggi) {
        this.posta = posta;
        this.messaggi = Collections.unmodifiableList(new ArrayList<>(messaggi));
    }

    /**
     * @brief Restituisce un invio senza messaggi.
     *
     * Serve alle operazioni che non richiedono e-mail, ad esempio la
     * cancellazione delle prenotazioni di un docente che non ne ha (FI6.7).
     *
     * @post `isVuoto() == true`
     *
     * @return Un invio vuoto; invia() restituisce un esito vuoto.
     */
    public static InvioPreparato vuoto() {
        return new InvioPreparato(null, Collections.<Messaggio>emptyList());
    }

    /**
     * @brief Dice se non c'è nessuna e-mail da inviare.
     *
     * @return `true` se l'operazione non richiede e-mail.
     */
    public boolean isVuoto() {
        return messaggi.isEmpty();
    }

    /**
     * @brief Restituisce gli indirizzi a cui saranno inviate le e-mail.
     *
     * L'interfaccia grafica li mostra mentre l'invio è in corso.
     *
     * @return Lista non modificabile degli indirizzi, nell'ordine di invio;
     *         vuota se non c'è nulla da inviare.
     */
    public List<String> getDestinatari() {
        List<String> destinatari = new ArrayList<>();
        for (Messaggio messaggio : messaggi) {
            destinatari.add(messaggio.getDestinatario());
        }
        return Collections.unmodifiableList(destinatari);
    }

    /**
     * @brief Consegna i messaggi uno alla volta e registra l'esito di ciascuno.
     *
     * Se un invio non riesce, l'indirizzo è registrato tra i non raggiunti e
     * si prosegue con i messaggi successivi (FI6.12, FI6.13). Può durare
     * alcuni secondi per messaggio (NF18): l'interfaccia grafica non lo
     * chiama sul proprio thread.
     *
     * @pre invia() non è già stato chiamato su questo oggetto.
     * @post Ogni destinatario compare nell'esito tra i raggiunti oppure tra i
     *       non raggiunti.
     *
     * @return L'esito, con un indirizzo per ogni messaggio; vuoto se non
     *         c'era nulla da inviare.
     * @throws IllegalStateException se le e-mail sono già state inviate.
     * @see ServizioPosta#invia(Messaggio)
     * @see EsitoInvio#registraInviato(String)
     * @see EsitoInvio#registraNonRaggiunto(String)
     */
    public synchronized EsitoInvio invia() {
        if (inviato) {
            throw new IllegalStateException(MESSAGGIO_GIA_INVIATO);
        }
        inviato = true;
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
