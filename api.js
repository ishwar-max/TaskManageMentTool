/* ===================================================================
   api.js — one place that knows how the backend actually talks.

   Quirks this file works around (see SecurityConfig / controllers):
   - POST /api/auth/login returns the JWT as plain text, not JSON.
   - Every other protected route needs "Authorization: Bearer <token>".
   - Spring Boot 3 hides exception messages by default
     (server.error.include-message is not set to "always"), so error
     bodies often arrive with no usable "message" field. We fall back
     to friendly copy instead of trusting the server text.
=================================================================== */

const TOKEN_KEY = 'tmt_token';

function getToken(){ return localStorage.getItem(TOKEN_KEY); }
function setToken(t){ localStorage.setItem(TOKEN_KEY, t); }
function clearToken(){ localStorage.removeItem(TOKEN_KEY); }

/** Decode a JWT payload WITHOUT verifying the signature.
 *  This is only for UI convenience (showing the email / expiry) —
 *  the server is the one place that actually validates the token. */
function decodeJwt(token){
  try{
    const payload = token.split('.')[1];
    const base64 = payload.replace(/-/g,'+').replace(/_/g,'/');
    const json = decodeURIComponent(
      atob(base64).split('').map(c => '%' + c.charCodeAt(0).toString(16).padStart(2,'0')).join('')
    );
    return JSON.parse(json);
  }catch(e){ return null; }
}

function isTokenUsable(token){
  if(!token) return false;
  const claims = decodeJwt(token);
  if(!claims || !claims.exp) return false;
  return claims.exp * 1000 > Date.now();
}

/** Core request wrapper. Returns { ok, status, data } where `data`
 *  is parsed JSON when possible, otherwise the raw response text. */
async function apiRequest(path, { method = 'GET', body, auth = true, params } = {}){
  const headers = {};
  let url = path;

  if(params){
    const qs = new URLSearchParams(params).toString();
    url += (path.includes('?') ? '&' : '?') + qs;
  }

  let fetchBody;
  if(body !== undefined){
    headers['Content-Type'] = 'application/json';
    fetchBody = JSON.stringify(body);
  }
  if(auth){
    const token = getToken();
    if(token) headers['Authorization'] = 'Bearer ' + token;
  }

  let response;
  try{
    response = await fetch(url, { method, headers, body: fetchBody });
  }catch(networkErr){
    return { ok:false, status:0, data:null, networkError:true };
  }

  if(response.status === 401 && auth){
    clearToken();
    if(!location.pathname.endsWith('index.html') && location.pathname !== '/'){
      sessionStorage.setItem('tmt_flash', 'Your session ended. Please log in again.');
      location.href = 'index.html';
    }
  }

  const text = await response.text();
  let data = text;
  try{ data = text ? JSON.parse(text) : null; }catch(e){ /* not JSON, keep raw text */ }

  return { ok: response.status >= 200 && response.status < 300, status: response.status, data };
}

const api = {
  login: (userOfficialEmail, password) =>
    apiRequest('/api/auth/login', { method:'POST', auth:false, body:{ userOfficialEmail, password } }),

  register: (userName, userOfficialEmail, password, role) =>
    apiRequest('/api/auth/register', { method:'POST', auth:false, body:{ userName, userOfficialEmail, password, role } }),

  forgotPassword: (email) =>
    apiRequest('/api/auth/forgot_password', { method:'POST', auth:false, params:{ email } }),

  resetPassword: (token, newPassword) =>
    apiRequest('/api/auth/reset_password', { method:'POST', auth:false, params:{ token, newPassword } }),

  logout: () =>
    apiRequest('/api/auth/loggedOut', { method:'POST' }),

  getProfileByOfficialEmail: (email) =>
    apiRequest('/api/user_profiles/by-official-email/' + encodeURIComponent(email)),

  getAllProfiles: () =>
    apiRequest('/api/user_profiles/profile/all'),

  updateProfile: (officialEmail, profile) =>
    apiRequest('/api/user_profiles/update/' + encodeURIComponent(officialEmail), { method:'PUT', body:profile }),

  sendEmail: (recepientEmail, subject, body) =>
    apiRequest('/emailsend', { method:'POST', auth:false, body:{ recepientEmail, subject, body, sentStatus:false } }),
};
