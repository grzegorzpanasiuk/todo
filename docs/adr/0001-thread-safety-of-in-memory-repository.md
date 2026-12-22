# ADR 0001: Bezpieczeństwo wątków w `InMemoryTaskRepository`

- **Status:** zaakceptowana
- **Data:** 2026-12-18
- **Decyduje:** Grzegorz Panasiuk
- **Realizacja:** commit `8cc2a5f` (`fix: make InMemoryTaskRepository thread-safe`), PR #16

## Kontekst

W trybie REST każde żądanie HTTP obsługuje osobny wątek Tomcata. Do tej pory repozytorium tylko czytano (`GET /tasks`), więc nie było problemu. `POST /tasks` wprowadza zapisy, które mogą przyjść jednocześnie z kilku wątków.

`InMemoryTaskRepository` trzyma zadania w `ArrayList` i nadaje id przez `nextId++`. Ani jedno, ani drugie nie jest bezpieczne wątkowo:

- dwa równoległe `add` mogą odczytać to samo `nextId`, więc dwa zadania dostaną to samo id;
- równoległe zapisy do `ArrayList` mogą zgubić element albo uszkodzić listę;
- `findAll` zwracał widok na żywą listę (`Collections.unmodifiableList`), więc czytanie w trakcie cudzego zapisu mogło skończyć się `ConcurrentModificationException`.

`add` to kilka kroków (odczyt `nextId`, utworzenie zadania, dodanie do listy, zwiększenie `nextId`), które muszą wykonać się razem.

## Czynniki decyzji

- poprawność: unikalne id i nieuszkodzona lista przy równoległych żądaniach;
- prostota: najprostsze poprawne rozwiązanie, które właściciel rozumie (antycel projektu: kod, którego właściciel dokładnie nie rozumie);
- mała zmiana w istniejącym kodzie i testach;
- zachowanie kolejności zadań zgodnej z kolejnością id;
- skala: aplikacja do nauki, kilkadziesiąt zadań, pojedynczy użytkownik.

## Rozważone opcje

1. `synchronized` na metodach repozytorium + `List.copyOf` w `findAll`
2. prywatny obiekt blokady (`synchronized (lock) { ... }`)
3. `CopyOnWriteArrayList` + `AtomicInteger`
4. `ConcurrentHashMap<Integer, Task>` + `AtomicInteger`
5. `Collections.synchronizedList`
6. `ReentrantReadWriteLock`

## Decyzja

Wybrana **opcja 1**: `synchronized` na czterech metodach (`findAll`, `add`, `deleteById`, `findById`), a `findAll` zwraca kopię listy (`List.copyOf`).

Jedna blokada obejmuje zarówno `nextId`, jak i listę, więc cały `add` wykonuje się jako jedna całość. Kopia w `findAll` powstaje pod blokadą, a wywołujący dostaje listę, której nikt już nie zmieni. Zmiana to cztery słowa kluczowe i jedna linia, a `ArrayList` zostaje.

## Opcje odrzucone

| Opcja | Zalety | Dlaczego nie |
|---|---|---|
| 2. prywatny obiekt blokady | to samo co opcja 1, a kod spoza klasy nie może przejąć blokady (`synchronized` na obiekcie repozytorium) | ważne w bibliotekach; tutaj nikt nie synchronizuje się na repozytorium, więc to dodatkowy kod bez zysku |
| 3. `CopyOnWriteArrayList` + `AtomicInteger` | poprawne: `getAndIncrement` daje unikalne id, lista jest bezpieczna dla odczytów i `removeIf` | dwa mechanizmy zamiast jednego; kolejność na liście może się rozjechać z kolejnością id (wątek z id 6 dopisze zadanie przed wątkiem z id 5); każdy zapis kopiuje całą listę. Kolekcji współbieżnych jeszcze dobrze nie znamy |
| 4. `ConcurrentHashMap` + `AtomicInteger` | `findById` i usuwanie bez przeglądania listy | mapa nie ma kolejności, więc `findAll` musiałby sortować po id (albo `ConcurrentSkipListMap`); największa zmiana; zysk wydajności bez znaczenia przy tej skali |
| 5. `Collections.synchronizedList` | gotowa opakowująca lista | chroni pojedyncze wywołania, ale nie przeglądanie (`stream`, kopiowanie) i nie `nextId`; i tak trzeba by pisać `synchronized (tasks)`, łatwo o lukę |
| 6. `ReentrantReadWriteLock` | wielu czytelników naraz, pisarz na wyłączność | opłaca się przy dużym ruchu odczytów; tutaj nadmiar i nowe pojęcie do nauki |

## Konsekwencje

Pozytywne:

- równoległe `POST` dają unikalne id i nie uszkadzają listy;
- `GET` w trakcie `POST` nie rzuca `ConcurrentModificationException`;
- kod repozytorium prawie się nie zmienił, obecne testy nadal go opisują.

Negatywne i świadomie zaakceptowane:

- **Wszystkie operacje, także odczyty, czekają na jedną blokadę.** Przy tej skali bez znaczenia.
- **Brak testu współbieżności.** Testowania wątków jeszcze nie znamy (pozycja „Bezpieczeństwo wątków w kolekcjach” w `docs/learning-backlog.md`). Eksperyment przed zmianą (8 wątków po 1000 `add`) czerwienił się w 10 z 10 uruchomień, a po zmianie był zielony 10 z 10, ale do repozytorium nie trafił.
- **Luka w `Task`.** `findById` zwraca obiekt z listy, a `TaskService.markAsDone` i `assignCategory` zmieniają go poza blokadą repozytorium. Dwa równoległe żądania mogłyby np. oba dostać `MARKED`. Dziś nic tego nie wywołuje z wielu wątków (zmiany tylko z konsoli). Do rozwiązania przed endpointami oznaczania i kategorii (`docs/rest-api-plan.md`, „Dalsze etapy”, punkt 4), np. niezmiennym `Task` i operacją zmiany pod blokadą repozytorium.

## Kiedy wrócić do decyzji

- przed endpointami zmieniającymi zadanie (luka w `Task`);
- przy etapie z bazą danych: współbieżnością zajmie się wtedy baza i transakcje, a `InMemoryTaskRepository` może zostać tylko w testach;
- gdyby wydajność zaczęła mieć znaczenie (wtedy opcje 3, 4 albo 6).
