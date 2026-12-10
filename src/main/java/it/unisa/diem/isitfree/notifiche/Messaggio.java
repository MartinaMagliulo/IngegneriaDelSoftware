/**
 * @file Messaggio.java
 * @brief Definisce la classe Messaggio.
 * @author Daniele Iannone
 * @date 10 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.notifiche;

import it.unisa.diem.isitfree.util.ConfrontoTesti;

/**
 * @brief Messaggio di posta elettronica pronto per essere inviato.
 *
 * È il dato scambiato tra chi scrive il testo (CompositoreMessaggi) e chi lo
 * consegna (ServizioPosta). Il mittente non ne fa parte: è un parametro di
 * configurazione del servizio di posta (IS2).
 *
 * È un oggetto valore immutabile.
 *
 * @invariant `destinatario`, `oggetto` e `corpo` non sono `null`;
 *            `destinatario` e `oggetto` non sono vuoti.
 * @see CompositoreMessaggi
 * @see ServizioPosta#invia(Messaggio)
 */
public final class Messaggio {

    /** @brief Messaggio dell'eccezione per un messaggio incompleto. */
    private static final String MESSAGGIO_INCOMPLETO =
            "Destinatario e oggetto non possono essere vuoti e il corpo non può essere null";

    private final String destinatario;
    private final String oggetto;
    private final String corpo;

    /**
     * @brief Crea un messaggio.
     *
     * @pre `destinatario`, `oggetto` e `corpo` non sono `null`;
     *      `destinatario` e `oggetto` non sono vuoti.
     * @post I tre valori sono quelli ricevuti e non cambiano più.
     *
     * @param[in] destinatario Indirizzo e-mail del destinatario.
     * @param[in] oggetto Oggetto del messaggio.
     * @param[in] corpo Testo del messaggio.
     * @throws IllegalArgumentException se la precondizione non è rispettata.
     * @see CompositoreMessaggi
     */
    public Messaggio(String destinatario, String oggetto, String corpo) {
        if (ConfrontoTesti.vuoto(destinatario) || ConfrontoTesti.vuoto(oggetto) || corpo == null) {
            throw new IllegalArgumentException(MESSAGGIO_INCOMPLETO);
        }
        this.destinatario = destinatario;
        this.oggetto = oggetto;
        this.corpo = corpo;
    }

    /**
     * @brief Restituisce l'indirizzo del destinatario.
     * @return L'indirizzo e-mail, mai vuoto.
     * @see EsitoInvio
     */
    public String getDestinatario() {
        return destinatario;
    }

    /**
     * @brief Restituisce l'oggetto del messaggio.
     * @return L'oggetto, mai vuoto.
     */
    public String getOggetto() {
        return oggetto;
    }

    /**
     * @brief Restituisce il testo del messaggio.
     * @return Il corpo del messaggio, mai `null`.
     */
    public String getCorpo() {
        return corpo;
    }
}
