/**
 * @file ConfigurazioneTest.java
 * @brief Test di unità della classe Configurazione.
 * @author Federica Salerno
 * @date 10 dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.isitfree.configurazione;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * @brief Verifica la lettura del file di configurazione e i controlli sui parametri.
 *
 * Ogni test scrive il proprio file in una cartella temporanea creata da JUnit
 * e cancellata alla fine del test.
 *
 * Casi di test: UTC16.1–UTC16.18 (modello della lezione 18).
 */
public class ConfigurazioneTest {

    /** @brief Password del database usata nei file di prova: non deve mai comparire nei messaggi. */
    private static final String PASSWORD_DATABASE = "SegretoDatabase-91";
    /** @brief Password SMTP usata nei file di prova: non deve mai comparire nei messaggi. */
    private static final String PASSWORD_SMTP = "SegretoPosta-37";

    private Path cartella;
    private Path file;
    private Map<String, String> valori;

    /**
     * @brief Prepara la cartella temporanea e i valori di un file completo e valido.
     *
     * @param[in] cartellaTemporanea Cartella creata da JUnit per il test.
     */
    @BeforeEach
    public void setUp(@TempDir Path cartellaTemporanea) {
        cartella = cartellaTemporanea;
        file = cartella.resolve("configurazione.properties");
        valori = new LinkedHashMap<>();
        valori.put("db.url", "jdbc:postgresql://localhost:5432/isitfree");
        valori.put("db.utente", "isitfree");
        valori.put("db.password", PASSWORD_DATABASE);
        valori.put("smtp.host", "smtp.example.org");
        valori.put("smtp.porta", "587");
        valori.put("smtp.utente", "segreteria");
        valori.put("smtp.password", PASSWORD_SMTP);
        valori.put("smtp.mittente", "segreteria@example.org");
    }

    /**
     * @brief Scrive nel file di prova una riga `chiave=valore` per ogni voce di `valori`.
     *
     * @throws IOException se il file non si può scrivere.
     */
    private void scriviFile() throws IOException {
        List<String> righe = new ArrayList<>();
        righe.add("# File di prova");
        for (Map.Entry<String, String> voce : valori.entrySet()) {
            righe.add(voce.getKey() + "=" + voce.getValue());
        }
        Files.write(file, righe, StandardCharsets.UTF_8);
    }

    /**
     * @brief Scrive il file di prova e verifica che la lettura fallisca.
     *
     * @return L'eccezione sollevata da Configurazione.carica().
     * @throws IOException se il file non si può scrivere.
     */
    private IOException caricaConErrore() throws IOException {
        scriviFile();
        return assertThrows(IOException.class, () -> Configurazione.carica(file));
    }

    /**
     * @brief UTC16.1 Test Configurazione – File completo e valido.
     *
     * @par Test items
     * class Configurazione: carica, getUrlDatabase, getUtenteDatabase, getPasswordDatabase,
     * getHostSmtp, getPortaSmtp, getUtenteSmtp, getPasswordSmtp, getMittente
     * @par Input
     * file con tutte le otto chiavi valorizzate.
     * @par Oracle
     * ogni metodo restituisce il valore scritto nel file; la porta è il numero 587.
     */
    @Test
    public void testCaricaFileCompleto() throws IOException {
        scriviFile();

        Configurazione configurazione = Configurazione.carica(file);

        assertEquals("jdbc:postgresql://localhost:5432/isitfree", configurazione.getUrlDatabase());
        assertEquals("isitfree", configurazione.getUtenteDatabase());
        assertEquals(PASSWORD_DATABASE, configurazione.getPasswordDatabase());
        assertEquals("smtp.example.org", configurazione.getHostSmtp());
        assertEquals(587, configurazione.getPortaSmtp());
        assertEquals("segreteria", configurazione.getUtenteSmtp());
        assertEquals(PASSWORD_SMTP, configurazione.getPasswordSmtp());
        assertEquals("segreteria@example.org", configurazione.getMittente());
    }

    /**
     * @brief UTC16.2 Test Configurazione – File assente.
     *
     * @par Test items
     * class Configurazione: carica
     * @par Input
     * percorso di un file che non esiste.
     * @par Oracle
     * IOException.
     */
    @Test
    public void testCaricaFileAssente() {
        Path assente = cartella.resolve("assente.properties");

        assertThrows(IOException.class, () -> Configurazione.carica(assente));
    }

    /**
     * @brief UTC16.3 Test Configurazione – Percorso di una cartella invece che di un file.
     *
     * @par Test items
     * class Configurazione: carica
     * @par Input
     * la cartella temporanea.
     * @par Oracle
     * IOException.
     */
    @Test
    public void testCaricaCartella() {
        assertThrows(IOException.class, () -> Configurazione.carica(cartella));
    }

    /**
     * @brief UTC16.4 Test Configurazione – Manca una chiave obbligatoria, per ciascuna delle
     *        otto chiavi.
     *
     * @par Test items
     * class Configurazione: carica
     * @par Input
     * file completo privato di una chiave alla volta.
     * @par Oracle
     * IOException il cui messaggio nomina la chiave mancante.
     */
    @Test
    public void testCaricaChiaveMancante() throws IOException {
        List<String> chiavi = new ArrayList<>(valori.keySet());
        for (String chiave : chiavi) {
            String valore = valori.remove(chiave);

            IOException eccezione = caricaConErrore();

            assertTrue(eccezione.getMessage().contains(chiave), eccezione.getMessage());
            valori.put(chiave, valore);
        }
    }

    /**
     * @brief UTC16.5 Test Configurazione – Valore vuoto.
     *
     * @par Test items
     * class Configurazione: carica
     * @par Input
     * `smtp.host=` senza valore.
     * @par Oracle
     * IOException il cui messaggio nomina `smtp.host`.
     */
    @Test
    public void testCaricaValoreVuoto() throws IOException {
        valori.put("smtp.host", "");

        IOException eccezione = caricaConErrore();

        assertTrue(eccezione.getMessage().contains("smtp.host"));
    }

    /**
     * @brief UTC16.6 Test Configurazione – Valore formato da soli spazi.
     *
     * @par Test items
     * class Configurazione: carica
     * @par Input
     * `db.utente` = tre spazi.
     * @par Oracle
     * IOException il cui messaggio nomina `db.utente`.
     */
    @Test
    public void testCaricaValoreSoloSpazi() throws IOException {
        valori.put("db.utente", "   ");

        IOException eccezione = caricaConErrore();

        assertTrue(eccezione.getMessage().contains("db.utente"));
    }

    /**
     * @brief UTC16.7 Test Configurazione – Porta zero (limite inferiore escluso).
     *
     * @par Test items
     * class Configurazione: carica
     * @par Input
     * `smtp.porta=0`.
     * @par Oracle
     * IOException il cui messaggio nomina `smtp.porta`.
     */
    @Test
    public void testCaricaPortaZero() throws IOException {
        valori.put("smtp.porta", "0");

        IOException eccezione = caricaConErrore();

        assertTrue(eccezione.getMessage().contains("smtp.porta"));
    }

    /**
     * @brief UTC16.8 Test Configurazione – Porta 65536 (limite superiore escluso).
     *
     * @par Test items
     * class Configurazione: carica
     * @par Input
     * `smtp.porta=65536`.
     * @par Oracle
     * IOException il cui messaggio nomina `smtp.porta`.
     */
    @Test
    public void testCaricaPorta65536() throws IOException {
        valori.put("smtp.porta", "65536");

        IOException eccezione = caricaConErrore();

        assertTrue(eccezione.getMessage().contains("smtp.porta"));
    }

    /**
     * @brief UTC16.9 Test Configurazione – Porta non numerica.
     *
     * @par Test items
     * class Configurazione: carica
     * @par Input
     * `smtp.porta=tls`.
     * @par Oracle
     * IOException il cui messaggio nomina `smtp.porta`.
     */
    @Test
    public void testCaricaPortaNonNumerica() throws IOException {
        valori.put("smtp.porta", "tls");

        IOException eccezione = caricaConErrore();

        assertTrue(eccezione.getMessage().contains("smtp.porta"));
    }

    /**
     * @brief UTC16.10 Test Configurazione – Porta con la virgola decimale.
     *
     * @par Test items
     * class Configurazione: carica
     * @par Input
     * `smtp.porta=58.7`.
     * @par Oracle
     * IOException il cui messaggio nomina `smtp.porta`.
     */
    @Test
    public void testCaricaPortaNonIntera() throws IOException {
        valori.put("smtp.porta", "58.7");

        IOException eccezione = caricaConErrore();

        assertTrue(eccezione.getMessage().contains("smtp.porta"));
    }

    /**
     * @brief UTC16.11 Test Configurazione – Porta 1 (limite inferiore ammesso).
     *
     * @par Test items
     * class Configurazione: carica, getPortaSmtp
     * @par Input
     * `smtp.porta=1`.
     * @par Oracle
     * getPortaSmtp() restituisce 1.
     */
    @Test
    public void testCaricaPortaUno() throws IOException {
        valori.put("smtp.porta", "1");
        scriviFile();

        assertEquals(1, Configurazione.carica(file).getPortaSmtp());
    }

    /**
     * @brief UTC16.12 Test Configurazione – Porta 65535 (limite superiore ammesso).
     *
     * @par Test items
     * class Configurazione: carica, getPortaSmtp
     * @par Input
     * `smtp.porta=65535`.
     * @par Oracle
     * getPortaSmtp() restituisce 65535.
     */
    @Test
    public void testCaricaPorta65535() throws IOException {
        valori.put("smtp.porta", "65535");
        scriviFile();

        assertEquals(65535, Configurazione.carica(file).getPortaSmtp());
    }

    /**
     * @brief UTC16.13 Test Configurazione – I messaggi di errore non contengono le password.
     *
     * @par Test items
     * class Configurazione: carica
     * @par Input
     * tre file errati (porta non valida, chiave mancante, valore vuoto) che contengono le due
     * password.
     * @par Oracle
     * nessun messaggio contiene una delle due password.
     */
    @Test
    public void testCaricaMessaggioSenzaPassword() throws IOException {
        List<String> messaggi = new ArrayList<>();
        valori.put("smtp.porta", "70000");
        messaggi.add(caricaConErrore().getMessage());
        valori.put("smtp.porta", "587");
        valori.remove("smtp.mittente");
        messaggi.add(caricaConErrore().getMessage());
        valori.put("smtp.mittente", " ");
        messaggi.add(caricaConErrore().getMessage());

        for (String messaggio : messaggi) {
            assertFalse(messaggio.contains(PASSWORD_DATABASE), messaggio);
            assertFalse(messaggio.contains(PASSWORD_SMTP), messaggio);
        }
    }

    /**
     * @brief UTC16.14 Test Configurazione – Spazi iniziali e finali dei valori.
     *
     * @par Test items
     * class Configurazione: carica, getHostSmtp, getPortaSmtp
     * @par Input
     * `smtp.host` e `smtp.porta` circondati da spazi.
     * @par Oracle
     * i valori sono restituiti senza spazi e la porta è letta correttamente.
     */
    @Test
    public void testCaricaValoriConSpazi() throws IOException {
        valori.put("smtp.host", "  smtp.example.org  ");
        valori.put("smtp.porta", " 465 ");
        scriviFile();

        Configurazione configurazione = Configurazione.carica(file);

        assertEquals("smtp.example.org", configurazione.getHostSmtp());
        assertEquals(465, configurazione.getPortaSmtp());
    }

    /**
     * @brief UTC16.15 Test Configurazione – Caratteri accentati letti come UTF-8.
     *
     * @par Test items
     * class Configurazione: carica, getUtenteSmtp
     * @par Input
     * `smtp.utente=segreteria.università` scritto in UTF-8.
     * @par Oracle
     * getUtenteSmtp() restituisce lo stesso testo.
     */
    @Test
    public void testCaricaCaratteriAccentati() throws IOException {
        valori.put("smtp.utente", "segreteria.università");
        scriviFile();

        assertEquals("segreteria.università", Configurazione.carica(file).getUtenteSmtp());
    }

    /**
     * @brief UTC16.16 Test Configurazione – File UTF-8 che inizia con il carattere BOM.
     *
     * @par Test items
     * class Configurazione: carica, getUrlDatabase; class Dialoghi: toString
     * @par Input
     * file completo preceduto dal BOM, con `db.url` sulla prima riga.
     * @par Oracle
     * getUrlDatabase() restituisce il valore scritto.
     */
    @Test
    public void testCaricaFileConBom() throws IOException {
        StringBuilder testo = new StringBuilder("﻿");
        for (Map.Entry<String, String> voce : valori.entrySet()) {
            testo.append(voce.getKey()).append('=').append(voce.getValue()).append('\n');
        }
        Files.write(file, testo.toString().getBytes(StandardCharsets.UTF_8));

        assertEquals("jdbc:postgresql://localhost:5432/isitfree",
                Configurazione.carica(file).getUrlDatabase());
    }

    /**
     * @brief UTC16.17 Test Configurazione – Chiavi in più rispetto a quelle richieste.
     *
     * @par Test items
     * class Configurazione: carica, getMittente
     * @par Input
     * file completo con la chiave aggiuntiva `test.destinatario`.
     * @par Oracle
     * la lettura riesce e la chiave in più è ignorata.
     */
    @Test
    public void testCaricaChiaviInPiu() throws IOException {
        valori.put("test.destinatario", "docente@example.org");
        scriviFile();

        assertEquals("segreteria@example.org", Configurazione.carica(file).getMittente());
    }

    /**
     * @brief UTC16.18 Test Configurazione – Il file letto non è modificato.
     *
     * @par Test items
     * class Configurazione: carica
     * @par Input
     * file completo.
     * @par Oracle
     * il contenuto del file dopo carica() è identico a quello di prima.
     */
    @Test
    public void testCaricaNonModificaIlFile() throws IOException {
        scriviFile();
        byte[] prima = Files.readAllBytes(file);

        Configurazione.carica(file);

        assertArrayEquals(prima, Files.readAllBytes(file));
    }
}
