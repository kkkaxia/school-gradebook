<a id="readme-top"></a>

<p align="right"><a href="README.md">English</a> | <b>Polski</b></p>

<img src="docs/banner.png" alt="Baner z tytułem i dziennikiem klasy 1A: uczniowie i ich kolorowe oceny" width="100%">

[![CI](https://img.shields.io/github/actions/workflow/status/kkkaxia/school-gradebook/ci.yml?style=for-the-badge&label=testy&color=1e2648)](https://github.com/kkkaxia/school-gradebook/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/java-21-1e2648?style=for-the-badge)
![Spring Boot 4](https://img.shields.io/badge/spring_boot-4-1e2648?style=for-the-badge)
[![Licencja: MIT](https://img.shields.io/badge/licencja-MIT-b5470f?style=for-the-badge)](LICENSE)

# Dziennik szkolny

Internetowy dziennik dla szkoły: oceny, frekwencja, zadania domowe, uwagi i plan zajęć. Uczeń, rodzic, nauczyciel i administrator mają osobne
ekrany. W wersji 1.0.0 zalogowany uczeń mógł wysłać wszystkie 41 zapytań REST API dotyczących innych osób. Teraz za każdym razem dostaje
odmowę, a test sprawdza każde zapytanie dla każdej roli.

[Ekrany](#ekrany) | [Uprawnienia](#kto-co-może) | [Znalezione błędy](#błędy-znalezione-przy-przepisywaniu) | [Uruchomienie](#uruchomienie) | [Struktura](#struktura)

<img src="docs/demo.gif" alt="Nauczycielka stawia Zofii szóstkę z wagą 5, potem Zofia loguje się i widzi ocenę oraz nową średnią" width="100%">

Nauczycielka stawia szóstkę z wagą 5. Uczennica loguje się i widzi nową ocenę, a jej średnia ważona wynosi 5,13 zamiast 4,73.

## Ekrany

Szkoła na zrzutach ekranu jest zmyślona i uruchamia się razem z aplikacją.

<table>
<tr>
<td width="50%"><img src="docs/screens/login.png" alt="Formularz logowania z polami na email i hasło" width="100%"><br><b>Logowanie</b><br>Nowe konto dostaje hasło tymczasowe. Dopóki użytkownik go nie zmieni, nie otworzy żadnego innego ekranu.</td>
<td width="50%"><img src="docs/screens/journal.png" alt="Dziennik klasy 1A z matematyki: ośmioro uczniów z ocenami i średnimi" width="100%"><br><b>Dziennik nauczyciela</b><br>Oceny, frekwencja, zadania domowe i uwagi dla klas, które nauczyciel ma w planie zajęć.</td>
</tr>
<tr>
<td><img src="docs/screens/pupil.png" alt="Oceny uczennicy z czterech przedmiotów, przy matematyce widać daty, wagi i komentarze" width="100%"><br><b>Oceny ucznia</b><br>Po kliknięciu przedmiotu widać daty, wagi i komentarze. Rodzic ma taki sam ekran dla każdego dziecka.</td>
<td><img src="docs/screens/timetable.png" alt="Plan zajęć klasy 1A od poniedziałku do piątku" width="100%"><br><b>Plan zajęć</b><br>Układa go administrator. Nie zapisze lekcji, która nakłada się na inną lekcję tej samej klasy lub nauczyciela.</td>
</tr>
</table>

## Kto co może

Wersja 1.0.0 sprawdzała tylko, czy ktoś jest zalogowany. Teraz reguły są w serwisach, z których korzystają i ekrany, i REST API.

<img src="docs/access.png" alt="Tabela 41 zapytań: w wersji 1.0.0 uczeń mógł wysłać wszystkie, teraz 0 o innych osobach i 4 o sobie" width="100%">

- Nauczyciel wpisuje oceny, zadania i frekwencję tylko klasom i przedmiotom z własnego planu. Wychowawca widzi też oceny swojej klasy
  ze wszystkich przedmiotów.
- Uczeń i rodzic mogą tylko czytać: uczeń swoje dane, rodzic dane swoich dzieci.
- Administrator prowadzi konta, klasy i plan zajęć. Oceny widzi, ale nie może ich zmienić.

Wiersz wersji 1.0.0 pochodzi z ręcznego pomiaru: stara wersja została uruchomiona, uczeń zalogował się i wysłał 41 zapytań o innych osobach.
Żaden test tego nie powtarza, bo stary kod jest już tylko w historii.

Oczekiwane odpowiedzi obecnej wersji są w pliku [`access-table.csv`](src/test/resources/access-table.csv). `AccessTableIT` wysyła 41 zapytań w 8 sytuacjach:
siedmiu z obrazka i jednej bez konta. Razem to 328 sprawdzeń. Test nie przejdzie, jeśli w tabeli zabraknie nowego zapytania, a osobny test
pilnuje, żeby każda metoda serwisu miała regułę. Metody, z których korzystają tylko ekrany, wywołuje w `ServiceAccessIT` dziewięć osób,
od administratora po kogoś bez konta.

## Błędy znalezione przy przepisywaniu

Każdy błąd został najpierw powtórzony na wersji 1.0.0, a potem objęty testem.

| Miejsce | Błąd w 1.0.0 | Skutek | Teraz |
|---|---|---|---|
| REST API | sprawdzane było tylko logowanie | uczeń mógł postawić sobie szóstkę i założyć konto administratora | reguły dla każdej roli |
| REST API | odpowiedzi zawierały całe rekordy z bazy | każdy użytkownik dostawał hasze haseł | odpowiedzi mają tylko wybrane pola |
| Dziennik | dało się zapisać ocenę bez wartości | przestawał się otwierać dziennik całej klasy | aplikacja odmawia i podaje powód |
| Frekwencja | dane były czytane po zamknięciu sesji bazy | zakładka ucznia przestawała działać po pierwszym wpisie | zakładka się otwiera |
| Konta | uwagi nadal wskazywały na usuwanego ucznia | błąd 500, uczeń zostawał w bazie | wpisy ucznia są usuwane razem z nim |
| Import | przedmioty i klasy były dodawane od nowa | po drugim imporcie z 3 klas robiło się 6 | ten sam plik niczego nie dodaje |
| Import | tekst wpisany w miejsce hasła stawał się hasłem | na zaimportowane konta mógł się zalogować każdy | każde konto dostaje losowe hasło |
| Docker | zwykła kompilacja pomijała pliki ekranów | aplikacja kończyła pracę przy starcie | uruchamia ją jedno polecenie |

Pełna lista jest w [CHANGELOG.md](CHANGELOG.md) (po angielsku).

## Uruchomienie

Wystarczy Docker. Pierwsza kompilacja pobiera biblioteki i trwa kilka minut.

```bash
git clone https://github.com/kkkaxia/school-gradebook.git
cd school-gradebook
docker compose up -d --build --wait
```

Aplikacja działa pod adresem <http://localhost:8080>. Hasło do wszystkich kont to `demo-school`:

| Konto | Osoba |
|---|---|
| `teacher@example.com` | uczy matematyki w trzech klasach, wychowawczyni 1A |
| `student@example.com` | uczennica klasy 1A |
| `parent@example.com` | mama dwóch uczennic, z 1A i 1B |
| `admin@example.com` | administratorka |

Opis REST API jest pod adresem <http://localhost:8080/swagger-ui.html>. `docker compose down -v` zatrzymuje wszystko i usuwa dane. Jeśli port
8080 jest zajęty, przed poleceniem trzeba dopisać `APP_PORT=8090`.

Tak uruchamia się pustą szkołę z jednym administratorem, `admin@example.com`. Pierwsze polecenie usuwa zmyśloną szkołę, a hasło musi mieć co
najmniej 8 znaków:

```bash
docker compose down -v
PROFILE= ADMIN_PASSWORD=<hasło> docker compose up -d --build --wait
```

Wszystkie ustawienia są na początku pliku [`compose.yml`](compose.yml).

Testy: `./mvnw verify`. Potrzebują Javy 21 i Dockera, bo uruchamiają własną bazę PostgreSQL.

## Struktura

```text
src/main/java/pl/kzinchuk/edziennik/
  model/, repository/   tabele i zapytania
  security/             logowanie, reguły dostępu, hasła
  service/              działanie aplikacji, każda metoda ze swoją regułą
  api/                  kontrolery REST
  view/                 ekrany w Vaadin
  setup/                pierwszy administrator, zmyślona szkoła
src/main/resources/db/  schemat bazy (Flyway)
src/test/               tabela uprawnień, serwisy, ekrany
tools/                  skrypty do obrazków w tym pliku
```

## Ograniczenia

- Otwarta sesja działa dalej, nawet gdy administrator usunie konto albo zmieni hasło.
- Liczba prób logowania nie jest ograniczona.
- Frekwencja ma jeden wpis na przedmiot i dzień, więc dwie lekcje tego samego przedmiotu z rzędu mają wspólny wpis.
- Eksport obejmuje konta, klasy, przedmioty i plan zajęć. Oceny, uwagi i frekwencja zostają w bazie.
- Dwie klasy mogą mieć w planie tę samą salę o tej samej godzinie.

## O projekcie

Projekt z programowania w języku Java na Politechnice Lubelskiej, grudzień 2025. Pierwsza wersja jest w
[historii](https://github.com/kkkaxia/school-gradebook/commits/main), kod został przepisany w grudniu 2026.

Kontakt: [mail@kkkaxia.com](mailto:mail@kkkaxia.com), [LinkedIn](https://www.linkedin.com/in/kateryna-zinchuk-951a0134a)

<p align="right">(<a href="#readme-top">do góry</a>)</p>
