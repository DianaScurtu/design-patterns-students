# Design Patterns

Design patterns are **named solutions to recurring design problems** in object-oriented software. They
are not libraries you drop in, and they are not magic words that make code “enterprise.” They are a
**shared vocabulary** for shapes you already see in production code: how objects are created, how they are
wrapped and composed, and how they delegate work and notify each other.

The classic catalogue (*Design Patterns*, Gang of Four, 1994) groups roughly two dozen patterns into three
families. You do not need to memorise every name on day one. You need to recognise **which kind of problem
you have**, so you can read the right family and pick a pattern — or decide you need none.

**Prerequisites:** classes, interfaces, polymorphism, and SOLID (especially *open/closed* and *dependency
inversion*). Patterns are easier to misuse if you have not yet felt the pain of `new` scattered everywhere
or of a `switch` that grows every sprint.

**Where this fits:** this file is the course theory. The [course README](README.md) explains how the three
individual assignments and the team project are organised, and which of the patterns below are graded.

---

## What you gain from knowing patterns

| Benefit | What it means in practice |
| --- | --- |
| **Shared language** | “That’s a facade over three services” or “extract a strategy here” shortens design discussions. |
| **Controlled change** | New product types, algorithms, or notification channels often land in one place instead of every caller. |
| **Clear roles** | Creation, structure, and behaviour are separated instead of collapsing into one large class. |
| **Easier testing** | Interfaces and injected collaborators (strategy, command, handlers) are straightforward to replace in tests. |
| **Reading frameworks** | Spring proxies, bean factories, application events, and JDK wrappers (e.g. streams) map to names you already know. |

Patterns answer **design** questions. They do not replace requirements, domain modelling, or hard thinking
about failure modes and data consistency.

---

## What patterns are not

- **Not copy-paste recipes** — you still implement classes that fit *your* domain; the pattern names the
  roles (client, product, subject, observer, …).
- **Not a scorecard** — more patterns does not mean better design. A wrong abstraction costs more than
  duplication: duplication is obvious; a misfit structure must be understood before it can be removed.
- **Not always the modern default** — since Java 8, a `Strategy` is often a functional interface or lambda;
  a `Command` might be a `Runnable`. The *idea* remains; the class count shrinks.

Useful review heuristics:

- **Rule of three** — do not abstract on the first duplication; on the third you can see what actually varies.
- **Prefer composition over inheritance** — especially when you want to add behaviour at runtime (wrap, do
  not subclass everything).

Ask **“what is changing, and how often?”** before asking “which pattern is this?” A rule that changes every
release may deserve a strategy; a rule stable for years may stay a clear method even if it has branches.

## Where CampusHub uses them

Follow a single workflow in the assignment's Design Patterns Explorer. The event editor combines
Factory Method, Abstract Factory, and Builder, then uses Prototype to make an independent edition.
The agenda uses Composite. A booking Facade runs validation (a Chain in Assignment 3), chooses a
base-price Strategy, wraps the result with add-on Decorators, and sends a confirmation through an
Adapter. Event updates use an Observer subject to notify subscribed participants through those same adapters.

Not every pattern below is an assignment. The graded subset is listed in the [course README](README.md#the-eleven-graded-patterns).
Proxy, Template Method, Command and Singleton are theory you are expected to recognise; you may use
them in the [team project](project-04-team-hub/PROJECT.md).

---

## How this document is organised

One file: **introduction** (above), then **three families** below. Each family has an overview and a
section per pattern (mechanism, pitfalls, Spring/JDK pointers). Try each idea in your own small Java
examples as you read.

| Family | Core question | Jump to |
| --- | --- | --- |
| **Creational** | Who creates objects, and how do you keep `new` out of callers? | [Creational patterns](#creational-patterns) |
| **Structural** | How do you compose objects (wrap, adapt, simplify access)? | [Structural patterns](#structural-patterns) |
| **Behavioral** | How do objects communicate and how do you swap behaviour? | [Behavioral patterns](#behavioral-patterns) |

**Reading order:** any family overview → its `###` pattern sections → the other families when your problem
is really about creation vs composition vs collaboration.

---

# Pattern families (detail)

## Creational patterns

---

Creational patterns answer how objects get constructed, so that `new` and concrete class names stop
being scattered across every call site.

**Creational** patterns are the family concerned with *how objects get made*. That sounds like a small
concern until you notice what it controls: the moment a class writes `new PostgresUserRepository()`, it
has permanently decided which database it uses, and no test, profile or customer can change its mind.

## What they all have in common

Every pattern in this group does the same one thing, in a different way — **it takes the `new` out of
the caller.**

That single move is what buys everything else:

| Because the caller no longer says `new` | You get |
|---|---|
| It names an interface instead of a class | The implementation can be swapped — for a test double, another vendor, a second tenant |
| Construction happens in one place | Adding a variant is one edit, not a search across the codebase |
| Something else owns the object's creation | That owner can cache it, pool it, or share one instance |

Read the five below as five answers to the same question — *who decides which object exists, and when*:

- **Singleton** — how many exist (exactly one)
- **Factory** — which class exists, chosen at runtime
- **Builder** — how a complicated one is assembled
- **Prototype** — where a new one starts from (a copy)
- **Abstract Factory** — which whole family exists, kept consistent

```mermaid
flowchart TB
    P["Creational patterns"] --> C1["Singleton"]
    P --> C2["Factory / Factory Method"]
    P --> C3["Builder"]
    P --> C4["Prototype"]
    P --> C5["Abstract Factory"]
    style P fill:#e6f3ff,stroke:#4a90d9
```

| Pattern | One-line intent |
|---|---|
| Singleton | One shared instance, controlled access |
| Factory | Decouple *what* is needed from *how* it is built |
| Builder | Step-by-step construction with optional fields |
| Prototype | Clone a template instead of rebuilding from scratch |
| Abstract Factory | Create a compatible *family* of related products |

## Where the category shows up

In Spring, creational concerns show up as `@Bean` methods, `@Configuration`, and scoped beans.
The container constructs and injects its managed collaborators; domain values and objects usually
remain ordinary Java objects you build yourself.

The other two categories answer different questions: **[structural](#structural-patterns)** is about how objects are *composed* once they exist, and **[behavioral](#behavioral-patterns)** about how they *talk to each other*.

---

---

### Patterns in this family

## Singleton

Singleton restricts a class to one instance and gives everyone a global way to reach it — powerful,
and the easiest pattern in the catalogue to misuse.

**Singleton** is a **creational** pattern — the family concerned with *how objects get made*. Where the
others decide *which* object you get, this one decides *how many*: exactly one for a class loader's lifetime, reachable through a global accessor.

A real example: a connection pool. Opening a database connection costs tens of milliseconds and the
database allows a few hundred at once, so every part of the app has to share one pool. Two pools means
double the connections and a limit hit under load that nobody can reproduce locally.

That is the honest case for it. The dishonest one is far more common — a Singleton used because passing
the object around felt like effort. Use it sparingly: **global mutable state is where tests and
concurrency go to die**, and the two symptoms arrive together. Tests stop being independent because one
leaves state behind for the next, and the failure only appears when they run in a different order on the
build server.

Recipe: **private constructor** + **static accessor**.

```mermaid
flowchart TD
    A[Do you need laziness?] -->|no| B["EAGER<br/>private static final INSTANCE = new ..."]
    A -->|yes| C{Serialization or<br/>reflection concerns?}
    C -->|yes| D["ENUM SINGLETON<br/>Effective Java, item 3"]
    C -->|no| E["HOLDER IDIOM<br/>lazy + thread-safe, no locking"]
    F["Double-checked locking"] -.->|"needs volatile,<br/>easy to get wrong"| E
    style D fill:#e8f5e9,stroke:#4caf50
    style E fill:#e8f5e9,stroke:#4caf50
    style F fill:#fff4e6,stroke:#e8a33d
```

The double-checked variant, with the part that matters highlighted:

```java
public class DoubleCheckedSingleton {

    // volatile is MANDATORY: without it another thread can observe a
    // partially constructed object, because `new` is not a single step.
    private static volatile DoubleCheckedSingleton instance;

    public static DoubleCheckedSingleton getInstance() {
        if (instance == null) {                       // 1. fast path, no lock
            synchronized (DoubleCheckedSingleton.class) {
                if (instance == null) {               // 2. correctness check, under lock
                    instance = new DoubleCheckedSingleton();
                }
            }
        }
        return instance;
    }
}
```

Prefer eager initialization when construction is cheap and the holder idiom when it should be lazy.

**In Spring you rarely write this by hand:** every `@Bean` is a singleton *within the application
context* by default. That is a different guarantee from the GoF singleton (one per classloader) —
each context has its own instance, and tests can spin up a fresh context.

A hand-rolled Singleton holding **mutable counters or caches without synchronization** is the same
trap in another shape — race conditions under concurrency and untestable order-dependent behaviour.
Prefer Spring's scoped beans or an enum singleton with immutable configuration only.

## Factory

Factory hands the caller an object by the role it plays rather than by its class, so the calling code
never names a concrete type and never writes new.

**Factory** is a **creational** pattern — one of the family concerned with *how objects get made*. The
caller asks for a `Notification`; something else decides whether that is an email, an SMS or a push, and
constructs it. The calling code never learns which classes exist, which is what lets you add a fourth
one without touching it.

A real example: a notification service. You have a `sendNotification(channel, message)` with a `switch`
inside it — email, SMS, push. Three months later there is WhatsApp, then Slack, then an internal
webhook. Every addition edits the same method, and
that method is now the most-merged, most-conflicted file in the repo — and every caller of it had to be
recompiled because it names the concrete classes.

**Factory** separates *what the caller wants* from *how it gets built*. The caller asks for a
`Notification` by channel; it never writes `new EmailNotification()`, so it never learns that the class
exists. Adding a channel stops being a change to the calling code and becomes a change to one lookup.

## How to remember it

The one-line test: **the caller names a role, not a class.**

| Sign you are looking at a Factory | |
|---|---|
| Return type is an **interface** | `Notification`, not `EmailNotification` |
| The `new` keyword lives in **one place** | Callers never allocate the product |
| Adding a variant does not touch callers | Only the factory learns the new name |

If you come from C++, this is the same instinct as returning a `std::unique_ptr<Base>` from a creation
function rather than letting every call site pick a derived type.

## Two ways to write it

Start with the one you would write first. There is nothing wrong with it:

```java
class NotificationFactory {
    static Notification create(String channel) {
        return switch (channel) {
            case "EMAIL" -> new EmailNotification();
            case "SMS"   -> new SmsNotification();
            case "PUSH"  -> new PushNotification();
            default -> throw new IllegalArgumentException("Unknown channel: " + channel);
        };
    }
}
```

This is a **Simple Factory**. The caller receives a `Notification` and never writes
`new EmailNotification()`. If your channels rarely change, the switch may be the clearest option.
It is **not** GoF Factory Method: in CampusHub the abstract `EventCreator` owns a shared event-building
workflow, and a concrete creator overrides **one factory method** to choose its program product.
Selecting which creator to call (with a registry or even a switch) is a separate decision.

The same thing as a lookup table:

```java
class NotificationFactory {
    private static final Map<String, Supplier<Notification>> REGISTRY = Map.of(
            "EMAIL", EmailNotification::new,
            "SMS",   SmsNotification::new,
            "PUSH",  PushNotification::new);

    static Notification create(String channel) {
        return Optional.ofNullable(REGISTRY.get(channel))
                       .orElseThrow(() -> new IllegalArgumentException("Unknown channel: " + channel))
                       .get();
    }
}
```

Identical behaviour. What differs is what happens **next year**:

| | `switch` | registry `Map` |
|---|---|---|
| Adding a channel | Edit the method | Add an entry |
| Who can add one | Whoever owns this file | Any module, at startup |
| Channels from config or a database | Not possible — cases are compile-time | Natural — the map is just data |
| Reading it cold | Easier, it is linear | One indirection to follow |
| Cost of getting it wrong | A merge conflict | A missing entry, found at runtime |

The registry stops the factory itself from changing, which is
OCP (open/closed principle) applied. But notice the last row:
the switch fails at **compile time** when a case is malformed, while the map fails at **runtime** when an
entry is missing. You are trading one kind of safety for another, not simply upgrading.

**Pick the switch** until adding a channel starts requiring a pull request to a file three teams share,
or until the list has to come from somewhere other than source code. That is the moment the map earns
its indirection — and not before.

## The third version: let Spring build the registry

Both versions above have the same weak spot — **somebody has to remember to add the entry**. Write the
class, forget the map line, and the channel silently does not exist until a customer reports it.

Spring removes that step, and it is worth knowing *how*, because it is the same idea one level up.

At startup, Spring scans your packages for classes marked with a
stereotype annotation — `@Component`, `@Service`,
`@Repository` — and creates one instance of each. Those instances are called **beans**, and the thing
holding them is the IoC container. You never call
`new` on them and you never look them up; the container builds them in dependency order and hands each
one whatever its constructor asks for. That handover is
dependency injection, and the sequence a bean goes
through from construction to disposal is its
lifecycle.

The container is itself a factory — `BeanFactory` is named after this pattern, and
several others hide in Spring too.

Here is the part that replaces your registry. Ask for a **collection of an interface** and the container
injects every bean implementing it:

```java
@Component
class NotificationFactory {

    private final Map<String, Notification> byChannel;

    NotificationFactory(List<Notification> all) {          // ← every implementation, injected
        this.byChannel = all.stream()
                .collect(toMap(Notification::channel, identity()));
    }

    Notification create(String channel) {
        Notification found = byChannel.get(channel);
        if (found == null) throw new IllegalArgumentException("Unknown channel: " + channel);
        return found;
    }
}
```

Each implementation now declares its own key, so the class and its registration are the same edit:

```java
@Component
class SmsNotification implements Notification {
    public String channel() { return "SMS"; }
    public void send(String to, String text) { /* … */ }
}
```

Add `WhatsAppNotification`, annotate it `@Component`, and the scan finds it on the next start — it is in
the map before anyone writes a line of registration. No central file to edit, no merge conflict, nothing
to forget.

**Spring also injects `Map<String, Notification>` directly**, where the keys are **bean names** —
`smsNotification`, `emailNotification`. Convenient, and a trap: your lookup key is now a Java class name.
Rename the class and the channel string changes with it, breaking data already in the database. Key the
map on a value the domain owns, as above.

| Version | Registration lives | Fails when |
|---|---|---|
| `switch` | In the method | You forget a `case` — caught at review |
| Registry `Map` | In one central map | You forget an entry — caught at runtime |
| Injected `List<T>` | On the class itself | Two implementations claim the same key — caught at **startup** |

That last row is the real win. `toMap` throws on a duplicate key while the context is building, so the
application refuses to start rather than serving whichever bean happened to win.

## Where you meet it

**In the JDK:** `Calendar.getInstance()`, `DriverManager.getConnection()`, `List.of()`,
`Executors.newFixedThreadPool()`.

**In Spring:** the whole container is a factory — `BeanFactory` is named after the pattern. When you
inject a `PaymentGateway` and Spring hands you the Stripe implementation because of a profile, that is
this pattern with configuration as the registry key.

**Where it earns its keep:** anywhere the concrete type is chosen at runtime from data — a channel
column in the database, a feature flag, a tenant's configuration, the `Content-Type` of a request.

**Check your understanding:** The registry is a `static final Map`. Your new channel needs a Twilio API key from configuration.
What breaks, and what do you do about it?

## Builder

Builder assembles an object step by step, naming each value as you set it, for classes whose constructor
would otherwise take more parameters than anyone can read.

**Builder** is a **creational** pattern — one of the family concerned with *how objects get made*.
Instead of a single constructor that swallows every parameter at once, you call one small method per
value and finish with `build()`. Two things fall out of that: every value is named at the call site, so
their order stops mattering, and the object does not exist until `build()` returns, so nobody can ever
hold a half-configured one.

A real example: a pizzeria taking orders over the phone. Two come in.

The first is a regular: *"Margherita, medium, nothing else."* The second is a Friday-night order:
*"Large, extra cheese, mushrooms, pepperoni, olives, no basil, thin crust, and cut it into eight."*

You model a pizza as a class and give it a constructor. Here are those two orders:

```java
// "Margherita, medium, nothing else."
Pizza margherita = new Pizza("M", "classic", false, false, false, false, true, 0, null);

// "Large, extra cheese, mushrooms, pepperoni, olives, no basil, thin, cut in 8."
Pizza friday = new Pizza("L", "thin", true, true, true, true, false, 8, "cut in 8");
```

Look at the Margherita. The customer asked for one topping, and the call still has nine arguments —
five of them `false` purely to say "no". And look at the other one: is that fourth `true` the mushrooms or
the pepperoni? You cannot tell without opening the class, and neither can the compiler. Swap any two of
those booleans and it compiles, runs, and quietly sends out the wrong pizza.

This is the **telescoping constructor** problem, named for what teams do next: they add
`Pizza(String size)`, then `Pizza(String size, String crust)`, then a third overload, each one
delegating to the longest — a telescope of constructors that grows every time the menu does.

**Builder** solves both halves of it. Every value is named at the call site, so order stops mattering,
and anything the customer did not ask for simply is not written:

```java
Pizza margherita = Pizza.builder("M").basil().build();

Pizza friday = Pizza.builder("L")
        .crust("thin")
        .extraCheese().mushrooms().pepperoni().olives()
        .slices(8)
        .note("cut in 8")
        .build();
```

The object is never half-built, because it does not exist until `build()` returns.

## How to remember it

**Mandatory in the constructor, optional through methods, validation in `build()`.** That sentence is
the whole pattern, and each third of it is doing real work:

| Where | What goes there | Why |
|---|---|---|
| Builder's **constructor** | Values with no sensible default | The compiler forces you to supply them |
| **Chained methods** | Optional values | Each one is named, so order stops mattering |
| **`build()`** | Validation and the actual `new` | The only place that sees the complete object |

That last row is the one people skip. Validating in each setter cannot catch rules that span fields —
"a POST needs a body" is unknowable until both are set.

```java
HttpRequest post = HttpRequest.builder("api.example.com/users")
        .method("POST")
        .header("Content-Type", "application/json")
        .body("{\"name\":\"Ann\"}")
        .timeoutMs(10_000)
        .build();
```

Mandatory arguments go in the builder's constructor; optional ones get defaults; **validation lives in
`build()`**, which is the only place that sees the complete object.

## Where you meet it

**In the JDK:** `StringBuilder`, `Stream.Builder`, `HttpRequest.newBuilder()`, `Calendar.Builder`.

**With Lombok:** `@Builder` generates the builder type, fluent setters, and `build()` for you. That is
the *mechanics* of a builder, not the pattern's intent: it has no required steps, no defaults, no
validation before `build()` and no defensive copies. Fine for a test fixture; in this course it does
**not** count as implementing Builder.

**Everywhere else:** test fixtures (`aUser().withEmail(...).build()` reads better than a constructor with
nine nulls), configuration objects, and any DTO assembled from a request whose fields arrive one at a
time.

**When you do not need it:** a `record` with three or four required fields is already readable and
already immutable. Reach for a builder when the optional parameters outnumber the required ones, not
because the class is important.

Both of those come down to one question — which is worth asking of any builder you meet.

**Check your understanding:** Your `Order` has four required fields and no optional ones. Is a builder the right call?

## Prototype

Prototype creates a new object by copying one you already configured, instead of running an expensive
setup again for every variant.

**Prototype** is a **creational** pattern — the family concerned with *how objects get made*. The others
build from parts; this one builds from an example. You configure one instance properly, call it the
prototype, and every later object starts as a copy of it with one or two things changed.

A real example: a reporting service. A "monthly sales" report is a title, a column list, a currency, a
locale, a date format and a page footer — twenty fields somebody got right once. Marketing now wants the
same report for Q1, and again per region, and again with a margin column. Rebuilding all twenty fields
each time is how the region report ends up with the wrong currency.

```java
record ReportTemplate(String title, List<String> columns, Map<String, String> defaults) {
    ReportTemplate copyWithTitle(String newTitle) {
        return new ReportTemplate(newTitle, List.copyOf(columns), Map.copyOf(defaults));
    }
}
```

## How to remember it

**A new object that starts life as a copy of an existing one.** The test is what happens to the
original: if creating a variant leaves the prototype untouched and shares nothing mutable with it, this
is Prototype done properly.

| | Factory | Prototype |
|---|---|---|
| Starting point | Nothing — builds from arguments | An existing, configured instance |
| You supply | Everything | Only the differences |
| Good when | Variants differ completely | Variants differ slightly |

Use it when setup is expensive or when many variants differ only slightly — spreadsheet templates, game
entity blueprints, cloned domain defaults.

## Where you meet it

**In Java:** prefer **immutable records** plus `copy`/`with` methods over `Cloneable`, which is
broken-by-design (`Object.clone()` is protected, shallow, and throws checked exceptions).

**In the JDK:** `Object.clone()` is the original attempt; `ArrayList.clone()`, `HashMap.clone()` and
`Calendar.clone()` implement it. Records give you the modern shape instead.

**Elsewhere:** anything with the word *template* in it — document templates, Kubernetes manifests
generated from a base, test fixtures where each test tweaks one field of a valid object.

Both of those come down to one question, which is the one to ask of any copy you meet.

**Check your understanding:** Why is `Cloneable` considered a design mistake, given the JDK ships it?

## Abstract Factory

Abstract Factory creates a whole family of related objects that have to match, so no caller can pair one
family's product with another's.

**Abstract Factory** is a **creational** pattern — the family concerned with *how objects get made*. A
Factory makes one thing. This makes several that must belong together, and its real
value is not convenience: it is that **mixing families becomes impossible to write**.

A real example: your app renders a login form on Windows and on macOS. Each needs a button and a
checkbox, and they must come from the same look. A plain factory gives you `createButton("mac")` and
`createCheckbox("win")` — two calls, two chances to pass the wrong string, and a form with a macOS button
next to a Windows checkbox. Nobody notices until a screenshot lands in a bug report.

| Concept | Intent |
|---|---|
| **Factory Method** | One product, subclass decides the concrete type |
| **Abstract Factory** | Several related products that must stay consistent |

```java
interface UiFactory {
    Button createButton();
    Checkbox createCheckbox();
}

record WinUiFactory() implements UiFactory {
    public Button createButton() { return new WinButton(); }
    public Checkbox createCheckbox() { return new WinCheckbox(); }
}
```

The caller depends on `UiFactory`, not on `WinButton` directly — swap the whole family in one place.

## How to remember it

**A factory whose methods all return products from the same family.** The giveaway is an interface with
*several* create methods on it rather than one.

The test that matters: **can a caller mix families?** If the calling code never sees `WinButton` or
`MacCheckbox`, the mismatch is not a bug you catch in review — it is a line nobody can type.

## Where you meet it

**In the JDK:** `DocumentBuilderFactory` and `TransformerFactory` in XML processing, and
`javax.xml.parsers` generally — each hands back a set of parts that have to come from one implementation.

**In practice:** anything with a *provider* or *driver* behind it. A cloud abstraction returning
`BlobStore` + `QueueClient` + `SecretsClient` for AWS or Azure; a persistence layer returning a matching
`Dialect` + `Connection` + `TypeMapper`.

**When you do not need it:** if there is exactly one family and no realistic second, this is ceremony.
Two implementations where the second is "we might move to Azure one day" usually means you maintain an
abstraction for years and never use it.

**Check your understanding:** Adding a `Slider` to the UI means editing `UiFactory` and every implementation of it. Is that a
flaw in the pattern?

---

## Structural patterns

---

Structural patterns compose objects into larger structures by putting one object in front of another,
rather than by rewriting either of them.

**Structural** patterns are the family concerned with *how objects are put together*. Creational
patterns got the objects made; these decide what sits in front of what.

## What they all have in common

Every pattern here is **one object holding a reference to another and standing in front of it**. Draw
any of them and you get the same picture — a wrapper, and the thing it wraps.

What differs is only *why* the wrapper is there:

| Pattern | The wrapper exists to… | Interface it exposes |
|---|---|---|
| **Adapter** | Translate | A **different** one from the wrapped object |
| **Decorator** | Add behaviour | The **same** one, so it can be stacked |
| **Proxy** | Control access | The **same** one, so the caller cannot tell |
| **Facade** | Simplify | A **smaller** one over many objects |
| **Composite** | Treat one and many alike | The **same** one for a leaf and a group |

Decorator, Proxy and Composite all keep the same interface, which is exactly what makes them easy to
confuse. The question that separates them is **what the wrapper does with the call**: a Decorator adds
something and passes it on, a Proxy decides whether to pass it on at all, and a Composite passes it on
to *several* children.

This is also the category that puts composition where inheritance would have gone. Wanting "the same
class but with logging" is a decorator, not a subclass — and unlike a subclass, you can add and remove
it at runtime.

```mermaid
flowchart TB
    P["Structural patterns"] --> S1["Adapter"]
    P --> S2["Decorator"]
    P --> S3["Proxy"]
    P --> S4["Facade"]
    P --> S5["Composite"]
    style P fill:#fff4e6,stroke:#e8a33d
```

| Pattern | One-line intent |
|---|---|
| Adapter | Make an incompatible interface fit your code |
| Decorator | Add behaviour by wrapping, not inheriting |
| Proxy | Control access to another object |
| Facade | One small entry point over a complex subsystem |
| Composite | Treat leaf and group nodes through the same interface |

## Where the category shows up

Wrapping is what frameworks do to your code without telling you. Spring normally intercepts both
`@Transactional` and `@Cacheable` through a proxy. A cache hit can skip calling the wrapped method
altogether, which is why caching is also a useful example of Proxy rather than a pure Decorator.

That is also why calling a `@Transactional` method from inside the same class does nothing — the call
never leaves the object, so it never passes through the wrapper. The same reasoning explains why these
annotations are ignored on `private` and `final` methods, and why
`@Async` hands you a thread only when the call arrives from outside:
one wrapper, one set of rules, four annotations.

The other two categories answer different questions: **[creational](#creational-patterns)** is
about how objects get *made*, and **[behavioral](#behavioral-patterns)** about how they *talk to
each other*.

---

### Patterns in this family

## Adapter

Adapter translates one interface into another so your code can call a library whose shape you are not
allowed to change.

**Adapter** is a **structural** pattern — the family where one object stands in front of another. It is
the only one in that family that deliberately exposes a **different** interface from the thing it wraps.
That difference is the entire job: your code speaks one vocabulary, the library speaks another, and the
adapter is the single class that knows both.

A real example: you integrate a payment provider whose SDK returns XML and names things
`getUserRecord`. Your codebase is JSON and `fetchJson`. You have two options — teach every service to
speak the vendor's dialect, or write one class that translates. The first spreads the vendor through
your codebase permanently; the second confines it to a file you can delete the day you switch provider.

```java
record XmlToJsonAdapter(LegacyXmlService legacy) implements UserApi {
    public String fetchJson() { return convert(legacy.fetchXml()); }
}
```

Use it at **hexagonal boundaries** — payment SDKs, legacy SOAP services, third-party DTO shapes.

## How to remember it

**Same object, different plug.** Like a travel adapter: it changes nothing about the electricity, only
the shape of the connection.

The test that separates it from its neighbours in this family:

| | Interface it exposes | Purpose |
|---|---|---|
| **Adapter** | **Different** from the wrapped object | Make an incompatible thing fit |
| Decorator | Same | Add behaviour |
| Proxy | Same | Control access |

If the wrapper implements the same interface as what it wraps, it is not an Adapter — whatever the class
is called.

## Where you meet it

**In the JDK:** `Arrays.asList()` (an array wearing a `List` interface), `InputStreamReader` (bytes →
characters), `Collections.enumeration()` (an `Iterator` wearing the old `Enumeration` interface).

**In practice:** every integration you do not control. Vendor SDKs, a legacy SOAP endpoint, a partner's
CSV format, an old internal service whose DTOs you cannot change without a migration.

**In architecture:** this is the *ports and adapters* in hexagonal architecture. The port is your
interface; the adapter is the class that makes some external thing satisfy it.

**Check your understanding:** `Arrays.asList(arr)` returns a `List`. Why does `add()` on it throw?

## Decorator

Decorator adds behaviour by wrapping an object in another that implements the same interface, so
wrappers can be stacked in any combination.

**Decorator** is a **structural** pattern — the family where one object stands in front of another.
What makes it a decorator rather than a proxy or an adapter is that it exposes the **same** interface as
the thing it wraps and always passes the call on. That is what lets you stack them: if a wrapper looks
exactly like what it wraps, it can be wrapped again.

A real example: you store files, and different files need different treatment. Some must be compressed,
some encrypted, some both, some neither — and next quarter, some audited. With inheritance you need a
class per combination: `EncryptedFileStore`, `CompressedFileStore`, `EncryptedCompressedFileStore`. Four
concerns is sixteen classes, and adding a fifth doubles it again.

```java
DataSource source = new EncryptedDataSource(
                        new CompressedDataSource(
                            new FileDataSource()));
source.read();   // decrypt(unzip(raw-data))
```

Three decorators give you eight combinations without eight subclasses.

## How to remember it

**Same interface in, same interface out — so it stacks.** If you can wrap the wrapper, it is a decorator.

Two consequences worth knowing before you use one:

- **Order changes the result.** Compress-then-encrypt and encrypt-then-compress produce different bytes,
  and only the first actually compresses — encrypted data is random, and random data does not compress.
- **You can add and remove layers at runtime.** A subclass is fixed when you compile; a decorator is
  chosen when you construct.

## Where you meet it

**In the JDK, the canonical example:**
`new BufferedReader(new InputStreamReader(new FileInputStream(file)))`.

Read that inside out: `InputStreamReader` is an Adapter from bytes to characters, and `BufferedReader`
is a Decorator that keeps the `Reader` interface while adding buffering. `Collections.unmodifiableList()`
and `synchronizedList()` use the same `List` interface and add their respective behavior.

**In practice:** cross-cutting concerns you want to opt into rather than inherit — retry, caching,
metrics, rate limiting around a client. Also `HttpClient` interceptors and servlet `Filter`s, which are
decorators arranged in a chain.

**Check your understanding:** A colleague wraps a `List` to log every `add`, but calls to `addAll` are not logged. Why?

## Proxy

Proxy stands in for another object with the same interface and decides what happens before the call gets
through — or whether it gets through at all.

**Proxy** is a **structural** pattern — the family where one object stands in front of another. Like a
Decorator it keeps the same interface, so the caller cannot tell the difference. The
distinction is what it does with the call: **a decorator adds something and passes it on; a proxy decides
whether to pass it on**. Delay it, deny it, cache it, count it.

A real example: a gallery page listing 200 photos. Building each `RealImage` reads megabytes from disk,
so a page the user scrolls halfway through loads 200 files to display 12. A proxy holds the path,
implements the same `Image` interface, and only builds the real thing when something actually calls
`display()`.

```java
class ImageProxy implements Image {
    private RealImage real;
    private final String path;

    ImageProxy(String path) { this.path = path; }

    public void display() {
        if (real == null) real = new RealImage(path);   // lazy init
        real.display();
    }
}
```

## How to remember it

**Same interface, but the call might not get through.** That is the whole difference from a decorator,
and it is the question to ask of any wrapper you meet.

The four jobs proxies do, all variations of "decide before delegating":

| Kind | It withholds the call until… | Example |
|---|---|---|
| **Virtual** | Somebody actually needs the object | Lazy loading, Hibernate's uninitialised collections |
| **Protection** | The caller is allowed | `@PreAuthorize`, an admin-only resource |
| **Remote** | It has marshalled the arguments | RMI, gRPC stubs, any generated client |
| **Caching** | The cache misses | `@Cacheable` |

## Where you meet it

**In Spring:** `@Transactional`, `@Cacheable`, and `@Async` are **JDK dynamic proxies or CGLIB
subclasses** wrapping your bean — calls must go through the proxy, not `this` inside the class.

This is the most useful thing to recognise in the whole chapter, because it explains a family of bugs
that otherwise look unrelated. The proxy wraps the bean, so a call has to **arrive from outside** to be
intercepted. That single fact is why `@Transactional` does nothing on `this.method()`, why it is ignored
on `private` and `final` methods, and why `@Async` silently runs on the caller's thread in the same
situation. Call through the Spring-managed boundary to apply the advice.

### See them for yourself

Reading that Spring uses proxies is one thing; counting them in your own application is another. Drop
this into a Spring Boot app and it reports every proxied bean at startup:

```java
@Component
class ProxyReport implements ApplicationRunner {

    private final ApplicationContext ctx;

    ProxyReport(ApplicationContext ctx) { this.ctx = ctx; }

    @Override
    public void run(ApplicationArguments args) {
        int total = 0, proxied = 0;

        for (String name : ctx.getBeanDefinitionNames()) {
            Object bean;
            try {
                bean = ctx.getBean(name);
            } catch (BeansException e) {
                continue;                      // abstract, scoped, or not instantiable here
            }
            total++;
            if (!AopUtils.isAopProxy(bean)) continue;

            proxied++;
            String kind = AopUtils.isJdkDynamicProxy(bean) ? "JDK  " : "CGLIB";
            Class<?> target = AopProxyUtils.ultimateTargetClass(bean);
            System.out.printf("  %s  %-40s -> %s%n", kind, name, target.getSimpleName());
        }

        System.out.printf("%n  %d of %d beans are proxies%n", proxied, total);
    }
}
```

Typical output on a small application with a couple of `@Transactional` services and a `@Cacheable`
repository:

```text
  CGLIB  orderService                             -> OrderService
  CGLIB  paymentService                           -> PaymentService
  JDK    productRepository                        -> SimpleJpaRepository
  CGLIB  reportScheduler                          -> ReportScheduler

  4 of 137 beans are proxies
```

Three things are worth noticing in that output.

**The count is small.** Spring does not wrap everything — only beans that something asked it to advise.
Your controllers and configuration classes are usually the real objects.

**Two proxy kinds appear.** A bean that implements an interface gets a **JDK dynamic proxy** built from
that interface; one that does not gets a **CGLIB subclass**. This is why `@Transactional` on a `final`
class silently does nothing: CGLIB cannot subclass it. `AopProxyUtils.ultimateTargetClass` is there
because `bean.getClass()` on a CGLIB proxy returns something like `OrderService$$SpringCGLIB$$0`.

**Beans you did not annotate can still be proxies.** `productRepository` above is a Spring Data
repository — you wrote an interface and got an implementation, wrapped for exception translation.

> Two cautions before you run it. `ctx.getBean(name)` **forces lazy beans to initialise**, so keep this
> behind a dev profile rather than shipping it. And a bean that is a proxy tells you *that* it is
> advised, not *why* — cast to `Advised` and read `getAdvisors()` if you want the annotations
> responsible.

**In Hibernate:** a lazy `@OneToMany` gives you a proxy collection, not your data. Touch it after the
session closes and you get `LazyInitializationException` — the proxy trying to load, with nothing left to
load from.

**At system scale:** a circuit breaker is a proxy
that stops passing calls on when a dependency is failing, and an
API gateway is one at the network edge.

**Check your understanding:** Why does `LazyInitializationException` happen *after* a method returns, rather than where the
data was needed?

## Facade

Facade offers one small, stable entry point over a complex subsystem, so callers depend on one thing
instead of six and cannot get the order of operations wrong.

**Facade** is a **structural** pattern — the family where one object stands in front of another. This is
the one that stands in front of **several**, and exposes a **smaller** interface than the sum of what is
behind it. Not a different one like an Adapter, and not the same one like a
Decorator: a deliberately reduced one.

A real example: placing an order means reserving stock, charging a card, and sending a confirmation — in
that order, and with the reservation released if the charge fails. Every caller that does this by hand
gets the happy path right and forgets the release. The bug surfaces as stock that stays reserved for
orders that never happened, and it is found by an inventory report, weeks later.

```java
class CheckoutFacade {
    private final PaymentGateway payments;
    private final InventoryService inventory;
    private final EmailService email;

    void placeOrder(Order order) {
        inventory.reserve(order);
        payments.charge(order);
        email.sendConfirmation(order);
    }
}
```

Callers depend on `CheckoutFacade`, not on six internal services. That reduces coupling; it does
**not** replace dependency injection — the facade itself should still receive its collaborators via
constructor injection.

## How to remember it

**One door in front of many rooms.** The value is rarely the door itself — it is that **the sequence
lives in one place**.

That is the point people miss. A facade that only forwards calls saves a few imports. A facade that owns
the order of operations, the compensating steps and the error handling removes a class of bug from every
caller at once.

## Where you meet it

**In the JDK:** `java.net.http.HttpClient` hides connection pools, TLS and HTTP/2 negotiation behind
`send()`. `Files` is a facade over the whole `java.nio.file` machinery.

**In Spring:** `JdbcTemplate` is the textbook case — it hides `Connection`, `PreparedStatement`,
`ResultSet` and, most importantly, closing all three in the right order in a `finally` block.

At system scale, an **API Gateway** is the same idea at the network edge — see
23 · Microservices.

Both of those come down to the same question, which is worth asking of any facade.

**Check your understanding:** Should the facade be an interface, or a class?

## Composite

Composite gives a single item and a group of items the same interface, so callers stop asking whether
they are holding one thing or many.

**Composite** is a **structural** pattern — the family where one object stands in front of another. Here
the object in front stands in front of **many**, and exposes the **same** interface they do. That
sameness is the point: a group is itself a valid member of the group.

A real example: computing the size of a folder. Without the pattern every operation starts with a
question — *is this a file or a directory?* — and that `instanceof` spreads into `size()`, `render()`,
`permissions()`, `delete()`. Add a symlink type and you edit all of them.

```java
sealed interface FileNode permits File, Directory { long size(); }

record File(String name, long bytes) implements FileNode {
    public long size() { return bytes; }
}

record Directory(String name, List<FileNode> children) implements FileNode {
    public long size() { return children.stream().mapToLong(FileNode::size).sum(); }
}
```

File trees, UI component hierarchies, and org charts all benefit — recursive operations (`size()`,
`render()`, `permissions()`) stay uniform.

## How to remember it

**A group is one of the things it groups.** If `Directory` is a `FileNode` and *contains* `FileNode`s,
you are looking at a Composite.

The payoff is that the recursion disappears from the caller. `directory.size()` does not loop — it asks
its children, and each child answers the same way it would if it were alone. The tree walks itself.

## Where you meet it

**In the JDK:** the `java.io.File` API treats files and directories through one type. Swing and JavaFX
containers hold components and *are* components, which is how a panel can sit inside a panel.

**In practice:** anything shaped like a tree. A DOM, a menu with submenus, an org chart, a
permission hierarchy, a nested budget where every line is either an amount or a group of lines.

**In Java specifically:** `sealed` interfaces are worth pairing with this pattern. They keep the set of
node types closed, so a `switch` over them is checked for exhaustiveness — add a `Symlink` and every
switch that has not handled it stops compiling.

**Check your understanding:** `size()` on a large tree is called on every page render and is slow. Where does caching go?

---

## Behavioral patterns

---

Behavioral patterns govern how objects communicate: who notifies whom, who handles a request, and which
step can be swapped at runtime.

**Behavioral** patterns are the family concerned with *how objects interact*. Creational patterns made
the objects, structural patterns arranged them, and these decide who talks to whom, and when.

## What they all have in common

Every pattern here takes **a decision that was hard-coded inside a method and turns it into an object**.

Look at what each one extracts:

| Pattern | What was hard-coded in a method | What it becomes |
|---|---|---|
| **Strategy** | Which algorithm to run | An object you pass in |
| **Observer** | Who to notify afterwards | A list of subscribers |
| **Template Method** | Which step differs per case | A method a subclass overrides |
| **Chain of Responsibility** | Who handles this request | A chain you can reorder |
| **Command** | What action to perform | An object you can queue, log or undo |

Once a decision is an object, three things become possible that a `switch` can never offer: you can
choose it **at runtime**, you can **add** a new one without editing the code that uses it, and you can
**store** it — put it in a queue, write it to a log, replay it, undo it.

That last one is worth pausing on. A `switch` runs and is gone. A Command is a value, so it can outlive
the method that created it — which is how undo stacks, job queues and event sourcing all work.

```mermaid
flowchart TB
    P["Behavioral patterns"] --> B1["Strategy"]
    P --> B2["Observer"]
    P --> B3["Template Method"]
    P --> B4["Chain of Responsibility"]
    P --> B5["Command"]
    style P fill:#e8f5e9,stroke:#4caf50
```

| Pattern | One-line intent |
|---|---|
| Strategy | Swap an algorithm at runtime |
| Observer | One-to-many notification when state changes |
| Template Method | Fixed skeleton, customisable steps |
| Chain of Responsibility | Pass a request along handlers |
| Command | Encapsulate an action as an object |

## Where the category shows up

This category is most of what you already write without naming it: a `Comparator` is a Strategy, an
`ApplicationListener` is an Observer, a Servlet `Filter` chain is Chain of Responsibility, and every
`Runnable` you hand to an executor is a Command.

The other two categories answer different questions: **[creational](#creational-patterns)** is
about how objects get *made*, and **[structural](#structural-patterns)** about how they are
*composed*.

At system scale the same ideas reappear with different names: **API Gateway** (facade + proxy), **Saga** (command + chain across services), **Circuit Breaker** (proxy around remote calls).

---

### Patterns in this family

## Strategy

Strategy turns the choice of algorithm into a parameter, so the caller receives the behaviour it needs
instead of deciding with a `switch`.

**Strategy** is a **behavioral** pattern — the family that takes a decision hard-coded inside a method
and turns it into an object. Here the decision is *which algorithm runs*. The method that used to
contain three branches now takes one argument and contains none.

A real example: discounts. Checkout starts with a percentage, then Black Friday needs a different rule,
then loyalty members get a flat amount off, then a partner gets tiered pricing. Written as a `switch`,
`calculateTotal` grows a branch per campaign and every campaign is a change to the checkout code — the
code you least want to touch in November.

```java
Map<String, DiscountStrategy> strategies = Map.of(
    "none",         amount -> amount,
    "black-friday", amount -> amount * 0.7,
    "loyalty",      amount -> amount - 25);
```

With lambdas, a Strategy is often just a `Function` or `Predicate` — no separate class hierarchy
needed. That is the modern form of the pattern.

## How to remember it

**The algorithm is an argument.** If a method takes behaviour as a parameter rather than choosing it
internally, that is Strategy — whether the parameter is an interface, a lambda or a method reference.

The neighbour it is confused with is Template Method, and one line separates
them:

| | What varies | How |
|---|---|---|
| **Strategy** | The **whole** algorithm | Composition — pass a different object |
| Template Method | **Steps inside** a fixed algorithm | Inheritance — override a method |

Strategy is chosen at runtime and can change per call. Template Method is fixed when the subclass is
compiled.

## Where you meet it

**In the JDK:** every `Comparator` you pass to `sort` is a Strategy, and so is the `Predicate` in
`filter`, the `Function` in `map` and the `Collector` in `collect`. Once you see it, most of the streams
API is this pattern.

**In Spring:** any interface with several implementations selected by profile, qualifier or
configuration — a `PasswordEncoder`, a `PaymentGateway`, a `RetryPolicy`.

**A useful pairing:** a Factory that picks the strategy, so the caller supplies a key
from data and never sees the implementations. Spring's collection injection (a `List` or `Map` of
implementations assembled from the context) makes that a few lines.

**Check your understanding:** A colleague writes `interface DiscountStrategy` with one method and one implementation, so the
service can be unit tested. Reasonable?

## Observer

Observer lets one object announce that something happened and any number of others react, without the
announcer knowing who they are.

**Observer** is a **behavioral** pattern — the family that takes a decision hard-coded inside a method
and turns it into an object. Here the decision is *who gets told afterwards*. A method that ended with
three calls to three services now ends with one announcement and a list of subscribers.

A real example: placing an order. It starts as one line — send a confirmation email. Then reserve stock,
then record analytics, then notify the warehouse, then update the loyalty balance. `placeOrder` now
depends on five services, breaks when any of them changes, and needs all five mocked in every test.

```java
orders.subscribe(id -> emailService.sendConfirmation(id));
orders.subscribe(id -> inventory.reserve(id));
orders.subscribe(id -> analytics.record(id));
orders.placeOrder("ORD-42");   // all three run
```

The publisher does not know its subscribers, so you can add one without touching it.

## How to remember it

**The publisher announces; it does not call.** If the code that raised the event names the things that
react to it, that is not Observer — it is three method calls wearing an event's clothes.

The inversion is the whole point: normally the caller knows the callee. Here the callee registers itself
and the caller never learns its name.

## Where you meet it

**In Spring:** `ApplicationEventPublisher` + `@EventListener`. **At system scale:** Kafka topics —
publish/subscribe with many independent consumers on the same stream.

**In the JDK:** every listener API — `addActionListener` in Swing, `PropertyChangeListener`,
`CompletableFuture.thenAccept`. The deprecated `java.util.Observable` is the pattern's original form and
a good lesson in why the JDK abandoned it: it was a class, so you had to spend your one inheritance slot
on it.

**In the browser:** `addEventListener` is the same idea, which is why front-end developers find this
pattern obvious and back-end developers rediscover it through message queues.

**Check your understanding:** Why is `subscribe` almost always paired with `unsubscribe`, and what happens in a long-running
app if it is not?

## Template Method

Template Method fixes the order of an algorithm in a base class and lets subclasses supply only the
steps that differ.

**Template Method** is a **behavioral** pattern — the family that takes a decision hard-coded inside a
method and turns it into an object. Here the decision is *which step runs at one point in a fixed
sequence*. Everything else — the order, the setup, the cleanup — stays where nobody can get it wrong.

A real example: importing data. Every import opens a connection, extracts, transforms, loads and closes.
The extract and load differ per source; the sequence never does. Copy the method per source and you get
five variants, three of which eventually forget to close the connection under an exception.

```java
abstract class ImportJob {
    final void run() {              // final: subclasses cannot change the ORDER
        openConnection();
        String data = extract();    // abstract — must be implemented
        String t = transform(data); // hook — has a default
        load(t);                    // abstract
        closeConnection();
    }
    abstract String extract();
    String transform(String d) { return d.toUpperCase(); }
    abstract void load(String d);
}
```

## How to remember it

**The base class owns the order; subclasses own the steps.** The giveaway is a `final` method calling
abstract ones — `final` is not decoration, it is the guarantee.

Three kinds of method appear in the skeleton, and knowing which is which is most of using the pattern:

| | Meaning | Subclass |
|---|---|---|
| **`final` template** | The sequence | Cannot change it |
| **`abstract` step** | Has no sensible default | **Must** implement |
| **hook** | Has a default that usually works | *May* override |

`transform` above is a hook: most sources want the default, one does not.

## Where you meet it

**In Spring:** `JdbcTemplate`, `RestTemplate`, `KafkaTemplate` — the "Template" in the name is this
pattern.

`JdbcTemplate` is the clearest case in the framework. It owns the sequence everyone gets wrong — obtain
a connection, create the statement, execute, iterate the results, and close all three in the right order
in a `finally`. You supply the SQL and the row mapper. Every connection leak it prevents is a bug that
existed in hand-written JDBC.

**In the JDK:** `AbstractList` implements `iterator()`, `contains()` and the rest in terms of `get(int)`
and `size()`. Implement those two and you get a working `List`.

**In tests:** JUnit's `@BeforeEach` / `@Test` / `@AfterEach` is the pattern with annotations instead of
inheritance — the framework owns the sequence and you fill in the steps.

**Check your understanding:** When would you choose Strategy over Template Method for the same problem?

## Chain of Responsibility

Chain of Responsibility passes a request along a series of handlers, each deciding whether to deal with
it or hand it on.

**Chain of Responsibility** is a **behavioral** pattern — the family that takes a decision hard-coded
inside a method and turns it into an object. Here the decision is *who handles this*. A dispatcher that
knew every case becomes a list of small handlers, none of which knows the others exist.

A real example: an HTTP request arriving at your service. Before it reaches a controller it must be
authenticated, checked against a rate limit, have its tenant resolved, be logged, and have CORS headers
applied. Written as one method, that is a 200-line `if` ladder where changing the order means moving
code. Written as a chain, the order is a list — and the list is the design.

```java
abstract class Handler {
    private Handler next;

    void setNext(Handler next) { this.next = next; }

    void handle(String request) {
        if (!process(request) && next != null) next.handle(request);
    }

    /** @return true if handled — stop the chain */
    abstract boolean process(String request);
}

class AuthHandler extends Handler {
    boolean process(String req) {
        if (!req.contains("Bearer")) {
            System.out.println("401 Unauthorized");
            return true;   // handled (rejected)
        }
        return false;      // pass to next
    }
}
```

## How to remember it

**Each link answers one question: mine, or the next one's?** No handler knows how long the chain is or
what comes after it.

That gives you two properties a dispatcher cannot have:

- **Order is configuration.** Moving authentication before rate limiting is a change to a list, not to
  either handler.
- **Adding a step touches nothing.** A new handler is a new class and one more entry.

The order is not cosmetic. Authenticate before rate limiting and anonymous traffic is rejected without
consuming anyone's budget; reverse them and a flood of unauthenticated requests exhausts the limit your
paying customers share.

## Where you meet it

**In Spring:** the **servlet filter chain** and **Spring Security's `FilterChain`** are canonical
examples — each filter is a link; order matters.

Spring Security is the chain most developers meet first, and its behaviour makes more sense once you
recognise the pattern: a request that is rejected by an early filter never reaches the later ones, which
is why a misconfigured filter order produces "my custom filter never runs" rather than an error.

**In the JDK and around it:** `javax.servlet.Filter`, logging handlers in `java.util.logging`,
interceptors in OkHttp and gRPC, middleware in every web framework you have used.

**At system scale:** an API gateway is a chain at
the network edge, and a Saga (a coordinated sequence of local steps with compensating actions) is one where
each link can also undo the previous ones.

**Check your understanding:** Chain of Responsibility and Decorator both wrap and delegate. What separates
them?

## Command

Command turns an action into an object, so it can be stored — queued, logged, replayed or undone —
instead of just executed and forgotten.

**Command** is a **behavioral** pattern — the family that takes a decision hard-coded inside a method
and turns it into an object. Here the decision is *what to do*, and turning it into an object buys
something the others do not: **the action becomes a value**.

That is the whole pattern, and it is worth saying plainly. A `switch` runs and is gone. A Command can be
put in a list, sent over a network, written to a file, held until tomorrow, executed twice, or reversed.
Every undo stack, job queue and event-sourced system is built on that one difference.

A real example: a text editor. Ctrl+Z has to reverse the last thing the user did — but "the last thing"
could be typing, pasting, deleting, or reformatting. Without objects you would need a history of
*special cases*. With Commands, history is a `Deque<Command>` and undo is `history.pop().undo()`.

```java
interface Command {
    void execute();
    default void undo() {}
}

record PasteCommand(String text) implements Command {
    public void execute() { System.out.println("Pasting: " + text); }
}

record CommandInvoker(Deque<Command> history) {
    void run(Command cmd) {
        cmd.execute();
        history.push(cmd);
    }
    void undoLast() {
        if (!history.isEmpty()) history.pop().undo();
    }
}
```

Useful for **job queues**, **CQRS write models**, and **undo stacks** — the invoker stays stable while
commands vary.

## How to remember it

**A verb became a noun.** `save()` is a method; `SaveCommand` is a thing you can hold.

The test for whether you need it: **do you have to do anything with the action other than run it now?**
If not, call the method — a Command that is only ever executed immediately is a method call with a class
around it. If you need to delay it, retry it, queue it, record it or reverse it, the object earns its
place.

## Where you meet it

**In the JDK:** every `Runnable` and `Callable` you hand to an `ExecutorService` is a Command — that is
precisely why an executor can accept work now and run it later on another thread.

**In practice:** message payloads on a queue (`ChargeCustomer`, `SendInvoice`), CQRS write models, batch
jobs, database migrations, and the `Action` classes in any desktop or IDE codebase.

**In distributed systems:** a Saga is a sequence of Commands each of which knows its compensating Command —
which is how you get something transaction-shaped without a transaction.

**Check your understanding:** Is a `Runnable` submitted to an executor a Command? Does calling it one add anything?
