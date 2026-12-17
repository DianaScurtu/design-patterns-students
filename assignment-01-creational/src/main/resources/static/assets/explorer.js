import { api, badge, busy, esc, pageHeader, report } from './shared.js';

const base = 'src/main/java/com/campushub/';
export const creational = [
  {
    code: 'A1-FM', name: 'Factory Method', category: 'Creational',
    problem: 'Adding another event type should not make every caller learn another product class.',
    intent: 'Let a creator subtype decide which product it creates.',
    use: 'The event type chooses a creator. The resulting program supplies the edition’s track.',
    roles: 'Creator, concrete creators, program product.',
    uml: 'EventCreator <|-- ConcreteCreator\nConcreteCreator --> EventProduct',
    interaction: 'The creator combines a built configuration with a compatible resource family.',
    source: 'patterns/creational/factorymethod/EventCreator.java',
    mistake: 'One switch that directly constructs all products is a Simple Factory.',
    skip: 'There is only one construction path and no meaningful variation.',
    related: 'Abstract Factory, Builder', route: 'events'
  },
  {
    code: 'A1-AF', name: 'Abstract Factory', category: 'Creational',
    problem: 'A virtual room and an on-campus attendance desk cannot serve the same edition.',
    intent: 'Create a family of compatible products together.',
    use: 'Format determines venue, attendance, and materials for the entire edition.',
    roles: 'Abstract resource factory, concrete format factories, three product roles.',
    uml: 'ResourceFactory <|-- FormatFactory\nResourceFactory --> Venue / Attendance / Materials',
    interaction: 'The chosen family is passed to the Factory Method construction flow.',
    source: 'patterns/creational/abstractfactory/ResourceFactory.java',
    mistake: 'Selecting the format separately for each resource permits mixed families.',
    skip: 'The resource types are independent or there is just one family.',
    related: 'Factory Method', route: 'events'
  },
  {
    code: 'A1-BU', name: 'Builder', category: 'Creational',
    problem: 'A long constructor call hides which optional fields a form is setting.',
    intent: 'Assemble a valid configuration with named steps and a final validation boundary.',
    use: 'The create form provides required values plus optional price, location, tags, and description.',
    roles: 'EventBuilder, event configuration, construction client.',
    uml: 'Create form --> EventBuilder --> EventConfig',
    interaction: 'The resulting configuration is independent of JPA and feeds the creator.',
    source: 'patterns/creational/builder/EventBuilder.java',
    mistake: 'Returning a partially configured or still-mutable product.',
    skip: 'A small record with only mandatory fields already makes intent clear.',
    related: 'Factory Method, Prototype', route: 'events'
  },
  {
    code: 'A1-PR', name: 'Prototype', category: 'Creational',
    problem: 'Re-entering the same program for each edition loses details.',
    intent: 'Start a new object from an existing, configured instance.',
    use: 'Duplicate an edition with its configuration and independent tags, then persist under a new ID.',
    roles: 'EventPrototype contract, event instance, duplication client.',
    uml: 'EventPrototype <|.. Event\nEvent --> Event : copy edition',
    interaction: 'Copies reuse configuration values; they do not carry the original persistence identity.',
    source: 'patterns/creational/prototype/EventPrototype.java',
    mistake: 'Copying the managed ID or sharing the original mutable collection.',
    skip: 'You need only two copied values: an ordinary constructor may make intent clearer.',
    related: 'Builder', route: 'events'
  }
];

export async function explorerPage(root, { patterns }) {
  root.innerHTML = pageHeader('Course reference', 'Design Patterns Explorer',
    'Follow each pattern into the application. Traces run on the server and do not write demo data.') + `
    <section class="pattern-grid" aria-label="Patterns">${patterns.map(pattern => `
      <article class="pattern" data-pattern="${esc(pattern.code)}">
        <div class="d-flex flex-wrap justify-content-between gap-2 mb-2">
          ${badge(pattern.category)}<span class="demo-state">${badge('Checking…')}</span></div>
        <h2>${esc(pattern.name)}</h2><p class="subtle">${esc(pattern.problem)}</p>
        <p>${esc(pattern.use)}</p>
        <details><summary>Roles, trade-offs, and source</summary>
          <dl class="meta mt-3">
            <dt>Intent</dt><dd>${esc(pattern.intent)}</dd><dt>Roles</dt><dd>${esc(pattern.roles)}</dd>
            <dt>Works with</dt><dd>${esc(pattern.interaction)}</dd><dt>Mistake</dt><dd>${esc(pattern.mistake)}</dd>
            <dt>Skip when</dt><dd>${esc(pattern.skip)}</dd><dt>Related</dt><dd>${esc(pattern.related)}</dd>
            <dt>Source</dt><dd><code>${esc(base + pattern.source)}</code></dd>
          </dl><pre aria-label="Simplified UML">${esc(pattern.uml)}</pre></details>
        <div class="d-flex flex-wrap gap-2 mt-3">
          <button class="btn btn-sm btn-outline-primary" type="button" data-trace>Run trace</button>
          <a class="btn btn-sm btn-outline-secondary" href="#${esc(pattern.route)}">Open workflow</a>
        </div><div class="demo-trace mt-2" aria-live="polite"></div>
      </article>`).join('')}</section>`;

  async function trace(card, showResult) {
    const output = card.querySelector('.demo-trace');
    const state = card.querySelector('.demo-state');
    try {
      const result = await api(`/explorer/${card.dataset.pattern}`);
      state.innerHTML = badge('Available', 'badge-ok');
      if (showResult) output.innerHTML = `<pre>${esc(JSON.stringify(result, null, 2))}</pre>`;
    } catch (error) {
      state.innerHTML = error.status === 501 ? badge('Assignment task', 'badge-wait') : badge('Unavailable', 'badge-wait');
      if (showResult) report(output, error);
    }
  }

  await Promise.all([...root.querySelectorAll('[data-pattern]')].map(card => {
    const button = card.querySelector('[data-trace]');
    button.addEventListener('click', () => busy(button, () => trace(card, true)));
    return busy(button, () => trace(card, false));
  }));
}
