/**
 * @file GestoreDocenti.java
 * @brief Definisce la classe GestoreDocenti.
 * @author Daniele Iannone
 * @date 13 dicembre 2026
 * @version 1.2
**/
package it.unisa.diem.isitfree.servizi;

import it.unisa.diem.isitfree.dominio.Archivio;
import it.unisa.diem.isitfree.dominio.CriteriDocenti;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.persistenza.DepositoDocenti;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.util.ArrayList;
import java.util.Collections;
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

    /** @brief Nome del campo e-mail nelle segnalazioni di errore. */
    private static final String CAMPO_EMAIL = "email";

    /** @brief Motivo di errore per un'e-mail già usata da un altro docente (FI2.2). */
    private static final String MOTIVO_EMAIL_DUPLICATA = "e-mail già presente";

    /** @brief Messaggio di eliminazione bloccata da una sola prenotazione: cognome e nome. */
    private static final String MESSAGGIO_UNA_PRENOTAZIONE =
            "Il docente %s %s ha 1 prenotazione associata e non può essere eliminato.";

    /** @brief Messaggio di eliminazione bloccata da più prenotazioni: cognome, nome e numero. */
    private static final String MESSAGGIO_PIU_PRENOTAZIONI =
            "Il docente %s %s ha %s prenotazioni associate e non può essere eliminato.";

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
     * @pre `archivio != null`
     * @pre `deposito != null`
     * @post Il gestore conserva i riferimenti agli oggetti ricevuti.
     *
     * @param[in] archivio Archivio in memoria, condiviso con gli altri gestori.
     * @param[in] deposito Deposito in cui salvare i docenti.
     * @see CaricatoreArchivio#carica()
     */
    public GestoreDocenti(Archivio archivio, DepositoDocenti deposito) {
        this.archivio = archivio;
        this.deposito = deposito;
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
        List<Docente> trovati = new ArrayList<>();
        for (Docente docente : archivio.getDocenti()) {
            if (criteri.soddisfa(docente)) {
                trovati.add(docente);
            }
        }
        return Collections.unmodifiableList(trovati);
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
        Docente nuovo = new Docente(email, nome, cognome);
        if (archivio.trovaDocente(nuovo.getEmail()).isPresent()) {
            throw new DatiNonValidiException(CAMPO_EMAIL, MOTIVO_EMAIL_DUPLICATA);
        }
        deposito.inserisci(nuovo);
        archivio.aggiungiDocente(nuovo);
        return nuovo;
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
        Docente candidato = new Docente(docente.getEmail(), nome, cognome);
        deposito.aggiorna(candidato);
        docente.aggiornaDa(candidato);
    }

    /**
     * @brief Conta le prenotazioni associate a un docente, passate e future.
     *
     * L'interfaccia grafica lo chiama prima di chiedere conferma
     * dell'eliminazione: se il risultato è maggiore di zero mostra il numero
     * e l'elenco delle prenotazioni (FI2.13, FI2.14) e non elimina il
     * docente, a meno che l'Operatore scelga di cancellarle tutte (FI2.15).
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
        return archivio.prenotazioniDi(docente).size();
    }

    /**
     * @brief Restituisce le prenotazioni associate a un docente, passate e future (FI2.14).
     *
     * L'interfaccia grafica le elenca quando l'eliminazione del docente è
     * impedita (FI2.6), prima di proporre di cancellarle tutte (FI2.15).
     *
     * @pre `docente != null`
     * @post L'archivio non è modificato.
     *
     * @param[in] docente Docente da esaminare.
     * @return Lista non modificabile delle prenotazioni di cui il docente è
     *         responsabile, ordinata per data e ora di inizio; vuota se il
     *         docente può essere eliminato.
     * @see #contaPrenotazioni(Docente)
     * @see GestorePrenotazioni#eliminaTutteDi(Docente)
     * @see Archivio#prenotazioniDi(Docente)
     */
    public List<Prenotazione> prenotazioniDi(Docente docente) {
        return archivio.prenotazioniDi(docente);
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
     *         prenotazione associata, passata o futura (FI2.6); il messaggio
     *         riporta cognome e nome del docente e il numero di prenotazioni.
     * @throws PersistenzaException se l'eliminazione non riesce (FI5.6, FI5.8).
     * @see #contaPrenotazioni(Docente)
     * @see Archivio#rimuoviDocente(Docente)
     * @see DepositoDocenti#elimina(Docente)
     */
    public void elimina(Docente docente)
            throws OperazioneNonConsentitaException, PersistenzaException {
        int associate = contaPrenotazioni(docente);
        if (associate == 1) {
            throw new OperazioneNonConsentitaException(String.format(MESSAGGIO_UNA_PRENOTAZIONE,
                    docente.getCognome(), docente.getNome()));
        }
        if (associate > 1) {
            throw new OperazioneNonConsentitaException(String.format(MESSAGGIO_PIU_PRENOTAZIONI,
                    docente.getCognome(), docente.getNome(), Integer.toString(associate)));
        }
        deposito.elimina(docente);
        archivio.rimuoviDocente(docente);
    }
}
