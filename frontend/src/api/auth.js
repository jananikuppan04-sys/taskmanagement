export function getToken() {
  return localStorage.getItem('token');
}

export function getRole() {
  return localStorage.getItem('role');
}

export function getEmail() {
  return localStorage.getItem('email');
}

export function getName() {
  return localStorage.getItem('name');
}

export function saveAuth(token, email, role, name) {
  localStorage.setItem('token', token);
  localStorage.setItem('email', email);
  localStorage.setItem('role', role);
  localStorage.setItem('name', name || email);
}

export function clearAuth() {
  localStorage.removeItem('token');
  localStorage.removeItem('email');
  localStorage.removeItem('role');
  localStorage.removeItem('name');
}

export function isAuthenticated() {
  return !!getToken();
}

export function isAdmin() {
  return getRole() === 'ADMIN';
}
