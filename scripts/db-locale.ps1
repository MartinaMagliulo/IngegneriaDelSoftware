<#
.SYNOPSIS
    Crea e mette in funzione il database PostgreSQL locale di IsItFree? (Windows).

.DESCRIPTION
    IsItFree? - Uni Room Booking, Gruppo 01.
    Autore: Federica Salerno - 10 dicembre 2026 - versione 1.0

    Lo script si può eseguire più volte: crea solo ciò che manca e non cancella
    dati (salvo l'opzione -Azzera, che chiede conferma). Passi:
      1. trova psql e verifica che il server PostgreSQL risponda; se il servizio
         di Windows è fermo prova ad avviarlo (servono i permessi di amministratore);
      2. chiede la password del superutente di PostgreSQL, senza mostrarla e senza
         salvarla: è usata solo da questo processo (variabile PGPASSWORD, poi cancellata);
      3. crea, se mancano, i ruoli isitfree e isitfree_test e i database con lo
         stesso nome (proprietari i rispettivi ruoli). Le password dei ruoli sono
         quelle già scritte nei file di configurazione, se esistono; altrimenti sono
         generate a caso e scritte SOLO nei file ignorati da git;
      4. applica lo schema (src/main/resources/.../persistenza/jdbc/schema.sql) a
         entrambi i database;
      5. con -Azzera svuota le tabelle di isitfree (dopo conferma); con -DatiDemo
         carica scripts/dati-demo.sql in isitfree, solo se le tabelle sono vuote;
      6. crea o aggiorna configurazione.properties e configurazione-test.properties
         (solo le chiavi db.*: la sezione SMTP non è toccata);
      7. stampa un riepilogo con ciò che resta da compilare a mano.

.PARAMETER Superutente
    Nome del superutente di PostgreSQL (predefinito: postgres).

.PARAMETER HostDb
    Nome del computer del server PostgreSQL (predefinito: localhost).

.PARAMETER Porta
    Porta del server PostgreSQL (predefinita: 5432).

.PARAMETER DatiDemo
    Carica i dati dimostrativi nel database isitfree, se è vuoto.

.PARAMETER Azzera
    Svuota prima le tabelle del database isitfree (chiede conferma).

.EXAMPLE
    powershell -ExecutionPolicy Bypass -File scripts\db-locale.ps1

.EXAMPLE
    powershell -ExecutionPolicy Bypass -File scripts\db-locale.ps1 -Azzera -DatiDemo
#>
[CmdletBinding()]
param(
    [string]$Superutente = 'postgres',
    [string]$HostDb = 'localhost',
    [ValidateRange(1, 65535)]
    [int]$Porta = 5432,
    [switch]$DatiDemo,
    [switch]$Azzera
)

Set-StrictMode -Version 2.0
$ErrorActionPreference = 'Stop'

# ----------------------------------------------------------------- costanti

$RuoloApplicazione = 'isitfree'
$RuoloTest = 'isitfree_test'
$ChiaviDatabase = @('db.url', 'db.utente', 'db.password')
$SegnapostoPassword = 'PASSWORD'
$LunghezzaPassword = 24
$CaratteriPassword = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789'
$SecondiAttesaServer = 30
$Utf8SenzaBom = New-Object System.Text.UTF8Encoding($false)

$Radice = Split-Path -Parent $PSScriptRoot
$FileSchema = Join-Path $Radice 'src\main\resources\it\unisa\diem\isitfree\persistenza\jdbc\schema.sql'
$FileDatiDemo = Join-Path $PSScriptRoot 'dati-demo.sql'
$FileConfigurazione = Join-Path $Radice 'configurazione.properties'
$FileConfigurazioneTest = Join-Path $Radice 'configurazione-test.properties'
$FileEsempio = Join-Path $Radice 'configurazione-esempio.properties'
$FileEsempioTest = Join-Path $Radice 'configurazione-test-esempio.properties'
$TabelleDaSvuotare = 'prenotazione, serie, aula_dotazione, aula, docente'

# Stato raccolto per il riepilogo finale
$Riepilogo = New-Object System.Collections.Generic.List[string]

# ---------------------------------------------------------------- funzioni

function Write-Passo([string]$Testo) {
    Write-Host ''
    Write-Host "== $Testo" -ForegroundColor Cyan
}

function Stop-ConErrore([string]$Messaggio) {
    Write-Host ''
    Write-Host "ERRORE: $Messaggio" -ForegroundColor Red
    exit 1
}

function Find-Psql {
    $comando = Get-Command 'psql.exe' -ErrorAction SilentlyContinue
    if ($comando) {
        return $comando.Source
    }
    $cartella = Join-Path $env:ProgramFiles 'PostgreSQL'
    $trovati = @(Get-ChildItem -Path (Join-Path $cartella '*\bin\psql.exe') -ErrorAction SilentlyContinue |
        Sort-Object -Descending -Property @{ Expression = {
            $versione = 0.0
            [void][double]::TryParse($_.Directory.Parent.Name,
                [Globalization.NumberStyles]::Float, [Globalization.CultureInfo]::InvariantCulture,
                [ref]$versione)
            $versione
        } })
    if ($trovati.Count -gt 0) {
        return $trovati[0].FullName
    }
    return $null
}

function Test-Server {
    if (Test-Path -LiteralPath $script:PgIsReady) {
        & $script:PgIsReady -h $HostDb -p $Porta -t 3 | Out-Null
        return ($LASTEXITCODE -eq 0)
    }
    # Senza pg_isready: un tentativo di connessione che fallisce per la
    # password vuol dire comunque che il server risponde.
    $esito = Invoke-Psql -Utente $Superutente -Database 'postgres' -Password '' -Argomenti @('-c', 'SELECT 1')
    return ($esito.Codice -eq 0 -or $esito.Testo -match 'password|autenticazione|authentication')
}

function Test-Amministratore {
    $identita = [Security.Principal.WindowsIdentity]::GetCurrent()
    $principale = New-Object Security.Principal.WindowsPrincipal($identita)
    return $principale.IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)
}

function ConvertTo-TestoInChiaro([Security.SecureString]$Segreto) {
    $puntatore = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($Segreto)
    try {
        return [Runtime.InteropServices.Marshal]::PtrToStringBSTR($puntatore)
    } finally {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($puntatore)
    }
}

# Esegue psql. La password è messa in PGPASSWORD solo per la durata della
# chiamata e poi tolta; le istruzioni con password passano dallo standard
# input, così non compaiono nella riga di comando del processo.
function Invoke-Psql {
    param(
        [string]$Utente,
        [string]$Database,
        [string]$Password,
        [string[]]$Argomenti,
        [string]$Ingresso = $null
    )
    $base = @('-X', '-q', '-w', '-v', 'ON_ERROR_STOP=1', '-h', $HostDb, '-p', "$Porta",
        '-U', $Utente, '-d', $Database)
    $precedente = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    $env:PGPASSWORD = $Password
    try {
        if ($Ingresso) {
            $uscita = $Ingresso | & $script:Psql @base @Argomenti 2>&1
        } else {
            $uscita = & $script:Psql @base @Argomenti 2>&1
        }
        $codice = $LASTEXITCODE
    } finally {
        Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
        $ErrorActionPreference = $precedente
    }
    $testo = (@($uscita) | ForEach-Object { "$_" }) -join [Environment]::NewLine
    return New-Object PSObject -Property @{ Codice = $codice; Testo = $testo.Trim() }
}

function Invoke-PsqlSuperutente([string[]]$Argomenti, [string]$Ingresso = $null) {
    $password = ConvertTo-TestoInChiaro $script:PasswordSuperutente
    try {
        return Invoke-Psql -Utente $Superutente -Database 'postgres' -Password $password `
            -Argomenti $Argomenti -Ingresso $Ingresso
    } finally {
        $password = $null
    }
}

function Assert-Riuscito($Esito, [string]$Cosa) {
    if ($Esito.Codice -ne 0) {
        Stop-ConErrore "$Cosa non riuscito. Messaggio di psql:$([Environment]::NewLine)$($Esito.Testo)"
    }
}

function Read-Proprieta([string]$File, [string]$Chiave) {
    if (-not (Test-Path -LiteralPath $File)) {
        return $null
    }
    $modello = '^\s*' + [regex]::Escape($Chiave) + '\s*[=:]\s*(.*?)\s*$'
    foreach ($riga in [IO.File]::ReadAllLines($File, $Utf8SenzaBom)) {
        if ($riga -match $modello) {
            return $Matches[1]
        }
    }
    return $null
}

function New-Password {
    $casuali = New-Object byte[] $LunghezzaPassword
    $generatore = [Security.Cryptography.RandomNumberGenerator]::Create()
    try {
        $generatore.GetBytes($casuali)
    } finally {
        $generatore.Dispose()
    }
    return -join ($casuali | ForEach-Object { $CaratteriPassword[$_ % $CaratteriPassword.Length] })
}

# Password del ruolo: quella del file di configurazione, se il file esiste e
# riguarda lo stesso ruolo; altrimenti una nuova password casuale.
function Get-PasswordRuolo([string]$Ruolo, [string]$File) {
    $utente = Read-Proprieta $File 'db.utente'
    $password = Read-Proprieta $File 'db.password'
    if ($utente -eq $Ruolo -and $password -and $password -ne $SegnapostoPassword) {
        return @{ Password = $password; Origine = "ripresa da $(Split-Path -Leaf $File)" }
    }
    return @{ Password = (New-Password); Origine = 'generata ora' }
}

function Initialize-RuoloEDatabase([string]$Nome, [string]$Password) {
    $esiste = Invoke-PsqlSuperutente @('-tA', '-c', "SELECT 1 FROM pg_roles WHERE rolname = '$Nome'")
    Assert-Riuscito $esiste "Controllo del ruolo $Nome"
    $passwordSql = $Password.Replace("'", "''")
    if ($esiste.Testo -eq '1') {
        $istruzione = "ALTER ROLE $Nome WITH LOGIN PASSWORD '$passwordSql';"
        $statoRuolo = 'già presente, password allineata al file'
    } else {
        $istruzione = "CREATE ROLE $Nome WITH LOGIN PASSWORD '$passwordSql';"
        $statoRuolo = 'creato'
    }
    Assert-Riuscito (Invoke-PsqlSuperutente @() $istruzione) "Creazione del ruolo $Nome"

    $esiste = Invoke-PsqlSuperutente @('-tA', '-c', "SELECT 1 FROM pg_database WHERE datname = '$Nome'")
    Assert-Riuscito $esiste "Controllo del database $Nome"
    if ($esiste.Testo -eq '1') {
        Assert-Riuscito (Invoke-PsqlSuperutente @('-c', "ALTER DATABASE $Nome OWNER TO $Nome")) `
            "Assegnazione del database $Nome"
        $statoDatabase = 'già presente'
    } else {
        Assert-Riuscito (Invoke-PsqlSuperutente @('-c', "CREATE DATABASE $Nome OWNER $Nome")) `
            "Creazione del database $Nome"
        $statoDatabase = 'creato'
    }
    Write-Host "Ruolo ${Nome}: $statoRuolo; database ${Nome}: $statoDatabase."
    $Riepilogo.Add("Ruolo ${Nome}: $statoRuolo; database ${Nome}: $statoDatabase.")
}

function Set-ParametriDatabase([string]$File, [string]$Esempio, [string]$Database,
        [string]$Utente, [string]$Password) {
    $valori = @{
        'db.url'      = "jdbc:postgresql://${HostDb}:$Porta/$Database"
        'db.utente'   = $Utente
        'db.password' = $Password
    }
    $nuovo = -not (Test-Path -LiteralPath $File)
    if (-not $nuovo) {
        $righe = [IO.File]::ReadAllLines($File, $Utf8SenzaBom)
    } elseif (Test-Path -LiteralPath $Esempio) {
        $righe = [IO.File]::ReadAllLines($Esempio, $Utf8SenzaBom)
    } else {
        $righe = @('# File creato da scripts/db-locale.ps1: non pubblicarlo nel repository.')
    }
    $risultato = New-Object System.Collections.Generic.List[string]
    $scritte = @{}
    foreach ($riga in $righe) {
        $sostituita = $false
        foreach ($chiave in $ChiaviDatabase) {
            if (-not $scritte.ContainsKey($chiave) -and
                    $riga -match ('^\s*' + [regex]::Escape($chiave) + '\s*[=:]')) {
                $risultato.Add("$chiave=$($valori[$chiave])")
                $scritte[$chiave] = $true
                $sostituita = $true
                break
            }
        }
        if (-not $sostituita) {
            $risultato.Add($riga)
        }
    }
    foreach ($chiave in $ChiaviDatabase) {
        if (-not $scritte.ContainsKey($chiave)) {
            $risultato.Add("$chiave=$($valori[$chiave])")
        }
    }
    [IO.File]::WriteAllLines($File, $risultato.ToArray(), $Utf8SenzaBom)
    if ($nuovo) {
        return 'creato'
    }
    return 'aggiornato (solo le chiavi db.*)'
}

function Test-SmtpDaCompilare([string]$File) {
    $hostSmtp = Read-Proprieta $File 'smtp.host'
    return (-not $hostSmtp -or $hostSmtp -eq 'HOST_SMTP')
}

# ------------------------------------------------------------ programma

$variabiliPrecedenti = @{
    PGCLIENTENCODING = $env:PGCLIENTENCODING
    PGOPTIONS        = $env:PGOPTIONS
}
$OutputEncoding = $Utf8SenzaBom
$env:PGCLIENTENCODING = 'UTF8'
$env:PGOPTIONS = '-c client_min_messages=warning'
$script:PasswordSuperutente = $null

try {
    Write-Host 'IsItFree? - preparazione del database PostgreSQL locale' -ForegroundColor Green

    # 1. psql e server ----------------------------------------------------
    Write-Passo '1/7 Ricerca di PostgreSQL'
    $script:Psql = Find-Psql
    if (-not $script:Psql) {
        Stop-ConErrore ('psql non trovato. Installare PostgreSQL da https://www.postgresql.org/download/windows/ ' +
            "(scegliere anche gli strumenti da riga di comando) oppure aggiungere la sua cartella bin al PATH.")
    }
    $script:PgIsReady = Join-Path (Split-Path -Parent $script:Psql) 'pg_isready.exe'
    Write-Host "psql: $script:Psql"
    foreach ($file in @($FileSchema, $FileEsempio, $FileEsempioTest)) {
        if (-not (Test-Path -LiteralPath $file)) {
            Stop-ConErrore "File del progetto non trovato: $file. Lo script deve restare nella cartella scripts del progetto."
        }
    }

    if (-not (Test-Server)) {
        $servizi = @(Get-Service -Name 'postgresql*' -ErrorAction SilentlyContinue | Sort-Object -Property Name -Descending)
        if ($servizi.Count -eq 0) {
            Stop-ConErrore ("PostgreSQL non risponde su ${HostDb}:$Porta e non risulta installato come servizio di Windows. " +
                'Avviare il server a mano oppure reinstallare PostgreSQL, poi rilanciare lo script.')
        }
        $fermi = @($servizi | Where-Object { $_.Status -ne 'Running' })
        if ($fermi.Count -eq 0) {
            Stop-ConErrore ("Il servizio $($servizi[0].Name) è attivo ma non risponde su ${HostDb}:$Porta. " +
                'Controllare la porta (parametro -Porta) nel file postgresql.conf.')
        }
        $servizio = $fermi[0]
        if (-not (Test-Amministratore)) {
            Stop-ConErrore ("Il servizio $($servizio.Name) di PostgreSQL è fermo e per avviarlo servono i permessi di amministratore. " +
                "Aprire PowerShell con 'Esegui come amministratore' e rilanciare lo script, " +
                "oppure avviare il servizio da services.msc.")
        }
        Write-Host "Avvio del servizio $($servizio.Name)..."
        Start-Service -Name $servizio.Name
        $pronto = $false
        for ($i = 0; $i -lt $SecondiAttesaServer -and -not $pronto; $i++) {
            Start-Sleep -Seconds 1
            $pronto = Test-Server
        }
        if (-not $pronto) {
            Stop-ConErrore "Il servizio $($servizio.Name) è stato avviato ma il server non risponde su ${HostDb}:$Porta."
        }
        $Riepilogo.Add("Servizio $($servizio.Name) avviato.")
    }
    Write-Host "Il server risponde su ${HostDb}:$Porta."

    # 2. Password del superutente ----------------------------------------
    Write-Passo "2/7 Accesso come superutente '$Superutente'"
    $script:PasswordSuperutente = Read-Host -AsSecureString `
        "Password del superutente '$Superutente' (quella scelta all'installazione di PostgreSQL)"
    $prova = Invoke-PsqlSuperutente @('-tA', '-c', 'SELECT 1')
    if ($prova.Codice -ne 0) {
        Stop-ConErrore ("Accesso come '$Superutente' non riuscito (password errata o utente inesistente; " +
            "per un altro superutente usare -Superutente). Messaggio di psql:$([Environment]::NewLine)$($prova.Testo)")
    }
    Write-Host 'Accesso riuscito.'

    # 3. Ruoli e database ------------------------------------------------
    Write-Passo '3/7 Ruoli e database'
    $credenzialiApp = Get-PasswordRuolo $RuoloApplicazione $FileConfigurazione
    $credenzialiTest = Get-PasswordRuolo $RuoloTest $FileConfigurazioneTest
    Initialize-RuoloEDatabase $RuoloApplicazione $credenzialiApp.Password
    Initialize-RuoloEDatabase $RuoloTest $credenzialiTest.Password
    $Riepilogo.Add("Password del ruolo ${RuoloApplicazione}: $($credenzialiApp.Origine).")
    $Riepilogo.Add("Password del ruolo ${RuoloTest}: $($credenzialiTest.Origine).")
    $script:PasswordSuperutente.Dispose()
    $script:PasswordSuperutente = $null

    # 4. Schema ----------------------------------------------------------
    Write-Passo '4/7 Creazione delle tabelle (schema.sql)'
    foreach ($ambiente in @(
            @{ Nome = $RuoloApplicazione; Password = $credenzialiApp.Password },
            @{ Nome = $RuoloTest; Password = $credenzialiTest.Password })) {
        $esito = Invoke-Psql -Utente $ambiente.Nome -Database $ambiente.Nome -Password $ambiente.Password `
            -Argomenti @('-f', $FileSchema)
        Assert-Riuscito $esito "Applicazione dello schema al database $($ambiente.Nome)"
        Write-Host "Schema applicato al database $($ambiente.Nome)."
    }
    $Riepilogo.Add("Schema applicato ai database $RuoloApplicazione e $RuoloTest.")

    # 5. Azzeramento e dati dimostrativi ---------------------------------
    Write-Passo '5/7 Dati del database isitfree'
    if ($Azzera) {
        Write-Host "ATTENZIONE: tutte le aule, i docenti e le prenotazioni del database $RuoloApplicazione saranno cancellati." -ForegroundColor Yellow
        $conferma = Read-Host 'Scrivere SI per confermare'
        if ($conferma -eq 'SI') {
            $esito = Invoke-Psql -Utente $RuoloApplicazione -Database $RuoloApplicazione `
                -Password $credenzialiApp.Password -Argomenti @('-c', "TRUNCATE TABLE $TabelleDaSvuotare")
            Assert-Riuscito $esito 'Svuotamento delle tabelle'
            Write-Host 'Tabelle svuotate.'
            $Riepilogo.Add("Tabelle del database $RuoloApplicazione svuotate.")
        } else {
            Write-Host 'Azzeramento annullato: nessun dato cancellato.'
            $Riepilogo.Add('Azzeramento annullato.')
        }
    }
    if ($DatiDemo) {
        $conteggio = Invoke-Psql -Utente $RuoloApplicazione -Database $RuoloApplicazione `
            -Password $credenzialiApp.Password -Argomenti @('-tA', '-c',
            'SELECT (SELECT count(*) FROM aula) + (SELECT count(*) FROM docente) + (SELECT count(*) FROM prenotazione) + (SELECT count(*) FROM serie)')
        Assert-Riuscito $conteggio 'Conteggio delle righe'
        if ($conteggio.Testo -eq '0') {
            $esito = Invoke-Psql -Utente $RuoloApplicazione -Database $RuoloApplicazione `
                -Password $credenzialiApp.Password -Argomenti @('-f', $FileDatiDemo)
            Assert-Riuscito $esito 'Caricamento dei dati dimostrativi'
            Write-Host 'Dati dimostrativi caricati.'
            $Riepilogo.Add('Dati dimostrativi caricati in isitfree (12 aule, 24 docenti, 43 prenotazioni).')
        } else {
            Write-Host ("Il database $RuoloApplicazione contiene già dati: i dati dimostrativi NON sono stati caricati " +
                '(usare -Azzera -DatiDemo per ripartire da zero).') -ForegroundColor Yellow
            $Riepilogo.Add('Dati dimostrativi non caricati: il database non era vuoto.')
        }
    }
    if (-not $Azzera -and -not $DatiDemo) {
        Write-Host 'Nessuna operazione richiesta sui dati (opzioni -Azzera e -DatiDemo non indicate).'
    }

    # 6. File di configurazione ------------------------------------------
    Write-Passo '6/7 File di configurazione'
    $stato = Set-ParametriDatabase $FileConfigurazione $FileEsempio $RuoloApplicazione `
        $RuoloApplicazione $credenzialiApp.Password
    Write-Host "configurazione.properties: $stato."
    $Riepilogo.Add("configurazione.properties: $stato.")
    $stato = Set-ParametriDatabase $FileConfigurazioneTest $FileEsempioTest $RuoloTest `
        $RuoloTest $credenzialiTest.Password
    Write-Host "configurazione-test.properties: $stato."
    $Riepilogo.Add("configurazione-test.properties: $stato.")

    # 7. Riepilogo -------------------------------------------------------
    Write-Passo '7/7 Riepilogo'
    foreach ($voce in $Riepilogo) {
        Write-Host " - $voce"
    }
    Write-Host ''
    Write-Host 'Da fare a mano:' -ForegroundColor Yellow
    if (Test-SmtpDaCompilare $FileConfigurazione) {
        Write-Host ' - compilare in configurazione.properties la sezione SMTP (smtp.host, smtp.porta,'
        Write-Host '   smtp.utente, smtp.password, smtp.mittente) con i dati del server SMTP remoto del gruppo;'
    } else {
        Write-Host ' - la sezione SMTP di configurazione.properties è già compilata: nulla da fare;'
    }
    Write-Host ' - facoltativo: per il test di invio e-mail, togliere il # dalle chiavi smtp.* e'
    Write-Host '   test.destinatario in configurazione-test.properties e compilarle;'
    Write-Host ' - non pubblicare i due file .properties (sono già in .gitignore).'
    Write-Host ''
    Write-Host 'Poi: mvn test (test con il database) e mvn javafx:run (applicazione).' -ForegroundColor Green
} finally {
    Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
    foreach ($nome in $variabiliPrecedenti.Keys) {
        if ($null -eq $variabiliPrecedenti[$nome]) {
            Remove-Item "Env:$nome" -ErrorAction SilentlyContinue
        } else {
            Set-Item "Env:$nome" $variabiliPrecedenti[$nome]
        }
    }
    if ($script:PasswordSuperutente) {
        $script:PasswordSuperutente.Dispose()
    }
}
