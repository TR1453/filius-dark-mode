# Speicherfehler: Untersuchung und Korrektur

Gemeldet wurden ein verschwundenes Projektfenster und verlorene Änderungen beim Speichern, während mehrere Filius-Instanzen geöffnet waren. Die genaue Ursache dieses konkreten Vorfalls ist weiterhin nicht bewiesen. Ein Zusammenhang mit den Dark-Mode-Farben ist nicht nachgewiesen. Vorhandene lokale Sicherungen wurden separat kopiert; das ist keine vollständige Wiederherstellung des verlorenen Arbeitsstands.

## Reproduzierte Probleme der bisherigen Version

- Alle Prozesse verwendeten denselben temporären Projektordner und denselben Ordner für eigene Anwendungen. Im Test zerstörte der Start einer zweiten echten JVM eine zuvor von der ersten JVM geschriebene Arbeitsdatei.
- Ein tatsächlich ausgelöster XMLEncoder-Konstruktorfehler wurde protokolliert, aber der Speicheraufruf meldete trotzdem Erfolg. Der Zielpfad wurde direkt zum Schreiben geöffnet, und der ZIP-Erzeuger ignorierte außerdem den Rückgabewert beim Schreiben von Einträgen.
- Der bisherige Beenden-Ablauf sicherte Änderungen nur in eine gemeinsame `edited_scenario.fls` und prüfte das Ergebnis nicht. Er speicherte sie nicht automatisch in die ursprünglich geöffnete Projektdatei.

Diese Speicher- und Verzeichnislogik war gegenüber dem ursprünglichen Filius-2.14.0-Tag nicht durch die Dark-Mode-Anpassung verändert worden. Daraus folgt keine gesicherte Diagnose für den gemeldeten Vorfall.

## Änderungen

Prozessgetrennte Sitzungsverzeichnisse verhindern gegenseitiges Löschen von Arbeitsdateien und Anwendungsdateien. Beim Speichern wird zuerst eine unabhängige Projektkopie erstellt, die XML-Serialisierung auf Fehler geprüft und das gesamte ZIP gelesen. Erst anschließend ersetzt ein atomarer Dateisystemvorgang die Zieldatei. Die bisherige Datei wird vorher als `.bak` gesichert. Ein fehlgeschlagener Schritt meldet einen Fehler und setzt den Änderungsstatus nicht zurück. Dateisperren koordinieren neue Instanzen; ein SHA-256-Vergleich erkennt zwischenzeitliche Änderungen der geöffneten Zieldatei. Auf Dateisystemen ohne atomaren Austausch wird mit Fehler abgebrochen, anstatt unsicher zu überschreiben.

Die strengere XML-Prüfung machte auch bisher ignorierte Versuche sichtbar, Swing-Mauslistener und interne Java-Classloader zu speichern. Explizite Persistenzregeln speichern jetzt Gerätestandorte/-texte und Kabelbezüge sowie rekonstruierbare Classloader-Verweise. Listener, Darstellungszustände und Geräteicons werden zur Laufzeit wiederhergestellt. Echte Serialisierungsfehler bleiben Fehler; sie werden nicht pauschal ausgeblendet.

Ein Swing-Timer erstellt bei Änderungen alle 30 Sekunden eine pro Instanz getrennte Wiederherstellungsdatei unter `.filius/recovery`. Vor der Beenden-Abfrage wird ebenfalls ein Sicherungsversuch ausgeführt. Speichern/Verwerfen/Abbrechen wird ausdrücklich abgefragt; ein abgebrochener oder erfolgloser Speichervorgang verhindert das Beenden. Programmeinstellungen werden ebenfalls atomar gespeichert.

## Prüfungen

`SaveSafetyTest` und `run-save-qa.py` prüfen tatsächliche Encoderfehler, gesperrte Ziele, ungültige Zielverzeichnisse, Erhalt der Originaldatei, erfolgreichen Wiederholungsversuch, ZIP-Struktur, `.bak`, extern geänderte Dateien, Speichern unter neuem Namen und zwei gleichzeitig laufende JVMs mit gemeinsamem Profil. Der ursprüngliche Stand scheitert an Encoderfehler und Prozessisolation; der korrigierte Stand besteht diese Tests.

`SaveUiSafetyTest` betätigt den echten Fenster-Schließen-Listener und prüft nach Abbrechen Sichtbarkeit, Änderungsstatus, Wiederherstellungsdatei und deren vorherige Version. Der Modus `timer` wartet auf den tatsächlichen 30-Sekunden-Timer. `FullWorkflowTest` prüft zusätzlich Erstellen, Verbinden, Verschieben, Dokumentation, Hell/Dunkel, Simulation sowie Speichern und erneutes Laden bei 50/100/125/200/300 Prozent Zoom. `SaveCompatibilityTest` prüft eine so erzeugte Datei mit dem unveränderten Filius-2.14.0-JAR.

Bereinigte Ergebnisse liegen unter [test-results](test-results). Persönliche Arbeitsdateien, JVM-Speicherabbilder, Profile und Diagnoseprotokolle sind nicht Teil dieses Repositorys.

## Grenzen

Die Tests reproduzieren konkrete Schwachstellen, nicht den ursprünglichen Fensterverlust. Laufende ältere Versionen ignorieren die neuen Dateisperren und können weiterhin gemeinsame alte Arbeitsverzeichnisse verändern. Ein Stromausfall oder Dateisystemfehler wurde nicht physisch simuliert. Wiederherstellungssicherungen sind regelmäßig erstellte Momentaufnahmen; sie garantieren nicht, dass die letzte Eingabe vor einem Absturz enthalten ist.
