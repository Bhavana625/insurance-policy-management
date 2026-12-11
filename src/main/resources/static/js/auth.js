document.getElementById('loginForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  try {
    const user = await API.login(
      document.getElementById('loginEmail').value,
      document.getElementById('loginPassword').value);
    location.href = user.role === 'ADMIN' ? '/admin.html' : '/customer.html';
  } catch (err) {
    showMsg('loginMsg', err.message, false);
  }
});

document.getElementById('registerForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  try {
    await API.post('/api/auth/register', {
      fullName: document.getElementById('regName').value,
      email: document.getElementById('regEmail').value,
      password: document.getElementById('regPassword').value,
      age: Number(document.getElementById('regAge').value)
    });
    e.target.reset();
    showMsg('registerMsg', 'Account created. Log in to buy a policy.');
  } catch (err) {
    showMsg('registerMsg', err.message, false);
  }
});

(async () => {
  try {
    const policies = await API.get('/api/policies');
    document.getElementById('policyList').innerHTML = policies.map(p => policyCard(p)).join('');
  } catch (err) {
    document.getElementById('policyList').innerHTML = `<p class="empty">Could not load policies: ${esc(err.message)}</p>`;
  }
})();
