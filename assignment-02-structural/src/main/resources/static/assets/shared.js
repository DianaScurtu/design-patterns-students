export const esc = value => String(value ?? '').replace(/[&<>"']/g, char => ({
  '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
})[char]);
export const title = value => String(value ?? '').toLowerCase().replaceAll('_', ' ')
  .replace(/^\w/, first => first.toUpperCase());
export const euro = value => new Intl.NumberFormat('en-IE', { style: 'currency', currency: 'EUR' }).format(value);
export const date = value => new Intl.DateTimeFormat('en-GB', {
  dateStyle: 'medium', timeStyle: 'short', timeZone: 'UTC'
}).format(new Date(value.endsWith('Z') || /[+-]\d\d:\d\d$/.test(value) ? value : `${value}Z`));
export const options = (values, chosen) => values.map(([value, name]) =>
  `<option value="${esc(value)}"${String(chosen) === String(value) ? ' selected' : ''}>${esc(name)}</option>`
).join('');
export const icon = name => `<i class="bi bi-${name}" aria-hidden="true"></i>`;
export const badge = (text, kind = '') => `<span class="badge-soft ${kind}">${esc(text)}</span>`;
export const pageHeader = (section, heading, desc) => `<header class="page-header">
  <span class="eyebrow">${esc(section)}</span><h1>${esc(heading)}</h1><p>${esc(desc)}</p>
</header>`;
export const empty = text => `<p class="subtle mb-0">${esc(text)}</p>`;

export async function api(path, method = 'GET', data) {
  const response = await fetch(`/api${path}`, {
    method, headers: data === undefined ? {} : { 'Content-Type': 'application/json' },
    body: data === undefined ? undefined : JSON.stringify(data)
  });
  if (response.status === 204) return null;
  const json = await response.json().catch(() => null);
  if (!response.ok) {
    const error = new Error(json?.message ?? `Request failed (${response.status}).`);
    error.status = response.status;
    error.fields = json?.fields ?? {};
    throw error;
  }
  if (json === null) throw new Error('The server did not return data.');
  return json;
}

export function report(region, result, variant = 'success') {
  const error = result instanceof Error;
  const tone = error ? (result.status === 501 ? 'warning' : 'danger') : variant;
  const fields = error ? Object.entries(result.fields ?? {}) : [];
  region.innerHTML = `<div role="${error ? 'alert' : 'status'}" class="alert alert-${tone}">
    ${esc(error ? result.message : result)}
    ${fields.length ? `<ul class="mb-0 mt-1">${fields.map(([field, detail]) =>
      `<li>${esc(field)}: ${esc(detail)}</li>`).join('')}</ul>` : ''}
  </div>`;
}

export async function busy(button, callback) {
  if (button) button.disabled = true;
  try { await callback(); } finally { if (button) button.disabled = false; }
}
