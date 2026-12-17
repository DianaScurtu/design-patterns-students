import { api, badge, busy, date, empty, esc, options, pageHeader, report, title } from './shared.js';

const behavioral = [
  {
    code: 'A3-ST', name: 'Strategy', category: 'Behavioral',
    problem: 'Published prices stay the same while discount policies change.',
    intent: 'Choose one interchangeable calculation for the request.',
    use: 'The quote picks one policy based on participant category and days before the event.',
    roles: 'Pricing context, strategy contract, policy implementations, selector.',
    uml: 'PricingService --> StrategySelector --> PricingStrategy\nPricingStrategy <|.. ConcretePolicy',
    interaction: 'The chosen policy produces the base amount that A2 decorators wrap.',
    source: 'patterns/behavioral/strategy/PricingStrategy.java',
    mistake: 'Apply every eligible discount or discount the entire decorated total.',
    skip: 'There is only one price calculation and no distinct policy.',
    related: 'Decorator, Facade', route: 'reservations'
  },
  {
    code: 'A3-OB', name: 'Observer', category: 'Behavioral',
    problem: 'The event editor should not know which people or channels receive announcements.',
    intent: 'Publish changes to dynamically registered observers.',
    use: 'Subscribers receive local delivery records after real edits and cancellations.',
    roles: 'Event subject, observer contract, registered subscriber callbacks.',
    uml: 'EventChanges --> EventSubject\nEventSubject --> EventObserver[*]\nEventObserver --> NotificationPort',
    interaction: 'Callbacks hand off channel translation to A2 notification adapters.',
    source: 'patterns/behavioral/observer/EventSubject.java',
    mistake: 'Calling a fixed list of providers without checking who subscribed.',
    skip: 'There is one required recipient with no signup or opt-out.',
    related: 'Adapter', route: 'notifications/2'
  },
  {
    code: 'A3-CR', name: 'Chain of Responsibility', category: 'Behavioral',
    problem: 'A rejected reservation should stop before later checks, pricing, or writes.',
    intent: 'Compose independent handlers that can reject or pass work onward.',
    use: 'Five ordered checks validate event status, participant, duplicates, capacity, and add-ons.',
    roles: 'Reservation context, handler contract, five ordered handlers, facade client.',
    uml: 'Facade --> Validation\nValidation --> Handler --> Handler : on success',
    interaction: 'The facade runs the chain under the event lock before quoting or recording a reservation.',
    source: 'patterns/behavioral/chain/ReservationCheck.java',
    mistake: 'Run the rest of the handlers after rejection or enforce ordering in the controller.',
    skip: 'There is one stable check that cannot gain independent steps.',
    related: 'Facade', route: 'reservations'
  }
];

export function register(pages, patterns) {
  pages.set('notifications', ['Notifications', 'bell', notificationPage]);
  patterns.push(...behavioral);
}

async function notificationPage(root, { id }) {
  const [events, participants] = await Promise.all([api('/events'), api('/participants')]);
  root.innerHTML = pageHeader('Event communications', 'Notifications',
    'Manage subscriptions, publish an event change, and inspect simulated email and SMS deliveries.') + `
    <section class="panel mb-3">
      <label class="form-label mb-0 w-100">Event edition<select class="form-select" id="notice-event">
        ${options(events.map(event => [event.id, event.title]), id ?? events[1]?.id)}</select></label>
    </section>
    <div class="split">
      <div>
        <section class="panel mb-3"><h2>Subscriptions</h2>
          <form class="row g-2 align-items-end" id="subscribe-form">
            <label class="col-sm form-label mb-0">Participant<select class="form-select" name="participantId">
              ${options(participants.map(person => [person.id, person.name]), 3)}</select></label>
            <label class="col-sm form-label mb-0">Channel<select class="form-select" name="channel">
              ${options([['EMAIL', 'Email'], ['SMS', 'SMS']])}</select></label>
            <div class="col-sm-auto"><button class="btn btn-primary">Subscribe</button></div>
          </form><div class="mt-3" id="subscribe-result"></div><div id="subscriber-list"></div>
        </section>
        <section class="panel"><div class="d-flex justify-content-between gap-2"><h2>Publish an event change</h2>
          <span id="event-state"></span></div>
          <p class="subtle small">Leave a field blank to keep its current value. Dates are in UTC.</p>
          <form class="row g-3" id="revise-form">
            <label class="col-12 form-label mb-0">New title<input class="form-control" name="title" maxlength="120"></label>
            <label class="col-12 form-label mb-0">New location<input class="form-control" name="location" maxlength="150"></label>
            <label class="col-12 form-label mb-0">New start time<input class="form-control" type="datetime-local" name="startsAt"></label>
            <label class="col-12 form-label mb-0">New description
              <textarea class="form-control" rows="2" name="description" maxlength="1000"></textarea></label>
            <div class="d-flex flex-wrap gap-2"><button class="btn btn-primary">Publish change</button>
              <button class="btn btn-outline-danger" id="cancel-event" type="button">Cancel edition</button></div>
          </form><div class="mt-3" id="change-result"></div>
        </section>
      </div>
      <section class="panel"><h2>Delivery centre</h2>
        <label class="form-check">
          <input class="form-check-input" type="checkbox" id="all-deliveries">
          <span class="form-check-label">Show deliveries for all events</span>
        </label>
        <div class="mt-3" id="delivery-list"></div>
      </section>
    </div>`;
  const find = id => root.querySelector(`#${id}`);
  const select = find('notice-event');
  const subscribe = find('subscribe-form');
  const revise = find('revise-form');
  const subscribeResult = find('subscribe-result');
  const changeResult = find('change-result');
  let deliveryVersion = 0;
  let eventVersion = 0;

  async function loadDeliveries() {
    const request = ++deliveryVersion;
    const region = find('delivery-list');
    const query = find('all-deliveries').checked ? '' : `?eventId=${select.value}`;
    try {
      const messages = await api(`/notifications${query}`);
      if (request !== deliveryVersion) return;
      region.innerHTML = messages.length ? messages.map(message => `<article class="list-item">
        <div class="d-flex justify-content-between gap-2"><strong>${esc(message.subject)}</strong>${badge(message.channel)}</div>
        <div class="subtle small">${esc(message.recipient)} · ${esc(date(message.sentAt))} UTC</div>
        <p class="mb-1 mt-2">${esc(message.message)}</p><span class="small subtle">${esc(message.reference)}</span>
      </article>`).join('') : empty('No deliveries yet.');
    } catch (error) { if (request === deliveryVersion) report(region, error); }
  }

  async function loadEdition() {
    const version = ++eventVersion;
    const edition = select.value;
    const region = find('subscriber-list');
    try {
      const [event, subscriptions] = await Promise.all([
        api(`/events/${edition}`), api(`/events/${edition}/subscriptions`)
      ]);
      if (version !== eventVersion) return;
      select.selectedOptions[0].textContent = event.title;
      find('event-state').innerHTML = badge(title(event.status), event.status === 'CANCELLED' ? 'badge-wait' : '');
      revise.querySelector('button').disabled = event.status === 'CANCELLED';
      find('cancel-event').disabled = event.status === 'CANCELLED';
      region.innerHTML = subscriptions.length ? subscriptions.map(item => `<div class="list-item d-flex gap-2 justify-content-between align-items-center">
        <div><strong>${esc(item.participant)}</strong> ${badge(item.channel)}</div>
        <button type="button" class="btn btn-sm btn-outline-secondary" data-person="${item.participantId}"
          data-channel="${esc(item.channel)}" aria-label="Unsubscribe ${esc(item.participant)} from ${esc(item.channel)}">Unsubscribe</button>
      </div>`).join('') : empty('This edition has no subscribers.');
      region.querySelectorAll('[data-person]').forEach(button => button.addEventListener('click', () =>
        busy(button, async () => {
          const params = new URLSearchParams({ participantId: button.dataset.person, channel: button.dataset.channel });
          try {
            await api(`/events/${edition}/subscriptions?${params}`, 'DELETE');
            report(subscribeResult, 'Subscription removed.');
            await loadEdition();
          } catch (error) { report(subscribeResult, error); }
        })));
    } catch (error) { if (version === eventVersion) report(region, error); }
  }

  select.addEventListener('change', () => {
    subscribeResult.replaceChildren();
    changeResult.replaceChildren();
    revise.reset();
    loadEdition();
    loadDeliveries();
  });
  find('all-deliveries').addEventListener('change', loadDeliveries);
  subscribe.addEventListener('submit', event => {
    event.preventDefault();
    return busy(event.submitter, async () => {
      const { participantId, channel } = Object.fromEntries(new FormData(subscribe));
      try {
        await api(`/events/${select.value}/subscriptions`, 'POST', { participantId: Number(participantId), channel });
        report(subscribeResult, 'Subscription saved.');
        await loadEdition();
      } catch (error) { report(subscribeResult, error); }
    });
  });
  revise.addEventListener('submit', event => {
    event.preventDefault();
    return busy(event.submitter, async () => {
      const data = Object.fromEntries([...new FormData(revise)].filter(([, value]) => value.trim()));
      if (!Object.keys(data).length) { report(changeResult, 'Enter a change first.', 'warning'); return; }
      try {
        const change = await api(`/events/${select.value}`, 'PATCH', data);
        report(changeResult, `Update processed. Local deliveries: ${change.notificationsSent}.`);
        revise.reset();
        await Promise.all([loadEdition(), loadDeliveries()]);
      } catch (error) { report(changeResult, error); }
    });
  });
  find('cancel-event').addEventListener('click', ({ currentTarget }) => {
    if (!window.confirm('Cancel this edition? Subscribers will be notified.')) return;
    const action = busy(currentTarget, async () => {
      try {
        const change = await api(`/events/${select.value}/cancel`, 'POST');
        report(changeResult, `Edition cancelled. Local deliveries: ${change.notificationsSent}.`);
      } catch (error) { report(changeResult, error); }
    });
    return action.then(() => Promise.all([loadEdition(), loadDeliveries()]));
  });
  await Promise.all([loadEdition(), loadDeliveries()]);
}
