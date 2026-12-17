# Design patterns in CampusHub

An edition starts from a form or a prototype. Start with the problem you want to contain: creation choices, links between objects,
or communication and decisions at runtime. The in-app **Design Patterns Explorer** names the
roles, shows a simplified model, and links you back to the real workflow.

```mermaid
flowchart LR
    Type[Event type] --> FM[Factory Method]
    Form --> BU[Builder] --> FM
    Format --> AF[Abstract Factory] --> FM
    FM --> Edition
    Existing[Existing edition] --> PR[Prototype] --> Edition


```

## Factory Method
The creator defines the workflow but a subtype chooses the program product. A type-selection map doesn't replace the overridden factory method.

## Abstract Factory
One factory produces matching venue, attendance, and material resources. Build a family as a unit; do not choose a different format per product.

## Builder
Named steps capture options before building a valid configuration. A record or a short constructor may be clearer if everything is required.

## Prototype
A new edition starts from a configured event. Keep immutable values where safe, but copy mutable collections and never copy the persistence ID.
