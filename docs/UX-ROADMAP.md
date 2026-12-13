# Bedienung und Alltag: Arbeitsplan

Die Erweiterungen werden in einzeln geprüften Schritten umgesetzt. Projektdateien bleiben mit dem offiziellen Filius 2.14.0 lesbar. Reine Darstellungs- und Bedienoptionen gehören nicht in die `.fls`-Datei.

1. Navigation und Auslieferung: Strg+Mausrad, Leertaste+Ziehen, Moduswechsel, eigenständiges portables ZIP.
2. Terminal, Desktop-Fenster und einblendbare Geräte-/Anschlussinformationen.
3. Gerätevorlagen, optionale Netzprüfung und vollständiger PNG-/SVG-Export mit Druckdarstellung.
4. Auswahl/Gruppen, Duplizieren, Raster und Undo/Redo einschließlich Konfiguration.
5. Datenaustauschfilter, Suche und kontrollierte Anzeige; kompatible orthogonale Kabeldarstellung.

Vorhanden sind bereits eine Auswahl mit Gruppenverschiebung, eine einfache Terminalhistorie sowie Export-Code für PNG und SVG. Diese Abläufe werden überprüft und ergänzt. Frei gespeicherte Kabelknickpunkte würden neue Modelldaten benötigen; stattdessen wird zunächst eine orthogonale Ansichtsoption ohne zusätzliche Projektfelder geprüft.

Zu jedem abgeschlossenen Schritt werden Umfang, Bedienung und Testnachweise ergänzt. Ein neuer Download wird erst nach den zugehörigen Prüfungen veröffentlicht.

## Schritt 1: abgeschlossen am 13. Dezember 2026

- Strg+Mausrad zoomt zwischen 50 und 300 Prozent und hält den Punkt unter dem Mauszeiger fest. Normales Scrollen bleibt erhalten.
- Leertaste+Ziehen verschiebt die Ansicht, ohne Geräte zu verschieben. Texteingaben behalten ihre Leerzeichen; beim Verlassen des Hauptfensters wird der Verschiebemodus beendet.
- Strg+1/2/3 wechselt zwischen Entwurf, Aktion und Dokumentation. Die Kürzel stehen auch in den Modus-Schaltflächen.
- `build-portable.ps1` erstellt ein eigenständiges Windows-x64-ZIP mit Java-Laufzeit. Der EXE-Starter nutzt bei vorhandener `portable.flag` den Datenordner neben der EXE. Der Installer verwendet denselben Paketaufbau ohne diese Markierung.

Prüfungen: `WorkspaceNavigationTest` kontrolliert Mausanker, Scrollen und Verschieben bei 50/100/125/200/300 Prozent. `ModeShortcutTest` prüft die tatsächlichen Moduswechsel und die Behandlung der Leertaste. Alle elf bestehenden Funktions- und Regressionstestläufe bestanden. Fünf gespeicherte Testprojekte wurden mit dem unveränderten offiziellen Filius 2.14.0 geöffnet: jeweils sechs Geräte, ein Kabel, zwei Dokumentationselemente und vorhandene Gerätebilder. Die drei Speicherprüfungen einschließlich zweier gleichzeitiger Prozesse bestanden ebenfalls.

ZIP und Installer wurden erfolgreich gebaut. Das frisch entpackte ZIP enthält das aktuelle JAR, Java und Lizenztexte; der native Starter legt sein eigenes portables Profil an. Der abschließende Quelltext-/Diff- und Protokollscan ergab keine neuen Fehler. Die Fehlermeldung im Negativtest einer alten inkompatiblen Zusatzanwendung ist erwartet und wird abgefangen. Bestehende Compilerhinweise auf veraltete APIs und ungeprüfte Typoperationen bleiben bestehen.

Die Schritte 2 bis 5 sind noch offen. Dauerhaft gespeicherte freie Kabelknickpunkte werden ohne vorherige Klärung eines kompatiblen Formats nicht ergänzt.
