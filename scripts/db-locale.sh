#!/usr/bin/env bash
# =============================================================================
# Crea e mette in funzione il database PostgreSQL locale di IsItFree? (macOS e Linux).
# IsItFree? - Uni Room Booking, Gruppo 01.
# Autore: Federica Salerno - 10 dicembre 2026 - versione 1.0
#
# Uso:  bash scripts/db-locale.sh [opzioni]       (bash scripts/db-locale.sh --help)
#
# Lo script si può eseguire più volte: crea solo ciò che manca e non cancella
# dati (salvo --azzera, che chiede conferma). Passi:
#   1. trova psql e verifica che il server PostgreSQL risponda; se è fermo prova
#      ad avviarlo (brew services, systemctl o pg_ctl);
#   2. chiede la password del superutente di PostgreSQL senza mostrarla e la usa
#      solo nei comandi psql di questo processo (variabile PGPASSWORD); con
#      --sudo non la chiede e usa "sudo -u <superutente>" (Linux);
#   3. crea, se mancano, i ruoli isitfree e isitfree_test e i database con lo
#      stesso nome (proprietari i rispettivi ruoli). Le password dei ruoli sono
#      quelle già scritte nei file di configurazione, se esistono; altrimenti
#      sono generate a caso e scritte SOLO nei file ignorati da git;
#   4. applica lo schema (src/main/resources/.../persistenza/jdbc/schema.sql) a
#      entrambi i database;
#   5. con --azzera svuota le tabelle di isitfree (dopo conferma); con
#      --dati-demo carica scripts/dati-demo.sql in isitfree, solo se è vuoto;
#   6. crea o aggiorna configurazione.properties e configurazione-test.properties
#      (solo le chiavi db.*: la sezione SMTP non è toccata);
#   7. stampa un riepilogo con ciò che resta da compilare a mano.
# =============================================================================

set -euo pipefail

# ------------------------------------------------------------------ costanti

readonly RUOLO_APPLICAZIONE="isitfree"
readonly RUOLO_TEST="isitfree_test"
readonly SEGNAPOSTO_PASSWORD="PASSWORD"
readonly LUNGHEZZA_PASSWORD=24
readonly CARATTERI_PASSWORD="ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789"
readonly SECONDI_ATTESA_SERVER=30
readonly TABELLE_DA_SVUOTARE="prenotazione, serie, aula_dotazione, aula, docente"

CARTELLA_SCRIPT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
RADICE="$(cd "$CARTELLA_SCRIPT/.." && pwd)"
readonly CARTELLA_SCRIPT RADICE
readonly FILE_SCHEMA="$RADICE/src/main/resources/it/unisa/diem/isitfree/persistenza/jdbc/schema.sql"
readonly FILE_DATI_DEMO="$CARTELLA_SCRIPT/dati-demo.sql"
readonly FILE_CONFIGURAZIONE="$RADICE/configurazione.properties"
readonly FILE_CONFIGURAZIONE_TEST="$RADICE/configurazione-test.properties"
readonly FILE_ESEMPIO="$RADICE/configurazione-esempio.properties"
readonly FILE_ESEMPIO_TEST="$RADICE/configurazione-test-esempio.properties"

# ------------------------------------------------------------------- opzioni

SUPERUTENTE="postgres"
HOST_DB="localhost"
PORTA=5432
DATI_DEMO=0
AZZERA=0
USA_SUDO=0

uso() {
    cat <<'FINE'
Uso: bash scripts/db-locale.sh [opzioni]

  --superutente NOME  superutente di PostgreSQL (predefinito: postgres;
                      con Homebrew di solito è il proprio nome utente: "$USER")
  --porta NUMERO      porta del server (predefinita: 5432)
  --sudo              (Linux) esegue i comandi da superutente con
                      "sudo -u <superutente>" invece di chiedere la password
  --dati-demo         carica i dati dimostrativi nel database isitfree, se è vuoto
  --azzera            svuota prima le tabelle del database isitfree (chiede conferma)
  -h, --help          mostra questo aiuto
FINE
}

errore() {
    printf '\nERRORE: %s\n' "$1" >&2
    exit 1
}

while [ $# -gt 0 ]; do
    case "$1" in
        --superutente) [ $# -ge 2 ] || errore "manca il valore di --superutente"; SUPERUTENTE="$2"; shift 2 ;;
        --superutente=*) SUPERUTENTE="${1#*=}"; shift ;;
        --porta) [ $# -ge 2 ] || errore "manca il valore di --porta"; PORTA="$2"; shift 2 ;;
        --porta=*) PORTA="${1#*=}"; shift ;;
        --sudo) USA_SUDO=1; shift ;;
        --dati-demo) DATI_DEMO=1; shift ;;
        --azzera) AZZERA=1; shift ;;
        -h|--help) uso; exit 0 ;;
        *) errore "opzione sconosciuta: $1 (usare --help)" ;;
    esac
done
case "$PORTA" in
    ''|*[!0-9]*) errore "la porta deve essere un numero intero tra 1 e 65535" ;;
esac
if [ "$PORTA" -lt 1 ] || [ "$PORTA" -gt 65535 ]; then
    errore "la porta deve essere un numero intero tra 1 e 65535"
fi

# ------------------------------------------------------------------ funzioni

PASSWORD_SUPERUTENTE=""
RIEPILOGO=()

pulisci() {
    PASSWORD_SUPERUTENTE=""
    unset PGPASSWORD 2>/dev/null || true
}
trap pulisci EXIT

passo() {
    printf '\n== %s\n' "$1"
}

trova_psql() {
    if command -v psql >/dev/null 2>&1; then
        command -v psql
        return 0
    fi
    local trovato="" candidato
    for candidato in \
        /opt/homebrew/opt/postgresql*/bin/psql \
        /usr/local/opt/postgresql*/bin/psql \
        /opt/homebrew/bin/psql \
        /usr/local/bin/psql \
        /Applications/Postgres.app/Contents/Versions/latest/bin/psql \
        /Library/PostgreSQL/*/bin/psql \
        /usr/lib/postgresql/*/bin/psql \
        /usr/pgsql-*/bin/psql; do
        if [ -x "$candidato" ]; then
            trovato="$candidato"
        fi
    done
    [ -n "$trovato" ] && printf '%s\n' "$trovato"
    return 0
}

server_pronto() {
    if [ -x "$PG_ISREADY" ]; then
        "$PG_ISREADY" -h "$HOST_DB" -p "$PORTA" -t 3 >/dev/null 2>&1
        return $?
    fi
    # Senza pg_isready: un rifiuto per la password vuol dire che il server risponde.
    local uscita
    uscita="$(PGPASSWORD="" "$PSQL" -X -q -w -h "$HOST_DB" -p "$PORTA" -U "$SUPERUTENTE" \
        -d postgres -c 'SELECT 1' 2>&1)" && return 0
    case "$uscita" in
        *password*|*authentication*|*autenticazione*) return 0 ;;
    esac
    return 1
}

avvia_server() {
    if [ "$(uname -s)" = "Darwin" ] && command -v brew >/dev/null 2>&1; then
        local servizio
        servizio="$(brew services list 2>/dev/null | awk '$1 ~ /^postgresql/ { print $1; exit }')"
        if [ -n "$servizio" ]; then
            echo "Avvio con: brew services start $servizio"
            brew services start "$servizio" && return 0
        fi
    fi
    if command -v systemctl >/dev/null 2>&1 && [ -d /run/systemd/system ]; then
        echo "Avvio con: sudo systemctl start postgresql (può chiedere la password di sudo)"
        sudo systemctl start postgresql && return 0
    fi
    if [ -n "${PGDATA:-}" ] && [ -x "$CARTELLA_PSQL/pg_ctl" ]; then
        echo "Avvio con: pg_ctl -D \"$PGDATA\" start"
        "$CARTELLA_PSQL/pg_ctl" -D "$PGDATA" -l "$PGDATA/server.log" start && return 0
    fi
    return 1
}

# Comandi psql da superutente: con la password (solo nella variabile
# PGPASSWORD di questo comando) oppure, con --sudo, con l'utente del sistema.
psql_superutente() {
    if [ "$USA_SUDO" -eq 1 ]; then
        (cd / && sudo -u "$SUPERUTENTE" "$PSQL" -X -q -w -v ON_ERROR_STOP=1 -p "$PORTA" -d postgres "$@")
    else
        PGPASSWORD="$PASSWORD_SUPERUTENTE" "$PSQL" -X -q -w -v ON_ERROR_STOP=1 \
            -h "$HOST_DB" -p "$PORTA" -U "$SUPERUTENTE" -d postgres "$@"
    fi
}

# Comandi psql con un ruolo dell'applicazione: $1 ruolo (e database), $2 password.
psql_ruolo() {
    local ruolo="$1" password="$2"
    shift 2
    PGPASSWORD="$password" "$PSQL" -X -q -w -v ON_ERROR_STOP=1 \
        -h "$HOST_DB" -p "$PORTA" -U "$ruolo" -d "$ruolo" "$@"
}

leggi_proprieta() {
    local file="$1" chiave="$2"
    [ -f "$file" ] || return 0
    awk -v k="$chiave" '
        {
            riga = $0; sub(/\r$/, "", riga)
            s = riga; sub(/^[ \t]+/, "", s)
            if (index(s, k) == 1) {
                resto = substr(s, length(k) + 1); sub(/^[ \t]+/, "", resto)
                primo = substr(resto, 1, 1)
                if (primo == "=" || primo == ":") {
                    valore = substr(resto, 2); sub(/^[ \t]+/, "", valore); sub(/[ \t]+$/, "", valore)
                    print valore
                    exit
                }
            }
        }' "$file"
}

nuova_password() {
    head -c 1000 /dev/urandom | LC_ALL=C tr -dc "$CARATTERI_PASSWORD" | cut -c "1-$LUNGHEZZA_PASSWORD"
}

# Password del ruolo $1: quella del file $2 se riguarda lo stesso ruolo,
# altrimenti una nuova password casuale. Imposta PASSWORD_RUOLO e ORIGINE_PASSWORD.
password_ruolo() {
    local ruolo="$1" file="$2" utente password
    utente="$(leggi_proprieta "$file" db.utente)"
    password="$(leggi_proprieta "$file" db.password)"
    if [ "$utente" = "$ruolo" ] && [ -n "$password" ] && [ "$password" != "$SEGNAPOSTO_PASSWORD" ]; then
        PASSWORD_RUOLO="$password"
        ORIGINE_PASSWORD="ripresa da $(basename "$file")"
    else
        PASSWORD_RUOLO="$(nuova_password)"
        ORIGINE_PASSWORD="generata ora"
    fi
}

prepara_ruolo_e_database() {
    local nome="$1" password="$2" esiste stato_ruolo stato_database password_sql
    password_sql="$(printf '%s' "$password" | sed "s/'/''/g")"
    esiste="$(psql_superutente -tA -c "SELECT 1 FROM pg_roles WHERE rolname = '$nome'")" \
        || errore "controllo del ruolo $nome non riuscito"
    if [ "$esiste" = "1" ]; then
        printf "ALTER ROLE %s WITH LOGIN PASSWORD '%s';\n" "$nome" "$password_sql" | psql_superutente \
            || errore "aggiornamento del ruolo $nome non riuscito"
        stato_ruolo="già presente, password allineata al file"
    else
        printf "CREATE ROLE %s WITH LOGIN PASSWORD '%s';\n" "$nome" "$password_sql" | psql_superutente \
            || errore "creazione del ruolo $nome non riuscita"
        stato_ruolo="creato"
    fi
    esiste="$(psql_superutente -tA -c "SELECT 1 FROM pg_database WHERE datname = '$nome'")" \
        || errore "controllo del database $nome non riuscito"
    if [ "$esiste" = "1" ]; then
        psql_superutente -c "ALTER DATABASE $nome OWNER TO $nome" \
            || errore "assegnazione del database $nome non riuscita"
        stato_database="già presente"
    else
        psql_superutente -c "CREATE DATABASE $nome OWNER $nome" \
            || errore "creazione del database $nome non riuscita"
        stato_database="creato"
    fi
    echo "Ruolo $nome: $stato_ruolo; database $nome: $stato_database."
    RIEPILOGO+=("Ruolo $nome: $stato_ruolo; database $nome: $stato_database.")
}

# Scrive nel file $1 (creato da $2 se manca) le chiavi db.* per il database $3
# con password $4, lasciando invariate tutte le altre righe. Imposta STATO_FILE.
imposta_parametri_database() {
    local file="$1" esempio="$2" database="$3" password="$4" chiave valore temporaneo
    if [ -f "$file" ]; then
        STATO_FILE="aggiornato (solo le chiavi db.*)"
    else
        if [ -f "$esempio" ]; then
            cp "$esempio" "$file"
        else
            echo "# File creato da scripts/db-locale.sh: non pubblicarlo nel repository." > "$file"
        fi
        STATO_FILE="creato"
    fi
    chmod 600 "$file"
    for chiave in db.url db.utente db.password; do
        case "$chiave" in
            db.url) valore="jdbc:postgresql://$HOST_DB:$PORTA/$database" ;;
            db.utente) valore="$database" ;;
            db.password) valore="$password" ;;
        esac
        temporaneo="$(mktemp "$file.XXXXXX")"
        awk -v k="$chiave" -v v="$valore" '
            BEGIN { fatto = 0 }
            {
                riga = $0; sub(/\r$/, "", riga)
                s = riga; sub(/^[ \t]+/, "", s)
                if (!fatto && index(s, k) == 1) {
                    resto = substr(s, length(k) + 1); sub(/^[ \t]+/, "", resto)
                    primo = substr(resto, 1, 1)
                    if (primo == "=" || primo == ":") { print k "=" v; fatto = 1; next }
                }
                print riga
            }
            END { if (!fatto) print k "=" v }' "$file" > "$temporaneo"
        mv "$temporaneo" "$file"
    done
}

# ----------------------------------------------------------------- programma

export PGCLIENTENCODING=UTF8
export PGOPTIONS="-c client_min_messages=warning"

echo "IsItFree? - preparazione del database PostgreSQL locale"

# 1. psql e server ------------------------------------------------------------
passo "1/7 Ricerca di PostgreSQL"
PSQL="$(trova_psql)"
[ -n "$PSQL" ] || errore "psql non trovato. Installare PostgreSQL (macOS: brew install postgresql@16; \
Debian/Ubuntu: sudo apt install postgresql) oppure aggiungere la sua cartella bin al PATH."
CARTELLA_PSQL="$(dirname "$PSQL")"
PG_ISREADY="$CARTELLA_PSQL/pg_isready"
echo "psql: $PSQL"
for file in "$FILE_SCHEMA" "$FILE_ESEMPIO" "$FILE_ESEMPIO_TEST"; do
    [ -f "$file" ] || errore "file del progetto non trovato: $file. Lo script deve restare nella cartella scripts del progetto."
done

if ! server_pronto; then
    echo "Il server non risponde su $HOST_DB:$PORTA: provo ad avviarlo."
    avvia_server || errore "impossibile avviare PostgreSQL automaticamente. Avviarlo a mano \
(macOS: brew services start postgresql@16; Linux: sudo systemctl start postgresql; \
altrimenti: pg_ctl -D <cartella dei dati> start) e rilanciare lo script."
    pronto=0
    for _ in $(seq 1 "$SECONDI_ATTESA_SERVER"); do
        sleep 1
        if server_pronto; then
            pronto=1
            break
        fi
    done
    [ "$pronto" -eq 1 ] || errore "il server è stato avviato ma non risponde su $HOST_DB:$PORTA."
    RIEPILOGO+=("Server PostgreSQL avviato.")
fi
echo "Il server risponde su $HOST_DB:$PORTA."

# 2. Accesso come superutente ---------------------------------------------------
passo "2/7 Accesso come superutente '$SUPERUTENTE'"
if [ "$USA_SUDO" -eq 0 ]; then
    printf "Password del superutente '%s' (invio se non è richiesta): " "$SUPERUTENTE"
    IFS= read -r -s PASSWORD_SUPERUTENTE || true
    echo
fi
uscita="$(psql_superutente -tA -c 'SELECT 1' 2>&1)" || errore "accesso come '$SUPERUTENTE' non riuscito \
(password errata o utente inesistente; con Homebrew provare --superutente \"\$USER\", su Linux --sudo). \
Messaggio di psql: $uscita"
echo "Accesso riuscito."

# 3. Ruoli e database -------------------------------------------------------------
passo "3/7 Ruoli e database"
password_ruolo "$RUOLO_APPLICAZIONE" "$FILE_CONFIGURAZIONE"
PASSWORD_APPLICAZIONE="$PASSWORD_RUOLO"
RIEPILOGO+=("Password del ruolo $RUOLO_APPLICAZIONE: $ORIGINE_PASSWORD.")
password_ruolo "$RUOLO_TEST" "$FILE_CONFIGURAZIONE_TEST"
PASSWORD_TEST="$PASSWORD_RUOLO"
RIEPILOGO+=("Password del ruolo $RUOLO_TEST: $ORIGINE_PASSWORD.")
PASSWORD_RUOLO=""
prepara_ruolo_e_database "$RUOLO_APPLICAZIONE" "$PASSWORD_APPLICAZIONE"
prepara_ruolo_e_database "$RUOLO_TEST" "$PASSWORD_TEST"
PASSWORD_SUPERUTENTE=""

# 4. Schema -----------------------------------------------------------------------
passo "4/7 Creazione delle tabelle (schema.sql)"
psql_ruolo "$RUOLO_APPLICAZIONE" "$PASSWORD_APPLICAZIONE" -f "$FILE_SCHEMA" \
    || errore "applicazione dello schema al database $RUOLO_APPLICAZIONE non riuscita"
echo "Schema applicato al database $RUOLO_APPLICAZIONE."
psql_ruolo "$RUOLO_TEST" "$PASSWORD_TEST" -f "$FILE_SCHEMA" \
    || errore "applicazione dello schema al database $RUOLO_TEST non riuscita"
echo "Schema applicato al database $RUOLO_TEST."
RIEPILOGO+=("Schema applicato ai database $RUOLO_APPLICAZIONE e $RUOLO_TEST.")

# 5. Azzeramento e dati dimostrativi ----------------------------------------------
passo "5/7 Dati del database isitfree"
if [ "$AZZERA" -eq 1 ]; then
    echo "ATTENZIONE: tutte le aule, i docenti e le prenotazioni del database $RUOLO_APPLICAZIONE saranno cancellati."
    conferma=""
    read -r -p "Scrivere SI per confermare: " conferma || true
    if [ "$conferma" = "SI" ]; then
        psql_ruolo "$RUOLO_APPLICAZIONE" "$PASSWORD_APPLICAZIONE" -c "TRUNCATE TABLE $TABELLE_DA_SVUOTARE" \
            || errore "svuotamento delle tabelle non riuscito"
        echo "Tabelle svuotate."
        RIEPILOGO+=("Tabelle del database $RUOLO_APPLICAZIONE svuotate.")
    else
        echo "Azzeramento annullato: nessun dato cancellato."
        RIEPILOGO+=("Azzeramento annullato.")
    fi
fi
if [ "$DATI_DEMO" -eq 1 ]; then
    righe="$(psql_ruolo "$RUOLO_APPLICAZIONE" "$PASSWORD_APPLICAZIONE" -tA -c \
        'SELECT (SELECT count(*) FROM aula) + (SELECT count(*) FROM docente) + (SELECT count(*) FROM prenotazione) + (SELECT count(*) FROM serie)')" \
        || errore "conteggio delle righe non riuscito"
    if [ "$righe" = "0" ]; then
        psql_ruolo "$RUOLO_APPLICAZIONE" "$PASSWORD_APPLICAZIONE" -f "$FILE_DATI_DEMO" \
            || errore "caricamento dei dati dimostrativi non riuscito"
        echo "Dati dimostrativi caricati."
        RIEPILOGO+=("Dati dimostrativi caricati in isitfree (12 aule, 24 docenti, 43 prenotazioni).")
    else
        echo "Il database $RUOLO_APPLICAZIONE contiene già dati: i dati dimostrativi NON sono stati caricati (usare --azzera --dati-demo per ripartire da zero)."
        RIEPILOGO+=("Dati dimostrativi non caricati: il database non era vuoto.")
    fi
fi
if [ "$AZZERA" -eq 0 ] && [ "$DATI_DEMO" -eq 0 ]; then
    echo "Nessuna operazione richiesta sui dati (opzioni --azzera e --dati-demo non indicate)."
fi

# 6. File di configurazione -------------------------------------------------------
passo "6/7 File di configurazione"
imposta_parametri_database "$FILE_CONFIGURAZIONE" "$FILE_ESEMPIO" "$RUOLO_APPLICAZIONE" "$PASSWORD_APPLICAZIONE"
echo "configurazione.properties: $STATO_FILE."
RIEPILOGO+=("configurazione.properties: $STATO_FILE.")
imposta_parametri_database "$FILE_CONFIGURAZIONE_TEST" "$FILE_ESEMPIO_TEST" "$RUOLO_TEST" "$PASSWORD_TEST"
echo "configurazione-test.properties: $STATO_FILE."
RIEPILOGO+=("configurazione-test.properties: $STATO_FILE.")
PASSWORD_APPLICAZIONE=""
PASSWORD_TEST=""

# 7. Riepilogo --------------------------------------------------------------------
passo "7/7 Riepilogo"
for voce in "${RIEPILOGO[@]}"; do
    echo " - $voce"
done
echo
echo "Da fare a mano:"
host_smtp="$(leggi_proprieta "$FILE_CONFIGURAZIONE" smtp.host)"
if [ -z "$host_smtp" ] || [ "$host_smtp" = "HOST_SMTP" ]; then
    echo " - compilare in configurazione.properties la sezione SMTP (smtp.host, smtp.porta,"
    echo "   smtp.utente, smtp.password, smtp.mittente) con i dati del server SMTP remoto del gruppo;"
else
    echo " - la sezione SMTP di configurazione.properties è già compilata: nulla da fare;"
fi
echo " - facoltativo: per il test di invio e-mail, togliere il # dalle chiavi smtp.* e"
echo "   test.destinatario in configurazione-test.properties e compilarle;"
echo " - non pubblicare i due file .properties (sono già in .gitignore)."
echo
echo "Poi: mvn test (test con il database) e mvn javafx:run (applicazione)."
