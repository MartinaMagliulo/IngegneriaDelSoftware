/**
 * @file GestoreAule.java
 * @brief Definisce la classe GestoreAule.
 * @author Daniele Iannone
 * @date 14 dicembre 2026
 * @version 1.5
**/
package it.unisa.diem.isitfree.servizi;

import it.unisa.diem.isitfree.dominio.Archivio;
import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.CriteriAule;
import it.unisa.diem.isitfree.dominio.DatiNonValidiException;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.Edificio;
import it.unisa.diem.isitfree.dominio.PeriodoIndisponibilita;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.notifiche.AvvisoStrumentazione;
import it.unisa.diem.isitfree.notifiche.EsitoInvio;
import it.unisa.diem.isitfree.notifiche.InvioPreparato;
import it.unisa.diem.isitfree.notifiche.ServizioNotifiche;
import it.unisa.diem.isitfree.persistenza.DepositoAule;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import it.unisa.diem.isitfree.util.ConfrontoTesti;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * @brief Realizza i casi d'uso della sezione Aule (BF1: UC1-UC4) e avvia UC16 e UC18.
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
 * Oltre alle regole dell'aula (scritte nel costruttore di Aula) il gestore
 * controlla quelle che richiedono altri dati: il codice univoco e nel
 * formato richiesto (FI1.2, FI1.20), il nome non usato da un'altra aula
 * dello stesso edificio (FI1.21), l'edificio tra quelli registrati e il
 * piano tra i piani dell'edificio (FI1.22, FI1.23). Gli errori sono
 * raccolti tutti insieme, così l'Operatore li vede in una volta sola.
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
 * @invariant L'elenco degli edifici non cambia dopo la costruzione (ED1.3).
 */
public class GestoreAule {

    /** @brief Nome del campo codice nelle segnalazioni di errore. */
    private static final String CAMPO_CODICE = "codice";

    /** @brief Nome del campo nome nelle segnalazioni di errore. */
    private static final String CAMPO_NOME = "nome";

    /** @brief Nome del campo edificio nelle segnalazioni di errore. */
    private static final String CAMPO_EDIFICIO = "edificio";

    /** @brief Nome del campo piano nelle segnalazioni di errore. */
    private static final String CAMPO_PIANO = "piano";

    /** @brief Nome del campo capienza nelle segnalazioni di errore. */
    private static final String CAMPO_CAPIENZA = "capienza";

    /** @brief Ordine dei campi nelle segnalazioni di errore: quello del modulo. */
    private static final List<String> ORDINE_CAMPI =
            Arrays.asList(CAMPO_CODICE, CAMPO_NOME, CAMPO_EDIFICIO, CAMPO_PIANO, CAMPO_CAPIENZA);

    /** @brief Motivo di errore per un codice già usato da un'altra aula (FI1.2). */
    private static final String MOTIVO_CODICE_DUPLICATO = "codice già presente";

    /** @brief Motivo di errore per un codice che non ha il formato richiesto (FI1.20). */
    private static final String MOTIVO_CODICE_FORMATO =
            "inserire una lettera maiuscola, una cifra, il trattino e tre cifre (es. E1-103)";

    /** @brief Motivo di errore per un nome già usato nello stesso edificio (FI1.21): codice dell'edificio. */
    private static final String MOTIVO_NOME_DUPLICATO = "nome già usato da un'altra aula dell'edificio %s";

    /** @brief Motivo di errore per un edificio che non è tra quelli registrati (FI1.22). */
    private static final String MOTIVO_EDIFICIO_SCONOSCIUTO = "scegliere un edificio dell'elenco";

    /** @brief Motivo di errore per un piano che l'edificio non ha (FI1.23): edificio, primo e ultimo piano. */
    private static final String MOTIVO_PIANO_FUORI_EDIFICIO =
            "l'edificio %s ha i piani da %s a %s";

    /** @brief Ordine degli edifici: per codice, senza distinguere maiuscole e minuscole. */
    private static final Comparator<Edificio> ORDINE_EDIFICI =
            Comparator.comparing((Edificio e) -> e.getCodice().toLowerCase(Locale.ROOT));

    /** @brief Messaggio di eliminazione bloccata da una sola prenotazione: codice dell'aula. */
    private static final String MESSAGGIO_UNA_PRENOTAZIONE =
            "L'aula %s ha 1 prenotazione associata e non può essere eliminata.";

    /** @brief Messaggio di eliminazione bloccata da più prenotazioni: codice dell'aula e numero. */
    private static final String MESSAGGIO_PIU_PRENOTAZIONI =
            "L'aula %s ha %s prenotazioni associate e non può essere eliminata.";

    /** @brief Motivo di errore per una data di inizio indisponibilità già trascorsa. */
    private static final String MOTIVO_INIZIO_TRASCORSO = "la data di inizio è già trascorsa";

    /** @brief Motivo di errore per una data di fine indisponibilità già trascorsa. */
    private static final String MOTIVO_FINE_TRASCORSA = "la data di fine è già trascorsa";

    /** @brief Messaggio quando si prova a rendere disponibile un'aula che lo è già. */
    private static final String MESSAGGIO_AULA_GIA_DISPONIBILE =
            "L'aula %s è già disponibile.";

    /**
     * @brief Archivio condiviso in memoria, contenente le aule e le altre
     *        entità del sistema.
     */
    private final Archivio archivio;

    /**
     * @brief Elenco fisso degli edifici registrati, ordinato per codice (ED1.3).
     */
    private final List<Edificio> edifici;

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
     * @pre `archivio != null`
     * @pre `edifici != null`; non contiene `null` né due edifici con lo
     *      stesso codice.
     * @pre `deposito != null`
     * @pre `notifiche != null`
     * @pre `orologio != null`
     * @post Il gestore conserva i riferimenti agli oggetti ricevuti e una
     *       copia ordinata per codice dell'elenco degli edifici: modifiche
     *       successive a `edifici` non hanno effetto sul gestore.
     *
     * @param[in] archivio Archivio in memoria, condiviso con gli altri gestori.
     * @param[in] edifici Edifici registrati nel database, tra cui l'Operatore
     *                    sceglie quello di un'aula (ED1.3).
     * @param[in] deposito Deposito in cui salvare le aule.
     * @param[in] notifiche Servizio che invia le e-mail ai docenti.
     * @param[in] orologio Orologio da cui leggere il momento attuale.
     * @see CaricatoreArchivio#carica()
     * @see it.unisa.diem.isitfree.persistenza.DepositoEdifici#caricaTutti()
     */
    public GestoreAule(Archivio archivio, List<Edificio> edifici, DepositoAule deposito,
            ServizioNotifiche notifiche, Clock orologio) {
        this.archivio = archivio;
        List<Edificio> copia = new ArrayList<>(edifici);
        copia.sort(ORDINE_EDIFICI);
        this.edifici = Collections.unmodifiableList(copia);
        this.deposito = deposito;
        this.notifiche = notifiche;
        this.orologio = orologio;
    }

    /**
     * @brief Restituisce gli edifici tra cui scegliere quello di un'aula (IU2.5).
     *
     * @return Lista non modificabile degli edifici registrati, ordinata per
     *         codice; vuota se nessun edificio è registrato.
     * @see Edificio#getPiani()
     */
    public List<Edificio> getEdifici() {
        return edifici;
    }

    /**
     * @brief Cerca l'edificio con un certo codice.
     *
     * @pre `codice != null`
     *
     * @param[in] codice Codice da cercare; il confronto non distingue
     *                   maiuscole e minuscole.
     * @return L'edificio con quel codice, oppure un risultato vuoto se non è
     *         registrato.
     * @see Edificio#haCodice(String)
     */
    public Optional<Edificio> trovaEdificio(String codice) {
        for (Edificio edificio : edifici) {
            if (edificio.haCodice(codice)) {
                return Optional.of(edificio);
            }
        }
        return Optional.empty();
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
        List<Aula> trovate = new ArrayList<>();
        for (Aula aula : archivio.getAule()) {
            if (criteri.soddisfa(aula)) {
                trovate.add(aula);
            }
        }
        return Collections.unmodifiableList(trovate);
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
     * @param[in] codice Codice identificativo univoco, nel formato `E1-103`.
     * @param[in] nome Nome dell'aula.
     * @param[in] edificio Codice di uno degli edifici registrati; l'aula è
     *                     salvata con il codice scritto come nell'elenco.
     * @param[in] piano Piano dell'edificio.
     * @param[in] capienza Numero di posti.
     * @param[in] dotazioni Strumentazione dell'aula (FI1.15).
     * @return L'aula creata e registrata.
     * @throws DatiNonValidiException se un campo obbligatorio è vuoto (FI1.3),
     *         la capienza non è maggiore di zero (FI1.13), esiste già un'aula
     *         con lo stesso codice, senza distinguere maiuscole e minuscole
     *         (FI1.2), o il codice non ha il formato richiesto (FI1.20),
     *         un'altra aula dello stesso edificio ha lo stesso nome (FI1.21),
     *         l'edificio non è registrato (FI1.22) o il piano non è tra
     *         quelli dell'edificio (FI1.23). L'eccezione riporta tutti i
     *         campi errati.
     * @throws PersistenzaException se il salvataggio non riesce (FI5.6, FI5.8).
     * @see Aula#codiceNelFormato(String)
     * @see Aula#omonimaDi(Aula)
     * @see Archivio#aggiungiAula(Aula)
     * @see DepositoAule#inserisci(Aula)
     */
    public Aula inserisci(String codice, String nome, String edificio, int piano, int capienza,
            Set<Dotazione> dotazioni) throws DatiNonValidiException, PersistenzaException {
        Map<String, String> errori = new LinkedHashMap<>();
        Aula nuova = candidata(codice, nome, edificio, piano, capienza, dotazioni, null, errori);
        if (!errori.containsKey(CAMPO_CODICE)) {
            if (archivio.trovaAula(codice.trim()).isPresent()) {
                errori.put(CAMPO_CODICE, MOTIVO_CODICE_DUPLICATO);
            } else if (!Aula.codiceNelFormato(codice)) {
                errori.put(CAMPO_CODICE, MOTIVO_CODICE_FORMATO);
            }
        }
        segnala(errori);
        deposito.inserisci(nuova);
        archivio.aggiungiAula(nuova);
        return nuova;
    }

    /**
     * @brief Modifica i dati di un'aula e prepara gli eventuali avvisi di variazione della strumentazione (UC2, UC16, UC18).
     *
     * Il codice non è modificabile (FI1.4). Dopo il salvataggio, se l'aula
     * ha prenotazioni non ancora iniziate:
     * - se la modifica ha rimosso almeno una dotazione, prepara la proposta di
     *   avviso di perdita di strumentazione (UC16, FI6.8);
     * - se la modifica ha aggiunto almeno una dotazione, prepara la proposta di
     *   avviso di nuova strumentazione (UC18, FI6.15).
     *
     * Il metodo non invia alcuna e-mail: l'interfaccia grafica mostra ciascuna
     * proposta all'Operatore (IU4.3) e, se l'Operatore conferma, chiama
     * inviaAvviso().
     *
     * Le dotazioni aggiunte e rimosse sono calcolate confrontando l'aula con
     * la candidata prima di aggiornarla; sono future le prenotazioni
     * dell'aula che non iniziano prima del momento attuale.
     *
     * @pre `aula != null` ed è presente nell'archivio; `dotazioni != null`.
     * @post Se il metodo termina normalmente, `aula` è lo stesso oggetto di
     *       prima, contiene i nuovi dati e la modifica è salvata nel deposito;
     *       nessuna e-mail è stata ancora inviata.
     * @post Il risultato contiene `avvisoPerdita` se e solo se sono state
     *       rimosse dotazioni e l'aula ha almeno una prenotazione non ancora
     *       iniziata.
     * @post Il risultato contiene `avvisoNuovaStrumentazione` se e solo se
     *       sono state aggiunte dotazioni e l'aula ha almeno una prenotazione
     *       non ancora iniziata.
     * @post Se il metodo solleva un'eccezione, `aula`, archivio e deposito
     *       non sono cambiati.
     *
     * @param[in,out] aula Aula da modificare.
     * @param[in] nome Nuovo nome.
     * @param[in] edificio Codice del nuovo edificio, tra quelli registrati.
     * @param[in] piano Nuovo piano.
     * @param[in] capienza Nuova capienza.
     * @param[in] dotazioni Nuova strumentazione.
     * @return Le eventuali proposte di avviso per strumentazione rimossa e per
     *         nuova strumentazione.
     * @throws DatiNonValidiException se un campo obbligatorio è vuoto (FI1.3),
     *         la capienza non è maggiore di zero (FI1.13), un'altra aula
     *         dello stesso edificio ha lo stesso nome (FI1.21), l'edificio non
     *         è registrato (FI1.22) o il piano non è tra quelli
     *         dell'edificio (FI1.23).
     * @throws PersistenzaException se il salvataggio non riesce (FI5.6, FI5.8).
     * @see Aula#aggiornaDa(Aula)
     * @see Aula#dotazioniRimosseIn(Aula)
     * @see Aula#dotazioniAggiunteIn(Aula)
     * @see DepositoAule#aggiorna(Aula)
     * @see #inviaAvviso(AvvisoStrumentazione)
     */
    public EsitoModificaAula modifica(Aula aula, String nome, String edificio,
            int piano, int capienza, Set<Dotazione> dotazioni)
            throws DatiNonValidiException, PersistenzaException {
        Map<String, String> errori = new LinkedHashMap<>();
        Aula candidata = candidata(aula.getCodice(), nome, edificio, piano, capienza, dotazioni,
                aula.getIndisponibilita().orElse(null), errori);
        segnala(errori);
        Set<Dotazione> rimosse = aula.dotazioniRimosseIn(candidata);
        Set<Dotazione> aggiunte = aula.dotazioniAggiunteIn(candidata);
        deposito.aggiorna(candidata);
        aula.aggiornaDa(candidata);
        List<Prenotazione> future = rimosse.isEmpty() && aggiunte.isEmpty()
                ? Collections.<Prenotazione>emptyList() : prenotazioniFuture(aula);
        AvvisoStrumentazione avvisoPerdita = rimosse.isEmpty() || future.isEmpty()
                ? null : new AvvisoStrumentazione(aula, AvvisoStrumentazione.Tipo.PERDITA, rimosse, future);
        AvvisoStrumentazione avvisoNuova = aggiunte.isEmpty() || future.isEmpty()
                ? null : new AvvisoStrumentazione(aula, AvvisoStrumentazione.Tipo.AGGIUNTA, aggiunte, future);
        return new EsitoModificaAula(avvisoPerdita, avvisoNuova);
    }

    /**
     * @brief Costruisce l'aula candidata e raccoglie gli errori sui dati: parte comune a inserisci() e modifica().
     *
     * Raccoglie in `errori` i campi segnalati dal costruttore di Aula, poi
     * controlla edificio e piano (FI1.22, FI1.23) e, se l'aula si può
     * costruire, che nessun'altra aula dello stesso edificio abbia lo stesso
     * nome (FI1.21). L'edificio dell'aula è scritto come nell'elenco degli
     * edifici (es. `e1` diventa `E1`).
     *
     * @param[in] codice Codice dell'aula.
     * @param[in] nome Nome dell'aula.
     * @param[in] edificio Codice dell'edificio indicato dall'Operatore.
     * @param[in] piano Piano.
     * @param[in] capienza Capienza.
     * @param[in] dotazioni Strumentazione.
     * @param[in,out] errori Campi errati raccolti finora; riceve quelli nuovi.
     * @return La candidata, oppure `null` se il costruttore ha rifiutato i dati.
     */
    private Aula candidata(String codice, String nome, String edificio, int piano, int capienza,
            Set<Dotazione> dotazioni, PeriodoIndisponibilita indisponibilita,
            Map<String, String> errori) {
        String edificioScelto = edificio;
        if (!ConfrontoTesti.vuoto(edificio)) {
            Optional<Edificio> registrato = trovaEdificio(edificio);
            if (!registrato.isPresent()) {
                errori.put(CAMPO_EDIFICIO, MOTIVO_EDIFICIO_SCONOSCIUTO);
            } else {
                edificioScelto = registrato.get().getCodice();
                if (!registrato.get().haPiano(piano)) {
                    errori.put(CAMPO_PIANO, String.format(MOTIVO_PIANO_FUORI_EDIFICIO,
                            edificioScelto, Integer.toString(registrato.get().getPianoMinimo()),
                            Integer.toString(registrato.get().getPianoMassimo())));
                }
            }
        }
        Aula candidata = null;
        try {
            candidata = new Aula(codice, nome, edificioScelto, piano, capienza, dotazioni,
                    indisponibilita);
        } catch (DatiNonValidiException e) {
            errori.putAll(e.getErrori());
        }
        if (candidata != null) {
            for (Aula altra : archivio.getAule()) {
                if (altra.omonimaDi(candidata)) {
                    errori.put(CAMPO_NOME, String.format(MOTIVO_NOME_DUPLICATO, edificioScelto));
                    break;
                }
            }
        }
        return candidata;
    }

    /**
     * @brief Solleva l'eccezione con tutti gli errori raccolti, se ce ne sono.
     *
     * I campi sono riportati nell'ordine del modulo dell'aula.
     *
     * @param[in] errori Campi errati con il relativo motivo.
     * @throws DatiNonValidiException se `errori` non è vuota.
     */
    private static void segnala(Map<String, String> errori) throws DatiNonValidiException {
        if (errori.isEmpty()) {
            return;
        }
        Map<String, String> ordinati = new LinkedHashMap<>();
        for (String campo : ORDINE_CAMPI) {
            if (errori.containsKey(campo)) {
                ordinati.put(campo, errori.get(campo));
            }
        }
        ordinati.putAll(errori);
        throw new DatiNonValidiException(ordinati);
    }

    /**
     * @brief Seleziona le prenotazioni di un'aula non ancora iniziate.
     *
     * @param[in] aula Aula di cui si vogliono le prenotazioni future.
     * @return Le prenotazioni dell'aula che non iniziano prima del momento
     *         attuale, ordinate per data e ora di inizio.
     * @see Prenotazione#iniziataPrimaDi(LocalDateTime)
     */
    private List<Prenotazione> prenotazioniFuture(Aula aula) {
        LocalDateTime adesso = LocalDateTime.now(orologio);
        List<Prenotazione> future = new ArrayList<>();
        for (Prenotazione p : archivio.prenotazioniDi(aula)) {
            if (!p.iniziataPrimaDi(adesso)) {
                future.add(p);
            }
        }
        return future;
    }

    /**
     * @brief Invia ai docenti l'avviso di variazione della strumentazione (UC16, UC18).
     *
     * Va chiamato solo se l'Operatore ha scelto di inviare l'avviso; se
     * rifiuta, non si chiama nulla e la modifica dell'aula resta valida
     * (FI6.10, FI6.15).
     *
     * @pre `avviso != null` ed è una proposta restituita dall'ultima chiamata a modifica().
     * @post Archivio e deposito non sono cambiati.
     *
     * @param[in] avviso Proposta di avviso (perdita o nuova strumentazione) restituita da modifica().
     * @return L'esito dell'invio, con i docenti avvisati (FI6.14) e gli
     *         indirizzi non raggiunti (FI6.13).
     * @see #modifica
     * @see ServizioNotifiche#inviaAvvisoStrumentazione(AvvisoStrumentazione)
     */
    public EsitoInvio inviaAvviso(AvvisoStrumentazione avviso) {
        return notifiche.inviaAvvisoStrumentazione(avviso);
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
        return archivio.prenotazioniDi(aula).size();
    }

    /**
     * @brief Restituisce le prenotazioni associate a un'aula, passate e future (FI1.24).
     *
     * L'interfaccia grafica le elenca quando l'eliminazione dell'aula è
     * impedita (FI1.6), prima di proporre di cancellarle tutte (FI1.25).
     *
     * @pre `aula != null`
     * @post L'archivio non è modificato.
     *
     * @param[in] aula Aula da esaminare.
     * @return Lista non modificabile delle prenotazioni che riferiscono l'aula,
     *         ordinata per data e ora di inizio; vuota se l'aula può essere eliminata.
     * @see #contaPrenotazioni(Aula)
     * @see GestorePrenotazioni#eliminaTutteDi(Aula)
     * @see Archivio#prenotazioniDi(Aula)
     */
    public List<Prenotazione> prenotazioniDi(Aula aula) {
        return archivio.prenotazioniDi(aula);
    }

    /**
     * @brief Imposta o modifica il periodo di indisponibilità temporanea di un'aula (UC19, FI1.26, FI1.29).
     *
     * Non cancella le prenotazioni dell'aula, che restano in timeout, salva il
     * periodo nel deposito, aggiorna l'aula in memoria e invia automaticamente
     * un'e-mail ai docenti con prenotazioni future nell'aula (FI6.19), che
     * restituisce pronta da inviare.
     *
     * In fase di modifica di un'indisponibilità già attiva è consentito
     * mantenere la data di inizio originaria anche se già trascorsa (ad esempio
     * per prolungare la data di fine).
     *
     * @pre `aula != null` ed è presente nell'archivio.
     * @post Se il metodo termina normalmente, `aula` ha il nuovo periodo di
     *       indisponibilità salvato nel deposito ed è pronto l'avviso per i
     *       docenti con prenotazioni future.
     * @post Se il metodo solleva un'eccezione, `aula`, archivio e deposito non
     *       sono cambiati e nessuna e-mail è stata preparata.
     *
     * @param[in,out] aula Aula da rendere non disponibile o di cui modificare il periodo.
     * @param[in] dataInizio Primo giorno di indisponibilità (incluso).
     * @param[in] dataFine Ultimo giorno di indisponibilità (incluso).
     * @return Le e-mail da inviare automaticamente ai docenti.
     * @throws DatiNonValidiException se una data manca, `dataFine` precede
     *         `dataInizio`, `dataFine` è precedente a oggi, oppure `dataInizio`
     *         è precedente a oggi e diversa dall'inizio già attivo.
     * @throws PersistenzaException se il salvataggio non riesce (FI5.6, FI5.8).
     * @see PeriodoIndisponibilita
     * @see ServizioNotifiche#notificaIndisponibilitaAula(Aula, PeriodoIndisponibilita, List)
     */
    public InvioPreparato impostaIndisponibilita(Aula aula, LocalDate dataInizio, LocalDate dataFine)
            throws DatiNonValidiException, PersistenzaException {
        Map<String, String> errori = new LinkedHashMap<>();
        PeriodoIndisponibilita nuovoPeriodo = null;
        try {
            nuovoPeriodo = new PeriodoIndisponibilita(dataInizio, dataFine);
        } catch (DatiNonValidiException e) {
            errori.putAll(e.getErrori());
        }
        LocalDate oggi = LocalDate.now(orologio);
        Optional<PeriodoIndisponibilita> esistente = aula.getIndisponibilita();
        if (dataInizio != null && dataInizio.isBefore(oggi)
                && (!esistente.isPresent() || !dataInizio.equals(esistente.get().getDataInizio()))) {
            errori.put(PeriodoIndisponibilita.CAMPO_DATA_INIZIO, MOTIVO_INIZIO_TRASCORSO);
        }
        if (dataFine != null && dataFine.isBefore(oggi)
                && !errori.containsKey(PeriodoIndisponibilita.CAMPO_DATA_FINE)) {
            errori.put(PeriodoIndisponibilita.CAMPO_DATA_FINE, MOTIVO_FINE_TRASCORSA);
        }
        segnala(errori);
        Aula candidata = aula.conIndisponibilita(nuovoPeriodo);
        deposito.aggiorna(candidata);
        aula.aggiornaDa(candidata);
        return notifiche.notificaIndisponibilitaAula(
                aula, nuovoPeriodo, archivio.prenotazioniDi(aula));
    }

    /**
     * @brief Rende nuovamente disponibile un'aula prima della scadenza del periodo (UC19, FI1.28).
     *
     * Si comporta in modo identico al ripristino automatico alla scadenza:
     * rimuove il periodo di indisponibilità dal deposito e dall'archivio in
     * memoria e prepara l'e-mail automatica ai docenti interessati (FI6.20).
     *
     * @pre `aula != null` ed è presente nell'archivio.
     * @post Se il metodo termina normalmente, `aula.getIndisponibilita()` è
     *       vuoto, la modifica è salvata nel deposito ed è pronto l'avviso per
     *       i docenti interessati.
     *
     * @param[in,out] aula Aula attualmente non disponibile.
     * @return Le e-mail da inviare automaticamente ai docenti.
     * @throws OperazioneNonConsentitaException se l'aula è già disponibile.
     * @throws PersistenzaException se il salvataggio non riesce (FI5.6, FI5.8).
     * @see #verificaScadenzeIndisponibilita()
     * @see ServizioNotifiche#notificaAulaDisponibile(Aula, PeriodoIndisponibilita, List)
     */
    public InvioPreparato rendiDisponibile(Aula aula)
            throws OperazioneNonConsentitaException, PersistenzaException {
        Optional<PeriodoIndisponibilita> corrente = aula.getIndisponibilita();
        if (!corrente.isPresent()) {
            throw new OperazioneNonConsentitaException(
                    String.format(MESSAGGIO_AULA_GIA_DISPONIBILE, aula.getCodice()));
        }
        return ripristinaDisponibilita(aula, corrente.get());
    }

    /**
     * @brief Verifica senza accedere al database se esistono aule con indisponibilità scaduta (FI1.27).
     *
     * @post L'archivio non è modificato.
     *
     * @return `true` se almeno un'aula ha un periodo di indisponibilità la cui
     *         data di fine è precedente a oggi, `false` altrimenti.
     * @see #verificaScadenzeIndisponibilita()
     */
    public boolean hasIndisponibilitaScadute() {
        LocalDate oggi = LocalDate.now(orologio);
        for (Aula aula : archivio.getAule()) {
            Optional<PeriodoIndisponibilita> periodo = aula.getIndisponibilita();
            if (periodo.isPresent() && periodo.get().scadutoRispettoA(oggi)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @brief Ripristina automaticamente tutte le aule il cui periodo di indisponibilità è scaduto (FI1.27, FI6.20).
     *
     * Per ogni aula il cui periodo è scaduto rispetto alla data odierna
     * (`dataFine < oggi`), rimuove l'indisponibilità dal deposito e dalla
     * memoria e prepara l'e-mail automatica di ritorno alla disponibilità per i
     * docenti interessati.
     *
     * @post Nessuna aula dell'archivio ha un periodo di indisponibilità scaduto.
     *
     * @return Mappa delle aule ripristinate (in ordine di codice) con le
     *         relative e-mail da inviare; vuota se nessuna aula era scaduta.
     * @throws PersistenzaException se il salvataggio di una riattivazione non riesce.
     * @see #rendiDisponibile(Aula)
     * @see #hasIndisponibilitaScadute()
     */
    public Map<Aula, InvioPreparato> verificaScadenzeIndisponibilita() throws PersistenzaException {
        LocalDate oggi = LocalDate.now(orologio);
        Map<Aula, InvioPreparato> ripristinate = new LinkedHashMap<>();
        for (Aula aula : archivio.getAule()) {
            Optional<PeriodoIndisponibilita> periodo = aula.getIndisponibilita();
            if (periodo.isPresent() && periodo.get().scadutoRispettoA(oggi)) {
                ripristinate.put(aula, ripristinaDisponibilita(aula, periodo.get()));
            }
        }
        return Collections.unmodifiableMap(ripristinate);
    }

    /**
     * @brief Parte comune a rendiDisponibile() e verificaScadenzeIndisponibilita().
     *
     * @param[in,out] aula Aula da ripristinare.
     * @param[in] periodoTerminato Periodo di indisponibilità appena terminato.
     * @return Le e-mail da inviare automaticamente ai docenti.
     * @throws PersistenzaException se il salvataggio non riesce.
     */
    private InvioPreparato ripristinaDisponibilita(Aula aula, PeriodoIndisponibilita periodoTerminato)
            throws PersistenzaException {
        Aula candidata = aula.conIndisponibilita(null);
        deposito.aggiorna(candidata);
        aula.aggiornaDa(candidata);
        return notifiche.notificaAulaDisponibile(
                aula, periodoTerminato, archivio.prenotazioniDi(aula));
    }

    /**
     * @brief Elimina un'aula senza prenotazioni (UC3).
     *
     * Ripete il controllo sulle prenotazioni associate anche se
     * l'interfaccia grafica lo ha già fatto con contaPrenotazioni().
     *
     * @pre `aula != null`
     * @pre `aula` è presente nell'archivio.
     * @post Se il metodo termina normalmente, l'aula non è più né
     *       nell'archivio né nel deposito.
     * @post Se il metodo solleva un'eccezione, archivio e deposito non sono
     *       cambiati.
     *
     * @param[in] aula Aula da eliminare.
     * @throws OperazioneNonConsentitaException se l'aula ha almeno una
     *         prenotazione associata, passata o futura (FI1.6); il messaggio
     *         riporta il codice dell'aula e il numero di prenotazioni.
     * @throws PersistenzaException se l'eliminazione non riesce (FI5.6, FI5.8).
     * @see #contaPrenotazioni(Aula)
     * @see Archivio#rimuoviAula(Aula)
     * @see DepositoAule#elimina(Aula)
     */
    public void elimina(Aula aula) throws OperazioneNonConsentitaException, PersistenzaException {
        int associate = contaPrenotazioni(aula);
        if (associate == 1) {
            throw new OperazioneNonConsentitaException(
                    String.format(MESSAGGIO_UNA_PRENOTAZIONE, aula.getCodice()));
        }
        if (associate > 1) {
            throw new OperazioneNonConsentitaException(String.format(MESSAGGIO_PIU_PRENOTAZIONI,
                    aula.getCodice(), Integer.toString(associate)));
        }
        deposito.elimina(aula);
        archivio.rimuoviAula(aula);
    }
}
