/**
 * @file ServizioPosta.java
 * @brief Definisce l'interfaccia ServizioPosta.
 * @author Daniele Iannone
 * @date 6 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.notifiche;

/**
 * @brief Consegna di un messaggio di posta elettronica.
 *
 * È l'astrazione da cui dipende ServizioNotifiche: chi decide a chi scrivere
 * non conosce il protocollo usato per spedire. La realizzano
 * it.unisa.diem.isitfree.notifiche.smtp.PostaSmtp e, nei test, un servizio
 * finto che registra i messaggi ricevuti o fallisce a comando.
 *
 * Riceve solo ciò che serve per spedire (destinatario, oggetto, corpo): non
 * conosce prenotazioni, aule o docenti.
 *
 * @see Messaggio
 * @see ServizioNotifiche
 * @see InvioNonRiuscitoException
 */
public interface ServizioPosta {

    /**
     * @brief Invia un messaggio al suo destinatario.
     *
     * @pre `messaggio != null`
     * @post Se il metodo termina normalmente, il messaggio è stato consegnato
     *       al server di posta.
     * @post Il metodo termina, normalmente o con l'eccezione, entro il tempo
     *       limite previsto dalla realizzazione (NF18).
     *
     * @param[in] messaggio Messaggio da inviare.
     * @throws InvioNonRiuscitoException se il messaggio non è stato
     *         consegnato: server non raggiungibile o senza risposta entro il
     *         tempo limite, credenziali errate, indirizzo rifiutato.
     * @see Messaggio
     * @see InvioNonRiuscitoException
     */
    void invia(Messaggio messaggio) throws InvioNonRiuscitoException;
}
