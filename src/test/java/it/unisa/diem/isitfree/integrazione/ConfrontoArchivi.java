/**
 * @file ConfrontoArchivi.java
 * @brief Classe di supporto dei test di integrazione: confronta due archivi.
 * @author Martina Magliulo
 * @date 11 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.integrazione;

import it.unisa.diem.isitfree.dominio.Archivio;
import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.dominio.Serie;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * @brief Verifica che un archivio riletto dai depositi abbia lo stesso contenuto di quello in memoria (ED4.1).
 *
 * Aula, Docente e Prenotazione confrontano solo la chiave (codice, e-mail,
 * identificativo): per scoprire un campo salvato male il confronto è fatto
 * su una descrizione testuale con tutti i campi. Così, se un campo non
 * coincide, il messaggio di JUnit mostra quale.
 *
 * Controlla anche i collegamenti dell'archivio riletto: ogni prenotazione
 * deve riferirsi agli stessi oggetti Aula e Docente dell'archivio, e le
 * occorrenze di una serie allo stesso oggetto Serie. Altrimenti una modifica
 * fatta dopo il caricamento non sarebbe vista da tutte le prenotazioni.
 */
public final class ConfrontoArchivi {

    /** @brief Separatore dei campi nella descrizione testuale. */
    private static final String SEPARATORE = " | ";

    /** @brief Testo usato al posto della serie per una prenotazione singola. */
    private static final String SENZA_SERIE = "singola";

    /**
     * @brief Costruttore privato: la classe offre solo metodi statici.
     */
    private ConfrontoArchivi() {
    }

    /**
     * @brief Verifica che i due archivi contengano gli stessi dati e che il secondo sia ben collegato.
     *
     * @param[in] atteso Archivio di riferimento, di solito quello in memoria.
     * @param[in] letto Archivio ricostruito dai depositi.
     */
    public static void assertStessoContenuto(Archivio atteso, Archivio letto) {
        assertEquals(descriviAule(atteso.getAule()), descriviAule(letto.getAule()));
        assertEquals(descriviDocenti(atteso.getDocenti()), descriviDocenti(letto.getDocenti()));
        assertEquals(descriviPrenotazioni(atteso.getPrenotazioni()),
                descriviPrenotazioni(letto.getPrenotazioni()));
        assertBenCollegato(letto);
    }

    /**
     * @brief Verifica che le prenotazioni dell'archivio usino i suoi oggetti Aula, Docente e Serie.
     *
     * @param[in] archivio Archivio da controllare.
     */
    public static void assertBenCollegato(Archivio archivio) {
        Map<UUID, Serie> seriePerId = new HashMap<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            assertSame(archivio.trovaAula(p.getAula().getCodice()).get(), p.getAula());
            assertSame(archivio.trovaDocente(p.getDocente().getEmail()).get(), p.getDocente());
            if (p.getSerie().isPresent()) {
                Serie serie = p.getSerie().get();
                Serie primaVista = seriePerId.get(serie.getId());
                if (primaVista == null) {
                    seriePerId.put(serie.getId(), serie);
                } else {
                    assertSame(primaVista, serie);
                }
            }
        }
    }

    /**
     * @brief Descrive le aule con tutti i loro campi.
     *
     * @param[in] aule Aule da descrivere, nell'ordine dell'archivio.
     * @return Una riga per aula.
     */
    private static List<String> descriviAule(List<Aula> aule) {
        List<String> righe = new ArrayList<>();
        for (Aula a : aule) {
            List<Dotazione> dotazioni = new ArrayList<>(a.getDotazioni());
            Collections.sort(dotazioni);
            righe.add(a.getCodice() + SEPARATORE + a.getNome() + SEPARATORE + a.getEdificio()
                    + SEPARATORE + a.getPiano() + SEPARATORE + a.getCapienza()
                    + SEPARATORE + dotazioni
                    + SEPARATORE + a.getIndisponibilita().map(Object::toString).orElse("disponibile"));
        }
        return righe;
    }

    /**
     * @brief Descrive i docenti con tutti i loro campi.
     *
     * @param[in] docenti Docenti da descrivere, nell'ordine dell'archivio.
     * @return Una riga per docente.
     */
    private static List<String> descriviDocenti(List<Docente> docenti) {
        List<String> righe = new ArrayList<>();
        for (Docente d : docenti) {
            righe.add(d.getEmail() + SEPARATORE + d.getNome() + SEPARATORE + d.getCognome());
        }
        return righe;
    }

    /**
     * @brief Descrive le prenotazioni con tutti i loro campi, compresa la serie.
     *
     * @param[in] prenotazioni Prenotazioni da descrivere, nell'ordine dell'archivio.
     * @return Una riga per prenotazione.
     */
    private static List<String> descriviPrenotazioni(List<Prenotazione> prenotazioni) {
        List<String> righe = new ArrayList<>();
        for (Prenotazione p : prenotazioni) {
            String serie = SENZA_SERIE;
            if (p.getSerie().isPresent()) {
                serie = p.getSerie().get().getId() + SEPARATORE
                        + p.getSerie().get().getDataTermine();
            }
            righe.add(p.getId() + SEPARATORE + p.getAula().getCodice()
                    + SEPARATORE + p.getDocente().getEmail() + SEPARATORE + p.getTipo()
                    + SEPARATORE + p.getDenominazione()
                    + SEPARATORE + p.getIntervallo().getData()
                    + SEPARATORE + p.getIntervallo().getOraInizio()
                    + SEPARATORE + p.getIntervallo().getOraFine() + SEPARATORE + serie);
        }
        return righe;
    }
}
