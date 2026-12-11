/**
 * @file CaricatoreArchivio.java
 * @brief Definisce la classe CaricatoreArchivio.
 * @author Daniele Iannone
 * @date 11 dicembre 2026
 * @version 1.1
 **/
package it.unisa.diem.isitfree.servizi;

import it.unisa.diem.isitfree.dominio.Archivio;
import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.persistenza.DepositoAule;
import it.unisa.diem.isitfree.persistenza.DepositoDocenti;
import it.unisa.diem.isitfree.persistenza.DepositoPrenotazioni;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import java.util.List;

/**
 * @brief Carica l'archivio dall'archivio permanente all'avvio dell'applicazione (UC14).
 *
 * Legge i dati nell'ordine imposto dai riferimenti: prima aule e docenti, poi
 * le prenotazioni, che devono essere collegate agli oggetti Aula e Docente
 * già creati. Conosce solo le tre interfacce dei depositi, quindi nei test
 * lavora con depositi in memoria.
 *
 * @see Archivio
 * @see DepositoAule
 * @see DepositoDocenti
 * @see DepositoPrenotazioni
 * 
 * @invariant Dopo la costruzione, i riferimenti ai tre depositi sono non null
 *            e non vengono sostituiti.
 */
public class CaricatoreArchivio {

    /** @brief Messaggio dell'eccezione per dati salvati che violano le regole dell'archivio. */
    private static final String MESSAGGIO_DATI_INCOERENTI = "I dati salvati non sono coerenti "
            + "(chiavi duplicate, riferimenti mancanti o prenotazioni in conflitto)";

    /**
     * @brief Deposito utilizzato per caricare le aule salvate.
     */
    private final DepositoAule depositoAule;

    /**
     * @brief Deposito utilizzato per caricare i docenti salvati.
     */
    private final DepositoDocenti depositoDocenti;

    /**
     * @brief Deposito utilizzato per caricare le prenotazioni salvate,
     *        collegandole alle aule e ai docenti caricati.
     */
    private final DepositoPrenotazioni depositoPrenotazioni;

    /**
     * @brief Crea il caricatore.
     *
     * @pre I tre depositi non sono `null`.
     * @post Il caricatore conserva i riferimenti ai tre depositi ricevuti.
     *
     * @param[in] depositoAule Deposito da cui leggere le aule.
     * @param[in] depositoDocenti Deposito da cui leggere i docenti.
     * @param[in] depositoPrenotazioni Deposito da cui leggere le prenotazioni
     *                                 salvate, associandole alle aule e ai
     *                                 docenti precedentemente caricati.
     * @see #carica()
     */
    public CaricatoreArchivio(DepositoAule depositoAule, DepositoDocenti depositoDocenti,
            DepositoPrenotazioni depositoPrenotazioni) {
        this.depositoAule = depositoAule;
        this.depositoDocenti = depositoDocenti;
        this.depositoPrenotazioni = depositoPrenotazioni;
    }

    /**
     * @brief Legge tutti i dati salvati e costruisce l'archivio in memoria (FI5.3).
     *
     * @post L'archivio restituito contiene tutte e sole le aule, i docenti e
     *       le prenotazioni presenti nei rispettivi depositi al momento della lettura (ED4.1)
     * @post Se i depositi non contengono dati, l'archivio restituito è vuoto.
     * @post I dati dell'archivio permanente non vengono modificati.
     *
     * @return Il nuovo archivio in memoria.
     * @throws PersistenzaException se una delle tre letture non riesce, ad
     *         esempio perché il database non è raggiungibile (FI5.5), oppure
     *         se i dati letti non rispettano le invarianti dell'archivio
     *         (chiavi duplicate, riferimenti mancanti, prenotazioni in
     *         conflitto); in questo caso nessun archivio è stato creato.
     * @see DepositoAule#caricaTutte()
     * @see DepositoDocenti#caricaTutti()
     * @see DepositoPrenotazioni#caricaTutte(List<Aula>, List<Docente>)
     * @see Archivio#Archivio(List<Aula>, List<Docente>, List<Prenotazione>)
     */
    public Archivio carica() throws PersistenzaException {
        List<Aula> aule = depositoAule.caricaTutte();
        List<Docente> docenti = depositoDocenti.caricaTutti();
        List<Prenotazione> prenotazioni = depositoPrenotazioni.caricaTutte(aule, docenti);
        try {
            return new Archivio(aule, docenti, prenotazioni);
        } catch (IllegalArgumentException e) {
            throw new PersistenzaException(MESSAGGIO_DATI_INCOERENTI, e);
        }
    }
}
