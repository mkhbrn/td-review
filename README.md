# Geräteausleihe

Das Testprojekt verwaltet einen kleinen Gerätebestand. Die Angular-Oberfläche zeigt den Bestand und die Ausleihhistorie, erfasst neue Ausleihen und ermöglicht Verlängerungen und Rückgaben. Das Hauptbackend stellt die REST-API bereit und liefert den Angular-Build aus. PostgreSQL speichert den Bestand. Ein eigener Spring-Boot-Prüfservice berechnet die Empfehlung für die erste Funktionsprüfung eines Geräts.

## Seiten der Anwendung

| Route | Funktion |
| --- | --- |
| `/` | Bestand, Verfügbarkeit und anstehende Rückgaben |
| `/geraete` | Geräte suchen und nach Verfügbarkeit filtern |
| `/geraete/neu` | Ein Gerät mit einer eindeutigen Inventarnummer erfassen |
| `/geraete/:id` | Gerätedetails, letzte Rückgabe, Ausleihhistorie, Prüfempfehlung und Start einer Ausleihe mit vorausgewähltem Gerät |
| `/ausleihen` | Ausleihen nach Gerät, Inventarnummer, Name und Status filtern |
| `/ausleihen/neu` | Eine Ausleihe erfassen |
| `/ausleihen/:id` | Frist und Status prüfen, Frist verlängern oder Rückgabe erfassen |
| `/statistik` | Monatsstatistik und durchschnittliche geplante Ausleihdauer für die letzten 3, 6 oder 12 Monate aufrufen |

Spring Boot liefert für direkte Aufrufe der Angular-Seiten den Einstiegspunkt der Anwendung aus. API-Anfragen unter `/api` und statische Dateien nutzen ihre regulären Server-Routen.

## Start mit Docker Compose

Starte Docker und führe den Befehl im Repository-Verzeichnis `Testprojekt-Evaluation` aus.

```shell
docker compose up --build
```

Die Anwendung ist unter [localhost:8080](http://localhost:8080) erreichbar. Der Prüfservice läuft auf Port 8081. Flyway richtet das Schema, die Datenbankroutinen und die Beispieldaten beim ersten Start ein. Die Daten bleiben im Compose-Volume erhalten. Bei belegten Ports können `APP_PORT`, `DB_PORT` und `INSPECTION_PORT` für Compose gesetzt werden. `DB_PASSWORD` überschreibt das lokale Standardpasswort bei der Einrichtung.

## Lokale Entwicklung

Voraussetzungen sind JDK 21, Maven und Node.js 24 mit npm. PostgreSQL und der Prüfservice können weiter über Compose laufen.

```shell
docker compose up --build -d db inspection
```

Baue zunächst das Frontend und starte anschließend das Spring-Boot-JAR.

```shell
cd frontend
npm ci
npm run build
cd ../backend
mvn clean verify
java -jar target/geraeteausleihe-1.0.0.jar
```

Für die getrennte Entwicklung läuft das Backend mit `mvn spring-boot:run` aus `backend/` und Angular mit `npm start` aus `frontend/`. Angular ist dann unter [localhost:4200](http://localhost:4200) erreichbar und leitet `/api` an Spring Boot auf Port 8080 weiter. Das Backend nutzt lokal Port 5433 für PostgreSQL und Port 8081 für den Prüfservice. Die Ziele lassen sich über `SPRING_DATASOURCE_URL` und `APP_INSPECTION_SERVICE_URL` überschreiben. Der Prüfservice kann auch eigenständig mit `mvn spring-boot:run` aus `inspection-service/` gestartet werden.

## Prüfservice und Review-Grenze

Für `GET /api/devices/{id}/inspection` zählt das Hauptbackend abgeschlossene Ausleihen in PostgreSQL. Anschließend fragt es den Prüfservice per `GET /api/inspection/recommendation` mit Gerätekategorie und Anzahl ab. Der Prüfservice liefert die Prüfschwelle und die verbleibenden Rückgaben bis zur ersten Funktionsprüfung. Bei einem Ausfall des Prüfservice bleiben Gerätedetails, Ausleihhistorie und die Ausleihe selbst bedienbar.

Die [Review-Konfiguration](agent-service.yaml) liegt an der Repository-Wurzel. `project_directory: .` umfasst dieses Repository. `ignore_patterns` schließt `/inspection-service/` von eigenen Review-Aufgaben aus. Der Quellcode des Prüfservice ist im Lesekontext des Hauptprojekts verfügbar. Die Modellkonfiguration verwendet den Alias `litellm-topdev/honig`.

## Weitere API-Abfragen

| Endpunkt | Verhalten |
| --- | --- |
| `GET /api/loans/page?offset=2&limit=1` | Liefert eine Seite aus der nach Ausleihbeginn und ID absteigend sortierten Liste. `offset` zählt übersprungene Einträge ab 0. `limit` erlaubt 1 bis 100 Einträge. Die Standardwerte sind 0 und 25. |
| `GET /api/reports/planned-duration?months=6` | Liefert `averageDays` für Ausleihen, die im gewählten Zeitraum begannen. Der laufende Monat ist enthalten. Ein Zeitraum ohne Ausleihen liefert `null`. |
| `GET /api/reports/return-free-days?from=2026-01-01&through=2026-01-07` | Liefert die Kalendertage ohne Rückgabe in aufsteigender Reihenfolge. Beide Grenzen sind eingeschlossen. Das Intervall darf bis zu 366 Tage umfassen. |

## Fachregeln

- Ein Gerät kann höchstens eine offene Ausleihe haben. Nach der Rückgabe ist es wieder verfügbar.
- Inventarnummern sind eindeutig und werden in Großbuchstaben gespeichert.
- Gerätekategorien haben höchstens 60 Zeichen.
- Die erstmalige Ausleihe dauert 1 bis 14 Kalendertage. Der Ausleihtag zählt als erster Tag. Am Fälligkeitstag kann das Gerät noch pünktlich zurückgegeben werden.
- Eine offene und noch nicht überfällige Ausleihe kann um 1 bis 7 Tage verlängert werden. Die Anzahl der Verlängerungstage wird zum bisherigen Fälligkeitstag addiert. Die Gesamtdauer beträgt höchstens 28 Kalendertage. Die Detailseite zeigt die noch zulässige Verlängerungsdauer an.
- Die Monatsstatistik zeigt, wie viele Ausleihen im gewählten Zeitraum begannen und wie viele davon bereits oder verspätet zurückgegeben wurden. Der laufende Monat ist in jedem Zeitraum enthalten.
- Die geplante Ausleihdauer umfasst den Ausleihtag und den Fälligkeitstag. Die letzte Rückgabe ist das jüngste tatsächliche Rückgabedatum des Geräts.

## Projektstruktur

| Pfad | Inhalt |
| --- | --- |
| `backend/src/main/java/de/evaluation/loan/` | REST-Controller, Fachlogik und parametrisierte SQL-Abfragen mit Spring JDBC |
| `backend/src/main/resources/db/migration/` | Schema, Demo-Daten, PostgreSQL-Prozedur für Rückgaben und SQL-Funktion für die Monatsstatistik |
| `backend/src/test/` | Tests für Fristberechnung, Rückgabe und Verlängerung |
| `inspection-service/` | Eigenständige Spring-Boot-Anwendung mit REST-API und Regeln für die erste Funktionsprüfung |
| `frontend/src/app/` | Angular-Routen, Seitenkomponenten, Formulare und API-Anbindung |
