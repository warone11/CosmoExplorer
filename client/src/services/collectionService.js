import { apiRequest } from './api'

// mis colecciones (públicas y privadas)
export const getMyCollections = () => apiRequest('/collections')

// colecciones compartidas por la comunidad; la primera página es la 0
export const getPublicCollections = (page = 0, size = 12, includeMine = false) =>
  apiRequest(`/collections/public?page=${page}&size=${size}&includeMine=${includeMine}`)

export const getCollection = (id) => apiRequest(`/collections/${id}`)

// data: { name, description, shared }
export const createCollection = (data) => apiRequest('/collections', { method: 'POST', body: data })
export const updateCollection = (id, data) => apiRequest(`/collections/${id}`, { method: 'PUT', body: data })
export const deleteCollection = (id) => apiRequest(`/collections/${id}`, { method: 'DELETE' })

export const addFavoriteToCollection = (id, favoriteId) =>
  apiRequest(`/collections/${id}/favorites/${favoriteId}`, { method: 'POST' })
export const removeFavoriteFromCollection = (id, favoriteId) =>
  apiRequest(`/collections/${id}/favorites/${favoriteId}`, { method: 'DELETE' })
