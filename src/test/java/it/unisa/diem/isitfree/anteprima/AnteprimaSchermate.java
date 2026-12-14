/**
 * @file AnteprimaSchermate.java
 * @brief Definisce la classe AnteprimaSchermate, che salva le anteprime PNG delle schermate.
 * @author Martina Magliulo
 * @date 14 dicembre 2026
 * @version 1.3
 */
package it.unisa.diem.isitfree.anteprima;

import it.unisa.diem.isitfree.avvio.App;
import it.unisa.diem.isitfree.dominio.Archivio;
import it.unisa.diem.isitfree.dominio.Aula;
import it.unisa.diem.isitfree.dominio.Docente;
import it.unisa.diem.isitfree.dominio.Dotazione;
import it.unisa.diem.isitfree.dominio.Edificio;
import it.unisa.diem.isitfree.dominio.Prenotazione;
import it.unisa.diem.isitfree.dominio.Serie;
import it.unisa.diem.isitfree.dominio.Settimana;
import it.unisa.diem.isitfree.dominio.TipoAttivita;
import it.unisa.diem.isitfree.gui.AuleController;
import it.unisa.diem.isitfree.gui.AvvisoStrumentazioneController;
import it.unisa.diem.isitfree.gui.CalendarioController;
import it.unisa.diem.isitfree.gui.Dialoghi;
import it.unisa.diem.isitfree.gui.DisponibilitaController;
import it.unisa.diem.isitfree.gui.DocentiController;
import it.unisa.diem.isitfree.gui.FinestraPrincipaleController;
import it.unisa.diem.isitfree.gui.ModuloAulaController;
import it.unisa.diem.isitfree.gui.ModuloDocenteController;
import it.unisa.diem.isitfree.gui.ModuloPrenotazioneController;
import it.unisa.diem.isitfree.gui.PrenotazioniController;
import it.unisa.diem.isitfree.notifiche.AvvisoStrumentazione;
import it.unisa.diem.isitfree.notifiche.CompositoreMessaggi;
import it.unisa.diem.isitfree.notifiche.ServizioNotifiche;
import it.unisa.diem.isitfree.persistenza.PersistenzaException;
import it.unisa.diem.isitfree.servizi.CaricatoreArchivio;
import it.unisa.diem.isitfree.servizi.GestoreAule;
import it.unisa.diem.isitfree.servizi.GestoreDocenti;
import it.unisa.diem.isitfree.servizi.GestorePrenotazioni;
import it.unisa.diem.isitfree.supporto.DatiDiProva;
import it.unisa.diem.isitfree.supporto.DepositoAuleInMemoria;
import it.unisa.diem.isitfree.supporto.DepositoDocentiInMemoria;
import it.unisa.diem.isitfree.supporto.DepositoPrenotazioniInMemoria;
import it.unisa.diem.isitfree.supporto.PostaFinta;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javax.imageio.ImageIO;

/**
 * @brief Salva in `target/anteprime/` un'immagine PNG di ogni schermata e di ogni finestra modale.
 *
 * Serve a controllare l'aspetto dell'interfaccia grafica senza database e
 * senza server di posta. Apre la finestra principale a 1280×800 collegata a
 * gestori veri, costruiti da creaGestoriDemo() su depositi in memoria
 * precaricati e su una posta finta, e ripercorre i casi d'uso premendo gli
 * stessi comandi dell'Operatore: ogni schermata mostra quindi i messaggi e
 * gli errori prodotti dalla logica applicativa, non testi scritti qui.
 *
 * Le finestre modali sono fotografate alla loro misura e posate al centro
 * della finestra principale coperta dal velo, come le vede l'Operatore.
 *
 * Il momento attuale dei gestori è fissato alle 10:00 del giorno in cui si
 * esegue l'anteprima, così coincide con il giorno evidenziato dal calendario;
 * le prenotazioni di prova sono collocate nella settimana corrente e nelle
 * successive, in parte già trascorse.
 *
 * Non estende Application: avvia la classe interna Applicazione, così si
 * può eseguire con `java -cp ...` senza il lanciatore di JavaFX.
 *
 * @see FinestraPrincipaleController
 * @see Dialoghi
 * @see DatiDiProva
 */
public final class AnteprimaSchermate {

    /** @brief Cartella delle immagini prodotte. */
    private static final Path CARTELLA = Paths.get("target", "anteprime");

    /** @brief Estensione delle immagini prodotte. */
    private static final String ESTENSIONE = ".png";

    /** @brief File FXML della finestra principale. */
    private static final String FXML_FINESTRA = "/it/unisa/diem/isitfree/gui/FinestraPrincipale.fxml";

    /** @brief Nome del file di configurazione citato nell'errore di avvio. */
    private static final String FILE_CONFIGURAZIONE = "configurazione.properties";

    /** @brief Larghezza della finestra principale nelle anteprime. */
    private static final double LARGHEZZA = 1280;

    /** @brief Altezza della finestra principale nelle anteprime. */
    private static final double ALTEZZA = 800;

    /** @brief Attesa, in millisecondi, perché stile, impaginazione e operazioni in sottofondo terminino. */
    private static final long ATTESA = 700;

    /** @brief Tempo massimo, in secondi, per un'azione sul thread dell'interfaccia grafica. */
    private static final long LIMITE = 30;

    /** @brief Ora del momento attuale dei gestori. */
    private static final LocalTime ORA_DEMO = LocalTime.of(10, 0);

    /** @brief Fuso orario dell'orologio dei gestori. */
    private static final ZoneId FUSO = ZoneId.systemDefault();

    /** @brief Orologio fermo sul giorno corrente alle ORA_DEMO. */
    private static final Clock OROLOGIO =
            Clock.fixed(LocalDate.now().atTime(ORA_DEMO).atZone(FUSO).toInstant(), FUSO);

    /** @brief Giorno corrente secondo OROLOGIO. */
    private static final LocalDate OGGI = LocalDate.now(OROLOGIO);

    /** @brief Lunedì della settimana corrente. */
    private static final LocalDate LUNEDI = new Settimana(OGGI).getLunedi();

    /** @brief Selettore CSS del pulsante che conferma un'eliminazione. */
    private static final String PULSANTE_DISTRUTTIVO = ".bottone-distruttivo";

    /** @brief Docente il cui indirizzo la posta finta non raggiunge, per l'esito parziale. */
    private static final String EMAIL_NON_RAGGIUNTA = "alessandro.marino@unisa.it";

    /** @brief Dominio degli indirizzi e-mail dei docenti di prova. */
    private static final String DOMINIO = "@unisa.it";

    /** @brief Edifici registrati delle anteprime: gli stessi che schema.sql inserisce nel database. */
    private static final List<Edificio> EDIFICI = Arrays.asList(new Edificio("E1", 4, -1),
            new Edificio("E2", 3, -1), new Edificio("E3", 3, 0));

    /** @brief Tipi primitivi e loro classi involucro, per cercare i metodi da invocare. */
    private static final Map<Class<?>, Class<?>> INVOLUCRI = new HashMap<>();

    static {
        INVOLUCRI.put(boolean.class, Boolean.class);
        INVOLUCRI.put(int.class, Integer.class);
        INVOLUCRI.put(long.class, Long.class);
        INVOLUCRI.put(double.class, Double.class);
    }

    /** @brief Immagini salvate, in ordine. */
    private static final List<Path> SALVATE = new ArrayList<>();
    /** @brief Anteprime non riuscite, con il motivo. */
    private static final List<String> NON_RIUSCITE = new ArrayList<>();

    /** @brief Finestra principale. */
    private static Stage finestraPrincipale;
    /** @brief Controller della finestra principale mostrata. */
    private static FinestraPrincipaleController principale;
    /** @brief Gestori e posta collegati alla finestra mostrata. */
    private static GestoriDemo demo;

    /**
     * @brief Costruttore privato: la classe offre solo metodi statici.
     */
    private AnteprimaSchermate() {
    }

    /**
     * @brief Avvia JavaFX e produce le anteprime.
     *
     * @param[in] args Argomenti della riga di comando; non sono usati.
     */
    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");
        Application.launch(Applicazione.class, args);
    }

    // ============================================================== gestori

    /**
     * @brief Compone i gestori con i dati di prova: è l'unico punto da cambiare per altri dati.
     *
     * Aule e docenti sono quelli dei dati di esempio delle tavole; le
     * prenotazioni sono collocate attorno alla settimana corrente.
     *
     * @return I gestori collegati a depositi in memoria precaricati e alla posta finta.
     * @see Dati
     */
    static GestoriDemo creaGestoriDemo() {
        Dati dati = new Dati();
        return componi(dati.aule, dati.docenti, dati.prenotazioni);
    }

    /**
     * @brief Compone i gestori come App, ma su depositi in memoria e posta finta.
     *
     * @param[in] aule Aule da precaricare.
     * @param[in] docenti Docenti da precaricare.
     * @param[in] prenotazioni Prenotazioni da precaricare.
     * @return I gestori, con la posta finta usata dalle notifiche.
     */
    private static GestoriDemo componi(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) {
        DepositoAuleInMemoria depositoAule = new DepositoAuleInMemoria();
        DepositoDocentiInMemoria depositoDocenti = new DepositoDocentiInMemoria();
        DepositoPrenotazioniInMemoria depositoPrenotazioni = new DepositoPrenotazioniInMemoria();
        depositoAule.precarica(aule);
        depositoDocenti.precarica(docenti);
        depositoPrenotazioni.precarica(prenotazioni);
        PostaFinta posta = new PostaFinta();
        ServizioNotifiche notifiche = new ServizioNotifiche(posta, new CompositoreMessaggi(), OROLOGIO);
        try {
            Archivio archivio = new CaricatoreArchivio(depositoAule, depositoDocenti, depositoPrenotazioni)
                    .carica();
            return new GestoriDemo(new GestoreAule(archivio, EDIFICI, depositoAule, notifiche, OROLOGIO),
                    new GestoreDocenti(archivio, depositoDocenti),
                    new GestorePrenotazioni(archivio, depositoPrenotazioni, notifiche, OROLOGIO), posta);
        } catch (PersistenzaException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * @brief I tre gestori usati dalle anteprime e la posta finta delle loro notifiche.
     */
    static final class GestoriDemo {
        /** @brief Gestore delle aule. */
        private final GestoreAule aule;
        /** @brief Gestore dei docenti. */
        private final GestoreDocenti docenti;
        /** @brief Gestore delle prenotazioni. */
        private final GestorePrenotazioni prenotazioni;
        /** @brief Posta finta: registra le e-mail invece di spedirle. */
        private final PostaFinta posta;

        /**
         * @brief Raccoglie i gestori e la posta.
         *
         * @param[in] aule Gestore delle aule.
         * @param[in] docenti Gestore dei docenti.
         * @param[in] prenotazioni Gestore delle prenotazioni.
         * @param[in] posta Posta finta usata dalle notifiche.
         */
        GestoriDemo(GestoreAule aule, GestoreDocenti docenti, GestorePrenotazioni prenotazioni,
                PostaFinta posta) {
            this.aule = aule;
            this.docenti = docenti;
            this.prenotazioni = prenotazioni;
            this.posta = posta;
        }
    }

    /**
     * @brief Applicazione JavaFX che apre la finestra principale e avvia la regia delle anteprime.
     */
    public static class Applicazione extends Application {

        /**
         * @brief Prepara la cartella, apre la finestra con un archivio vuoto e avvia la regia.
         *
         * @param[in] finestra Finestra fornita da JavaFX.
         * @throws Exception se il file FXML non si carica o la cartella non si prepara.
         */
        @Override
        public void start(Stage finestra) throws Exception {
            Files.createDirectories(CARTELLA);
            try (DirectoryStream<Path> vecchie = Files.newDirectoryStream(CARTELLA, "*" + ESTENSIONE)) {
                for (Path vecchia : vecchie) {
                    Files.delete(vecchia);
                }
            }
            finestra.initStyle(StageStyle.UNDECORATED);
            finestra.setX(0);
            finestra.setY(0);
            finestraPrincipale = finestra;
            List<Aula> nessunaAula = Collections.emptyList();
            List<Docente> nessunDocente = Collections.emptyList();
            List<Prenotazione> nessunaPrenotazione = Collections.emptyList();
            apriFinestra(componi(nessunaAula, nessunDocente, nessunaPrenotazione));
            finestra.show();
            Thread regista = new Thread(AnteprimaSchermate::regia, "anteprime");
            regista.setDaemon(true);
            regista.start();
        }
    }

    /**
     * @brief Carica la finestra principale nella finestra delle anteprime e la collega ai gestori.
     *
     * @param[in] gestori Gestori da passare ad avvia().
     * @throws IOException se il file FXML non si carica.
     */
    private static void apriFinestra(GestoriDemo gestori) throws IOException {
        FXMLLoader caricatore = new FXMLLoader(AnteprimaSchermate.class.getResource(FXML_FINESTRA));
        Parent radice = caricatore.load();
        principale = caricatore.getController();
        finestraPrincipale.setScene(new Scene(radice, LARGHEZZA, ALTEZZA));
        principale.avvia(gestori.aule, gestori.docenti, gestori.prenotazioni);
        demo = gestori;
    }

    // ================================================================ regia

    /**
     * @brief Esegue in ordine tutte le anteprime, poi chiude l'applicazione.
     */
    private static void regia() {
        try {
            pausa();
            statiVuoti();
            fx(() -> apriFinestra(creaGestoriDemo()));
            pausa();
            sezioni();
            moduliAule();
            moduliDocenti();
            moduliPrenotazioni();
            operazioniRegistrate();
            passo("36-errore-avvio", () -> {
                String testo = campoStatico(App.class, "CONFIGURAZIONE_ASSENTE");
                fx(() -> principale.mostraErroreAvvio(String.format(testo, FILE_CONFIGURAZIONE,
                        Paths.get("").toAbsolutePath(), FILE_CONFIGURAZIONE)));
                pausa();
                salva("36-errore-avvio");
            });
        } catch (RuntimeException e) {
            NON_RIUSCITE.add("regia: " + e);
            e.printStackTrace();
        } finally {
            for (Path percorso : SALVATE) {
                System.out.println("Salvata: " + percorso.toAbsolutePath());
            }
            for (String errore : NON_RIUSCITE) {
                System.out.println("NON RIUSCITA: " + errore);
            }
            Platform.runLater(Platform::exit);
        }
    }

    /**
     * @brief Le tre sezioni e il calendario con l'archivio vuoto.
     */
    private static void statiVuoti() {
        passo("01-aule-vuota", () -> salva("01-aule-vuota"));
        passo("02-docenti-vuota", () -> {
            fx(principale::mostraDocenti);
            pausa();
            salva("02-docenti-vuota");
        });
        passo("03-prenotazioni-vuota", () -> {
            fx(principale::mostraPrenotazioni);
            pausa();
            salva("03-prenotazioni-vuota");
        });
        passo("04-calendario-vuoto", () -> {
            fx(() -> vista(true));
            pausa();
            salva("04-calendario-vuoto");
            fx(() -> vista(false));
        });
    }

    /**
     * @brief Elenchi con i dati, filtri, ricerca senza risultati, calendario e menu compresso.
     */
    private static void sezioni() {
        passo("05-aule-elenco", () -> {
            fx(() -> {
                principale.mostraAule();
                seleziona(tabella(aule()), aula("E1-102"));
            });
            pausa();
            salva("05-aule-elenco");
        });
        passo("06-aule-filtri", () -> {
            fx(() -> {
                AuleController aule = aule();
                ComboBox<String> edificio = campo(aule, "edificio");
                edificio.setValue("E1");
                Map<Dotazione, CheckBox> caselle = campo(aule, "caselleDotazioni");
                caselle.get(Dotazione.PROIETTORE).setSelected(true);
                invoca(aule, "onApriFiltri");
            });
            pausa();
            salva("06-aule-filtri");
            fx(() -> {
                invoca(aule(), "onChiudiFiltri");
                invoca(aule(), "onAzzeraTutto");
            });
        });
        passo("07-aule-ricerca-senza-risultati", () -> {
            fx(() -> {
                scrivi(aule(), "nome", "Auditorium");
                scrivi(aule(), "capienza", "dieci");
            });
            pausa();
            salva("07-aule-ricerca-senza-risultati");
            fx(() -> invoca(aule(), "onAzzeraTutto"));
        });
        passo("08-docenti-elenco", () -> {
            fx(() -> {
                principale.mostraDocenti();
                seleziona(tabella(docenti()), docente("mario.rossi" + DOMINIO));
            });
            pausa();
            salva("08-docenti-elenco");
        });
        passo("09-prenotazioni-tabella", () -> {
            fx(() -> {
                principale.mostraPrenotazioni();
                seleziona(tabella(prenotazioni()), prenotazione("E1-102", LUNEDI.plusDays(1), "10:00"));
            });
            pausa();
            salva("09-prenotazioni-tabella");
        });
        passo("10-prenotazioni-calendario", () -> {
            fx(() -> vista(true));
            pausa();
            fx(() -> {
                CalendarioController calendario = campo(prenotazioni(), "calendario");
                TableView<Prenotazione> elenco = tabella(prenotazioni());
                imposta(calendario, "selezionata",
                        trova(elenco.getItems(), prenotazione("E1-102", LUNEDI.plusDays(1), "10:00")));
                invoca(calendario, "ridisegna");
                invoca(prenotazioni(), "aggiornaSelezione");
            });
            pausa();
            salva("10-prenotazioni-calendario");
            fx(() -> vista(false));
        });
        passo("11-menu-compresso", () -> {
            fx(() -> {
                principale.mostraAule();
                invoca(principale, "onComprimiMenu");
            });
            pausa();
            salva("11-menu-compresso");
            fx(() -> invoca(principale, "onComprimiMenu"));
        });
    }

    /**
     * @brief Modulo dell'aula (vuoto, con errori, codice o nome già presenti, edificio scelto, in modifica) ed eliminazione (conferma e blocco).
     */
    private static void moduliAule() {
        passo("12-modulo-aula-nuova", () -> {
            apri(aule()::onAggiungi);
            salvaModale("12-modulo-aula-nuova");
        });
        passo("13-modulo-aula-errori", () -> {
            apri(aule()::onAggiungi);
            fx(() -> {
                ModuloAulaController modulo = campo(aule(), "modulo");
                compilaAula(modulo, "E1-104", "", "E1", "1", "zero");
                modulo.onConferma();
            });
            salvaModale("13-modulo-aula-errori");
        });
        passo("14-modulo-aula-codice-presente", () -> {
            apri(aule()::onAggiungi);
            fx(() -> {
                ModuloAulaController modulo = campo(aule(), "modulo");
                compilaAula(modulo, "E1-101", "Aula 7", "E1", "1", "60", Dotazione.PROIETTORE);
                modulo.onConferma();
            });
            salvaModale("14-modulo-aula-codice-presente");
        });
        passo("37-modulo-aula-nome-presente", () -> {
            apri(aule()::onAggiungi);
            fx(() -> {
                ModuloAulaController modulo = campo(aule(), "modulo");
                compilaAula(modulo, "e1-103", "aula 5", "E1", "1", "80", Dotazione.PROIETTORE);
                modulo.onConferma();
            });
            salvaModale("37-modulo-aula-nome-presente");
        });
        passo("38-modulo-aula-edificio-scelto", () -> {
            apri(aule()::onAggiungi);
            fx(() -> {
                ModuloAulaController modulo = campo(aule(), "modulo");
                scrivi(modulo, "codice", "e2");
                scrivi(modulo, "nome", "laboratorio di reti");
                ComboBox<Edificio> edificio = campo(modulo, "edificio");
                edificio.setValue(edificio.getItems().get(1));
            });
            salvaModale("38-modulo-aula-edificio-scelto");
        });
        passo("15-modulo-aula-modifica", () -> {
            fx(() -> seleziona(tabella(aule()), aula("E1-101")));
            apri(aule()::onModifica);
            salvaModale("15-modulo-aula-modifica");
        });
        passo("16-elimina-aula-conferma", () -> {
            fx(() -> seleziona(tabella(aule()), aula("E1-201")));
            apri(aule()::onElimina);
            salvaModale("16-elimina-aula-conferma");
        });
        passo("17-elimina-aula-blocco", () -> {
            fx(() -> seleziona(tabella(aule()), aula("E1-101")));
            apri(aule()::onElimina);
            salvaModale("17-elimina-aula-blocco");
        });
    }

    /**
     * @brief Modulo del docente (vuoto e con errore) e blocco dell'eliminazione.
     */
    private static void moduliDocenti() {
        passo("18-modulo-docente-nuovo", () -> {
            fx(principale::mostraDocenti);
            apri(docenti()::onAggiungi);
            salvaModale("18-modulo-docente-nuovo");
        });
        passo("19-modulo-docente-errore", () -> {
            apri(docenti()::onAggiungi);
            fx(() -> {
                ModuloDocenteController modulo = campo(docenti(), "modulo");
                scrivi(modulo, "email", "mario.rossi@");
                scrivi(modulo, "cognome", "Rossi");
                scrivi(modulo, "nome", "Mario");
                modulo.onConferma();
            });
            salvaModale("19-modulo-docente-errore");
        });
        passo("20-elimina-docente-blocco", () -> {
            fx(() -> seleziona(tabella(docenti()), docente("mario.rossi" + DOMINIO)));
            apri(docenti()::onElimina);
            salvaModale("20-elimina-docente-blocco");
        });
    }

    /**
     * @brief Modulo della prenotazione, aule disponibili, ambito di cancellazione e indicatore di invio.
     */
    private static void moduliPrenotazioni() {
        passo("21-modulo-prenotazione-serie", () -> {
            fx(principale::mostraPrenotazioni);
            apri(prenotazioni()::onAggiungi);
            fx(() -> compilaPrenotazione("E1-102", "sara.conti", TipoAttivita.LEZIONE,
                    "Programmazione ad oggetti", LUNEDI.plusWeeks(1).plusDays(3), "11:00", "13:00",
                    LUNEDI.plusWeeks(8).plusDays(3)));
            salvaModale("21-modulo-prenotazione-serie");
        });
        passo("22-modulo-prenotazione-conflitto", () -> {
            apri(prenotazioni()::onAggiungi);
            fx(() -> {
                compilaPrenotazione("E1-101", "paolo.bianchi", TipoAttivita.LEZIONE,
                        "Fisica II – recupero", LUNEDI.plusWeeks(1), "09:00", "11:00", null);
                moduloPrenotazione().onConferma();
            });
            salvaModale("22-modulo-prenotazione-conflitto");
        });
        passo("23-modulo-prenotazione-errori", () -> {
            apri(prenotazioni()::onAggiungi);
            fx(() -> {
                compilaPrenotazione("E1-101", "mario.rossi", TipoAttivita.LEZIONE, "", null, "11:00", "09:00",
                        null);
                ModuloPrenotazioneController modulo = moduloPrenotazione();
                ((DatePicker) campo(modulo, "data")).getEditor().setText("31/02/2026");
                modulo.onConferma();
            });
            salvaModale("23-modulo-prenotazione-errori");
        });
        passo("24-modulo-prenotazione-data-trascorsa", () -> {
            apri(prenotazioni()::onAggiungi);
            fx(() -> {
                compilaPrenotazione("E1-102", "stefano.ferrara", TipoAttivita.LEZIONE, "Fisica I",
                        OGGI.minusDays(1), "09:00", "11:00", null);
                moduloPrenotazione().onConferma();
            });
            salvaModale("24-modulo-prenotazione-data-trascorsa");
        });
        passo("25-modulo-prenotazione-modifica", () -> {
            fx(() -> seleziona(tabella(prenotazioni()), prenotazione("E1-101", LUNEDI.plusWeeks(1), "09:00")));
            apri(prenotazioni()::onModifica);
            salvaModale("25-modulo-prenotazione-modifica");
        });
        passo("26-prenotazione-non-modificabile", () -> {
            fx(() -> seleziona(tabella(prenotazioni()), prenotazione("E1-101", LUNEDI, "09:00")));
            apri(prenotazioni()::onModifica);
            salvaModale("26-prenotazione-non-modificabile");
        });
        passo("27-aule-disponibili", () -> {
            apri(prenotazioni()::onCercaDisponibilita);
            fx(() -> cercaDisponibili("60"));
            salvaModale("27-aule-disponibili");
        });
        passo("28-aule-disponibili-nessuna", () -> {
            apri(prenotazioni()::onCercaDisponibilita);
            fx(() -> cercaDisponibili("400"));
            salvaModale("28-aule-disponibili-nessuna");
        });
        passo("29-ambito-cancellazione", () -> {
            fx(() -> seleziona(tabella(prenotazioni()), prenotazione("E1-101", LUNEDI.plusWeeks(1), "09:00")));
            apri(prenotazioni()::onElimina);
            salvaModale("29-ambito-cancellazione");
        });
        passo("30-invio-in-corso", () -> {
            fx(() -> invocaStatico(Dialoghi.class, "avvisoInvioInCorso",
                    Collections.singletonList("mario.rossi" + DOMINIO)));
            pausa();
            salva("30-invio-in-corso");
            fx(AnteprimaSchermate::togliAvvisi);
        });
    }

    /**
     * @brief Operazioni che cambiano l'archivio: avvisi di strumentazione, inserimenti, cancellazioni con esito dell'invio.
     *
     * Sono eseguite per ultime perché cambiano i dati mostrati dalle altre anteprime.
     */
    private static void operazioniRegistrate() {
        passo("31-avviso-strumentazione", () -> {
            final AtomicReference<AvvisoStrumentazione> avviso = new AtomicReference<>();
            fx(() -> {
                principale.mostraAule();
                TableView<Aula> elenco = tabella(aule());
                Aula magna = trova(elenco.getItems(), aula("E2-001"));
                avviso.set(demo.aule.modifica(magna, magna.getNome(), magna.getEdificio(), magna.getPiano(),
                        magna.getCapienza(), EnumSet.of(Dotazione.PRESE_ELETTRICHE)).getAvvisoPerdita().get());
                aule().aggiornaElenco();
            });
            ModuloAulaController modulo = campo(aule(), "modulo");
            final AvvisoStrumentazioneController domanda = campo(modulo, "avvisoController");
            apri(() -> domanda.chiedi(avviso.get()));
            salvaModale("31-avviso-strumentazione");
        });
        passo("32-aula-aggiunta", () -> {
            apri(aule()::onAggiungi);
            fx(() -> {
                ModuloAulaController modulo = campo(aule(), "modulo");
                compilaAula(modulo, "E3-210", "Aula 14", "E3", "2", "60", Dotazione.PROIETTORE,
                        Dotazione.PRESE_ELETTRICHE);
                modulo.onConferma();
            });
            pausa();
            salva("32-aula-aggiunta");
            fx(AnteprimaSchermate::togliAvvisi);
        });
        passo("33-elimina-prenotazione", () -> {
            fx(() -> {
                principale.mostraPrenotazioni();
                demo.posta.fallisciPer(EMAIL_NON_RAGGIUNTA);
                seleziona(tabella(prenotazioni()), prenotazione("E1-101", LUNEDI.plusDays(8), "14:00"));
            });
            apri(prenotazioni()::onElimina);
            salvaModale("33-elimina-prenotazione", false);
            fx(() -> ((Button) modaleInCima().getScene().getRoot().lookup(PULSANTE_DISTRUTTIVO)).fire());
            // l'esito arriva in un avviso in basso a destra, dopo l'invio in sottofondo
            pausa();
            pausa();
            salva("34-esito-invio-parziale");
            fx(AnteprimaSchermate::togliAvvisi);
        });
        passo("35-prenotazione-aggiunta", () -> {
            apri(prenotazioni()::onAggiungi);
            fx(() -> {
                compilaPrenotazione("E1-102", "stefano.ferrara", TipoAttivita.LEZIONE,
                        "Fisica I – esercitazione", LUNEDI.plusWeeks(1).plusDays(2), "14:00", "16:00", null);
                moduloPrenotazione().onConferma();
            });
            pausa();
            pausa();
            salva("35-prenotazione-aggiunta");
            fx(AnteprimaSchermate::togliAvvisi);
        });
        passo("39-avviso-nuova-strumentazione", () -> {
            fx(() -> {
                principale.mostraAule();
                seleziona(tabella(aule()), aula("E1-101"));
            });
            apri(aule()::onModifica);
            fx(() -> {
                ModuloAulaController modulo = campo(aule(), "modulo");
                Map<Dotazione, CheckBox> caselle = campo(modulo, "caselle");
                caselle.get(Dotazione.LAVAGNA_INTERATTIVA).setSelected(true);
                modulo.onConferma();
            });
            pausa();
            salvaModale("39-avviso-nuova-strumentazione", false);
            fx(() -> ((Button) modaleInCima().getScene().getRoot().lookup(".bottone-primario")).fire());
            pausa();
            pausa();
            salva("39b-nuova-strumentazione-inviata");
            fx(AnteprimaSchermate::togliAvvisi);
        });
        passo("40-docente-eliminato", () -> {
            fx(() -> {
                principale.mostraDocenti();
                seleziona(tabella(docenti()), docente("mario.rossi" + DOMINIO));
            });
            apri(docenti()::onElimina);
            fx(() -> ((Button) modaleInCima().getScene().getRoot().lookup(PULSANTE_DISTRUTTIVO)).fire());
            pausa();
            pausa();
            salvaModale("40a-conferma-docente-senza-prenotazioni", false);
            fx(() -> ((Button) modaleInCima().getScene().getRoot().lookup(PULSANTE_DISTRUTTIVO)).fire());
            pausa();
            salva("40-docente-eliminato");
            fx(AnteprimaSchermate::togliAvvisi);
        });
    }

    // ======================================================= comandi sulle viste

    /**
     * @brief Restituisce il controller della sezione Aule.
     *
     * @return Il controller.
     */
    private static AuleController aule() {
        return campo(principale, "auleController");
    }

    /**
     * @brief Restituisce il controller della sezione Docenti.
     *
     * @return Il controller.
     */
    private static DocentiController docenti() {
        return campo(principale, "docentiController");
    }

    /**
     * @brief Restituisce il controller della sezione Prenotazioni.
     *
     * @return Il controller.
     */
    private static PrenotazioniController prenotazioni() {
        return campo(principale, "prenotazioniController");
    }

    /**
     * @brief Restituisce il modulo della prenotazione collegato alla sezione Prenotazioni.
     *
     * @return Il controller del modulo.
     */
    private static ModuloPrenotazioneController moduloPrenotazione() {
        return campo(prenotazioni(), "modulo");
    }

    /**
     * @brief Restituisce la tabella di un controller.
     *
     * @tparam T Tipo delle righe.
     * @param[in] controller Controller con un campo `tabella`.
     * @return La tabella.
     */
    private static <T> TableView<T> tabella(Object controller) {
        return campo(controller, "tabella");
    }

    /**
     * @brief Passa dalla vista tabellare al calendario della sezione Prenotazioni, o viceversa.
     *
     * @param[in] calendario `true` per il calendario.
     */
    private static void vista(boolean calendario) {
        ToggleButton pulsante = campo(prenotazioni(), calendario ? "vistaCalendario" : "vistaTabella");
        pulsante.setSelected(true);
        invoca(prenotazioni(), "onCambiaVista");
    }

    /**
     * @brief Seleziona la prima riga di una tabella che soddisfa il criterio.
     *
     * @tparam T Tipo delle righe.
     * @param[in] tabella Tabella.
     * @param[in] criterio Criterio di scelta.
     */
    private static <T> void seleziona(TableView<T> tabella, Predicate<T> criterio) {
        tabella.getSelectionModel().select(trova(tabella.getItems(), criterio));
    }

    /**
     * @brief Restituisce il primo elemento di una lista che soddisfa il criterio.
     *
     * @tparam T Tipo degli elementi.
     * @param[in] elementi Elementi, anche `null`.
     * @param[in] criterio Criterio di scelta.
     * @return L'elemento trovato.
     */
    private static <T> T trova(List<T> elementi, Predicate<T> criterio) {
        for (T elemento : elementi) {
            if (elemento != null && criterio.test(elemento)) {
                return elemento;
            }
        }
        throw new IllegalArgumentException("elemento non trovato");
    }

    /**
     * @brief Criterio che riconosce un'aula dal codice.
     *
     * @param[in] codice Codice.
     * @return Il criterio.
     */
    private static Predicate<Aula> aula(final String codice) {
        return aula -> aula.getCodice().equals(codice);
    }

    /**
     * @brief Criterio che riconosce un docente dall'e-mail.
     *
     * @param[in] email E-mail.
     * @return Il criterio.
     */
    private static Predicate<Docente> docente(final String email) {
        return docente -> docente.getEmail().equals(email);
    }

    /**
     * @brief Criterio che riconosce una prenotazione da aula, data e ora di inizio.
     *
     * @param[in] codice Codice dell'aula.
     * @param[in] data Data.
     * @param[in] inizio Ora di inizio nel formato "hh:mm".
     * @return Il criterio.
     */
    private static Predicate<Prenotazione> prenotazione(final String codice, final LocalDate data,
            final String inizio) {
        final LocalTime ora = LocalTime.parse(inizio);
        return p -> p.getAula().getCodice().equals(codice) && p.getIntervallo().getData().equals(data)
                && p.getIntervallo().getOraInizio().equals(ora);
    }

    /**
     * @brief Scrive in un campo di testo privato di un controller.
     *
     * Per un elenco modificabile (gli orari) scrive nel suo campo di testo,
     * come farebbe l'Operatore.
     *
     * @param[in] controller Controller.
     * @param[in] nome Nome del campo.
     * @param[in] testo Testo da scrivere.
     */
    private static void scrivi(Object controller, String nome, String testo) {
        Object campo = campo(controller, nome);
        if (campo instanceof ComboBox) {
            ((ComboBox<?>) campo).getEditor().setText(testo);
        } else {
            ((TextInputControl) campo).setText(testo);
        }
    }

    /**
     * @brief Compila il modulo dell'aula.
     *
     * @param[in] modulo Controller del modulo, già aperto.
     * @param[in] codice Codice.
     * @param[in] nome Nome.
     * @param[in] edificio Codice dell'edificio da scegliere nell'elenco.
     * @param[in] piano Piano da scegliere nell'elenco.
     * @param[in] capienza Capienza, come la scrive l'Operatore.
     * @param[in] dotazioni Strumentazione da spuntare.
     */
    private static void compilaAula(ModuloAulaController modulo, String codice, String nome, String edificio,
            String piano, String capienza, Dotazione... dotazioni) {
        scrivi(modulo, "codice", codice);
        scrivi(modulo, "nome", nome);
        ComboBox<Edificio> sceltaEdificio = campo(modulo, "edificio");
        sceltaEdificio.setValue(trova(sceltaEdificio.getItems(), e -> e.getCodice().equals(edificio)));
        ComboBox<Integer> sceltaPiano = campo(modulo, "piano");
        sceltaPiano.setValue(Integer.valueOf(piano));
        scrivi(modulo, "capienza", capienza);
        Map<Dotazione, CheckBox> caselle = campo(modulo, "caselle");
        for (Dotazione dotazione : dotazioni) {
            caselle.get(dotazione).setSelected(true);
        }
    }

    /**
     * @brief Compila il modulo della prenotazione, già aperto.
     *
     * @param[in] codice Codice dell'aula.
     * @param[in] utente Parte dell'e-mail del docente prima di DOMINIO.
     * @param[in] tipo Tipo di attività.
     * @param[in] denominazione Denominazione.
     * @param[in] data Data, oppure `null` per lasciarla vuota.
     * @param[in] inizio Ora di inizio, come la scrive l'Operatore.
     * @param[in] fine Ora di fine, come la scrive l'Operatore.
     * @param[in] termine Data di termine della ricorrenza, oppure `null` per una prenotazione singola.
     */
    private static void compilaPrenotazione(String codice, String utente, TipoAttivita tipo,
            String denominazione, LocalDate data, String inizio, String fine, LocalDate termine) {
        ModuloPrenotazioneController modulo = moduloPrenotazione();
        ComboBox<Aula> aula = campo(modulo, "aula");
        aula.setValue(trova(aula.getItems(), aula(codice)));
        ComboBox<Docente> docente = campo(modulo, "docente");
        docente.setValue(trova(docente.getItems(), docente(utente + DOMINIO)));
        ComboBox<TipoAttivita> scelta = campo(modulo, "tipo");
        scelta.setValue(tipo);
        scrivi(modulo, "denominazione", denominazione);
        ((DatePicker) campo(modulo, "data")).setValue(data);
        scrivi(modulo, "oraInizio", inizio);
        scrivi(modulo, "oraFine", fine);
        ((CheckBox) campo(modulo, "ricorrente")).setSelected(termine != null);
        if (termine != null) {
            ((DatePicker) campo(modulo, "dataTermine")).setValue(termine);
        }
    }

    /**
     * @brief Cerca le aule libere martedì prossimo dalle 14 alle 16 con proiettore, a ricerca già aperta.
     *
     * @param[in] capienza Capienza minima, come la scrive l'Operatore.
     */
    private static void cercaDisponibili(String capienza) {
        DisponibilitaController disponibilita = campo(prenotazioni(), "disponibilita");
        ((DatePicker) campo(disponibilita, "data")).setValue(LUNEDI.plusDays(8));
        scrivi(disponibilita, "oraInizio", "14:00");
        scrivi(disponibilita, "oraFine", "16:00");
        scrivi(disponibilita, "capienza", capienza);
        Map<Dotazione, CheckBox> caselle = campo(disponibilita, "caselle");
        caselle.get(Dotazione.PROIETTORE).setSelected(true);
        disponibilita.onCerca();
        TableView<Aula> risultati = campo(disponibilita, "risultati");
        if (risultati.getItems().size() > 1) {
            risultati.getSelectionModel().select(1);
        }
    }

    /**
     * @brief Toglie gli avvisi temporanei ancora visibili.
     */
    private static void togliAvvisi() {
        VBox strato = campoStatico(Dialoghi.class, "stratoAvvisi");
        if (strato != null) {
            strato.getChildren().clear();
        }
    }

    // ======================================================= passi e immagini

    /**
     * @brief Esegue un'anteprima; se non riesce, registra il motivo, chiude i modali e prosegue.
     *
     * @param[in] nome Nome dell'anteprima.
     * @param[in] passo Azioni dell'anteprima.
     */
    private static void passo(String nome, Azione passo) {
        try {
            passo.esegui();
        } catch (Exception | Error e) {
            NON_RIUSCITE.add(nome + ": " + e);
            e.printStackTrace();
            try {
                fx(AnteprimaSchermate::chiudiModali);
                pausa();
            } catch (Exception | Error ignorata) {
                NON_RIUSCITE.add(nome + " (chiusura): " + ignorata);
            }
        }
    }

    /**
     * @brief Esegue un comando senza attenderne la fine, poi lascia il tempo di disegnare.
     *
     * Serve per i comandi che aprono una finestra modale: il comando blocca il
     * thread dell'interfaccia grafica in un ciclo di eventi annidato finché la
     * finestra è aperta, e le azioni successive eseguite con fx() girano
     * dentro quel ciclo.
     *
     * @param[in] azione Comando da eseguire.
     */
    private static void apri(final Azione azione) {
        Platform.runLater(() -> {
            try {
                azione.esegui();
            } catch (Exception | Error e) {
                NON_RIUSCITE.add("comando: " + e);
                e.printStackTrace();
            }
        });
        pausa();
    }

    /**
     * @brief Esegue un'azione sul thread dell'interfaccia grafica e ne attende la fine.
     *
     * @param[in] azione Azione da eseguire.
     */
    private static void fx(final Azione azione) {
        final CountDownLatch fatto = new CountDownLatch(1);
        final AtomicReference<Throwable> errore = new AtomicReference<>();
        Platform.runLater(() -> {
            try {
                azione.esegui();
            } catch (Exception | Error e) {
                errore.set(e);
            } finally {
                fatto.countDown();
            }
        });
        try {
            if (!fatto.await(LIMITE, TimeUnit.SECONDS)) {
                throw new IllegalStateException("azione non terminata in tempo");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
        if (errore.get() != null) {
            throw new IllegalStateException(errore.get());
        }
    }

    /**
     * @brief Attende che stile, impaginazione e operazioni in sottofondo terminino.
     */
    private static void pausa() {
        try {
            Thread.sleep(ATTESA);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * @brief Fotografa la finestra principale e salva l'immagine.
     *
     * @param[in] nome Nome del file, senza estensione.
     */
    private static void salva(final String nome) {
        fx(() -> salvaImmagine(nome, converti(finestraPrincipale.getScene().snapshot(null))));
    }

    /**
     * @brief Fotografa la finestra modale in cima, la posa sulla finestra principale e la chiude.
     *
     * @param[in] nome Nome del file, senza estensione.
     */
    private static void salvaModale(String nome) {
        salvaModale(nome, true);
    }

    /**
     * @brief Fotografa la finestra modale in cima e la posa al centro della finestra principale.
     *
     * @param[in] nome Nome del file, senza estensione.
     * @param[in] chiudi `true` per chiudere la finestra dopo la foto, come con Esc.
     */
    private static void salvaModale(final String nome, final boolean chiudi) {
        pausa();
        fx(() -> {
            Stage modale = modaleInCima();
            BufferedImage sfondo = converti(finestraPrincipale.getScene().snapshot(null));
            BufferedImage sopra = converti(modale.getScene().snapshot(null));
            BufferedImage composta = new BufferedImage(sfondo.getWidth(), sfondo.getHeight(),
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D grafica = composta.createGraphics();
            grafica.drawImage(sfondo, 0, 0, null);
            grafica.drawImage(sopra, (sfondo.getWidth() - sopra.getWidth()) / 2,
                    (sfondo.getHeight() - sopra.getHeight()) / 2, null);
            grafica.dispose();
            salvaImmagine(nome, composta);
            if (chiudi) {
                modale.close();
            }
        });
        if (chiudi) {
            pausa();
        }
    }

    /**
     * @brief Restituisce la finestra modale aperta più di recente.
     *
     * @return La finestra modale in cima.
     */
    private static Stage modaleInCima() {
        Deque<Stage> finestre = campoStatico(Dialoghi.class, "FINESTRE");
        for (Stage finestra : finestre) {
            if (finestra != finestraPrincipale && finestra.isShowing()) {
                return finestra;
            }
        }
        throw new IllegalStateException("nessuna finestra modale aperta");
    }

    /**
     * @brief Chiude tutte le finestre modali aperte.
     */
    private static void chiudiModali() {
        Deque<Stage> finestre = campoStatico(Dialoghi.class, "FINESTRE");
        for (Stage finestra : new ArrayList<>(finestre)) {
            if (finestra != finestraPrincipale) {
                finestra.close();
            }
        }
    }

    /**
     * @brief Converte un'immagine JavaFX in un'immagine AWT, pixel per pixel.
     *
     * @param[in] immagine Immagine da convertire.
     * @return L'immagine AWT con trasparenza.
     */
    private static BufferedImage converti(Image immagine) {
        int larghezza = (int) immagine.getWidth();
        int altezza = (int) immagine.getHeight();
        int[] pixel = new int[larghezza * altezza];
        immagine.getPixelReader().getPixels(0, 0, larghezza, altezza, PixelFormat.getIntArgbInstance(),
                pixel, 0, larghezza);
        BufferedImage risultato = new BufferedImage(larghezza, altezza, BufferedImage.TYPE_INT_ARGB);
        risultato.setRGB(0, 0, larghezza, altezza, pixel, 0, larghezza);
        return risultato;
    }

    /**
     * @brief Scrive un'immagine PNG nella cartella delle anteprime.
     *
     * @param[in] nome Nome del file, senza estensione.
     * @param[in] immagine Immagine da scrivere.
     * @throws IOException se il file non si può scrivere.
     */
    private static void salvaImmagine(String nome, BufferedImage immagine) throws IOException {
        Path percorso = CARTELLA.resolve(nome + ESTENSIONE);
        ImageIO.write(immagine, "png", percorso.toFile());
        SALVATE.add(percorso);
    }

    // ============================================================ riflessione

    /**
     * @brief Legge un campo, anche privato, di un oggetto.
     *
     * @tparam T Tipo del campo.
     * @param[in] oggetto Oggetto.
     * @param[in] nome Nome del campo.
     * @return Il valore del campo.
     */
    @SuppressWarnings("unchecked")
    private static <T> T campo(Object oggetto, String nome) {
        try {
            return (T) trovaCampo(oggetto.getClass(), nome).get(oggetto);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * @brief Legge un campo statico, anche privato, di una classe.
     *
     * @tparam T Tipo del campo.
     * @param[in] classe Classe.
     * @param[in] nome Nome del campo.
     * @return Il valore del campo.
     */
    @SuppressWarnings("unchecked")
    private static <T> T campoStatico(Class<?> classe, String nome) {
        try {
            return (T) trovaCampo(classe, nome).get(null);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * @brief Scrive un campo, anche privato, di un oggetto.
     *
     * @param[in,out] oggetto Oggetto.
     * @param[in] nome Nome del campo.
     * @param[in] valore Nuovo valore.
     */
    private static void imposta(Object oggetto, String nome, Object valore) {
        try {
            trovaCampo(oggetto.getClass(), nome).set(oggetto, valore);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * @brief Cerca un campo in una classe e nelle sue superclassi e lo rende accessibile.
     *
     * @param[in] classe Classe da cui partire.
     * @param[in] nome Nome del campo.
     * @return Il campo.
     */
    private static Field trovaCampo(Class<?> classe, String nome) {
        for (Class<?> c = classe; c != null; c = c.getSuperclass()) {
            try {
                Field campo = c.getDeclaredField(nome);
                campo.setAccessible(true);
                return campo;
            } catch (NoSuchFieldException e) {
                continue;
            }
        }
        throw new IllegalArgumentException("campo non trovato: " + nome);
    }

    /**
     * @brief Invoca un metodo, anche privato, di un oggetto.
     *
     * @tparam T Tipo del risultato.
     * @param[in] oggetto Oggetto.
     * @param[in] nome Nome del metodo.
     * @param[in] argomenti Argomenti.
     * @return Il risultato del metodo.
     */
    @SuppressWarnings("unchecked")
    private static <T> T invoca(Object oggetto, String nome, Object... argomenti) {
        return (T) esegui(trovaMetodo(oggetto.getClass(), nome, argomenti), oggetto, argomenti);
    }

    /**
     * @brief Invoca un metodo statico, anche privato, di una classe.
     *
     * @tparam T Tipo del risultato.
     * @param[in] classe Classe.
     * @param[in] nome Nome del metodo.
     * @param[in] argomenti Argomenti.
     * @return Il risultato del metodo.
     */
    @SuppressWarnings("unchecked")
    private static <T> T invocaStatico(Class<?> classe, String nome, Object... argomenti) {
        return (T) esegui(trovaMetodo(classe, nome, argomenti), null, argomenti);
    }

    /**
     * @brief Esegue un metodo trovato per riflessione, rilanciando l'eccezione che solleva.
     *
     * @param[in] metodo Metodo.
     * @param[in] oggetto Oggetto, oppure `null` per un metodo statico.
     * @param[in] argomenti Argomenti.
     * @return Il risultato.
     */
    private static Object esegui(Method metodo, Object oggetto, Object[] argomenti) {
        try {
            return metodo.invoke(oggetto, argomenti);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException(metodo.getName() + ": " + e.getCause(), e.getCause());
        }
    }

    /**
     * @brief Cerca un metodo per nome e argomenti in una classe e nelle sue superclassi.
     *
     * @param[in] classe Classe da cui partire.
     * @param[in] nome Nome del metodo.
     * @param[in] argomenti Argomenti con cui sarà invocato.
     * @return Il metodo, reso accessibile.
     */
    private static Method trovaMetodo(Class<?> classe, String nome, Object[] argomenti) {
        for (Class<?> c = classe; c != null; c = c.getSuperclass()) {
            for (Method metodo : c.getDeclaredMethods()) {
                if (metodo.getName().equals(nome) && compatibili(metodo.getParameterTypes(), argomenti)) {
                    metodo.setAccessible(true);
                    return metodo;
                }
            }
        }
        throw new IllegalArgumentException("metodo non trovato: " + nome);
    }

    /**
     * @brief Dice se degli argomenti si possono passare a parametri dei tipi indicati.
     *
     * @param[in] tipi Tipi dei parametri.
     * @param[in] argomenti Argomenti.
     * @return `true` se numero e tipi sono compatibili.
     */
    private static boolean compatibili(Class<?>[] tipi, Object[] argomenti) {
        if (tipi.length != argomenti.length) {
            return false;
        }
        for (int i = 0; i < tipi.length; i++) {
            if (argomenti[i] == null) {
                if (tipi[i].isPrimitive()) {
                    return false;
                }
                continue;
            }
            Class<?> tipo = tipi[i].isPrimitive() ? INVOLUCRI.get(tipi[i]) : tipi[i];
            if (tipo == null || !tipo.isInstance(argomenti[i])) {
                return false;
            }
        }
        return true;
    }

    /**
     * @brief Azione che può sollevare eccezioni.
     */
    private interface Azione {
        /**
         * @brief Esegue l'azione.
         *
         * @throws Exception se l'azione non riesce.
         */
        void esegui() throws Exception;
    }

    // ============================================================ dati di prova

    /**
     * @brief Aule, docenti e prenotazioni di prova.
     *
     * Aule e docenti sono quelli dei dati di esempio delle tavole (12 aule,
     * 24 docenti); le aule E1-201 ed E2-S01 e i docenti Caruso, Fontana e
     * Rizzo non hanno prenotazioni, quindi si possono eliminare. Le
     * prenotazioni occupano la settimana corrente e le due successive e
     * comprendono una serie settimanale, attività sovrapposte e attività già
     * trascorse.
     */
    private static final class Dati {
        /** @brief Aule. */
        private final List<Aula> aule = new ArrayList<>();
        /** @brief Docenti. */
        private final List<Docente> docenti = new ArrayList<>();
        /** @brief Prenotazioni. */
        private final List<Prenotazione> prenotazioni = new ArrayList<>();

        /**
         * @brief Costruisce i dati di prova attorno alla settimana corrente.
         */
        Dati() {
            aula("E1-001", "Aula 1", "E1", 0, 120, Dotazione.PROIETTORE, Dotazione.IMPIANTO_AUDIO);
            aula("E1-002", "Aula 2", "E1", 0, 120, Dotazione.PROIETTORE, Dotazione.IMPIANTO_AUDIO);
            aula("E1-101", "Aula 5", "E1", 1, 80, Dotazione.PROIETTORE, Dotazione.PRESE_ELETTRICHE);
            aula("E1-102", "Aula 6", "E1", 1, 80, Dotazione.PROIETTORE);
            aula("E1-201", "Aula Seminari", "E1", 2, 40, Dotazione.PROIETTORE, Dotazione.LAVAGNA_INTERATTIVA);
            aula("E2-001", "Aula Magna", "E2", 0, 300, Dotazione.PROIETTORE, Dotazione.PRESE_ELETTRICHE,
                    Dotazione.IMPIANTO_AUDIO);
            aula("E2-010", "Laboratorio di Informatica 1", "E2", 0, 60, Dotazione.PROIETTORE,
                    Dotazione.PRESE_ELETTRICHE, Dotazione.COMPUTER);
            aula("E2-011", "Laboratorio di Informatica 2", "E2", 0, 48, Dotazione.PRESE_ELETTRICHE,
                    Dotazione.COMPUTER);
            aula("E2-104", "Laboratorio di Elettronica", "E2", 1, 30, Dotazione.PRESE_ELETTRICHE,
                    Dotazione.COMPUTER);
            aula("E2-S01", "Aula Studio", "E2", -1, 24, Dotazione.PRESE_ELETTRICHE);
            aula("E3-002", "Aula 9", "E3", 0, 150, Dotazione.PROIETTORE, Dotazione.LAVAGNA_INTERATTIVA,
                    Dotazione.IMPIANTO_AUDIO);
            aula("E3-105", "Aula 12", "E3", 1, 90);

            docente("Amato", "Chiara");
            docente("Barbieri", "Luca");
            docente("Bianchi", "Paolo");
            docente("Caruso", "Elena");
            docente("Colombo", "Marco");
            docente("Conti", "Sara");
            docenti.add(DatiDiProva.docente("roberto.damico" + DOMINIO, "Roberto", "D'Amico"));
            docenti.add(DatiDiProva.docente("anna.deluca" + DOMINIO, "Anna", "De Luca"));
            docente("Esposito", "Giulia");
            docente("Ferrara", "Stefano");
            docente("Fontana", "Laura");
            docente("Gallo", "Davide");
            docente("Greco", "Valentina");
            docente("Lombardi", "Matteo");
            docente("Mancini", "Federica");
            docente("Marino", "Alessandro");
            docente("Moretti", "Silvia");
            docente("Ricci", "Giovanni");
            docente("Rizzo", "Martina");
            docente("Romano", "Antonio");
            docente("Rossi", "Mario");
            docente("Russo", "Andrea");
            docente("Russo", "Francesca");
            docente("Santoro", "Giuseppe");

            Serie analisi = DatiDiProva.serie(LUNEDI.plusWeeks(7));
            for (LocalDate data : analisi.dateOccorrenze(LUNEDI)) {
                prenota("E1-101", "mario.rossi", data, "09:00", "11:00", TipoAttivita.LEZIONE,
                        "Analisi matematica I", analisi);
            }
            prenota("E2-010", "giulia.esposito", LUNEDI, "11:00", "13:00", TipoAttivita.LEZIONE,
                    "Programmazione", null);
            prenota("E3-002", "paolo.bianchi", LUNEDI, "14:00", "16:00", TipoAttivita.SEMINARIO,
                    "Seminario di robotica", null);
            prenota("E1-102", "stefano.ferrara", LUNEDI.plusDays(1), "10:00", "12:00", TipoAttivita.LEZIONE,
                    "Fisica I", null);
            prenota("E2-011", "valentina.greco", LUNEDI.plusDays(1), "10:30", "12:30", TipoAttivita.ESAME,
                    "Basi di dati", null);
            prenota("E2-001", "marco.colombo", LUNEDI.plusDays(1), "15:00", "17:00", TipoAttivita.ALTRO,
                    "Incontro con le matricole", null);
            prenota("E1-001", "anna.deluca", LUNEDI.plusDays(2), "09:00", "11:00", TipoAttivita.LEZIONE,
                    "Ingegneria del software", null);
            prenota("E2-104", "andrea.russo", LUNEDI.plusDays(2), "11:00", "13:00", TipoAttivita.LEZIONE,
                    "Elettronica digitale", null);
            prenota("E2-001", "federica.mancini", LUNEDI.plusDays(2), "14:00", "16:00", TipoAttivita.SEMINARIO,
                    "Seminario di orientamento", null);
            prenota("E3-105", "antonio.romano", LUNEDI.plusDays(3), "08:30", "10:30", TipoAttivita.LEZIONE,
                    "Geometria", null);
            prenota("E2-010", "valentina.greco", LUNEDI.plusDays(3), "14:00", "18:00", TipoAttivita.ESAME,
                    "Basi di dati – appello", null);
            prenota("E2-001", "paolo.bianchi", LUNEDI.plusDays(4), "09:00", "13:00", TipoAttivita.ESAME,
                    "Analisi matematica I – prova scritta", null);
            prenota("E1-002", "chiara.amato", LUNEDI.plusDays(4), "11:00", "13:00", TipoAttivita.SEMINARIO,
                    "Tutorato di Analisi", null);
            prenota("E3-002", "paolo.bianchi", LUNEDI.plusDays(7), "10:00", "12:00", TipoAttivita.LEZIONE,
                    "Fisica II", null);
            prenota("E1-101", "alessandro.marino", LUNEDI.plusDays(8), "14:00", "16:00", TipoAttivita.LEZIONE,
                    "Chimica", null);
            prenota("E2-010", "sara.conti", LUNEDI.plusDays(9), "09:00", "11:00", TipoAttivita.LEZIONE,
                    "Programmazione ad oggetti", null);
            prenota("E2-001", "davide.gallo", LUNEDI.plusDays(10), "09:00", "11:00", TipoAttivita.LEZIONE,
                    "Fisica tecnica", null);
            prenota("E1-002", "giovanni.ricci", LUNEDI.plusDays(14), "11:00", "13:00", TipoAttivita.ESAME,
                    "Chimica – appello", null);
        }

        /**
         * @brief Aggiunge un'aula di prova.
         *
         * @param[in] codice Codice.
         * @param[in] nome Nome.
         * @param[in] edificio Edificio.
         * @param[in] piano Piano.
         * @param[in] capienza Capienza.
         * @param[in] dotazioni Strumentazione.
         */
        private void aula(String codice, String nome, String edificio, int piano, int capienza,
                Dotazione... dotazioni) {
            aule.add(DatiDiProva.aula(codice, nome, edificio, piano, capienza, dotazioni));
        }

        /**
         * @brief Aggiunge un docente di prova con e-mail nome.cognome@unisa.it.
         *
         * @param[in] cognome Cognome.
         * @param[in] nome Nome.
         */
        private void docente(String cognome, String nome) {
            String email = nome.toLowerCase() + "." + cognome.toLowerCase() + DOMINIO;
            docenti.add(DatiDiProva.docente(email, nome, cognome));
        }

        /**
         * @brief Aggiunge una prenotazione di prova.
         *
         * @param[in] codice Codice dell'aula.
         * @param[in] utente Parte dell'e-mail del docente prima di DOMINIO.
         * @param[in] data Data.
         * @param[in] inizio Ora di inizio nel formato "hh:mm".
         * @param[in] fine Ora di fine nel formato "hh:mm".
         * @param[in] tipo Tipo di attività.
         * @param[in] denominazione Denominazione.
         * @param[in] serie Serie, oppure `null`.
         */
        private void prenota(String codice, String utente, LocalDate data, String inizio, String fine,
                TipoAttivita tipo, String denominazione, Serie serie) {
            prenotazioni.add(DatiDiProva.prenotazione(trova(aule, AnteprimaSchermate.aula(codice)),
                    trova(docenti, AnteprimaSchermate.docente(utente + DOMINIO)), tipo, denominazione,
                    DatiDiProva.intervallo(data, inizio, fine), serie));
        }
    }
}
