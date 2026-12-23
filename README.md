# Smart Campus Services — Scenario A: Library Services

**Course:** CSE336s — Software Design Patterns (Ain Shams University, Fall 2026)  
**Instructors:** Dr. Youssra Elqattan, Eng. Abdelrahman Hamdy, Eng. Engy Ahmed  
**Assigned Scenario:** Scenario A — Library Services (Java Console Application)

---

## Team Members

**Team ID:** ______

| # | Name | Student ID | Primary Responsibility |
|---|---|---|---|
| 1 | Habiba Ahmed Hashem | 2300086 | MVC Architecture (`LibraryView`, `LibraryModel`, `CampusLibraryController`, `LibraryCatalogRepository`) & Integration |
| 2 | Somaia Ahmed Mohamed | 2300283 | Strategy Pattern (`LoanPolicyEngine`, `LoanRuleStrategy`, `StudentLoanRule`, `FacultyLoanRule`) & policy tests |
| 3 | Doaa Mohamed | 2300390 | State Pattern (`LibraryResource`, `ResourceState`, `OnShelfState`, `CheckedOutState`, `OnHoldState`) & Combined UML Design |
| 4 | Esraa Refaee | 2300115 | Observer Pattern (`CatalogSubject`, `CatalogEventPublisher`, `CatalogObserver`, `ActivityHistoryLogger`, `PatronAlertService`) |
| 5 | Habiba Rajo Ali | 2300114 | Iterator Pattern (`ResourceIterator`, `AvailableResourceIterator`, `CategoryFilterIterator`, `AuthorFilterIterator`), Facade (`CirculationDesk`) & the `Main` demo |

---

## Project Overview

This Java console application models a university library circulation service using **six integrated object-oriented design patterns** with zero external libraries. It maintains an in-memory catalog of books, journals, and media items, registers student and faculty patrons, enforces interchangeable borrowing policies, manages item lifecycles and FIFO hold queues, exposes manual filtered catalog iterators, and notifies independent observers whenever circulation events occur.

### Design Pattern Summary (6 Patterns)

| # | Pattern | Requirement Category | Concrete Roles & Classes (sub-packages of `campuslibrary`) | Problem Solved |
|---|---|---|---|---|
| 1 | **MVC** | Compulsory | **Model:** `LibraryModel` (delegates to the `CirculationDesk` Facade), `LibraryCatalogRepository`, `LibraryResource`, `Patron`, `PatronRole`, `ResourceCategory`, `CheckoutRecord`, `HoldRequest`<br>**View:** `LibraryView`<br>**Controller:** `CampusLibraryController` | The Controller talks only to `LibraryModel` and `LibraryView` (as in Lab 06); all Model and Observer classes are print-free (`System.out` exists only in `LibraryView`). |
| 2 | **Strategy** | Compulsory | **Context:** `LoanPolicyEngine`<br>**Strategy:** `LoanRuleStrategy`<br>**ConcreteStrategies:** `StudentLoanRule`, `FacultyLoanRule` | Interchangeable borrowing policies (loan duration, max active loans). On each checkout the Facade picks the strategy from the patron's role and passes it to `setLoanRuleStrategy(...)`; the Context has no strategy getter and no conditionals on the concrete strategy. |
| 3 | **Observer** | Compulsory | **Subject:** `CatalogSubject`<br>**ConcreteSubject:** `CatalogEventPublisher`<br>**Observer:** `CatalogObserver`<br>**ConcreteObservers:** `ActivityHistoryLogger`, `PatronAlertService` | Decoupled multi-subscriber notifications for circulation events; guards against `null`/duplicate registrations, supports runtime `unsubscribe()` / `subscribe()`, and avoids concrete-type checks (`instanceof`) in the Subject. |
| 4 | **State** | Additional | **Context:** `LibraryResource`<br>**State:** `ResourceState`<br>**ConcreteStates:** `OnShelfState`, `CheckedOutState`, `OnHoldState` | Encapsulates lifecycle rules (`ON_SHELF` -> `CHECKED_OUT` -> `ON_HOLD` / `ON_SHELF`) and rejects invalid operations without status `if/else` ladders; ConcreteStates transition via package-private `setState(new NextState(resource))`. |
| 5 | **Iterator** | Additional | **Iterator:** `ResourceIterator`<br>**ConcreteIterators:** `AvailableResourceIterator`, `CategoryFilterIterator`, `AuthorFilterIterator`<br>**Aggregate:** `LibraryCatalogRepository` | Uniform filtered traversal over catalog resources implemented manually from scratch with explicit arrays and `int cursor` indices (does not wrap Java's `.iterator()`). |
| 6 | **Facade** | Additional | **Facade:** `CirculationDesk`<br>**Subsystems:** `LibraryCatalogRepository`, `LoanPolicyEngine`, `CatalogEventPublisher`, `LibraryResource` | Single unified service entry point for multi-step circulation workflows (checkout, return with automatic hold-shelf handoff, placing/cancelling holds, and filtered catalog queries) while keeping subsystems accessible. |

---

## Project Structure

Each design pattern has its own folder (package) under `src/campuslibrary/`: `mvc` (`model`, `view`, `controller`), `strategy`, `observer`, `state`, `iterator` and `facade`. `Main` stays in `campuslibrary`.

```text
.
├── README.md
├── .gitignore
├── src/
│   └── campuslibrary/
│       ├── facade/
│       │   └── CirculationDesk.java
│       ├── iterator/
│       │   ├── AuthorFilterIterator.java
│       │   ├── AvailableResourceIterator.java
│       │   ├── CategoryFilterIterator.java
│       │   └── ResourceIterator.java
│       ├── mvc/
│       │   ├── controller/
│       │   │   └── CampusLibraryController.java
│       │   ├── model/
│       │   │   ├── CheckoutRecord.java
│       │   │   ├── HoldRequest.java
│       │   │   ├── LibraryCatalogRepository.java
│       │   │   ├── LibraryModel.java
│       │   │   ├── Patron.java
│       │   │   ├── PatronRole.java
│       │   │   └── ResourceCategory.java
│       │   └── view/
│       │       └── LibraryView.java
│       ├── observer/
│       │   ├── ActivityHistoryLogger.java
│       │   ├── CatalogEventPublisher.java
│       │   ├── CatalogObserver.java
│       │   ├── CatalogSubject.java
│       │   └── PatronAlertService.java
│       ├── state/
│       │   ├── CheckedOutState.java
│       │   ├── LibraryResource.java
│       │   ├── OnHoldState.java
│       │   ├── OnShelfState.java
│       │   └── ResourceState.java
│       ├── strategy/
│       │   ├── FacultyLoanRule.java
│       │   ├── LoanPolicyEngine.java
│       │   ├── LoanRuleStrategy.java
│       │   └── StudentLoanRule.java
│       └── Main.java
└── uml/
    ├── campus_library_uml.png
    └── campus_library_uml.puml
```

---

## Environment & How to Compile and Run

- **Required JDK:** JDK 11 or newer (verified with **OpenJDK 21.0.12.1**).
- **External Dependencies:** None (standard JDK library only).

### Option A — Command Line (PowerShell / Terminal)

```powershell
# Compile all source files (including the sub-folders) into the out/ directory
New-Item -ItemType Directory -Force -Path out | Out-Null
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName

# Run the reproducible scenario walkthrough
java -cp out campuslibrary.Main
```

On macOS/Linux:

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out campuslibrary.Main
```

### Option B — Apache NetBeans

1. Open **Apache NetBeans** and select **File -> New Project -> Java with Ant -> Java Project with Existing Sources**.
2. Set the project location to this repository folder and add `src` under **Source Package Folders**.
3. Set `campuslibrary.Main` as the Main Class in **Project Properties -> Run**.
4. Press **F6 (Run Project)** to build and execute the console demonstration.

---

## Exact Demo Sequence (`Main`)

Running `campuslibrary.Main` executes a deterministic, 7-step scenario walkthrough exercising every functional requirement and all six design patterns:

1. **Step 1 — Register Patrons & Populate Catalog (`MVC`, `Facade`, `Observer`):**
   - Registers three patrons: `PT-101` Nadia Hassan (`STUDENT`), `PT-102` Prof. Tarek Mansour (`FACULTY`), and `PT-103` Karim Adel (`STUDENT`).
   - Adds five resources across `BOOK`, `JOURNAL`, and `MEDIA` (`BK-201`, `BK-202`, `JR-301`, `MD-401`, `BK-203`).
   - Renders the patron table and full catalog through `LibraryView`.
2. **Step 2 — Two Borrowing Policies (`Strategy`, `Facade`, `State`, `Observer`):**
   - Nadia (`STUDENT`) borrows `BK-201` and `JR-301` under `StudentLoanRule` (14 days, max 2 active loans).
   - Nadia's 3rd checkout (`BK-202`) is rejected by the student loan limit.
   - Prof. Tarek (`FACULTY`) borrows `BK-202` under `FacultyLoanRule` (30 days, max 5 active loans).
3. **Step 3 — Custom Manual Catalog Iterators (`Iterator`, `Facade`, `MVC`):**
   - Traverses available items via `AvailableResourceIterator` (`MD-401`, `BK-203`).
   - Traverses books via `CategoryFilterIterator(BOOK)` (`BK-201`, `BK-202`, `BK-203`).
   - Traverses items by author via `AuthorFilterIterator("Freeman")` (`BK-201`, `MD-401`).
4. **Step 4 — Invalid State Operations Rejected (`State`):**
   - Borrowing already checked-out `BK-201` -> rejected by `CheckedOutState`.
   - Returning `MD-401` while `ON_SHELF` -> rejected by `OnShelfState`.
   - Placing a hold on available `BK-203` -> rejected by `OnShelfState`.
5. **Step 5 — Hold Queue, Automatic Handoff, Pickup & Cancellation (`State`, `Facade`, `Observer`):**
   - Karim (`PT-103`) and Prof. Tarek (`PT-102`) queue holds on checked-out `BK-201`; a duplicate hold by Karim is rejected.
   - Nadia returns `BK-201` -> `CheckedOutState` automatically transitions `BK-201` to `OnHoldState` for Karim, and `CirculationDesk` publishes both `RETURN` and `HOLD_READY` events.
   - Wrong patron (`PT-101`) attempting pickup from `ON_HOLD` is rejected by `OnHoldState`.
   - Karim picks up `BK-201` -> transitions `ON_HOLD` -> `CHECKED_OUT`.
   - Prof. Tarek cancels his queued hold on `BK-201`.
   - Karim places a hold on `BK-202`, Prof. Tarek returns `BK-202` (moves to `ON_HOLD`), and Karim cancels his hold-shelf reservation -> `OnHoldState` transitions `BK-202` back to `ON_SHELF`.
6. **Step 6 — Observer Guards, Dynamic Unsubscribe & Re-Subscribe (`Observer`, run directly from `Main`):**
   - Tests duplicate-observer and `null`-observer rejection in `CatalogEventPublisher`.
   - Unsubscribes `PatronAlertService`, returns `JR-301` (`ActivityHistoryLogger` records the event while no alert is dispatched).
   - Re-subscribes `PatronAlertService` and checks out `MD-401` for Prof. Tarek -> both observers react again.
7. **Step 7 — Final State & Complete Audit Log (`MVC`, `Observer`):**
   - Prints final active loans (`LN-1004`, `LN-1005`), active holds (`0`), all 23 timestamped entries from `ActivityHistoryLogger`, and the total alert count (`17`) delivered by `PatronAlertService`.

---

## Combined UML Class Diagram

- High-resolution PNG: [`uml/campus_library_uml.png`](uml/campus_library_uml.png)
- Editable PlantUML source: [`uml/campus_library_uml.puml`](uml/campus_library_uml.puml)
