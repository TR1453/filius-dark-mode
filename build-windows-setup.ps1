param(
    [string]$FiliusInstall = "$env:ProgramFiles\Filius",
    [string]$DarkJar = "$PSScriptRoot\target\filius-dark.jar",
    [string]$MakeNsis = ''
)
$ErrorActionPreference = 'Stop'
if (!$MakeNsis) {
    $candidates = @(
        "$PSScriptRoot\target\tools\nsis-3.11\makensis.exe",
        "${env:ProgramFiles(x86)}\NSIS\makensis.exe",
        "$env:ProgramFiles\NSIS\makensis.exe"
    )
    $MakeNsis = $candidates | Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1
}
if (!$MakeNsis) { throw 'NSIS 3 wird benoetigt. Pfad mit -MakeNsis angeben.' }
$nsisVersion = & $MakeNsis /VERSION
if ($nsisVersion -notmatch '^v3\.') { throw 'NSIS 3 wird benoetigt; die alte gebuendelte NSIS-2-Version ist ungeeignet.' }
$stage = Join-Path $PSScriptRoot ('target\windows-setup-' + [Guid]::NewGuid().ToString('N') + '\payload')
$output = Join-Path $PSScriptRoot 'target\Filius-Dark-Mode-Setup-2.14.0.exe'
. "$PSScriptRoot\windows\Prepare-Package.ps1"
New-FiliusPackage -FiliusInstall $FiliusInstall -DarkJar $DarkJar -Stage $stage -ProjectRoot $PSScriptRoot
& $MakeNsis /V2 "/DSTAGE=$stage" "/DOUTPUT=$output" "$PSScriptRoot\windows\setup.nsi"
if ($LASTEXITCODE -ne 0) { throw 'Setup konnte nicht gebaut werden.' }
Get-Item -LiteralPath $output | Select-Object FullName, Length
