# Schwarzes Filius-Logo

Die aktuelle Variante zeigt ein schwarzes Kabel mit einer dünnen weißen Kontur und hellen Steckern auf transparentem Hintergrund. Die Kontur umfasst auch die Innenkanten der Schlaufen, damit das Symbol auf dunklen Taskleisten sichtbar bleibt. Das rote Original unter `gfx/hardware/kabel.png` bleibt erhalten; das Kabelwerkzeug und bestehende Gerätegrafiken werden nicht ersetzt.

## Dateien

- [PNG-Logo](src/main/resources/gfx/filius-dark.png)
- [Windows-ICO](src/main/resources/gfx/darkmode/filius-dark.ico), mit 16, 20, 24, 32, 40, 48, 64, 128 und 256 Pixeln
- [Dateisymbol (32 Pixel)](src/main/resources/gfx/darkmode/icon-32.png)

`build-darkmode-icon.ps1` verpackt das PNG in die Windows-Symbolgrößen. Die App verwendet acht passende PNG-Auflösungen als Fenstersymbole. `package.py` übernimmt die neuen Ressourcen in das JAR.

## Windows-Integration und Prüfung

Das installierte Symbol liegt versioniert unter `%LOCALAPPDATA%\Filius-Darkmode\filius-dark-logo-39a437e3f196.ico`. Die aktuelle Datei steht in `current-icon.json`. Desktop-/Startmenüverknüpfungen sowie die wirksame `.fls`-Dateizuordnung verwenden dieses Symbol. Der sichtbare Anwendungsname der bestehenden Zuordnung lautet „Filius Dark Mode“.

Geprüft wurden Programmstart, acht geladene Fenstersymbolgrößen, Transparenz und das Fehlen roter Kabelpixel. `AssocQueryString` bestätigt das neue `.fls`-Symbol. `SHGetFileInfo` liefert für eine tatsächlich vorhandene Filius-Datei das schwarze 32×32-Kabellogo. Die bisherigen Registry-Einträge sind vor der Änderung gesichert worden.
