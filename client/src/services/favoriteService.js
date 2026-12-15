import { apiRequest } from './api'

// favoritos del usuario que ha iniciado sesión (los más recientes primero)
export const getFavorites = () => apiRequest('/favorites')

// guarda una publicación de la NASA como favorita; si ya lo era, devuelve la existente
export const addFavorite = ({ nasaDate, title, explanation, url }) =>
  apiRequest('/favorites', { method: 'POST', body: { nasaDate, title, explanation, url } })

export const removeFavorite = (id) => apiRequest(`/favorites/${id}`, { method: 'DELETE' })
