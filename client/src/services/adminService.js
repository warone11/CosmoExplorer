import { apiRequest } from './api'

// llamadas del panel de administración
// la primera página es la 0
export const getUsers = (page = 0, size = 10) => apiRequest(`/admin/users?page=${page}&size=${size}`)

// role 'ROLE_USER' o 'ROLE_ADMIN'
export const changeRole = (id, role) => apiRequest(`/admin/users/${id}/role`, { method: 'PUT', body: { role } })

// enabled true para activar la cuenta, false para bloquearla
export const changeStatus = (id, enabled) =>
  apiRequest(`/admin/users/${id}/status`, { method: 'PATCH', body: { enabled } })

export const getStatistics = () => apiRequest('/admin/statistics')