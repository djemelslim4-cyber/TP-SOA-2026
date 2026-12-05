# =====================================================================
# SangLink : installe les outils manquants (sans droits administrateur)
# puis démarre tout le projet avec demarrer-sanglink.ps1.
#   - JDK 17 (Eclipse Temurin)  -> %USERPROFILE%\outils\jdk17
#   - Maven 3.9.9               -> %USERPROFILE%\outils\maven
#   - Tomcat 10.1.34            -> %USERPROFILE%\outils\tomcat10
# Les outils déjà installés ne sont pas retéléchargés.
# =====================================================================
$ErrorActionPreference = "Stop"
$ProgressPreference = "SilentlyContinue"          # téléchargements beaucoup plus rapides
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

$outils = Join-Path $env:USERPROFILE "outils"
New-Item -ItemType Directory -Force -Path $outils | Out-Null

function Installer($nom, $url, $dossierFinal, $fichierTest) {
    if (Test-Path (Join-Path $dossierFinal $fichierTest)) {
        Write-Host "$nom déjà installé : $dossierFinal" -ForegroundColor Green
        return
    }
    Write-Host "Téléchargement de $nom ..." -ForegroundColor Cyan
    $zip = Join-Path $env:TEMP "$nom.zip"
    Invoke-WebRequest -Uri $url -OutFile $zip -UseBasicParsing
    $tmp = Join-Path $env:TEMP "$nom-extrait"
    if (Test-Path $tmp) { Remove-Item $tmp -Recurse -Force }
    Expand-Archive -Path $zip -DestinationPath $tmp -Force
    $interne = Get-ChildItem $tmp -Directory | Select-Object -First 1   # le zip contient un seul dossier
    if (Test-Path $dossierFinal) { Remove-Item $dossierFinal -Recurse -Force }
    Move-Item $interne.FullName $dossierFinal
    Remove-Item $zip, $tmp -Recurse -Force
    Write-Host "$nom installé : $dossierFinal" -ForegroundColor Green
}

$jdk    = Join-Path $outils "jdk17"
$maven  = Join-Path $outils "maven"
$tomcat = Join-Path $outils "tomcat10"

Installer "jdk17"  "https://api.adoptium.net/v3/binary/latest/17/ga/windows/x64/jdk/hotspot/normal/eclipse" $jdk "bin\java.exe"
Installer "maven"  "https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip" $maven "bin\mvn.cmd"
Installer "tomcat" "https://archive.apache.org/dist/tomcat/tomcat-10/v10.1.34/bin/apache-tomcat-10.1.34-windows-x64.zip" $tomcat "bin\startup.bat"

# Java 17 et Maven pour cette fenêtre (et pour les fenêtres qu'elle ouvre)
$env:JAVA_HOME = $jdk
$env:Path = "$jdk\bin;$maven\bin;$env:Path"

# MySQL : XAMPP s'il existe, sinon MariaDB portable (le moteur MySQL livré avec XAMPP)
$mariadb = Join-Path $outils "mariadb"
$donnees = Join-Path $outils "mariadb-data"
if (Test-Path "C:\xampp\mysql\bin\mysql.exe") {
    $client = "C:\xampp\mysql\bin\mysql.exe"
    $serveur = "C:\xampp\mysql\bin\mysqld.exe"; $argsServeur = @("--console")
} else {
    Installer "mariadb" "https://archive.mariadb.org/mariadb-11.4.4/winx64-packages/mariadb-11.4.4-winx64.zip" $mariadb "bin\mariadbd.exe"
    if (-not (Test-Path (Join-Path $donnees "mysql"))) {
        Write-Host "Initialisation de la base MariaDB (root sans mot de passe) ..." -ForegroundColor Cyan
        & "$mariadb\bin\mariadb-install-db.exe" "--datadir=$donnees" | Out-Host
    }
    $client = "$mariadb\bin\mariadb.exe"
    $serveur = "$mariadb\bin\mariadbd.exe"; $argsServeur = @("--datadir=$donnees", "--console")
}

$mysqlActif = (Test-NetConnection localhost -Port 3306 -WarningAction SilentlyContinue).TcpTestSucceeded
if (-not $mysqlActif) {
    Write-Host "Démarrage du serveur MySQL/MariaDB (fenêtre réduite, à laisser ouverte) ..." -ForegroundColor Cyan
    Start-Process $serveur -ArgumentList $argsServeur -WindowStyle Minimized
    for ($i = 0; $i -lt 30 -and -not (Test-NetConnection localhost -Port 3306 -WarningAction SilentlyContinue).TcpTestSucceeded; $i++) { Start-Sleep 1 }
}

& (Join-Path $PSScriptRoot "demarrer-sanglink.ps1") -MySql $client -Tomcat $tomcat
