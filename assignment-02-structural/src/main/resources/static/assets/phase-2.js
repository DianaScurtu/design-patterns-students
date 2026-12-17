import { api, badge, busy, date, empty, esc, euro, options, pageHeader, report, title } from './shared.js';

const structural = [
  {
    code: 'A2-AD', name: 'Adapter', category: 'Structural',
    problem: 'Email expects a draft object; SMS expects a phone number and a single text string.',
    intent: 'Translate incompatible interfaces behind a single port.',
    use: 'Local confirmations can use either channel without teaching the reservation workflow two APIs.',
    roles: 'Notification port, email/SMS adapters, simulated providers.',
    uml: 'NotificationPort <|.. EmailAdapter --> EmailProvider\nNotificationPort <|.. SmsAdapter --> SmsProvider',
    interaction: 'The facade invokes delivery, which selects a registered adapter by channel.',
    source: 'patterns/structural/adapter/NotificationPort.java',
    mistake: 'Passing provider-specific payloads through the port into callers.',
    skip: 'The collaborator already speaks your interface.',
    related: 'Facade, Observer', route: 'reservations'
  },
  {
    code: 'A2-DE', name: 'Decorator', category: 'Structural',
    problem: 'Optional services can be combined independently without a class for every combination.',
    intent: 'Wrap an object with another implementation of the same interface.',
    use: 'Each selected add-on contributes a price line and extends the component it wraps.',
    roles: 'BookingPrice component, base price, add-on decorators.',
    uml: 'BookingPrice <|.. BaseBookingPrice\nBookingPrice <|.. AddOnDecorator --> BookingPrice',
    interaction: 'The quote workflow wraps the base amount before returning a server-calculated total.',
    source: 'patterns/structural/decorator/OptionalServices.java',
    mistake: 'One calculator adding every price itself; no wrapped component or delegation.',
    skip: 'There is a single fixed offer with no combinations.',
    related: 'Strategy, Facade', route: 'reservations'
  },
  {
    code: 'A2-FA', name: 'Facade', category: 'Structural',
    problem: 'Every reservation caller would otherwise have to get validation, pricing, and delivery in the right order.',
    intent: 'Expose a small entry point over collaborating subsystem services.',
    use: 'The booking endpoint delegates to one checkout workflow. The trace previews pricing without writing.',
    roles: 'Reservation client, reservation facade, independent subsystem collaborators.',
    uml: 'Controller --> ReservationFacade\nReservationFacade --> Validation / Pricing / Ledger / Delivery',
    interaction: 'Uses decorators and notification adapters; booking checks happen before writes.',
    source: 'patterns/structural/facade/ReservationFacade.java',
    mistake: 'Moving every validation predicate, calculation and provider call inside the facade.',
    skip: 'There is only one operation over one service and no sequence to protect.',
    related: 'Adapter, Decorator, Chain of Responsibility', route: 'reservations'
  },
  {
    code: 'A2-CO', name: 'Composite', category: 'Structural',
    problem: 'A conference program nests groups and individual activities at different depths.',
    intent: 'Treat groups and leaves uniformly through one component interface.',
    use: 'The agenda shows a real tree, recursive duration, activity count, and program description.',
    roles: 'AgendaNode component, group composite, activity leaf.',
    uml: 'AgendaNode <|.. Activity\nAgendaNode <|.. Group\nGroup *-- AgendaNode : children',
    interaction: 'The same agenda operations work on the whole program and individual sessions.',
    source: 'patterns/structural/composite/AgendaNode.java',
    mistake: 'Summing only direct leaves or treating the length of a group’s child list as activity count.',
    skip: 'The program will always be a flat list.',
    related: 'Decorator', route: 'agenda/2'
  }
];

export function register(pages, patterns) {
  pages.set('agenda', ['Agenda', 'list-nested', agendaPage]);
  pages.set('reservations', ['Reservations', 'ticket-perforated', reservationPage]);
  patterns.push(...structural);
}

const eventOptions = events => events.map(event => [event.id, event.title]);
const participantOptions = participants => participants.map(person =>
  [person.id, `${person.name} · ${title(person.category)}${person.eligible ? '' : ' (not eligible)'}`]);
const channels = [['EMAIL', 'Email'], ['SMS', 'SMS']];

function renderTree(nodes, live) {
  if (!nodes.length) return empty('No agenda items here.');
  return `<ul>${nodes.map(node => {
    const stats = live ? `${node.durationMinutes} min · ${node.activityCount} ${node.activityCount === 1 ? 'activity' : 'activities'}` :
      (node.group ? 'Group' : `${node.minutes} min scheduled`);
    return `<li>${node.group ?
      `<details ${node.open ? 'open' : ''}><summary><strong>${esc(node.title)}</strong> <span class="subtle">· ${esc(stats)}</span></summary>
        ${node.description ? `<div class="subtle">${esc(node.description)}</div>` : ''}
        ${renderTree(node.children, live)}</details>` :
      `<strong>${esc(node.title)}</strong> <span class="subtle">· ${esc(stats)}</span>
        ${node.description ? `<div class="subtle">${esc(node.description)}</div>` : ''}`}</li>`;
  }).join('')}</ul>`;
}

function outlineRoots(rows) {
  const byId = new Map(rows.map(row => [row.id, { ...row, group: row.minutes === null, children: [] }]));
  const roots = [];
  for (const node of byId.values()) {
    if (node.parentId === null) roots.push(node);
    else byId.get(node.parentId)?.children.push(node);
  }
  return roots;
}

async function agendaPage(root, { id }) {
  const events = await api('/events');
  root.innerHTML = pageHeader('Program planning', 'Agenda', 'Inspect a full event program or expand individual sessions.') + `
    <div class="split">
      <section class="panel"><h2>Program</h2>
        <label class="form-label w-100">Event<select class="form-select" id="agenda-event">
          ${options(eventOptions(events), id ?? events[1]?.id)}</select></label>
        <div id="agenda-status" class="mt-2"></div><div id="agenda-tree" class="agenda-tree"></div>
      </section>
      <section class="panel"><h2>Add an agenda item</h2>
        <form class="row g-3" id="agenda-form">
          <label class="col-12 form-label mb-0">Title<input class="form-control" name="title" maxlength="100" required></label>
          <label class="col-12 form-label mb-0">Parent group<select class="form-select" name="parentId"></select></label>
          <label class="col-12 form-label mb-0">Description (optional)
            <textarea class="form-control" rows="2" name="description" maxlength="400"></textarea></label>
          <label class="col-12 form-label mb-0">Minutes (leave blank for a group)
            <input class="form-control" name="minutes" type="number" min="1" max="1440"></label>
          <div class="col-12"><button class="btn btn-primary">Add item</button></div>
        </form><div class="mt-3" id="agenda-result"></div>
      </section>
    </div>`;
  const find = id => root.querySelector(`#${id}`);
  const select = find('agenda-event');
  const status = find('agenda-status');
  const tree = find('agenda-tree');
  const form = find('agenda-form');
  const result = find('agenda-result');
  let request = 0;
  async function load() {
    const version = ++request;
    const id = Number(select.value);
    status.replaceChildren();
    tree.innerHTML = empty('Loading agenda…');
    form.elements.parentId.innerHTML = options([['', 'Event root']]);
    try {
      const [outline, rollup] = await Promise.all([
        api(`/events/${id}/agenda/outline`),
        api(`/events/${id}/agenda`).catch(error => error)
      ]);
      if (version !== request) return;
      form.elements.parentId.innerHTML = options([['', 'Event root'], ...outline
        .filter(row => row.minutes === null).map(row => [row.id, row.title])]);
      if (rollup instanceof Error) {
        report(status, rollup);
        tree.innerHTML = rollup.status === 501 ? `<p class="eyebrow mb-0">Seeded outline · no totals</p>${renderTree(outlineRoots(outline), false)}` : '';
      } else {
        status.innerHTML = `<p>${badge(`${rollup.durationMinutes} min`)} ${badge(`${rollup.activityCount} activities`)}</p>`;
        tree.innerHTML = renderTree(rollup.children.map(node => ({ ...node, open: true })), true);
      }
    } catch (error) {
      if (version === request) { tree.replaceChildren(); report(status, error); }
    }
  }
  select.addEventListener('change', () => { result.replaceChildren(); load(); });
  form.addEventListener('submit', event => {
    event.preventDefault();
    return busy(event.submitter, async () => {
      const data = Object.fromEntries(new FormData(form));
      const current = select.value;
      data.parentId = data.parentId ? Number(data.parentId) : null;
      data.minutes = data.minutes ? Number(data.minutes) : null;
      try {
        await api(`/events/${current}/agenda`, 'POST', data);
        form.reset();
        report(result, `Added “${data.title}” to the agenda.`);
        await load();
      } catch (error) { report(result, error); }
    });
  });
  await load();
}

async function reservationPage(root, { phase }) {
  const [events, participants] = await Promise.all([api('/events'), api('/participants')]);
  root.innerHTML = pageHeader('Participant services', 'Reservations',
    'Preview a quote, pick optional services, and reserve a seat for a participant.') + `
    <div class="split">
      <section class="panel"><h2>New reservation</h2>
        <form id="reserve-form" class="row g-3">
          <div class="col-12">
            <label class="form-label mb-0 w-100">Event
              <select class="form-select" name="eventId">${options(eventOptions(events), events[1]?.id)}</select></label>
            <a class="small" id="booking-agenda" href="#agenda/${events[1]?.id ?? events[0]?.id}">View event agenda</a>
          </div>
          <label class="col-12 form-label mb-0">Participant
            <select class="form-select" name="participantId">${options(participantOptions(participants), 3)}</select></label>
          <fieldset class="col-12">
            <legend class="form-label">Optional services</legend>
            ${[['CERTIFICATE', 'Certificate · €5'], ['CATERING', 'Catering · €10 (on campus only)'],
                ['MATERIALS', 'Printed materials · €3']].map(([value, name]) =>
                `<label class="form-check">
                  <input class="form-check-input" name="addons" type="checkbox" value="${value}">
                  <span class="form-check-label">${esc(name)}</span>
                </label>`).join('')}
          </fieldset>
          <label class="col-12 form-label mb-0">Confirmation channel
            <select class="form-select" name="channel">${options(channels)}</select></label>
          <div class="col-12 d-flex flex-wrap gap-2">
            <button class="btn btn-outline-secondary" type="button" id="quote">Preview price</button>
            <button class="btn btn-primary">Reserve seat</button>
          </div>
        </form><div class="mt-3" id="booking-result"></div><div id="quote-result"></div>
      </section>
      <div>
        <section class="panel mb-3"><h2>Reservation history</h2><div id="booking-list"></div></section>
        <section class="panel"><h2>Register participant</h2>
          <form id="participant-form" class="row g-2">
            <label class="col-sm-6 form-label mb-0">Name<input class="form-control" name="name" maxlength="100" required></label>
            <label class="col-sm-6 form-label mb-0">Category<select class="form-select" name="category">
              ${options([['STUDENT', 'Student'], ['STAFF', 'Staff'], ['GUEST', 'Guest']])}</select></label>
            <label class="col-sm-6 form-label mb-0">Email<input class="form-control" name="email" type="email" maxlength="254" required></label>
            <label class="col-sm-6 form-label mb-0">Phone (+ country code)
              <input class="form-control" name="phone" type="tel" placeholder="+15550100005" required></label>
            <div class="col-12"><button class="btn btn-outline-primary">Register</button></div>
          </form><div class="mt-3" id="participant-result"></div>
        </section>
      </div>
    </div>`;
  const find = id => root.querySelector(`#${id}`);
  const form = find('reserve-form');
  const preview = find('quote-result');
  const result = find('booking-result');
  let version = 0;
  const payload = () => {
    const formData = new FormData(form);
    return { eventId: Number(formData.get('eventId')), participantId: Number(formData.get('participantId')),
      channel: formData.get('channel'), addons: formData.getAll('addons') };
  };
  async function loadHistory() {
    const region = find('booking-list');
    try {
      const history = await api('/reservations');
      region.innerHTML = history.length ? history.map(booking => `
        <div class="list-item">
          <div class="d-flex justify-content-between gap-2"><strong>${esc(booking.eventTitle)}</strong>
            <strong>${esc(euro(booking.total))}</strong></div>
          <div class="subtle small">${esc(booking.participant)} · ${esc(date(booking.bookedAt))} UTC</div>
          <div class="subtle small">${esc(booking.channel)} · ${esc(booking.confirmationReference)}</div>
        </div>`).join('') : empty('No reservations yet.');
    } catch (error) { report(region, error); }
  }
  form.addEventListener('change', () => {
    version++;
    preview.replaceChildren();
    find('booking-agenda').href = `#agenda/${form.elements.eventId.value}`;
  });
  find('participant-form').addEventListener('submit', event => {
    event.preventDefault();
    const registration = event.currentTarget;
    return busy(event.submitter, async () => {
      try {
        const person = await api('/participants', 'POST', Object.fromEntries(new FormData(registration)));
        participants.push(person);
        form.elements.participantId.innerHTML = options(participantOptions(participants), person.id);
        form.dispatchEvent(new Event('change'));
        registration.reset();
        report(find('participant-result'), `Registered ${person.name}.`);
      } catch (error) { report(find('participant-result'), error); }
    });
  });
  find('quote').addEventListener('click', ({ currentTarget }) => busy(currentTarget, async () => {
    const mine = ++version;
    try {
      const quote = await api('/reservations/quote', 'POST', payload());
      if (mine !== version) return;
      preview.innerHTML = `<div class="panel quote-lines">
        <h2>Server quote</h2><dl class="meta mb-0"><dt>Base price</dt><dd>${esc(euro(quote.basePrice))}</dd>
        ${phase >= 3 ? `<dt>Policy</dt><dd>${esc(title(quote.policy))}</dd>
          <dt>Discount</dt><dd>${esc(euro(quote.discount))}</dd>
          <dt>Discounted base</dt><dd>${esc(euro(quote.discountedBase))}</dd>` : ''}
        ${quote.addons.map(line => `<dt>${esc(line.description)}</dt><dd>${esc(euro(line.amount))}</dd>`).join('')}
        <dt>Total</dt><dd><strong>${esc(euro(quote.total))}</strong></dd></dl></div>`;
    } catch (error) { if (mine === version) report(preview, error); }
  }));
  form.addEventListener('submit', event => {
    event.preventDefault();
    return busy(event.submitter, async () => {
      try {
        const booking = await api('/reservations', 'POST', payload());
        report(result, `Reserved for ${booking.participant}. ${booking.channel} receipt: ${booking.confirmationReference}`);
        await loadHistory();
      } catch (error) { report(result, error); }
    });
  });
  await loadHistory();
}
