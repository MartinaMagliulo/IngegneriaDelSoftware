/**
 * @file CaricatoreArchivioTest.java
 * @brief Test di unità della classe CaricatoreArchivio.
 * @author Daniele Iannone
 * @date 11 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.servizi;

import it.unisa.diem.isitfree.dominio.Archivio;
import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import it.unisa.diem.isitfree.supporto.DatiDiProva;
import it.unisa.diem.isitfree.supporto.DepositoAuleInMemoria;
import it.unisa.diem.isitfree.supporto.DepositoDocentiInMemoria;
import it.unisa.diem.isitfree.supporto.DepositoPrenotazioniInMemoria;
import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica il caricamento dell'archivio dai depositi (UC14) e la gestione degli errori di lettura.
 *
 * Casi di test: UTC31.1–UTC31.7 (modello della lezione 18).
 */
public class CaricatoreArchivioTest {

    private DepositoAuleInMemoria depositoAule;
    private DepositoDocentiInMemoria depositoDocenti;
    private DepositoPrenotazioniInMemoria depositoPrenotazioni;
    private CaricatoreArchivio caricatore;
    /** Archivio di esempio i cui dati sono salvati nei tre depositi. */
    private Archivio salvato;

    /**
     * @brief Salva nei depositi in memoria i dati dell'archivio di esempio e crea il caricatore.
     */
    @BeforeEach
    public void setUp() {
        depositoAule = new DepositoAuleInMemoria();
        depositoDocenti = new DepositoDocentiInMemoria();
        depositoPrenotazioni = new DepositoPrenotazioniInMemoria();
        salvato = DatiDiProva.archivioDiEsempio();
        depositoAule.precarica(salvato.getAule());
        depositoDocenti.precarica(salvato.getDocenti());
        depositoPrenotazioni.precarica(salvato.getPrenotazioni());
        caricatore = new CaricatoreArchivio(depositoAule, depositoDocenti, depositoPrenotazioni);
    }

    /**
     * @brief UTC31.1 Test CaricatoreArchivio – Primo avvio con depositi vuoti (FI5.4).
     *
     * @par Test items
     * class CaricatoreArchivio: costruttore, carica; class Archivio: getAule, getDocenti,
     * getPrenotazioni
     * @par Input
     * tre depositi vuoti.
     * @par Oracle
     * archivio vuoto.
     */
    @Test
    public void testCaricaDepositiVuoti() throws PersistenzaException {
        CaricatoreArchivio vuoto = new CaricatoreArchivio(new DepositoAuleInMemoria(),
                new DepositoDocentiInMemoria(), new DepositoPrenotazioniInMemoria());
        Archivio archivio = vuoto.carica();
        assertTrue(archivio.getAule().isEmpty());
        assertTrue(archivio.getDocenti().isEmpty());
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

    /**
     * @brief UTC31.2 Test CaricatoreArchivio – Tutti e soli i dati salvati (FI5.3, ED4.1).
     *
     * @par Test items
     * class CaricatoreArchivio: carica; class Archivio: getAule, getDocenti, getPrenotazioni,
     * trovaAula
     * @par Input
     * depositi con 3 aule, 3 docenti e 6 prenotazioni.
     * @par Oracle
     * l'archivio contiene gli stessi elementi; ogni prenotazione riferisce l'oggetto Aula
     * contenuto nell'archivio.
     */
    @Test
    public void testCaricaTuttiIDati() throws PersistenzaException {
        Archivio archivio = caricatore.carica();
        assertEquals(salvato.getAule(), archivio.getAule());
        assertEquals(salvato.getDocenti(), archivio.getDocenti());
        assertEquals(salvato.getPrenotazioni(), archivio.getPrenotazioni());
        for (Prenotazione p : archivio.getPrenotazioni()) {
            Aula nellArchivio = archivio.trovaAula(p.getAula().getCodice()).get();
            assertSame(nellArchivio, p.getAula());
        }
    }

    /**
     * @brief UTC31.3 Test CaricatoreArchivio – Il caricamento non modifica i depositi.
     *
     * @par Test items
     * class CaricatoreArchivio: carica
     * @par Input
     * carica().
     * @par Oracle
     * una lettura per deposito, nessuna scrittura.
     */
    @Test
    public void testCaricaSoloLetture() throws PersistenzaException {
        caricatore.carica();
        assertEquals(1, depositoAule.getLetture());
        assertEquals(1, depositoDocenti.getLetture());
        assertEquals(1, depositoPrenotazioni.getLetture());
        assertEquals(0, depositoAule.getScritture() + depositoDocenti.getScritture()
                + depositoPrenotazioni.getScritture());
    }

    /**
     * @brief UTC31.4 Test CaricatoreArchivio – Lettura delle aule non riuscita (FI5.5).
     *
     * @par Test items
     * class CaricatoreArchivio: carica
     * @par Input
     * guasto in lettura nel deposito delle aule.
     * @par Oracle
     * PersistenzaException; le prenotazioni non sono lette.
     */
    @Test
    public void testCaricaLetturaAuleNonRiuscita() {
        depositoAule.falliscaLettura();
        assertThrows(PersistenzaException.class, () -> caricatore.carica());
        assertEquals(0, depositoPrenotazioni.getLetture());
    }

    /**
     * @brief UTC31.5 Test CaricatoreArchivio – Lettura dei docenti non riuscita (FI5.5).
     *
     * @par Test items
     * class CaricatoreArchivio: carica
     * @par Input
     * guasto in lettura nel deposito dei docenti.
     * @par Oracle
     * PersistenzaException.
     */
    @Test
    public void testCaricaLetturaDocentiNonRiuscita() {
        depositoDocenti.falliscaLettura();
        assertThrows(PersistenzaException.class, () -> caricatore.carica());
    }

    /**
     * @brief UTC31.6 Test CaricatoreArchivio – Lettura delle prenotazioni non riuscita (FI5.5).
     *
     * @par Test items
     * class CaricatoreArchivio: carica
     * @par Input
     * guasto in lettura nel deposito delle prenotazioni.
     * @par Oracle
     * PersistenzaException.
     */
    @Test
    public void testCaricaLetturaPrenotazioniNonRiuscita() {
        depositoPrenotazioni.falliscaLettura();
        assertThrows(PersistenzaException.class, () -> caricatore.carica());
    }

    /**
     * @brief UTC31.7 Test CaricatoreArchivio – Dati salvati incoerenti: due prenotazioni in
     *        conflitto.
     *
     * @par Test items
     * class CaricatoreArchivio: carica; class Archivio: getPrenotazioni, trovaDocente; class
     * Prenotazione: getAula, getIntervallo; class PersistenzaException: getCause
     * @par Input
     * deposito con una prenotazione sovrapposta a una esistente nella stessa aula.
     * @par Oracle
     * PersistenzaException con causa IllegalArgumentException (rifiuto di Archivio).
     */
    @Test
    public void testCaricaDatiIncoerenti() {
        Prenotazione esistente = salvato.getPrenotazioni().get(1);
        Prenotazione sovrapposta = DatiDiProva.prenotazione(esistente.getAula(),
                salvato.trovaDocente("luca.verdi@unisa.it").get(), esistente.getIntervallo());
        depositoPrenotazioni.precarica(Arrays.asList(sovrapposta));
        PersistenzaException e = assertThrows(PersistenzaException.class,
                () -> caricatore.carica());
        assertTrue(e.getCause() instanceof IllegalArgumentException);
    }
}
