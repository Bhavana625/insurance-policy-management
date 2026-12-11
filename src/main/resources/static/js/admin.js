API.requireRole('ADMIN');
document.getElementById('userName').textContent = sessionStorage.getItem('name');
document.getElementById('logoutBtn').addEventListener('click', () => API.logout());

function flash(text, ok = true) { showMsg('flash', text, ok); }

async function loadClaims() {
  const status = document.getElementById('claimFilter').value;
  const claims = await API.get('/api/admin/claims' + (status ? `?status=${status}` : ''));
  document.getElementById('claimTable').innerHTML = claims.length === 0
    ? '<p class="empty">No claims in this list.</p>'
    : `<table>
        <thead><tr><th>Claim</th><th>Customer</th><th>Policy</th><th class="num">Amount</th>
          <th>Details</th><th>Status</th><th>Decision</th></tr></thead>
        <tbody>${claims.map(c => `<tr>
          <td>${esc(c.claimNumber)}<br><small>${c.filedDate}</small></td>
          <td>${esc(c.customerEmail)}</td>
          <td>${esc(c.policyName)}<br><small>${esc(c.policyNumber)}</small></td>
          <td class="num">${money(c.amount)}</td>
          <td>${esc(c.description)}</td>
          <td>${badge(c.status)}</td>
          <td>${c.status === 'PENDING' ? `
            <div class="decision">
              <input id="remarks-${c.id}" placeholder="Remarks">
              <button class="btn small" data-claim="${c.id}" data-decision="APPROVED">Approve</button>
              <button class="btn small danger" data-claim="${c.id}" data-decision="REJECTED">Reject</button>
            </div>` : esc(c.remarks)}</td></tr>`).join('')}
        </tbody></table>`;
}

document.getElementById('claimTable').addEventListener('click', async (e) => {
  const btn = e.target.closest('button[data-claim]');
  if (!btn) return;
  const id = btn.dataset.claim;
  try {
    const c = await API.put(`/api/admin/claims/${id}/decision`, {
      status: btn.dataset.decision,
      remarks: document.getElementById(`remarks-${id}`).value
    });
    flash(`Claim ${c.claimNumber} ${c.status.toLowerCase()}.`);
    await loadClaims();
  } catch (err) {
    flash(err.message, false);
  }
});

document.getElementById('claimFilter').addEventListener('change', () => loadClaims().catch(err => flash(err.message, false)));

async function loadPolicies() {
  const policies = await API.get('/api/admin/policies');
  document.getElementById('policyTable').innerHTML = `<table>
      <thead><tr><th>Policy</th><th class="num">Base premium</th><th class="num">Cover</th><th>Status</th><th></th></tr></thead>
      <tbody>${policies.map(p => `<tr>
        <td>${esc(p.name)}<br><small>${esc(p.type)}, ${p.durationYears} yr</small></td>
        <td class="num">${money(p.basePremium)}</td><td class="num">${money(p.coverageAmount)}</td>
        <td>${badge(p.active ? 'ACTIVE' : 'INACTIVE')}</td>
        <td>${p.active ? `<button class="btn small secondary" data-deactivate="${p.id}">Stop selling</button>` : ''}</td>
      </tr>`).join('')}</tbody></table>`;
}

document.getElementById('policyTable').addEventListener('click', async (e) => {
  const btn = e.target.closest('button[data-deactivate]');
  if (!btn || !confirm('Stop selling this policy? Existing customers keep their cover.')) return;
  try {
    await API.del(`/api/admin/policies/${btn.dataset.deactivate}`);
    flash('Policy is no longer for sale.');
    await loadPolicies();
  } catch (err) {
    flash(err.message, false);
  }
});

document.getElementById('policyForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  try {
    const p = await API.post('/api/admin/policies', {
      name: document.getElementById('pName').value,
      type: document.getElementById('pType').value,
      description: document.getElementById('pDescription').value,
      basePremium: Number(document.getElementById('pPremium').value),
      coverageAmount: Number(document.getElementById('pCoverage').value),
      durationYears: Number(document.getElementById('pYears').value)
    });
    e.target.reset();
    showMsg('policyMsg', `${p.name} added.`);
    await loadPolicies();
  } catch (err) {
    showMsg('policyMsg', err.message, false);
  }
});

Promise.all([loadClaims(), loadPolicies()]).catch(err => flash(err.message, false));
