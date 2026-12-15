Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$ProjectRoot = Split-Path -Parent $PSScriptRoot
$OutMain = Join-Path $ProjectRoot 'out\main'
$MainClass = 'com.tankarena.TankArenaApplication'
$MainClassFile = Join-Path $OutMain 'com\tankarena\TankArenaApplication.class'

if (-not (Test-Path -Path $OutMain)) {
    & (Join-Path $PSScriptRoot 'build.ps1')
    if ($LASTEXITCODE -ne 0) {
        exit $LASTEXITCODE
    }
}

if (-not (Test-Path -Path $MainClassFile)) {
    Write-Error "Error: $MainClass has not been compiled yet. Implement TankArenaApplication.java and run .\scripts\build.ps1."
    exit 1
}

Push-Location $ProjectRoot
try {
    & java -cp $OutMain $MainClass @args
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
