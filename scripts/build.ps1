Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$ProjectRoot = Split-Path -Parent $PSScriptRoot
$MainSrc = Join-Path $ProjectRoot 'src\main\java'
$TestSrc = Join-Path $ProjectRoot 'src\test\java'
$OutMain = Join-Path $ProjectRoot 'out\main'
$OutTest = Join-Path $ProjectRoot 'out\test'

New-Item -ItemType Directory -Force -Path $OutMain | Out-Null
New-Item -ItemType Directory -Force -Path $OutTest | Out-Null

$MainSources = @(Get-ChildItem -Path $MainSrc -Filter '*.java' -File -Recurse | Where-Object { $_.Length -gt 0 } | ForEach-Object { $_.FullName })
if ($MainSources.Count -eq 0) {
    Write-Host 'No non-empty Java source files found under src\main\java. Nothing to compile.'
    exit 0
}

Write-Host "Compiling $($MainSources.Count) main source file(s)..."
& javac -encoding UTF-8 -d $OutMain @MainSources
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

$TestSources = @(Get-ChildItem -Path $TestSrc -Filter '*.java' -File -Recurse | Where-Object { $_.Length -gt 0 } | ForEach-Object { $_.FullName })
if ($TestSources.Count -gt 0) {
    Write-Host "Compiling $($TestSources.Count) test source file(s)..."
    & javac -encoding UTF-8 -cp $OutMain -d $OutTest @TestSources
    if ($LASTEXITCODE -ne 0) {
        exit $LASTEXITCODE
    }
} else {
    Write-Host 'No non-empty Java test files found under src\test\java. Skipping tests compilation.'
}

Write-Host 'Build complete.'
