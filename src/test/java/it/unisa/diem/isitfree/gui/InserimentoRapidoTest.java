/**
 * @file InserimentoRapidoTest.java
 * @brief Test di unità delle regole di scrittura veloce della classe InserimentoRapido.
 * @author Massimiliano Spadoni
 * @date 12 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.gui;

import it.unisa.diem.isitfree.gui.InserimentoRapido.Maschera;
import it.unisa.diem.isitfree.gui.InserimentoRapido.Riscrittura;
import java.time.Duration;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica le regole che riscrivono date e orari mentre l'Operatore
 *        scrive, il completamento degli orari, le frecce, le proposte di
 *        orario e la ricerca di una voce scrivendo parte del nome.
 *
 * Sono controllati solo i metodi che non usano JavaFX: il collegamento ai
 * controlli si verifica sull'applicazione avviata.
 *
 * Casi di test: UTC35.1–UTC35.20.
 */
public class InserimentoRapidoTest {

    /** @brief Voci di prova, descritte come i docenti ("Cognome Nome"). */
    private static final List<String> DOCENTI = Arrays.asList("Bianchi Paolo", "Rossi Mario", "Russo Maria");

    /**
     * @brief Simula la digitazione di un testo, un carattere per volta, in fondo a un campo.
     *
     * @param[in] maschera Regole del campo.
     * @param[in] tasti Caratteri digitati.
     * @return Il testo del campo dopo l'ultimo carattere.
     */
    private static String digita(Maschera maschera, String tasti) {
        String testo = "";
        for (char c : tasti.toCharArray()) {
            Riscrittura esito = InserimentoRapido.riscrivi(maschera, testo, testo.length(), testo.length(),
                    String.valueOf(c), testo.length());
            if (esito != null) {
                testo = esito.testo;
            }
        }
        return testo;
    }

    /**
     * @brief UTC35.1 Test InserimentoRapido – Le barre della data si scrivono da sole.
     *
     * @par Test items
     * class InserimentoRapido: riscrivi, componiData
     * @par Input
     * Cifre "12052026" digitate una per volta in un campo vuoto.
     * @par Oracle
     * "12/" dopo due cifre, "12/05/" dopo quattro, "12/05/2026" alla fine.
     */
    @Test
    public void testBarreAutomatiche() {
        assertEquals("1", digita(Maschera.DATA, "1"));
        assertEquals("12/", digita(Maschera.DATA, "12"));
        assertEquals("12/05/", digita(Maschera.DATA, "1205"));
        assertEquals("12/05/2026", digita(Maschera.DATA, "12052026"));
    }

    /**
     * @brief UTC35.2 Test InserimentoRapido – Una barra digitata dopo quella automatica non si raddoppia.
     *
     * @par Test items
     * class InserimentoRapido: riscrivi
     * @par Input
     * "12/05/2026" digitato con le barre.
     * @par Oracle
     * "12/05/2026", con una sola barra tra i gruppi.
     */
    @Test
    public void testBarraDigitataNonRaddoppia() {
        assertEquals("12/05/2026", digita(Maschera.DATA, "12/05/2026"));
        assertEquals("12/", digita(Maschera.DATA, "12//"));
    }

    /**
     * @brief UTC35.3 Test InserimentoRapido – Giorno e mese di una cifra seguiti dalla barra.
     *
     * @par Test items
     * class InserimentoRapido: componiData
     * @par Input
     * "7/1/2026" digitato; "0/" digitato.
     * @par Oracle
     * "07/01/2026"; "0" (la barra dopo uno zero da solo è ignorata).
     */
    @Test
    public void testGiornoDiUnaCifra() {
        assertEquals("07/01/2026", digita(Maschera.DATA, "7/1/2026"));
        assertEquals("0", digita(Maschera.DATA, "0/"));
    }

    /**
     * @brief UTC35.4 Test InserimentoRapido – Lettere e cifre in più sono rifiutate.
     *
     * @par Test items
     * class InserimentoRapido: riscrivi
     * @par Input
     * Una lettera in un campo vuoto; una cifra in fondo a una data completa.
     * @par Oracle
     * La lettera è rifiutata (`null`); la data resta "12/05/2026".
     */
    @Test
    public void testCaratteriRifiutati() {
        assertNull(InserimentoRapido.riscrivi(Maschera.DATA, "", 0, 0, "a", 0));
        assertEquals("12/05/2026", digita(Maschera.DATA, "120520267"));
    }

    /**
     * @brief UTC35.5 Test InserimentoRapido – Incollare una data senza barre o con altri separatori.
     *
     * @par Test items
     * class InserimentoRapido: riscrivi
     * @par Input
     * "15122026" e "15.12.2026" incollati al posto di tutto il testo "01/01/2027".
     * @par Oracle
     * "15/12/2026" con il cursore in fondo.
     */
    @Test
    public void testIncolla() {
        Riscrittura esito = InserimentoRapido.riscrivi(Maschera.DATA, "01/01/2027", 0, 10, "15122026", 10);
        assertEquals("15/12/2026", esito.testo);
        assertEquals(10, esito.cursore);
        assertEquals("15/12/2026", InserimentoRapido.riscrivi(Maschera.DATA, "", 0, 0, "15.12.2026", 0).testo);
    }

    /**
     * @brief UTC35.6 Test InserimentoRapido – Cancellare una barra in fondo e in mezzo.
     *
     * @par Test items
     * class InserimentoRapido: riscrivi
     * @par Input
     * Backspace dopo "12/"; Backspace e Canc sulla prima barra di "12/05/2026".
     * @par Oracle
     * "12"; "1/05/2026" con il cursore prima della barra; "12/5/2026" con il
     * cursore dopo la barra.
     */
    @Test
    public void testCancellaBarra() {
        assertEquals("12", InserimentoRapido.riscrivi(Maschera.DATA, "12/", 2, 3, "", 3).testo);
        Riscrittura indietro = InserimentoRapido.riscrivi(Maschera.DATA, "12/05/2026", 2, 3, "", 3);
        assertEquals("1/05/2026", indietro.testo);
        assertEquals(1, indietro.cursore);
        Riscrittura avanti = InserimentoRapido.riscrivi(Maschera.DATA, "12/05/2026", 2, 3, "", 2);
        assertEquals("12/5/2026", avanti.testo);
        assertEquals(3, avanti.cursore);
    }

    /**
     * @brief UTC35.7 Test InserimentoRapido – Scrivere in mezzo a una data completa.
     *
     * @par Test items
     * class InserimentoRapido: riscrivi
     * @par Input
     * "3" e poi "1" con il cursore all'inizio di "12/05/2026"; "/" con il
     * cursore prima di una barra.
     * @par Oracle
     * Ogni cifra sostituisce quella che segue: "32/05/2026" (cursore in 1),
     * poi "31/05/2026" con il cursore dopo la barra (in 3); la barra non si
     * raddoppia e il cursore la scavalca.
     */
    @Test
    public void testScritturaInMezzo() {
        Riscrittura cifra = InserimentoRapido.riscrivi(Maschera.DATA, "12/05/2026", 0, 0, "3", 0);
        assertEquals("32/05/2026", cifra.testo);
        assertEquals(1, cifra.cursore);
        Riscrittura seconda = InserimentoRapido.riscrivi(Maschera.DATA, "32/05/2026", 1, 1, "1", 1);
        assertEquals("31/05/2026", seconda.testo);
        assertEquals(3, seconda.cursore);
        Riscrittura barra = InserimentoRapido.riscrivi(Maschera.DATA, "12/05/2026", 2, 2, "/", 2);
        assertEquals("12/05/2026", barra.testo);
        assertEquals(3, barra.cursore);
    }

    /**
     * @brief UTC35.8 Test InserimentoRapido – I due punti dell'orario si scrivono da soli.
     *
     * @par Test items
     * class InserimentoRapido: riscrivi, componiOra
     * @par Input
     * "9", "1", "13", "930", "0930", "13:30", "9::" digitati.
     * @par Oracle
     * "09:", "1", "13:", "09:30", "09:30", "13:30", "09:".
     */
    @Test
    public void testDuePuntiAutomatici() {
        assertEquals("09:", digita(Maschera.ORA, "9"));
        assertEquals("1", digita(Maschera.ORA, "1"));
        assertEquals("13:", digita(Maschera.ORA, "13"));
        assertEquals("09:30", digita(Maschera.ORA, "930"));
        assertEquals("09:30", digita(Maschera.ORA, "0930"));
        assertEquals("13:30", digita(Maschera.ORA, "13:30"));
        assertEquals("09:", digita(Maschera.ORA, "9::"));
    }

    /**
     * @brief UTC35.9 Test InserimentoRapido – Cifre che non formano un'ora o dei minuti validi.
     *
     * @par Test items
     * class InserimentoRapido: componiOra
     * @par Input
     * "25", "097", "9.30".
     * @par Oracle
     * "02:5" (il 5 passa ai minuti), "09:07", "09:30" (il punto vale come due punti).
     */
    @Test
    public void testOraNonValidaPassaAiMinuti() {
        assertEquals("02:5", digita(Maschera.ORA, "25"));
        assertEquals("09:07", digita(Maschera.ORA, "097"));
        assertEquals("09:30", digita(Maschera.ORA, "9.30"));
    }

    /**
     * @brief UTC35.10 Test InserimentoRapido – Completamento degli orari scritti in fretta.
     *
     * @par Test items
     * class InserimentoRapido: completaOra
     * @par Input
     * "9", "2", "13", "930", "0930", "9.30", "9:3", "09:", " 14:00 ".
     * @par Oracle
     * "09:00", "02:00", "13:00", "09:30", "09:30", "09:30", "09:30", "09:00", "14:00".
     */
    @Test
    public void testCompletaOra() {
        assertEquals("09:00", InserimentoRapido.completaOra("9"));
        assertEquals("02:00", InserimentoRapido.completaOra("2"));
        assertEquals("13:00", InserimentoRapido.completaOra("13"));
        assertEquals("09:30", InserimentoRapido.completaOra("930"));
        assertEquals("09:30", InserimentoRapido.completaOra("0930"));
        assertEquals("09:30", InserimentoRapido.completaOra("9.30"));
        assertEquals("09:30", InserimentoRapido.completaOra("9:3"));
        assertEquals("09:00", InserimentoRapido.completaOra("09:"));
        assertEquals("14:00", InserimentoRapido.completaOra(" 14:00 "));
    }

    /**
     * @brief UTC35.11 Test InserimentoRapido – Testi che non sono orari.
     *
     * @par Test items
     * class InserimentoRapido: completaOra
     * @par Input
     * `null`, "", "abc", "25:00", "9:3:0", "123:45".
     * @par Oracle
     * `null` in tutti i casi.
     */
    @Test
    public void testCompletaOraNonValida() {
        assertNull(InserimentoRapido.completaOra(null));
        assertNull(InserimentoRapido.completaOra(""));
        assertNull(InserimentoRapido.completaOra("abc"));
        assertNull(InserimentoRapido.completaOra("25:00"));
        assertNull(InserimentoRapido.completaOra("9:3:0"));
        assertNull(InserimentoRapido.completaOra("123:45"));
    }

    /**
     * @brief UTC35.12 Test InserimentoRapido – Frecce sull'ora.
     *
     * @par Test items
     * class InserimentoRapido: spostaOra
     * @par Input
     * 09:15 avanti e indietro sull'ora; 23:30 avanti; 00:30 indietro.
     * @par Oracle
     * 10:15 e 08:15; 23:30 e 00:30 restano uguali (niente mezzanotte).
     */
    @Test
    public void testFrecceSullOra() {
        LocalTime ora = LocalTime.of(9, 15);
        assertEquals(LocalTime.of(10, 15), InserimentoRapido.spostaOra(ora, false, true));
        assertEquals(LocalTime.of(8, 15), InserimentoRapido.spostaOra(ora, false, false));
        assertEquals(LocalTime.of(23, 30), InserimentoRapido.spostaOra(LocalTime.of(23, 30), false, true));
        assertEquals(LocalTime.of(0, 30), InserimentoRapido.spostaOra(LocalTime.of(0, 30), false, false));
    }

    /**
     * @brief UTC35.13 Test InserimentoRapido – Frecce sui minuti, a passi di mezz'ora.
     *
     * @par Test items
     * class InserimentoRapido: spostaOra
     * @par Input
     * 09:10 e 09:30 avanti e indietro sui minuti; 00:00 indietro.
     * @par Oracle
     * 09:30 e 09:00; 10:00 e 09:00; 00:00 resta uguale.
     */
    @Test
    public void testFrecceSuiMinuti() {
        assertEquals(LocalTime.of(9, 30), InserimentoRapido.spostaOra(LocalTime.of(9, 10), true, true));
        assertEquals(LocalTime.of(9, 0), InserimentoRapido.spostaOra(LocalTime.of(9, 10), true, false));
        assertEquals(LocalTime.of(10, 0), InserimentoRapido.spostaOra(LocalTime.of(9, 30), true, true));
        assertEquals(LocalTime.of(9, 0), InserimentoRapido.spostaOra(LocalTime.of(9, 30), true, false));
        assertEquals(LocalTime.MIDNIGHT, InserimentoRapido.spostaOra(LocalTime.MIDNIGHT, true, false));
    }

    /**
     * @brief UTC35.14 Test InserimentoRapido – Orari proposti per l'inizio e per la fine.
     *
     * @par Test items
     * class InserimentoRapido: proposteInizio, proposteFine
     * @par Input
     * Elenco dell'inizio; elenco della fine dopo le 09:00, dopo le 23:30 e senza inizio.
     * @par Oracle
     * Inizio da 08:00 a 21:00 ogni mezz'ora; fine da 09:30 a 23:30; vuoto dopo le
     * 23:30; da 08:30 senza inizio.
     */
    @Test
    public void testProposte() {
        List<String> inizio = InserimentoRapido.proposteInizio();
        assertEquals("08:00", inizio.get(0));
        assertEquals("08:30", inizio.get(1));
        assertEquals("21:00", inizio.get(inizio.size() - 1));
        List<String> fine = InserimentoRapido.proposteFine(LocalTime.of(9, 0));
        assertEquals("09:30", fine.get(0));
        assertEquals("23:30", fine.get(fine.size() - 1));
        assertTrue(InserimentoRapido.proposteFine(LocalTime.of(23, 30)).isEmpty());
        assertEquals("08:30", InserimentoRapido.proposteFine(null).get(0));
    }

    /**
     * @brief UTC35.15 Test InserimentoRapido – Ora di fine proposta se vuota o già proposta.
     *
     * @par Test items
     * class InserimentoRapido: propostaFine
     * @par Input
     * Nuovo inizio 09:00 con fine sostituibile; nuovo inizio 22:30 con fine sostituibile.
     * @par Oracle
     * 11:00 (due ore dopo); `null` (la proposta passerebbe la mezzanotte).
     */
    @Test
    public void testPropostaFineSostituibile() {
        assertEquals(LocalTime.of(11, 0),
                InserimentoRapido.propostaFine(null, LocalTime.of(9, 0), null, true));
        assertNull(InserimentoRapido.propostaFine(null, LocalTime.of(22, 30), null, true));
    }

    /**
     * @brief UTC35.16 Test InserimentoRapido – Ora di fine scelta dall'Operatore.
     *
     * @par Test items
     * class InserimentoRapido: propostaFine
     * @par Input
     * Fine 13:00 scelta: inizio da 09:00 a 10:00; inizio da 09:00 a 14:00;
     * inizio 14:00 senza inizio precedente.
     * @par Oracle
     * `null` (la fine resta 13:00); 18:00 (conserva le 4 ore); 16:00 (due ore).
     */
    @Test
    public void testPropostaFineScelta() {
        LocalTime fine = LocalTime.of(13, 0);
        assertNull(InserimentoRapido.propostaFine(LocalTime.of(9, 0), LocalTime.of(10, 0), fine, false));
        assertEquals(LocalTime.of(18, 0),
                InserimentoRapido.propostaFine(LocalTime.of(9, 0), LocalTime.of(14, 0), fine, false));
        assertEquals(LocalTime.of(16, 0), InserimentoRapido.propostaFine(null, LocalTime.of(14, 0), fine, false));
    }

    /**
     * @brief UTC35.17 Test InserimentoRapido – Durata accanto agli orari di fine.
     *
     * @par Test items
     * class InserimentoRapido: descriviDurata
     * @par Input
     * 30 minuti, 2 ore, 1 ora e 30 minuti.
     * @par Oracle
     * "30 min", "2 h", "1 h 30 min".
     */
    @Test
    public void testDescriviDurata() {
        assertEquals("30 min", InserimentoRapido.descriviDurata(Duration.ofMinutes(30)));
        assertEquals("2 h", InserimentoRapido.descriviDurata(Duration.ofHours(2)));
        assertEquals("1 h 30 min", InserimentoRapido.descriviDurata(Duration.ofMinutes(90)));
    }

    /**
     * @brief UTC35.18 Test InserimentoRapido – Ricerca per nome e per cognome.
     *
     * @par Test items
     * class InserimentoRapido: corrisponde
     * @par Input
     * "Rossi Mario" cercato con "ros", "MARIO", "mario rossi", "ro ma", "" e "verdi".
     * @par Oracle
     * Corrisponde in tutti i casi tranne "verdi".
     */
    @Test
    public void testCorrisponde() {
        assertTrue(InserimentoRapido.corrisponde("Rossi Mario", "ros"));
        assertTrue(InserimentoRapido.corrisponde("Rossi Mario", "MARIO"));
        assertTrue(InserimentoRapido.corrisponde("Rossi Mario", "mario rossi"));
        assertTrue(InserimentoRapido.corrisponde("Rossi Mario", "ro ma"));
        assertTrue(InserimentoRapido.corrisponde("Rossi Mario", ""));
        assertFalse(InserimentoRapido.corrisponde("Rossi Mario", "verdi"));
    }

    /**
     * @brief UTC35.19 Test InserimentoRapido – Voce scritta per intero o unica corrispondenza.
     *
     * @par Test items
     * class InserimentoRapido: voceScritta
     * @par Input
     * "russo maria", "paolo", "bian pa" tra tre docenti.
     * @par Oracle
     * "Russo Maria"; "Bianchi Paolo"; "Bianchi Paolo".
     */
    @Test
    public void testVoceScritta() {
        Function<String, String> descrivi = Function.identity();
        assertEquals("Russo Maria", InserimentoRapido.voceScritta(DOCENTI, descrivi, "russo maria"));
        assertEquals("Bianchi Paolo", InserimentoRapido.voceScritta(DOCENTI, descrivi, "paolo"));
        assertEquals("Bianchi Paolo", InserimentoRapido.voceScritta(DOCENTI, descrivi, "bian pa"));
    }

    /**
     * @brief UTC35.20 Test InserimentoRapido – Testo vuoto, ambiguo o senza corrispondenze.
     *
     * @par Test items
     * class InserimentoRapido: voceScritta
     * @par Input
     * `null`, "  ", "mari" (due docenti), "verdi".
     * @par Oracle
     * `null` in tutti i casi.
     */
    @Test
    public void testVoceScrittaNonTrovata() {
        Function<String, String> descrivi = Function.identity();
        assertNull(InserimentoRapido.voceScritta(DOCENTI, descrivi, null));
        assertNull(InserimentoRapido.voceScritta(DOCENTI, descrivi, "  "));
        assertNull(InserimentoRapido.voceScritta(DOCENTI, descrivi, "mari"));
        assertNull(InserimentoRapido.voceScritta(DOCENTI, descrivi, "verdi"));
    }
}
