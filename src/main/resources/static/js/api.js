// Small helper around fetch() that adds the HTTP Basic login header
const API = {
  async request(path, options = {}) {
    const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
    const auth = sessionStorage.getItem('auth');
    if (auth) headers['Authorization'] = 'Basic ' + auth;

    const res = await fetch(path, { ...options, headers });
    const text = await res.text();
    const data = text ? JSON.parse(text) : null;

    if (!res.ok) {
      const fieldErrors = data && data.fieldErrors ? Object.values(data.fieldErrors).join('. ') : '';
      throw new Error(fieldErrors || (data && data.message) || `Request failed (${res.status})`);
    }
    return data;
  },
  get(path) { return this.request(path); },
  post(path, body) { return this.request(path, { method: 'POST', body: JSON.stringify(body) }); },
  put(path, body) { return this.request(path, { method: 'PUT', body: JSON.stringify(body) }); },
  del(path) { return this.request(path, { method: 'DELETE' }); },

  async login(email, password) {
    sessionStorage.setItem('auth', btoa(email.trim().toLowerCase() + ':' + password));
    try {
      const user = await this.get('/api/auth/me');
      sessionStorage.setItem('role', user.role);
      sessionStorage.setItem('name', user.fullName);
      return user;
    } catch (err) {
      sessionStorage.clear();
      throw err;
    }
  },
  logout() {
    sessionStorage.clear();
    location.href = '/';
  },
  requireRole(role) {
    if (sessionStorage.getItem('role') !== role) location.href = '/';
  }
};

function esc(value) {
  return String(value ?? '').replace(/[&<>"']/g, c =>
    ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}

function money(value) {
  return '₹' + Number(value).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function showMsg(id, text, ok = true) {
  const el = document.getElementById(id);
  el.textContent = text;
  el.className = 'msg ' + (ok ? 'ok' : 'error');
}

function badge(status) {
  return `<span class="badge ${esc(status)}">${esc(status.charAt(0) + status.slice(1).toLowerCase())}</span>`;
}

function policyCard(p, actionsHtml = '') {
  return `
    <article class="policy-card">
      <span class="badge type">${esc(p.type.charAt(0) + p.type.slice(1).toLowerCase())}</span>
      <h3>${esc(p.name)}</h3>
      <p>${esc(p.description)}</p>
      <div class="stamp">${money(p.coverageAmount)}<small>cover for ${p.durationYears} year${p.durationYears > 1 ? 's' : ''}</small></div>
      ${actionsHtml}
    </article>`;
}
