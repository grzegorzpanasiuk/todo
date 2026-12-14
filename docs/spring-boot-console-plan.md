# Plan: aplikacja todo na Spring Boot

Data: 2026-11-26

## Cel

Właściciel uczy się Spring Boot na własnej aplikacji todo. Migracja odbywa się w dwóch fazach, tak aby każda wprowadzała jedną nową rzecz:

1. **Faza 1, konsola na Spring Boot.** Aplikacja dalej działa w konsoli, ale obiekty tworzy i łączy kontener Springa. Uczymy się kontenera, beanów i wstrzykiwania zależności (DI), bez HTTP.
2. **Faza 2, aplikacja www.** Konsolę zastępuje strona z formularzem. Uczymy się kontrolerów, szablonów i testów `MockMvc`.

Faza 2 sprawdza, czy podział na warstwy z fazy 1 jest dobry: wymieniamy tylko warstwę interfejsu (konsolę na kontroler), a `TaskService` i `TaskRepository` zostają bez zmian.

### Założenia

- Logika biznesowa się nie zmienia. Trafia tylko do odpowiednich warstw i klas.
- Zadania nadal są przechowywane w pamięci. Baza danych to osobny etap po fazie 2.
- **Antycel:** kod, także testowy, którego właściciel dokładnie nie rozumie. Przy każdym kroku wyjaśniamy nowe elementy Springa i uzasadniamy, dlaczego kod trafia do danej warstwy.
- Praca w cyklu TDD (czerwony → zielony → refaktoryzacja), małymi krokami. Kod pisze właściciel.
- W fazie 1 zachowanie konsoli zostaje takie samo. Bezpieczną zmianę potwierdzamy testami i porównaniem wyjścia aplikacji z wersją sprzed zmiany (ten sam scenariusz na wejściu).
- Jeden commit to jedna logiczna zmiana ([Conventional Commits](https://www.conventionalcommits.org/)). Commit po każdym pełnym cyklu TDD.

## Gałęzie Git

```
main                      ← aplikacja konsolowa bez Springa
 └── spring-boot-console  ← faza 1 (obecny fokus)
      └── spring-boot-web ← faza 2, tworzona z końcowego stanu spring-boot-console
```

- Każda z trzech gałęzi to „główna” gałąź swojej linii. Pracujemy na krótkich gałęziach roboczych od niej, z PR-em z powrotem do niej.
- Poprawki z `spring-boot-console` można później scalać do `spring-boot-web`. Ten kierunek działa dobrze.
- Kierunek z `main` do gałęzi Springa jest trudny, bo kod `Main` zostanie rozłożony na kilka klas. Po rozgałęzieniu linie rozwijają się niezależnie, a pojedyncze poprawki przenosimy ręcznie albo przez `git cherry-pick`.
- Gałąź `main-console-cleanup` (zmiana nazwy `addTaskOrReturnErrors`, `parseTaskNumber`) należy do linii `main` i nie wchodzi do fazy 1.

## Warstwy i ich odpowiedzialność

| Klasa | Warstwa | Na jakie pytanie odpowiada |
|---|---|---|
| `Task` | domena | „Jakie reguły ma pojedyncze zadanie?” (poprawny opis, oznaczanie jako zrobione) |
| `TaskRepository` | magazyn | „Co mam zapisane i jak to znaleźć?” (dodaj, znajdź, usuń, nadaj id) |
| `TaskService` | przypadki użycia | „Co ma się stać, gdy użytkownik chce coś zrobić?” (dodaj zadanie, oznacz jako zrobione…) |
| `TaskConsole` (faza 1) / `TaskController` (faza 2) | interfejs | „Co wpisał lub wysłał użytkownik i co mu pokazać?” |

Zasady:
- interfejs rozmawia tylko z serwisem, a serwis z repozytorium i domeną,
- repozytorium nie zawiera reguł biznesowych, więc w etapie z bazą danych wymienia się tylko je.

## Faza 1: gdzie trafia kod z `main`

| Dziś | Po fazie 1 | Dlaczego |
|---|---|---|
| `Task` w całości | `Task`, bez zmian | Reguły jednego zadania nie zależą od konsoli ani od Springa. |
| `TaskList` | `TaskRepository` (bean tworzony metodą `@Bean` przez `empty()`) | Tylko przechowuje i wyszukuje. „Repository” to konwencja Springa. |
| — | klasa konfiguracyjna (`@Configuration`, np. `TodoConfiguration`) | Tworzy beany, na których nie można lub nie chcemy stawiać adnotacji: `TaskRepository` (przez `empty()`) i `InputStream` (`System.in`). |
| `Main.addTask` | `TaskService` | Przypadek użycia „dodaj zadanie”: sprawdź opis, a jeśli jest poprawny, zapisz. |
| `Main.findDescriptionErrors` | `TaskService` | Część przypadku „dodaj zadanie”. Patrz „Kompromisy”. |
| logika z `case LIST` | `TaskService.findAllTasks` | Interfejs nie sięga do repozytorium bezpośrednio. |
| logika z `case DELETE` | `TaskService.deleteTask` | Przypadek użycia. Na razie cienki, ale cała komunikacja przechodzi przez serwis. |
| logika z `case MARK` | `TaskService.markTaskAsDone` | Ciąg decyzji: znajdź, sprawdź, oznacz. Typowy przypadek użycia. |
| pętla `main`, `switch`, `readTrimmedLine`, `displayMessage`, `addTaskAndReport`, `printAllTasks`, `formatTask`, `formatStatus`, stałe formatu | `TaskConsole` (`@Component`, `CommandLineRunner`) | Wczytywanie i wypisywanie to warstwa interfejsu. |
| `Main.main` | `TodoApplication.main` (`@SpringBootApplication`) | Aplikację uruchamia Spring, który tworzy obiekty i wstrzykuje zależności. |
| `Command` | `Command`, bez zmian | Nadal służy konsoli. Zniknie w fazie 2. |
| `MainTest` (`addTask`, `findDescriptionErrors`) | `TaskServiceTest` | Testy idą za metodami. |
| `MainTest` (`readTrimmedLine`) | `TaskConsoleTest` | Testy idą za metodami. |
| `TaskListTest` | `TaskRepositoryTest` | Zmiana nazwy razem z klasą. |

## Faza 1: kroki

Konsola działa przez cały czas. Każdy krok kończy się zielonymi testami, porównaniem wyjścia (gdy krok dotyka kodu konsoli) i commitem.

Kolejność zmieniona po odpowiedziach mentora (patrz „Ustalenia z mentorem”). Nie ma etapu pośredniego z ręcznym `new TaskService(...)`. Spring DI wchodzi jednym commitem dla wszystkich komponentów (krok 4), a dopiero potem wydzielamy `TaskService` (krok 5).

### Krok 1. Gałąź ✅

`spring-boot-console` utworzona od `main` (`0d0cec2`) i wypchnięta na GitHub.

### Krok 2. Spring Boot w projekcie

- `pom.xml`:
  - rodzic `spring-boot-starter-parent` (najnowsza stabilna wersja 4.x, sprawdzimy na start.spring.io),
  - zależności `spring-boot-starter` (rdzeń, bez web) i `spring-boot-starter-test`,
  - `spring-boot-maven-plugin` zamiast konfiguracji `maven-jar-plugin`.
- Wersją JUnit od teraz zarządza Spring Boot. Sprawdzamy, czy wszystkie testy nadal przechodzą.
- Nowa klasa `TodoApplication` z `@SpringBootApplication`.
- Do kroku 4 klasą startową jara nadal jest `Main`. W projekcie są dwie metody `main`, więc wskazujemy ją jawnie.
- Pierwszy test: kontekst Springa się podnosi.
- Wyjaśnienia: rodzic Mavena i zarządzanie wersjami, startery, co robi `@SpringBootApplication`, `mvn spring-boot:run`.
- Commit: `build: add Spring Boot`.

### Krok 3. `TaskList` → `TaskRepository`

- Sama zmiana nazwy klasy i testów (`TaskRepositoryTest`) narzędziem IDE, bez adnotacji Springa. Prywatny konstruktor i fabryka `empty()` zostają.
- Commit: `refactor: rename TaskList to TaskRepository`.

### Krok 4. Spring DI dla wszystkich komponentów (jeden commit)

- Klasa konfiguracyjna (`@Configuration`, np. `TodoConfiguration`) z metodami `@Bean`:
  - `TaskRepository`, tworzony przez `TaskRepository.empty()`. Decyzja: Java config zamiast `@Repository`, bo zostają fabryka i prywatny konstruktor, a `TaskRepository` nie zależy od Springa,
  - `InputStream` zwracający `System.in`. `System.in` to obiekt z JDK, więc nie da się na nim postawić `@Component` i bean można utworzyć tylko metodą `@Bean`.
- `Main` zamienia się w `TaskConsole` (`@Component`, `CommandLineRunner`). Do klasy trafia pętla i cały kod konsolowy z `Main`. Spring wstrzykuje przez konstruktor `TaskRepository` i `InputStream`. `Main` znika, a testy `readTrimmedLine` przechodzą do `TaskConsoleTest`.
- `TodoApplication` staje się klasą startową jara.
- `application.properties`: wyłączenie banera i logów startowych, żeby nie mieszały się z wyjściem aplikacji.
- Test integracyjny (`@SpringBootTest`): `CommandLineRunner` uruchamia się przy starcie kontekstu, więc test podaje własny `InputStream` ze scenariuszem zamiast klawiatury (sugestia mentora).
- **Decyzja w tym kroku:** czy tak samo wstrzyknąć `PrintStream` (wyjście)? Test integracyjny mógłby wtedy automatycznie sprawdzać wyjście, które dziś porównujemy ręcznie. To nie jest odrzucona klasa widoku, bo nie powstaje nowa klasa, a `TaskConsole` dostaje tylko kolejną zależność.
- **Ćwiczenie (od mentora):** dodać jednocześnie `@Repository` na klasie i metodę `@Bean`, uruchomić i przeczytać błąd. Sprawdzić dla dwóch różnych nazw metody `@Bean`, a potem cofnąć.
- Porównanie wyjścia: identyczne jak przed migracją.
- Wyjaśnienia: `@Configuration` i `@Bean`, dwa sposoby tworzenia beanów, cykl życia aplikacji bez serwera (koniec `run` = koniec programu), `CommandLineRunner`, `application.properties`.
- Commit: `refactor: wire console app with Spring dependency injection`.

### Krok 5. `TaskService`, cztery cykle TDD

Każdy cykl: test serwisu (zwykły JUnit, bez Springa, serwis tworzony przez `new` w teście), kod serwisu, potem `TaskConsole` dostaje `TaskService` od Springa i korzysta z nowej metody zamiast z repozytorium. Porównanie wyjścia potwierdza, że zachowanie się nie zmieniło.

| Cykl | Metoda | Skąd | Commit |
|---|---|---|---|
| 5a | dodawanie (zwraca listę błędów) + prywatne `findDescriptionErrors` | `addTask`, `findDescriptionErrors`, testy z `MainTest` | `refactor: move adding tasks to TaskService` |
| 5b | `findAllTasks` | `case LIST` | `refactor: list tasks via TaskService` |
| 5c | `deleteTask` (zwraca `boolean`) | `case DELETE` | `refactor: delete tasks via TaskService` |
| 5d | `markTaskAsDone` | `case MARK` | `refactor: mark tasks as done via TaskService` |

- Po cyklu 5d `TaskConsole` nie zależy już od `TaskRepository`, tylko od `TaskService`.
- Dokładna nazwa metody dodawania do ustalenia w cyklu 5a.
- **Decyzja w cyklu 5d:** jak zwrócić trzy wyniki (oznaczone / już było zrobione / nie istnieje). Mentor pyta o własny pomysł właściciela.
- Wyjaśnienia: `@Service`, dlaczego testy serwisu nie potrzebują Springa.

### Krok 6. Dokumentacja

- Aktualizacja poleceń w `CLAUDE.md` (`mvn spring-boot:run`, `java -jar`).
- Commit: `docs: update commands for Spring Boot`.

### Stan po fazie 1

```
com.grzegorzpanasiuk
├── TodoApplication     @SpringBootApplication
├── TodoConfiguration   @Configuration: beany TaskRepository i InputStream
├── Task                domena
├── TaskRepository      magazyn w pamięci (bez adnotacji Springa)
├── TaskService         @Service
├── TaskConsole         @Component, CommandLineRunner
└── Command             komendy konsoli
```

### Ustalenia z mentorem (2026-11-26, Slack)

Plan zaakceptowany. Odpowiedzi na pytania z PR #8:
1. **Kolejność:** bez etapu z ręcznym `new TaskService(...)`. Spring DI wchodzi jednym commitem dla wszystkich komponentów, stąd zamiana kroków 4 i 5.
2. **Bean repozytorium:** dwie poprawne drogi: `@Bean` w Java config (wtedy inicjalizacja pustą listą w metodzie) albo `@Repository` z publicznym konstruktorem. Obie naraz kończą się wyjątkiem („sprawdź sam”). Wybrane: `@Bean`.
3. **Trzy wyniki `markTaskAsDone`:** mentor czeka na pomysł właściciela (cykl 5d).
4. **`@SpringBootTest` i `CommandLineRunner`:** w testach czytać z innego źródła niż konsola: wstrzyknięty `InputStream` albo osobna implementacja testowa. Wybrane: wstrzyknięty `InputStream`.
5. **Komunikaty w serwisie:** kompromis akceptowalny na czas migracji.

## Faza 2: aplikacja www (zarys)

Gałąź `spring-boot-web` tworzona z końcowego stanu `spring-boot-console`.

**Ustalenia:**
- strona generowana na serwerze w szablonach Thymeleaf, bez frameworka JavaScript,
- układ „A”: lista zadań na górze, pod nią formularz, a pod formularzem komunikat o błędzie,
- przy każdym zadaniu przycisk **Done** (tylko dla niezrobionych) i **Delete**; pusta lista pokazuje „Task list is empty.”,
- teksty po angielsku, tak jak obecne komunikaty,
- walidacja w przeglądarce atrybutami HTML (`required`, `minlength`, `maxlength`) z komunikatami przeglądarki, a także na serwerze, który zawsze decyduje,
- reguła długości opisu jest sprawdzana w obu miejscach, ale liczby 3 i 45 mają jedno źródło: stałe w `Task`. Serwer podstawia je do szablonu przy generowaniu strony (`th:minlength="${minLength}"`), więc zmiana limitu w `Task` od razu działa w przeglądarce i na serwerze. Wpisanie liczb na stałe w HTML miałoby sens przy osobnym frontendzie, który nie ma dostępu do stałych Javy.

**Kroki:**
1. Startery web i Thymeleaf.
2. `TaskController` + `tasks.html`, każdy punkt to test `MockMvc` i sprawdzenie w przeglądarce.
   **Decyzja do podjęcia przy formularzu:** przeglądarka ma też uwzględniać przycinanie spacji. Do wyboru:
   - atrybut `pattern` (np. `\s*\S.{1,43}\S\s*`, zbudowany ze stałych `Task`) zamiast `minlength`/`maxlength`, bez JavaScriptu. Wada: ogólny komunikat przeglądarki, uzupełniony atrybutem `title`,
   - JavaScript przycinający pole. Wady: nowa technologia, a po zmianie wartości przez skrypt przeglądarka nie sprawdza `minlength`.

   Serwer w każdym wariancie przycina i sprawdza sam.
   - `GET /`: lista,
   - `POST /tasks`: dodawanie, Post/Redirect/Get, komunikat „New task added.”,
   - `POST /tasks`: błędny opis, komunikaty pod formularzem,
   - `POST /tasks/{id}/done`,
   - `POST /tasks/{id}/delete`.
3. Bezpieczeństwo wątków w `TaskRepository`, bo serwer obsługuje żądania równolegle.
4. Usunięcie `TaskConsole` i `Command` (`feat!:`).
5. Przeniesienie klas do pakietu `com.grzegorzpanasiuk.task` (układ zalecany w dokumentacji Spring Boot; widoczność pakietowa w `Task` zostaje).
6. Aktualizacja `CLAUDE.md`.

## Kompromisy i tematy na później

- **Komunikaty w serwisie — rozwiązane (2026-12-04).** Początkowo `findDescriptionErrors` zwracał gotowe angielskie teksty, więc serwis znał treść komunikatów (kompromis zaakceptowany przez mentora na czas migracji). Po wprowadzeniu `MarkResult` w cyklu 5d, dla spójności, serwis zwraca kody błędów: `enum DescriptionError { BLANK, TOO_SHORT, TOO_LONG }`, a `TaskService.add` zwraca `Either<List<DescriptionError>, Integer>`. Teksty dobiera interfejs (`TaskConsole.toMessage`, w fazie 2 kontroler). Zasada: serwis zwraca wyniki jako typy (`DescriptionError`, `MarkResult`), interfejs zamienia je na tekst.
- **Bez osobnej klasy widoku w fazie 1 (decyzja).** `TaskConsole` dalej pisze bezpośrednio do `System.out`. Pomysł mentora z klasą widoku (`ConsoleView`/`PrintViewer` z `PrintStream` przekazywanym z zewnątrz) pomijamy na gałęziach Springa, bo:
  - nic z niej nie przejdzie do fazy 2, w której widokiem jest szablon Thymeleaf z `Model` ze Spring MVC,
  - wspólny interfejs dla konsoli (pętla) i www (żądanie → odpowiedź) byłby wymuszony (YAGNI),
  - po kroku 5 decyzje są w `TaskService`, testowanym zwykłym JUnitem, a w `TaskConsole` zostaje tylko wczytywanie i wypisywanie, które sprawdza porównanie wyjścia (lub test integracyjny z krokiem 4).

  Pomysł zostaje do zrealizowania na linii `main`, gdzie konsola jest na stałe.
- **Spring Shell.** To projekt Springa do interaktywnych aplikacji konsolowych. Nie używamy go, bo `CommandLineRunner` pozostawia pętlę widoczną w naszym kodzie, a celem fazy 1 jest nauka kontenera, nie kolejnej biblioteki.
- **Baza danych** po fazie 2. Wymieniamy wtedy tylko `TaskRepository`, a serwis może wymagać drobnych poprawek, np. inny typ zwracany przez `deleteById` w Spring Data JPA.
- **Obiekt wartości `TaskId` (przed etapem z bazą danych).** Id zadania to dziś goły `int` w całym kodzie (`Task.getId()`, `TaskRepository.add/findById/deleteById`, numer wpisany w konsoli, testy). Rekord `TaskId` dałby bezpieczeństwo typów (id nie pomyli się z innym `int`), typ dokumentujący znaczenie (np. `Either<List<String>, TaskId>` jako wynik `TaskService.add`) i miejsce na reguły (np. id dodatnie). Robimy to jako osobny refaktor w **całym** modelu, a nie tylko w wyniku `add`, bo częściowe wprowadzenie dałoby dwa sposoby wyrażania tego samego. Najlepszy moment: przed bazą danych, bo tam typ id może się zmienić (np. `Long` w JPA albo `UUID`), a z `TaskId` zmiana dotknie tylko wnętrza rekordu. Decyzja z 2026-12-03: na razie `TaskService.add` zwraca `Either<List<String>, Integer>`.
