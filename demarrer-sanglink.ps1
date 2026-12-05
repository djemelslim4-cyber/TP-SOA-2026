# =====================================================================
# SangLink : démarrage complet du projet sous PowerShell
# Lancement (depuis le dossier SangLink) :
#   powershell -ExecutionPolicy Bypass -File .\demarrer-sanglink.ps1
# Adapter les deux chemins ci-dessous si besoin.
# =====================================================================
param(
    [string]$MySql  = "C:\xampp\mysql\bin\mysql.exe",           # client MySQL (XAMPP)
    [string]$Tomcat = "C:\apache-tomcat-10.1.34"                # dossier de Tomcat 10.1
)

$ErrorActionPreference = "Stop"
$racine = $PSScriptRoot
Set-Location $racine

function Etape($texte) { Write-Host "`n=== $texte ===" -ForegroundColor Cyan }

# 0. Vérification des outils
Etape "0. Vérification de Java, Maven, MySQL et Tomcat"
java -version
mvn -v | Select-Object -First 1
if (-not (Test-Path $MySql))  { throw "mysql.exe introuvable : $MySql (paramètre -MySql)" }
if (-not (Test-Path "$Tomcat\bin\startup.bat")) { throw "Tomcat introuvable : $Tomcat (paramètre -Tomcat)" }

# 1. Base de données (MySQL / MariaDB doit être démarré)
Etape "1. Création de la base banque_sang"
$OutputEncoding = New-Object System.Text.UTF8Encoding $false     # envoyer les accents correctement
Get-Content database\banque_sang.sql -Raw -Encoding UTF8 | & $MySql -u root --default-character-set=utf8mb4
if ($LASTEXITCODE -ne 0) { throw "Échec du script SQL : MySQL est-il démarré dans XAMPP ?" }

# 2. Partie XML
Etape "2. Validation XSD + requêtes XPath"
Push-Location xml-banque-sang
mvn -q compile exec:java
Pop-Location

# 3. Service SOAP dans une nouvelle fenêtre (il doit rester ouvert)
Etape "3. Démarrage du service SOAP (nouvelle fenêtre)"
# commande encodée en Base64 : le chemin (accents, double espace) est transmis sans être modifié
$cmdSoap = "Set-Location -LiteralPath '$racine\soap-compatibilite'; mvn compile exec:java '-Dexec.mainClass=serveur.ServeurJWS'"
$cmdB64 = [Convert]::ToBase64String([Text.Encoding]::Unicode.GetBytes($cmdSoap))
Start-Process powershell -ArgumentList "-NoExit -EncodedCommand $cmdB64"

# 4. Service REST : construction du .war, déploiement, démarrage de Tomcat
Etape "4. Construction et déploiement du service REST"
Push-Location rest-banque-sang
mvn -q clean package
Copy-Item target\sanglink-rest.war "$Tomcat\webapps\" -Force
Pop-Location
$env:CATALINA_HOME = $Tomcat
Start-Process "$Tomcat\bin\startup.bat" -WorkingDirectory "$Tomcat\bin"

# 5. Attente des deux services
Etape "5. Attente des services"
function Attendre($url, $nom) {
    for ($i = 0; $i -lt 60; $i++) {
        try { Invoke-WebRequest $url -UseBasicParsing -TimeoutSec 3 | Out-Null; Write-Host "$nom prêt : $url" -ForegroundColor Green; return }
        catch { Start-Sleep -Seconds 2 }
    }
    throw "$nom ne répond pas : $url"
}
Attendre "http://localhost:8686/CompatibiliteWS?wsdl" "Service SOAP"
Attendre "http://localhost:8080/sanglink-rest/api/donneurs" "Service REST"

# 6. Interface graphique (wsimport lit le WSDL puis l'application s'ouvre)
Etape "6. Génération du proxy SOAP et lancement de l'interface"
Push-Location client-gui
mvn -q clean compile
mvn -q exec:java
Pop-Location
