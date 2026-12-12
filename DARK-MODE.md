# Filius Dark Mode

Schwarzes Kabellogo als Programm-, Verknüpfungs- und `.fls`-Dateisymbol: Details und Quelldateien in `ICON-DESIGN.md`. Nach Änderungen an `gfx/filius-dark.png` erzeugt der Build die Windows-Symbolgrößen automatisch. Die Explorer-Integration liest das installierte Symbol aus `%LOCALAPPDATA%\Filius-Darkmode\current-icon.json`.

Ausführliche Prüfergebnisse und behobene Bedienfehler: `TESTBERICHT-2026-12-12.md`.

Lokale Anpassung für Filius 2.14.0 auf Grundlage des offiziellen Tags v2.14.0.

Start: Desktop oder Startmenü → **Filius Dark Mode**. In der oberen Werkzeugleiste mit **Hellmodus / Dunkelmodus** wechseln. Bei schmalem Fenster erscheint dafür ein Sonnen-/Mondsymbol neben dem Geschwindigkeitsregler. Die Auswahl wird in `%USERPROFILE%\.filius\appearance.txt` gespeichert.

Auch ein Doppelklick auf `.fls`-Dateien im Explorer startet die angepasste Version und öffnet die gewählte Datei. Die bisherige Windows-Dateizuordnung wurde dafür mit `enable-explorer-darkmode.ps1` aktualisiert; ihre ursprünglichen Befehle sind unter `%LOCALAPPDATA%\Filius-Darkmode\explorer-association-backup-*.json` gesichert. Nach einem späteren Austausch der Dark-Mode-JAR zuerst die Desktopverknüpfung aktualisieren und anschließend dieses Skript erneut ausführen.

Zoom der Zeichenfläche: **Strg + Plus** vergrößert, **Strg + Minus** verkleinert, **Strg + 0** setzt auf 100 Prozent zurück. Unterstützt auch Plus/Minus auf dem Ziffernblock; Bereich 50 bis 300 Prozent in Schritten von 25 Prozentpunkten. Geräte, Kabel, Dokumentation und Raster werden gemeinsam skaliert. Originalpositionen in der Netzwerkdatei bleiben beim Zoomen erhalten.

Dunkle Oberflächen, helle Schrift, angepasste Eingabefelder, Tabellen, Auswahlfarben, Kabel und Beschriftungen. Originale Dokumentfarben werden im Modell beibehalten; die Anpassung erfolgt bei der Darstellung. Die ursprüngliche Filius-Installation bleibt erhalten. Die angepasste Kopie liegt unter `%LOCALAPPDATA%\Filius-Darkmode` und verwendet die Java-Laufzeit und Ressourcen der installierten Version.

Build: `./build-darkmode.ps1` in PowerShell. Benötigt die installierte Version unter `C:\Program Files\Filius` und Python. Der Quellcode steht weiterhin unter GPLv2/GPLv3; die Lizenzdateien liegen im Projekt.

Geprüft: Kompilierung, vorhandenes Netzwerkszenario, dunkle Beschriftungen/Kabel und Konfiguration in der Oberfläche. Der Java-Smoke-Test prüft mindestens 4,5:1 Textkontrast, Textauswahl, Hell/Dunkel-Wechsel, Wiederherstellung expliziter Originalfarben und gespeicherte Auswahl nach Prozessneustart.

Das während der Einrichtung geöffnete Testfenster verwendet eine separate Profilkopie unter `target/preview-home`. Änderungen darin bei Bedarf als `.fls` speichern und anschließend über die Desktopverknüpfung öffnen.
