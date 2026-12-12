$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    & (Join-Path $PSScriptRoot 'build-darkmode-icon.ps1')
    $runtime = 'C:\Program Files\Filius\java-runtime\bin'
    New-Item -ItemType Directory -Force target\classes | Out-Null
    Get-ChildItem src\main\java -Recurse -Filter *.java | ForEach-Object { '"' + $_.FullName.Replace('\','/') + '"' } | Set-Content target\sources.txt -Encoding utf8
    & "$runtime\javac.exe" -encoding UTF-8 -cp 'C:\Program Files\Filius\filius.jar;C:\Program Files\Filius\lib\*' -d target\classes '@target\sources.txt'
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    python package.py
    if ($LASTEXITCODE -ne 0) { throw 'Packaging failed' }
} finally { Pop-Location }
