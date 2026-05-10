$ErrorActionPreference = "Stop"

$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $Root

$JarPath = Join-Path $Root "target\mental-followup-system-1.0.0.jar"
$LogPath = Join-Path $Root "target\app.log"
$ErrLogPath = Join-Path $Root "target\app.err.log"
$LoginUrl = "http://localhost:8080/login"
$Jdk17Path = "C:\Program Files\Java\jdk-17"

function Write-Step($Message) {
    Write-Host ""
    Write-Host "==> $Message" -ForegroundColor Cyan
}

function Find-ListeningProcess($Port) {
    Get-NetTCPConnection -LocalPort $Port -ErrorAction SilentlyContinue |
        Where-Object { $_.State -eq "Listen" } |
        Select-Object -First 1
}

function Use-Jdk17 {
    if (Test-Path (Join-Path $Jdk17Path "bin\java.exe")) {
        $env:JAVA_HOME = $Jdk17Path
        $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
        return
    }

    if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME "bin\java.exe"))) {
        $versionText = & (Join-Path $env:JAVA_HOME "bin\java.exe") -version 2>&1
        if ($versionText -match 'version "17\.') {
            $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
            return
        }
    }

    $javaVersion = & java -version 2>&1
    if ($javaVersion -notmatch 'version "17\.') {
        throw "JDK 17 was not found. Install JDK 17 or edit Jdk17Path in start-system.ps1."
    }
}

function Test-NeedBuild {
    if (-not (Test-Path $JarPath)) {
        return $true
    }

    $jarTime = (Get-Item $JarPath).LastWriteTime
    $latestSource = Get-ChildItem -Path @("src", "pom.xml") -Recurse -File |
        Sort-Object LastWriteTime -Descending |
        Select-Object -First 1

    return $latestSource.LastWriteTime -gt $jarTime
}

Write-Host "Mental Follow-up System - One Click Start" -ForegroundColor Green

Write-Step "Project directory"
Write-Host $Root

Write-Step "Checking Java 17"
Use-Jdk17
& java -version

$mysqlConn = Find-ListeningProcess 3306
if ($mysqlConn) {
    Write-Step "MySQL port 3306 is listening"
} else {
    Write-Host ""
    Write-Host "Warning: MySQL port 3306 is not listening. The app can start, but login requires MySQL and initialized data." -ForegroundColor Yellow
}

$portConn = Find-ListeningProcess 8080
if ($portConn) {
    Write-Step "Port 8080 is already listening. Opening login page."
    Write-Host "PID: $($portConn.OwningProcess)"
    Start-Process $LoginUrl
    exit 0
}

if (Test-NeedBuild) {
    Write-Step "Source changed or jar missing. Building jar."
    & mvn clean package -DskipTests
    if ($LASTEXITCODE -ne 0) {
        throw "Maven build failed. See the output above."
    }
} else {
    Write-Step "Jar is up to date. Skipping build."
}

Write-Step "Starting Spring Boot service"
New-Item -ItemType Directory -Force -Path (Join-Path $Root "target") | Out-Null
if (Test-Path $LogPath) { Clear-Content $LogPath }
if (Test-Path $ErrLogPath) { Clear-Content $ErrLogPath }

$process = Start-Process `
    -FilePath (Join-Path $env:JAVA_HOME "bin\java.exe") `
    -ArgumentList @("-jar", $JarPath, "--server.port=8080") `
    -WorkingDirectory $Root `
    -RedirectStandardOutput $LogPath `
    -RedirectStandardError $ErrLogPath `
    -PassThru

Write-Host "Process PID: $($process.Id)"

$ready = $false
for ($i = 0; $i -lt 30; $i++) {
    Start-Sleep -Seconds 1
    if (Find-ListeningProcess 8080) {
        $ready = $true
        break
    }
}

if (-not $ready) {
    Write-Host ""
    Write-Host "Service did not start within 30 seconds. Recent logs:" -ForegroundColor Red
    if (Test-Path $LogPath) { Get-Content $LogPath -Tail 60 }
    if (Test-Path $ErrLogPath) { Get-Content $ErrLogPath -Tail 60 }
    throw "Startup failed."
}

Write-Step "Started successfully. Opening login page."
Write-Host $LoginUrl -ForegroundColor Green
Start-Process $LoginUrl
