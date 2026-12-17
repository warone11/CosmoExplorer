export const API_URL = '/api'

// dirección del backend para iniciar el login con Google/GitHub (el navegador navega a ella directamente,
// no pasa por el proxy de Vite). Se puede cambiar con VITE_BACKEND_URL en un archivo .env
export const BACKEND_URL = import.meta.env.VITE_BACKEND_URL ?? 'http://localhost:8080'

const TOKEN_KEY = 'cosmo_token'

// guarda, lee y borra el token de sesión (JWT) en el navegador
export const tokenStorage = {
  get: () => localStorage.getItem(TOKEN_KEY),
  set: (token) => localStorage.setItem(TOKEN_KEY, token),
  clear: () => localStorage.removeItem(TOKEN_KEY),
}

// hace una petición a la API y devuelve el JSON
// si el usuario ha iniciado sesión, envía su token
// si algo falla, lanza un error con un mensaje que se pueda enseñar al usuario
export async function apiRequest(path, { method = 'GET', body } = {}) {
  const headers = {}
  const token = tokenStorage.get()
  if (token) headers.Authorization = `Bearer ${token}`
  if (body !== undefined) headers['Content-Type'] = 'application/json'

  let response
  try {
    response = await fetch(API_URL + path, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
      redirect: 'manual', // sin token válido el backend redirige al login
    })
  } catch {
    throw new Error('No se puede conectar con el servidor')
  }

  // el backend ha redirigido a su página de login: no hay sesión válida
  if (response.type === 'opaqueredirect') {
    throw new Error('Tu sesión ha caducado. Inicia sesión de nuevo')
  }

  const text = await response.text()
  let data = null
  try {
    data = text ? JSON.parse(text) : null
  } catch {
    data = text // si no es JSON, devolvemos el texto tal cual
  }

  if (!response.ok) {
    let message = 'No se ha podido conectar con el servidor'
    // si el backend manda un mensaje propio ({ "error": "..." }) lo mostramos tal cual
    if (response.status < 500 && data && data.error) message = data.error
    else if (response.status === 401) message = 'Tu sesión ha caducado. Inicia sesión de nuevo'
    else if (response.status === 403) message = 'No tienes permiso para hacer esto'
    throw new Error(message)
  }

  return data
}

// petición GET (la usan la galería y el tiempo)
export const apiGet = (path) => apiRequest(path)