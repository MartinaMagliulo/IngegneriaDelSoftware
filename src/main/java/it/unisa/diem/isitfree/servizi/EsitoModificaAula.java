/**
 * @file EsitoModificaAula.java
 * @brief Definisce la classe EsitoModificaAula.
 * @author Daniele Iannone
 * @date 13 dicembre 2026
 * @version 1.1
 */
package it.unisa.diem.isitfree.servizi;

import it.unisa.diem.isitfree.notifiche.AvvisoStrumentazione;
import java.util.Optional;

/**
 * @brief Risultato della modifica di un'aula (UC2), con le proposte di avviso che ne seguono.
 *
 * Una modifica salvata può produrre fino a due proposte di avviso per i docenti
 * con prenotazioni future nell'aula, entrambe da sottoporre alla conferma
 * dell'Operatore prima dell'invio:
 * - se ha rimosso dotazioni, la proposta di avviso di perdita di strumentazione
 *   (UC16, FI6.8);
 * - se ha aggiunto dotazioni, la proposta di avviso di nuova strumentazione
 *   (UC18, FI6.15).
 *
 * È un oggetto immutabile; lo crea GestoreAule#modifica.
 *
 * @invariant Se presente, `avvisoPerdita` ha tipo
 *            {@link AvvisoStrumentazione.Tipo#PERDITA}.
 * @invariant Se presente, `avvisoNuovaStrumentazione` ha tipo
 *            {@link AvvisoStrumentazione.Tipo#AGGIUNTA}.
 * @see GestoreAule#modifica
 * @see GestoreAule#inviaAvviso(AvvisoStrumentazione)
 * @see AvvisoStrumentazione
 */
public class EsitoModificaAula {

    private final AvvisoStrumentazione avvisoPerdita;
    private final AvvisoStrumentazione avvisoNuovaStrumentazione;

    /**
     * @brief Crea il risultato della modifica.
     *
     * @pre Se `avvisoPerdita != null`, il suo tipo è {@link AvvisoStrumentazione.Tipo#PERDITA}.
     * @pre Se `avvisoNuovaStrumentazione != null`, il suo tipo è
     *      {@link AvvisoStrumentazione.Tipo#AGGIUNTA}.
     *
     * @param[in] avvisoPerdita Proposta di avviso per le dotazioni rimosse,
     *                          oppure `null` se non è necessaria.
     * @param[in] avvisoNuovaStrumentazione Proposta di avviso per le dotazioni
     *                                      aggiunte, oppure `null` se non è
     *                                      necessaria.
     * @throws IllegalArgumentException se una proposta ha un tipo incoerente.
     */
    public EsitoModificaAula(AvvisoStrumentazione avvisoPerdita,
            AvvisoStrumentazione avvisoNuovaStrumentazione) {
        if (avvisoPerdita != null
                && avvisoPerdita.getTipo() != AvvisoStrumentazione.Tipo.PERDITA) {
            throw new IllegalArgumentException(
                    "L'avviso di perdita deve avere tipo PERDITA");
        }
        if (avvisoNuovaStrumentazione != null
                && avvisoNuovaStrumentazione.getTipo() != AvvisoStrumentazione.Tipo.AGGIUNTA) {
            throw new IllegalArgumentException(
                    "L'avviso di nuova strumentazione deve avere tipo AGGIUNTA");
        }
        this.avvisoPerdita = avvisoPerdita;
        this.avvisoNuovaStrumentazione = avvisoNuovaStrumentazione;
    }

    /**
     * @brief Restituisce la proposta di avviso per la strumentazione rimossa (UC16).
     *
     * @return La proposta da mostrare all'Operatore, oppure `Optional.empty()`
     *         se la modifica non ha rimosso dotazioni o l'aula non ha
     *         prenotazioni future.
     * @see GestoreAule#inviaAvviso(AvvisoStrumentazione)
     */
    public Optional<AvvisoStrumentazione> getAvvisoPerdita() {
        return Optional.ofNullable(avvisoPerdita);
    }

    /**
     * @brief Restituisce la proposta di avviso per la nuova strumentazione (UC18).
     *
     * @return La proposta da mostrare all'Operatore, oppure `Optional.empty()`
     *         se la modifica non ha aggiunto dotazioni o l'aula non ha
     *         prenotazioni future.
     * @see GestoreAule#inviaAvviso(AvvisoStrumentazione)
     */
    public Optional<AvvisoStrumentazione> getAvvisoNuovaStrumentazione() {
        return Optional.ofNullable(avvisoNuovaStrumentazione);
    }
}
