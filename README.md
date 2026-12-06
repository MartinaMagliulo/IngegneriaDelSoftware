# IsItFree? – Uni Room Booking

**IsItFree? – Uni Room Booking** è un'applicazione desktop in Java/JavaFX per la gestione e la prenotazione delle aule universitarie di un dipartimento, sviluppata dal **Gruppo 01** per il corso di *Ingegneria del Software* (Università degli Studi di Salerno – Dipartimento DIEM, A.A. 2026/2027).

Il sistema nasce per sostituire la gestione manuale tramite fogli di calcolo ed e-mail, offrendo all'Operatore di segreteria uno strumento unico per amministrare aule e docenti, prevenire conflitti di orario, gestire corsi ricorrenti e inviare notifiche automatiche via posta elettronica.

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
- Strumentazione selezionabile da elenco predefinito: *Proiettore*, *Prese elettriche ai banchi*, *Computer*, *Lavagna interattiva*, *Impianto audio*.
- Modifica dei dati dell'aula (il codice identificativo non è modificabile).
- Cancellazione di un'aula, impedita automaticamente se risultano prenotazioni associate (passate o future), mostrando il numero di prenotazioni presenti.
- Consultazione e ricerca combinata (AND logico) per nome (parziale), codice (esatto), edificio (esatto), piano, capienza minima e dotazioni richieste.

### 2. Gestione dei Docenti
- Inserimento di docenti con **e-mail istituzionale univoca** (validata nel formato), nome e cognome.
- Modifica di nome e cognome (l'e-mail identificativa resta non modificabile).
- Cancellazione di un docente, bloccata se risultano prenotazioni associate (passate o future).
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
- **Gestione non bloccante degli errori SMTP** (timeout di 10 secondi): un eventuale mancato invio non annulla l'operazione salvata nel database, ma segnala all'Operatore gli indirizzi non raggiunti.

---

## Architettura e struttura del progetto

Il sistema adotta un'**architettura a livelli** con separazione tra interfaccia grafica (schema **MVC** in JavaFX), logica applicativa, modello di dominio e meccanismi esterni (`persistenza.jdbc` e `notifiche.smtp`). L'uso di interfacce ai confini (`DepositoAule`, `DepositoDocenti`, `DepositoPrenotazioni`, `ServizioPosta`) permette di testare la logica applicativa con JUnit senza dipendere da database o server SMTP reali.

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
- **JDK 17 o superiore** (il codice utilizza API compatibili da Java 8, configurabile tramite `maven.compiler.release` in `pom.xml`)
- **Apache Maven**
- **PostgreSQL** installato in locale
- Accesso a un **server SMTP** (con supporto TLS e autenticazione)

### Configurazione
Prima di avviare l'applicazione, copiare il file di esempio `configurazione-esempio.properties` nella root del progetto rinominandolo in `configurazione.properties` e impostare i parametri reali:

```properties
db.url=jdbc:postgresql://HOST:5432/NOME_DATABASE
db.utente=UTENTE
db.password=PASSWORD

smtp.host=HOST_SMTP
smtp.porta=587
smtp.utente=UTENTE_SMTP
smtp.password=PASSWORD_SMTP
smtp.mittente=indirizzo.mittente@example.org
```

> **Nota di sicurezza:** `configurazione.properties` è già elencato in `.gitignore` e non deve essere pubblicato nel repository.

### Compilazione, test ed avvio

```bash
# Compilazione del progetto
mvn compile

# Esecuzione dei test automatici JUnit
mvn test

# Creazione del pacchetto JAR
mvn package

# Avvio dell'applicazione JavaFX
mvn javafx:run
```

### Generazione della documentazione del codice (Doxygen)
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