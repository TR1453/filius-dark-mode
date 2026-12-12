$ErrorActionPreference = 'Stop'
$darkInstall = Join-Path $env:LOCALAPPDATA 'Filius-Darkmode'
$wsh = New-Object -ComObject WScript.Shell
$shortcut = $wsh.CreateShortcut((Join-Path ([Environment]::GetFolderPath('Desktop')) 'Filius Dark Mode.lnk'))
$jarMatch = [regex]::Match($shortcut.Arguments, '"([^";]+\.jar);')
if (-not $jarMatch.Success -or -not (Test-Path -LiteralPath $jarMatch.Groups[1].Value)) {
    throw 'Die installierte Dark-Mode-Version wurde nicht gefunden.'
}
$javaRuntime = 'C:\Program Files\Filius\java-runtime\bin\javaw.exe'
$command = '"' + $javaRuntime + '" "-Duser.dir=C:\Program Files\Filius" ' + $shortcut.Arguments + ' "%1"'
$choicePath = 'HKCU:\Software\Microsoft\Windows\CurrentVersion\Explorer\FileExts\.fls\UserChoice'
$choice = Get-ItemProperty $choicePath -ErrorAction SilentlyContinue
if ($choice -and $choice.ProgId -ne 'Applications\javaw.exe' -and $choice.ProgId -ne 'fls_auto_file') {
    throw ('Die Dateizuordnung wurde inzwischen geändert: ' + $choice.ProgId)
}
$applicationKey = 'HKCU:\Software\Classes\Applications\javaw.exe\shell\open\command'
$currentApplicationCommand = (Get-Item $applicationKey -ErrorAction SilentlyContinue).GetValue('')
if ($currentApplicationCommand -notlike '*C:\Program Files\Filius\java-runtime\bin\javaw.exe*') {
    throw 'Der vorhandene Java-Dateiaufruf gehört nicht zur Filius-Installation.'
}
# Only .fls currently uses this application registration. Preserve other Java associations.
foreach ($extension in Get-ChildItem 'HKCU:\Software\Microsoft\Windows\CurrentVersion\Explorer\FileExts') {
    $other = Get-ItemProperty (Join-Path $extension.PSPath 'UserChoice') -ErrorAction SilentlyContinue
    if ($other.ProgId -eq 'Applications\javaw.exe' -and $extension.PSChildName -ne '.fls') {
        throw ('Weitere Dateiendung verwendet diesen Java-Aufruf: ' + $extension.PSChildName)
    }
}
$keys = @($applicationKey, 'HKCU:\Software\Classes\fls_auto_file\shell\open\command')
$backup = foreach ($keyPath in $keys) {
    $key = Get-Item $keyPath -ErrorAction SilentlyContinue
    [pscustomobject]@{ Path = $keyPath; Existed = ($null -ne $key); Command = $(if ($key) { $key.GetValue('') } else { $null }) }
}
$backupFile = Join-Path $darkInstall ('explorer-association-backup-' + (Get-Date -Format 'yyyyMMdd-HHmmss') + '.json')
$backup | ConvertTo-Json | Set-Content -LiteralPath $backupFile -Encoding utf8
foreach ($keyPath in $keys) {
    if (-not (Test-Path $keyPath)) { New-Item -Path $keyPath -Force | Out-Null }
    Set-Item -Path $keyPath -Value $command
}
$iconManifest = Join-Path $darkInstall 'current-icon.json'
if (Test-Path -LiteralPath $iconManifest) {
    $icon = (Get-Content -LiteralPath $iconManifest -Raw | ConvertFrom-Json).IconPath
    if (-not (Test-Path -LiteralPath $icon)) { throw 'Das Dark-Mode-Dateisymbol wurde nicht gefunden.' }
    $iconKeys = @(
        'HKCU:\Software\Classes\Applications\javaw.exe\DefaultIcon',
        'HKCU:\Software\Classes\fls_auto_file\DefaultIcon',
        'HKCU:\Software\Classes\.fls\DefaultIcon'
    )
    $iconBackup = foreach ($iconKey in $iconKeys) {
        $previous = Get-Item $iconKey -ErrorAction SilentlyContinue
        [pscustomobject]@{Path=$iconKey;Existed=($null -ne $previous);Value=$(if($previous){$previous.GetValue('')}else{$null})}
    }
    $iconBackup | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $darkInstall ('explorer-icon-backup-' + (Get-Date -Format 'yyyyMMdd-HHmmss') + '.json')) -Encoding utf8
    foreach ($iconKey in $iconKeys) {
        if (-not (Test-Path $iconKey)) { New-Item -Path $iconKey -Force | Out-Null }
        Set-Item -Path $iconKey -Value ('"' + $icon + '",0')
    }
    New-ItemProperty -Path 'HKCU:\Software\Classes\Applications\javaw.exe' -Name FriendlyAppName -Value 'Filius Dark Mode' -PropertyType String -Force | Out-Null
    New-ItemProperty -Path 'HKCU:\Software\Classes\fls_auto_file' -Name FriendlyTypeName -Value 'Filius-Netzwerk (Dark Mode)' -PropertyType String -Force | Out-Null
}
Add-Type -TypeDefinition @'
using System;
using System.Runtime.InteropServices;
public static class FiliusAssociationNotify {
    [DllImport("shell32.dll")]
    public static extern void SHChangeNotify(uint eventId, uint flags, IntPtr item1, IntPtr item2);
}
'@
[FiliusAssociationNotify]::SHChangeNotify(0x08000000, 0, [IntPtr]::Zero, [IntPtr]::Zero)
$effective = (Get-Item 'Registry::HKEY_CLASSES_ROOT\Applications\javaw.exe\shell\open\command').GetValue('')
if ($effective -ne $command) { throw 'Die wirksame Explorer-Zuordnung stimmt nicht mit der Änderung überein.' }
Write-Output 'Filius-Dateien (.fls) öffnen jetzt über die aktive Explorer-Zuordnung in Filius Dark Mode.'
Write-Output ('Sicherung: ' + $backupFile)
Write-Output ('Aufruf: ' + $effective)
