/* dashboard.js — drives dashboard.html */

(function(){

  const token = getToken();
  if(!isTokenUsable(token)){
    sessionStorage.setItem('tmt_flash', 'Please log in to continue.');
    location.href = 'index.html';
    return;
  }

  const claims = decodeJwt(token);
  const email = claims.sub || 'unknown';

  document.getElementById('userEmail').textContent = email;
  document.getElementById('userAvatar').textContent = email.charAt(0).toUpperCase();
  document.getElementById('ovEmail').textContent = email;
  document.getElementById('greeting').textContent = 'Welcome back, ' + email.split('@')[0];

  // -------------------------------------------------------------
  // Navigation between views
  // -------------------------------------------------------------
  const titles = {
    overview: 'Overview',
    profile: 'My profile',
    directory: 'Team directory',
    email: 'Send email',
  };

  function goToView(name){
    document.querySelectorAll('.view').forEach(v => v.classList.toggle('active', v.id === 'view-' + name));
    document.querySelectorAll('.nav-item[data-view]').forEach(b => b.classList.toggle('active', b.dataset.view === name));
    document.getElementById('pageTitle').textContent = titles[name] || name;
    closeDrawer();

    if(name === 'profile') loadProfile();
    if(name === 'directory') loadDirectory();
  }

  document.querySelectorAll('[data-view]').forEach(el => {
    el.addEventListener('click', (e) => { e.preventDefault(); goToView(el.dataset.view); });
  });

  // -------------------------------------------------------------
  // Mobile drawer
  // -------------------------------------------------------------
  const sidebar = document.getElementById('sidebar');
  const backdrop = document.getElementById('drawerBackdrop');
  function openDrawer(){ sidebar.classList.add('open'); backdrop.classList.add('show'); }
  function closeDrawer(){ sidebar.classList.remove('open'); backdrop.classList.remove('show'); }
  document.getElementById('hamburger').addEventListener('click', openDrawer);
  backdrop.addEventListener('click', closeDrawer);

  // -------------------------------------------------------------
  // Session countdown chip (signature element) — reflects the
  // JWT's real "exp" claim, ticking down once a second.
  // -------------------------------------------------------------
  const chip = document.getElementById('sessionChip');
  const timeEl = document.getElementById('sessionTime');
  const ovExpiry = document.getElementById('ovExpiry');

  function formatRemaining(ms){
    if(ms <= 0) return '00:00';
    const totalMin = Math.floor(ms / 60000);
    const h = Math.floor(totalMin / 60);
    const m = totalMin % 60;
    return h > 0 ? `${h}h ${m}m` : `${m}m ${Math.floor((ms % 60000)/1000)}s`;
  }

  function tickSession(){
    const remaining = (claims.exp * 1000) - Date.now();
    timeEl.textContent = formatRemaining(remaining);
    ovExpiry.textContent = remaining > 0 ? formatRemaining(remaining) + ' left' : 'expired';

    chip.classList.remove('warn','danger');
    if(remaining <= 0){
      chip.classList.add('danger');
      clearToken();
      sessionStorage.setItem('tmt_flash', 'Your session expired. Please log in again.');
      location.href = 'index.html';
    }else if(remaining < 5*60*1000){
      chip.classList.add('danger');
    }else if(remaining < 30*60*1000){
      chip.classList.add('warn');
    }
  }
  tickSession();
  setInterval(tickSession, 1000);

  // -------------------------------------------------------------
  // My profile
  // -------------------------------------------------------------
  const profileForm = document.getElementById('profileForm');
  const profileCard = document.getElementById('profileCard');
  const profileEmpty = document.getElementById('profileEmpty');

  async function loadProfile(){
    document.getElementById('profileError').classList.remove('show');
    document.getElementById('profileSuccess').classList.remove('show');
    profileCard.style.display = 'block';
    profileEmpty.style.display = 'none';

    const res = await api.getProfileByOfficialEmail(email);

    if(!res.ok || !res.data){
      profileCard.style.display = 'none';
      profileEmpty.style.display = 'block';
      return;
    }

    const p = res.data;
    document.getElementById('pUserName').value = p.userName || '';
    document.getElementById('pOfficialEmail').value = p.userOfficialEmail || email;
    document.getElementById('pPersonalEmail').value = p.personalEmail || '';
    document.getElementById('pDepartment').value = p.department || '';
    document.getElementById('pDesignation').value = p.designation || '';
    document.getElementById('pOrganization').value = p.organizatinName || '';
    document.getElementById('pActive').checked = !!p.active;
  }

  profileForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const errBox = document.getElementById('profileError');
    const okBox = document.getElementById('profileSuccess');
    errBox.classList.remove('show');
    okBox.classList.remove('show');

    const payload = {
      userName: document.getElementById('pUserName').value.trim(),
      userOfficialEmail: document.getElementById('pOfficialEmail').value.trim(),
      personalEmail: document.getElementById('pPersonalEmail').value.trim(),
      department: document.getElementById('pDepartment').value.trim(),
      designation: document.getElementById('pDesignation').value.trim(),
      organizatinName: document.getElementById('pOrganization').value.trim(), // field name matches the API's DTO exactly
      active: document.getElementById('pActive').checked,
    };

    const btn = document.getElementById('profileSaveBtn');
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner"></span>';

    const res = await api.updateProfile(email, payload);

    btn.disabled = false;
    btn.textContent = 'Save changes';

    if(!res.ok){
      errBox.textContent = "Couldn't save your profile. Try again in a moment.";
      errBox.classList.add('show');
      return;
    }
    okBox.textContent = 'Profile updated.';
    okBox.classList.add('show');
  });

  // -------------------------------------------------------------
  // Team directory
  // -------------------------------------------------------------
  async function loadDirectory(){
    const errBox = document.getElementById('directoryError');
    const emptyBox = document.getElementById('directoryEmpty');
    const body = document.getElementById('directoryBody');
    errBox.classList.remove('show');
    emptyBox.style.display = 'none';
    body.innerHTML = '<tr><td colspan="6"><div class="skeleton" style="height:14px;"></div></td></tr>';

    const res = await api.getAllProfiles();

    if(!res.ok || !Array.isArray(res.data)){
      body.innerHTML = '';
      errBox.textContent = "Couldn't load the team directory right now.";
      errBox.classList.add('show');
      return;
    }
    if(res.data.length === 0){
      body.innerHTML = '';
      emptyBox.style.display = 'block';
      return;
    }

    body.innerHTML = res.data.map(p => `
      <tr>
        <td>${escapeHtml(p.userName || '—')}</td>
        <td style="font-family:var(--font-mono);font-size:12.5px;">${escapeHtml(p.userOfficialEmail || '—')}</td>
        <td>${escapeHtml(p.department || '—')}</td>
        <td>${escapeHtml(p.designation || '—')}</td>
        <td>${escapeHtml(p.organizatinName || '—')}</td>
        <td>${p.active ? '<span class="badge" style="color:var(--success);border-color:rgba(88,214,185,.3);"><span class="dot"></span>Active</span>' : '<span class="badge"><span class="dot"></span>Inactive</span>'}</td>
      </tr>
    `).join('');
  }

  function escapeHtml(str){
    return String(str).replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  }

  // -------------------------------------------------------------
  // Send email
  // -------------------------------------------------------------
  document.getElementById('emailForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const errBox = document.getElementById('emailError');
    const okBox = document.getElementById('emailSuccess');
    errBox.classList.remove('show');
    okBox.classList.remove('show');

    const to = document.getElementById('eTo').value.trim();
    const subject = document.getElementById('eSubject').value.trim();
    const body = document.getElementById('eBody').value.trim();

    const btn = document.getElementById('emailSendBtn');
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner"></span>';

    const res = await api.sendEmail(to, subject, body);

    btn.disabled = false;
    btn.textContent = 'Send email';

    const sentOk = res.ok && typeof res.data === 'string' && res.data.toLowerCase().includes('success');
    if(!res.ok || !sentOk){
      errBox.textContent = 'The email service reported a failure sending that message.';
      errBox.classList.add('show');
      return;
    }
    okBox.textContent = 'Email sent.';
    okBox.classList.add('show');
    e.target.reset();
  });

  // -------------------------------------------------------------
  // Logout
  // -------------------------------------------------------------
  document.getElementById('logoutBtn').addEventListener('click', async () => {
    await api.logout();
    clearToken();
    location.href = 'index.html';
  });

})();
