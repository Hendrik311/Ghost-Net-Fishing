# Ghost-Net-Fishing

Prototyp einer Web-App zum Melden und Bergen von Geisternetzen (Fallstudie IPWA02-01, IU Internationale Hochschule).

## Funktionen

* Geisternetz melden (Standort als GPS-Koordinaten, geschätzte Fläche), auch anonym ohne Name und Telefonnummer
* Übersicht der noch zu bergenden Netze mit Status
* Eintragung einer bergenden Person für ein oder mehrere Netze
* Übersicht der geplanten Bergungen mit der jeweils bergenden Person
* Netze als geborgen melden bzw. eine Eintragung zurückziehen

Umgesetzt sind die Anforderungen 1 bis 4 und 6 des Product Backlogs. Der Status „Verschollen“, die Weltkarte und eine Benutzerverwaltung sind nicht Teil des Prototyps.

## Technologien

Java 21, Maven, Jakarta Faces (Mojarra 4.0.29), CDI (Weld 5.1.7), JPA mit Hibernate 6.6.59, MariaDB (Connector/J 3.5.11), Apache Tomcat 10.1

## Start

1. MariaDB starten (z. B. über XAMPP) und eine leere Datenbank `ghostnet` anlegen. Die Zugangsdaten stehen in `src/main/resources/META-INF/persistence.xml`. Die Tabellen legt Hibernate beim ersten Start selbst an.
2. Das Projekt als Maven-Projekt in Eclipse importieren und auf einem Tomcat 10.1 starten.
3. Die Anwendung im Browser öffnen: `http://localhost:<Port>/ghostnet/`

## Hinweis

„Shea Sepherd“ ist eine fiktive Organisation, das Impressum enthält erfundene Angaben. Der Prototyp besitzt keine Anmeldung.
