# CampusHub · Assignment 01: Creational

Event creation, format-aware resources, and independent event editions.

**Patterns you implement:** Factory Method, Abstract Factory, Builder, Prototype. **Theory:** [Creational patterns](../DESIGN_PATTERNS.md#creational-patterns).
**Course overview, schedule and AI policy:** [course README](../README.md).

## Why this assignment exists

Every codebase you will join creates objects in more places than it should. When the rules for
*what* gets created are spread across controllers and services, adding a fourth event type means a
scavenger hunt through `if` statements, and one missed branch ships a bug. This assignment is about
deciding **where creation decisions live**: which object picks the program for a workshop, which one
guarantees an online event never gets an on-site check-in desk, which one refuses a capacity of zero
before it reaches the database, and how you copy an edition so that editing next year's tags does not
quietly change last year's.

That last one is the classic production bug of this family. Keep it in mind while you work on
Prototype: the test that catches it is three lines long, and most first attempts fail it.

## Start here

| Read | Use it for |
|---|---|
| [Assignment](ASSIGNMENT.md) | Tasks, examples, acceptance criteria, and reflection |
| [Architecture](docs/ARCHITECTURE.md) | Boundaries, integration diagrams, and HTTP contracts |
| [Design patterns](docs/DESIGN_PATTERNS.md) | Why the pattern fits, with trade-offs |
| [Business rules](docs/BUSINESS_RULES.md) | Inputs, pricing, and failure cases |
| [Submission](docs/SUBMISSION.md) | Checklist for your review branch or pull request |

A good order: read the theory section, then `ASSIGNMENT.md` end to end, then run the app and click
through the feature you are about to build until you see its **501** message. Only then open the code
and search for `TODO [A1-`.

The event catalogue and seeded detail pages already work.

## Run locally

**JDK:** Java **21** (LTS), e.g. **Amazon Corretto 21**, the same version in IntelliJ *Project
Structure → SDK* and VS Code `java.configuration.runtimes`. Verify `java -version` shows **21.x** and
point `JAVA_HOME` to that JDK if the shell or IDE picks a different one. The wrapper downloads Maven and
the dependencies on the first run; the running app uses bundled Bootstrap 5/Icons and embedded H2,
without a CDN, database server, Docker, or frontend build.

```shell
./mvnw spring-boot:run
./mvnw test
./mvnw test -Passignment
```

On Windows use `.\mvnw.cmd` in place of `./mvnw`. Open `http://localhost:8080` in your browser.

- `./mvnw test` covers infrastructure and previous work. It must stay green the whole time; if it turns
  red, you broke something that already worked.
- `-Passignment` also selects the current assignment's acceptance tests. They deliberately fail until
  their task is implemented, and passing them is necessary but not enough: the grade looks at the
  pattern roles, not only the output.
- Trace buttons in the **Design Patterns Explorer** run the backend rather than simulating success. An
  unfinished feature returns **501**, with its task ID in the response.

## IDE

You can open **this folder** on its own, or the repository root to get all assignments at once (see the
[course README](../README.md#run-configurations)).

- **IntelliJ IDEA:** open `pom.xml` as a Maven project, select **Amazon Corretto 21** (or Java 21) as
  the project SDK and Maven Wrapper, and use the shared `.run/` configurations: **CampusHub (A01)**,
  **All Tests (default suite)** and **Acceptance Tests (-Passignment)**.
- **VS Code:** open this folder, install the recommended Java Extension Pack, register **Amazon
  Corretto 21** under `java.configuration.runtimes`, and use the **Debug CampusHub** launch or the
  tasks **Run CampusHub**, **CampusHub: Maven tests** and **CampusHub: acceptance tests (-Passignment)**.

## Database and reset

H2 uses `jdbc:h2:mem:campushub;DB_CLOSE_DELAY=-1` with user `sa` and an **empty password**.
Restart the application to reset in-memory data to the seeded campus editions.
The H2 browser console is disabled by default. For local inspection only:

```shell
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Then open `http://localhost:8080/h2-console` and enter the JDBC URL above. The app binds to loopback
and has no login or external providers; it is a local learning environment.

## Project map

- `src/main/java/com/campushub/`: controllers, DTOs, services, domain, repositories, and pattern roles.
- `src/main/resources/`: H2 configuration plus the UI in `static/`.
- `src/test/java/com/campushub/`: public smoke tests and acceptance tests.

## Questions to be able to answer at the defence

- Which class decides *which creator* runs, and which class decides *which product* the creator makes?
- If someone adds `HYBRID` events next year, which files change in your design?
- Where is the last place an invalid `EventConfig` could be stopped, and is it stopped there?

## AI assistants

The [course AI policy](../README.md#ai-assistants-what-is-allowed) applies: explanations, error
messages and tooling help are fine; generating the code, tests or reflection for a `TODO [A1-…]`
task is not. `AGENTS.md`, `CLAUDE.md` and `.github/copilot-instructions.md` in this
folder tell AI tools the same thing. Leave them in place and declare any use in your PR.

## Troubleshooting

- **Port already in use:** set `server.port=8081` in `application.properties`, or run
  `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`.
- **Invalid target release 21:** select the Java 21 JDK, not just a runtime, and check `./mvnw -version`.
- **Wrapper cannot download:** check access to Maven Central. On Unix the download uses `wget` or `curl`;
  if a broken `wget` is on `PATH`, temporarily use a path containing working system tools and `curl`.
- **IntelliJ shows no run configurations:** you opened a parent folder. Open this folder's `pom.xml`, or
  the repository root `pom.xml`, as the project.
- **An assignment task is not implemented:** read the response code and match it to `ASSIGNMENT.md`.
