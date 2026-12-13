/**
 * @file CampiAula.java
 * @brief Definisce la classe di utilità CampiAula.
 * @author Martina Magliulo
 * @date 13 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.dominio.Edificio;
import it.unisa.diem.isitfree.gui.InserimentoRapido.Riscrittura;
import java.util.function.UnaryOperator;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

/**
 * @brief Aiuti alla compilazione del modulo dell'aula: codice, nome, edificio e piano.
 *
 * Raccoglie i comportamenti dei campi del modulo dell'aula che guidano
 * l'Operatore mentre scrive:
 * - il codice ha sempre la forma lettera maiuscola, cifra, trattino e tre
 *   cifre (es. E1-103): la lettera diventa maiuscola da sola, il trattino si
 *   scrive da solo dopo le prime due posizioni e non si può togliere, un
 *   carattere fuori posto è rifiutato (IU2.7, FI1.20);
 * - il nome prende da solo l'iniziale maiuscola (IU2.8);
 * - le voci degli elenchi di edifici e piani sono scritte in modo leggibile
 *   (IU2.5, IU2.6).
 *
 * Le regole che riscrivono il testo sono metodi statici senza stato, che non
 * usano JavaFX e sono controllati dai test di unità; guidaCodice() e
 * guidaNome() le collegano ai campi e vanno chiamati dal thread
 * dell'interfaccia grafica.
 *
 * La classe non può essere istanziata.
 *
 * @see ModuloAulaController
 * @see InserimentoRapido
 * @see it.unisa.diem.isitfree.dominio.Aula#codiceNelFormato(String)
 */
final class CampiAula {

    /** @brief Trattino tra le prime due posizioni del codice e le tre cifre finali. */
    static final char TRATTINO = '-';

    /** @brief Caratteri del codice prima del trattino (lettera e cifra). */
    private static final int PRIMA_DEL_TRATTINO = 2;

    /** @brief Caratteri significativi di un codice completo, trattino escluso. */
    private static final int CARATTERI_CODICE = 5;

    /**
     * @brief Costruttore privato: la classe non deve essere istanziata.
     */
    private CampiAula() {
        throw new UnsupportedOperationException("Classe di utilità: non istanziabile");
    }

    // ================================================== regole sul codice

    /**
     * @brief Calcola il testo del campo del codice dopo una modifica dell'Operatore.
     *
     * Le regole sono:
     * - una lettera minuscola diventa maiuscola; trattini, spazi e altri
     *   segni digitati o incollati sono ignorati, perché il trattino si
     *   scrive da solo (un trattino digitato davanti al trattino lo
     *   scavalca);
     * - un inserimento che metterebbe un carattere fuori posto (una cifra al
     *   posto della lettera, una lettera al posto di una cifra) o che non ci
     *   sta nel codice è rifiutato; incollando in fondo al campo i caratteri
     *   in più sono scartati;
     * - Backspace sul trattino cancella anche il carattere che lo precede,
     *   Canc anche quello che lo segue, così il trattino non si toglie mai
     *   da solo;
     * - una cancellazione che lascia un carattere fuori posto (es. la lettera
     *   iniziale tolta) resta com'è, perché l'Operatore possa correggere: il
     *   gestore segnalerà il codice se lo si conferma così.
     *
     * Esempi: "e1103" e "E1-103" incollati diventano "E1-103"; "E1" diventa
     * "E1-"; "1" su un campo vuoto è rifiutato.
     *
     * @pre `prima != null && inserito != null`;
     *      `0 <= inizio <= fine <= prima.length()`.
     *
     * @param[in] prima Testo del campo prima della modifica.
     * @param[in] inizio Inizio del tratto sostituito.
     * @param[in] fine Fine (esclusa) del tratto sostituito.
     * @param[in] inserito Testo inserito al posto del tratto; vuoto per una cancellazione.
     * @param[in] cursorePrima Posizione del cursore prima della modifica.
     * @return Il nuovo testo con la posizione del cursore, oppure `null` se la
     *         modifica va rifiutata.
     */
    static Riscrittura riscriviCodice(String prima, int inizio, int fine, String inserito, int cursorePrima) {
        if (inserito.isEmpty()) {
            return cancellaNelCodice(prima, inizio, fine, cursorePrima);
        }
        String aggiunto = caratteriCodice(inserito);
        if (aggiunto.isEmpty()) {
            boolean davantiAlTrattino = inizio == fine && inizio < prima.length()
                    && prima.charAt(inizio) == TRATTINO && inserito.indexOf(TRATTINO) >= 0;
            return new Riscrittura(prima, davantiAlTrattino ? inizio + 1 : inizio);
        }
        String sinistra = caratteriCodice(prima.substring(0, inizio));
        String destra = caratteriCodice(prima.substring(fine));
        String caratteri = sinistra + aggiunto + destra;
        if (caratteri.length() > CARATTERI_CODICE) {
            if (!destra.isEmpty()) {
                return null;
            }
            caratteri = caratteri.substring(0, CARATTERI_CODICE);
        }
        if (!caratteriAlPosto(caratteri)) {
            return null;
        }
        int primaDelCursore = Math.min(sinistra.length() + aggiunto.length(), caratteri.length());
        String composto = componiCodice(caratteri);
        return new Riscrittura(composto, posizioneNelCodice(primaDelCursore, composto));
    }

    /**
     * @brief Scrive nella forma del codice una sequenza di caratteri significativi.
     *
     * Dopo le prime due posizioni aggiunge il trattino, anche quando le
     * cifre finali non sono ancora state scritte (es. "E1" diventa "E1-").
     *
     * @pre `caratteri != null`; `caratteri` non contiene il trattino.
     *
     * @param[in] caratteri Lettere e cifre del codice, nell'ordine.
     * @return Il codice con il trattino al suo posto.
     */
    static String componiCodice(String caratteri) {
        if (caratteri.length() < PRIMA_DEL_TRATTINO) {
            return caratteri;
        }
        return caratteri.substring(0, PRIMA_DEL_TRATTINO) + TRATTINO + caratteri.substring(PRIMA_DEL_TRATTINO);
    }

    /**
     * @brief Tiene di un testo solo lettere e cifre, con le lettere in maiuscolo.
     *
     * Sono considerate solo le lettere dell'alfabeto latino senza accenti e
     * le cifre da 0 a 9; gli altri caratteri, trattino compreso, sono
     * scartati.
     *
     * @pre `testo != null`
     *
     * @param[in] testo Testo digitato, incollato o già presente nel campo.
     * @return Le lettere (maiuscole) e le cifre del testo, nell'ordine.
     */
    static String caratteriCodice(String testo) {
        StringBuilder caratteri = new StringBuilder();
        for (char c : testo.toCharArray()) {
            if (lettera(c)) {
                caratteri.append(Character.toUpperCase(c));
            } else if (cifra(c)) {
                caratteri.append(c);
            }
        }
        return caratteri.toString();
    }

    /**
     * @brief Dice se ogni carattere significativo del codice è al suo posto.
     *
     * Il primo deve essere una lettera maiuscola, gli altri cifre, e non
     * possono essere più di cinque. Una sequenza incompleta ma corretta
     * fin dove arriva (es. "E1") è al suo posto.
     *
     * @pre `caratteri != null`
     *
     * @param[in] caratteri Caratteri significativi del codice, senza trattino.
     * @return `true` se la sequenza può essere l'inizio di un codice valido.
     */
    static boolean caratteriAlPosto(String caratteri) {
        if (caratteri.length() > CARATTERI_CODICE) {
            return false;
        }
        for (int i = 0; i < caratteri.length(); i++) {
            char c = caratteri.charAt(i);
            boolean giusto = i == 0 ? c >= 'A' && c <= 'Z' : cifra(c);
            if (!giusto) {
                return false;
            }
        }
        return true;
    }

    // ==================================================== regole sul nome

    /**
     * @brief Scrive un nome con l'iniziale maiuscola (IU2.8).
     *
     * Rende maiuscolo il primo carattere che non è uno spazio, se è una
     * lettera minuscola; il resto del testo non cambia (es. "aula magna"
     * diventa "Aula magna", "3B" resta "3B").
     *
     * @param[in] testo Testo del campo; può essere `null` o vuoto.
     * @return Il testo con l'iniziale maiuscola, oppure `testo` se non c'è
     *         nulla da cambiare.
     */
    static String conIniziale(String testo) {
        if (testo == null) {
            return null;
        }
        for (int i = 0; i < testo.length(); i++) {
            char c = testo.charAt(i);
            if (!Character.isWhitespace(c)) {
                if (!Character.isLowerCase(c)) {
                    return testo;
                }
                return testo.substring(0, i) + Character.toUpperCase(c) + testo.substring(i + 1);
            }
        }
        return testo;
    }

    // ============================================== voci degli elenchi

    /**
     * @brief Scrive la voce di un edificio nell'elenco del modulo (es. "E1 · 4 piani").
     *
     * @pre `edificio != null`
     *
     * @param[in] edificio Edificio da descrivere.
     * @return Il codice dell'edificio seguito dal numero dei piani.
     */
    static String descriviEdificio(Edificio edificio) {
        int piani = edificio.getNumeroPiani();
        return edificio.getCodice() + " · " + piani + (piani == 1 ? " piano" : " piani");
    }

    /**
     * @brief Scrive la voce di un piano nell'elenco del modulo.
     *
     * Il piano 0 è il piano terra, quelli negativi sono interrati (es.
     * "-1 (interrato)", "0 (piano terra)", "2").
     *
     * @param[in] piano Numero del piano.
     * @return La voce del piano.
     */
    static String descriviPiano(int piano) {
        if (piano == 0) {
            return "0 (piano terra)";
        }
        if (piano < 0) {
            return piano + " (interrato)";
        }
        return Integer.toString(piano);
    }

    // =================================================== collegamento ai campi

    /**
     * @brief Applica al campo del codice la forma lettera, cifra, trattino e tre cifre (IU2.7).
     *
     * @pre `campo != null`
     *
     * @param[in,out] campo Campo del codice del modulo dell'aula.
     * @see #riscriviCodice(String, int, int, String, int)
     */
    static void guidaCodice(TextField campo) {
        campo.setTextFormatter(new TextFormatter<String>(filtroCodice()));
    }

    /**
     * @brief Fa diventare maiuscola l'iniziale del nome mentre l'Operatore scrive (IU2.8).
     *
     * Il cursore e la selezione restano dove sono.
     *
     * @pre `campo != null`
     *
     * @param[in,out] campo Campo del nome del modulo dell'aula.
     * @see #conIniziale(String)
     */
    static void guidaNome(TextField campo) {
        campo.setTextFormatter(new TextFormatter<String>(filtroNome()));
    }

    // ===================================================== parti private

    /**
     * @brief Crea il filtro del campo del codice.
     *
     * @return Il filtro, da passare a un TextFormatter.
     */
    private static UnaryOperator<TextFormatter.Change> filtroCodice() {
        return modifica -> {
            if (!modifica.isContentChange()) {
                return modifica;
            }
            String prima = modifica.getControlText();
            int cursorePrima = modifica.getControl() instanceof TextField
                    ? ((TextField) modifica.getControl()).getCaretPosition() : modifica.getRangeEnd();
            Riscrittura esito = riscriviCodice(prima, modifica.getRangeStart(), modifica.getRangeEnd(),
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
     * @brief Crea il filtro del campo del nome.
     *
     * @return Il filtro, da passare a un TextFormatter.
     */
    private static UnaryOperator<TextFormatter.Change> filtroNome() {
        return modifica -> {
            if (!modifica.isContentChange()) {
                return modifica;
            }
            String nuovo = modifica.getControlNewText();
            String corretto = conIniziale(nuovo);
            if (corretto.equals(nuovo)) {
                return modifica;
            }
            int ancora = modifica.getAnchor();
            int cursore = modifica.getCaretPosition();
            modifica.setRange(0, modifica.getControlText().length());
            modifica.setText(corretto);
            modifica.selectRange(ancora, cursore);
            return modifica;
        };
    }

    /**
     * @brief Toglie un tratto di testo dal campo del codice.
     *
     * @param[in] prima Testo prima della cancellazione.
     * @param[in] inizio Inizio del tratto cancellato.
     * @param[in] fine Fine (esclusa) del tratto cancellato.
     * @param[in] cursorePrima Posizione del cursore prima della cancellazione.
     * @return Il testo dopo la cancellazione e la posizione del cursore.
     */
    private static Riscrittura cancellaNelCodice(String prima, int inizio, int fine, int cursorePrima) {
        int da = inizio;
        int a = fine;
        boolean soloTrattino = fine - inizio == 1 && prima.charAt(inizio) == TRATTINO;
        if (soloTrattino && cursorePrima == fine && inizio > 0) {
            da = inizio - 1;
        } else if (soloTrattino && cursorePrima == inizio && fine < prima.length()) {
            a = fine + 1;
        }
        String sinistra = caratteriCodice(prima.substring(0, da));
        String caratteri = sinistra + caratteriCodice(prima.substring(a));
        if (!caratteriAlPosto(caratteri)) {
            return new Riscrittura(prima.substring(0, da) + prima.substring(a), da);
        }
        String composto = componiCodice(caratteri);
        return new Riscrittura(composto, posizioneNelCodice(sinistra.length(), composto));
    }

    /**
     * @brief Calcola la posizione del cursore nel codice composto.
     *
     * @param[in] caratteriPrima Caratteri significativi che precedono il cursore.
     * @param[in] composto Codice composto, con il trattino.
     * @return La posizione subito dopo quei caratteri, oltre il trattino se
     *         lo hanno già raggiunto.
     */
    private static int posizioneNelCodice(int caratteriPrima, String composto) {
        int posizione = caratteriPrima < PRIMA_DEL_TRATTINO ? caratteriPrima : caratteriPrima + 1;
        return Math.min(posizione, composto.length());
    }

    /**
     * @brief Dice se un carattere è una lettera dell'alfabeto latino senza accenti.
     *
     * @param[in] c Carattere.
     * @return `true` per le lettere da A a Z, maiuscole o minuscole.
     */
    private static boolean lettera(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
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
