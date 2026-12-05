/**
 * @file PersistenzaException.java
 * @brief Definisce l'eccezione PersistenzaException.
 * @author Federica Salerno
 * @date 5 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.persistenza;

/**
 * @brief Segnala che una lettura o un salvataggio nell'archivio permanente non è riuscito.
 *
 * È l'unico tipo di errore di salvataggio che la logica applicativa conosce:
 * gli errori del meccanismo usato (es. `SQLException`) sono tradotti in questa
 * eccezione e non escono dal livello di persistenza.
 *
 * All'avvio indica che il database non è raggiungibile (FI5.5, FI5.7); durante
 * un'operazione indica che il salvataggio non è riuscito e che nulla è stato
 * salvato (FI5.6, FI5.8, NF9).
 *
 * È un'eccezione controllata: chi chiama un'operazione che può sollevarla è
 * obbligato a gestirla.
 *
 * @see DepositoAule
 * @see DepositoDocenti
 * @see DepositoPrenotazioni
 */
public class PersistenzaException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea l'eccezione con una descrizione dell'errore.
     *
     * @param[in] messaggio Descrizione dell'errore.
     * @see PersistenzaException#PersistenzaException(String, Throwable)
     */
    public PersistenzaException(String messaggio) {
        super(messaggio);
    }

    /**
     * @brief Crea l'eccezione a partire dall'errore del meccanismo di salvataggio.
     *
     * @param[in] messaggio Descrizione dell'errore.
     * @param[in] causa Errore originale (es. una `SQLException`), conservato
     *                  per la diagnosi.
     * @see PersistenzaException#PersistenzaException(String)
     */
    public PersistenzaException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
