# Plan: pierwszy endpoint REST API (`GET /tasks`)

Data: 2026-12-13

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

[{"id":1,"description":"Learn Java","done":false}]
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
| Kształt zadania | `{"id": 1, "description": "Learn Java", "done": false}` | Czyste dane bez prezentacji z konsoli (`001`, wyrównanie, `[ ]`). |
| Klasa odpowiedzi | `record TaskResponse(int id, String description, boolean done)` | API to umowa z klientami. Gdyby kontroler zwracał `Task`, JSON wyznaczałyby gettery domeny, a każda zmiana w `Task` (np. `getCategory()`) zmieniałaby API mimochodem. |
| Konwersja `Task` → `TaskResponse` | `static TaskResponse from(Task task)` w rekordzie | Domena nie zna API (warstwa zewnętrzna zna wewnętrzną, nie odwrotnie). Metoda w rekordzie da się przetestować bez Springa i użyć w kolejnych endpointach. |
| Kontroler | `TaskController` (`@RestController`), `TaskService` przez konstruktor, `@GetMapping("/tasks")` zwraca `List<TaskResponse>` | Drugi interfejs obok `TaskConsole`. Rozmawia tylko z serwisem. |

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
| 2 | Zależność Spring Web w `pom.xml` (w Spring Boot 4 prawdopodobnie `spring-boot-starter-webmvc`, do sprawdzenia) | `mvn -q test` zielony (w tym `TodoApplicationTest`), w logu `Tomcat started on port 8080`, `curl localhost:8080/tasks` daje `404` | `build: add Spring Web` |
| 3 | `TaskResponse` z `from(Task)` + `TaskResponseTest` | 2 testy: nowe zadanie (`done = false`) i zrobione (`done = true`) | `feat: add task response for REST API` |
| 4 | `TaskController` z `GET /tasks` + test `@WebMvcTest` z `MockMvc` | pusta lista i lista z zadaniem | `feat: add GET /tasks endpoint` |
| 5 | Weryfikacja ręczna: `mvn spring-boot:run`, `ADD` w konsoli, `curl -i localhost:8080/tasks` | zadanie w JSON | – |
| 6 | `TaskController` i nowe polecenia w `CLAUDE.md` | – | `docs: describe REST API in CLAUDE.md` |
| 7 | PR `list-tasks-endpoint` → `main` | review mentorów | – |

W kroku 4 trzeba zdecydować, czy test kontrolera używa zamockowanego serwisu (`@MockitoBean`), czy prawdziwego. Przy mocku najpierw osobny commit `build:` z konfiguracją agenta Mockito dla Javy 25.

## Tematy na później (kandydaci do `docs/learning-backlog.md`)

- Bezpieczeństwo wątków `TaskRepository`: z listy w pamięci korzystają teraz równocześnie wątek konsoli i wątki Tomcata.
- Co się dzieje po `EXIT`: proces się nie kończy, bo Tomcat nadal działa.
- Walidacja adnotacjami Springa (`@NotBlank`, `@Size`) a obecna walidacja w `Task` i `TaskService` (`Either`), przy kroku z `POST`.
- Dedykowany mapper i MapStruct: kiedy warto.
