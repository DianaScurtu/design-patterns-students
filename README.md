# Software Architecture · Design Patterns with CampusHub

> **The question this course trains:** *what is going to change here, and how many files will I touch
> when it does?* Design patterns are the vocabulary for answering it.

You build **CampusHub**, a university platform for workshops, conferences and hackathons: alone in three
assignments, then in a team of five that merges your versions into one product.

---

## Key dates

| | What | When | Where |
|---|---|---|---|
| 📦 | **A1, A2, A3 submitted** | **Sun 17 Jan 2027, 23:59** | GitHub pull requests |
| 🎤 | **A1–A3 individual defence** | **Mon 18 Jan 2027, 13:00–19:00** | Microsoft Teams, screen sharing |
| 👥 | **Team project: live presentation + individual questions** | **Exam day, after the written exam** | As in the exam schedule |

- Commits after 17 Jan 23:59 are not graded.
- Join your defence slot with the app running and your PR open.
- Team project: no upload deadline. You present it live; we look at **each person's commits and
  contribution** and question every member individually.

---

## The course on one page

```mermaid
flowchart LR
    T["📖 DESIGN_PATTERNS.md<br/>theory"] -.-> A1 & A2 & A3
    A1["A1 · Creational<br/>4 patterns"] --> A2["A2 · Structural<br/>4 patterns"] --> A3["A3 · Behavioral<br/>3 patterns"]
    A3 --> P["Team project<br/>5 people"]
```

| Step | Who | You build | Folder |
|---|---|---|---|
| **A1** Creational | alone | Event creation, resources, copying an edition | [`assignment-01-creational/`](assignment-01-creational/) |
| **A2** Structural | alone | Agendas, bookings with add-ons, email/SMS confirmations | [`assignment-02-structural/`](assignment-02-structural/) |
| **A3** Behavioral | alone | Pricing policy, change notifications, booking validation | [`assignment-03-behavioral/`](assignment-03-behavioral/) |
| **Project** Team hub | team of 5 | Your 5 implementations merged into one app + 1 new feature | [`project-04-team-hub/`](project-04-team-hub/PROJECT.md) |

---

## Where everything is

| You need… | Open |
|---|---|
| 📖 Theory for all patterns | [`DESIGN_PATTERNS.md`](DESIGN_PATTERNS.md) — read a family **before** its assignment |
| 📝 Tasks, examples, acceptance criteria | `assignment-NN-*/ASSIGNMENT.md` |
| ▶️ Run, IDE, troubleshooting | `assignment-NN-*/README.md` |
| 🏛️ Architecture, HTTP contracts | `assignment-NN-*/docs/ARCHITECTURE.md` |
| 💶 Prices, limits, error codes | `assignment-NN-*/docs/BUSINESS_RULES.md` |
| 📤 What to hand in, PR template, defence | `assignment-NN-*/docs/SUBMISSION.md` |
| 👥 Team project | [`project-04-team-hub/PROJECT.md`](project-04-team-hub/PROJECT.md) |

```text
├── README.md, DESIGN_PATTERNS.md
├── AGENTS.md, CLAUDE.md, .github/             ← AI tool rules (do not delete)
├── pom.xml, .run/, .vscode/                   ← open once, run any assignment
├── assignment-01-creational/                  ← standalone Spring Boot app
├── assignment-02-structural/                  ← A1 shipped complete
├── assignment-03-behavioral/                  ← A1 + A2 shipped complete
└── project-04-team-hub/
```

---

## The eleven graded patterns

| Family | Pattern | Task | In CampusHub |
|---|---|---|---|
| Creational | Factory Method | `A1-FM-01` | Type-specific program per event type |
| | Abstract Factory | `A1-AF-01` | Online or physical resources, never mixed |
| | Builder | `A1-BU-01` | Valid event config, one validity gate |
| | Prototype | `A1-PR-01` | Independent copy of an edition |
| Structural | Adapter | `A2-AD-01` | Email/SMS providers behind one port |
| | Decorator | `A2-DE-01` | Add-ons stacked on a booking price |
| | Facade | `A2-FA-01` | One call to create a reservation |
| | Composite | `A2-CO-01` | Agenda tree with recursive totals |
| Behavioral | Strategy | `A3-ST-01` | Exactly one discount policy |
| | Observer | `A3-OB-01` | Subscribers notified of event changes |
| | Chain of Responsibility | `A3-CR-01` | Five ordered booking checks |

Proxy, Template Method, Command and Singleton are theory only; you may use them in the team project.

---

## How every assignment works

Each one is a **working Spring Boot 3 app** (Java 21, H2, Lombok, HTML/JS UI) with the pattern parts
cut out. Nothing to install besides a JDK.

| ✅ Already done | ✍️ Your job |
|---|---|
| Controllers, DTOs, entities, repositories, seed data, UI | The pattern classes |
| Pattern interfaces + `TODO [A1-FM-01]` comments | Wiring them into the services |
| Earlier assignments (reference version) | Tests, architecture note, reflection |

| Signal | Meaning |
|---|---|
| **HTTP 501** + task ID in the UI | That task is not done yet |
| `./mvnw test` | Must stay **green** the whole time |
| `./mvnw test -Passignment` | Acceptance tests: **red** until you finish; green is necessary, not sufficient |

### Lombok: yes for boilerplate, not for patterns

| ✅ Use | ❌ Does not count / avoid |
|---|---|
| `@Getter`, `@RequiredArgsConstructor`, `@ToString`, `@Slf4j` | **`@Builder` is not the Builder pattern** (also `@SuperBuilder`, `@With`) — scored as absent |
| `@EqualsAndHashCode` on value types | `@Data` / `@EqualsAndHashCode` on JPA entities |

Write every pattern participant by hand. IntelliJ: accept *Enable annotation processing*.

---

## Getting started

**You need:** Java **21** (`java -version` → `21.x`), Git, IntelliJ IDEA or VS Code.

```bash
cd assignment-01-creational
```

```bash
./mvnw spring-boot:run
```

Open <http://localhost:8080>. Windows: `.\mvnw.cmd`.

### Run configurations

| You open… | IntelliJ IDEA | VS Code |
|---|---|---|
| **Repo root** | **A01 · CampusHub**, **A01 · default tests**, **A01 · acceptance tests** (same for A02, A03) | Run and Debug: *Run CampusHub A01…A03* · Run Task: *A01: run app / default tests / acceptance tests* |
| **One assignment** | **CampusHub (A01)**, **All Tests (default suite)**, **Acceptance Tests (-Passignment)** | *Debug CampusHub* · tasks *Run CampusHub*, *CampusHub: Maven tests*, *CampusHub: acceptance tests (-Passignment)* |

Set the project SDK to **Java 21**. One app at a time on port 8080, or add `--server.port=8081`.

---

## How you hand in

> **Public GitHub repository + clear git history.** Private repos or a history that does not show the
> work are not graded until fixed.

1. Create a **public** copy of this repo on your account. Keep the **first commit untouched**.
2. One branch per assignment: `a1-creational`, `a2-structural`, `a3-behavioral`.
3. One **pull request** per assignment, using the template in `docs/SUBMISSION.md`.
4. Defend it on Teams on 18 January.

### What a clear git history means here

| ✅ Do | ❌ Do not |
|---|---|
| Small commits: one role, one fix, one test | One giant "final version" commit |
| Messages that say what and why | `update`, `fix`, `wip`, `final2` |
| Keep every pushed commit | `push --force`, squash or rebase pushed history |
| Commit source, tests, docs | Commit `target/`, `.idea/`, ZIPs, credentials |
| Push regularly | Push everything in the last hour |

---

## AI assistants: what is allowed

| ✅ Allowed | ❌ Not allowed |
|---|---|
| Explaining a pattern, Spring or Java | Generating code for any `TODO [A…]` or `patterns/` class |
| Reading errors and failing tests | Writing your tests, notes, reflections, ADRs, PR text |
| JDK, Maven, Git, IDE help | Pasting a task into a chatbot and adapting the answer |
| Reviewing code **you** wrote | Letting an IDE agent "finish the TODOs" |

- **The defence decides.** Code you cannot explain and change live is graded as not yours.
