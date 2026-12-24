# Changelog

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), versions follow [SemVer](https://semver.org/).

## [1.1.0] - 2026-12-24

A database of version 1.0.0 is not converted. Accounts, classes, subjects and the timetable can be moved with the export file.

### Security

- A logged-in pupil could send all 41 REST requests about other people: 41 of 41 in 1.0.0, 0 of 41 now. Among them were giving himself a six
  and creating an administrator.
- Answers of the API contained password hashes. They now have chosen fields only.
- The export put a fixed text in place of a password, and the import used this text as the password. Every imported account now gets a random
  password, shown once to the administrator.
- The author of a grade came from the request. It is now the person who is logged in.
- The API accepted the cookie of a logged-in browser without CSRF protection. It now keeps no session, reads only JSON and gives no CORS
  permission, so a foreign page cannot send a change.
- The first administrator had a fixed password. It now comes from `ADMIN_PASSWORD` or is random, and has to be changed at the first login.
- A temporary password opened the whole API. It now gives no rights until it is changed.
- Passwords of the database and of the demo come from environment variables.

### Fixed

- The description of the API did not open because a library was missing.
- The pupil's attendance tab failed as soon as there was an entry.
- A grade without a value could be saved and stopped the journal of the whole class. It is now refused with a message.
- Deleting a pupil with a note ended with error 500. The pupil's records are now deleted too.
- The second import of the same file turned 3 subjects and 3 classes into 6 and 6. It now adds nothing.
- The import left out lessons of an unknown class or teacher without a message. A record with a missing field or an unknown reference is now
  named in a message and cancels the whole import.
- The application built with the usual command stopped at start, also in Docker. There is one build now and it works.
- A lesson from 10:00 to 09:00 was accepted.
- Days of the timetable in the API were in alphabetical order, with Friday first.
- A parent of two children saw only the timetable of the first one.
- A class teacher could be changed but not removed.

### Added

- Weighted average of grades. The weights were saved in 1.0.0, but nothing used them.
- Class teacher's screen with all subjects of the class.
- An invented school for trying the application out, profile `demo`.
- `docker compose up` with health checks for the application and the database.
- Tests with PostgreSQL in a container: the table of access rules for the API, the rules of the methods used only by the screens, import and
  screens.
- README in English and Polish.

### Changed

- Java 21, Spring Boot 4.2 and Vaadin 25 instead of Java 17, Spring Boot 3 and Vaadin 24.
- The database schema is a Flyway migration. Before, Hibernate changed the tables at every start.
- Lists of people and subjects follow the Polish alphabet. In 1.0.0 they had no fixed order.
- Access rules are in the services, so the screens and the API use the same ones.

## [1.0.0] - 2025-12-10

- The coursework version: accounts, classes, timetable, journal, screens of pupils and parents, import and export, REST API.
