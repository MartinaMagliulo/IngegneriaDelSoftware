![IsItFree? – Uni Room Booking](docs/immagini/logo.png)

# IsItFree? – Uni Room Booking

**IsItFree? – Uni Room Booking** è un'applicazione desktop in Java/JavaFX per la gestione e la prenotazione delle aule universitarie di un dipartimento, sviluppata dal **Gruppo 01** per il corso di *Ingegneria del Software* (Università degli Studi di Salerno – Dipartimento DIEM, A.A. 2026/2027).

Il sistema nasce per sostituire la gestione manuale tramite fogli di calcolo ed e-mail, offrendo all'Operatore di segreteria uno strumento unico per amministrare aule e docenti, prevenire conflitti di orario, gestire corsi ricorrenti e inviare notifiche automatiche via posta elettronica.

![Calendario settimanale delle prenotazioni](docs/immagini/schermate/prenotazioni-calendario.png)

---

## Obiettivi e utenti del sistema

L'applicazione è progettata per un utilizzo **monoutente** su singolo dipartimento (senza gestione di login, ruoli o accessi concorrenti) ed interagisce con tre attori:

- **Operatore di segreteria**: unico utente umano dell'applicazione, che accede a tutte le funzioni tramite interfaccia grafica.
- **Database PostgreSQL** (locale): archivio persistente di aule, docenti e prenotazioni.
- **Server SMTP**: servizio esterno utilizzato per inviare le notifiche e-mail ai docenti (connessione cifrata TLS con autenticazione).

---

## Funzionalità principali

### 1. Gestione delle Aule
- Inserimento di nuove aule con **codice identificativo univoco**, nome, edificio, piano, capienza e dotazioni tecniche.
- Codice sempre nel formato `E1-103` (lettera maiuscola, cifra, trattino scritto in automatico e tre cifre); il nome prende da solo l'iniziale maiuscola e non può ripetersi nello stesso edificio.
- Edificio e piano scelti da **elenchi a tendina**: gli edifici sono quelli registrati nel database, ciascuno con il proprio numero di piani, e il piano si sceglie solo tra quelli dell'edificio selezionato (es. E1, quattro piani: -1, 0, 1, 2).
- Strumentazione selezionabile da elenco predefinito: *Proiettore*, *Prese elettriche ai banchi*, *Computer*, *Lavagna interattiva*, *Impianto audio*.
- Modifica dei dati dell'aula (il codice identificativo non è modificabile).
- Cancellazione di un'aula, impedita automaticamente se risultano prenotazioni associate (passate o future), mostrando il numero di prenotazioni presenti.
- Consultazione e ricerca combinata (AND logico) per nome (parziale), codice (esatto), edificio (esatto), piano, capienza minima e dotazioni richieste.

### 2. Gestione dei Docenti
- Inserimento di docenti con **e-mail istituzionale univoca** (validata nel formato), nome e cognome.
- Modifica di nome e cognome (l'e-mail identificativa resta non modificabile).
- Cancellazione di un docente, bloccata se risultano prenotazioni associate (passate o future): l'avviso mostra la tabella delle sue prenotazioni e un pulsante che le elimina tutte con un clic, per poi aprire la schermata di conferma dell'eliminazione del docente.
- Visualizzazione dell'elenco ordinato per cognome e nome, con ricerca combinata per cognome, nome ed e-mail.

### 3. Ricerca di Aule Disponibili
- Ricerca rapida delle aule libere in una determinata data e fascia oraria, con filtri facoltativi per capienza minima e strumentazione richiesta.
- Avvio immediato di una nuova prenotazione a partire dall'aula selezionata nei risultati, con aula, data e orari precompilati.

### 4. Prenotazione Aule (Singole e Ricorrenti)
- Inserimento di **prenotazioni singole** o **ricorrenti a cadenza settimanale** fino a una data di termine inclusa, specificando aula, docente, tipo di attività (*Lezione*, *Esame*, *Seminario*, *Altro*), denominazione, data e orario di inizio/fine.
- **Prevenzione dei conflitti**: verifica automatica che né l'aula né il docente abbiano altre prenotazioni sovrapposte nella stessa data e fascia oraria (intervalli contigui, come `09:00-11:00` e `11:00-13:00`, non generano conflitto).
- Per le serie ricorrenti, controllo preventivo di tutte le occorrenze: se anche una sola è in conflitto, l'intera serie viene rifiutata indicando tutte le date interessate.

### 5. Consultazione, Modifica e Cancellazione Prenotazioni
- **Vista tabellare** ordinata cronologicamente per data e ora di inizio.
- **Vista calendario settimanale** (da lunedì a domenica) con navigazione tra settimane e selezione diretta delle prenotazioni.
- Filtri condivisi tra vista tabellare e calendario per aula, docente e denominazione dell'attività.
- Modifica delle prenotazioni future con gli stessi controlli anti-conflitto (modificando un'occorrenza di una serie, le altre restano invariate e l'occorrenza modificata rimane collegata alla serie).
- Cancellazione di una singola prenotazione oppure, per le serie ricorrenti, dell'occorrenza selezionata e di tutte quelle successive (*"Solo questa"* / *"Questa e tutte le successive"*).

### 6. Persistenza e Notifiche E-mail
- **Caricamento all'avvio e salvataggio transazionale**: all'apertura l'archivio viene caricato in memoria da PostgreSQL; ogni modifica viene prima salvata su database in transazione (tutto o nulla) e solo dopo applicata in memoria. In caso di errore DB, lo stato in memoria resta invariato.
- **Conferme e avvisi automatici ai docenti**: invio automatico di un'e-mail al docente responsabile dopo inserimento, modifica (avvisando anche il docente precedente in caso di cambio assegnazione) o cancellazione (escludendo le prenotazioni già iniziate/passate). Per inserimento o cancellazione di più occorrenze di una serie viene inviata un'unica e-mail riepilogativa.
- **Avviso di perdita di strumentazione**: se la modifica di un'aula rimuove una o più dotazioni mentre esistono prenotazioni future, il sistema mostra i docenti interessati e consente all'Operatore di inviare loro un avviso via e-mail.
- **Avviso di nuova strumentazione**: se la modifica di un'aula aggiunge una o più dotazioni mentre esistono prenotazioni future, il sistema mostra i docenti interessati e consente all'Operatore di scegliere se inviare loro un avviso via e-mail con le dotazioni aggiunte e le proprie prenotazioni.
- **Gestione non bloccante degli errori SMTP** (timeout di 10 secondi): un eventuale mancato invio non annulla l'operazione salvata nel database, ma segnala all'Operatore gli indirizzi non raggiunti.

---

## Schermate

| Elenco delle aule | Inserimento di un'aula |
|---|---|
| ![Elenco delle aule con codice, posizione, capienza e strumentazione](docs/immagini/schermate/aule.png) | ![Modulo di inserimento di una nuova aula](docs/immagini/schermate/aula-nuova.png) |
| **Elenco dei docenti** | **Prenotazioni in vista tabellare** |
| ![Elenco dei docenti ordinato per cognome e nome](docs/immagini/schermate/docenti.png) | ![Prenotazioni in ordine di data e ora di inizio](docs/immagini/schermate/prenotazioni-tabella.png) |
| **Nuova prenotazione ricorrente** | **Conflitto di aula e docente** |
| ![Modulo di una prenotazione con ricorrenza settimanale](docs/immagini/schermate/prenotazione-ricorrente.png) | ![Prenotazione rifiutata perché aula e docente sono già occupati](docs/immagini/schermate/prenotazione-conflitto.png) |
| **Ricerca delle aule disponibili** | **Cancellazione di una serie** |
| ![Aule libere in una data e fascia oraria, con capienza e strumentazione richieste](docs/immagini/schermate/aule-disponibili.png) | ![Scelta tra "Solo questa" e "Questa e tutte le successive"](docs/immagini/schermate/cancellazione-serie.png) |
| **Avviso di perdita di strumentazione** | **E-mail non recapitata** |
| ![Docenti da avvisare dopo la rimozione di strumentazione da un'aula](docs/immagini/schermate/avviso-strumentazione.png) | ![Operazione salvata con l'elenco degli indirizzi non raggiunti](docs/immagini/schermate/email-non-inviata.png) |

Le schermate sono prodotte dalla classe di test `it.unisa.diem.isitfree.anteprima.AnteprimaSchermate`, che apre l'interfaccia con dati dimostrativi in memoria (senza database né server SMTP), ripercorre i casi d'uso e salva un'immagine di ogni schermata in `target/anteprime/`.

---

## Architettura e struttura del progetto

Il sistema adotta un'**architettura a livelli** con separazione tra interfaccia grafica (schema **MVC** in JavaFX), logica applicativa, modello di dominio e meccanismi esterni (`persistenza.jdbc` e `notifiche.smtp`). L'uso di interfacce ai confini (`DepositoAule`, `DepositoDocenti`, `DepositoPrenotazioni`, `DepositoEdifici`, `ServizioPosta`) permette di testare la logica applicativa con JUnit senza dipendere da database o server SMTP reali.

Tutti i package risiedono sotto `it.unisa.diem.isitfree`:

| Package | Responsabilità |
|---|---|
| `avvio` | Radice di composizione: legge la configurazione, istanzia e collega i componenti (`App`) |
| `gui` | Schermate FXML e controller JavaFX per Aule, Docenti, Prenotazioni, Calendario e Disponibilità |
| `servizi` | Logica applicativa e realizzazione dei casi d'uso (`GestoreAule`, `GestoreDocenti`, `GestorePrenotazioni`, `CaricatoreArchivio`) |
| `notifiche` | Regole di notifica, composizione dei messaggi e astrazione dell'invio (`ServizioNotifiche`, `ServizioPosta`) |
| `notifiche.smtp` | Invio dei messaggi tramite server SMTP con TLS (`PostaSmtp`) |
| `persistenza` | Astrazione della persistenza (interfacce `Deposito...` e `PersistenzaException`) |
| `persistenza.jdbc` | Accesso transazionale e mapping SQL su PostgreSQL (`Database`, `Deposito...Jdbc`) |
| `dominio` | Entità, oggetti valore, regole di validazione/conflitto, filtri e archivio in memoria |
| `configurazione` | Caricamento dei parametri esterni da file `.properties` (`Configurazione`) |
| `util` | Funzioni di supporto senza stato per confronti testuali e formattazione date/orari (`ConfrontoTesti`, `Formati`) |

### Documentazione di progetto
- Specifiche dei Requisiti Software (SRS): `docs/requirements/SRS-AULE UNIVERSITARIE_v1.1.pdf`
- Documento di Design: `docs/design/Documento-di-Design-v1.pdf`

---

## Requisiti tecnici, configurazione ed esecuzione

### Prerequisiti
- **JDK 17 o superiore** (il codice usa solo sintassi e API di Java 8; la versione di compilazione è `maven.compiler.release` in `pom.xml`)
- **Apache Maven** (usato con la versione 3.9)
- **PostgreSQL** installato sul computer
- Le credenziali del **server SMTP remoto** del gruppo (porta 587 con STARTTLS oppure 465 con SSL)

### 1. Preparazione del database locale
Lo script `scripts/db-locale` crea i ruoli e i database `isitfree` (applicazione) e `isitfree_test` (test automatici), applica lo schema (che registra anche l'elenco fisso degli edifici E1, E2 ed E3 con i loro piani) e genera i file di configurazione locali. Si può eseguire più volte: crea solo ciò che manca e non cancella dati.

```powershell
# Windows (PowerShell); -DatiDemo carica 12 aule, 24 docenti e alcune prenotazioni dimostrative
powershell -ExecutionPolicy Bypass -File scripts\db-locale.ps1 -DatiDemo
```

```bash
# macOS / Linux
bash scripts/db-locale.sh --dati-demo
```

Lo script chiede la password del superutente `postgres` senza salvarla. Le password dei ruoli sono generate a caso e scritte **solo** in `configurazione.properties` e `configurazione-test.properties`, entrambi elencati in `.gitignore`. Altre opzioni: `-Azzera` / `--azzera` svuota il database dell'applicazione (chiede conferma); `--help` sullo script bash elenca tutte le opzioni.

### 2. Configurazione
Lo script compila la sezione `db.*` di `configurazione.properties`. Resta da completare a mano la sezione del server SMTP remoto (il file d'esempio è `configurazione-esempio.properties`):

```properties
db.url=jdbc:postgresql://localhost:5432/isitfree
db.utente=isitfree
db.password=(generata dallo script)

smtp.host=HOST_SMTP
smtp.porta=587
smtp.utente=UTENTE_SMTP
smtp.password=PASSWORD_SMTP
smtp.mittente=indirizzo.mittente@example.org
```

Con la porta 587 la connessione passa a TLS con STARTTLS (obbligatorio); con la 465 è cifrata fin dall'inizio (SSL). Il certificato del server è verificato. Ogni invio attende al massimo 10 secondi: se il server non risponde l'operazione resta salvata e l'applicazione mostra i docenti non raggiunti.

> **Nota di sicurezza:** `configurazione.properties` e `configurazione-test.properties` contengono password e non devono essere pubblicati nel repository (sono già in `.gitignore`).

### 3. Compilazione, test e avvio

```bash
# Compilazione del progetto
mvn compile

# Esecuzione dei test automatici (unità e integrazione)
mvn test

# Creazione del pacchetto JAR
mvn package

# Avvio dell'applicazione JavaFX
mvn javafx:run
```

All'avvio l'applicazione carica aule, docenti e prenotazioni dal database. Se il file di configurazione manca o PostgreSQL non risponde, mostra il motivo e non consente operazioni.

---

## Test automatici

I test JUnit 5 sono in `src/test/java`, nello stesso package della classe verificata (una classe `NomeClasseTest` per ogni classe, esclusa l'interfaccia grafica). I commenti seguono il modello della lezione 18 del corso: ogni caso di test ha un identificativo (`UTC<k>.<n>` per i test di unità, numerati per classe dal basso verso l'alto; `ITC<k>.<n>` per quelli di integrazione) e riporta nel commento Doxygen *Test items* (classi e metodi coinvolti), *Input* e *Oracle*.

| Cartella / package | Contenuto |
|---|---|
| `dominio`, `util`, `configurazione` | Test di unità delle entità, delle regole di validazione e di conflitto, dei filtri e della configurazione |
| `servizi`, `notifiche` | Test di unità dei gestori e delle notifiche, con depositi in memoria e posta finta al posto di database e server SMTP |
| `persistenza.jdbc` | Test dei depositi JDBC sul database `isitfree_test` |
| `notifiche.smtp` | Test di `PostaSmtp`: composizione del messaggio e guasti di rete simulati; un test facoltativo invia una vera e-mail tramite il server remoto |
| `integrazione` | Test di integrazione: i tre gestori sullo stesso archivio, prima con i depositi in memoria, poi con i depositi JDBC e il ricaricamento all'avvio |
| `supporto` | Doppi di test scritti a mano (`Deposito...InMemoria`, `PostaFinta`) e dati di prova con un orologio fermo |

I test sul database usano `configurazione-test.properties`, generato dallo script del database. Se il file manca o PostgreSQL non risponde, quei test risultano **saltati** (non falliti), così `mvn test` si può eseguire su qualsiasi computer. Il test di invio verso il server SMTP reale è saltato finché in `configurazione-test.properties` non si compilano le chiavi `smtp.*` e `test.destinatario` (vedi `configurazione-test-esempio.properties`). Ogni esecuzione svuota le tabelle di `isitfree_test`: non indicare mai in quel file il database dell'applicazione.

---

## Documentazione del codice (Doxygen)
Con **Doxygen** installato, eseguire dalla root del progetto:

```bash
doxygen Doxyfile
```

La documentazione HTML verrà generata in `docs/html/index.html` (cartella esclusa dal repository tramite `.gitignore`).

---

## Autori – Gruppo 01

- **Martina Magliulo**
- **Massimiliano Spadoni**
- **Daniele Iannone**
- **Federica Salerno**