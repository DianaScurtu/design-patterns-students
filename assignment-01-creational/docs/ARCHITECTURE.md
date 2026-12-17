# Architecture

```mermaid
flowchart LR
    Browser[Local HTML / CSS / Fetch] --> REST[Controllers + DTOs]
    REST --> Services[Application services and pattern roles]
    Services --> Domain[Domain / JPA]
    Domain --> H2[(Embedded H2)]
```

Controllers adapt HTTP input and responses, services own workflows and transactions, pattern participants
own the specific variation, and repositories persist state. API errors use `{code, message, fields}`.
The UI renders actual responses and distinguishes an empty dataset from HTTP 501. `/api/dashboard`
returns the current phase and metrics; `/api/explorer/{code}` runs a non-writing demo.

## Event creation
```mermaid
flowchart LR
    Form --> EventController --> EventService
    EventService --> Creator[Factory Method]
    EventService --> Family[Abstract Factory]
    EventService --> Build[Builder]
    Creator --> Event[(Event)]
    Family --> Creator
    Build --> Creator
    EventService --> Copy[Prototype] --> Event
```

`EventController` validates request shape and maps status codes. `EventService` coordinates construction and persistence.
`EventRepository` stores the entity; `EventView` is the HTTP contract. `DemoEvents` inserts configured rows directly so
students can inspect and copy an existing edition even before creation is implemented.

| REST route | Result |
|---|---|
| `GET /api/events?q=&type=&format=` | Filtered edition views; all filters are optional |
| `GET /api/events/{id}` | Edition and its stored resource descriptions |
| `GET /api/events/resources?format=ONLINE` | Resources preview; no write |
| `POST /api/events` | Create event; HTTP 201 with a `Location` header |
| `POST /api/events/{id}/duplicate` | Copy with optional `title`; HTTP 201 with a new ID |
