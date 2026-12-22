# Wiedza do pogłębienia

Lista zagadnień, które pojawiły się podczas pracy nad projektem, ale nie zostały jeszcze zgłębione. Claude Code proponuje nowe pozycje na bieżąco i przypomina o nich przy zamykaniu każdego etapu (PR).

Status: **do zgłębienia** → **w trakcie** → **zgłębione** (z datą).

Kategorie: [Spring Boot](#spring-boot) · [Testy](#testy) · [Java](#java) · [Projektowanie](#projektowanie) · [Git i narzędzia](#git-i-narzędzia) · [Faza 2 i dalej](#faza-2-i-dalej)

---

## Spring Boot

### Autokonfiguracja od środka
- **Skąd:** pierwsza rozmowa o Spring Boot; Tomcat uruchomiony „sam” w projekcie ćwiczeniowym
- **Po co:** zrozumieć, skąd biorą się beany, których nikt nie zdefiniował, i dlaczego autokonfiguracja wycofuje się, gdy zdefiniujesz własny bean (`@ConditionalOnMissingBean`)
- **Od czego zacząć:** uruchomić aplikację z `--debug` i przeczytać raport warunków (*Condition Evaluation Report*); dokumentacja Spring Boot, „Creating Your Own Auto-configuration”
- **Status:** do zgłębienia

### Klasy `@Configuration` i metody `@Bean` od środka
- **Skąd:** krok 4c: „klasa `@Configuration` nie może być `final`”, „Spring pilnuje, żeby metoda `@Bean` dała jeden obiekt”
- **Po co:** zrozumieć podklasę (proxy CGLIB), którą Spring tworzy dla konfiguracji, różnicę między trybem „full” a „lite” oraz `proxyBeanMethods = false`
- **Od czego zacząć:** dokumentacja Spring Framework, „Full @Configuration vs “lite” @Bean mode”
- **Status:** do zgłębienia

### Reguły nadpisywania beanów, `@Primary`, `@Qualifier`
- **Skąd:** ćwiczenie mentora `@Repository` + `@Bean` naraz (krok 4d): ciche zastąpienie definicji, dwa beany jednego typu, wybór po nazwie parametru
- **Po co:** zrozumieć, jak Spring wybiera bean, gdy kandydatów jest kilka, i jak robić to jawnie
- **Od czego zacząć:** dokumentacja Spring Framework, „Fine-tuning Annotation-based Autowiring with Qualifiers”
- **Status:** do zgłębienia

### Zasięgi beanów poza singletonem
- **Skąd:** rozmowa o beanach na początku nauki Spring Boot
- **Po co:** kiedy bean powinien powstawać przy każdym użyciu (`prototype`) albo raz na żądanie HTTP (`request`, przyda się w fazie 2)
- **Od czego zacząć:** dokumentacja Spring Framework, „Bean Scopes”
- **Status:** do zgłębienia

### Cykl życia aplikacji i kontekstu
- **Skąd:** krok 4: „Spring wywołuje `run` na każdym `CommandLineRunner`”, kontekst zamykany po zakończeniu `run`
- **Po co:** co dokładnie dzieje się w `SpringApplication.run`, kolejność kilku runnerów (`@Order`), różnica `CommandLineRunner` / `ApplicationRunner`, zdarzenia startu i zamykania, metody inicjalizujące i niszczące beany
- **Od czego zacząć:** dokumentacja Spring Boot, „SpringApplication” i „Using the ApplicationRunner or CommandLineRunner”
- **Status:** do zgłębienia

### Konfiguracja zewnętrzna i profile
- **Skąd:** `application.properties` w kroku 4e; ustawienia przekazywane przez `--nazwa=wartość` (logi debug w ćwiczeniu 4d)
- **Po co:** kolejność źródeł ustawień, pliki YAML, profile (`dev`, `prod`), własne ustawienia przez `@ConfigurationProperties`
- **Od czego zacząć:** dokumentacja Spring Boot, „Externalized Configuration” i „Profiles”
- **Status:** do zgłębienia

### Logowanie w Spring Boot
- **Skąd:** wyłączanie banera i logów startowych (4e); logi `debug` do śledzenia tworzenia beanów (4d)
- **Po co:** poziomy logów, ustawianie ich dla wybranych pakietów, własne logowanie w kodzie (SLF4J) zamiast `System.out`
- **Od czego zacząć:** dokumentacja Spring Boot, „Logging”
- **Status:** do zgłębienia

### Wykonywalny jar Spring Boot
- **Skąd:** krok 2: jar urósł z 10 KB do 8,8 MB; `JarLauncher` i `Start-Class` w manifeście
- **Po co:** jak `JarLauncher` ładuje biblioteki z `BOOT-INF/lib`, warstwowe jary (przydatne przy obrazach Dockera)
- **Od czego zacząć:** dokumentacja Spring Boot, „The Executable Jar Format”
- **Status:** do zgłębienia

### Spring Shell
- **Skąd:** pytanie „czy aplikacje konsolowe w Spring Boot to powszechna praktyka?”
- **Po co:** projekt Springa do interaktywnych aplikacji konsolowych; porównanie z ręczną pętlą w `CommandLineRunner`
- **Od czego zacząć:** spring.io/projects/spring-shell
- **Status:** do zgłębienia

---

## Testy

### Automatyczne testy mutacyjne (PIT)
- **Skąd:** ręczne próby mutacyjne w kroku 5 i przy wariancie 2
- **Po co:** PIT sam wprowadza setki mutacji i pokazuje, których testy nie wykryły. To automatyczna wersja tego, co robiliśmy ręcznie
- **Od czego zacząć:** pitest.org, plugin Maven `pitest-maven`
- **Status:** do zgłębienia

### Testy charakteryzujące i praca z istniejącym kodem
- **Skąd:** testy scenariuszy konsoli (`TaskConsoleTest`, `run_…`) przed refaktoryzacją w kroku 5; uwaga mentora w PR #10, że porównanie całego wyjścia jest kruche (zmiana jednej frazy psuje wiele testów)
- **Po co:** techniki bezpiecznej zmiany kodu, który nie ma testów: „szwy” (*seams*), testy utrwalające obecne zachowanie, rozbijanie zależności. Rola testu zmienia się po refaktoryzacji: siatka bezpieczeństwa ma łapać każdą zmianę, a test opisujący zachowanie ma pozwalać na zmiany celowe. *Golden master* i *approval testing*: oczekiwane wyjście w osobnym pliku, zmianę się przegląda i zatwierdza zamiast ręcznie poprawiać testy
- **Od czego zacząć:** Michael Feathers, „Working Effectively with Legacy Code”; biblioteka ApprovalTests.Java (approvaltests.com)
- **Status:** do zgłębienia

### Piramida testów
- **Skąd:** podział na testy jednostkowe (`TaskServiceTest`), scenariuszy (`TaskConsoleTest`) i dymny (`TodoApplicationTest`); pytanie „czy potrzebne są testy `CommandTest`?”
- **Po co:** ile testów którego rodzaju pisać, co każdy poziom wykrywa, jak unikać dublowania testów
- **Od czego zacząć:** Ham Vocke, „The Practical Test Pyramid” (martinfowler.com)
- **Status:** do zgłębienia

### Dublerzy testowi (stub, mock, fake) i Mockito
- **Skąd:** projekt ćwiczeniowy `spring-boot-demo`: `@Import` prawdziwego serwisu kontra `@MockitoBean` (wariant B nieskończony)
- **Po co:** świadomy wybór między prawdziwym obiektem a atrapą; testy kontrolera w fazie 2 (`@WebMvcTest` nie tworzy serwisów)
- **Od czego zacząć:** Martin Fowler, „Mocks Aren't Stubs”; dokończyć wariant B; dokumentacja Mockito
- **Status:** do zgłębienia

### Wycinki testowe Spring Boot i pamięć podręczna kontekstu
- **Skąd:** `@WebMvcTest` i `MockMvc` w projekcie ćwiczeniowym; `@SpringBootTest` + `@TestBean` w teście dymnym; „metoda dla `@TestBean` musi być statyczna, bo kontekst jest współdzielony”
- **Po co:** `@WebMvcTest`, `@DataJpaTest` i inne wycinki; kiedy Spring Test buduje kontekst od nowa, a kiedy używa zapamiętanego; `@TestBean` / `@MockitoBean` / `@TestConfiguration`
- **Od czego zacząć:** dokumentacja Spring Boot, „Testing”; dokumentacja Spring Framework, „Context Caching” i „Bean Overriding in Tests”
- **Status:** do zgłębienia

### JUnit: `assertAll`, testy parametryzowane i AssertJ
- **Skąd:** „JUnit przerywa test na pierwszej nieudanej asercji” (test `findAll`); podobne testy walidacji różniące się tylko danymi
- **Po co:** `assertAll` sprawdza wszystkie asercje naraz; `@ParameterizedTest` zastępuje kilka niemal identycznych testów jednym; AssertJ (jest już w `spring-boot-starter-test`) daje czytelniejsze asercje i komunikaty
- **Od czego zacząć:** JUnit User Guide, „Assertions” i „Parameterized Tests”; dokumentacja AssertJ
- **Status:** do zgłębienia

### Testy architektury (ArchUnit)
- **Skąd:** podział na pakiety `core`, `web`, `console`; kompilator pilnuje widoczności (`public` / package-private), ale nie kierunku zależności między pakietami
- **Po co:** reguły architektury zapisane jako testy, np. „żadna klasa z `core` nie zależy od `web` ani `console`”, „`web` i `console` nie zależą od siebie”. Złamanie zasady czerwieni `mvn test`, zamiast przejść niezauważone. Kandydat na mały PR zaraz po pakietach
- **Od czego zacząć:** archunit.org, „User Guide” (rozdziały o `noClasses()` i `layeredArchitecture()`); zależność testowa `com.tngtech.archunit:archunit-junit5`
- **Status:** do zgłębienia

---

## Java

### Typy `sealed` i rekordy jako wyniki operacji
- **Skąd:** alternatywa dla `enum MarkResult` i `Either` (cykl 5d); wcześniej odrzucony `sealed AddTaskResult`
- **Po co:** wyniki, które niosą różne dane zależnie od przypadku, z kontrolą kompletności `switch` przez kompilator
- **Od czego zacząć:** JEP 409 (Sealed Classes), JEP 440 (Record Patterns), JEP 441 (Pattern Matching for switch)
- **Status:** do zgłębienia

### API `Either` w Vavr i programowanie funkcyjne
- **Skąd:** `TaskService.add` zwraca `Either<List<DescriptionError>, Integer>`; konsola używa `isLeft` / `getLeft`, a nie `fold`
- **Po co:** `fold`, `map`, `mapLeft`, `peekLeft`; kiedy styl funkcyjny jest czytelniejszy od `if`; co jeszcze daje Vavr (`Try`, `Option`, kolekcje niemodyfikowalne)
- **Od czego zacząć:** dokumentacja Vavr (docs.vavr.io), `io.vavr.control.Either`
- **Status:** do zgłębienia

### `Optional` w praktyce
- **Skąd:** wybór między klauzulą strażniczą a `map` / `orElse` w `TaskService.markAsDone` (cykl 5d); wcześniejsze `ifPresentOrElse` w MARK
- **Po co:** kiedy używać `Optional` (typ zwracany), a kiedy nie (pola, parametry); idiomy `map`, `flatMap`, `orElseGet`, `orElseThrow`
- **Od czego zacząć:** Stuart Marks, „Optional – The Mother of All Bikesheds” (wykład); Javadoc `java.util.Optional`
- **Status:** do zgłębienia

### Strumienie (`Stream`)
- **Skąd:** propozycja jednej asercji `tasks.stream().map(Task::getDescription).toList()` w teście `findAll`; `findById` w repozytorium
- **Po co:** przetwarzanie kolekcji bez pętli (`map`, `filter`, `toList`, `collect`), referencje do metod (`Task::getDescription`)
- **Od czego zacząć:** Javadoc pakietu `java.util.stream`; „Modern Java in Action”, rozdziały 4–6
- **Status:** do zgłębienia

### Bloki tekstowe
- **Skąd:** testy scenariuszy: znikające spacje na końcu linii, `\s`, wcięcia, `formatted(...)` ze stałymi
- **Po co:** dokładne reguły usuwania wcięć i spacji, sekwencje `\s` i `\` (łączenie linii), łączenie z `formatted`
- **Od czego zacząć:** JEP 378 (Text Blocks); Oracle, „Programmer's Guide to Text Blocks”
- **Status:** do zgłębienia

### Bezpieczeństwo wątków w kolekcjach
- **Skąd:** plan fazy 2: serwer obsługuje żądania równolegle (`[nio-8080-exec-1]` w logach), a `TaskRepository` używa `ArrayList` i `nextId++`
- **Po co:** zrozumieć wyścigi (*race conditions*) i sposoby zabezpieczenia: `synchronized`, kolekcje współbieżne, `AtomicInteger`
- **Od czego zacząć:** Brian Goetz, „Java Concurrency in Practice”, rozdziały 2–3
- **Status:** do zgłębienia

---

## Projektowanie

### Obiekty wartości i „obsesja na punkcie typów prostych”
- **Skąd:** pomysł rekordu `TaskId` zamiast gołego `int` (odłożony przed etap z bazą danych, zapisany w planie)
- **Po co:** kiedy owijać prymitywy w typy z dziedziny, co to daje (bezpieczeństwo typów, miejsce na reguły) i ile kosztuje
- **Od czego zacząć:** Martin Fowler, „Refactoring”, zapach „Primitive Obsession”; Eric Evans, „Domain-Driven Design”, rozdział o Value Objects
- **Status:** do zgłębienia

### Architektura warstwowa, heksagonalna i odwracanie zależności
- **Skąd:** zasada „interfejs → serwis → repozytorium”; „repozytorium nie powinno wiedzieć, kto z niego korzysta” (Javadoc `deleteById`); serwis zwracający typy zamiast tekstów
- **Po co:** zasada odwracania zależności (litera D w SOLID); architektura heksagonalna (porty i adaptery) jako rozwinięcie warstw, w której konsola i kontroler są wymiennymi adapterami
- **Od czego zacząć:** Alistair Cockburn, „Hexagonal Architecture”; Tom Hombergs, „Get Your Hands Dirty on Clean Architecture”
- **Status:** do zgłębienia

### Katalog refaktoryzacji
- **Skąd:** „Move Function” (przenoszenie `addTask` do serwisu), „Change Signature”, „Extract Method” (`runConsole`), zmiana równoległa (*parallel change*), efekt domina przy usuwaniu `static`
- **Po co:** nazwane, sprawdzone sposoby zmiany kodu małymi krokami, każdy z gotową procedurą
- **Od czego zacząć:** Martin Fowler, „Refactoring” (2. wydanie); refactoring.com/catalog
- **Status:** do zgłębienia

### Ulepszenia `TaskConsole`
- **Skąd:** przegląd `TaskConsole` po uwadze mentora o tworzeniu `Scanner` w konstruktorze (PR #10, 2026-12-08). Od PR #12 (2026-12-14) jest jedna linia `main`, a konsola zostaje na stałe (docelowo jako tryb wybierany profilem), więc ulepszenia robimy w `TaskConsole`
- **Po co:** ćwiczenie z rozpoznawania „zapachów” kodu i refaktoryzacji małymi krokami. Kandydaci, każdy jako osobny commit `refactor:`:
  1. powtórzone czytanie numeru zadania w DELETE, MARK i CATEGORIZE (przeczytaj linię, zakończ przy końcu wejścia, wypisz „You didn't enter a number!”): wspólna metoda z trzema wynikami (koniec wejścia, nie liczba, liczba), podobny problem jak `MarkResult`. Punkt wyjścia: `parseTaskNumber` z wersji bez Springa na lokalnej gałęzi `main-console-cleanup` (`672911d`)
  2. parametr-flaga w `displayMessage(String, boolean addNewLine)`: `true` w wywołaniu nic nie mówi, a `print` / `println` już to wyrażają
  3. długa metoda `run` z logiką wszystkich komend w `switch`: wydzielić obsługę komend (np. `handleAdd`, `handleDelete`, `handleMark`), co wymaga pomysłu, jak metoda ma zasygnalizować koniec pętli; zależy od punktu 1
  4. `scanner.close()` zamyka `System.in`, którego konsola nie otworzyła (zasada „zamyka ten, kto otworzył”)
  5. drobiazgi: tekst „Task with number X does not exist!” w trzech miejscach (DELETE, MARK, CATEGORIZE); `displayMessage` zmienia swój parametr (`message += "\n"`)
- **Uwaga:** siatką bezpieczeństwa są testy scenariuszy w `TaskConsoleTest`
- **Od czego zacząć:** Martin Fowler, „Refactoring” (2. wydanie): „Remove Flag Argument”, „Extract Function”, zapachy „Long Function” i „Duplicated Code”
- **Status:** do zgłębienia

### Rekordy decyzji architektonicznych (ADR)
- **Skąd:** review PR #16 (Wojtek, Slack): przy wyborze `synchronized` opisać nie tylko efekt, ale też proces decyzyjny i rozważone alternatywy. Pierwszy ADR: `docs/adr/0001-thread-safety-of-in-memory-repository.md`
- **Po co:** kiedy decyzja zasługuje na ADR, jakie sekcje (kontekst, czynniki, rozważone opcje, decyzja, konsekwencje), statusy (proponowana, zaakceptowana, zastąpiona) i jak zastąpić starą decyzję nową
- **Od czego zacząć:** adr.github.io (szablony MADR i Michaela Nygarda); Michael Nygard, „Documenting Architecture Decisions” (2011)
- **Status:** w trakcie (2026-12-22: pierwszy ADR)

---

## Git i narzędzia

### Git: `reflog`, `rebase -i`, `bisect`, hooki
- **Skąd:** naprawa historii na gałęzi `task-service` (kopia, `stash`, `reset`, `cherry-pick`, `worktree`)
- **Po co:** odzyskiwanie „zgubionych” commitów, porządkowanie historii przed PR, szukanie commita, który wprowadził błąd, automatyczne uruchamianie testów przed pushem (hook `pre-push`)
- **Od czego zacząć:** „Pro Git” (git-scm.com/book), rozdziały 7 (Git Tools) i 8.3 (Git Hooks)
- **Status:** do zgłębienia

### Precyzyjne commitowanie: częściowe dodawanie zmian
- **Skąd:** dwa razy niezwiązane zmiany w jednym pliku trafiły do jednego commita (zmiana nazwy + puste linie, `Either` + kolejność testów)
- **Po co:** `git add -p` i zaznaczanie pojedynczych linii w oknie Commit w IntelliJ pozwalają rozdzielić zmiany bez cofania ich ręcznie
- **Od czego zacząć:** „Pro Git”, rozdział 7.2 (Interactive Staging); dokumentacja IntelliJ, „Commit part of a file”
- **Status:** do zgłębienia

### Strategie scalania i PR-y piętrowe
- **Skąd:** merge commit zamiast squash; gałęzie `spring-boot-setup` → `task-service` z bazą innego PR; zmiana bazy PR po scaleniu
- **Po co:** różnice między merge / squash / rebase, ich wpływ na historię; jak prowadzić kilka zależnych PR naraz
- **Od czego zacząć:** dokumentacja GitHub, „About merge methods on GitHub” i „Changing the base branch of a pull request”
- **Status:** do zgłębienia

### Maven: zależności, zakresy i rodzic
- **Skąd:** `spring-boot-starter-parent` zarządza wersjami; Vavr wymagał jawnej wersji; `vavr-match` jako zależność przechodnia; `scope test`
- **Po co:** jak działa zarządzanie zależnościami (BOM, `dependencyManagement`), konflikty wersji, `mvn dependency:tree`; Maven Wrapper (projekt go nie ma)
- **Od czego zacząć:** dokumentacja Maven, „Introduction to the Dependency Mechanism”
- **Status:** do zgłębienia

### Ostrzeżenie Mockito o dynamicznym ładowaniu agenta
- **Skąd:** „Mockito is currently self-attaching…” przy każdym `@SpringBootTest` (JDK 25); obiecany osobny commit `build:`
- **Po co:** w przyszłych JDK testy przestaną przez to działać; poprawka to ładowanie Mockito jako agenta w konfiguracji surefire
- **Od czego zacząć:** Javadoc Mockito, sekcja 0.3 (link w samym ostrzeżeniu); JEP 451
- **Status:** do zgłębienia

### Refaktoryzacje w IntelliJ
- **Skąd:** Shift+F6 zmieniający też plan w `docs/` („text occurrences”), Move Members działające tylko dla metod statycznych, Change Signature, Move Statement
- **Po co:** świadome korzystanie z narzędzi IDE: podgląd zmian, zakres, ograniczenia; Local History jako dodatkowa siatka bezpieczeństwa
- **Od czego zacząć:** dokumentacja IntelliJ IDEA, rozdział „Refactoring code”
- **Status:** do zgłębienia

---

## Faza 2 i dalej

### Spring MVC: droga żądania HTTP
- **Skąd:** projekt ćwiczeniowy: `DispatcherServlet` inicjalizowany przy pierwszym żądaniu, `@RestController` = `@Controller` + `@ResponseBody`
- **Po co:** jak żądanie trafia do metody kontrolera, wiązanie parametrów (`@PathVariable`, `@RequestParam`), model i widok
- **Od czego zacząć:** dokumentacja Spring Framework, „Spring Web MVC” → „DispatcherServlet”
- **Status:** w trakcie (2026-12-21: droga żądania `POST /tasks` w logach `DEBUG`, czym jest MockMvc, zamiana JSON-a na rekord przez `@RequestBody`; zostało: `@PathVariable`, `@RequestParam`, `@ExceptionHandler`)

### Konfiguracja Jacksona (JSON ↔ obiekty)
- **Skąd:** `POST /tasks`: nieznane pola są ignorowane, `"Description"` (wielka litera) daje `BLANK` zamiast błędu o nieznanym polu, a `{"description": 12345}` zapisuje opis `"12345"`
- **Po co:** świadomie ustawić, jak ściśle API czyta JSON (nieznane pola, wielkość liter, zamiana typów prostych) i jakie błędy dostaje wtedy klient; różnice Jackson 2 → 3 w Spring Boot 4
- **Od czego zacząć:** dokumentacja Spring Boot, „JSON” → „Jackson” (właściwości `spring.jackson.*`); dokumentacja Jacksona, `DeserializationFeature`
- **Status:** do zgłębienia

### Thymeleaf i wzorzec Post/Redirect/Get
- **Skąd:** plan fazy 2: strona z listą i formularzem, komunikat „New task added.” po przekierowaniu
- **Po co:** szablony po stronie serwera, przekazywanie danych do widoku, komunikaty po przekierowaniu (*flash attributes*), dlaczego po POST robi się przekierowanie
- **Od czego zacząć:** „Tutorial: Thymeleaf + Spring” (thymeleaf.org); hasło „Post/Redirect/Get”
- **Status:** do zgłębienia

### Walidacja formularzy w przeglądarce
- **Skąd:** decyzja odłożona do fazy 2: atrybut `pattern` kontra JavaScript, żeby przeglądarka uwzględniała przycinanie spacji
- **Po co:** atrybuty `required`, `minlength`, `maxlength`, `pattern`; kiedy przeglądarka sprawdza wartość (tylko po edycji przez użytkownika)
- **Od czego zacząć:** MDN, „Client-side form validation”
- **Status:** do zgłębienia

### Bean Validation
- **Skąd:** lista „20% wiedzy” na początku nauki Spring Boot (`@Valid`, `@NotBlank`)
- **Po co:** standardowy sposób walidacji danych wejściowych w Springu; porównanie z regułami w domenie (`Task`) i kodami `DescriptionError`
- **Od czego zacząć:** dokumentacja Spring Boot, „Validation”; specyfikacja Jakarta Bean Validation
- **Status:** do zgłębienia

### Spring Data JPA i transakcje
- **Skąd:** etap z bazą danych po fazie 2: wymiana `TaskRepository`, inny typ zwracany przez `deleteById`
- **Po co:** encje, repozytoria generowane z interfejsu, zapytania z nazw metod, `@Transactional`
- **Od czego zacząć:** dokumentacja Spring Data JPA; dokumentacja Spring Framework, „Transaction Management”
- **Status:** do zgłębienia
