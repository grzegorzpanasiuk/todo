# Plan: pierwszy endpoint REST API (`GET /tasks`)

Data: 2026-12-13
Aktualizacja: 2026-12-16 (plan dopasowany do realizacji), 2026-12-18 (zmiany po review PR #13), 2026-12-21 (`POST /tasks`)

## Cel

Pierwszy krok fazy 2 wskazany przez mentorów: dodać Spring Web i udostępnić przypadek użycia przez REST API. Zaczynamy od pobierania listy zadań, bo `GET` nie przyjmuje danych od użytkownika (bez walidacji i treści żądania). Zostaje sam mechanizm: Spring Web, kontroler i JSON.

Plan fazy 1 (`docs/spring-boot-console-plan.md`) zakładał, że w fazie 2 konsolę zastąpi strona z formularzem (Thymeleaf). Mentorzy wskazali najpierw REST API. Thymeleaf może wrócić później jako osobny krok.

Po tym kroku:

```sh
curl -i localhost:8080/tasks
```

zwraca zadania dodane wcześniej w konsoli (`ADD`):

```
HTTP/1.1 200
Content-Type: application/json

[{"id":1,"description":"Learn Java","done":false,"category":null}]
```

Konsola i serwer działają razem w jednym procesie i korzystają z tego samego beana `TaskService`. To pokazuje sens warstw z fazy 1: dochodzi nowy interfejs, a serwis, repozytorium i domena się nie zmieniają.

### Założenia

- **Najprostsze poprawne rozwiązanie.** Każdy dodatek wchodzi dopiero wtedy, gdy jest potrzebny.
- **Antycel:** kod, którego właściciel dokładnie nie rozumie. Nowe pojęcia wyjaśniamy w kroku, w którym się pojawiają, nie wcześniej.
- Kod pisze właściciel. Przed każdym krokiem z kodem ustalamy: TDD czy najpierw kod, a potem testy z próbą mutacyjną.
- Jeden commit to jedna logiczna zmiana. Każdy commit się buduje i przechodzi testy.

## Decyzje

| Co | Decyzja | Dlaczego |
|---|---|---|
| Adres | `GET /tasks` | W adresie rzeczownik (zasób), czasownikiem jest metoda HTTP. |
| Odpowiedź | `200 OK` i tablica JSON | Najprostszy kształt. Nikt jeszcze nie korzysta z API, więc późniejsza zmiana na obiekt `{"tasks": [...]}` nic nie zepsuje. |
| Brak zadań | `200 OK` i `[]` | Pusta lista to poprawny wynik, a nie błąd. `404` znaczyłoby „nie ma takiego adresu”, a `204` wymusza na kliencie osobną ścieżkę. |
| Kształt zadania | `{"id": 1, "description": "Learn Java", "done": false, "category": null}` | Czyste dane bez prezentacji z konsoli (`001`, wyrównanie, `[ ]`). Kategoria jest częścią API; zadanie bez kategorii ma `null`, z kategorią jej nazwę (`"STUDY"`). |
| Klasa odpowiedzi | `record TaskResponse(int id, String description, boolean done, Category category)` | API to umowa z klientami. Gdyby kontroler zwracał `Task`, JSON wyznaczałyby gettery domeny, a każda zmiana w `Task` zmieniałaby API mimochodem. `Optional` nie trafia do JSON-a: zamieniamy go na `null` na granicy (`orElse(null)`). |
| Konwersja `Task` → `TaskResponse` | `private static TaskResponse toResponse(Task task)` w `TaskController` | Korzysta z niej tylko kontroler i nie potrzebuje jego stanu. Domena nie zna API, więc konwersja nie trafia do `Task`. Gdyby tej zamiany potrzebowała inna klasa, przeniesiemy ją do rekordu jako `TaskResponse.from(Task)`. |
| Kontroler | `TaskController` (`@RestController`), `TaskService` przez konstruktor, `@GetMapping("/tasks")` zwraca `List<TaskResponse>` | Drugi interfejs obok `TaskConsole`. Rozmawia tylko z serwisem. |
| Kolejność pracy | Najpierw kontroler zwracający `List<Task>` i testy, potem refaktoryzacja do `TaskResponse` bez zmian w testach | Testy powstałe przed refaktoryzacją dowodzą, że kształt JSON-a się nie zmienił. |
| Test kontrolera | `@SpringBootTest` + `MockMvc`, prawdziwy `TaskService`, repozytorium podmienione na `TestTaskRepository` czyszczone w `@BeforeEach`, id zadań z wyniku `add()`, bez Mockito | Test obejmuje cały łańcuch aż do JSON-a. Zmienione po review PR #13: `@WebMvcTest` to test wycinka (tylko warstwa web), a `@DirtiesContext` budował kontekst od zera w każdym teście i źle by się skalował. |

### Świadomie pominięte

- `ResponseEntity`: potrzebny dopiero wtedy, gdy status zależy od wyniku (`GET /tasks/1` → `404`, `POST` → `201`/`400`). `GET /tasks` zawsze zwraca `200`.
- Opakowanie `{"tasks": [...]}` (`TaskListResponse`).
- Osobna klasa mappera albo MapStruct: jedno mapowanie, w jedną stronę, bez zależności.
- `POST /tasks` z `AddTaskRequest`, `GET /tasks/1`, usuwanie, oznaczanie, kategorie w REST, Thymeleaf.

## Kroki

| # | Co | Sprawdzenie | Commit |
|---|---|---|---|
| 0 | Gałąź robocza `list-tasks-endpoint` z `main` (po PR #12 jedyna linia rozwoju) | `git status` | – |
| 1 | Ten plan | – | `docs: add plan for GET /tasks endpoint` |
| 2 | Zależność Spring Web w `pom.xml` (`spring-boot-starter-webmvc`) | `mvn -q test` zielony, w logu `Tomcat started on port 8080`, `curl localhost:8080/tasks` daje `404` | `build: add Spring Web` |
| 3 | Zależność testowa `spring-boot-starter-webmvc-test` (`@WebMvcTest`, `MockMvc`) | `mvn -q test` zielony | `build: add Spring MVC test support` |
| 4 | Poprawka: beany `System.in`/`System.out` bez metody zamykającej. Wyszła przy `@DirtiesContext`: zamknięcie kontekstu zamykało `System.in`, a przez nie Maven komunikuje się z JVM testów | `mvn test` zielony | `fix: keep System.in and System.out open when context closes` |
| 5 | `TaskController` z `GET /tasks` zwracający `List<Task>` + `TaskControllerTest` | pusta lista i lista z zadaniem; próba mutacyjna `return List.of()` | `feat: add GET /tasks endpoint` |
| 6 | Test zadania zrobionego z kategorią | przechodzi na kontrolerze z `List<Task>`; zabija mutanty `done` i `category` | `test: cover done task with category in GET /tasks` |
| 7 | `TaskResponse` i `toResponse` w kontrolerze | testy bez zmian, zielone | `refactor: return TaskResponse from GET /tasks` |
| 8 | Weryfikacja ręczna: `mvn spring-boot:run`, `ADD`/`MARK`/`CATEGORIZE` w konsoli, `curl -i localhost:8080/tasks` | zadania w JSON | – |
| 9 | `TaskController`, `TaskControllerTest` i `curl` w `CLAUDE.md`, ten plan dopasowany do realizacji | – | `docs: describe REST API in CLAUDE.md` |
| 10 | PR `list-tasks-endpoint` → `main` | review mentorów | – |

### Zmiany po review (PR #13)

| Uwaga | Zmiana | Commit |
|---|---|---|
| asercja `id == 1` zakłada sposób nadawania id | testy biorą id z wyniku `taskService.add()` | `test: use task id returned by add in TaskControllerTest` |
| `@WebMvcTest` to test wycinka, a test sprawdza całą aplikację | `@SpringBootTest` + `@AutoConfigureMockMvc`, wejście i wyjście konsoli podmienione przez `@TestBean` | `test: run TaskControllerTest against full application context` |
| `@DirtiesContext` źle się skaluje; zamiast niego testowa implementacja repozytorium z `deleteAll()` | interfejs `TaskRepository` + `InMemoryTaskRepository` | `refactor: extract TaskRepository interface` |
| jw. | `TestTaskRepository` w `src/test` (delegacja do `InMemoryTaskRepository`, `deleteAll()` podmienia je na puste), czyszczenie w `@BeforeEach`, bez `@DirtiesContext` | `test: reset task repository between controller tests` |

## Dalsze etapy

Każdy etap to osobna gałąź od `main` i osobny PR.

1. **Profile: zrobione** (gałąź `spring-profiles`, PR po scaleniu #13). Domyślnie działa REST API bez konsoli. Profil `console` uruchamia konsolę bez serwera WWW (`spring.main.web-application-type=none`), więc proces kończy się po `EXIT`. Beany konsoli przeniesione do `ConsoleConfiguration`. `TaskControllerTest` nie podmienia już konsoli; `TodoApplicationTest` działa z `@ActiveProfiles("console")` i sprawdza wyjście konsoli. Kolejność z pakietami zamieniona, żeby szybciej usunąć obejście z konsolą w testach.
2. **Pakiety `core`, `web`, `console`: zrobione** (gałąź `package-structure`, PR po scaleniu #14). Trzy commity przenoszące, każdy osobno zielony: najpierw `core` (z potrzebnymi zmianami na `public`: `DescriptionError`, `MarkResult`, metody `TaskService`, `Category.fromText`, stałe długości opisu w `Task`), potem `web` i `console` (same przeniesienia). Reguły zależności między pakietami mogą pilnować testy ArchUnit (backlog).
3. **`POST /tasks`: zrobione** (gałąź `add-task-endpoint`, PR po scaleniu #15). Po profilach tryb REST nie ma jak dodać zadania, więc to następny endpoint. Interfejs repozytorium już jest (z review PR #13). Przed `POST` zostaje bezpieczeństwo wątków, bo zapisy przyjdą z wielu wątków Tomcata naraz: `synchronized` na metodach `InMemoryTaskRepository` i `List.copyOf` w `findAll` (jedna blokada obejmuje `nextId` i listę; kolekcje współbieżne z `AtomicInteger` też byłyby poprawne, ale to dwa mechanizmy zamiast jednego). Bez testu współbieżności (temat w backlogu). Przygotowanie danych w `TaskControllerTest` przeszło z `TaskService` na `POST`, żeby test rozmawiał z aplikacją przez HTTP (uwaga z review o CRUD); oznaczanie i kategoria zostają przez serwis, dopóki nie mają endpointów. Decyzje:
   - **Sukces: `201 Created` i całe zadanie (`TaskResponse`)**, jak w API produkcyjnych: klient od razu widzi, co zapisano (id, `done`, przycięty opis). Wymaga, żeby `TaskService.add` i `TaskRepository.add` zwracały `Task` zamiast id (osobny commit `refactor:` przed endpointem).
   - **Bez nagłówka `Location`**, dopóki nie ma `GET /tasks/{id}`: wskazywałby adres, który zwraca `404`.
   - **`trim` na granicy**: ta sama zasada co w konsoli, wejście przycinane raz. Po review w konstruktorze kompaktowym `AddTaskRequest` (razem z zamianą `null` na `""`), więc rekord żądania jest zawsze znormalizowany.
   - **Brak opisu (`{}` lub `null`) traktowany jak `""`**: serwis zwraca `BLANK` i `TOO_SHORT`, klient dostaje `400` zamiast `500` z `NullPointerException`. Reguły zostają w domenie, format błędu jest jeden.
   - **Za krótki lub za długi opis (po `trim`)**: błędy `TOO_SHORT` / `TOO_LONG` z serwisu, odpowiedź `400`. Kontroler nie powtarza reguł, tylko zamienia wynik serwisu na status. Bean Validation (`@NotBlank`) świadomie pominięte (Tematy na później).
   - **Format odpowiedzi `400`**: `{"status": 400, "errors": [{"field": "description", "code": "BLANK"}, ...]}` (rekordy `ErrorResponse` i `ValidationError`). `timestamp` usunięty po review: nie miał odbiorcy (klient zna czas odpowiedzi, logi serwera mają własny), a `Instant.now()` utrudniał testy. Testy nie zakładają kolejności błędów (`containsInAnyOrder`). Kody z `DescriptionError` zamiast tekstów: komunikaty to prezentacja, zostają w konsoli. `field` przy każdym błędzie, bo kiedyś błędy mogą dotyczyć różnych pól. Rozważone i odrzucone: `ProblemDetail` (RFC 9457) i domyślny format Spring Boot z `message`. Błędy samego Springa (np. niepoprawny JSON) zostają w domyślnym formacie Boot (`timestamp`, `status`, `error`, `path`).
4. **Endpointy zmieniające zadanie (oznaczanie, kategoria): najpierw luka wątkowa w `Task`.** `findById` zwraca obiekt `Task` z listy, a `TaskService.markAsDone` i `assignCategory` zmieniają go poza repozytorium, więc poza blokadą. Dwa równoległe żądania mogą wtedy np. oba dostać `MARKED`. Dopóki zmiany przychodzą tylko z konsoli (osobny tryb, jeden wątek), nie szkodzi. Możliwe rozwiązanie: niezmienny `Task` i zapis nowej wersji przez repozytorium.
5. **`DELETE /tasks/{id}`: zrobione** (gałąź `delete-task-endpoint`). Korzysta z istniejącego `TaskService.delete`, więc zmienia się tylko `web`; nie zmienia `Task`, więc nie dotyczy go luka z punktu 4. Decyzje:
   - **`204 No Content` bez treści** po usunięciu, **`404 Not Found` bez treści**, gdy zadania nie ma. `ErrorResponse` opisuje błędy pól JSON-a, a tu nie ma ani pola, ani JSON-a.
   - **Drugie `DELETE` tego samego id daje `404`.** `DELETE` jest idempotentne co do stanu serwera, a status może się różnić; `404` mówi klientowi prawdę.
   - `DELETE /tasks/abc` daje `400` od Springa (nie da się zamienić na `int`), bez naszego kodu.
   - Javadoc `TaskService.delete` opisuje wynik (`false` = nie ma zadania), bo kontroler zamienia go na `404`.
   - Następny kandydat: `GET /tasks/{id}` i nagłówek `Location` w odpowiedzi `POST`.

## Tematy na później (kandydaci do `docs/learning-backlog.md`)

- Bezpieczeństwo wątków `InMemoryTaskRepository`: w trybie REST z listy w pamięci korzysta wiele wątków Tomcata naraz. Dopóki jest tylko `GET`, nikt nie zapisuje; problem wraca z `POST /tasks` (etap 3 w „Dalszych etapach”). Rozwiązane w etapie 3 (`synchronized`); zostaje luka w `Task` (etap 4).
- Co się dzieje po `EXIT`: proces się nie kończył, bo Tomcat nadal działał. Rozwiązane przez profile (etap 1).
- Walidacja adnotacjami Springa (`@NotBlank`, `@Size`) a obecna walidacja w `Task` i `TaskService` (`Either`), przy kroku z `POST`.
- Dedykowany mapper i MapStruct: kiedy warto.
