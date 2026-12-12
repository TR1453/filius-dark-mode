# Filius Dark Mode und Zoom – Funktionstest vom 12.12.2026

Getestet wurde die angepasste Version von Filius 2.14.0 mit der installierten Java-Laufzeit 25.0.2. Die Tests liefen mit separaten Profilen und Testnetzwerken; bestehende Arbeitsdateien wurden dabei nicht verändert.

## Gefundene und behobene Fehler

1. **Verbinden bei Zoom:** Die dekorative Kabelvorschau lag vor der Zeichenfläche und konnte deren Klicks abfangen. Die Zoom-Eingabeverarbeitung sucht jetzt wie Swing nach dem tatsächlich auf Mausereignisse reagierenden Element und berücksichtigt interaktive Elemente unter passiven Vorschauen. Der gezielte Fehlertest scheiterte vor der Änderung und besteht danach bei 50, 125, 150, 200 und 300 Prozent.
2. **Geräte aus der Seitenleiste ablegen:** Zoomfaktor, Scrollposition und Randabstände wurden teilweise in unterschiedlichen Koordinatensystemen verrechnet. Die Ablage verwendet jetzt eine gemeinsame Umrechnung von Bildschirm- in Netzwerkkoordinaten. Dasselbe gilt für Dokumentationselemente. Geräte erhalten nicht zusätzlich einen zweiten Scrollversatz.
3. **Geräte-Desktop bei inkompatiblen Zusatzprogrammen:** Eine alte, im Testnetz enthaltene Anwendung `MeinServer` konnte wegen einer nicht mehr passenden Java-Schnittstelle kein Fenster erzeugen. Das nachfolgende Hinzufügen eines fehlenden Symbols ließ den gesamten Desktop scheitern. Die übrigen Anwendungen bleiben jetzt verfügbar; die inkompatible Zusatzanwendung wird mit Fehlerdetails protokolliert. Ihre Binärdatei wurde nicht repariert oder verändert.
4. **Webbrowser: schwarzer Text und dunkle Links auf dunklem Hintergrund:** Erst der tatsächliche HTML-Abruf zeigte diesen Darstellungsfehler. Der Browser berücksichtigt jetzt die Anzeigefarben und korrigiert bei zu geringem Kontrast die Standardfarben für Seitentext und Links. Ausdrücklich weiße Seitenhintergründe werden ebenfalls berücksichtigt, auch beim HTML-Attribut `bgcolor`. Seitenaktualisierungen werden auf dem Swing-UI-Thread ausgeführt. Dunkle Standardseiten sowie weiße Seiten mit CSS und HTML-Attributen wurden geprüft.
5. **Hell-/Dunkel-Wechsel und Textcursor:** Dunkle Standardfarben wurden bisher als dauerhafte Swing-Überschreibungen gespeichert. Dadurch konnten nach dem Umschalten neu erzeugte Eingabefelder dunkel bleiben. Die Palette ist jetzt an das jeweilige Look-and-Feel gebunden und wird beim Wechsel korrekt ersetzt. Der Textcursor übernimmt die tatsächlich verwendete Schriftfarbe, sodass er auch in einer schwarzen Terminalfläche im Hellmodus sichtbar bleibt. Beide Fehler sind durch ergänzte Prüfungen abgesichert.

## Ausgeführte Prüfungen

| Bereich | Umfang und Methode | Ergebnis |
|---|---|---|
| Vorhandene Filius-Tests | 188 JUnit-Prüfungen in 21 Testklassen: u. a. DHCP, DNS-Datensätze, E-Mail-Modelle, Firewall, NAT, TCP, HTTP-Nachrichten, Dateisystem, Adressen/Subnetze und Berichterzeugung | Alle bestanden |
| Zusammenhängende Bedienabläufe | 95 Assertions: Geräte erzeugen, über das Kabelwerkzeug verbinden, mit angeschlossenem Kabel verschieben, Dokumentation, Hell/Dunkel, Simulation/Geräte-Desktop, Speichern, erneutes Laden, Kabel entfernen und Gerät entfernen; bei 50/100/125/200/300 Prozent | Alle bestanden |
| Ablage aus der Seitenleiste | Mausereignisse der Seitenleiste mit aktivem Scrollversatz bei 50/100/125/200/300 Prozent; Prüfung der abgelegten Netzwerkposition | Alle bestanden |
| Netzwerk über Switch | Zwei konfigurierte Clients über zwei mit dem GUI-Kabelwerkzeug erstellte Kabel; tatsächliche simulierte ICMP-Anfragen | 3 von 3 Antworten |
| Zwei Teilnetze | Zwei Clients, Router mit zwei Schnittstellen und konfigurierte Gateways; zwei mit dem GUI-Kabelwerkzeug erstellte Kabel; tatsächliche simulierte ICMP-Anfragen | 3 von 3 Antworten |
| Eingebaute Anwendungen | Alle 13 Standardanwendungen installiert/gestartet und ihre Fenster geöffnet/geschlossen; Hell/Dunkel-Wechsel. Terminal, Datei-Explorer, Text-Editor, Bildbetrachter, DNS, E-Mail-Client/-Server, Webbrowser/-server, Echo-Server, einfacher Client, Firewall und Gnutella | Alle Fenster erfolgreich geöffnet |
| Zoom und Neuzeichnen | Zoomgrenzen, deutscher/US-Plus-Taste und Ziffernblock, Reset, Viewport-Zentrum, Klick-/Ziehkoordinaten, unveränderte gespeicherte Positionen, Teil-Neuzeichnen und Scrollen ohne alte Bildreste | Bestanden |
| Farben | Tatsächlich gezeichnete Dokumentationskästen in sechs Farben und beiden Aktivierungszuständen; Textkontrast mindestens 4,5:1 für Schwarz/Weiß als Ausgangsfarbe, Hell/Dunkel-Wechsel und Erhalt der Dokumentfarben | Bestanden |
| Datei öffnen | Fertiges JAR öffnet die als Argument ausgewählte `.fls`-Datei mit Leerzeichen und Umlaut im Dark Mode; Windows-Dateizuordnung wird auf die installierte Version aktualisiert | Bestanden |
| Echte Windows-Bedienung | Separates Testfenster mit 125 Prozent: Kabelwerkzeug per Maus, erstes und zweites Gerät anklicken, sichtbares Kabel, Escape, Strg+Plus auf 150 Prozent, Rechtsklick-Kontextmenü | Erfolgreich beobachtet |
| Browser und HTTP | URL-Feld und Startknopf: Seitenabruf über simuliertes TCP/HTTP, Antwortstatus 200, Inhalt erscheint im Browser; aktivierter HTML-Link lädt zweite Seite; eingebettetes PNG wird übertragen, dekodiert und im gerenderten Browserbild erkannt | Bestanden |
| DNS und Browser | Eigener DNS-Server beantwortet A-Abfrage; anschließend wird eine Seite über `www.schule.test` abgerufen und angezeigt | Bestanden |
| Browserfarben | Text und Links mit mindestens 4,5:1 Kontrast auf dunkler Standardseite, ausdrücklich weißer Seite und mittelgrauem Hintergrund; CSS, `bgcolor` und Hell/Dunkel-Wechsel | Bestanden; ursprünglicher Fehler reproduziert und behoben |
| SMTP und POP3 | Synthetische E-Mail im simulierten Netz versendet, im Empfängerpostfach gespeichert und über POP3 abgerufen; Nachrichtentext verglichen | Bestanden |
| Echo-Dienst | Einfacher Client baut TCP-Verbindung zum Echo-Server auf, sendet Testnachricht, empfängt identische Antwort und trennt Verbindung | Bestanden |
| DHCP im Netzwerk | Client erhält Adresse aus dem vorgegebenen Pool, Subnetzmaske, Gateway und DNS; danach erfolgreicher Ping mit der zugewiesenen Adresse | Bestanden |
| Gnutella | Peer-Erkennung, Dateisuche, Download und Vergleich des übertragenen Dateiinhalts | Bestanden |
| Firewall im Netzwerk | Ping zunächst erfolgreich, ICMP-Sperre blockiert ihn, Aufheben der Sperre stellt Kommunikation wieder her | Bestanden |
| Heimrouter/NAT | LAN-/WAN-Anschluss über GUI-Kabelwerkzeug, ausgehender Ping samt Rückantwort, gefüllte NAT-Tabelle und Abruf der HTTP-Verwaltungsseite | Bestanden |
| Datei-Explorer und Text-Editor | Textdatei importiert, im Editor geändert und gespeichert; PNG importiert und Binärdaten geprüft; virtuelle Testdatei entfernt | Bestanden |
| Bildbetrachter | PNG im simulierten Dateiauswahldialog ausgewählt; dekodiertes Bild erscheint im Anwendungsfenster | Bestanden |
| Simuliertes Terminal | `ipconfig`, `mkdir`, `cd`, `pwd`, `touch`, `dir`, Kopieren, Umbenennen, Entfernen, Ping, ARP-Tabelle und Befehlshilfe | Bestanden |
| Software-Assistent | Compilerphase erzeugt Programm- und GUI-Klassen, registriert neue Anwendung; Installation und Öffnen erfolgreich. Ungültiger Quelltext wird nicht registriert | Bestanden |

Die abschließenden elf funktionalen/regressionsbezogenen Testläufe und zehn zusätzlichen Dienst-/Anwendungsläufe verwenden das fertig gepackte JAR, nicht nur lose Quellcode-Klassen.

## Grenzen der Prüfung

Dies ist eine breite Funktions- und Regressionsprüfung aller Hauptbereiche, kein Beweis für jede mögliche Kombination aller Filius-Funktionen. Zusätzlich zu den Fenstertests wurden die oben genannten tatsächlichen Dienstabläufe ausgeführt. Nicht vollständig abgedeckt sind jede einzelne Dialogoption, jede Terminaloption, alle Kombinationen von Routing-/Firewall-/NAT-Regeln, unterschiedliche Fremd-Zusatzprogramme und die Kopplung mehrerer realer Rechner über Modems. Beim Software-Assistenten wurden Compilerphase, Registrierung und Ausführung getestet, jedoch nicht jeder Navigationspfad und jede Eingabekombination des Assistenten.

## Nachvollziehbarkeit

- `target/full-qa/upstream/results.json`: Ergebnisse der 21 vorhandenen Testklassen, daneben ihre Einzelprotokolle.
- `target/full-qa/final/results.json`: Ergebnisse der elf abschließenden Testläufe, daneben Einzelprotokolle.
- `target/full-qa/services/results.json`: Ergebnisse der zehn Dienst-/Anwendungsläufe, daneben Einzelprotokolle.
- `target/full-qa/browser-rendered.png`: gerenderte Browseransicht nach der Kontrastkorrektur.
- `run-upstream-tests.py`, `run-full-qa.py` und `run-service-tests.py`: wiederholbare Testausführung.
- `ZoomCableHitTest.java`, `FullWorkflowTest.java`, `SidebarWorkflowTest.java` und `NetworkAndAppsTest.java`: gezielte neue Prüfungen.

Nach Installation die laufende App schließen und über **Filius Dark Mode** oder durch Doppelklick auf eine `.fls`-Datei neu starten. Eine bereits laufende Java-Instanz übernimmt die Korrekturen nicht automatisch.

## Ergebnisübersichten im Repository

- [188 vorhandene Tests](docs/test-results/upstream.json)
- [Funktionale Prüfungen](docs/test-results/functional.json)
- [Netzwerkdienste und weitere Anwendungen](docs/test-results/services.json)
- [Gerenderter Browser](docs/images/browser-darkmode.png)

Die oben genannten `target/`-Verzeichnisse entstehen bei lokalen Testläufen. Persönliche Profile, Protokolle und temporäre Netzwerkdateien sind nicht Bestandteil dieses Repositorys.
