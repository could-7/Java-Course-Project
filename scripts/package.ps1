Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$ProjectRoot = Split-Path -Parent $PSScriptRoot
$OutMain = Join-Path $ProjectRoot 'out\main'
$ResourcesDir = Join-Path $ProjectRoot 'resources'
$JarPath = Join-Path $ProjectRoot 'out\tactical-tank-arena.jar'
$MainClass = 'com.tankarena.TankArenaApplication'
$MainClassFile = Join-Path $OutMain 'com\tankarena\TankArenaApplication.class'

& (Join-Path $PSScriptRoot 'build.ps1')
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

if (-not (Test-Path -Path $MainClassFile)) {
    Write-Error "Error: $MainClass has not been compiled yet. Cannot package JAR."
    exit 1
}

$JarArgs = @('cfe', $JarPath, $MainClass, '-C', $OutMain, '.')

if (Test-Path -Path $ResourcesDir) {
    $ResourceFiles = @(Get-ChildItem -Path $ResourcesDir -File -Recurse | Where-Object { -not $_.Name.StartsWith('.') })
    if ($ResourceFiles.Count -gt 0) {
        Write-Host "Bundling $($ResourceFiles.Count) resource file(s) for built-in fallback..."
        foreach ($File in $ResourceFiles) {
            $RelPath = $File.FullName.Substring($ResourcesDir.Length).TrimStart('\', '/')
            $JarArgs += @('-C', $ResourcesDir, $RelPath)
        }
    }
}

& jar @JarArgs
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

Write-Host "Packaged JAR: $JarPath"
