/* reset.js — drives reset-password.html */

(function(){
  const params = new URLSearchParams(location.search);
  const token = params.get('token');
  const form = document.getElementById('resetForm');

  if(!token){
    form.style.display = 'none';
    document.getElementById('missingToken').style.display = 'block';
    return;
  }

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const errBox = document.getElementById('resetError');
    errBox.classList.remove('show');

    const pass = document.getElementById('newPassword').value;
    const confirm = document.getElementById('confirmPassword').value;

    if(pass.length < 8){
      errBox.textContent = 'Password should be at least 8 characters.';
      errBox.classList.add('show');
      return;
    }
    if(pass !== confirm){
      errBox.textContent = "Passwords don't match.";
      errBox.classList.add('show');
      return;
    }

    const btn = document.getElementById('resetBtn');
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner"></span>';

    const res = await api.resetPassword(token, pass);

    btn.disabled = false;
    btn.textContent = 'Reset password';

    if(!res.ok){
      errBox.textContent = 'That reset link is invalid or has expired. Request a new one from the login page.';
      errBox.classList.add('show');
      return;
    }

    form.style.display = 'none';
    document.getElementById('resetSuccess').style.display = 'block';
  });
})();
