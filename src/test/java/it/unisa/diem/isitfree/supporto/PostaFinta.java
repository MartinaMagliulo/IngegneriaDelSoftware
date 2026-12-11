/**
 * @file PostaFinta.java
 * @brief Definisce il doppio di test PostaFinta.
 * @author Daniele Iannone
 * @date 11 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.supporto;

import it.unisa.diem.isitfree.notifiche.InvioNonRiuscitoException;
import it.unisa.diem.isitfree.notifiche.Messaggio;
import it.unisa.diem.isitfree.notifiche.ServizioPosta;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * @brief Servizio di posta finto, per i test: registra i messaggi invece di spedirli.
 *
 * Permette di verificare le decisioni sulle notifiche (quante e-mail, a chi,
 * con quale testo) senza un server di posta. Con fallisciPer() simula un
 * destinatario che il server non raggiunge: per quell'indirizzo invia()
 * solleva InvioNonRiuscitoException, come PostaSmtp.
 *
 * @see ServizioPosta
 * @see it.unisa.diem.isitfree.notifiche.smtp.PostaSmtp
 */
public class PostaFinta implements ServizioPosta {

    /** @brief Messaggio dell'eccezione simulata: indirizzo del destinatario. */
    private static final String MESSAGGIO_GUASTO = "Invio a %s non riuscito (guasto simulato)";

    /** @brief Tutti i messaggi ricevuti da invia(), anche quelli non consegnati. */
    private final List<Messaggio> ricevuti = new ArrayList<>();

    /** @brief Messaggi consegnati, nell'ordine di invio. */
    private final List<Messaggio> inviati = new ArrayList<>();

    /** @brief Indirizzi, in minuscolo, per cui l'invio fallisce. */
    private final Set<String> irraggiungibili = new HashSet<>();

    /**
     * @brief Fa fallire tutti gli invii a un indirizzo.
     *
     * @param[in] indirizzo Indirizzo da rendere irraggiungibile; il confronto
     *                      non distingue maiuscole e minuscole.
     */
    public void fallisciPer(String indirizzo) {
        irraggiungibili.add(indirizzo.toLowerCase(Locale.ROOT));
    }

    /**
     * @brief Restituisce i messaggi consegnati.
     * @return Lista non modificabile, nell'ordine di invio.
     */
    public List<Messaggio> getInviati() {
        return Collections.unmodifiableList(new ArrayList<>(inviati));
    }

    /**
     * @brief Restituisce tutti i messaggi ricevuti, consegnati o no.
     * @return Lista non modificabile, nell'ordine delle chiamate a invia().
     */
    public List<Messaggio> getRicevuti() {
        return Collections.unmodifiableList(new ArrayList<>(ricevuti));
    }

    /**
     * @brief Restituisce i destinatari dei messaggi consegnati.
     * @return Lista non modificabile degli indirizzi, nell'ordine di invio.
     */
    public List<String> getDestinatari() {
        List<String> destinatari = new ArrayList<>();
        for (Messaggio messaggio : inviati) {
            destinatari.add(messaggio.getDestinatario());
        }
        return Collections.unmodifiableList(destinatari);
    }

    /**
     * @brief Registra il messaggio, oppure simula un invio non riuscito.
     *
     * @param[in] messaggio Messaggio da inviare.
     * @throws InvioNonRiuscitoException se il destinatario è stato indicato
     *         con fallisciPer().
     */
    @Override
    public void invia(Messaggio messaggio) throws InvioNonRiuscitoException {
        ricevuti.add(messaggio);
        String destinatario = messaggio.getDestinatario();
        if (irraggiungibili.contains(destinatario.toLowerCase(Locale.ROOT))) {
            throw new InvioNonRiuscitoException(String.format(MESSAGGIO_GUASTO, destinatario));
        }
        inviati.add(messaggio);
    }
}
