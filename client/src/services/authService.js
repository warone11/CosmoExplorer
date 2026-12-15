import { apiRequest } from './api'

// llama a backend para iniciar sesión
export const authService = {
  login: (username, password) =>
    apiRequest('/auth/login', { method: 'POST', body: { username, password } }),

  register: (username, email, password) =>
    apiRequest('/auth/register', { method: 'POST', body: { username, email, password } }),

  // datos del usuario que ha iniciado sesión
  me: () => apiRequest('/auth/me'),
}