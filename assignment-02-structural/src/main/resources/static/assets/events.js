import { api, badge, busy, date, empty, esc, euro, options, pageHeader, report, title } from './shared.js';

const types = [['WORKSHOP', 'Workshop'], ['CONFERENCE', 'Conference'], ['HACKATHON', 'Hackathon']];
const formats = [['ONLINE', 'Online'], ['PHYSICAL', 'On campus']];
const resourceList = resources => `<dl class="meta mb-1">
  <dt>Venue</dt><dd>${esc(resources.venue.label)}</dd>
  <dt>Attendance</dt><dd>${esc(resources.attendance.label)}</dd>
  <dt>Materials</dt><dd>${esc(resources.materials.label)}</dd></dl>`;

export async function eventsPage(root, { phase, id }) {
  root.innerHTML = pageHeader('Event administration', 'Events',
    'Search past editions, inspect resources, and configure the next campus event.') + `
  <div id="edition-result"></div>
  <div class="split">
    <div>
      <section class="panel mb-3"><h2>Event catalogue</h2>
        <form id="filters" class="row g-2 mb-3">
          <label class="col-12 form-label mb-0">Search by title or organizer
            <input class="form-control" name="q" placeholder="e.g. architecture"></label>
          <label class="col-sm form-label mb-0">Type
            <select class="form-select" name="type">${options([['', 'All types'], ...types])}</select></label>
          <label class="col-sm form-label mb-0">Format
            <select class="form-select" name="format">${options([['', 'All formats'], ...formats])}</select></label>
          <div class="col-sm-auto align-self-end"><button class="btn btn-outline-secondary">Search</button></div>
        </form>
        <div id="event-list" class="table-responsive"></div>
      </section>
      <section class="panel" id="event-detail" aria-live="polite">
        <h2>Edition details</h2>${empty('Select an event from the catalogue.')}
      </section>
    </div>
    <section class="panel">
      <h2>Create event</h2>
      <form id="event-form" class="row g-3">
        <label class="col-12 form-label mb-0">Title<input class="form-control" name="title" required maxlength="120"></label>
        <label class="col-12 form-label mb-0">Organizer<input class="form-control" name="organizer" required maxlength="100"></label>
        <label class="col-sm-6 form-label mb-0">Event type
          <select class="form-select" name="type">${options(types)}</select></label>
        <label class="col-sm-6 form-label mb-0">Delivery format
          <select class="form-select" name="format">${options(formats)}</select></label>
        <div class="col-12"><button class="btn btn-sm btn-outline-secondary" type="button" id="inspect-resources">
          Inspect format resources</button><div class="mt-2 small" id="resources-result"></div></div>
        <label class="col-sm-8 form-label mb-0">Starts (UTC)
          <input class="form-control" type="datetime-local" name="startsAt" required></label>
        <label class="col-sm-4 form-label mb-0">Capacity
          <input class="form-control" type="number" min="1" max="10000" name="capacity" required value="30"></label>
        <label class="col-sm-5 form-label mb-0">Base price (€)
          <input class="form-control" type="number" min="0" max="99999999.99" step="0.01" name="basePrice" placeholder="0.00"></label>
        <label class="col-sm-7 form-label mb-0">Location (optional)
          <input class="form-control" name="location" maxlength="150"></label>
        <label class="col-12 form-label mb-0">Description (optional)
          <textarea class="form-control" rows="2" name="description" maxlength="1000"></textarea></label>
        <label class="col-12 form-label mb-0">Tags (comma-separated, optional)
          <input class="form-control" name="tags" maxlength="270" placeholder="Java, Hands-on"></label>
        <div class="col-12"><button class="btn btn-primary">Create event</button></div>
      </form><div class="mt-3" id="create-result"></div>
    </section>
  </div>`;
  const find = id => root.querySelector(`#${id}`);
  const filters = find('filters');
  const detail = find('event-detail');
  const result = find('edition-result');
  const form = find('event-form');
  let latestDetail = 0;

  async function loadDetail(eventId) {
    const request = ++latestDetail;
    try {
      const event = await api(`/events/${eventId}`);
      if (request !== latestDetail) return;
      detail.innerHTML = `<div class="d-flex flex-wrap gap-2 justify-content-between">
        <h2>${esc(event.title)}</h2>${badge(title(event.status), event.status === 'CANCELLED' ? 'badge-wait' : '')}</div>
        <p class="subtle">${esc(event.description || 'No description provided.')}</p>
        <dl class="meta">
          <dt>Organizer</dt><dd>${esc(event.organizer)}</dd><dt>Program</dt><dd>${esc(event.track)}</dd>
          <dt>Start</dt><dd>${esc(date(event.startsAt))} UTC</dd><dt>Location</dt><dd>${esc(event.location)}</dd>
          <dt>Seats</dt><dd>${event.capacity}</dd><dt>Base price</dt><dd>${esc(euro(event.basePrice))}</dd>
        </dl>${resourceList(event.resources)}
        <p class="mt-3">${event.tags.map(tag => badge(tag)).join(' ')}</p>
        <div class="d-flex flex-wrap gap-2 align-items-center">
          <button class="btn btn-sm btn-outline-primary" type="button" id="duplicate">Duplicate edition</button>
          ${phase >= 2 ? `<a class="btn btn-sm btn-outline-secondary" href="#agenda/${event.id}">View agenda</a>` : ''}
          ${phase >= 3 ? `<a class="btn btn-sm btn-outline-secondary" href="#notifications/${event.id}">Event changes</a>` : ''}
        </div>`;
      find('duplicate').addEventListener('click', ({ currentTarget }) => busy(currentTarget, async () => {
        try {
          const copy = await api(`/events/${event.id}/duplicate`, 'POST', {});
          report(result, `Created “${copy.title}” as a new edition.`);
          await loadList();
          await loadDetail(copy.id);
        } catch (error) { report(result, error); }
      }));
    } catch (error) { if (request === latestDetail) report(detail, error); }
  }

  async function loadList() {
    const params = new URLSearchParams();
    for (const [key, value] of new FormData(filters)) if (value) params.set(key, value);
    const region = find('event-list');
    try {
      const events = await api(`/events?${params}`);
      region.innerHTML = events.length ? `<table class="table align-middle mb-0">
        <thead><tr><th scope="col">Edition</th><th scope="col">Format</th><th scope="col">Base price</th></tr></thead>
        <tbody>${events.map(event => `<tr><td>
          <button type="button" class="btn btn-link p-0 text-start fw-semibold" data-event="${event.id}">${esc(event.title)}</button>
          <div class="subtle small">${esc(title(event.type))} · ${esc(date(event.startsAt))} UTC</div></td>
          <td>${badge(event.format === 'ONLINE' ? 'Online' : 'On campus')}</td><td>${esc(euro(event.basePrice))}</td></tr>
        `).join('')}</tbody></table>` : empty('No events match these filters.');
      region.querySelectorAll('[data-event]').forEach(button =>
        button.addEventListener('click', () => loadDetail(button.dataset.event)));
    } catch (error) { report(region, error); }
  }

  filters.addEventListener('submit', event => {
    event.preventDefault();
    return busy(event.submitter, loadList);
  });
  form.elements.format.addEventListener('change', () => find('resources-result').replaceChildren());
  find('inspect-resources').addEventListener('click', ({ currentTarget }) => busy(currentTarget, async () => {
    const region = find('resources-result');
    const format = form.elements.format.value;
    try {
      const resources = await api(`/events/resources?format=${format}`);
      if (format === form.elements.format.value) region.innerHTML = resourceList(resources);
    } catch (error) { if (format === form.elements.format.value) report(region, error); }
  }));
  form.addEventListener('submit', event => {
    event.preventDefault();
    return busy(event.submitter, async () => {
      const data = Object.fromEntries(new FormData(form));
      data.capacity = Number(data.capacity);
      data.basePrice = data.basePrice ? Number(data.basePrice) : null;
      data.tags = data.tags.split(',').map(tag => tag.trim()).filter(Boolean);
      try {
        const created = await api('/events', 'POST', data);
        report(find('create-result'), `Created “${created.title}”.`);
        form.reset();
        find('resources-result').replaceChildren();
        await loadList();
        await loadDetail(created.id);
      } catch (error) { report(find('create-result'), error); }
    });
  });
  await loadList();
  if (id) await loadDetail(id);
}
