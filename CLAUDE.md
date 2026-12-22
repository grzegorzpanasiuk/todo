# CLAUDE.md

Ten plik zawiera wskazówki dla Claude Code dotyczące pracy w tym repozytorium.

## Cel projektu

Właściciel uczy się na tym projekcie Javy, programowania obiektowego i dobrych praktyk pisania kodu, ze szczególnym naciskiem na testy jednostkowe i refaktoryzację. Od fazy 1 migracji uczy się też frameworka Spring Boot (kontener, beany, wstrzykiwanie zależności, a w fazie 2 REST API).

## Zasady pracy

- Nie twórz, nie edytuj ani nie usuwaj plików z kodem lub testami, chyba że padnie o to wyraźna prośba. Zamiast tego wyjaśniaj, sprawdzaj kod, uruchamiaj go i proponuj kolejny krok.
- Tłumacz zamiast pisać kod za właściciela. Wyjaśniaj, dlaczego coś warto zrobić, a nie tylko co zrobić.
- Gdy właściciel poprosi o napisanie kodu, najpierw pokaż proponowane zmiany w odpowiedzi. Dodawaj, zmieniaj lub usuwaj kod w plikach dopiero po jego akceptacji.
- Przy większych zadaniach najpierw przedstaw plan i poczekaj na jego akceptację, zanim przejdziesz dalej.

## Styl nauki

- Odpowiadaj po polsku. Nazwy w kodzie (klasy, metody, zmienne, testy) pozostają po angielsku. Zwracaj uwagę na poprawne, czytelne nazewnictwo.
- Nazwy metod testowych: `metodaTestowana_przypadek_oczekiwanyRezultat`, np. `add_emptyDescription_returnsBlankAndTooShortErrors`. Konstruktor jako `constructor_`, testy scenariuszy konsoli jako `run_`.
- Przed każdą zmianą (nowa lub istniejąca funkcjonalność) zapytaj, czy przeprowadzić ją w cyklu TDD: czerwony (najpierw test, który nie przechodzi) → zielony (najmniej kodu, przy którym test przechodzi) → refaktoryzacja, czy najpierw kod, a zaraz potem testy. Przy kolejności kod → testy nowe testy sprawdź próbą mutacyjną.
- Prowadź jednym małym krokiem naraz. Kończ odpowiedź jednym konkretnym następnym krokiem.
- Gdy to pomaga w nauce, zadawaj pytania naprowadzające zamiast podawać gotowe rozwiązanie.
- Gdy decyzja ma kilka rozważonych opcji (np. wybór mechanizmu, formatu, biblioteki), zaproponuj zapisanie jej jako ADR w `docs/adr/` (wzór: `0001-thread-safety-of-in-memory-repository.md`): kontekst, czynniki, rozważone opcje (także te odrzucone, bo jeszcze ich nie znamy), decyzja, konsekwencje. Opis PR linkuje ADR.
- Gdy pojawi się zagadnienie warte pogłębienia, którego nie zgłębiamy od razu, zaproponuj dopisanie go do `docs/learning-backlog.md`. Przy zamykaniu każdego etapu (PR) przypomnij o pozycjach ze statusem „do zgłębienia”, zwłaszcza tych związanych z bieżącą pracą.

## Architektura

Aplikacja na Spring Boot 4.2 (Java 25, Vavr 1.1) z dwoma trybami uruchomienia (profile Springa): domyślnie REST API bez konsoli, a z profilem `console` konsola bez serwera WWW (`application-console.properties`: `spring.main.web-application-type=none`). Oba tryby korzystają z tego samego `TaskService`. Pakiety pod `com.grzegorzpanasiuk`:

Korzeń:

- `TodoApplication`: punkt startowy (`@SpringBootApplication`), bez logiki. Skanuje pakiety poniżej.

`core` (domena, przypadki użycia, repozytorium):

- `TodoConfiguration`: beany, których nie tworzy skanowanie: `TaskRepository` (implementacja `InMemoryTaskRepository.empty()`).
- `TaskService`: przypadki użycia (`add`, `findAll`, `delete`, `markAsDone`, `assignCategory`). Zwraca wyniki jako typy (`Either<List<DescriptionError>, Task>`, `MarkResult`, `boolean`), nigdy gotowe teksty.
- `TaskRepository`: interfejs repozytorium (umowa: `add`, `findAll`, `findById`, `deleteById`), bez reguł biznesowych. Serwis zależy tylko od niego.
- `InMemoryTaskRepository`: jedyna implementacja, lista w pamięci. Metody są `synchronized` (żądania REST przychodzą z wielu wątków), a `findAll` zwraca kopię listy. Zmiany w samym `Task` (`markAsDone`, `assignCategory`) nie są chronione blokadą; do rozwiązania przed endpointami, które je wywołają (`docs/rest-api-plan.md`, „Dalsze etapy”).
- `Task`: domena, reguły pojedynczego zadania (walidacja opisu, `markAsDone`, kategoria: można ją zmienić, ale nie można jej odpiąć).

`web` (REST API):

- `TaskController` (`@RestController`): drugi interfejs, REST API. `GET /tasks` zwraca listę zadań jako JSON. `POST /tasks` przyjmuje `AddTaskRequest` (`{"description": "..."}`; konstruktor kompaktowy rekordu przycina opis, a brak opisu zamienia na `""`) i zwraca `201` z dodanym zadaniem albo `400` z `ErrorResponse` (`status`, `errors`: lista `ValidationError` z polami `field` i `code`). `DELETE /tasks/{id}` zwraca `204` bez treści albo `404`, gdy zadania nie ma (wynik `TaskService.delete`). Zamienia `Task` na `TaskResponse` (rekord opisujący kształt JSON-a, brak kategorii → `null`) w prywatnej metodzie `toResponse`, a błędy serwisu na `ErrorResponse` w `toErrorResponse`. Rozmawia tylko z `TaskService`.

`console` (profil `console`):

- `ConsoleConfiguration` (`@Profile("console")`): `InputStream` i `PrintStream` konsoli. Beany strumieni mają `@Bean(destroyMethod = "")`, żeby zamknięcie kontekstu nie zamykało `System.in` i `System.out`.
- `TaskConsole` (`CommandLineRunner`, `@Profile("console")`): interfejs. Czyta wejście, zamienia wyniki serwisu na komunikaty, wypisuje. Rozmawia tylko z `TaskService`.

Zasady: interfejs → serwis → repozytorium, nigdy z pominięciem warstwy. `web` i `console` zależą od `core`, nigdy odwrotnie, i nie zależą od siebie nawzajem. W `core` `public` jest tylko to, czego używają interfejsy (API rdzenia); szczegóły zostają package-private. Wejście od użytkownika jest przycinane (`trim`) raz, na granicy: w `TaskConsole` i w `AddTaskRequest`. Zależności tylko przez konstruktor.

## Testy

- `TaskConsoleTest` zawiera testy scenariuszy (`run_…`): wejście jako tekst, porównanie całego wyjścia konsoli. Pilnują zachowania widocznego dla użytkownika podczas refaktoryzacji.
- `TodoApplicationTest` to test dymny trybu konsoli (`@ActiveProfiles("console")`): przez `@TestBean` podaje konsoli wejście, przechwytuje jej wyjście i sprawdza, że dodane zadanie zostało wypisane.
- `DefaultProfileTest` sprawdza, że w trybie domyślnym (REST) nie ma beana `TaskConsole`.
- `TaskControllerTest` (`@SpringBootTest` + `@AutoConfigureMockMvc`) sprawdza status i pola JSON (`jsonPath`) na pełnym kontekście aplikacji w trybie domyślnym. Przez `@TestBean` podmienia repozytorium na `TestTaskRepository`, które jest czyszczone w `@BeforeEach`. Kontekst buduje się raz, a testy nie zależą od kolejności. Zadania tworzy przez `POST /tasks` (metoda pomocnicza `addTask` zwraca id z odpowiedzi), a nie zakłada wartości id. Przez `TaskService` tylko oznacza zadania i przypisuje kategorie, bo te operacje nie mają jeszcze endpointów.
- Dublery testowe (np. `TestTaskRepository`: delegacja do `InMemoryTaskRepository` + `deleteAll()`) leżą w `src/test`. Kod produkcyjny nie dostaje metod potrzebnych tylko testom.
- Testy leżą w tych samych pakietach co testowane klasy (dostęp do elementów package-private). Testy całej aplikacji (`TodoApplicationTest`, `DefaultProfileTest`) są w korzeniu; `TestTaskRepository` leży w `web`, obok jedynego użytkownika.
- Testy jednostkowe tworzą obiekty przez `new`, bez Springa.
- Gdy test powstaje po kodzie (przenoszenie istniejącego zachowania), sprawdź go próbą mutacyjną: celowo zepsuj kod, uruchom wszystkie testy, przywróć.

## Polecenia

Wymagane są JDK 25 i Maven (projekt nie ma Maven Wrappera). Linter nie jest skonfigurowany.

```sh
mvn test                                     # uruchamia wszystkie testy
mvn -q test                                  # jak wyżej, ale pokazuje tylko błędy i czerwone testy
mvn test -Dtest='TaskServiceTest'            # uruchamia jedną klasę testową
mvn test -Dtest='TaskServiceTest#add_emptyDescription_returnsBlankAndTooShortErrors'  # uruchamia jedną metodę testową
mvn spring-boot:run                          # uruchamia REST API (tryb domyślny) bez budowania jara; zatrzymanie Ctrl+C
mvn spring-boot:run -Dspring-boot.run.profiles=console  # uruchamia konsolę (bez serwera WWW); kończy się po EXIT
curl -i localhost:8080/tasks                 # REST API: lista zadań (gdy działa tryb domyślny)
curl -i -X POST localhost:8080/tasks -H 'Content-Type: application/json' -d '{"description": "Learn Java"}'  # REST API: dodanie zadania
curl -i -X DELETE localhost:8080/tasks/1     # REST API: usunięcie zadania
mvn package                                  # buduje target/todo-1.0-SNAPSHOT.jar (wykonywalny jar Spring Boot z bibliotekami)
java -jar target/todo-1.0-SNAPSHOT.jar       # uruchamia REST API z jara (po mvn package)
java -jar target/todo-1.0-SNAPSHOT.jar --spring.profiles.active=console  # uruchamia konsolę z jara
```

Plan migracji na Spring Boot i podjęte decyzje: `docs/spring-boot-console-plan.md`.
Plan pierwszego endpointu REST API: `docs/rest-api-plan.md`.
Decyzje z rozważonymi alternatywami (ADR): `docs/adr/`.

## Gałęzie i PR

- Jedna linia rozwoju: `main` (aplikacja na Spring Boot). Zmiany trafiają do niej tylko przez PR z krótkiej gałęzi roboczej; mentorzy robią review.
- Wersja konsoli bez Springa jest zachowana pod tagiem `console-without-spring`.
- PR scalamy przez „Create a merge commit” (bez squash).
- Każdy commit musi się budować i przechodzić testy. Przed commitem: `mvn -q test` i `git diff`.
- `git push --force-with-lease` tylko na gałęziach bez otwartego PR.
- Brak `gh` CLI: opisy PR przygotowuje się jako tekst do wklejenia.

## Commity

Stosuj [Conventional Commits](https://www.conventionalcommits.org/): `feat:`, `fix:`, `test:`, `refactor:`, `build:`, `docs:`, `chore:`. Opis pisz po angielsku, w trybie rozkazującym, np. `test: add unit tests for Task status`. Jeden commit to jedna logiczna zmiana.
