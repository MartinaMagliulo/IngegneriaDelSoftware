/**
 * @file GestoreAule.java
 * @brief Definisce la classe GestoreAule.
 * @author Daniele Iannone
 * @date 6 dicembre 2026
 * @version 1.0
**/
package it.unisa.diem.isitfree.servizi;

import it.unisa.diem.isitfree.dominio.Archivio;
import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.CriteriAule;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.notifiche.AvvisoStrumentazione;
import it.unisa.diem.isitfree.notifiche.EsitoInvio;
import it.unisa.diem.isitfree.notifiche.ServizioNotifiche;
import it.unisa.diem.isitfree.persistenza.DepositoAule;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.time.Clock;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * @brief Realizza i casi d'uso della sezione Aule (BF1: UC1-UC4) e avvia UC16.
 *
 * Ogni metodo che modifica l'archivio segue gli stessi passi, nello stesso
 * ordine:
 * -# costruisce l'aula candidata (il costruttore controlla i dati);
 * -# verifica le regole che richiedono l'archivio;
 * -# salva nel deposito;
 * -# aggiorna l'archivio in memoria, solo se il salvataggio è riuscito (FI5.6);
 * -# prepara l'eventuale notifica.
 *
 * Di conseguenza, se un metodo solleva un'eccezione, l'archivio in memoria e
 * quello permanente sono rimasti com'erano.
 *
 * Il gestore riceve nel costruttore gli oggetti di cui ha bisogno e dipende
 * dal deposito solo tramite l'interfaccia DepositoAule.
 *
 * @see Archivio
 * @see DepositoAule
 * @see ServizioNotifiche
 * @see GestoreDocenti
 * @see GestorePrenotazioni
 * 
 * @invariant I riferimenti ad archivio, deposito, servizio di notifiche e
 *            orologio sono inizializzati alla costruzione e non vengono
 *            sostituiti durante la vita dell'oggetto.
 */
public class GestoreAule {

    /**
     * @brief Archivio condiviso in memoria, contenente le aule e le altre
     *        entità del sistema.
     */
    private final Archivio archivio;

    /**
     * @brief Deposito persistente utilizzato per inserire, aggiornare ed
     *        eliminare le aule.
     */
    private final DepositoAule deposito;

    /**
     * @brief Servizio delegato alla preparazione e all'invio delle notifiche
     *        relative alle modifiche delle aule.
     */
    private final ServizioNotifiche notifiche;

    /**
     * @brief Orologio utilizzato per ottenere il momento corrente durante
     *        i controlli temporali.
     */
    private final Clock orologio;

    /**
     * @brief Crea il gestore.
     *
     * @pre `archivio != null'.
     * @pre `deposito != null'.
     * @pre `notifiche != null'.
     * @pre `orologio != null`.
     * @post Il gestore conserva i riferimenti agli oggetti ricevuti.
     *
     * @param[in] archivio Archivio in memoria, condiviso con gli altri gestori.
     * @param[in] deposito Deposito in cui salvare le aule.
     * @param[in] notifiche Servizio che invia le e-mail ai docenti.
     * @param[in] orologio Orologio da cui leggere il momento attuale.
     * @see CaricatoreArchivio#carica()
     */
    public GestoreAule(Archivio archivio, DepositoAule deposito, ServizioNotifiche notifiche,
            Clock orologio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca le aule che soddisfano i criteri indicati (UC4).
     *
     * Lavora sull'archivio in memoria, senza accedere al database.
     *
     * @pre `criteri != null`
     * @post L'archivio non è modificato.
     *
     * @param[in] criteri Criteri di ricerca; senza criteri impostati la
     *                    ricerca restituisce tutte le aule (FI1.7).
     * @return Le aule dell'archivio che soddisfano tutti i criteri (FI1.14),
     *         ordinate per codice; lista vuota se nessuna li soddisfa.
     * @see CriteriAule#soddisfa(Aula)
     * @see Archivio#getAule()
     */
    public List<Aula> cerca(CriteriAule criteri) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce una nuova aula (UC1).
     *
     * @pre `dotazioni != null` (l'insieme può essere vuoto).
     * @post Se il metodo termina normalmente, l'aula restituita è salvata nel
     *       deposito ed è presente nell'archivio.
     * @post Se il metodo solleva un'eccezione, archivio e deposito non sono
     *       cambiati.
     *
     * @param[in] codice Codice identificativo univoco.
     * @param[in] nome Nome dell'aula.
     * @param[in] edificio Edificio in cui si trova l'aula.
     * @param[in] piano Piano dell'edificio.
     * @param[in] capienza Numero di posti.
     * @param[in] dotazioni Strumentazione dell'aula (FI1.15).
     * @return L'aula creata e registrata.
     * @throws DatiNonValidiException se un campo obbligatorio è vuoto (FI1.3),
     *         la capienza non è maggiore di zero (FI1.13) oppure esiste già
     *         un'aula con lo stesso codice, senza distinguere maiuscole e
     *         minuscole (FI1.2; campo riportato: `codice`).
     * @throws PersistenzaException se il salvataggio non riesce (FI5.6, FI5.8).
     * @see Archivio#aggiungiAula(Aula)
     * @see DepositoAule#inserisci(Aula)
     */
    public Aula inserisci(String codice, String nome, String edificio, int piano, int capienza,
            Set<Dotazione> dotazioni) throws DatiNonValidiException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica i dati di un'aula e prepara l'eventuale avviso ai docenti (UC2, UC16).
     *
     * Il codice non è modificabile (FI1.4). Se la modifica rimuove almeno una
     * dotazione e l'aula ha prenotazioni non ancora iniziate, il metodo
     * restituisce la proposta di avviso (FI6.8): l'interfaccia grafica la
     * mostra all'Operatore e, se conferma, chiama inviaAvviso(). Il metodo
     * non invia e-mail.
     *
     * @pre `aula != null` ed è presente nell'archivio; `dotazioni != null`.
     * @post Se il metodo termina normalmente, `aula` è lo stesso oggetto di
     *       prima, contiene i nuovi dati e la modifica è salvata nel deposito.
     * @post Il risultato è presente se e solo se sono state rimosse dotazioni
     *       e l'aula ha almeno una prenotazione non ancora iniziata.
     * @post Se il metodo solleva un'eccezione, `aula`, archivio e deposito
     *       non sono cambiati.
     *
     * @param[in,out] aula Aula da modificare.
     * @param[in] nome Nuovo nome.
     * @param[in] edificio Nuovo edificio.
     * @param[in] piano Nuovo piano.
     * @param[in] capienza Nuova capienza.
     * @param[in] dotazioni Nuova strumentazione.
     * @return La proposta di avviso di perdita di strumentazione, oppure un
     *         risultato vuoto se l'avviso non è necessario.
     * @throws DatiNonValidiException se un campo obbligatorio è vuoto (FI1.3)
     *         o la capienza non è maggiore di zero (FI1.13).
     * @throws PersistenzaException se il salvataggio non riesce (FI5.6, FI5.8).
     * @see Aula#aggiornaDa(Aula)
     * @see Aula#dotazioniRimosseIn(Aula)
     * @see DepositoAule#aggiorna(Aula)
     * @see #inviaAvviso(AvvisoStrumentazione)
     */
    public AvvisoStrumentazione modifica(Aula aula, String nome, String edificio,
            int piano, int capienza, Set<Dotazione> dotazioni)
            throws DatiNonValidiException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Invia ai docenti l'avviso di perdita di strumentazione (UC16).
     *
     * Va chiamato solo se l'Operatore ha scelto di inviare l'avviso; se
     * rifiuta, non si chiama nulla e la modifica dell'aula resta valida
     * (FI6.10).
     *
     * @pre `avviso != null` ed è il risultato dell'ultima chiamata a modifica().
     * @post Archivio e deposito non sono cambiati.
     *
     * @param[in] avviso Proposta di avviso restituita da modifica().
     * @return L'esito dell'invio, con i docenti avvisati (FI6.14) e gli
     *         indirizzi non raggiunti (FI6.13).
     * @see #modifica
     * @see ServizioNotifiche#inviaAvvisoStrumentazione(AvvisoStrumentazione)
     */
    public EsitoInvio inviaAvviso(AvvisoStrumentazione avviso) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Conta le prenotazioni associate a un'aula, passate e future.
     *
     * L'interfaccia grafica lo chiama prima di chiedere conferma
     * dell'eliminazione: se il risultato è maggiore di zero mostra il numero
     * e non procede (FI1.18).
     *
     * @pre `aula != null`
     * @post L'archivio non è modificato.
     *
     * @param[in] aula Aula da esaminare.
     * @return Il numero di prenotazioni che riferiscono l'aula; zero se
     *         l'aula può essere eliminata.
     * @see #elimina(Aula)
     * @see Archivio#prenotazioniDi(Aula)
     */
    public int contaPrenotazioni(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina un'aula senza prenotazioni (UC3).
     *
     * Ripete il controllo sulle prenotazioni associate anche se
     * l'interfaccia grafica lo ha già fatto con contaPrenotazioni().
     *
     * @pre `aula != null` 
     * @pre aula è presente nell'archivio.
     * @post Se il metodo termina normalmente, l'aula non è più né
     *       nell'archivio né nel deposito.
     * @post Se il metodo solleva un'eccezione, archivio e deposito non sono
     *       cambiati.
     *
     * @param[in] aula Aula da eliminare.
     * @throws OperazioneNonConsentitaException se l'aula ha almeno una
     *         prenotazione associata, passata o futura (FI1.6).
     * @throws PersistenzaException se l'eliminazione non riesce (FI5.6, FI5.8).
     * @see #contaPrenotazioni(Aula)
     * @see Archivio#rimuoviAula(Aula)
     * @see DepositoAule#elimina(Aula)
     */
    public void elimina(Aula aula) throws OperazioneNonConsentitaException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
