/**
 * @file GestorePrenotazioni.java
 * @brief Definisce la classe GestorePrenotazioni.
 * @author Daniele Iannone
 * @date 14 dicembre 2026
 * @version 1.4
**/
package it.unisa.diem.isitfree.servizi;

import it.unisa.diem.isitfree.dominio.Archivio;
import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.CriteriAule;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.FiltroPrenotazioni;
import it.unisa.diem.isitfree.dominio.Intervallo;
import it.unisa.diem.isitfree.dominio.PeriodoIndisponibilita;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.dominio.Serie;
import it.unisa.diem.isitfree.dominio.Settimana;
import it.unisa.diem.isitfree.dominio.TipoAttivita;
import it.unisa.diem.isitfree.notifiche.InvioPreparato;
import it.unisa.diem.isitfree.notifiche.ServizioNotifiche;
import it.unisa.diem.isitfree.persistenza.DepositoPrenotazioni;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import it.unisa.diem.isitfree.util.Formati;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

/**
 * @brief Realizza i casi d'uso sulle prenotazioni (BF3 e BF4: UC9-UC13, UC15).
 *
 * Ogni metodo che modifica l'archivio segue gli stessi passi, nello stesso
 * ordine:
 * -# costruisce le prenotazioni candidate (i costruttori controllano i dati);
 * -# verifica le regole che richiedono l'archivio (data non trascorsa,
 *    nessun conflitto);
 * -# salva nel deposito, in un'unica transazione;
 * -# aggiorna l'archivio in memoria, solo se il salvataggio è riuscito (FI5.6);
 * -# chiede a ServizioNotifiche di preparare le e-mail e restituisce
 *    l'InvioPreparato (FI6.11).
 *
 * Di conseguenza, se un metodo solleva un'eccezione, l'archivio in memoria e
 * quello permanente sono rimasti com'erano e nessuna e-mail è stata preparata.
 * Il gestore non consegna le e-mail: le consegna chi chiama, con
 * InvioPreparato#invia(), così l'interfaccia grafica può farlo su un thread
 * separato senza bloccare l'Operatore (NF18). Un invio non riuscito non è
 * un'eccezione: l'operazione resta valida e l'esito dell'invio elenca gli
 * indirizzi non raggiunti (FI6.12, FI6.13).
 *
 * Gli errori sui dati sono segnalati tutti insieme, in una sola
 * DatiNonValidiException: campi obbligatori mancanti, intervallo già iniziato
 * (FI3.13; campo `data` se la data è precedente a oggi, altrimenti
 * `oraInizio`) e, per una serie, data di termine mancante o precedente alla
 * data della prenotazione (campo `dataTermine`).
 *
 * Il gestore decide la sequenza dei passi ma delega le regole: il conflitto a
 * Prenotazione e Archivio, le date delle occorrenze a
 * it.unisa.diem.isitfree.dominio.Serie, i filtri a FiltroPrenotazioni e
 * CriteriAule, le e-mail a ServizioNotifiche. Il momento attuale è letto da
 * un `Clock` ricevuto nel costruttore.
 *
 * @see Archivio
 * @see DepositoPrenotazioni
 * @see ServizioNotifiche
 * @see ConflittoException
 * @see OperazioneNonConsentitaException
 *
 * @invariant I riferimenti ad archivio, deposito, servizio di notifiche e
 *            orologio sono inizializzati alla costruzione e non vengono
 *            sostituiti durante la vita dell'oggetto.
 */
public class GestorePrenotazioni {

    /** @brief Nome del campo aula nelle segnalazioni di errore. */
    private static final String CAMPO_AULA = "aula";

    /** @brief Nome del campo data nelle segnalazioni di errore. */
    private static final String CAMPO_DATA = "data";

    /** @brief Nome del campo ora di inizio nelle segnalazioni di errore. */
    private static final String CAMPO_ORA_INIZIO = "oraInizio";

    /** @brief Nome del campo data di termine nelle segnalazioni di errore. */
    private static final String CAMPO_DATA_TERMINE = "dataTermine";

    /** @brief Motivo di errore per una data precedente a oggi (FI3.13). */
    private static final String MOTIVO_DATA_TRASCORSA = "la data è già trascorsa";

    /** @brief Motivo di errore per un'ora di inizio già trascorsa nella data odierna (FI3.13). */
    private static final String MOTIVO_ORA_TRASCORSA = "l'ora di inizio è già trascorsa";

    /** @brief Motivo di errore per una data di termine precedente alla data iniziale (FI3.9). */
    private static final String MOTIVO_TERMINE_PRECEDENTE =
            "deve essere uguale o successiva alla data della prenotazione";

    /** @brief Motivo di errore per un'aula temporaneamente non disponibile (FI1.26). */
    private static final String MOTIVO_AULA_INDISPONIBILE =
            "l'aula non è disponibile tra %s e %s";

    /** @brief Messaggio per la modifica di una prenotazione già iniziata (FI4.11). */
    private static final String MESSAGGIO_GIA_INIZIATA =
            "La prenotazione è già iniziata o trascorsa: si può solo cancellare.";

    /**
     * @brief Archivio condiviso in memoria, contenente le prenotazioni e le
     *        entità a esse collegate.
     */
    private final Archivio archivio;

    /**
     * @brief Deposito persistente utilizzato per registrare, aggiornare ed
     *        eliminare le prenotazioni.
     */
    private final DepositoPrenotazioni deposito;

    /**
     * @brief Servizio delegato alla composizione e all'invio delle notifiche
     *        relative alle prenotazioni.
     */
    private final ServizioNotifiche notifiche;

    /**
     * @brief Orologio utilizzato per ottenere il momento corrente nei
     *        controlli sulle date e sugli orari delle prenotazioni.
     */
    private final Clock orologio;

    /**
     * @brief Crea il gestore.
     *
     * @pre I quattro parametri non sono `null`.
     * @post Il gestore conserva i riferimenti agli oggetti ricevuti.
     *
     * @param[in] archivio Archivio in memoria, condiviso con gli altri gestori.
     * @param[in] deposito Deposito in cui salvare le prenotazioni.
     * @param[in] notifiche Servizio che invia le e-mail ai docenti.
     * @param[in] orologio Orologio da cui leggere il momento attuale.
     * @see CaricatoreArchivio#carica()
     */
    public GestorePrenotazioni(Archivio archivio, DepositoPrenotazioni deposito,
            ServizioNotifiche notifiche, Clock orologio) {
        this.archivio = archivio;
        this.deposito = deposito;
        this.notifiche = notifiche;
        this.orologio = orologio;
    }

    // ---------------------------------------------------------- consultazione

    /**
     * @brief Restituisce le prenotazioni che soddisfano i filtri (UC11).
     *
     * Lavora sull'archivio in memoria, senza accedere al database.
     *
     * @pre `filtro != null`
     * @post L'archivio non è modificato.
     *
     * @param[in] filtro Filtri impostati; senza filtri il risultato contiene
     *                   tutte le prenotazioni.
     * @return Le prenotazioni che soddisfano tutti i filtri (FI4.10),
     *         ordinate per data e ora di inizio (FI4.1); lista vuota se
     *         nessuna li soddisfa.
     * @see #elencoSettimana(Settimana, FiltroPrenotazioni)
     * @see FiltroPrenotazioni#soddisfa(Prenotazione)
     * @see Archivio#getPrenotazioni()
     */
    public List<Prenotazione> elenco(FiltroPrenotazioni filtro) {
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (filtro.soddisfa(p)) {
                risultato.add(p);
            }
        }
        return Collections.unmodifiableList(risultato);
    }

    /**
     * @brief Restituisce le prenotazioni di una settimana che soddisfano i filtri (UC15).
     *
     * Serve alla vista calendario, che usa lo stesso filtro della vista
     * tabellare (FI4.15).
     *
     * @pre `settimana != null && filtro != null`
     * @post L'archivio non è modificato.
     *
     * @param[in] settimana Settimana mostrata dal calendario.
     * @param[in] filtro Filtri impostati.
     * @return Le prenotazioni con data compresa nella settimana, da lunedì a
     *         domenica, che soddisfano tutti i filtri, ordinate per data e
     *         ora di inizio (FI4.12).
     * @see #elenco(FiltroPrenotazioni)
     * @see Settimana#contiene(LocalDate)
     */
    public List<Prenotazione> elencoSettimana(Settimana settimana, FiltroPrenotazioni filtro) {
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : elenco(filtro)) {
            if (settimana.contiene(p.getIntervallo().getData())) {
                risultato.add(p);
            }
        }
        return Collections.unmodifiableList(risultato);
    }

    /**
     * @brief Cerca le aule libere in una data e fascia oraria (UC9).
     *
     * Lavora sull'archivio in memoria, senza accedere al database.
     *
     * @pre `intervallo != null`
     * @pre `criteri != null`
     * @post L'archivio non è modificato.
     *
     * @param[in] intervallo Data e fascia oraria richieste (FI3.1).
     * @param[in] criteri Filtri facoltativi su capienza minima e dotazioni
     *                    (FI3.2, FI3.15); senza criteri impostati non filtrano.
     * @return Le aule senza prenotazioni sovrapposte all'intervallo che
     *         soddisfano i criteri, ordinate per codice; lista vuota se non
     *         ce ne sono.
     * @throws DatiNonValidiException se l'intervallo inizia prima del momento
     *         attuale (FI3.13; campo riportato: `data` oppure `oraInizio`).
     * @see Archivio#auleLibere(Intervallo)
     * @see CriteriAule#soddisfa(Aula)
     */
    public List<Aula> cercaAuleLibere(Intervallo intervallo, CriteriAule criteri)
            throws DatiNonValidiException {
        Map<String, String> errori = new LinkedHashMap<>();
        verificaNonIniziato(intervallo, errori);
        segnala(errori);
        List<Aula> libere = new ArrayList<>();
        for (Aula aula : archivio.auleLibere(intervallo)) {
            if (criteri.soddisfa(aula)) {
                libere.add(aula);
            }
        }
        return Collections.unmodifiableList(libere);
    }

    // ------------------------------------------------------------ inserimento

    /**
     * @brief Inserisce una prenotazione singola (UC10).
     *
     * @pre `intervallo != null`
     * @post Se il metodo termina normalmente, la nuova prenotazione è salvata
     *       nel deposito ed è presente nell'archivio, e l'e-mail di conferma
     *       al docente è pronta da inviare (FI6.1).
     * @post Se il metodo solleva un'eccezione, archivio e deposito non sono
     *       cambiati e nessuna e-mail è stata preparata.
     *
     * @param[in] aula Aula da prenotare.
     * @param[in] docente Docente responsabile.
     * @param[in] tipo Tipo di attività.
     * @param[in] denominazione Denominazione dell'attività.
     * @param[in] intervallo Data e fascia oraria.
     * @return L'e-mail di conferma da inviare.
     * @throws DatiNonValidiException se un campo obbligatorio manca (FI3.16)
     *         oppure l'intervallo inizia prima del momento attuale (FI3.13).
     * @throws ConflittoException se l'aula (FI3.10) o il docente (FI3.11)
     *         hanno già una prenotazione sovrapposta.
     * @throws PersistenzaException se il salvataggio non riesce (FI5.6, FI5.8).
     * @see #inserisciSerie
     * @see Archivio#conflittiCon(Prenotazione)
     * @see ServizioNotifiche#notificaInserimento(List<Prenotazione>)
     */
    public InvioPreparato inserisci(Aula aula, Docente docente, TipoAttivita tipo,
            String denominazione, Intervallo intervallo)
            throws DatiNonValidiException, ConflittoException, PersistenzaException {
        Map<String, String> errori = new LinkedHashMap<>();
        Prenotazione nuova = candidata(UUID.randomUUID(), aula, docente, tipo, denominazione,
                intervallo, null, errori);
        segnala(errori);
        return registra(Collections.singletonList(nuova));
    }

    /**
     * @brief Inserisce una prenotazione ricorrente con cadenza settimanale (UC10).
     *
     * Crea un'occorrenza per ogni settimana, dalla data di `intervallo` fino
     * a `dataTermine` inclusa, nello stesso giorno della settimana e con lo
     * stesso orario (FI3.7, FI3.8). La serie è registrata tutta oppure per
     * nulla: se anche una sola occorrenza è in conflitto, nessuna occorrenza
     * è registrata (FI3.12, NF9).
     *
     * @pre `intervallo != null`
     * @post Se il metodo termina normalmente, tutte le occorrenze sono salvate
     *       nel deposito e presenti nell'archivio, collegate alla stessa
     *       serie, ed è pronta da inviare al docente una sola e-mail con
     *       tutte le date (FI6.2).
     * @post Se il metodo solleva un'eccezione, archivio e deposito non sono
     *       cambiati e nessuna e-mail è stata preparata.
     *
     * @param[in] aula Aula da prenotare.
     * @param[in] docente Docente responsabile.
     * @param[in] tipo Tipo di attività.
     * @param[in] denominazione Denominazione dell'attività.
     * @param[in] intervallo Data della prima occorrenza e fascia oraria comune.
     * @param[in] dataTermine Data di termine della ricorrenza.
     * @return L'e-mail di conferma da inviare.
     * @throws DatiNonValidiException se un campo obbligatorio manca, compresa
     *         la data di termine (FI3.16), se la data di termine precede la
     *         data iniziale (FI3.9; campo riportato: `dataTermine`) oppure se
     *         la prima occorrenza inizia prima del momento attuale (FI3.13).
     *         Tutti gli errori sono riportati nella stessa eccezione.
     * @throws ConflittoException se almeno un'occorrenza è in conflitto;
     *         l'eccezione elenca le prenotazioni esistenti in conflitto con
     *         una qualsiasi delle occorrenze (FI3.18).
     * @throws PersistenzaException se il salvataggio non riesce (FI5.6, FI5.8).
     * @see #inserisci
     * @see it.unisa.diem.isitfree.dominio.Serie#dateOccorrenze(LocalDate)
     * @see Intervallo#conData(LocalDate)
     * @see ServizioNotifiche#notificaInserimento(List<Prenotazione>)
     */
    public InvioPreparato inserisciSerie(Aula aula, Docente docente, TipoAttivita tipo,
            String denominazione, Intervallo intervallo, LocalDate dataTermine)
            throws DatiNonValidiException, ConflittoException, PersistenzaException {
        Map<String, String> errori = new LinkedHashMap<>();
        // la prima occorrenza è controllata come una prenotazione singola
        candidata(UUID.randomUUID(), aula, docente, tipo, denominazione, intervallo, null, errori);
        Serie serie = nuovaSerie(intervallo, dataTermine, errori);
        if (serie != null && aula != null && !errori.containsKey(CAMPO_AULA)
                && !errori.containsKey(CAMPO_DATA_TERMINE)) {
            for (LocalDate data : serie.dateOccorrenze(intervallo.getData())) {
                verificaAulaDisponibile(aula, data, errori);
                if (errori.containsKey(CAMPO_AULA)) {
                    break;
                }
            }
        }
        segnala(errori);
        List<Prenotazione> occorrenze = new ArrayList<>();
        for (LocalDate data : serie.dateOccorrenze(intervallo.getData())) {
            occorrenze.add(new Prenotazione(aula, docente, tipo, denominazione,
                    intervallo.conData(data), serie));
        }
        return registra(occorrenze);
    }

    // --------------------------------------------------------------- modifica

    /**
     * @brief Dice se una prenotazione può ancora essere modificata (FI4.11).
     *
     * L'interfaccia grafica lo chiama prima di aprire il modulo di modifica
     * (UC13, flusso alternativo 1a).
     *
     * @pre `prenotazione != null`.
     * @post L'archivio non è modificato.
     *
     * @param[in] prenotazione Prenotazione da esaminare.
     * @return `false` se la prenotazione è già iniziata o passata rispetto al
     *         momento attuale, `true` altrimenti (anche se inizia proprio
     *         adesso).
     * @see #modifica
     * @see Prenotazione#iniziataPrimaDi(LocalDateTime)
     */
    public boolean modificabile(Prenotazione prenotazione) {
        return !prenotazione.iniziataPrimaDi(LocalDateTime.now(orologio));
    }

    /**
     * @brief Modifica una prenotazione esistente (UC13).
     *
     * Applica gli stessi controlli dell'inserimento, senza considerare in
     * conflitto la prenotazione che si sta modificando (FI4.8). Se la
     * prenotazione è un'occorrenza di una serie, la modifica riguarda solo
     * quella occorrenza, che resta parte della serie (FI4.9).
     *
     * @pre `prenotazione != null`.
     * @pre Prenotazione presente nell'archivio.
     * @pre `intervallo != null`.
     * @post Se il metodo termina normalmente, `prenotazione` è lo stesso
     *       oggetto di prima, contiene i nuovi dati e la modifica è salvata
     *       nel deposito; è pronta da inviare l'e-mail con i dati aggiornati
     *       al docente responsabile (FI6.3) e, se il docente è cambiato,
     *       anche l'e-mail al docente precedente (FI6.4).
     * @post Se il metodo solleva un'eccezione, `prenotazione`, archivio e
     *       deposito non sono cambiati e nessuna e-mail è stata preparata.
     *
     * @param[in,out] prenotazione Prenotazione da modificare.
     * @param[in] aula Nuova aula.
     * @param[in] docente Nuovo docente responsabile.
     * @param[in] tipo Nuovo tipo di attività.
     * @param[in] denominazione Nuova denominazione.
     * @param[in] intervallo Nuova data e fascia oraria.
     * @return Le e-mail da inviare.
     * @throws OperazioneNonConsentitaException se la prenotazione è già
     *         iniziata o passata (FI4.11).
     * @throws DatiNonValidiException se un campo obbligatorio manca (FI3.16)
     *         oppure il nuovo intervallo inizia prima del momento attuale
     *         (FI3.13).
     * @throws ConflittoException se la nuova aula o il nuovo docente hanno
     *         già un'altra prenotazione sovrapposta (FI3.10, FI3.11).
     * @throws PersistenzaException se il salvataggio non riesce (FI5.6, FI5.8).
     * @see #modificabile(Prenotazione)
     * @see Prenotazione#aggiornaDa(Prenotazione)
     * @see DepositoPrenotazioni#aggiorna(Prenotazione)
     * @see ServizioNotifiche#notificaModifica(Prenotazione, Docente)
     */
    public InvioPreparato modifica(Prenotazione prenotazione, Aula aula, Docente docente,
            TipoAttivita tipo, String denominazione, Intervallo intervallo)
            throws OperazioneNonConsentitaException, DatiNonValidiException, ConflittoException,
            PersistenzaException {
        if (!modificabile(prenotazione)) {
            throw new OperazioneNonConsentitaException(MESSAGGIO_GIA_INIZIATA);
        }
        Map<String, String> errori = new LinkedHashMap<>();
        Prenotazione candidata = candidata(prenotazione.getId(), aula, docente, tipo,
                denominazione, intervallo, prenotazione.getSerie().orElse(null), errori);
        segnala(errori);
        List<Prenotazione> conflitti = archivio.conflittiCon(candidata);
        if (!conflitti.isEmpty()) {
            throw new ConflittoException(conflitti);
        }
        Docente precedente = prenotazione.getDocente();
        deposito.aggiorna(candidata);
        prenotazione.aggiornaDa(candidata);
        return notifiche.notificaModifica(prenotazione, precedente);
    }

    // ---------------------------------------------------------- cancellazione

    /**
     * @brief Cancella una sola prenotazione (UC12).
     *
     * La prenotazione può essere singola, un'occorrenza di una serie oppure
     * già passata (FI4.5). Le altre occorrenze della serie non sono toccate.
     *
     * @pre `prenotazione != null`
     * @pre Prenotazione presente nell'archivio.
     * @post Se il metodo termina normalmente, la prenotazione non è più né
     *       nell'archivio né nel deposito ed è pronta da inviare al docente
     *       l'e-mail di cancellazione (FI6.5), a meno che la prenotazione
     *       fosse già iniziata o passata (FI6.7).
     * @post Se il metodo solleva un'eccezione, archivio e deposito non sono
     *       cambiati e nessuna e-mail è stata preparata.
     *
     * @param[in] prenotazione Prenotazione da cancellare.
     * @return Le e-mail da inviare; l'invio è vuoto se nessuna e-mail è dovuta.
     * @throws PersistenzaException se la cancellazione non riesce (FI5.6, FI5.8).
     * @see #eliminaConSuccessive(Prenotazione)
     * @see ServizioNotifiche#notificaCancellazione(List<Prenotazione>)
     */
    public InvioPreparato elimina(Prenotazione prenotazione) throws PersistenzaException {
        return rimuovi(Collections.singletonList(prenotazione));
    }

    /**
     * @brief Cancella un'occorrenza di una serie e tutte le successive (UC12).
     *
     * Sono cancellate le prenotazioni della stessa serie con data uguale o
     * successiva a quella della prenotazione indicata, comprese quelle
     * modificate dopo l'inserimento; le occorrenze con data precedente
     * restano (FI4.6). Se la prenotazione non fa parte di una serie, il
     * metodo si comporta come elimina().
     *
     * @pre `prenotazione != null`
     * @pre Prenotazione presente nell'archivio.
     * @post Se il metodo termina normalmente, nessuna delle occorrenze
     *       selezionate è più nell'archivio o nel deposito; per ogni docente
     *       coinvolto è pronta da inviare una sola e-mail con le proprie
     *       date cancellate non ancora trascorse (FI6.6, FI6.7).
     * @post Se il metodo solleva un'eccezione, archivio e deposito non sono
     *       cambiati e nessuna e-mail è stata preparata.
     *
     * @param[in] prenotazione Prima occorrenza da cancellare.
     * @return Le e-mail da inviare; l'invio è vuoto se nessuna e-mail è dovuta.
     * @throws PersistenzaException se la cancellazione non riesce; in questo
     *         caso nessuna occorrenza è stata cancellata (NF9).
     * @see #elimina(Prenotazione)
     * @see Prenotazione#getSerie()
     * @see ServizioNotifiche#notificaCancellazione(List<Prenotazione>)
     */
    public InvioPreparato eliminaConSuccessive(Prenotazione prenotazione)
            throws PersistenzaException {
        Optional<Serie> serie = prenotazione.getSerie();
        if (!serie.isPresent()) {
            return elimina(prenotazione);
        }
        LocalDate dataIniziale = prenotazione.getIntervallo().getData();
        List<Prenotazione> daEliminare = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (serie.equals(p.getSerie())
                    && !p.getIntervallo().getData().isBefore(dataIniziale)) {
                daEliminare.add(p);
            }
        }
        return rimuovi(daEliminare);
    }

    /**
     * @brief Cancella tutte le prenotazioni di un docente, passate e future (UC7, FI2.15).
     *
     * È il primo passo dell'eliminazione di un docente con prenotazioni:
     * dopo questa chiamata il docente non ha più prenotazioni e
     * GestoreDocenti#elimina(Docente) può eliminarlo (FI2.6). Le
     * prenotazioni sono cancellate dal deposito in un'unica transazione
     * (NF9); al docente è preparata una sola e-mail con le prenotazioni non
     * ancora iniziate che sono state cancellate (FI6.6, FI6.7, FI6.17).
     *
     * @pre `docente != null`
     * @post Se il metodo termina normalmente, nessuna prenotazione
     *       dell'archivio o del deposito ha `docente` come responsabile.
     * @post Se il metodo solleva un'eccezione, archivio e deposito non sono
     *       cambiati e nessuna e-mail è stata preparata.
     *
     * @param[in] docente Docente di cui cancellare le prenotazioni.
     * @return Le e-mail da inviare; l'invio è vuoto se il docente non aveva
     *         prenotazioni o se erano tutte già iniziate o passate.
     * @throws PersistenzaException se la cancellazione non riesce; in questo
     *         caso nessuna prenotazione è stata cancellata (FI5.6, FI5.8).
     * @see Archivio#prenotazioniDi(Docente)
     * @see GestoreDocenti#elimina(Docente)
     * @see ServizioNotifiche#notificaCancellazione(List<Prenotazione>)
     */
    public InvioPreparato eliminaTutteDi(Docente docente) throws PersistenzaException {
        List<Prenotazione> daEliminare = new ArrayList<>(archivio.prenotazioniDi(docente));
        if (daEliminare.isEmpty()) {
            return InvioPreparato.vuoto();
        }
        return rimuovi(daEliminare);
    }

    /**
     * @brief Cancella tutte le prenotazioni di un'aula, passate e future, indicando causa «Aula Cancellata» (UC3, FI1.25, FI6.18).
     *
     * È il primo passo dell'eliminazione di un'aula con prenotazioni: dopo
     * questa chiamata l'aula non ha più prenotazioni e GestoreAule#elimina(Aula)
     * può eliminarla (FI1.6). Le prenotazioni sono cancellate dal deposito in
     * un'unica transazione (NF9); a ogni docente con prenotazioni non ancora
     * iniziate nell'aula è preparata una sola e-mail che indica la causa della
     * cancellazione come «Aula Cancellata» (FI6.18).
     *
     * @pre `aula != null`
     * @post Se il metodo termina normalmente, nessuna prenotazione
     *       dell'archivio o del deposito riferisce `aula`.
     * @post Se il metodo solleva un'eccezione, archivio e deposito non sono
     *       cambiati e nessuna e-mail è stata preparata.
     *
     * @param[in] aula Aula di cui cancellare le prenotazioni.
     * @return Le e-mail da inviare; l'invio è vuoto se l'aula non aveva
     *         prenotazioni o se erano tutte già iniziate o passate.
     * @throws PersistenzaException se la cancellazione non riesce; in questo
     *         caso nessuna prenotazione è stata cancellata (FI5.6, FI5.8).
     * @see Archivio#prenotazioniDi(Aula)
     * @see GestoreAule#elimina(Aula)
     * @see ServizioNotifiche#notificaCancellazioneAula(List)
     */
    public InvioPreparato eliminaTutteDi(Aula aula) throws PersistenzaException {
        List<Prenotazione> daEliminare = new ArrayList<>(archivio.prenotazioniDi(aula));
        if (daEliminare.isEmpty()) {
            return InvioPreparato.vuoto();
        }
        deposito.elimina(daEliminare);
        archivio.rimuoviPrenotazioni(daEliminare);
        return notifiche.notificaCancellazioneAula(daEliminare);
    }

    // ------------------------------------------------------------ parti comuni

    /**
     * @brief Costruisce una prenotazione candidata e raccoglie gli errori sui dati.
     *
     * Raccoglie in `errori` i campi segnalati dal costruttore di Prenotazione
     * e, se l'intervallo è già iniziato, il campo `data` oppure `oraInizio`
     * (FI3.13).
     *
     * @param[in] id Identificativo della candidata: nuovo per un inserimento,
     *               quello dell'originale per una modifica.
     * @param[in] aula Aula prenotata.
     * @param[in] docente Docente responsabile.
     * @param[in] tipo Tipo di attività.
     * @param[in] denominazione Denominazione dell'attività.
     * @param[in] intervallo Data e fascia oraria, non `null`.
     * @param[in] serie Serie di appartenenza, oppure `null`.
     * @param[in,out] errori Campi errati raccolti finora; riceve quelli nuovi.
     * @return La candidata, oppure `null` se il costruttore ha rifiutato i dati.
     */
    private Prenotazione candidata(UUID id, Aula aula, Docente docente, TipoAttivita tipo,
            String denominazione, Intervallo intervallo, Serie serie,
            Map<String, String> errori) {
        Prenotazione candidata = null;
        try {
            candidata = new Prenotazione(id, aula, docente, tipo, denominazione, intervallo, serie);
        } catch (DatiNonValidiException e) {
            errori.putAll(e.getErrori());
        }
        verificaAulaDisponibile(aula, intervallo.getData(), errori);
        verificaNonIniziato(intervallo, errori);
        return candidata;
    }

    /**
     * @brief Controlla che l'aula non sia temporaneamente indisponibile nella data indicata (FI1.26).
     *
     * @param[in] aula Aula richiesta; può essere `null`.
     * @param[in] data Data richiesta.
     * @param[in,out] errori Riceve il campo `aula` se l'aula è indisponibile in `data`.
     */
    private static void verificaAulaDisponibile(Aula aula, LocalDate data,
            Map<String, String> errori) {
        if (aula != null && data != null && aula.isIndisponibileIn(data)) {
            PeriodoIndisponibilita periodo = aula.getIndisponibilita().get();
            errori.put(CAMPO_AULA, String.format(MOTIVO_AULA_INDISPONIBILE,
                    Formati.data(periodo.getDataInizio()),
                    Formati.data(periodo.getDataFine())));
        }
    }

    /**
     * @brief Crea la serie di una prenotazione ricorrente e raccoglie gli errori sulla data di termine.
     *
     * @param[in] intervallo Intervallo della prima occorrenza, non `null`.
     * @param[in] dataTermine Data di termine indicata dall'Operatore; può essere `null`.
     * @param[in,out] errori Campi errati raccolti finora; riceve il campo
     *                       `dataTermine` se la data manca (FI3.16) o precede
     *                       la data iniziale (FI3.9).
     * @return La serie, oppure `null` se la data di termine manca.
     * @see Serie#Serie(LocalDate)
     */
    private Serie nuovaSerie(Intervallo intervallo, LocalDate dataTermine,
            Map<String, String> errori) {
        try {
            Serie serie = new Serie(dataTermine);
            if (dataTermine.isBefore(intervallo.getData())) {
                errori.put(CAMPO_DATA_TERMINE, MOTIVO_TERMINE_PRECEDENTE);
            }
            return serie;
        } catch (DatiNonValidiException e) {
            errori.putAll(e.getErrori());
            return null;
        }
    }

    /**
     * @brief Controlla che un intervallo non sia già iniziato (FI3.13).
     *
     * Un intervallo che inizia esattamente adesso non è ancora iniziato.
     *
     * @param[in] intervallo Intervallo da controllare, non `null`.
     * @param[in,out] errori Riceve il campo `data` se la data è precedente a
     *                       oggi, il campo `oraInizio` se la data è oggi e
     *                       l'ora di inizio è già passata.
     * @see Intervallo#iniziaPrimaDi(LocalDateTime)
     */
    private void verificaNonIniziato(Intervallo intervallo, Map<String, String> errori) {
        LocalDateTime adesso = LocalDateTime.now(orologio);
        if (intervallo.iniziaPrimaDi(adesso)) {
            if (intervallo.getData().isBefore(adesso.toLocalDate())) {
                errori.put(CAMPO_DATA, MOTIVO_DATA_TRASCORSA);
            } else {
                errori.put(CAMPO_ORA_INIZIO, MOTIVO_ORA_TRASCORSA);
            }
        }
    }

    /**
     * @brief Solleva l'eccezione con tutti gli errori raccolti, se ce ne sono.
     *
     * @param[in] errori Campi errati con il relativo motivo.
     * @throws DatiNonValidiException se `errori` non è vuota.
     */
    private static void segnala(Map<String, String> errori) throws DatiNonValidiException {
        if (!errori.isEmpty()) {
            throw new DatiNonValidiException(errori);
        }
    }

    /**
     * @brief Registra una o più nuove prenotazioni: parte comune a inserisci() e inserisciSerie().
     *
     * Raccoglie i conflitti di tutte le prenotazioni prima di salvare
     * qualcosa; se non ce ne sono salva nel deposito, aggiorna l'archivio e
     * fa preparare una sola e-mail di conferma.
     *
     * @pre `nuove != null` e la lista non è vuota.
     * @pre Le prenotazioni hanno tutte lo stesso docente.
     * @post Tutte le prenotazioni sono registrate e salvate, oppure nessuna.
     *
     * @param[in] nuove Prenotazioni candidate: una per una prenotazione
     *                  singola, tutte le occorrenze per una serie.
     * @return L'e-mail di conferma da inviare.
     * @throws ConflittoException se almeno una prenotazione è in conflitto
     *         con quelle dell'archivio; l'eccezione riporta tutti i
     *         conflitti, senza ripetizioni, ordinati per data e ora di inizio.
     * @throws PersistenzaException se il salvataggio non riesce.
     * @see Archivio#aggiungiPrenotazioni(List<Prenotazione>)
     * @see DepositoPrenotazioni#inserisci(List<Prenotazione>)
     */
    private InvioPreparato registra(List<Prenotazione> nuove)
            throws ConflittoException, PersistenzaException {
        Set<Prenotazione> conflitti = new TreeSet<>();
        for (Prenotazione nuova : nuove) {
            conflitti.addAll(archivio.conflittiCon(nuova));
        }
        if (!conflitti.isEmpty()) {
            throw new ConflittoException(new ArrayList<>(conflitti));
        }
        deposito.inserisci(nuove);
        archivio.aggiungiPrenotazioni(nuove);
        return notifiche.notificaInserimento(nuove);
    }

    /**
     * @brief Cancella una o più prenotazioni: parte comune a elimina() ed eliminaConSuccessive().
     *
     * Elimina dal deposito in un'unica transazione, aggiorna l'archivio e
     * fa preparare le e-mail di cancellazione.
     *
     * @pre `daEliminare != null` e la lista non è vuota.
     * @pre Tutte le prenotazioni sono presenti nell'archivio.
     * @post Tutte le prenotazioni sono cancellate, oppure nessuna.
     *
     * @param[in] daEliminare Prenotazioni da cancellare.
     * @return Le e-mail di cancellazione da inviare.
     * @throws PersistenzaException se la cancellazione non riesce.
     * @see Archivio#rimuoviPrenotazioni(List<Prenotazione>)
     * @see DepositoPrenotazioni#elimina(List<Prenotazione>)
     */
    private InvioPreparato rimuovi(List<Prenotazione> daEliminare) throws PersistenzaException {
        deposito.elimina(daEliminare);
        archivio.rimuoviPrenotazioni(daEliminare);
        return notifiche.notificaCancellazione(daEliminare);
    }
}
