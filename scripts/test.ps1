# Compile the drawing sources and tests with the local JDK, then run TestRunner.
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$out = Join-Path $root 'out/test-classes'

if (Test-Path $out) {
    Remove-Item -Recurse -Force $out
}
New-Item -ItemType Directory -Force -Path $out | Out-Null

$sources = @(
    Get-ChildItem -Path $root -Filter '*.java' -File | ForEach-Object FullName
)
$sources += @(
    Get-ChildItem -Path (Join-Path $root 'tests') -Filter '*.java' -File |
        ForEach-Object FullName
)

& javac -encoding UTF-8 -d $out @sources
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

& java -cp $out TestRunner
exit $LASTEXITCODE
