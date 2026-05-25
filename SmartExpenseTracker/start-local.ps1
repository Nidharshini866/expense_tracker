# Smart Expense Tracker - Local Startup Automator (PowerShell)
# This script builds the project and starts the Tomcat server.

# ── 1. CONFIGURATION ──────────────────────────────────────────────────────────
# Set your Tomcat installation directory here, or leave it blank to use the CATALINA_HOME environment variable.
$TomcatPath = "" 

# If TomcatPath is not set, try to read CATALINA_HOME
if ([string]::IsNullOrEmpty($TomcatPath)) {
    $TomcatPath = $env:CATALINA_HOME
}

# If still not found, search common installation paths
if ([string]::IsNullOrEmpty($TomcatPath)) {
    $commonPaths = @(
        "C:\apache-tomcat-*",
        "C:\Program Files\Apache Software Foundation\Tomcat *",
        "C:\tomcat*"
    )
    foreach ($pattern in $commonPaths) {
        $resolved = Resolve-Path $pattern -ErrorAction SilentlyContinue
        if ($resolved) {
            # Pick the first matching path
            $TomcatPath = $resolved[0].Path
            break
        }
    }
}

# Validate Tomcat path
if ([string]::IsNullOrEmpty($TomcatPath) -or -not (Test-Path $TomcatPath)) {
    Write-Error "Could not locate Tomcat. Please set the `$TomcatPath variable at the top of this script ($PSCommandPath) to your Tomcat directory."
    Exit
}

Write-Host "Found Tomcat installation at: $TomcatPath" -ForegroundColor Green

# ── 2. BUILD THE APPLICATION ──────────────────────────────────────────────────
Write-Host "Building project with Maven..." -ForegroundColor Cyan
mvn clean package

if ($LASTEXITCODE -ne 0) {
    Write-Error "Maven build failed. Please check the logs."
    Exit
}

$WarFile = "target\SmartExpenseTracker.war"
if (-not (Test-Path $WarFile)) {
    Write-Error "WAR file was not created. Expected: $WarFile"
    Exit
}
Write-Host "Build successful: $WarFile" -ForegroundColor Green

# ── 3. DEPLOY TO TOMCAT ────────────────────────────────────────────────────────
$DeployPath = Join-Path $TomcatPath "webapps"
Write-Host "Deploying WAR to $DeployPath ..." -ForegroundColor Cyan
Copy-Item $WarFile $DeployPath -Force

# ── 4. START TOMCAT ───────────────────────────────────────────────────────────
$StartupScript = Join-Path $TomcatPath "bin\startup.bat"
if (-not (Test-Path $StartupScript)) {
    Write-Error "Could not find startup.bat at $StartupScript"
    Exit
}

Write-Host "Starting Tomcat server..." -ForegroundColor Green
Start-Process $StartupScript

# ── 5. OPEN APPLICATION ──────────────────────────────────────────────────────
$Url = "http://localhost:8080/SmartExpenseTracker/"
Write-Host "Launching web browser at $Url ..." -ForegroundColor Cyan
Start-Sleep -Seconds 3 # Give Tomcat a moment to initialize the context
Start-Process $Url
