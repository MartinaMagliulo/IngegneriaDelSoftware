/**
 * @file InserimentoRapido.java
 * @brief Definisce la classe di utilità InserimentoRapido.
 * @author Massimiliano Spadoni
 * @date 12 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.util.ConfrontoTesti;
import it.unisa.diem.isitfree.util.Formati;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.skin.ComboBoxListViewSkin;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.util.StringConverter;

/**
 * @brief Aiuti alla compilazione veloce dei moduli: date, orari ed elenchi con ricerca.
 *
 * Raccoglie in un punto solo i comportamenti che rendono rapido compilare un
 * modulo dalla tastiera:
 * - nei selettori di data le barre di gg/mm/aaaa si scrivono da sole e non
 *   si raddoppiano se l'Operatore le digita comunque;
 * - negli orari i due punti si scrivono da soli, "9", "930" o "9.30"
 *   diventano 09:00 e 09:30, le frecce su e giù cambiano l'ora (di un'ora) o i
 *   minuti (di mezz'ora), un elenco propone gli orari e l'ora di fine è
 *   proposta da sola dopo l'ora di inizio;
 * - in un elenco di scelta lungo (i docenti) si scrive parte del nome o del
 *   cognome e l'elenco si restringe alle voci che corrispondono.
 *
 * Le regole che riscrivono il testo sono metodi statici senza stato, che non
 * usano JavaFX e sono controllati dai test di unità; gli altri metodi le
 * collegano ai controlli e vanno chiamati dal thread dell'interfaccia grafica.
 *
 * La classe non può essere istanziata.
 *
 * @see Dialoghi#impostaData(DatePicker)
 * @see ModuloPrenotazioneController
 */
final class InserimentoRapido {

    /**
     * @brief Regole di scrittura di un campo a gruppi di cifre (data o orario).
     */
    enum Maschera {
        /** @brief Data gg/mm/aaaa. */
        DATA('/', 10, "/.-") {
            @Override
            String componi(String testo) {
                return componiData(testo);
            }
        },
        /** @brief Orario hh:mm. */
        ORA(':', 5, ":.,") {
            @Override
            String componi(String testo) {
                return componiOra(testo);
            }
        };

        /** @brief Carattere che separa i gruppi di cifre. */
        private final char separatore;
        /** @brief Lunghezza del testo completo. */
        private final int lunghezzaMassima;
        /** @brief Caratteri che l'Operatore può digitare al posto del separatore. */
        private final String separatoriAccettati;

        /**
         * @brief Crea una maschera.
         *
         * @param[in] separatore Carattere che separa i gruppi di cifre.
         * @param[in] lunghezzaMassima Lunghezza del testo completo.
         * @param[in] separatoriAccettati Caratteri letti come separatore.
         */
        Maschera(char separatore, int lunghezzaMassima, String separatoriAccettati) {
            this.separatore = separatore;
            this.lunghezzaMassima = lunghezzaMassima;
            this.separatoriAccettati = separatoriAccettati;
        }

        /**
         * @brief Riscrive nella forma della maschera un testo scritto dall'inizio del campo.
         *
         * @param[in] testo Cifre e separatori, nell'ordine in cui sono stati digitati.
         * @return Il testo nella forma della maschera.
         */
        abstract String componi(String testo);

        /**
         * @brief Tiene di un testo digitato o incollato solo le cifre e i separatori.
         *
         * I caratteri accettati come separatore (es. "." in "9.30")
         * diventano il separatore della maschera; gli altri sono scartati.
         *
         * @param[in] testo Testo digitato o incollato.
         * @return Il testo ripulito, eventualmente vuoto.
         */
        String pulisci(String testo) {
            StringBuilder pulito = new StringBuilder();
            for (char c : testo.toCharArray()) {
                if (cifra(c)) {
                    pulito.append(c);
                } else if (separatoriAccettati.indexOf(c) >= 0) {
                    pulito.append(separatore);
                }
            }
            return pulito.toString();
        }
    }

    /**
     * @brief Esito della riscrittura di un campo: testo da mostrare e posizione del cursore.
     */
    static final class Riscrittura {
        /** @brief Testo completo del campo dopo la modifica. */
        final String testo;
        /** @brief Posizione del cursore nel nuovo testo. */
        final int cursore;

        /**
         * @brief Crea l'esito di una riscrittura.
         *
         * @param[in] testo Testo completo del campo.
         * @param[in] cursore Posizione del cursore.
         */
        Riscrittura(String testo, int cursore) {
            this.testo = testo;
            this.cursore = cursore;
        }
    }

    /** @brief Numero massimo di cifre di giorno, mese e anno. */
    private static final int[] CIFRE_DATA = {2, 2, 4};

    /** @brief Primo orario proposto per l'inizio. */
    static final LocalTime PRIMA_PROPOSTA = LocalTime.of(8, 0);

    /** @brief Ultimo orario proposto per l'inizio. */
    static final LocalTime ULTIMA_PROPOSTA = LocalTime.of(21, 0);

    /** @brief Ultimo orario proposto per la fine. */
    static final LocalTime ULTIMA_FINE = LocalTime.of(22, 0);

    /** @brief Distanza tra due orari proposti e passo delle frecce sui minuti. */
    static final int PASSO_MINUTI = 30;

    /** @brief Durata proposta di una prenotazione, per l'ora di fine. */
    static final Duration DURATA_PROPOSTA = Duration.ofHours(2);

    /** @brief Posizione dei due punti in un orario completo (hh:mm). */
    private static final int DUE_PUNTI = 2;

    /** @brief Minuti in un'ora. */
    private static final int MINUTI_ORA = 60;

    /** @brief Classe di stile della durata accanto agli orari di fine proposti. */
    private static final String CLASSE_DURATA = "durata-proposta";

    /** @brief Classe di stile del testo mostrato quando nessuna voce corrisponde alla ricerca. */
    private static final String CLASSE_NESSUNA = "nessuna-corrispondenza";

    /**
     * @brief Costruttore privato: la classe non deve essere istanziata.
     */
    private InserimentoRapido() {
        throw new UnsupportedOperationException("Classe di utilità: non istanziabile");
    }

    // ================================================== regole sul testo

    /**
     * @brief Calcola il testo di un campo con maschera dopo una modifica dell'Operatore.
     *
     * Le regole sono quelle di un campo a gruppi di cifre:
     * - scrivendo in fondo al campo (anche incollando o sostituendo tutto il
     *   testo) il testo è ricomposto con Maschera#componi: il separatore si
     *   scrive da solo e non si raddoppia;
     * - scrivendo in mezzo sono accettati solo cifre e separatori; a campo
     *   pieno una cifra sostituisce quella che segue il cursore;
     * - cancellando con Backspace o Canc un separatore in mezzo al testo
     *   si cancella la cifra accanto, così i gruppi restano al loro posto;
     *   le altre cancellazioni restano come sono.
     *
     * @pre `maschera != null && prima != null && inserito != null`;
     *      `0 <= inizio <= fine <= prima.length()`.
     *
     * @param[in] maschera Regole del campo.
     * @param[in] prima Testo del campo prima della modifica.
     * @param[in] inizio Inizio del tratto sostituito.
     * @param[in] fine Fine (esclusa) del tratto sostituito.
     * @param[in] inserito Testo inserito al posto del tratto; vuoto per una cancellazione.
     * @param[in] cursorePrima Posizione del cursore prima della modifica.
     * @return Il nuovo testo con la posizione del cursore, oppure `null` se la
     *         modifica va rifiutata (es. una lettera).
     */
    static Riscrittura riscrivi(Maschera maschera, String prima, int inizio, int fine, String inserito,
            int cursorePrima) {
        if (inserito.isEmpty()) {
            return cancella(maschera, prima, inizio, fine, cursorePrima);
        }
        String aggiunto = maschera.pulisci(inserito);
        if (aggiunto.isEmpty()) {
            return null;
        }
        if (fine == prima.length()) {
            String composto = maschera.componi(prima.substring(0, inizio) + aggiunto);
            return new Riscrittura(composto, composto.length());
        }
        return inserisciInMezzo(maschera, prima, inizio, fine, aggiunto);
    }

    /**
     * @brief Ricompone una data a partire da quanto digitato: le barre si scrivono da sole.
     *
     * Dopo due cifre del giorno e due del mese la barra è aggiunta subito;
     * una barra digitata dopo un giorno o un mese di una cifra lo completa
     * con lo zero ("7/" diventa "07/"); le barre in più e le cifre oltre le
     * quattro dell'anno sono scartate.
     *
     * Esempi: "07122026" e "07/12/2026" diventano "07/12/2026"; "1" resta
     * "1"; "12" diventa "12/".
     *
     * @pre `testo != null`
     *
     * @param[in] testo Cifre e barre, come digitate dall'inizio del campo.
     * @return Il testo nella forma gg/mm/aaaa, eventualmente incompleto.
     */
    static String componiData(String testo) {
        StringBuilder data = new StringBuilder();
        int gruppo = 0;
        int cifre = 0;
        for (char c : testo.toCharArray()) {
            if (cifra(c)) {
                if (cifre == CIFRE_DATA[gruppo]) {
                    continue;
                }
                data.append(c);
                cifre++;
                if (cifre == CIFRE_DATA[gruppo] && gruppo < CIFRE_DATA.length - 1) {
                    data.append('/');
                    gruppo++;
                    cifre = 0;
                }
            } else if (c == '/' && cifre == 1 && gruppo < CIFRE_DATA.length - 1
                    && data.charAt(data.length() - 1) != '0') {
                data.insert(data.length() - 1, '0');
                data.append('/');
                gruppo++;
                cifre = 0;
            }
        }
        return data.toString();
    }

    /**
     * @brief Ricompone un orario a partire da quanto digitato: i due punti si scrivono da soli.
     *
     * L'ora è completa appena non può più continuare: dopo due cifre, oppure
     * dopo una sola cifra da 3 a 9 ("9" diventa "09:"); una seconda cifra
     * che non forma un'ora valida passa ai minuti ("25" diventa "02:5").
     * Una prima cifra dei minuti da 6 a 9 è preceduta dallo zero ("09:7"
     * diventa "09:07"). I due punti digitati dopo un'ora di una cifra la
     * completano con lo zero; quelli in più e le cifre oltre la quarta sono
     * scartati.
     *
     * Esempi: "930" e "0930" diventano "09:30"; "1" resta "1"; "13" diventa "13:".
     *
     * @pre `testo != null`
     *
     * @param[in] testo Cifre e due punti, come digitati dall'inizio del campo.
     * @return Il testo nella forma hh:mm, eventualmente incompleto.
     */
    static String componiOra(String testo) {
        StringBuilder ore = new StringBuilder();
        StringBuilder minuti = new StringBuilder();
        boolean suMinuti = false;
        for (char c : testo.toCharArray()) {
            if (c == ':') {
                if (!suMinuti && ore.length() == 1) {
                    ore.insert(0, '0');
                    suMinuti = true;
                }
                continue;
            }
            if (!cifra(c)) {
                continue;
            }
            if (!suMinuti) {
                if (ore.length() == 0) {
                    ore.append(c);
                    if (c > '2') {
                        ore.insert(0, '0');
                        suMinuti = true;
                    }
                    continue;
                }
                suMinuti = true;
                if (ore.charAt(0) != '2' || c <= '3') {
                    ore.append(c);
                    continue;
                }
                ore.insert(0, '0');
            }
            if (minuti.length() == 0 && c > '5') {
                minuti.append('0');
            }
            if (minuti.length() < 2) {
                minuti.append(c);
            }
        }
        return ore + (suMinuti ? ":" : "") + minuti;
    }

    /**
     * @brief Completa un orario scritto in fretta nella forma hh:mm.
     *
     * Accetta l'ora da sola ("9", "13"), ore e minuti senza separatore
     * ("930", "0930", "1330") o con un separatore qualsiasi tra ":", "."
     * e "," ("9:30", "9.30", "09:"); un solo minuto vale come decine ("9:3"
     * è 09:30). Le cifre senza separatore sono lette con le regole di
     * componiOra(String), le stesse della scrittura nel campo.
     *
     * @param[in] testo Testo del campo; può essere `null`.
     * @return L'orario nella forma hh:mm, oppure `null` se il testo è vuoto o
     *         non è un orario (es. "25:00", "9:3:0", "abc").
     */
    static String completaOra(String testo) {
        if (ConfrontoTesti.vuoto(testo)) {
            return null;
        }
        String ripulito = Maschera.ORA.pulisci(testo.trim());
        if (ripulito.length() != testo.trim().length()) {
            return null;
        }
        String composto = ripulito.indexOf(':') < 0 ? componiOra(ripulito) : ripulito;
        int dueP = composto.indexOf(':');
        String ore = dueP < 0 ? composto : composto.substring(0, dueP);
        String minuti = dueP < 0 ? "" : composto.substring(dueP + 1);
        if (ore.isEmpty() || ore.length() > 2 || minuti.length() > 2 || minuti.indexOf(':') >= 0) {
            return null;
        }
        if (ore.length() == 1) {
            ore = "0" + ore;
        }
        if (minuti.isEmpty()) {
            minuti = "00";
        } else if (minuti.length() == 1) {
            minuti = minuti + "0";
        }
        Optional<LocalTime> ora = Formati.leggiOra(ore + ":" + minuti);
        return ora.isPresent() ? Formati.ora(ora.get()) : null;
    }

    /**
     * @brief Sposta un orario di un passo, come fanno le frecce su e giù.
     *
     * Sull'ora il passo è di un'ora; sui minuti è di mezz'ora e porta alla
     * mezz'ora successiva o precedente (da 09:10 in su si va a 09:30, in giù
     * a 09:00). L'orario non passa la mezzanotte: oltre i limiti resta uguale.
     *
     * @pre `ora != null`
     *
     * @param[in] ora Orario di partenza.
     * @param[in] suMinuti `true` per spostare i minuti, `false` per spostare l'ora.
     * @param[in] avanti `true` per andare avanti (freccia su), `false` per tornare indietro.
     * @return Il nuovo orario.
     */
    static LocalTime spostaOra(LocalTime ora, boolean suMinuti, boolean avanti) {
        int minuti = ora.getHour() * MINUTI_ORA + ora.getMinute();
        int nuovi;
        if (!suMinuti) {
            nuovi = minuti + (avanti ? MINUTI_ORA : -MINUTI_ORA);
        } else if (avanti) {
            nuovi = (minuti / PASSO_MINUTI + 1) * PASSO_MINUTI;
        } else {
            nuovi = minuti % PASSO_MINUTI == 0 ? minuti - PASSO_MINUTI : minuti / PASSO_MINUTI * PASSO_MINUTI;
        }
        if (nuovi < 0 || nuovi >= 24 * MINUTI_ORA) {
            return ora;
        }
        return LocalTime.of(nuovi / MINUTI_ORA, nuovi % MINUTI_ORA);
    }

    /**
     * @brief Elenca gli orari proposti per l'inizio, ogni mezz'ora.
     *
     * @return Gli orari da PRIMA_PROPOSTA a ULTIMA_PROPOSTA, nella forma hh:mm.
     */
    static List<String> proposteInizio() {
        List<String> orari = new ArrayList<>();
        for (LocalTime t = PRIMA_PROPOSTA; !t.isAfter(ULTIMA_PROPOSTA); t = t.plusMinutes(PASSO_MINUTI)) {
            orari.add(Formati.ora(t));
        }
        return orari;
    }

    /**
     * @brief Elenca gli orari proposti per la fine, ogni mezz'ora dopo l'inizio.
     *
     * @param[in] inizio Ora di inizio; se è `null` l'elenco parte da PRIMA_PROPOSTA.
     * @return Gli orari successivi all'inizio fino a ULTIMA_FINE, nella forma hh:mm.
     */
    static List<String> proposteFine(LocalTime inizio) {
        LocalTime partenza = inizio != null ? inizio : PRIMA_PROPOSTA;
        int primoPasso = inizio != null ? MINUTI_ORA : PASSO_MINUTI;
        List<String> orari = new ArrayList<>();
        for (int minuti = primoPasso; minuti < 24 * MINUTI_ORA; minuti += PASSO_MINUTI) {
            LocalTime t = partenza.plusMinutes(minuti);
            if (!t.isAfter(partenza) || t.isAfter(ULTIMA_FINE)) {
                break;
            }
            orari.add(Formati.ora(t));
        }
        return orari;
    }

    /**
     * @brief Scrive una durata in breve (es. "30 min", "2 h", "1 h 30 min").
     *
     * @pre `durata != null` e non negativa.
     *
     * @param[in] durata Durata da scrivere.
     * @return Il testo della durata.
     */
    static String descriviDurata(Duration durata) {
        long ore = durata.toMinutes() / MINUTI_ORA;
        long minuti = durata.toMinutes() % MINUTI_ORA;
        if (ore == 0) {
            return minuti + " min";
        }
        return ore + " h" + (minuti > 0 ? " " + minuti + " min" : "");
    }

    /**
     * @brief Dice se una voce di un elenco corrisponde al testo cercato.
     *
     * Ogni parola cercata deve comparire nella descrizione della voce, in
     * qualunque ordine e senza distinguere maiuscole e minuscole: per un
     * docente descritto come "Rossi Mario" corrispondono "ros", "mario",
     * "mario rossi" e "ro ma".
     *
     * @pre `descrizione != null && cercato != null`
     *
     * @param[in] descrizione Testo che descrive la voce.
     * @param[in] cercato Testo scritto dall'Operatore.
     * @return `true` se ogni parola di `cercato` compare in `descrizione`;
     *         `true` anche se `cercato` è vuoto.
     */
    static boolean corrisponde(String descrizione, String cercato) {
        for (String parola : cercato.trim().split("\\s+")) {
            if (!parola.isEmpty() && !ConfrontoTesti.contiene(descrizione, parola)) {
                return false;
            }
        }
        return true;
    }

    /**
     * @brief Trova la voce indicata da un testo scritto dall'Operatore.
     *
     * È la voce la cui descrizione è uguale al testo (senza distinguere
     * maiuscole e minuscole) oppure, se nessuna è uguale, l'unica voce che
     * corrisponde al testo secondo corrisponde(String, String).
     *
     * @pre `voci != null && descrivi != null`
     *
     * @tparam T Tipo delle voci.
     * @param[in] voci Voci tra cui cercare.
     * @param[in] descrivi Funzione che scrive la descrizione di una voce.
     * @param[in] scritto Testo scritto; può essere `null`.
     * @return La voce trovata, oppure `null` se il testo è vuoto, se nessuna
     *         voce corrisponde o se ne corrisponde più di una.
     */
    static <T> T voceScritta(List<T> voci, Function<T, String> descrivi, String scritto) {
        if (ConfrontoTesti.vuoto(scritto)) {
            return null;
        }
        T unica = null;
        int trovate = 0;
        for (T voce : voci) {
            String descrizione = descrivi.apply(voce);
            if (ConfrontoTesti.uguali(descrizione, scritto)) {
                return voce;
            }
            if (corrisponde(descrizione, scritto)) {
                unica = voce;
                trovate++;
            }
        }
        return trovate == 1 ? unica : null;
    }

    // ================================================== selettori di data

    /**
     * @brief Fa scrivere da sole le barre della data nel campo di un selettore di data.
     *
     * Il campo accetta solo cifre e separatori ("/", "." e "-", scritti
     * come "/"), secondo riscrivi(Maschera, String, int, int, String, int).
     *
     * @pre `selettore != null`
     *
     * @param[in,out] selettore Selettore di data.
     * @see Dialoghi#impostaData(DatePicker)
     */
    static void guidaData(DatePicker selettore) {
        selettore.getEditor().setTextFormatter(new TextFormatter<String>(filtro(Maschera.DATA)));
    }

    // ================================================== orari

    /**
     * @brief Rende veloce la scrittura di una fascia oraria con due elenchi di orari modificabili.
     *
     * In entrambi i campi i due punti si scrivono da soli; alla conferma (Invio,
     * uscita dal campo o apertura dell'elenco) l'orario è completato da
     * completaOra(String); le frecce su e giù, a elenco chiuso, cambiano
     * l'ora o i minuti secondo la posizione del cursore (spostaOra()).
     * L'elenco dell'inizio propone gli orari ogni mezz'ora; quello della
     * fine solo gli orari successivi all'inizio, con la durata.
     *
     * Quando l'ora di inizio diventa un orario valido, l'ora di fine è
     * proposta da sola se è vuota, se era stata proposta e l'Operatore non
     * l'ha cambiata, oppure se non è più successiva all'inizio: in quel caso
     * conserva la durata che aveva, altrimenti vale DURATA_PROPOSTA.
     *
     * @pre `inizio != null && fine != null`; i due elenchi sono vuoti.
     *
     * @param[in,out] inizio Elenco dell'ora di inizio.
     * @param[in,out] fine Elenco dell'ora di fine.
     * @see #testoOra(ComboBox)
     * @see #scriviOra(ComboBox, String)
     */
    static void guidaOrari(final ComboBox<String> inizio, final ComboBox<String> fine) {
        guidaOra(inizio, () -> PRIMA_PROPOSTA);
        guidaOra(fine, () -> {
            LocalTime partenza = leggiOra(inizio);
            return (partenza != null ? partenza : PRIMA_PROPOSTA).plus(DURATA_PROPOSTA);
        });
        inizio.getItems().setAll(proposteInizio());
        fine.getItems().setAll(proposteFine(null));
        fine.setCellFactory(l -> new CellaFine(inizio));

        final LocalTime[] ultimoInizio = {null};
        final boolean[] fineProposta = {false};
        final boolean[] scrivendoFine = {false};
        fine.getEditor().textProperty().addListener((o, prima, ora) -> {
            if (!scrivendoFine[0]) {
                fineProposta[0] = false;
            }
        });
        inizio.getEditor().textProperty().addListener((o, prima, testo) -> {
            if (ConfrontoTesti.vuoto(testo)) {
                ultimoInizio[0] = null;
                return;
            }
            Optional<LocalTime> letto = Formati.leggiOra(testo);
            if (!letto.isPresent() || letto.get().equals(ultimoInizio[0])) {
                return;
            }
            LocalTime precedente = ultimoInizio[0];
            LocalTime nuovo = letto.get();
            ultimoInizio[0] = nuovo;
            scrivendoFine[0] = true;
            try {
                String scritto = fine.getEditor().getText();
                fine.getItems().setAll(proposteFine(nuovo));
                if (!Objects.equals(scritto, fine.getEditor().getText())) {
                    fine.getEditor().setText(scritto);
                }
                LocalTime proposta = propostaFine(precedente, nuovo, leggiOra(fine),
                        fineProposta[0] || ConfrontoTesti.vuoto(scritto));
                if (proposta != null) {
                    scriviOra(fine, Formati.ora(proposta));
                    fineProposta[0] = true;
                }
            } finally {
                scrivendoFine[0] = false;
            }
        });
    }

    /**
     * @brief Calcola l'ora di fine da proporre quando cambia l'ora di inizio.
     *
     * @param[in] inizioPrecedente Ora di inizio valida precedente, oppure `null`.
     * @param[in] inizio Nuova ora di inizio.
     * @param[in] fine Ora di fine scritta, oppure `null` se manca o non è valida.
     * @param[in] sostituibile `true` se l'ora di fine è vuota o era stata proposta.
     * @return L'ora di fine da scrivere, oppure `null` per lasciarla com'è
     *         (anche quando la proposta passerebbe la mezzanotte).
     */
    static LocalTime propostaFine(LocalTime inizioPrecedente, LocalTime inizio, LocalTime fine,
            boolean sostituibile) {
        Duration durata;
        if (sostituibile) {
            durata = DURATA_PROPOSTA;
        } else if (fine != null && !fine.isAfter(inizio)) {
            boolean durataNota = inizioPrecedente != null && fine.isAfter(inizioPrecedente);
            durata = durataNota ? Duration.between(inizioPrecedente, fine) : DURATA_PROPOSTA;
        } else {
            return null;
        }
        LocalTime proposta = inizio.plus(durata);
        if (!proposta.isAfter(inizio)) {
            return null;
        }
        if (proposta.isAfter(ULTIMA_FINE) && !inizio.isAfter(ULTIMA_PROPOSTA)) {
            return ULTIMA_FINE;
        }
        return proposta;
    }

    /**
     * @brief Restituisce il testo di un campo orario, completandolo prima se si può.
     *
     * Se il testo è un orario scritto in fretta (es. "9" o "930") lo
     * sostituisce nel campo con la forma hh:mm, così l'Operatore vede
     * l'orario letto.
     *
     * @pre `campo != null`
     *
     * @param[in,out] campo Elenco modificabile dell'orario.
     * @return Il testo del campo, completato se era un orario.
     */
    static String testoOra(ComboBox<String> campo) {
        String testo = campo.getEditor().getText();
        String completo = completaOra(testo);
        if (completo != null && !completo.equals(testo)) {
            scriviOra(campo, completo);
            return completo;
        }
        return testo;
    }

    /**
     * @brief Scrive un orario in un elenco modificabile, nel valore e nel campo di testo.
     *
     * @pre `campo != null`
     *
     * @param[in,out] campo Elenco dell'orario.
     * @param[in] testo Orario nella forma hh:mm, oppure `null` per svuotare il campo.
     */
    static void scriviOra(ComboBox<String> campo, String testo) {
        campo.setValue(testo);
        campo.getEditor().setText(testo == null ? "" : testo);
    }

    /**
     * @brief Prepara un elenco modificabile di orari: maschera, completamento, frecce e posizione nell'elenco.
     *
     * @param[in,out] campo Elenco dell'orario.
     * @param[in] partenza Orario da cui partono le frecce quando il campo è vuoto.
     */
    private static void guidaOra(final ComboBox<String> campo, final Supplier<LocalTime> partenza) {
        final TextField editor = campo.getEditor();
        campo.setEditable(true);
        editor.setTextFormatter(new TextFormatter<String>(filtro(Maschera.ORA)));
        campo.setConverter(new StringConverter<String>() {
            @Override
            public String toString(String ora) {
                return ora == null ? "" : ora;
            }

            @Override
            public String fromString(String testo) {
                if (ConfrontoTesti.vuoto(testo)) {
                    return null;
                }
                String completo = completaOra(testo);
                return completo != null ? completo : testo;
            }
        });
        gestisciTasti(campo, e -> {
            boolean freccia = e.getCode() == KeyCode.UP || e.getCode() == KeyCode.DOWN;
            if (freccia && !campo.isShowing() && !e.isAltDown() && !e.isShortcutDown() && !e.isShiftDown()) {
                passo(campo, partenza, e.getCode() == KeyCode.UP);
                return true;
            }
            return false;
        });
        campo.addEventHandler(ComboBoxBase.ON_SHOWING, e -> {
            String completo = completaOra(editor.getText());
            if (completo != null) {
                scriviOra(campo, completo);
            }
        });
        campo.addEventHandler(ComboBoxBase.ON_SHOWN, e -> mostraVicino(campo, partenza));
        campo.focusedProperty().addListener((o, prima, ora) -> {
            if (ora) {
                Platform.runLater(editor::selectAll);
            }
        });
    }

    /**
     * @brief Sposta di un passo l'orario di un campo (frecce su e giù) e seleziona la parte cambiata.
     *
     * Con il cursore sull'ora cambia l'ora, con il cursore sui minuti cambia
     * i minuti. Un campo vuoto riceve l'orario di partenza; un testo che non
     * è un orario resta com'è.
     *
     * @param[in,out] campo Elenco dell'orario.
     * @param[in] partenza Orario per un campo vuoto.
     * @param[in] avanti `true` per la freccia su.
     */
    private static void passo(ComboBox<String> campo, Supplier<LocalTime> partenza, boolean avanti) {
        TextField editor = campo.getEditor();
        String testo = editor.getText();
        String completo = completaOra(testo);
        boolean suMinuti = false;
        LocalTime nuova;
        if (completo != null) {
            int dueP = testo.indexOf(':');
            suMinuti = dueP >= 0 && editor.getCaretPosition() > dueP;
            nuova = spostaOra(Formati.leggiOra(completo).get(), suMinuti, avanti);
        } else if (ConfrontoTesti.vuoto(testo)) {
            nuova = partenza.get();
        } else {
            return;
        }
        editor.setText(Formati.ora(nuova));
        if (suMinuti) {
            editor.selectRange(DUE_PUNTI + 1, editor.getLength());
        } else {
            editor.selectRange(0, DUE_PUNTI);
        }
    }

    /**
     * @brief Porta in vista nell'elenco aperto l'orario più vicino a quello scritto.
     *
     * Se il testo è una delle voci l'elenco la mostra già selezionata; se non
     * lo è (es. 09:15) l'elenco scorre fino alla prima voce successiva.
     *
     * @param[in] campo Elenco dell'orario, con l'elenco aperto.
     * @param[in] partenza Orario da mostrare quando il campo è vuoto.
     */
    private static void mostraVicino(ComboBox<String> campo, Supplier<LocalTime> partenza) {
        ListView<?> lista = listaDi(campo);
        if (lista == null || campo.getSelectionModel().getSelectedIndex() >= 0) {
            return;
        }
        LocalTime cercata = leggiOra(campo);
        if (cercata == null) {
            cercata = partenza.get();
        }
        List<String> voci = campo.getItems();
        for (int i = 0; i < voci.size(); i++) {
            Optional<LocalTime> voce = Formati.leggiOra(voci.get(i));
            if (voce.isPresent() && !voce.get().isBefore(cercata)) {
                lista.scrollTo(i);
                return;
            }
        }
    }

    /**
     * @brief Legge l'orario scritto in un campo, completandolo se è scritto in fretta.
     *
     * @param[in] campo Elenco dell'orario.
     * @return L'orario, oppure `null` se il campo è vuoto o non contiene un orario.
     */
    private static LocalTime leggiOra(ComboBox<String> campo) {
        String completo = completaOra(campo.getEditor().getText());
        return completo == null ? null : Formati.leggiOra(completo).orElse(null);
    }

    /**
     * @brief Cella dell'elenco delle ore di fine: l'orario e, in grigio, la durata dall'inizio.
     */
    private static final class CellaFine extends ListCell<String> {

        /** @brief Elenco dell'ora di inizio, da cui si calcola la durata. */
        private final ComboBox<String> inizio;
        /** @brief Etichetta della durata. */
        private final Label durata = new Label();

        /**
         * @brief Crea una cella dell'elenco delle ore di fine.
         *
         * @param[in] inizio Elenco dell'ora di inizio.
         */
        CellaFine(ComboBox<String> inizio) {
            this.inizio = inizio;
            durata.getStyleClass().add(CLASSE_DURATA);
            setContentDisplay(ContentDisplay.RIGHT);
        }

        @Override
        protected void updateItem(String ora, boolean vuota) {
            super.updateItem(ora, vuota);
            setText(vuota ? null : ora);
            setGraphic(null);
            if (vuota || ora == null) {
                return;
            }
            LocalTime partenza = leggiOra(inizio);
            Optional<LocalTime> arrivo = Formati.leggiOra(ora);
            if (partenza != null && arrivo.isPresent() && arrivo.get().isAfter(partenza)) {
                durata.setText(descriviDurata(Duration.between(partenza, arrivo.get())));
                setGraphic(durata);
            }
        }
    }

    // ================================================== elenchi con ricerca

    /**
     * @brief Rende un elenco di scelta modificabile, con la ricerca della voce mentre si scrive.
     *
     * Scrivendo nel campo l'elenco si apre con le sole voci che corrispondono
     * al testo secondo corrisponde(String, String) (parti del nome o del
     * cognome, in qualunque ordine, senza distinguere maiuscole e minuscole);
     * se nessuna corrisponde l'elenco mostra `nessuna`. Le voci si scelgono
     * con il mouse oppure con le frecce e Invio; Invio senza aver scelto
     * prende la prima voce dell'elenco. Uscendo dal campo vale la voce
     * scritta per intero oppure, se è una sola, l'unica che corrisponde;
     * altrimenti il campo resta senza scelta. Aprendo l'elenco con la
     * freccia, senza una ricerca in corso, compaiono tutte le voci.
     *
     * Le voci vanno lette e modificate in `voci`, non in ComboBox#getItems():
     * l'elenco mostra una vista filtrata di `voci`.
     *
     * @pre Nessun parametro è `null`.
     *
     * @tparam T Tipo delle voci.
     * @param[in,out] elenco Elenco di scelta.
     * @param[in] voci Tutte le voci selezionabili.
     * @param[in] descrivi Funzione che scrive la descrizione di una voce (es. "Rossi Mario").
     * @param[in] nessuna Testo mostrato quando nessuna voce corrisponde.
     * @see #azzeraRicerca(ComboBox)
     */
    static <T> void cercaScrivendo(final ComboBox<T> elenco, final ObservableList<T> voci,
            final Function<T, String> descrivi, String nessuna) {
        final FilteredList<T> filtrate = new FilteredList<>(voci);
        final boolean[] interno = {false};
        final TextField editor = elenco.getEditor();
        elenco.setEditable(true);
        elenco.setItems(filtrate);
        Label segnaposto = new Label(nessuna);
        segnaposto.getStyleClass().add(CLASSE_NESSUNA);
        elenco.setPlaceholder(segnaposto);
        elenco.setConverter(new StringConverter<T>() {
            @Override
            public String toString(T voce) {
                return voce == null ? "" : descrivi.apply(voce);
            }

            @Override
            public T fromString(String testo) {
                return voceScritta(voci, descrivi, testo);
            }
        });
        editor.textProperty().addListener((o, prima, scritto) -> {
            if (!interno[0] && attivo(elenco) && !descrive(elenco.getValue(), descrivi, scritto)) {
                Platform.runLater(() -> filtra(elenco, filtrate, descrivi, interno));
            }
        });
        elenco.addEventHandler(ComboBoxBase.ON_SHOWING, e -> {
            String scritto = editor.getText();
            if (ConfrontoTesti.vuoto(scritto) || descrive(elenco.getValue(), descrivi, scritto)) {
                mostraTutte(elenco, interno);
            }
        });
        gestisciTasti(elenco, e -> {
            if (e.isAltDown() || e.isShortcutDown()) {
                return false;
            }
            if ((e.getCode() == KeyCode.DOWN || e.getCode() == KeyCode.UP) && !elenco.isShowing()) {
                elenco.show();
                return true;
            }
            return e.getCode() == KeyCode.ENTER && confermaScelta(elenco, filtrate, descrivi, interno);
        });
    }

    /**
     * @brief Toglie la ricerca da un elenco preparato con cercaScrivendo(): tornano visibili tutte le voci.
     *
     * Va chiamato quando il modulo viene riaperto o svuotato.
     *
     * @pre `elenco != null`
     *
     * @tparam T Tipo delle voci.
     * @param[in,out] elenco Elenco di scelta.
     */
    static <T> void azzeraRicerca(ComboBox<T> elenco) {
        if (elenco.getItems() instanceof FilteredList) {
            ((FilteredList<T>) elenco.getItems()).setPredicate(null);
        }
    }

    /**
     * @brief Restringe l'elenco alle voci che corrispondono al testo scritto e lo apre.
     *
     * La scelta precedente è tolta, perché il testo non la descrive più;
     * il testo e la posizione del cursore restano quelli dell'Operatore.
     *
     * @tparam T Tipo delle voci.
     * @param[in,out] elenco Elenco di scelta.
     * @param[in,out] filtrate Vista filtrata delle voci.
     * @param[in] descrivi Funzione che scrive la descrizione di una voce.
     * @param[in,out] interno Segnala le modifiche al testo fatte qui, che non avviano una ricerca.
     */
    private static <T> void filtra(ComboBox<T> elenco, FilteredList<T> filtrate, Function<T, String> descrivi,
            boolean[] interno) {
        TextField editor = elenco.getEditor();
        final String cercato = editor.getText();
        if (!attivo(elenco) || descrive(elenco.getValue(), descrivi, cercato)) {
            return;
        }
        int cursore = editor.getCaretPosition();
        interno[0] = true;
        try {
            if (elenco.getValue() != null || elenco.getSelectionModel().getSelectedIndex() >= 0) {
                elenco.getSelectionModel().clearSelection();
                elenco.setValue(null);
            }
            filtrate.setPredicate(v -> corrisponde(descrivi.apply(v), cercato));
            if (!cercato.equals(editor.getText())) {
                editor.setText(cercato);
            }
            editor.positionCaret(cursore);
        } finally {
            interno[0] = false;
        }
        if (elenco.isShowing()) {
            elenco.hide();
        }
        elenco.show();
        ListView<?> lista = listaDi(elenco);
        if (lista != null) {
            lista.getFocusModel().focus(-1);
        }
    }

    /**
     * @brief Mostra di nuovo tutte le voci, senza cambiare la scelta né il testo scritto.
     *
     * @tparam T Tipo delle voci.
     * @param[in,out] elenco Elenco di scelta.
     * @param[in,out] interno Segnala le modifiche al testo fatte qui.
     */
    private static <T> void mostraTutte(ComboBox<T> elenco, boolean[] interno) {
        T scelta = elenco.getValue();
        String scritto = elenco.getEditor().getText();
        interno[0] = true;
        try {
            azzeraRicerca(elenco);
            if (!Objects.equals(scelta, elenco.getValue())) {
                elenco.setValue(scelta);
            }
            if (!Objects.equals(scritto, elenco.getEditor().getText())) {
                elenco.getEditor().setText(scritto);
            }
        } finally {
            interno[0] = false;
        }
    }

    /**
     * @brief Gestisce Invio in un elenco con ricerca: sceglie la voce invece di confermare il modulo.
     *
     * Se la voce è già scelta e l'elenco è chiuso, oppure il campo è vuoto e
     * l'elenco è chiuso, Invio prosegue e conferma il modulo come negli altri
     * campi. Altrimenti sceglie la voce evidenziata o, se l'Operatore ha solo
     * scritto, la prima voce dell'elenco, e chiude l'elenco.
     *
     * @tparam T Tipo delle voci.
     * @param[in,out] elenco Elenco di scelta.
     * @param[in] filtrate Voci mostrate.
     * @param[in] descrivi Funzione che scrive la descrizione di una voce.
     * @param[in,out] interno Segnala le modifiche al testo fatte qui.
     * @return `true` se Invio è servito a scegliere e non deve confermare il modulo.
     */
    private static <T> boolean confermaScelta(ComboBox<T> elenco, List<T> filtrate,
            Function<T, String> descrivi, boolean[] interno) {
        TextField editor = elenco.getEditor();
        String scritto = editor.getText();
        T scelta = elenco.getValue();
        boolean scelto = descrive(scelta, descrivi, scritto);
        if (!elenco.isShowing() && (scelto || ConfrontoTesti.vuoto(scritto))) {
            return false;
        }
        T voce = scelto ? scelta : null;
        if (voce == null && !ConfrontoTesti.vuoto(scritto) && !filtrate.isEmpty()) {
            voce = filtrate.get(0);
        }
        if (voce != null) {
            interno[0] = true;
            try {
                elenco.setValue(voce);
                editor.setText(descrivi.apply(voce));
                editor.positionCaret(editor.getLength());
            } finally {
                interno[0] = false;
            }
        }
        elenco.hide();
        return true;
    }

    /**
     * @brief Fa gestire i tasti premuti in un elenco modificabile una volta sola.
     *
     * Un elenco modificabile inoltra al proprio campo di testo una copia di
     * quasi ogni tasto premuto, che ripassa dai filtri dell'elenco: senza
     * questa cautela una freccia sposterebbe l'orario due volte. Se
     * `gestisci` restituisce `true` il tasto è consumato, e con esso la sua
     * copia, così l'elenco non lo usa anche per cambiare la voce scelta.
     *
     * @param[in,out] elenco Elenco modificabile.
     * @param[in] gestisci Azione per un tasto premuto; restituisce `true` se lo ha usato.
     */
    private static void gestisciTasti(final ComboBox<?> elenco, final Predicate<KeyEvent> gestisci) {
        final boolean[] copiaInArrivo = {false};
        elenco.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            boolean copia = e.getTarget() != elenco && copiaInArrivo[0];
            copiaInArrivo[0] = false;
            if (copia) {
                e.consume();
            } else if (gestisci.test(e)) {
                e.consume();
                copiaInArrivo[0] = e.getTarget() == elenco && inoltrato(e.getCode());
            }
        });
    }

    /**
     * @brief Dice se un elenco modificabile inoltra il tasto al proprio campo di testo.
     *
     * @param[in] tasto Tasto premuto.
     * @return `false` per Invio, Esc e F10, che l'elenco gestisce da sé.
     */
    private static boolean inoltrato(KeyCode tasto) {
        return tasto != KeyCode.ENTER && tasto != KeyCode.ESCAPE && tasto != KeyCode.F10;
    }

    // ======================================================= parti private

    /**
     * @brief Dice se l'Operatore sta scrivendo in un elenco modificabile (l'elenco o il suo campo ha il fuoco).
     *
     * @param[in] elenco Elenco modificabile.
     * @return `true` se il testo cambia per mano dell'Operatore e non del programma.
     */
    private static boolean attivo(ComboBox<?> elenco) {
        return elenco.isFocused() || elenco.getEditor().isFocused();
    }

    /**
     * @brief Restituisce l'elenco a comparsa di un elenco di scelta.
     *
     * @param[in] elenco Elenco di scelta.
     * @return L'elenco a comparsa, oppure `null` se l'elenco non è ancora stato mostrato.
     */
    private static ListView<?> listaDi(ComboBox<?> elenco) {
        if (!(elenco.getSkin() instanceof ComboBoxListViewSkin)) {
            return null;
        }
        Node contenuto = ((ComboBoxListViewSkin<?>) elenco.getSkin()).getPopupContent();
        return contenuto instanceof ListView ? (ListView<?>) contenuto : null;
    }

    /**
     * @brief Dice se un testo è la descrizione della voce scelta.
     *
     * @param[in] scelta Voce scelta; può essere `null`.
     * @param[in] descrivi Funzione che scrive la descrizione di una voce.
     * @param[in] testo Testo da confrontare.
     * @return `true` se `scelta` non è `null` e la sua descrizione è `testo`.
     */
    private static <T> boolean descrive(T scelta, Function<T, String> descrivi, String testo) {
        return scelta != null && descrivi.apply(scelta).equals(testo);
    }

    /**
     * @brief Crea il filtro di un campo di testo che applica una maschera.
     *
     * @param[in] maschera Regole del campo.
     * @return Il filtro, da passare a un TextFormatter.
     */
    private static UnaryOperator<TextFormatter.Change> filtro(final Maschera maschera) {
        return modifica -> {
            if (!modifica.isContentChange()) {
                return modifica;
            }
            String prima = modifica.getControlText();
            int cursorePrima = modifica.getControl() instanceof TextInputControl
                    ? ((TextInputControl) modifica.getControl()).getCaretPosition() : modifica.getRangeEnd();
            Riscrittura esito = riscrivi(maschera, prima, modifica.getRangeStart(), modifica.getRangeEnd(),
                    modifica.getText(), cursorePrima);
            if (esito == null) {
                return null;
            }
            if (!esito.testo.equals(modifica.getControlNewText())) {
                modifica.setRange(0, prima.length());
                modifica.setText(esito.testo);
            }
            modifica.selectRange(esito.cursore, esito.cursore);
            return modifica;
        };
    }

    /**
     * @brief Toglie un tratto di testo da un campo con maschera.
     *
     * Backspace su un separatore in mezzo al testo cancella la cifra che lo
     * precede, Canc quella che lo segue; le altre cancellazioni restano come
     * sono.
     *
     * @param[in] maschera Regole del campo.
     * @param[in] prima Testo prima della cancellazione.
     * @param[in] inizio Inizio del tratto cancellato.
     * @param[in] fine Fine (esclusa) del tratto cancellato.
     * @param[in] cursorePrima Posizione del cursore prima della cancellazione.
     * @return Il testo dopo la cancellazione e la posizione del cursore.
     */
    private static Riscrittura cancella(Maschera maschera, String prima, int inizio, int fine, int cursorePrima) {
        boolean separatoreInMezzo = fine - inizio == 1 && fine < prima.length()
                && prima.charAt(inizio) == maschera.separatore;
        if (separatoreInMezzo && cursorePrima == fine && inizio > 0 && cifra(prima.charAt(inizio - 1))) {
            return new Riscrittura(prima.substring(0, inizio - 1) + prima.substring(inizio), inizio - 1);
        }
        if (separatoreInMezzo && cursorePrima == inizio && cifra(prima.charAt(fine))) {
            return new Riscrittura(prima.substring(0, fine) + prima.substring(fine + 1), fine);
        }
        return new Riscrittura(prima.substring(0, inizio) + prima.substring(fine), inizio);
    }

    /**
     * @brief Inserisce cifre o separatori in mezzo al testo di un campo con maschera.
     *
     * Un separatore digitato davanti a un separatore lo scavalca; uno
     * digitato all'inizio o dopo un altro separatore è ignorato. A campo
     * pieno una cifra sostituisce la cifra che segue il cursore, scavalcando
     * un separatore.
     *
     * @param[in] maschera Regole del campo.
     * @param[in] prima Testo prima dell'inserimento.
     * @param[in] inizio Inizio del tratto sostituito.
     * @param[in] fine Fine (esclusa) del tratto sostituito; `fine < prima.length()`.
     * @param[in] aggiunto Cifre e separatori da inserire, non vuoto.
     * @return Il nuovo testo e il cursore, oppure `null` se l'inserimento non ci sta.
     */
    private static Riscrittura inserisciInMezzo(Maschera maschera, String prima, int inizio, int fine,
            String aggiunto) {
        char separatore = maschera.separatore;
        String sinistra = prima.substring(0, inizio);
        String destra = prima.substring(fine);
        boolean soloSeparatore = aggiunto.length() == 1 && aggiunto.charAt(0) == separatore;
        if (soloSeparatore && inizio == fine && destra.charAt(0) == separatore) {
            return new Riscrittura(prima, inizio + 1);
        }
        if (soloSeparatore && (sinistra.isEmpty() || sinistra.charAt(sinistra.length() - 1) == separatore)) {
            return new Riscrittura(prima, inizio);
        }
        String nuovo = sinistra + aggiunto + destra;
        if (nuovo.length() <= maschera.lunghezzaMassima) {
            return new Riscrittura(nuovo, inizio + aggiunto.length());
        }
        if (inizio != fine || aggiunto.length() != 1 || !cifra(aggiunto.charAt(0))) {
            return null;
        }
        int posto = prima.charAt(inizio) == separatore ? inizio + 1 : inizio;
        if (posto >= prima.length() || !cifra(prima.charAt(posto))) {
            return null;
        }
        String sovrascritto = prima.substring(0, posto) + aggiunto + prima.substring(posto + 1);
        int cursore = posto + 1;
        if (cursore < sovrascritto.length() && sovrascritto.charAt(cursore) == separatore) {
            cursore++;
        }
        return new Riscrittura(sovrascritto, cursore);
    }

    /**
     * @brief Dice se un carattere è una cifra da 0 a 9.
     *
     * @param[in] c Carattere.
     * @return `true` per le cifre da 0 a 9.
     */
    private static boolean cifra(char c) {
        return c >= '0' && c <= '9';
    }
}
