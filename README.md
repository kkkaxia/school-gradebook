<a id="readme-top"></a>

<p align="right"><b>English</b> | <a href="README.pl.md">Polski</a></p>

<img src="docs/banner.png" alt="Banner with the title and the journal of class 1A: pupils and their coloured grades" width="100%">

[![CI](https://img.shields.io/github/actions/workflow/status/kkkaxia/school-gradebook/ci.yml?style=for-the-badge&label=tests&color=1e2648)](https://github.com/kkkaxia/school-gradebook/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/java-21-1e2648?style=for-the-badge)
![Spring Boot 4](https://img.shields.io/badge/spring_boot-4-1e2648?style=for-the-badge)
[![License: MIT](https://img.shields.io/badge/license-MIT-b5470f?style=for-the-badge)](LICENSE)

# School gradebook

A web gradebook for a school: grades, attendance, homework, notes and the timetable, with separate screens for pupils, parents, teachers and
the administrator. In version 1.0.0 a logged-in pupil could send all 41 requests of the REST API about other people. Now each of
them is refused, and a test checks every request for every role.

[Screens](#screens) | [Access rules](#who-can-do-what) | [Mistakes found](#mistakes-found-while-rewriting) | [Run it](#run-it) | [Structure](#structure)

<img src="docs/demo.gif" alt="A teacher gives Zofia a six with weight 5, then Zofia logs in and sees the grade and her new average" width="100%">

A teacher gives a six with weight 5. The pupil logs in, sees the grade, and her weighted average is 5.13 instead of 4.73.

## Screens

The interface is in Polish. The school on the pictures is invented and comes with the application.

<table>
<tr>
<td width="50%"><img src="docs/screens/login.png" alt="Login form with an email and a password" width="100%"><br><b>Login</b><br>A new account gets a temporary password. Until it is changed, no other screen opens.</td>
<td width="50%"><img src="docs/screens/journal.png" alt="Journal of class 1A in mathematics: eight pupils with grades and averages" width="100%"><br><b>Teacher's journal</b><br>Grades, attendance, homework and notes for the classes from the teacher's own timetable.</td>
</tr>
<tr>
<td><img src="docs/screens/pupil.png" alt="Grades of one pupil in four subjects, mathematics opened with dates, weights and comments" width="100%"><br><b>Pupil's grades</b><br>A click on a subject shows dates, weights and comments. Parents have the same screen for each child.</td>
<td><img src="docs/screens/timetable.png" alt="Timetable of class 1A from Monday to Friday" width="100%"><br><b>Timetable</b><br>The administrator edits it. A lesson that overlaps another one of the same class or teacher is refused.</td>
</tr>
</table>

## Who can do what

Version 1.0.0 only checked that somebody was logged in. The rules are now in the services, which both the screens and the REST API use.

<img src="docs/access.png" alt="Table of 41 requests: a pupil could send all of them in 1.0.0, now 0 about others and 4 about own data" width="100%">

- A teacher writes grades, homework and attendance only for the classes and subjects in their own timetable. A class teacher also
  reads the grades of that class in all subjects.
- Pupils and parents only read, and only their own data or the data of their children.
- The administrator manages accounts, classes and the timetable, and reads grades but cannot change them.

The row for 1.0.0 was measured by hand: the old version was started, a pupil logged in and sent the 41 requests about other people. No test repeats
it, because the old code is only in the history.

The expected answers of the current version are in [`access-table.csv`](src/test/resources/access-table.csv). `AccessTableIT` sends 41 requests in 8 situations, the
seven from the picture and one without an account, which gives 328 checks. A new endpoint missing from the table fails the test, and so does
a service method without a rule. Methods that only the screens use are called in `ServiceAccessIT` by nine people, from the administrator to
somebody without an account.

## Mistakes found while rewriting

Each one was first repeated on version 1.0.0, then covered by a test.

| Place | Mistake in 1.0.0 | Effect | Now |
|---|---|---|---|
| REST API | only the login was checked | a pupil could give himself a six and create an administrator | rules for each role |
| REST API | answers contained whole database records | password hashes were sent to every user | answers have chosen fields only |
| Journal | a grade could be saved without a value | the journal of the whole class stopped opening | refused with a message |
| Attendance | data was read after the database session had ended | the pupil's tab failed after the first entry | the tab opens |
| Accounts | notes still pointed to a deleted pupil | error 500, the pupil stayed | records of the pupil are deleted too |
| Import | subjects and classes were added again | a second import turned 3 classes into 6 | the same file adds nothing |
| Import | the text put in place of a password became the password | anybody could log in to imported accounts | each account gets a random one |
| Docker | the usual build left out the files of the screens | the application stopped at start | one command starts it |

The full list is in the [changelog](CHANGELOG.md).

## Run it

Only Docker is needed. The first build downloads the libraries and takes a few minutes.

```bash
git clone https://github.com/kkkaxia/school-gradebook.git
cd school-gradebook
docker compose up -d --build --wait
```

Open <http://localhost:8080> and log in with the password `demo-school`:

| Account | Person |
|---|---|
| `teacher@example.com` | teaches mathematics in three classes, class teacher of 1A |
| `student@example.com` | pupil of class 1A |
| `parent@example.com` | mother of two girls, from 1A and 1B |
| `admin@example.com` | administrator |

The REST API is described at <http://localhost:8080/swagger-ui.html>. `docker compose down -v` stops everything and deletes the data. If port
8080 is taken, put `APP_PORT=8090` before the command.

An empty school with one administrator, `admin@example.com`. The first command removes the invented school, the password needs at least 8 characters:

```bash
docker compose down -v
PROFILE= ADMIN_PASSWORD=<password> docker compose up -d --build --wait
```

All settings are at the top of [`compose.yml`](compose.yml).

Tests: `./mvnw verify`. They need Java 21 and Docker, because they start their own PostgreSQL.

## Structure

```text
src/main/java/pl/kzinchuk/edziennik/
  model/, repository/   tables and queries
  security/             login, access rules, passwords
  service/              what the application does, each method with its rule
  api/                  REST controllers
  view/                 screens in Vaadin
  setup/                first administrator, invented school
src/main/resources/db/  database schema (Flyway)
src/test/               table of access rules, services, screens
tools/                  scripts for the pictures in this file
```

## Limitations

- A session that is already open keeps working after the administrator deletes the account or resets the password.
- There is no limit on login attempts.
- Attendance has one entry per subject and day, so two lessons of the same subject in a row share it.
- Export covers accounts, classes, subjects and the timetable. Grades, notes and attendance stay in the database.
- Two classes can be planned in the same room at the same time.

## About

Coursework from Java Programming at Lublin University of Technology, December 2025. The first version is in the
[history](https://github.com/kkkaxia/school-gradebook/commits/main), the code was rewritten in December 2026.

Contact: [mail@kkkaxia.com](mailto:mail@kkkaxia.com), [LinkedIn](https://www.linkedin.com/in/kateryna-zinchuk-951a0134a)

<p align="right">(<a href="#readme-top">back to top</a>)</p>
