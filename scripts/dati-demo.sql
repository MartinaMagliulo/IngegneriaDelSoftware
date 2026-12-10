-- =============================================================================
-- IsItFree? - Uni Room Booking (Gruppo 01) - dati dimostrativi
-- Autore: Federica Salerno - 10 dicembre 2026 - versione 1.0
-- (queste prime righe non hanno lettere accentate: la codifica UTF-8 viene
-- impostata dall'istruzione qui sotto)
-- =============================================================================
SET client_encoding = 'UTF8';

-- Lo carica lo script db-locale con l'opzione -DatiDemo / --dati-demo, solo se
-- le tabelle del database isitfree sono vuote. Si può caricare anche a mano:
--   psql -h localhost -U isitfree -d isitfree -v ON_ERROR_STOP=1 -f scripts/dati-demo.sql
--
-- Contenuto (coerente con i dati di esempio del prototipo dell'interfaccia):
-- - 12 aule con dotazioni plausibili; E2-S01 non ha dotazioni;
-- - 24 docenti con e-mail nome.cognome@unisa.it;
-- - 43 prenotazioni future nei giorni feriali delle quattro settimane che
--   seguono quella in corso, tra le 08:30 e le 18:30, senza conflitti di aula
--   né di docente; 12 di esse sono le occorrenze di tre serie settimanali.
-- Restano senza prenotazioni, e quindi si possono eliminare in una
-- dimostrazione, le aule E1-201 ed E2-S01 e i docenti Caruso Elena,
-- Fontana Laura e Rizzo Martina.
--
-- Le date sono calcolate da CURRENT_DATE: "settimana 1" è la settimana dopo
-- quella in corso, "giorno 0" è il lunedì. Gli identificativi (UUID) sono
-- fissi, così il caricamento dà sempre lo stesso risultato.
--
-- Tutto il file è un'unica transazione: o si carica tutto o nulla.

BEGIN;

-- Aule (codice, nome, edificio, piano, capienza)
INSERT INTO aula (codice, nome, edificio, piano, capienza) VALUES
    ('E1-001', 'Aula 1',                         'E1',  0, 120),
    ('E1-002', 'Aula 2',                         'E1',  0, 120),
    ('E1-101', 'Aula 5',                         'E1',  1,  80),
    ('E1-102', 'Aula 6',                         'E1',  1,  80),
    ('E1-201', 'Aula Seminari',                  'E1',  2,  40),
    ('E2-001', 'Aula Magna',                     'E2',  0, 300),
    ('E2-010', 'Laboratorio di Informatica 1',   'E2',  0,  60),
    ('E2-011', 'Laboratorio di Informatica 2',   'E2',  0,  48),
    ('E2-104', 'Laboratorio di Elettronica',     'E2',  1,  30),
    ('E2-S01', 'Aula Studio',                    'E2', -1,  24),
    ('E3-002', 'Aula 9',                         'E3',  0, 150),
    ('E3-105', 'Aula 12',                        'E3',  1,  90);

-- Dotazioni (nomi dei valori dell'enumerazione Dotazione)
INSERT INTO aula_dotazione (aula_codice, dotazione) VALUES
    ('E1-001', 'PROIETTORE'), ('E1-001', 'IMPIANTO_AUDIO'), ('E1-001', 'PRESE_ELETTRICHE'),
    ('E1-002', 'PROIETTORE'), ('E1-002', 'IMPIANTO_AUDIO'),
    ('E1-101', 'PROIETTORE'), ('E1-101', 'LAVAGNA_INTERATTIVA'),
    ('E1-102', 'PROIETTORE'),
    ('E1-201', 'PROIETTORE'), ('E1-201', 'LAVAGNA_INTERATTIVA'), ('E1-201', 'IMPIANTO_AUDIO'),
    ('E2-001', 'PROIETTORE'), ('E2-001', 'IMPIANTO_AUDIO'),
    ('E2-010', 'COMPUTER'), ('E2-010', 'PROIETTORE'), ('E2-010', 'PRESE_ELETTRICHE'),
    ('E2-011', 'COMPUTER'), ('E2-011', 'PRESE_ELETTRICHE'),
    ('E2-104', 'COMPUTER'), ('E2-104', 'PRESE_ELETTRICHE'), ('E2-104', 'LAVAGNA_INTERATTIVA'),
    ('E3-002', 'PROIETTORE'), ('E3-002', 'IMPIANTO_AUDIO'), ('E3-002', 'PRESE_ELETTRICHE'),
    ('E3-105', 'PROIETTORE'), ('E3-105', 'LAVAGNA_INTERATTIVA');

-- Docenti (email, nome, cognome)
INSERT INTO docente (email, nome, cognome) VALUES
    ('chiara.amato@unisa.it',        'Chiara',     'Amato'),
    ('luca.barbieri@unisa.it',       'Luca',       'Barbieri'),
    ('paolo.bianchi@unisa.it',       'Paolo',      'Bianchi'),
    ('elena.caruso@unisa.it',        'Elena',      'Caruso'),
    ('marco.colombo@unisa.it',       'Marco',      'Colombo'),
    ('sara.conti@unisa.it',          'Sara',       'Conti'),
    ('roberto.damico@unisa.it',      'Roberto',    'D''Amico'),
    ('anna.deluca@unisa.it',         'Anna',       'De Luca'),
    ('giulia.esposito@unisa.it',     'Giulia',     'Esposito'),
    ('stefano.ferrara@unisa.it',     'Stefano',    'Ferrara'),
    ('laura.fontana@unisa.it',       'Laura',      'Fontana'),
    ('davide.gallo@unisa.it',        'Davide',     'Gallo'),
    ('valentina.greco@unisa.it',     'Valentina',  'Greco'),
    ('matteo.lombardi@unisa.it',     'Matteo',     'Lombardi'),
    ('federica.mancini@unisa.it',    'Federica',   'Mancini'),
    ('alessandro.marino@unisa.it',   'Alessandro', 'Marino'),
    ('silvia.moretti@unisa.it',      'Silvia',     'Moretti'),
    ('giovanni.ricci@unisa.it',      'Giovanni',   'Ricci'),
    ('martina.rizzo@unisa.it',       'Martina',    'Rizzo'),
    ('antonio.romano@unisa.it',      'Antonio',    'Romano'),
    ('mario.rossi@unisa.it',         'Mario',      'Rossi'),
    ('andrea.russo@unisa.it',        'Andrea',     'Russo'),
    ('francesca.russo@unisa.it',     'Francesca',  'Russo'),
    ('giuseppe.santoro@unisa.it',    'Giuseppe',   'Santoro');

-- Tre serie settimanali: terminano il venerdì della settimana 4, quindi
-- ognuna ha quattro occorrenze (una per settimana).
WITH base AS (SELECT date_trunc('week', CURRENT_DATE)::date AS lunedi)
INSERT INTO serie (id, data_termine)
SELECT v.id::uuid, base.lunedi + 7 * 4 + 4
FROM base, (VALUES
    ('a1000000-0000-4000-8000-000000000001'),
    ('a1000000-0000-4000-8000-000000000002'),
    ('a1000000-0000-4000-8000-000000000003')
) AS v(id);

-- Prenotazioni: settimana 1..4 dopo quella in corso, giorno 0 (lunedì) .. 4 (venerdì).
WITH base AS (SELECT date_trunc('week', CURRENT_DATE)::date AS lunedi)
INSERT INTO prenotazione (id, aula_codice, docente_email, tipo, denominazione, data,
                          ora_inizio, ora_fine, serie_id)
SELECT v.id::uuid, v.aula, v.docente, v.tipo, v.denominazione,
       base.lunedi + 7 * v.settimana + v.giorno, v.inizio::time, v.fine::time, v.serie::uuid
FROM base, (VALUES
    -- Serie 1: Ingegneria del Software, ogni lunedì
    ('b1000000-0000-4000-8000-000000000001', 'E1-001', 'mario.rossi@unisa.it',       'LEZIONE',   'Ingegneria del Software',                           1, 0, '09:00', '11:00', 'a1000000-0000-4000-8000-000000000001'),
    ('b1000000-0000-4000-8000-000000000002', 'E1-001', 'mario.rossi@unisa.it',       'LEZIONE',   'Ingegneria del Software',                           2, 0, '09:00', '11:00', 'a1000000-0000-4000-8000-000000000001'),
    ('b1000000-0000-4000-8000-000000000003', 'E1-001', 'mario.rossi@unisa.it',       'LEZIONE',   'Ingegneria del Software',                           3, 0, '09:00', '11:00', 'a1000000-0000-4000-8000-000000000001'),
    ('b1000000-0000-4000-8000-000000000004', 'E1-001', 'mario.rossi@unisa.it',       'LEZIONE',   'Ingegneria del Software',                           4, 0, '09:00', '11:00', 'a1000000-0000-4000-8000-000000000001'),
    -- Serie 2: Analisi matematica I, ogni martedì
    ('b1000000-0000-4000-8000-000000000005', 'E3-002', 'paolo.bianchi@unisa.it',     'LEZIONE',   'Analisi matematica I',                              1, 1, '11:00', '13:00', 'a1000000-0000-4000-8000-000000000002'),
    ('b1000000-0000-4000-8000-000000000006', 'E3-002', 'paolo.bianchi@unisa.it',     'LEZIONE',   'Analisi matematica I',                              2, 1, '11:00', '13:00', 'a1000000-0000-4000-8000-000000000002'),
    ('b1000000-0000-4000-8000-000000000007', 'E3-002', 'paolo.bianchi@unisa.it',     'LEZIONE',   'Analisi matematica I',                              3, 1, '11:00', '13:00', 'a1000000-0000-4000-8000-000000000002'),
    ('b1000000-0000-4000-8000-000000000008', 'E3-002', 'paolo.bianchi@unisa.it',     'LEZIONE',   'Analisi matematica I',                              4, 1, '11:00', '13:00', 'a1000000-0000-4000-8000-000000000002'),
    -- Serie 3: Basi di dati, ogni mercoledì
    ('b1000000-0000-4000-8000-000000000009', 'E2-010', 'giulia.esposito@unisa.it',   'LEZIONE',   'Basi di dati',                                      1, 2, '14:00', '16:00', 'a1000000-0000-4000-8000-000000000003'),
    ('b1000000-0000-4000-8000-000000000010', 'E2-010', 'giulia.esposito@unisa.it',   'LEZIONE',   'Basi di dati',                                      2, 2, '14:00', '16:00', 'a1000000-0000-4000-8000-000000000003'),
    ('b1000000-0000-4000-8000-000000000011', 'E2-010', 'giulia.esposito@unisa.it',   'LEZIONE',   'Basi di dati',                                      3, 2, '14:00', '16:00', 'a1000000-0000-4000-8000-000000000003'),
    ('b1000000-0000-4000-8000-000000000012', 'E2-010', 'giulia.esposito@unisa.it',   'LEZIONE',   'Basi di dati',                                      4, 2, '14:00', '16:00', 'a1000000-0000-4000-8000-000000000003'),
    -- Settimana 1
    ('b1000000-0000-4000-8000-000000000013', 'E2-001', 'chiara.amato@unisa.it',      'SEMINARIO', 'Seminario: reti neurali per la visione artificiale', 1, 0, '15:00', '17:00', NULL),
    ('b1000000-0000-4000-8000-000000000014', 'E1-101', 'sara.conti@unisa.it',        'LEZIONE',   'Fisica I',                                          1, 0, '11:00', '13:00', NULL),
    ('b1000000-0000-4000-8000-000000000015', 'E2-011', 'luca.barbieri@unisa.it',     'LEZIONE',   'Programmazione a oggetti',                          1, 1, '09:00', '11:00', NULL),
    ('b1000000-0000-4000-8000-000000000016', 'E1-002', 'davide.gallo@unisa.it',      'ESAME',     'Esame di Elettrotecnica',                           1, 1, '14:00', '17:00', NULL),
    ('b1000000-0000-4000-8000-000000000017', 'E3-105', 'marco.colombo@unisa.it',     'LEZIONE',   'Sistemi operativi',                                 1, 2, '08:30', '10:30', NULL),
    ('b1000000-0000-4000-8000-000000000018', 'E1-001', 'roberto.damico@unisa.it',    'LEZIONE',   'Controlli automatici',                              1, 3, '09:00', '11:00', NULL),
    ('b1000000-0000-4000-8000-000000000019', 'E2-104', 'anna.deluca@unisa.it',       'LEZIONE',   'Elettronica analogica - laboratorio',               1, 3, '14:00', '17:00', NULL),
    ('b1000000-0000-4000-8000-000000000020', 'E2-001', 'valentina.greco@unisa.it',   'ALTRO',     'Consiglio di Dipartimento',                         1, 4, '10:00', '12:00', NULL),
    -- Settimana 2
    ('b1000000-0000-4000-8000-000000000021', 'E1-102', 'stefano.ferrara@unisa.it',   'LEZIONE',   'Calcolo numerico',                                  2, 0, '11:00', '13:00', NULL),
    ('b1000000-0000-4000-8000-000000000022', 'E3-105', 'matteo.lombardi@unisa.it',   'ESAME',     'Esame di Fondamenti di informatica',                2, 0, '14:30', '17:30', NULL),
    ('b1000000-0000-4000-8000-000000000023', 'E2-010', 'federica.mancini@unisa.it',  'LEZIONE',   'Laboratorio di programmazione',                     2, 1, '09:00', '11:00', NULL),
    ('b1000000-0000-4000-8000-000000000024', 'E1-001', 'alessandro.marino@unisa.it', 'ESAME',     'Esame di Analisi matematica II',                    2, 2, '09:00', '12:00', NULL),
    ('b1000000-0000-4000-8000-000000000025', 'E2-001', 'silvia.moretti@unisa.it',    'SEMINARIO', 'Seminario: sicurezza delle reti',                   2, 2, '16:30', '18:30', NULL),
    ('b1000000-0000-4000-8000-000000000026', 'E3-002', 'giovanni.ricci@unisa.it',    'LEZIONE',   'Fisica II',                                         2, 3, '11:00', '13:00', NULL),
    ('b1000000-0000-4000-8000-000000000027', 'E2-011', 'antonio.romano@unisa.it',    'LEZIONE',   'Algoritmi e strutture dati',                        2, 3, '14:00', '16:00', NULL),
    ('b1000000-0000-4000-8000-000000000028', 'E1-101', 'andrea.russo@unisa.it',      'LEZIONE',   'Telecomunicazioni',                                 2, 4, '09:00', '11:00', NULL),
    -- Settimana 3
    ('b1000000-0000-4000-8000-000000000029', 'E2-104', 'francesca.russo@unisa.it',   'LEZIONE',   'Misure elettroniche',                               3, 0, '14:00', '16:00', NULL),
    ('b1000000-0000-4000-8000-000000000030', 'E1-002', 'giuseppe.santoro@unisa.it',  'LEZIONE',   'Ricerca operativa',                                 3, 1, '09:00', '11:00', NULL),
    ('b1000000-0000-4000-8000-000000000031', 'E2-001', 'chiara.amato@unisa.it',      'ALTRO',     'Open day delle lauree magistrali',                  3, 1, '14:00', '18:30', NULL),
    ('b1000000-0000-4000-8000-000000000032', 'E3-105', 'luca.barbieri@unisa.it',     'ESAME',     'Esame di Programmazione a oggetti',                 3, 2, '09:00', '12:00', NULL),
    ('b1000000-0000-4000-8000-000000000033', 'E1-001', 'sara.conti@unisa.it',        'ESAME',     'Esame di Fisica I',                                 3, 3, '14:00', '17:00', NULL),
    ('b1000000-0000-4000-8000-000000000034', 'E2-010', 'marco.colombo@unisa.it',     'LEZIONE',   'Sistemi operativi - esercitazione',                 3, 3, '09:00', '11:00', NULL),
    ('b1000000-0000-4000-8000-000000000035', 'E3-002', 'davide.gallo@unisa.it',      'LEZIONE',   'Elettrotecnica',                                    3, 4, '09:00', '11:00', NULL),
    -- Settimana 4
    ('b1000000-0000-4000-8000-000000000036', 'E1-101', 'roberto.damico@unisa.it',    'ESAME',     'Esame di Controlli automatici',                     4, 0, '14:00', '17:00', NULL),
    ('b1000000-0000-4000-8000-000000000037', 'E2-011', 'anna.deluca@unisa.it',       'LEZIONE',   'Elettronica digitale',                              4, 1, '14:00', '16:00', NULL),
    ('b1000000-0000-4000-8000-000000000038', 'E2-001', 'valentina.greco@unisa.it',   'SEMINARIO', 'Seminario: etica dell''intelligenza artificiale',   4, 2, '10:00', '12:00', NULL),
    ('b1000000-0000-4000-8000-000000000039', 'E1-102', 'stefano.ferrara@unisa.it',   'ESAME',     'Esame di Calcolo numerico',                         4, 2, '09:00', '12:00', NULL),
    ('b1000000-0000-4000-8000-000000000040', 'E3-105', 'matteo.lombardi@unisa.it',   'LEZIONE',   'Fondamenti di informatica',                         4, 3, '11:00', '13:00', NULL),
    ('b1000000-0000-4000-8000-000000000041', 'E1-002', 'federica.mancini@unisa.it',  'ALTRO',     'Tutorato di Laboratorio di programmazione',         4, 3, '15:00', '17:00', NULL),
    ('b1000000-0000-4000-8000-000000000042', 'E2-104', 'alessandro.marino@unisa.it', 'LEZIONE',   'Analisi matematica II - esercitazione',             4, 4, '09:00', '11:00', NULL),
    ('b1000000-0000-4000-8000-000000000043', 'E1-001', 'silvia.moretti@unisa.it',    'LEZIONE',   'Reti di calcolatori',                               4, 4, '11:00', '13:00', NULL)
) AS v(id, aula, docente, tipo, denominazione, settimana, giorno, inizio, fine, serie);

COMMIT;
