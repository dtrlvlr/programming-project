$ErrorActionPreference = 'Stop'
$ProjectRoot = Split-Path -Parent $PSScriptRoot
cmake -S (Join-Path $ProjectRoot 'native') -B (Join-Path $ProjectRoot 'native/build')
cmake --build (Join-Path $ProjectRoot 'native/build') --config Release
Write-Host 'If using Visual Studio generator, set MATCHER_EXECUTABLE to native/build/Release/matcher_cli.exe.'
