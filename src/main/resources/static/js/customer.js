API.requireRole('CUSTOMER');
document.getElementById('userName').textContent = sessionStorage.getItem('name');
document.getElementById('logoutBtn').addEventListener('click', () => API.logout());

function flash(text, ok = true) { showMsg('flash', text, ok); }

async function loadPolicies() {
  const policies = await API.get('/api/policies');
  document.getElementById('policyList').innerHTML = policies.map(p => policyCard(p, `
      <div class="quote" id="quote-${p.id}"></div>
      <div class="actions">
        <button class="btn secondary" data-quote="${p.id}">See my premium</button>
        <button class="btn" data-buy="${p.id}" data-name="${esc(p.name)}">Buy policy</button>
      </div>`)).join('');
}

document.getElementById('policyList').addEventListener('click', async (e) => {
  const btn = e.target.closest('button');
  if (!btn) return;
  try {
    if (btn.dataset.quote) {
      const q = await API.get(`/api/subscriptions/quote/${btn.dataset.quote}`);
      document.getElementById(`quote-${q.policyId}`).textContent =
        `Your premium: ${money(q.premium)} a year (age ${q.age})`;
    } else if (btn.dataset.buy) {
      if (!confirm(`Buy ${btn.dataset.name}?`)) return;
      const s = await API.post('/api/subscriptions', { policyId: Number(btn.dataset.buy) });
      flash(`Bought ${s.policyName}. Your policy number is ${s.policyNumber}.`);
      await loadSubscriptions();
    }
  } catch (err) {
    flash(err.message, false);
  }
});

async function loadSubscriptions() {
  const subs = await API.get('/api/subscriptions');
  const table = document.getElementById('subscriptionTable');
  table.innerHTML = subs.length === 0
    ? '<p class="empty">You have no policies yet. Pick one above to get covered.</p>'
    : `<table>
        <thead><tr><th>Policy number</th><th>Policy</th><th class="num">Premium / year</th>
          <th class="num">Cover</th><th>Valid</th><th>Status</th></tr></thead>
        <tbody>${subs.map(s => `<tr>
          <td>${esc(s.policyNumber)}</td><td>${esc(s.policyName)}</td>
          <td class="num">${money(s.premium)}</td><td class="num">${money(s.coverageAmount)}</td>
          <td>${s.startDate} to ${s.endDate}</td><td>${badge(s.status)}</td></tr>`).join('')}
        </tbody></table>`;

  const active = subs.filter(s => s.status === 'ACTIVE');
  document.getElementById('claimPolicy').innerHTML = active.length === 0
    ? '<option value="">Buy a policy first</option>'
    : active.map(s => `<option value="${s.id}">${esc(s.policyName)} (${esc(s.policyNumber)})</option>`).join('');
}

async function loadClaims() {
  const claims = await API.get('/api/claims');
  document.getElementById('claimTable').innerHTML = claims.length === 0
    ? '<p class="empty">No claims filed.</p>'
    : `<table>
        <thead><tr><th>Claim</th><th>Policy</th><th class="num">Amount</th><th>Status</th><th>Remarks</th></tr></thead>
        <tbody>${claims.map(c => `<tr>
          <td>${esc(c.claimNumber)}<br><small>${c.filedDate}</small></td><td>${esc(c.policyName)}</td>
          <td class="num">${money(c.amount)}</td><td>${badge(c.status)}</td><td>${esc(c.remarks)}</td></tr>`).join('')}
        </tbody></table>`;
}

document.getElementById('claimForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  try {
    const c = await API.post('/api/claims', {
      subscriptionId: Number(document.getElementById('claimPolicy').value),
      amount: Number(document.getElementById('claimAmount').value),
      description: document.getElementById('claimDescription').value
    });
    e.target.reset();
    showMsg('claimMsg', `Claim ${c.claimNumber} filed. We'll review it soon.`);
    await Promise.all([loadClaims(), loadSubscriptions()]);
  } catch (err) {
    showMsg('claimMsg', err.message, false);
  }
});

Promise.all([loadPolicies(), loadSubscriptions(), loadClaims()]).catch(err => flash(err.message, false));
