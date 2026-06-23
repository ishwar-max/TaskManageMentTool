/* auth.js — drives index.html (login / register / forgot password) */

(function(){

  // Already have a usable session? Skip straight to the dashboard.
  if(isTokenUsable(getToken())){
    location.href = 'dashboard.html';
    return;
  }

  const tabs = document.querySelectorAll('.auth-tabs button, [data-tab]');
  const panels = document.querySelectorAll('.auth-panel');

  function showTab(name){
    document.querySelectorAll('.auth-tabs button').forEach(b =>
      b.classList.toggle('active', b.dataset.tab === name));
    panels.forEach(p => p.classList.toggle('active', p.id === 'panel-' + name));
  }

  tabs.forEach(t => t.addEventListener('click', () => showTab(t.dataset.tab)));

  // Flash message left behind by a redirect (e.g. session expiry, reset success).
  const flash = sessionStorage.getItem('tmt_flash');
  if(flash){
    const box = document.getElementById('flashAlert');
    box.textContent = flash;
    box.classList.add('show');
    sessionStorage.removeItem('tmt_flash');
  }

  // Mobile-only disclosure for the role legend.
  const legendToggle = document.getElementById('legendToggle');
  const legend = document.getElementById('roleLegend');
  legendToggle.addEventListener('click', () => {
    const open = legend.classList.toggle('open');
    legendToggle.textContent = open ? 'Hide role permissions ▴' : 'Show role permissions ▾';
  });

  function setBusy(btn, busy, label){
    btn.disabled = busy;
    btn.innerHTML = busy ? '<span class="spinner"></span>' : label;
  }

  function showError(elId, msg){
    const el = document.getElementById(elId);
    el.textContent = msg;
    el.classList.add('show');
  }
  function hideError(elId){
    document.getElementById(elId).classList.remove('show');
  }

  // ---- Login ----
  document.getElementById('loginForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    hideError('loginError');
    const email = document.getElementById('loginEmail').value.trim();
    const password = document.getElementById('loginPassword').value;
    const btn = document.getElementById('loginBtn');

    setBusy(btn, true, 'Log in');
    const res = await api.login(email, password);
    setBusy(btn, false, 'Log in');

    if(res.networkError){
      showError('loginError', "Can't reach the server. Is it running on localhost:8080?");
      return;
    }
    if(!res.ok || !res.data){
      showError('loginError', 'Incorrect email or password.');
      return;
    }
    // Login returns the raw JWT as plain text.
    setToken(typeof res.data === 'string' ? res.data : res.data.token);
    location.href = 'dashboard.html';
  });

  // ---- Register ----
  document.getElementById('registerForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    hideError('registerError');
    const userName = document.getElementById('regName').value.trim();
    const userOfficialEmail = document.getElementById('regEmail').value.trim();
    const password = document.getElementById('regPassword').value;
    const role = document.getElementById('regRole').value;
    const btn = document.getElementById('registerBtn');

    setBusy(btn, true, 'Create account');
    const res = await api.register(userName, userOfficialEmail, password, role);
    setBusy(btn, false, 'Create account');

    if(res.networkError){
      showError('registerError', "Can't reach the server. Is it running on localhost:8080?");
      return;
    }
    if(!res.ok || !res.data || !res.data.token){
      showError('registerError', 'Could not create that account — the email may already be registered.');
      return;
    }
    setToken(res.data.token);
    location.href = 'dashboard.html';
  });

  // ---- Forgot password ----
  document.getElementById('forgotForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    hideError('forgotError');
    document.getElementById('forgotSuccess').classList.remove('show');
    const email = document.getElementById('forgotEmail').value.trim();
    const btn = document.getElementById('forgotBtn');

    setBusy(btn, true, 'Send reset link');
    const res = await api.forgotPassword(email);
    setBusy(btn, false, 'Send reset link');

    if(res.networkError){
      showError('forgotError', "Can't reach the server. Is it running on localhost:8080?");
      return;
    }
    if(!res.ok){
      showError('forgotError', "We couldn't find an account with that email.");
      return;
    }
    const successBox = document.getElementById('forgotSuccess');
    successBox.textContent = 'Reset link sent — check that inbox.';
    successBox.classList.add('show');
  });

})();
