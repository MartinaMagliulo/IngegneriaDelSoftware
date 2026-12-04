# IsItFree? – Uni Room Booking

Applicazione desktop per la prenotazione delle aule universitarie.
Progetto del Gruppo 01 per il corso di Ingegneria del Software.

## Stato del codice

Il progetto è alla fase di **design di dettaglio**: contiene gli scheletri delle classi, con le interfacce pubbliche documentate in formato Doxygen.

- Nomi di classi, attributi e metodi sono quelli dei diagrammi delle classi del documento di design (`../Design/Documento-di-Design.md`, sezione 4).
- Ogni metodo ancora da scrivere solleva `UnsupportedOperationException("Da implementare")`. Per trovare ciò che manca basta cercare il testo `Da implementare`.
- Sono già complete solo le classi che contengono soltanto dati: le enumerazioni (`Dotazione`, `TipoAttivita`, `AmbitoCancellazione`) e le eccezioni.
- I commenti riportano per ogni operazione precondizioni, postcondizioni, parametri, risultato ed eccezioni, e per ogni classe le invarianti. Le sigle tra parentesi (FI, ED, IU, IS, NF, UC) rimandano al documento dei requisiti.
- I riferimenti incrociati `@see` collegano ogni classe ai suoi collaboratori e ogni operazione a quelle da cui dipende.
- Oltre ai metodi disegnati nei diagrammi ci sono quelli che i diagrammi lasciano impliciti: i metodi `get` degli attributi, i metodi `set` e `get` delle classi di criteri (`CriteriAule`, `CriteriDocenti`, `FiltroPrenotazioni`) e la coppia `equals`/`hashCode` di entità e oggetti valore (`Aula`, `Docente`, `Prenotazione`, `Serie`, `Intervallo`, `Settimana`).
- L'intestazione `@file` di ogni sorgente indica in `@author` il componente del gruppo responsabile del package.

## Struttura

Tutti i package hanno il prefisso `it.unisa.diem.isitfree`.

| Package | Responsabilità | Responsabile |
|---|---|---|
| `avvio` | Creare gli oggetti e collegarli (classe `App`) | Martina Magliulo |
| `gui` | Schermate JavaFX: mostrare i dati e raccogliere i comandi dell'Operatore | Martina Magliulo |
| `servizi` | Realizzare i casi d'uso (`GestoreAule`, `GestoreDocenti`, `GestorePrenotazioni`) | Daniele Iannone |
| `notifiche` | Decidere a chi scrivere e che cosa; astrazione della posta | Daniele Iannone |
| `notifiche.smtp` | Inviare un messaggio tramite il server SMTP | Daniele Iannone |
| `persistenza` | Astrazione del salvataggio (interfacce `Deposito...`) | Federica Salerno |
| `persistenza.jdbc` | Leggere e scrivere su PostgreSQL | Federica Salerno |
| `dominio` | Concetti e regole del problema; archivio in memoria | Massimiliano Spadoni |
| `configurazione` | Leggere i parametri esterni | Federica Salerno |
| `util` | Funzioni di supporto senza stato | Massimiliano Spadoni |

Un package dipende solo da quelli sotto di sé; `dominio` non dipende né dall'interfaccia grafica né dal database né dalla posta.

## Compilare ed eseguire

Servono un JDK dalla versione 17 in poi e Maven. Le librerie (JavaFX, driver PostgreSQL, JavaMail, JUnit) sono scaricate da Maven.

```
mvn compile
mvn test
mvn javafx:run
```

Il codice usa solo sintassi e API disponibili da Java 8: per cambiare versione di Java basta modificare la proprietà `maven.compiler.release` nel file `pom.xml`.

Prima di eseguire l'applicazione copiare `configurazione-esempio.properties` con il nome `configurazione.properties` e inserire i parametri del database e del server SMTP. Il file con i valori reali non va pubblicato nel repository.

## Documentazione

Con Doxygen installato, dalla cartella del progetto:

```
doxygen Doxyfile
```

La documentazione HTML viene creata in `docs/html/index.html`. La cartella `docs` non fa parte del repository: si ricrea dai sorgenti.

Il comando non deve stampare avvisi, a parte quello sulla traduzione italiana di Doxygen. Un avviso segnala un commento incompleto oppure un `@see` che punta a un nome inesistente.

## Lavorare sul repository

Il file `GUIDA-GITHUB.md` in questa cartella spiega come pubblicare il codice su GitHub, come tenerlo aggiornato e come sono divisi i commit tra i componenti del gruppo.
