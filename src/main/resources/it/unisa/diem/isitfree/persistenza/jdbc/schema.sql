-- =============================================================================
-- Schema del database di IsItFree? - Uni Room Booking (Gruppo 01)
-- Autore: Federica Salerno - 10 dicembre 2026 - versione 1.0
--
-- Tabelle del diagramma 09-schema-dati del Documento di Design.
-- Lo eseguono Database.preparaSchema() a ogni avvio dell'applicazione e gli
-- script scripts/db-locale.ps1 e scripts/db-locale.sh.
--
-- Ogni istruzione crea un oggetto solo se non esiste già: lo script si può
-- eseguire più volte e non modifica né cancella i dati presenti.
--
-- Regole per chi modifica il file (Database.preparaSchema lo divide da solo):
-- - ogni istruzione termina con il punto e virgola;
-- - i commenti occupano righe intere che iniziano con due trattini;
-- - niente punto e virgola dentro le istruzioni (es. in testi tra apici).
--
-- Alcune regole del dominio sono ripetute qui come seconda linea di difesa:
-- unicità di codice ed e-mail senza distinguere maiuscole e minuscole,
-- capienza positiva, ora di fine successiva all'ora di inizio, divieto di
-- eliminare un'aula o un docente con prenotazioni (NF7).
--
-- Versione 1.1 (13 dicembre 2026): tabella edificio con l'elenco fisso degli
-- edifici e il numero dei loro piani (ED1.3).
-- Versione 1.2 (14 dicembre 2026): colonne indisponibile_dal e indisponibile_al
-- su aula per l'indisponibilità temporanea (FI1.26, ED1.1).
-- =============================================================================

-- Edifici (ED1.3). L'elenco è fisso: l'applicazione lo legge e non lo
-- modifica, l'Operatore sceglie l'edificio di un'aula da questo elenco
-- (FI1.22, IU2.5). numero_piani è il numero dei piani dell'edificio e
-- piano_minimo il più basso (0 = piano terra, -1 = primo piano interrato):
-- i piani vanno da piano_minimo a piano_minimo + numero_piani - 1 (FI1.23).
CREATE TABLE IF NOT EXISTS edificio (
    codice        VARCHAR NOT NULL,
    numero_piani  INTEGER NOT NULL,
    piano_minimo  INTEGER NOT NULL,
    CONSTRAINT edificio_pk PRIMARY KEY (codice),
    CONSTRAINT edificio_numero_piani_positivo CHECK (numero_piani > 0)
);

-- Elenco degli edifici del dipartimento: E ha 2 piani (0, 1), E1 ne ha 4
-- (-1, 0, 1, 2), E2 ne ha 3 (-1, 0, 1). Le righe sono inserite al primo
-- avvio; quelle già presenti non sono toccate (ON CONFLICT DO NOTHING).
INSERT INTO edificio (codice, numero_piani, piano_minimo) VALUES
    ('E',  2,  0),
    ('E1', 4, -1),
    ('E2', 3, -1)
ON CONFLICT (codice) DO NOTHING;

-- Aule (ED1.1). Il codice è salvato come scritto dall'Operatore.
-- Le colonne opzionali indisponibile_dal e indisponibile_al memorizzano
-- l'eventuale periodo di indisponibilità temporanea (estremi inclusi, FI1.26).
CREATE TABLE IF NOT EXISTS aula (
    codice             VARCHAR NOT NULL,
    nome               VARCHAR NOT NULL,
    edificio           VARCHAR NOT NULL,
    piano              INTEGER NOT NULL,
    capienza           INTEGER NOT NULL,
    indisponibile_dal  DATE,
    indisponibile_al   DATE,
    CONSTRAINT aula_pk PRIMARY KEY (codice),
    CONSTRAINT aula_capienza_positiva CHECK (capienza > 0),
    CONSTRAINT aula_indisponibilita_valida CHECK (
        (indisponibile_dal IS NULL AND indisponibile_al IS NULL)
        OR (indisponibile_dal IS NOT NULL AND indisponibile_al IS NOT NULL
            AND indisponibile_al >= indisponibile_dal)
    )
);

-- Migrazione idempotente per database creati prima della versione 1.2.
ALTER TABLE aula ADD COLUMN IF NOT EXISTS indisponibile_dal DATE;
ALTER TABLE aula ADD COLUMN IF NOT EXISTS indisponibile_al DATE;

-- Due codici che differiscono solo per maiuscole e minuscole sono lo stesso
-- codice (FI1.2).
CREATE UNIQUE INDEX IF NOT EXISTS aula_codice_univoco ON aula (lower(codice));

-- Dotazioni delle aule (ED1.2): una riga per dotazione, con il nome del valore
-- dell'enumerazione Dotazione (es. PROIETTORE). Sono cancellate con l'aula.
CREATE TABLE IF NOT EXISTS aula_dotazione (
    aula_codice  VARCHAR NOT NULL,
    dotazione    VARCHAR NOT NULL,
    CONSTRAINT aula_dotazione_pk PRIMARY KEY (aula_codice, dotazione),
    CONSTRAINT aula_dotazione_aula_fk FOREIGN KEY (aula_codice)
        REFERENCES aula (codice) ON DELETE CASCADE
);

-- Docenti (ED2.1). L'e-mail è salvata come scritta dall'Operatore.
CREATE TABLE IF NOT EXISTS docente (
    email    VARCHAR NOT NULL,
    nome     VARCHAR NOT NULL,
    cognome  VARCHAR NOT NULL,
    CONSTRAINT docente_pk PRIMARY KEY (email)
);

-- Due e-mail che differiscono solo per maiuscole e minuscole sono la stessa
-- e-mail (FI2.2).
CREATE UNIQUE INDEX IF NOT EXISTS docente_email_univoca ON docente (lower(email));

-- Dati comuni alle occorrenze di una prenotazione ricorrente (ED3.2). Una riga
-- senza occorrenze è cancellata da DepositoPrenotazioniJdbc.elimina.
CREATE TABLE IF NOT EXISTS serie (
    id            UUID NOT NULL,
    data_termine  DATE NOT NULL,
    CONSTRAINT serie_pk PRIMARY KEY (id)
);

-- Prenotazioni (ED3.1). Il tipo è il nome del valore dell'enumerazione
-- TipoAttivita (es. LEZIONE). Le chiavi esterne verso aula e docente vietano
-- di cancellare un'aula o un docente con prenotazioni (NF7).
CREATE TABLE IF NOT EXISTS prenotazione (
    id             UUID    NOT NULL,
    aula_codice    VARCHAR NOT NULL,
    docente_email  VARCHAR NOT NULL,
    tipo           VARCHAR NOT NULL,
    denominazione  VARCHAR NOT NULL,
    data           DATE    NOT NULL,
    ora_inizio     TIME    NOT NULL,
    ora_fine       TIME    NOT NULL,
    serie_id       UUID,
    CONSTRAINT prenotazione_pk PRIMARY KEY (id),
    CONSTRAINT prenotazione_orari_validi CHECK (ora_fine > ora_inizio),
    CONSTRAINT prenotazione_aula_fk FOREIGN KEY (aula_codice)
        REFERENCES aula (codice) ON DELETE RESTRICT,
    CONSTRAINT prenotazione_docente_fk FOREIGN KEY (docente_email)
        REFERENCES docente (email) ON DELETE RESTRICT,
    CONSTRAINT prenotazione_serie_fk FOREIGN KEY (serie_id)
        REFERENCES serie (id) ON DELETE RESTRICT
);

-- Indici sulle chiavi esterne: velocizzano il controllo delle prenotazioni
-- associate e la ricerca delle occorrenze di una serie.
CREATE INDEX IF NOT EXISTS prenotazione_aula ON prenotazione (aula_codice);
CREATE INDEX IF NOT EXISTS prenotazione_docente ON prenotazione (docente_email);
CREATE INDEX IF NOT EXISTS prenotazione_serie ON prenotazione (serie_id);
