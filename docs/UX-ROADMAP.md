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

## Ergänzungen in darkmode.4

Undo/Redo aus Schritt 4 ist umgesetzt: Strg+Z/Strg+Y und das Menü „Bearbeiten“ verwalten bis zu 100 Änderungen im Arbeitsspeicher. Erfasst werden Geräte und Kabel hinzufügen/löschen, Positionen, Dokumentation und skalare Geräteeinstellungen einschließlich IP, Maske, Gateway, Router-Anschlüssen und DHCP-Bereich. Ein Verschieben über mehrere Mausereignisse bildet einen Schritt. Neue Änderungen verwerfen den Wiederholen-Zweig; Neu/Öffnen leert den Verlauf. Simulation und Inhalte der virtuellen Dateisysteme sind kein Bestandteil dieses Verlaufs. Die übrigen Erweiterungen der Schritte 2 bis 5 bleiben offen.

Weitere Leistungskorrektur: Unveränderte Gerätebilder werden wiederverwendet; ein unverändertes Netzwerk und seine Dokumentation werden nicht aus dem Komponentenbaum entfernt und erneut hinzugefügt. Normale Aktualisierungen installieren das Look-and-Feel nicht erneut. Das Aktualisieren der Host-Eingabefelder löst keine erneute Übernahme über die SSID-Auswahl aus. Im lokalen Test mit 30 Geräten sank eine unveränderte Topologie-Aktualisierung von rund 2,20 auf 0,16 ms; die wiederholten Komponenten-Einfügungen sanken von 450 auf null bei 15 Aktualisierungen. Diese Messung beschreibt diesen Test, keine garantierte Beschleunigung aller Abläufe.

Die Kabelvorschau berücksichtigt Bildschirmposition, Scrollen und Zoom. Ihre Steckerspitze und das freie Linienende sind am Mauspunkt ausgerichtet. Die bewegte Vorschau fordert ihre notwendige Neuzeichnung ausdrücklich an. Beim Wechsel zwischen Entwurfs- und Aktionsansicht werden Mausrad-Listener sauber umgehängt.

Neue Prüfungen: `UndoRedoTest` mit 76 Prüfungen über fünf Zoomstufen, `UndoGestureTest` mit automatischen Verlaufseinträgen und einer mehrteiligen Mausbewegung sowie `CablePointerTrackingTest` mit 60 Positionsprüfungen einschließlich Scrollen und Menüleiste. `EditorResponsivenessTest` prüft die Wiederverwendung von Geräten und Bildern. `NetworkAndAppsTest` führt seine ICMP-Tests über per Undo wiederhergestellte Kabel aus.

In darkmode.5 folgt die Kabelvorschau auch mit gedrückter Maustaste und beim Ziehen aus der Werkzeugleiste. Der Positionslauf umfasst jetzt 65 Prüfungen mit Bewegung, Ziehen, Scrollen und fünf Zoomstufen.

## Fokuskorrektur in darkmode.6

Beim Lesen der Dokumentationsliste wurde bislang der Tastaturfokus auf das Hauptfenster gesetzt. Durch den neuen Verlauf wurde dieser Lesezugriff nach Mausklicks und Tastaturereignissen ausgelöst; dadurch verloren die Eingabefelder aller Gerätekonfigurationen sofort wieder den Fokus. `getDocuItems()` liefert nun ausschließlich die Liste zurück.

Zum Speichern und für den Verlauf werden Dokumentationselemente stattdessen als reine Datenkopien mit normalen Inhaltskoordinaten gelesen. Die vorübergehend vergrößerten Bearbeitungsrahmen gelangen dadurch nicht in die `.fls`-Datei. Das laufende Textelement und sein Fokus werden beim Lesen oder Speichern nicht verändert. Das Dateiformat bleibt unverändert.

`ConfigurationFocusTest` scheitert mit darkmode.5 bereits am Router, weil das Feld seinen Fokus nicht behalten kann. Mit der Korrektur bestehen 1.230 Fokus- und zeichenweise Eingabeprüfungen für Vermittlungsrechner, Heimrouter, Notebook, Switch und Modem bei 50–300 Prozent Zoom. `DocumentationFocusSaveTest` kontrolliert Bearbeitungsrahmen und gespeicherte Koordinaten; die gespeicherte Datei öffnet im unveränderten offiziellen Filius 2.14.0. Undo/Redo und die automatischen Mausgesten wurden erneut geprüft.

## Leistungskorrektur nach Schritt 1

Der Dark-Mode-Aufbau hat für jedes hinzugefügte Oberflächenelement nochmals dessen gesamten Unterbaum eingefärbt. Ereignisse desselben Aufbauschritts werden nun gebündelt und verschachtelte Teilbäume nur einmal angepasst. Unveränderte Textauswahl- und Cursorfarben werden nicht erneut gesetzt. Im reproduzierbaren Test mit 81 verschachtelten Komponenten sank die Zahl der Farbzuweisungen von 3.240 auf 80.

Die Zoom-Eingabe hat außerdem bei jeder Mausbewegung ein vollständiges Neuzeichnen angefordert. Jetzt lösen die tatsächlich geänderten Geräte, Auswahlrahmen und Kabelvorschauen das Neuzeichnen aus. Vollständige Korrekturzeichnungen beschränken sich auf den sichtbaren Ausschnitt. Bei 100 Mausbewegungen ohne sichtbare Änderung sank die Zahl dieser zusätzlichen Zeichenanforderungen von 100 auf null. Die gemessene Zeit eines einzelnen vollständigen Bildes blieb dabei ungefähr gleich; die Verbesserung besteht in der vermiedenen Mehrarbeit.

`WorkspacePerformanceTest` prüft beide Ursachen. Die elf bestehenden Funktionsläufe sowie `WorkspaceNavigationTest` und `ModeShortcutTest` bestanden nach der Änderung, einschließlich Kabelverbindungen, Teil-Neuzeichnungen ohne Bildreste, Fenster, Dark-/Light-Wechsel und Zoom 50–300 Prozent. ZIP und Installer wurden neu gebaut; das entpackte ZIP enthält das korrigierte JAR und startet mit eigenem Datenordner. Der Fehlerscan enthält nur den bereits erwarteten Negativtest der inkompatiblen alten Zusatzanwendung. Keine Änderung am Projektformat.
