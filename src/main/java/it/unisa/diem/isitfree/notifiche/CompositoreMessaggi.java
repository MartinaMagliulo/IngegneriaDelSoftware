/**
 * @file CompositoreMessaggi.java
 * @brief Definisce la classe CompositoreMessaggi.
 * @author Daniele Iannone
 * @date 13 dicembre 2026
 * @version 1.2
 */
package it.unisa.diem.isitfree.notifiche;

import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.Intervallo;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.util.Formati;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/**
 * @brief Scrive il testo delle e-mail destinate ai docenti.
 *
 * Ha una sola responsabilità: dato ciò che è successo, produrre destinatario,
 * oggetto e corpo del messaggio. Non decide se e a chi scrivere (lo fa
 * {@link ServizioNotifiche}) e non invia (lo fa {@link ServizioPosta}). Se cambia il testo di
 * un'e-mail si modifica solo questa classe.
 *
 * I messaggi sono in italiano (NF12); date e orari sono formattati tramite
 * {@link it.unisa.diem.isitfree.util.Formati} (NF15). La classe non mantiene
 * stato e i suoi metodi producono un nuovo {@link Messaggio} a partire dai
 * dati ricevuti.
 *
 * Ogni corpo ha la stessa struttura: saluto al docente, un paragrafo che
 * spiega che cosa è successo, i dati della prenotazione (o l'elenco delle
 * date), la firma della segreteria e una nota sull'invio automatico. Le parti
 * comuni sono scritte una volta sola nei metodi privati.
 *
 * @invariant La classe non mantiene stato mutabile tra una chiamata e l'altra.
 * @see Messaggio
 * @see ServizioNotifiche
 * @see it.unisa.diem.isitfree.util.Formati
 */
public class CompositoreMessaggi {

    // ------------------------------------------------------------- struttura

    /** @brief Separatore tra le righe del corpo. */
    private static final String A_CAPO = "\n";

    /** @brief Separatore tra i paragrafi del corpo (una riga vuota). */
    private static final String FINE_PARAGRAFO = A_CAPO + A_CAPO;

    /** @brief Saluto iniziale: nome e cognome del docente. */
    private static final String SALUTO = "Gentile prof. %s %s,";

    /** @brief Formula di chiusura, prima della firma. */
    private static final String CHIUSURA = "Cordiali saluti,";

    /** @brief Firma di tutti i messaggi. */
    private static final String FIRMA = "Segreteria didattica – Dipartimento DIEM";

    /** @brief Nota finale sull'origine del messaggio. */
    private static final String NOTA_AUTOMATICA = "Questo messaggio è stato inviato "
            + "automaticamente dal sistema di prenotazione delle aule IsItFree?.";

    // --------------------------------------------------------------- oggetti

    /** @brief Oggetto della conferma di una prenotazione singola: codice dell'aula e data. */
    private static final String OGGETTO_CONFERMA = "Conferma prenotazione – %s – %s";

    /** @brief Oggetto della conferma di una prenotazione ricorrente: codici delle aule. */
    private static final String OGGETTO_CONFERMA_SERIE = "Conferma prenotazione ricorrente – %s";

    /** @brief Oggetto dell'e-mail con i dati aggiornati: codice dell'aula e data. */
    private static final String OGGETTO_MODIFICA = "Prenotazione modificata – %s – %s";

    /** @brief Oggetto dell'e-mail al docente precedente: codice dell'aula e data. */
    private static final String OGGETTO_RIASSEGNAZIONE = "Prenotazione non più assegnata – %s – %s";

    /** @brief Oggetto della cancellazione di una prenotazione: codice dell'aula e data. */
    private static final String OGGETTO_CANCELLAZIONE = "Prenotazione cancellata – %s – %s";

    /** @brief Oggetto della cancellazione di più date: codici delle aule. */
    private static final String OGGETTO_CANCELLAZIONE_PIU_DATE = "Prenotazioni cancellate – %s";

    /** @brief Oggetto dell'avviso di perdita di strumentazione: codice dell'aula. */
    private static final String OGGETTO_PERDITA_STRUMENTAZIONE =
            "Avviso: strumentazione rimossa dall'aula %s";

    /** @brief Oggetto dell'avviso di nuova strumentazione: codice dell'aula. */
    private static final String OGGETTO_NUOVA_STRUMENTAZIONE =
            "Avviso: nuova strumentazione nell'aula %s";

    // ---------------------------------------------------------- introduzioni

    /** @brief Introduzione della conferma di una prenotazione singola. */
    private static final String INTRO_CONFERMA =
            "la informiamo che è stata registrata la seguente prenotazione a Suo nome.";

    /** @brief Introduzione della conferma di una prenotazione ricorrente. */
    private static final String INTRO_CONFERMA_SERIE = "la informiamo che è stata registrata "
            + "la seguente prenotazione ricorrente a Suo nome, con cadenza settimanale.";

    /** @brief Introduzione dell'e-mail con i dati aggiornati. */
    private static final String INTRO_MODIFICA = "la informiamo che una prenotazione a Suo "
            + "nome è stata modificata. Di seguito i dati aggiornati.";

    /** @brief Nota per la modifica di un'occorrenza di una prenotazione ricorrente (FI4.9). */
    private static final String NOTA_OCCORRENZA = "La modifica riguarda solo questa data: "
            + "le altre date della prenotazione ricorrente restano invariate.";

    /** @brief Introduzione dell'e-mail al docente precedente: nome e cognome del nuovo docente. */
    private static final String INTRO_RIASSEGNAZIONE = "la informiamo che la seguente "
            + "prenotazione non è più a Suo nome: ora ne è responsabile il prof. %s %s.";

    /** @brief Introduzione della cancellazione di una prenotazione. */
    private static final String INTRO_CANCELLAZIONE =
            "la informiamo che la seguente prenotazione a Suo nome è stata cancellata.";

    /** @brief Introduzione della cancellazione di più date. */
    private static final String INTRO_CANCELLAZIONE_PIU_DATE =
            "la informiamo che le seguenti prenotazioni a Suo nome sono state cancellate.";

    /** @brief Introduzione dell'avviso di perdita di strumentazione: descrizione dell'aula. */
    private static final String INTRO_PERDITA_STRUMENTAZIONE =
            "la informiamo che dall'aula %s è stata rimossa la seguente strumentazione:";

    /** @brief Titolo dell'elenco delle prenotazioni future nell'avviso. */
    private static final String TITOLO_PRENOTAZIONI_FUTURE =
            "Le Sue prenotazioni future in quest'aula sono:";

    /** @brief Introduzione dell'avviso di nuova strumentazione: descrizione dell'aula. */
    private static final String INTRO_NUOVA_STRUMENTAZIONE =
            "la informiamo che nell'aula %s è stata aggiunta la seguente strumentazione:";

    /** @brief Nota finale dell'avviso di nuova strumentazione. */
    private static final String NOTA_NUOVA_STRUMENTAZIONE = "La nuova strumentazione è "
            + "disponibile anche per le Sue attività già prenotate in quest'aula: le "
            + "prenotazioni restano invariate e non è richiesta alcuna azione da parte Sua.";

    /** @brief Invito finale dell'avviso di perdita di strumentazione. */
    private static final String INVITO_PERDITA_STRUMENTAZIONE = "Se la strumentazione "
            + "rimossa è necessaria per le Sue attività, La invitiamo a contattare la "
            + "segreteria per concordare una soluzione.";

    // ------------------------------------------------- dati della prenotazione

    /** @brief Riga con l'aula: descrizione dell'aula. */
    private static final String RIGA_AULA = "Aula: %s";

    /** @brief Riga con il tipo di attività: etichetta del tipo. */
    private static final String RIGA_TIPO = "Tipo di attività: %s";

    /** @brief Riga con la denominazione dell'attività. */
    private static final String RIGA_DENOMINAZIONE = "Denominazione: %s";

    /** @brief Riga con la data (gg/mm/aaaa). */
    private static final String RIGA_DATA = "Data: %s";

    /** @brief Riga con la fascia oraria. */
    private static final String RIGA_ORARIO = "Orario: %s";

    /** @brief Titolo dell'elenco delle date di una serie: numero di occorrenze. */
    private static final String TITOLO_DATE_SERIE = "Date e orari delle occorrenze (%s):";

    /** @brief Descrizione di un'aula: codice, nome, edificio e piano. */
    private static final String DESCRIZIONE_AULA = "%s – %s, edificio %s, piano %s";

    /** @brief Fascia oraria: ora di inizio e ora di fine (hh:mm). */
    private static final String FASCIA_ORARIA = "dalle %s alle %s";

    /** @brief Voce di un elenco puntato. */
    private static final String VOCE = "- %s";

    /** @brief Data e fascia oraria di una prenotazione in un elenco. */
    private static final String DATA_E_ORARIO = "%s %s";

    /** @brief Attività di una prenotazione in un elenco: tipo e denominazione. */
    private static final String ATTIVITA = "%s: %s «%s»";

    /** @brief Aula di una prenotazione in un elenco. */
    private static final String CON_AULA = "%s, aula %s";

    /** @brief Separatore tra i codici delle aule in un oggetto. */
    private static final String SEPARATORE_CODICI = ", ";

    /**
     * @brief Scrive l'e-mail di conferma di una nuova prenotazione o di una nuova serie.
     *
     * Per una prenotazione singola il corpo riporta aula, tipo di attività,
     * denominazione, data, ora di inizio e ora di fine (FI6.1). Per una serie
     * riporta i dati comuni e le date di tutte le occorrenze, in un solo
     * messaggio (FI6.2).
     *
     * @pre `prenotazioni != null`, la lista non è vuota.
     * @pre  tutte le prenotazioni hanno lo stesso docente
     *       (una prenotazione singola oppure le occorrenze di una stessa serie).
     *
     * @param[in] prenotazioni Prenotazione appena registrata, oppure tutte le
     *                         occorrenze della serie appena registrata,
     *                         nell'ordine in cui devono comparire nel messaggio.
     * @return Messaggio indirizzato al docente responsabile, con i dati
     *         della prenotazione o di tutte le occorrenze della serie.
     * @see ServizioNotifiche#notificaInserimento(List<Prenotazione>)
     */
    public Messaggio confermaInserimento(List<Prenotazione> prenotazioni) {
        Prenotazione prima = prenotazioni.get(0);
        Docente docente = prima.getDocente();
        if (prenotazioni.size() == 1 && !prima.inSerie()) {
            return new Messaggio(docente.getEmail(), oggetto(OGGETTO_CONFERMA, prima),
                    corpo(docente, INTRO_CONFERMA, dettagli(prima)));
        }
        String dateSerie = String.format(TITOLO_DATE_SERIE, Integer.toString(prenotazioni.size())) + A_CAPO
                + elenco(prenotazioni, this::dataEOrario);
        return new Messaggio(docente.getEmail(),
                String.format(OGGETTO_CONFERMA_SERIE, codiciAule(prenotazioni)),
                corpo(docente, INTRO_CONFERMA_SERIE, attivita(prima), dateSerie));
    }

    /**
     * @brief Scrive l'e-mail con i dati aggiornati di una prenotazione modificata (FI6.3).
     *
     * Se la prenotazione è un'occorrenza di una serie, il corpo precisa che le
     * altre date non sono cambiate (FI4.9).
     *
     * @pre `prenotazione != null`
     *
     * @param[in] prenotazione Prenotazione nello stato risultante dalla modifica.
     * @return Messaggio indirizzato al docente attualmente responsabile della
     *         prenotazione, contenente i dati aggiornati.
     * @see ServizioNotifiche#notificaModifica(Prenotazione, Docente)
     * @see #riassegnazione(Prenotazione, Docente)
     */
    public Messaggio aggiornamento(Prenotazione prenotazione) {
        Docente docente = prenotazione.getDocente();
        String oggetto = oggetto(OGGETTO_MODIFICA, prenotazione);
        String corpo = prenotazione.inSerie()
                ? corpo(docente, INTRO_MODIFICA, dettagli(prenotazione), NOTA_OCCORRENZA)
                : corpo(docente, INTRO_MODIFICA, dettagli(prenotazione));
        return new Messaggio(docente.getEmail(), oggetto, corpo);
    }

    /**
     * @brief Scrive l'e-mail che informa un docente che una prenotazione non gli è più assegnata (FI6.4).
     *
     * Del nuovo docente responsabile riporta solo nome e cognome.
     *
     * @pre `prenotazione != null && precedente != null`
     *
     * @param[in] prenotazione Prenotazione dopo la modifica, ora assegnata a
     *                         un altro docente.
     * @param[in] precedente Docente che ne era responsabile prima della modifica.
     * @return Messaggio indirizzato a `precedente`, che lo informa della riassegnazione
     *         della prenotazione.
     * @see ServizioNotifiche#notificaModifica(Prenotazione, Docente)
     * @see #aggiornamento(Prenotazione)
     */
    public Messaggio riassegnazione(Prenotazione prenotazione, Docente precedente) {
        Docente attuale = prenotazione.getDocente();
        String introduzione = String.format(INTRO_RIASSEGNAZIONE, attuale.getNome(),
                attuale.getCognome());
        return new Messaggio(precedente.getEmail(), oggetto(OGGETTO_RIASSEGNAZIONE, prenotazione),
                corpo(precedente, introduzione, dettagli(prenotazione)));
    }

    /**
     * @brief Scrive l'e-mail che informa un docente della cancellazione di sue prenotazioni.
     *
     * Per una sola prenotazione il corpo ne riporta i dati (FI6.5); per più
     * occorrenze di una serie riporta le date cancellate, in un solo
     * messaggio (FI6.6).
     *
     * @pre `docente != null`; `prenotazioni != null` e la lista non è vuota
     * @pre  Tutte le prenotazioni hanno `docente` come responsabile.
     *
     * @param[in] docente Docente da informare della cancellazione.
     * @param[in] prenotazioni Prenotazioni cancellate appartenenti al docente,
     *                         nell'ordine in cui devono essere riportate nel messaggio.
     * @return Messaggio indirizzato a `docente`, con i dati della prenotazione
     *         cancellata oppure delle occorrenze cancellate dalla serie.
     * @see ServizioNotifiche#notificaCancellazione(List<Prenotazione>)
     */
    public Messaggio cancellazione(Docente docente, List<Prenotazione> prenotazioni) {
        if (prenotazioni.size() == 1) {
            Prenotazione cancellata = prenotazioni.get(0);
            return new Messaggio(docente.getEmail(), oggetto(OGGETTO_CANCELLAZIONE, cancellata),
                    corpo(docente, INTRO_CANCELLAZIONE, dettagli(cancellata)));
        }
        return new Messaggio(docente.getEmail(),
                String.format(OGGETTO_CANCELLAZIONE_PIU_DATE, codiciAule(prenotazioni)),
                corpo(docente, INTRO_CANCELLAZIONE_PIU_DATE,
                        elenco(prenotazioni, this::rigaConAula)));
    }

    /**
     * @brief Scrive l'e-mail che avvisa un docente della perdita di strumentazione di un'aula (FI6.9).
     *
     * Il corpo riporta l'aula, le dotazioni rimosse e l'elenco delle
     * prenotazioni future del docente in quell'aula.
     *
     * @pre `avviso != null && docente != null`
     * @pre `docente` è presente tra i docenti restituiti da
     *      `avviso.getDocenti()`.
     *
     * @param[in] avviso Dati della modifica dell'aula, comprese le dotazioni
     *                   rimosse e le prenotazioni future interessate.
     * @param[in] docente Docente da informare della perdita di strumentazione.
     * @return Il messaggio indirizzato a `docente`.
     * @see ServizioNotifiche#inviaAvvisoStrumentazione(AvvisoStrumentazione)
     * @see AvvisoStrumentazione#prenotazioniDi(Docente)
     */
    public Messaggio perditaStrumentazione(AvvisoStrumentazione avviso, Docente docente) {
        Aula aula = avviso.getAula();
        StringBuilder rimosse = new StringBuilder(
                String.format(INTRO_PERDITA_STRUMENTAZIONE, descrizione(aula)));
        for (Dotazione dotazione : avviso.getDotazioniRimosse()) {
            rimosse.append(A_CAPO).append(String.format(VOCE, dotazione.getEtichetta()));
        }
        String future = TITOLO_PRENOTAZIONI_FUTURE + A_CAPO
                + elenco(avviso.prenotazioniDi(docente), this::riga);
        return new Messaggio(docente.getEmail(),
                String.format(OGGETTO_PERDITA_STRUMENTAZIONE, aula.getCodice()),
                corpo(docente, rimosse.toString(), future, INVITO_PERDITA_STRUMENTAZIONE));
    }

    /**
     * @brief Scrive l'e-mail che avvisa un docente della nuova strumentazione di un'aula (FI6.16).
     *
     * Il corpo riporta l'aula, le dotazioni aggiunte e l'elenco delle
     * prenotazioni future del docente in quell'aula.
     *
     * @pre `aula != null && docente != null`; `aggiunte` non è vuoto;
     *      `prenotazioni` non è vuota, sono tutte nell'aula e hanno `docente`
     *      come responsabile.
     *
     * @param[in] aula Aula modificata, con i dati aggiornati.
     * @param[in] aggiunte Dotazioni aggiunte all'aula.
     * @param[in] docente Docente da avvisare.
     * @param[in] prenotazioni Prenotazioni future del docente nell'aula,
     *                         nell'ordine in cui devono comparire nel messaggio.
     * @return Il messaggio indirizzato a `docente`.
     * @see ServizioNotifiche#notificaNuovaStrumentazione(Aula, Set<Dotazione>, List<Prenotazione>)
     * @see #perditaStrumentazione(AvvisoStrumentazione, Docente)
     */
    public Messaggio nuovaStrumentazione(Aula aula, Set<Dotazione> aggiunte, Docente docente,
            List<Prenotazione> prenotazioni) {
        StringBuilder nuove = new StringBuilder(
                String.format(INTRO_NUOVA_STRUMENTAZIONE, descrizione(aula)));
        for (Dotazione dotazione : aggiunte) {
            nuove.append(A_CAPO).append(String.format(VOCE, dotazione.getEtichetta()));
        }
        String future = TITOLO_PRENOTAZIONI_FUTURE + A_CAPO + elenco(prenotazioni, this::riga);
        return new Messaggio(docente.getEmail(),
                String.format(OGGETTO_NUOVA_STRUMENTAZIONE, aula.getCodice()),
                corpo(docente, nuove.toString(), future, NOTA_NUOVA_STRUMENTAZIONE));
    }

    // ------------------------------------------------------------ parti comuni

    /**
     * @brief Compone il corpo di un messaggio: saluto, paragrafi, firma e nota finale.
     *
     * @param[in] docente Destinatario, nominato nel saluto.
     * @param[in] paragrafi Paragrafi del messaggio, separati da una riga vuota.
     * @return Il corpo completo del messaggio.
     */
    private String corpo(Docente docente, String... paragrafi) {
        StringBuilder testo = new StringBuilder(
                String.format(SALUTO, docente.getNome(), docente.getCognome()));
        for (String paragrafo : paragrafi) {
            testo.append(FINE_PARAGRAFO).append(paragrafo);
        }
        testo.append(FINE_PARAGRAFO).append(CHIUSURA).append(A_CAPO).append(FIRMA)
                .append(FINE_PARAGRAFO).append(NOTA_AUTOMATICA);
        return testo.toString();
    }

    /**
     * @brief Compone l'oggetto di un messaggio che riguarda una sola prenotazione.
     *
     * @param[in] formato Formato dell'oggetto, con il posto per codice dell'aula e data.
     * @param[in] prenotazione Prenotazione di cui si parla.
     * @return L'oggetto con il codice dell'aula e la data (gg/mm/aaaa).
     */
    private String oggetto(String formato, Prenotazione prenotazione) {
        return String.format(formato, prenotazione.getAula().getCodice(),
                Formati.data(prenotazione.getIntervallo().getData()));
    }

    /**
     * @brief Descrive tutti i dati di una prenotazione, una voce per riga.
     *
     * @param[in] prenotazione Prenotazione da descrivere.
     * @return Aula, tipo di attività, denominazione, data e orario.
     */
    private String dettagli(Prenotazione prenotazione) {
        Intervallo intervallo = prenotazione.getIntervallo();
        return attivita(prenotazione)
                + A_CAPO + String.format(RIGA_DATA, Formati.data(intervallo.getData()))
                + A_CAPO + String.format(RIGA_ORARIO, fasciaOraria(intervallo));
    }

    /**
     * @brief Descrive i dati di una prenotazione che non dipendono dalla data.
     *
     * Sono i dati comuni alle occorrenze di una serie appena registrata.
     *
     * @param[in] prenotazione Prenotazione da descrivere.
     * @return Aula, tipo di attività e denominazione, una voce per riga.
     */
    private String attivita(Prenotazione prenotazione) {
        return String.format(RIGA_AULA, descrizione(prenotazione.getAula()))
                + A_CAPO + String.format(RIGA_TIPO, prenotazione.getTipo().getEtichetta())
                + A_CAPO + String.format(RIGA_DENOMINAZIONE, prenotazione.getDenominazione());
    }

    /**
     * @brief Scrive un elenco puntato con una voce per prenotazione.
     *
     * @param[in] prenotazioni Prenotazioni da elencare, nell'ordine ricevuto.
     * @param[in] voce Testo di una voce, calcolato da una prenotazione.
     * @return Le voci, una per riga.
     */
    private String elenco(List<Prenotazione> prenotazioni, Function<Prenotazione, String> voce) {
        List<String> righe = new ArrayList<>();
        for (Prenotazione p : prenotazioni) {
            righe.add(String.format(VOCE, voce.apply(p)));
        }
        return String.join(A_CAPO, righe);
    }

    /**
     * @brief Voce di elenco con data e orario di una prenotazione.
     *
     * @param[in] prenotazione Prenotazione da descrivere.
     * @return Ad esempio «14/12/2026 dalle 09:00 alle 11:00».
     */
    private String dataEOrario(Prenotazione prenotazione) {
        Intervallo intervallo = prenotazione.getIntervallo();
        return String.format(DATA_E_ORARIO, Formati.data(intervallo.getData()),
                fasciaOraria(intervallo));
    }

    /**
     * @brief Voce di elenco con data, orario e attività di una prenotazione.
     *
     * @param[in] prenotazione Prenotazione da descrivere.
     * @return Ad esempio «14/12/2026 dalle 09:00 alle 11:00: Lezione «Analisi I»».
     */
    private String riga(Prenotazione prenotazione) {
        return String.format(ATTIVITA, dataEOrario(prenotazione),
                prenotazione.getTipo().getEtichetta(), prenotazione.getDenominazione());
    }

    /**
     * @brief Voce di elenco con data, orario, attività e aula di una prenotazione.
     *
     * @param[in] prenotazione Prenotazione da descrivere.
     * @return La voce di riga(), seguita dalla descrizione dell'aula.
     */
    private String rigaConAula(Prenotazione prenotazione) {
        return String.format(CON_AULA, riga(prenotazione), descrizione(prenotazione.getAula()));
    }

    /**
     * @brief Descrive un'aula con codice, nome, edificio e piano.
     *
     * @param[in] aula Aula da descrivere.
     * @return Ad esempio «E2-001 – Aula Magna, edificio E2, piano 0».
     */
    private String descrizione(Aula aula) {
        return String.format(DESCRIZIONE_AULA, aula.getCodice(), aula.getNome(),
                aula.getEdificio(), Integer.toString(aula.getPiano()));
    }

    /**
     * @brief Scrive la fascia oraria di un intervallo.
     *
     * @param[in] intervallo Intervallo da descrivere.
     * @return Ad esempio «dalle 09:00 alle 11:00».
     */
    private String fasciaOraria(Intervallo intervallo) {
        return String.format(FASCIA_ORARIA, Formati.ora(intervallo.getOraInizio()),
                Formati.ora(intervallo.getOraFine()));
    }

    /**
     * @brief Elenca i codici delle aule di alcune prenotazioni, senza ripetizioni.
     *
     * @param[in] prenotazioni Prenotazioni di cui si vogliono le aule.
     * @return I codici, nell'ordine in cui compaiono, separati da virgole.
     */
    private String codiciAule(List<Prenotazione> prenotazioni) {
        Set<String> codici = new LinkedHashSet<>();
        for (Prenotazione p : prenotazioni) {
            codici.add(p.getAula().getCodice());
        }
        return String.join(SEPARATORE_CODICI, codici);
    }
}
