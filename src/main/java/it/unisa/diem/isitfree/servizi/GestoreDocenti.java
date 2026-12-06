/**
 * @file GestoreDocenti.java
 * @brief Definisce la classe GestoreDocenti.
 * @author Daniele Iannone
 * @date 6 dicembre 2026
 * @version 1.0
**/
package it.unisa.diem.isitfree.servizi;

import it.unisa.diem.isitfree.dominio.Archivio;
import it.unisa.diem.isitfree.dominio.CriteriDocenti;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.persistenza.DepositoDocenti;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.util.List;

/**
 * @brief Realizza i casi d'uso della sezione Docenti (BF2: UC5-UC8).
 *
 * Ogni metodo che modifica l'archivio segue gli stessi passi di GestoreAule:
 * costruisce il docente candidato, verifica le regole che richiedono
 * l'archivio, salva nel deposito e, solo se il salvataggio è riuscito,
 * aggiorna l'archivio in memoria (FI5.6). Se un metodo solleva un'eccezione,
 * l'archivio in memoria e quello permanente sono rimasti com'erano.
 *
 * Le operazioni sui docenti non generano e-mail.
 *
 * @see Archivio
 * @see DepositoDocenti
 * @see GestoreAule
 * @see GestorePrenotazioni
 * 
 * @invariant I riferimenti ad archivio e deposito sono inizializzati alla
 *            costruzione e non vengono sostituiti durante la vita dell'oggetto.
 */
public class GestoreDocenti {

    /**
     * @brief Archivio condiviso in memoria, contenente i docenti e le altre
     *        entità del sistema.
     */
    private final Archivio archivio;

    /**
     * @brief Deposito persistente utilizzato per inserire, aggiornare ed
     *        eliminare i docenti.
     */
    private final DepositoDocenti deposito;

    /**
     * @brief Crea il gestore.
     *
     * @pre `archivio != null'
     * @pre 'deposito != null`
     * @post Il gestore conserva i riferimenti agli oggetti ricevuti.
     *
     * @param[in] archivio Archivio in memoria, condiviso con gli altri gestori.
     * @param[in] deposito Deposito in cui salvare i docenti.
     * @see CaricatoreArchivio#carica()
     */
    public GestoreDocenti(Archivio archivio, DepositoDocenti deposito) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca i docenti che soddisfano i criteri indicati (UC8).
     *
     * Lavora sull'archivio in memoria, senza accedere al database.
     *
     * @pre `criteri != null`
     * @post L'archivio non è modificato.
     *
     * @param[in] criteri Criteri di ricerca; senza criteri impostati la
     *                    ricerca restituisce tutti i docenti.
     * @return I docenti dell'archivio che soddisfano tutti i criteri
     *         (FI2.12), ordinati per cognome e nome (FI2.7); lista vuota se
     *         nessuno li soddisfa.
     * @see CriteriDocenti#soddisfa(Docente)
     * @see Archivio#getDocenti()
     */
    public List<Docente> cerca(CriteriDocenti criteri) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce un nuovo docente (UC5).
     *
     * @post Se il metodo termina normalmente, il docente restituito è salvato
     *       nel deposito ed è presente nell'archivio.
     * @post Se il metodo solleva un'eccezione, archivio e deposito non sono
     *       cambiati.
     *
     * @param[in] email Indirizzo e-mail istituzionale, che identifica il docente.
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @return Il docente creato e registrato.
     * @throws DatiNonValidiException se un campo è vuoto (FI2.11), l'e-mail
     *         non ha la forma richiesta (FI2.3) oppure esiste già un docente
     *         con la stessa e-mail, senza distinguere maiuscole e minuscole
     *         (FI2.2; campo riportato: `email`).
     * @throws PersistenzaException se il salvataggio non riesce (FI5.6, FI5.8).
     * @see Archivio#aggiungiDocente(Docente)
     * @see DepositoDocenti#inserisci(Docente)
     */
    public Docente inserisci(String email, String nome, String cognome)
            throws DatiNonValidiException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica nome e cognome di un docente (UC6).
     *
     * L'indirizzo e-mail non è modificabile (FI2.4).
     *
     * @pre `docente != null` 
     * @pre Docente presente nell'archivio.
     * @post Se il metodo termina normalmente, `docente` è lo stesso oggetto
     *       di prima, contiene i nuovi dati e la modifica è salvata nel
     *       deposito.
     * @post Se il metodo solleva un'eccezione, `docente`, archivio e deposito
     *       non sono cambiati.
     *
     * @param[in,out] docente Docente da modificare.
     * @param[in] nome Nuovo nome.
     * @param[in] cognome Nuovo cognome.
     * @throws DatiNonValidiException se nome o cognome sono vuoti (FI2.11).
     * @throws PersistenzaException se il salvataggio non riesce (FI5.6, FI5.8).
     * @see Docente#aggiornaDa(Docente)
     * @see DepositoDocenti#aggiorna(Docente)
     */
    public void modifica(Docente docente, String nome, String cognome)
            throws DatiNonValidiException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Conta le prenotazioni associate a un docente, passate e future.
     *
     * L'interfaccia grafica lo chiama prima di chiedere conferma
     * dell'eliminazione: se il risultato è maggiore di zero mostra il numero
     * e non procede (FI2.13).
     *
     * @pre `docente != null`
     * @post L'archivio non è modificato.
     *
     * @param[in] docente Docente da esaminare.
     * @return Il numero di prenotazioni di cui il docente è responsabile;
     *         zero se il docente può essere eliminato.
     * @see #elimina(Docente)
     * @see Archivio#prenotazioniDi(Docente)
     */
    public int contaPrenotazioni(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina un docente senza prenotazioni (UC7).
     *
     * Ripete il controllo sulle prenotazioni associate anche se
     * l'interfaccia grafica lo ha già fatto con contaPrenotazioni().
     *
     * @pre `docente != null` 
     * @pre Docente presente nell'archivio.
     * @post Se il metodo termina normalmente, il docente non è più né
     *       nell'archivio né nel deposito.
     * @post Se il metodo solleva un'eccezione, archivio e deposito non sono
     *       cambiati.
     *
     * @param[in] docente Docente da eliminare.
     * @throws OperazioneNonConsentitaException se il docente ha almeno una
     *         prenotazione associata, passata o futura (FI2.6).
     * @throws PersistenzaException se l'eliminazione non riesce (FI5.6, FI5.8).
     * @see #contaPrenotazioni(Docente)
     * @see Archivio#rimuoviDocente(Docente)
     * @see DepositoDocenti#elimina(Docente)
     */
    public void elimina(Docente docente)
            throws OperazioneNonConsentitaException, PersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
