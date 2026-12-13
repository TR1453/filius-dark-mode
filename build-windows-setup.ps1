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
if (!(Test-Path -LiteralPath $DarkJar)) { throw 'Dark-Mode-JAR fehlt. Zuerst build-darkmode.ps1 ausfuehren.' }
$stage = Join-Path $PSScriptRoot 'target\windows-setup-2.14.0.3\payload'
$output = Join-Path $PSScriptRoot 'target\Filius-Dark-Mode-Setup-2.14.0.exe'
# Use a fresh staging directory to prevent accidentally packaging local leftovers.
if (Test-Path -LiteralPath $stage) { throw "Staging existiert bereits: $stage. Fuer einen neuen Build einen frischen Checkout verwenden." }
New-Item -ItemType Directory -Force -Path $stage | Out-Null
foreach ($directory in @('java-runtime','lib','config','hilfe','img','images','css','tmpl')) {
    Copy-Item -LiteralPath (Join-Path $FiliusInstall $directory) -Destination $stage -Recurse
}
foreach ($file in @('dependencies.html','licenses.html','project-info.html')) {
    Copy-Item -LiteralPath (Join-Path $FiliusInstall $file) -Destination $stage
}
foreach ($file in @('GPLv2.txt','GPLv3.txt')) {
    Copy-Item -LiteralPath (Join-Path $PSScriptRoot $file) -Destination $stage
}
Copy-Item -LiteralPath $DarkJar -Destination (Join-Path $stage 'filius.jar')
Copy-Item -LiteralPath "$PSScriptRoot\src\main\resources\gfx\darkmode\filius-dark.ico" -Destination $stage
Copy-Item -LiteralPath "$PSScriptRoot\windows\README.txt" -Destination $stage
$compiler = "$env:WINDIR\Microsoft.NET\Framework64\v4.0.30319\csc.exe"
& $compiler /nologo /target:winexe /platform:anycpu /reference:System.Windows.Forms.dll "/win32icon:$stage\filius-dark.ico" "/out:$stage\Filius-Dark-Mode.exe" "$PSScriptRoot\windows\Launcher.cs"
if ($LASTEXITCODE -ne 0) { throw 'EXE-Starter konnte nicht gebaut werden.' }
& $MakeNsis /V2 "/DSTAGE=$stage" "/DOUTPUT=$output" "$PSScriptRoot\windows\setup.nsi"
if ($LASTEXITCODE -ne 0) { throw 'Setup konnte nicht gebaut werden.' }
Get-Item -LiteralPath $output | Select-Object FullName, Length
