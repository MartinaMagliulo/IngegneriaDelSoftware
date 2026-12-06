/**
 * @file InvioNonRiuscitoException.java
 * @brief Definisce l'eccezione InvioNonRiuscitoException.
 * @author Daniele Iannone
 * @date 6 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.notifiche;

/**
 * @brief Segnala che un messaggio di posta non è stato consegnato al server.
 *
 * Le cause possibili sono: server SMTP non raggiungibile o senza risposta
 * entro il tempo limite (NF18), credenziali errate, indirizzo rifiutato.
 *
 * La solleva ServizioPosta#invia(Messaggio) e la intercetta ServizioNotifiche,
 * che registra l'indirizzo tra i non raggiunti di EsitoInvio: l'eccezione non
 * arriva ai gestori, perché un invio non riuscito non annulla l'operazione che
 * lo ha generato (FI6.12).
 *
 * È un'eccezione controllata.
 *
 * @see ServizioPosta#invia(Messaggio)
 * @see EsitoInvio#getNonRaggiunti()
 */
public class InvioNonRiuscitoException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea l'eccezione con una descrizione dell'errore.
     *
     * @param[in] messaggio Descrizione dell'errore.
     * @see InvioNonRiuscitoException#InvioNonRiuscitoException(String, Throwable)
     */
    public InvioNonRiuscitoException(String messaggio) {
        super(messaggio);
    }

    /**
     * @brief Crea l'eccezione a partire dall'errore del meccanismo di invio.
     *
     * @param[in] messaggio Descrizione dell'errore.
     * @param[in] causa Errore originale della libreria di posta, conservato
     *                  per la diagnosi.
     * @see InvioNonRiuscitoException#InvioNonRiuscitoException(String)
     */
    public InvioNonRiuscitoException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
