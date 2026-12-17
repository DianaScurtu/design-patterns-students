import { api, badge, date, empty, esc, icon, report } from './shared.js';
import { eventsPage } from './events.js';
import { explorerPage, creational } from './explorer.js';

const workspace = document.querySelector('#workspace');
const navigation = document.querySelector('#nav-links');
const toggle = document.querySelector('#nav-toggle');
const compact = matchMedia('(max-width: 710px)');
const phases = ['Creational', 'Structural', 'Behavioral'];
const patterns = [...creational];
const pages = new Map([
  ['dashboard', ['Dashboard', 'grid-1x2', dashboardPage]],
  ['events', ['Events', 'calendar-event', eventsPage]]
]);
let activePhase;

function sidebar(collapsed) {
  document.body.classList.toggle('nav-collapsed', collapsed);
  toggle.setAttribute('aria-expanded', String(!collapsed));
}
sidebar(compact.matches);
toggle.addEventListener('click', () => sidebar(!document.body.classList.contains('nav-collapsed')));
compact.addEventListener('change', event => sidebar(event.matches));
navigation.addEventListener('click', event => {
  if (event.target.closest('a') && compact.matches) sidebar(true);
});

async function dashboardPage(root) {
  const data = await api('/dashboard');
  root.innerHTML = `<header class="page-header welcome">
    <span class="eyebrow">Campus operations</span>
    <h1>University events, in one place.</h1>
    <p>Plan the program, configure delivery, and explore the patterns behind the workflow.</p>
    <div class="d-flex flex-wrap gap-2">
      <a class="btn btn-primary" href="#events">${icon('calendar-event')} Manage events</a>
      <a class="btn btn-outline-secondary" href="#explorer">${icon('diagram-3')} Explore patterns</a>
    </div>
  </header>
  <section class="tiles mb-4" aria-label="Workspace metrics">${data.metrics.map(metric => `
    <article class="stat"><div class="eyebrow">${esc(metric.label)}</div><strong>${esc(metric.value)}</strong></article>
  `).join('')}</section>
  <section class="panel"><div class="d-flex justify-content-between gap-2"><h2>Recent event editions</h2>
    <a href="#events">All events</a></div>
    ${data.recentEvents.length ? data.recentEvents.map(event => `
      <div class="list-item d-flex gap-2 justify-content-between align-items-center">
        <div><a class="fw-semibold" href="#events/${event.id}">${esc(event.title)}</a>
          <div class="subtle small">${esc(date(event.startsAt))} UTC · ${esc(event.organizer)}</div></div>
        ${badge(event.format === 'ONLINE' ? 'Online' : 'On campus')}
      </div>`).join('') : empty('No events yet.')}
  </section>`;
}

async function route() {
  const [name, id] = location.hash.slice(1).split('/');
  if (name === 'workspace') return;
  const key = pages.has(name) ? name : 'dashboard';
  const [label, , render] = pages.get(key);
  navigation.querySelectorAll('a').forEach(link => {
    if (link.hash === `#${key}`) link.setAttribute('aria-current', 'page');
    else link.removeAttribute('aria-current');
  });
  document.title = `${label} · CampusHub`;
  const page = document.createElement('div');
  page.innerHTML = '<p role="status">Loading…</p>';
  workspace.replaceChildren(page);
  workspace.focus({ preventScroll: true });
  try {
    await render(page, { phase: activePhase, id: /^\d+$/.test(id ?? '') ? Number(id) : null, patterns });
  } catch (error) { report(page, error); }
}

try {
  activePhase = (await api('/dashboard')).phase;
  for (let phase = 2; phase <= activePhase; phase++) {
    const module = await import(`./phase-${phase}.js`);
    module.register(pages, patterns);
  }
  pages.set('explorer', ['Design Patterns Explorer', 'diagram-3', explorerPage]);
  navigation.innerHTML = [...pages].map(([key, [label, symbol]]) =>
    `<a href="#${key}">${icon(symbol)} ${esc(label)}</a>`).join('');
  document.querySelector('#phase').innerHTML = `Course progress
    <strong>Assignment ${activePhase} of 3 · ${phases[activePhase - 1]}</strong>
    <progress value="${activePhase}" max="3" aria-label="Course progress"></progress>`;
  window.addEventListener('hashchange', route);
  await route();
} catch (error) { report(workspace, error); }
