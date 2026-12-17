# Business rules

## Events
- Titles are required (120 characters); organizers (100), type, format, start (UTC), and capacity (1–10,000) are required.
- Optional price defaults to €0.00. Accept nonnegative amounts up to €99,999,999.99 with at most two fractional digits.
  Empty locations default to **Virtual campus** online and **Main campus** on campus; location limit is 150 characters.
- Description defaults to empty (1,000 characters maximum). At most eight tags, up to 32 characters each;
  trim and deduplicate, preserving order. An omitted or empty tag list is valid.
- Workshop, conference and hackathon get distinct tracks. Online resources must agree on `ONLINE`; physical resources on `PHYSICAL`.
- Duplicate preserves the configuration, including its original date and cloned tags, but not database identity, status, agenda,
  reservations, or subscriber history. The copy starts `SCHEDULED`. Default title: original (shortened if needed) + ` (copy)`.


## Agenda and reservations
- A leaf lasts 1–1,440 minutes and counts as one activity. A group has no direct duration and sums its descendants.
  The order is insertion order. Each event allows at most 250 agenda nodes and six levels. Parent groups must belong to
  the same event. An event with no agenda returns an empty group, not a 404.
- Register with a name, unique email (case-insensitive), international phone number (e.g. `+15550100005`), and
  category (`STUDENT`, `STAFF`, `GUEST`). The course UI has no auth; these categories are demo data, not verified claims.
- Reserve one seat per event and participant. IDs must exist. `addons` defaults to an empty set and `channel` to `EMAIL`.
- Add-ons: certificate €5, catering €10, printed materials €3. Catered bookings require a physical event.
  In this assignment there are no discounts. A saved booking keeps its quoted price; a new quote does not reserve anything.

| Order | Rule | Failure |
|---:|---|---|
| 1 | Event is scheduled and starts in the future (UTC) | `409 EVENT_CLOSED` on `eventId` |
| 2 | Participant is eligible | `422 NOT_ELIGIBLE` on `participantId` |
| 3 | Participant doesn't already hold a seat for the event | `409 ALREADY_BOOKED` on `participantId` |
| 4 | Capacity remains | `409 EVENT_FULL` on `eventId` |
| 5 | Catering is not requested for an online edition | `422 CATERING_ONSITE_ONLY` on `addons` |

A quote is price-only. A missing event/participant returns `404`, and malformed fields return `400` before business rules.
The seeded one-seat **Field Research Skills Lab** is full. Robin is intentionally ineligible.
