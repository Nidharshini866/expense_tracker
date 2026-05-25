# Smart Expense Tracker - Local Shutdown Automator (PowerShell)
# This script shuts down the running Tomcat server.

# ── 1. CONFIGURATION ──────────────────────────────────────────────────────────
$TomcatPath = "" 

if ([string]::IsNullOrEmpty($TomcatPath)) {
    $TomcatPath = $env:CATALINA_HOME
}

if ([string]::IsNullOrEmpty($TomcatPath)) {
    $commonPaths = @(
        "C:\apache-tomcat-*",
        "C:\Program Files\Apache Software Foundation\Tomcat *",
        "C:\tomcat*"
    )
    foreach ($pattern in $commonPaths) {
        $resolved = Resolve-Path $pattern -ErrorAction SilentlyContinue
        if ($resolved) {
            $TomcatPath = $resolved[0].Path
            break
        }
    }
}

if ([string]::IsNullOrEmpty($TomcatPath) -or -not (Test-Path $TomcatPath)) {
    Write-Error "Could not locate Tomcat. Please set the `$TomcatPath variable at the top of this script to your Tomcat directory."
    Exit
}

# ── 2. SHUTDOWN TOMCAT ────────────────────────────────────────────────────────
$ShutdownScript = Join-Path $TomcatPath "bin\shutdown.bat"
if (-not (Test-Path $ShutdownScript)) {
    Write-Error "Could not find shutdown.bat at $ShutdownScript"
    Exit
}

Write-Host "Stopping Tomcat server..." -ForegroundColor Yellow
Start-Process $ShutdownScript -Wait
Write-Host "Tomcat server stopped successfully." -ForegroundColor Green
