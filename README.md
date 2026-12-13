# Filius Dark Mode

[Projektseite und Download](https://tr1453.github.io/filius-dark-mode/)

<img src="src/main/resources/gfx/filius-dark.png" width="128" alt="Schwarzes Filius-Kabel mit dünner weißer Kontur">

Inoffizielle Anpassung von **Filius 2.14.0** mit Dark Mode, Zoom und einem schwarzen Kabel-Logo mit dünner weißer Kontur. Grundlage ist [Filius auf GitLab](https://gitlab.com/filius1/filius), Tag `v2.14.0` (Commit `6656e24537777a8e9353a4ab87bb9d80d30fef4d`). Die ursprünglichen Urheberangaben bleiben erhalten.

## Funktionen

- Dunkle Oberflächen mit angepassten Schrift-, Auswahl- und Eingabefarben sowie gepunktetem Hintergrund.
- Lesbare Texte in farbigen Dokumentationskästen und im simulierten Webbrowser.
- Zoom von 50 bis 300 Prozent: **Strg + Mausrad**, **Strg + Plus**, **Strg + Minus**, **Strg + 0** zum Zurücksetzen.
- Arbeitsfläche mit **Leertaste + Ziehen** verschieben; **Strg + 1/2/3** wechselt Entwurf, Aktion und Dokumentation.
- **Strg + Z / Strg + Y** oder „Bearbeiten“: Geräte, Kabel, Verschiebungen und Geräteeinstellungen rückgängig machen/wiederholen. Bis zu 100 Änderungen je geöffnetem Projekt; nach Neu/Öffnen beginnt ein neuer Verlauf.
- Korrigierte Klick- und Ablagekoordinaten beim Verbinden, Verschieben, Scrollen und Zoomen; Neuzeichnen ohne alte Bildreste.
- Mehrere Icon-Größen für Fenster und Windows-Dateizuordnungen.
- Skript zur Aktualisierung einer vorhandenen Windows-Dateizuordnung, damit `.fls`-Dateien direkt diese Version öffnen.

## Voraussetzungen und Start

### Windows-Setup (empfohlen)

[**Filius Dark Mode als EXE herunterladen**](https://github.com/TR1453/filius-dark-mode/releases/download/v2.14.0-darkmode.4/Filius-Dark-Mode-Setup-2.14.0.exe)

Die EXE installiert Filius Dark Mode für den aktuellen Benutzer und legt Verknüpfungen auf dem Desktop und im Startmenü an. **Java-Laufzeit und Bibliotheken sind enthalten; eine vorhandene Java- oder Filius-Installation ist nicht erforderlich.** Benötigt Windows x64. Die Originalinstallation bleibt erhalten.

[**Portable Version als ZIP herunterladen**](https://github.com/TR1453/filius-dark-mode/releases/download/v2.14.0-darkmode.4/Filius-Dark-Mode-Portable-Windows-x64.zip): vollständig in einen beschreibbaren Ordner entpacken und `Filius-Dark-Mode.exe` starten. Java ist enthalten; Einstellungen und Wiederherstellungen liegen im mitgeführten Ordner `data\.filius`.

Für `.fls` steht anschließend „Filius Dark Mode“ unter „Öffnen mit“ zur Verfügung. Falls Windows eine andere Standardanwendung verwendet, die installierte `Filius-Dark-Mode.exe` unter `%LOCALAPPDATA%\Programs\Filius Dark Mode` auswählen und als Standard festlegen.

### Kleines JAR-/ZIP-Paket

Das bisherige kleine ZIP benötigt eine vorhandene **Filius-2.14.0-Installation** unter `C:\Program Files\Filius`. Sie liefert Laufzeit und Bibliotheken. Geprüft wurde mit der dort installierten Java-Laufzeit 25.0.2.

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

Für das vollständige EXE-Setup werden zusätzlich NSIS 3 und der C#-Compiler des Windows-.NET-Frameworks benötigt:

```powershell
.\build-windows-setup.ps1 -MakeNsis 'C:\Program Files (x86)\NSIS\makensis.exe'
```

Ergebnis: `target\Filius-Dark-Mode-Setup-2.14.0.exe`. Das Skript übernimmt ausschließlich die festgelegten Programmressourcen, Bibliotheken und die Java-Laufzeit aus der Originalinstallation. Persönliche Filius-Profile werden nicht eingepackt. Jeder Build erstellt ein eigenes Staging-Verzeichnis. Das mit dem ursprünglichen Projekt gelieferte NSIS 2 ist für dieses Setup zu alt.

Ein eigenständiges portables ZIP mit derselben Laufzeit entsteht mit `./build-portable.ps1`. Ergebnis: `target\Filius-Dark-Mode-Portable-Windows-x64.zip`. Vollständig in einen beschreibbaren Ordner entpacken und `Filius-Dark-Mode.exe` starten. Einstellungen und Wiederherstellungen liegen im mitgeführten Ordner `data\.filius`; eine Installation ist nicht erforderlich.

Umfang und Prüfungen der schrittweisen Bedienverbesserungen stehen im [UX-Arbeitsplan](docs/UX-ROADMAP.md). Die veröffentlichten Downloads entsprechen weiterhin der jeweils angegebenen Release-Version.

## Prüfungen

188 vorhandene JUnit-Prüfungen in 21 Klassen, elf funktionale/regressionsbezogene Testläufe und zehn zusätzliche Dienst-/Anwendungsläufe wurden erfolgreich ausgeführt. Dazu gehören tatsächliche simulierte Netzwerkabläufe für DNS/HTTP, Browserlinks und Bilder, SMTP/POP3, DHCP, Echo, Gnutella, Firewall sowie Routing/NAT. Zusätzlich wurden Dateiverwaltung, Editor, Bildbetrachter, Terminal, Software-Assistent und Windows-Dateiöffnung geprüft.

Umfang, Ergebnisse und Grenzen stehen im [Testbericht](TESTBERICHT-2026-12-12.md). Dies deckt die Hauptbereiche ab; nicht jede mögliche Einstellung oder Netzwerkkombination wurde geprüft. Die Testskripte und bereinigten Ergebniszusammenfassungen sind enthalten. Persönliche Profile, Protokolle und Arbeitsdateien werden nicht veröffentlicht.

Weitere Hinweise: [Dark Mode und Zoom](DARK-MODE.md), [Logo und Windows-Symbole](ICON-DESIGN.md), [ursprüngliche Projektbeschreibung](UPSTREAM-README.md).

## Sicher speichern und wiederherstellen (darkmode.3)

Jede laufende Instanz verwendet eigene temporäre Dateien und eigene Anwendungsdateien. Ein Speicherfehler lässt die bisherige `.fls` unverändert; beim erfolgreichen Ersetzen bleibt die vorige Version als `.fls.bak` erhalten. Wird die geöffnete Datei zwischenzeitlich von einem anderen Fenster verändert, muss unter einem neuen Namen gespeichert werden. Die zugehörigen Sperrdateien `.Dateiname.fls.lock` koordinieren Speicheraufrufe und werden absichtlich nicht entfernt.

Ungespeicherte Projekte werden alle 30 Sekunden je Instanz unter `%USERPROFILE%\.filius\recovery\<Sitzung>.fls` gesichert. Diese Dateien lassen sich wie gewöhnliche `.fls` öffnen; nach einem Vorfall zuerst eine Kopie anlegen und anhand von Änderungszeit und Inhalt prüfen. Das Intervall bedeutet, dass die letzten Sekunden vor einem Absturz fehlen können. Bei Verwendung von `-w` liegt `recovery` im gewählten Arbeitsbereich unter `.filius`.

Beim Schließen fragt Filius nach Speichern, Verwerfen oder Abbrechen. Nach abgebrochenem oder fehlgeschlagenem Speichern bleibt das Fenster offen. Die bisherige gemeinsame Datei `edited_scenario.fls` wird von dieser Version nicht überschrieben.

Hintergrund und Testnachweise: [Speichersicherheit](docs/SPEICHERSICHERHEIT.md). Bereits laufende alte Instanzen erhalten diese Änderungen erst nach einem Neustart; ungespeicherte Arbeit vorher möglichst unter einem neuen Namen sichern.

## Lizenz

Die Filius-Lizenzbedingungen und ursprünglichen Quellcodehinweise gelten weiter. Die Lizenztexte liegen unter [GPLv2.txt](GPLv2.txt) und [GPLv3.txt](GPLv3.txt); siehe auch die ursprüngliche Projektbeschreibung zur Wahl zwischen GPLv2 und GPLv3. Diese Anpassung ist kein offizielles Filius-Release.
