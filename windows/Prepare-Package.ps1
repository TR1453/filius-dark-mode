function New-FiliusPackage {
    param([string]$FiliusInstall, [string]$DarkJar, [string]$Stage, [string]$ProjectRoot)
    if (!(Test-Path -LiteralPath $DarkJar)) { throw 'Dark-Mode-JAR fehlt. Zuerst build-darkmode.ps1 ausfuehren.' }
    if (Test-Path -LiteralPath $Stage) { throw "Staging existiert bereits: $Stage" }
    New-Item -ItemType Directory -Force -Path $Stage | Out-Null
    foreach ($directory in @('java-runtime','lib','config','hilfe','img','images','css','tmpl')) {
        Copy-Item -LiteralPath (Join-Path $FiliusInstall $directory) -Destination $Stage -Recurse
    }
    foreach ($file in @('dependencies.html','licenses.html','project-info.html')) {
        Copy-Item -LiteralPath (Join-Path $FiliusInstall $file) -Destination $Stage
    }
    foreach ($file in @('GPLv2.txt','GPLv3.txt')) {
        Copy-Item -LiteralPath (Join-Path $ProjectRoot $file) -Destination $Stage
    }
    Copy-Item -LiteralPath $DarkJar -Destination (Join-Path $Stage 'filius.jar')
    Copy-Item -LiteralPath "$ProjectRoot\src\main\resources\gfx\darkmode\filius-dark.ico" -Destination $Stage
    Copy-Item -LiteralPath "$ProjectRoot\windows\README.txt" -Destination $Stage
    $compiler = "$env:WINDIR\Microsoft.NET\Framework64\v4.0.30319\csc.exe"
    & $compiler /nologo /target:winexe /platform:anycpu /reference:System.Windows.Forms.dll "/win32icon:$Stage\filius-dark.ico" "/out:$Stage\Filius-Dark-Mode.exe" "$ProjectRoot\windows\Launcher.cs"
    if ($LASTEXITCODE -ne 0) { throw 'EXE-Starter konnte nicht gebaut werden.' }
}
