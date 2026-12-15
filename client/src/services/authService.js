import { apiRequest } from './api'

// llama a backend para iniciar sesión
export const authService = {
  login: (username, password) =>
    apiRequest('/auth/login', { method: 'POST', body: { username, password } }),

  // datos del usuario que ha iniciado sesión
  me: () => apiRequest('/auth/me'),
}