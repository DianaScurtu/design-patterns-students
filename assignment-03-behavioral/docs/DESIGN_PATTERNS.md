# Design patterns in CampusHub

Agendas/booking extend the same event domain. Start with the problem you want to contain: creation choices, links between objects,
or communication and decisions at runtime. The in-app **Design Patterns Explorer** names the
roles, shows a simplified model, and links you back to the real workflow.

```mermaid
flowchart LR
    Type[Event type] --> FM[Factory Method]
    Form --> BU[Builder] --> FM
    Format --> AF[Abstract Factory] --> FM
    FM --> Edition
    Existing[Existing edition] --> PR[Prototype] --> Edition
    Edition --> CO[Composite agenda]
    Facade --> DE[Booking Decorator]
    Facade --> AD[Provider Adapter]
    Facade --> CR[Validation Chain]
    ST[Pricing Strategy] --> DE
    Edition --> OB[Observer] --> AD
```

## Factory Method
The creator defines the workflow but a subtype chooses the program product. A type-selection map doesn't replace the overridden factory method.

## Abstract Factory
One factory produces matching venue, attendance, and material resources. Build a family as a unit; do not choose a different format per product.

## Builder
Named steps capture options before building a valid configuration. A record or a short constructor may be clearer if everything is required.

## Prototype
A new edition starts from a configured event. Keep immutable values where safe, but copy mutable collections and never copy the persistence ID.

## Adapter
One notification port fronts two incompatible provider APIs. Don't put a provider object in a public controller DTO.

## Decorator
Wrap the same price component to add optional price and display lines. A subclass per combination multiplies your classes.

## Facade
Checkout has one entry point and delegates to distinct subsystems. A facade is a workflow boundary, not the owner of every subsystem rule.

## Composite
A group and an activity share one interface for duration, count, and description. Make recursion a component concern; flat tables alone don't express a Composite.

## Strategy
Pick one eligible base-price calculation at runtime. The policy chooses an algorithm; a decorator adds optional behavior after it.

## Observer
A subject fan-outs an event change to registered recipients. The publisher doesn't name all concrete recipients; register and unregister explicitly.

## Chain of Responsibility
Independent validation handlers accept or reject a shared request. Order is business behavior: rejection at one link prevents the next link from running.
