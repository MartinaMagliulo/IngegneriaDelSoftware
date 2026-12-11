/**
 * @file OperazioneNonConsentitaException.java
 * @brief Definisce l'eccezione OperazioneNonConsentitaException.
 * @author Daniele Iannone
 * @date 11 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.servizi;

/**
 * @brief Segnala che un'operazione richiesta non è permessa nello stato attuale dell'archivio.
 *
 * La sollevano i gestori in tre casi: eliminazione di un'aula con
 * prenotazioni associate (FI1.6), eliminazione di un docente con prenotazioni
 * associate (FI2.6), modifica di una prenotazione già iniziata o passata
 * (FI4.11).
 *
 * L'interfaccia grafica evita di arrivare a questa eccezione chiedendo prima
 * ai gestori (`contaPrenotazioni`, `modificabile`); i gestori ripetono
 * comunque il controllo, perché la correttezza dell'archivio non deve
 * dipendere da chi chiama.
 *
 * È un'eccezione controllata.
 *
 * @see GestoreAule#elimina(Aula)
 * @see GestoreDocenti#elimina(Docente)
 * @see GestorePrenotazioni#modifica
 */
public class OperazioneNonConsentitaException extends Exception {
    /**
     * @brief Identificatore di versione usato durante la serializzazione
     *        dell'eccezione.
     */
    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea l'eccezione associandole il motivo del rifiuto.
     *
     * Il messaggio viene passato alla classe base `Exception` e può
     * essere recuperato con `getMessage()`: l'interfaccia grafica lo mostra
     * all'Operatore così com'è.
     *
     * @param[in] messaggio Messaggio che descrive il motivo per cui l'operazione
     *                      richiesta non è consentita. Può essere `null`,
     *                      come previsto dal costruttore della classe base.
     * @see GestorePrenotazioni#modificabile(Prenotazione)
     */
    public OperazioneNonConsentitaException(String messaggio) {
        super(messaggio);
    }
}
