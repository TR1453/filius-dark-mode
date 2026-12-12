# Filius Dark Mode

<img src="src/main/resources/gfx/filius-dark.png" width="128" alt="Schwarzes Filius-Kabel mit dünner weißer Kontur">

Inoffizielle Anpassung von **Filius 2.14.0** mit Dark Mode, Zoom und einem schwarzen Kabel-Logo mit dünner weißer Kontur. Grundlage ist [Filius auf GitLab](https://gitlab.com/filius1/filius), Tag `v2.14.0` (Commit `6656e24537777a8e9353a4ab87bb9d80d30fef4d`). Die ursprünglichen Urheberangaben bleiben erhalten.

## Funktionen

- Dunkle Oberflächen mit angepassten Schrift-, Auswahl- und Eingabefarben sowie gepunktetem Hintergrund.
- Lesbare Texte in farbigen Dokumentationskästen und im simulierten Webbrowser.
- Zoom von 50 bis 300 Prozent: **Strg + Plus**, **Strg + Minus**, **Strg + 0** zum Zurücksetzen.
- Korrigierte Klick- und Ablagekoordinaten beim Verbinden, Verschieben, Scrollen und Zoomen; Neuzeichnen ohne alte Bildreste.
- Mehrere Icon-Größen für Fenster und Windows-Dateizuordnungen.
- Skript zur Aktualisierung einer vorhandenen Windows-Dateizuordnung, damit `.fls`-Dateien direkt diese Version öffnen.

## Voraussetzungen und Start

Die Anpassung benötigt eine vorhandene **Filius-2.14.0-Installation** unter `C:\Program Files\Filius`. Sie liefert Laufzeit und Bibliotheken. Geprüft wurde mit der dort installierten Java-Laufzeit 25.0.2. Das Downloadpaket ist keine eigenständige Windows-Installation.

Das ZIP unter [Releases](../../releases) entpacken und `Start-Filius-Dark-Mode.cmd` öffnen. Alternativ lässt sich das JAR in PowerShell starten:

```powershell
$install = Join-Path $env:ProgramFiles 'Filius'
$jar = (Resolve-Path '.\filius-dark.jar').Path
& "$install\java-runtime\bin\javaw.exe" "-Duser.dir=$install" -cp "$jar;$install;$install\lib\*" filius.Main
```

Eine `.fls`-Datei kann als weiteres Argument hinter `filius.Main` übergeben werden. Für Dateizuordnungen siehe [DARK-MODE.md](DARK-MODE.md) und [enable-explorer-darkmode.ps1](enable-explorer-darkmode.ps1). Dieses Skript aktualisiert die vorhandene Einrichtung mit Desktop-Verknüpfung und unterstützter Java-Dateizuordnung; es ist kein allgemeiner Installer und überschreibt keine geschützte Windows-Standardauswahl.

## Aus Quellcode bauen

Zusätzlich werden Python 3 und PowerShell benötigt. Im Projektordner ausführen:

```powershell
.\build-darkmode.ps1
```

Das Skript erzeugt die Icon-Größen, kompiliert den Java-Quellcode mit der installierten Filius-Laufzeit und erstellt `target\filius-dark.jar`. Zum Starten den obigen JAR-Pfad entsprechend anpassen. Die lokale Filius-Installation wird beim Bauen nicht ersetzt.

## Prüfungen

188 vorhandene JUnit-Prüfungen in 21 Klassen, elf funktionale/regressionsbezogene Testläufe und zehn zusätzliche Dienst-/Anwendungsläufe wurden erfolgreich ausgeführt. Dazu gehören tatsächliche simulierte Netzwerkabläufe für DNS/HTTP, Browserlinks und Bilder, SMTP/POP3, DHCP, Echo, Gnutella, Firewall sowie Routing/NAT. Zusätzlich wurden Dateiverwaltung, Editor, Bildbetrachter, Terminal, Software-Assistent und Windows-Dateiöffnung geprüft.

Umfang, Ergebnisse und Grenzen stehen im [Testbericht](TESTBERICHT-2026-12-12.md). Dies deckt die Hauptbereiche ab; nicht jede mögliche Einstellung oder Netzwerkkombination wurde geprüft. Die Testskripte und bereinigten Ergebniszusammenfassungen sind enthalten. Persönliche Profile, Protokolle und Arbeitsdateien werden nicht veröffentlicht.

Weitere Hinweise: [Dark Mode und Zoom](DARK-MODE.md), [Logo und Windows-Symbole](ICON-DESIGN.md), [ursprüngliche Projektbeschreibung](UPSTREAM-README.md).

## Lizenz

Die Filius-Lizenzbedingungen und ursprünglichen Quellcodehinweise gelten weiter. Die Lizenztexte liegen unter [GPLv2.txt](GPLv2.txt) und [GPLv3.txt](GPLv3.txt); siehe auch die ursprüngliche Projektbeschreibung zur Wahl zwischen GPLv2 und GPLv3. Diese Anpassung ist kein offizielles Filius-Release.
