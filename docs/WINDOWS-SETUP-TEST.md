# Windows-Setup: Prüfung vom 13.12.2026

Das Setup enthält das bereits geprüfte Dark-Mode-JAR, die Filius-2.14.0-Ressourcen und Bibliotheken sowie die Java-Laufzeit Zulu OpenJDK 25.0.2+10-LTS aus der vorhandenen Originalinstallation. Der C#-Starter und das NSIS-3-Installationsskript liegen unter `windows/`.

Ausgeführt:

- Setup ohne Administratorrechte mit `/S /PORTABLE /D=...` in einen separaten Testordner installiert. Der Pfad enthielt Leerzeichen und einen Umlaut. Rückgabewert 0.
- Alle 316 installierten Dateien mit dem vorbereiteten Programmpaket über SHA-256 verglichen: identisch.
- Tatsächlichen `Filius-Dark-Mode.exe`-Starter mit einer Netzwerkdatei gestartet, deren Pfad ebenfalls Leerzeichen und einen Umlaut enthielt. Das Netzwerk erschien im Dark Mode; Geräte und Kabel wurden sichtbar dargestellt.
- Über die Prozessinformationen bestätigt, dass die Java-Laufzeit und der Klassenpfad vollständig aus dem separaten Installationsordner stammen.
- Strg + Plus im gestarteten Fenster geprüft: Netzwerk und Raster wurden gemeinsam vergrößert.
- `ExplorerOpenTest` mit der installierten Java-Laufzeit, dem installierten JAR und den installierten Bibliotheken ausgeführt. Ergebnis: PASS; richtige Netzwerkdatei geöffnet und Dark Mode aktiv.

Die portable Testinstallation erstellt keine Desktop-/Startmenüverknüpfungen und keine Registry-Einträge. Die normale Installationsintegration und Deinstallation wurden in diesem Durchlauf nicht ausgeführt. Ein frischer Windows-Rechner ohne bestehende Filius-Installation wurde nicht separat bereitgestellt; der beobachtete Programmprozess verwendete ausschließlich die gebündelte Laufzeit und Bibliotheken. Das Paket ist für Windows x64 gebaut.
