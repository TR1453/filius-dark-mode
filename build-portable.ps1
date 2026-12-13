param(
    [string]$FiliusInstall = "$env:ProgramFiles\Filius",
    [string]$DarkJar = "$PSScriptRoot\target\filius-dark.jar",
    [string]$OutputZip = "$PSScriptRoot\target\Filius-Dark-Mode-Portable-Windows-x64.zip"
)
$ErrorActionPreference = 'Stop'
. "$PSScriptRoot\windows\Prepare-Package.ps1"
$stage = Join-Path $PSScriptRoot ('target\portable-build-' + [Guid]::NewGuid().ToString('N') + '\Filius Dark Mode')
New-FiliusPackage -FiliusInstall $FiliusInstall -DarkJar $DarkJar -Stage $stage -ProjectRoot $PSScriptRoot
[System.IO.File]::WriteAllText((Join-Path $stage 'portable.flag'), 'portable')
Copy-Item -LiteralPath "$PSScriptRoot\windows\PORTABLE.txt" -Destination (Join-Path $stage 'README.txt') -Force
Compress-Archive -LiteralPath $stage -DestinationPath $OutputZip -Force
Get-Item -LiteralPath $OutputZip | Select-Object FullName, Length
