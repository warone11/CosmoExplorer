import { useEffect, useState } from 'react'
import Status from '../components/Status'
import { useAuth } from '../context/AuthContext'
import { changeRole, changeStatus, getStatistics, getUsers } from '../services/adminService'

const ROLES = [
  { value: 'ROLE_USER', label: 'Usuario' },
  { value: 'ROLE_ADMIN', label: 'Administrador' },
]
const PER_PAGE = 10

// panel de administración: estadísticas y gestión de usuarios (solo ADMIN)
export default function Admin() {
  const { user: me } = useAuth()

  // estadísticas
  const [stats, setStats] = useState(null)
  const [statsError, setStatsError] = useState('')
  const [statsReload, setStatsReload] = useState(0) // al cambiarlo, se vuelven a pedir

  // listado de usuarios
  const [data, setData] = useState(null)
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [attempt, setAttempt] = useState(0)

  // acciones sobre un usuario (cambiar rol, bloquear...)
  const [actionError, setActionError] = useState('')
  const [busyId, setBusyId] = useState(null)

  useEffect(() => {
    let cancelled = false
    setStatsError('')

    getStatistics()
      .then((result) => { if (!cancelled) setStats(result) })
      .catch((e) => { if (!cancelled) setStatsError(e.message) })

    return () => { cancelled = true }
  }, [statsReload])

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError('')

    getUsers(page, PER_PAGE)
      .then((result) => {
        if (cancelled) return
        if (!Array.isArray(result?.content)) throw new Error('Respuesta inesperada del servidor')
        setData(result)
      })
      .catch((e) => { if (!cancelled) setError(e.message) })
      .finally(() => { if (!cancelled) setLoading(false) })

    return () => { cancelled = true }
  }, [page, attempt])

  // ejecuta una acción sobre un usuario y actualiza su fila con la respuesta del backend.
  // si el backend la rechaza, mostramos su mensaje.
  async function run(id, action) {
    setActionError('')
    setBusyId(id)
    try {
      const updated = await action()
      if (updated?.id) setData((d) => ({ ...d, content: d.content.map((u) => (u.id === updated.id ? updated : u)) }))
      setStatsReload((n) => n + 1)
    } catch (e) {
      setActionError(e.message)
    } finally {
      setBusyId(null)
    }
  }

  function handleRole(user, role) {
    if (role === user.role) return
    // pedimos confirmación para no quitar el rol de administrador sin querer
    if (user.role === 'ROLE_ADMIN' && !window.confirm(`¿Quitar el rol de administrador a ${user.username}?`)) return
    run(user.id, () => changeRole(user.id, role))
  }

  function handleStatus(user) {
    // pedimos confirmación para no bloquear una cuenta sin querer
    if (user.enabled && !window.confirm(`¿Bloquear la cuenta de ${user.username}?`)) return
    run(user.id, () => changeStatus(user.id, !user.enabled))
  }

  return (
    <section className="admin">
      <h1>Administración</h1>

      <h2>Estadísticas</h2>
      {statsError && <p className="status status-error" role="alert">{statsError}</p>}
      {stats && (
        <div className="admin-stats">
          <div className="stat"><span className="muted">Usuarios</span><strong>{stats.totalUsers}</strong></div>
          <div className="stat"><span className="muted">Cuentas activas</span><strong>{stats.activeUsers}</strong></div>
          <div className="stat"><span className="muted">Cuentas bloqueadas</span><strong>{stats.inactiveUsers}</strong></div>
          <div className="stat"><span className="muted">Favoritos</span><strong>{stats.totalFavorites}</strong></div>
          <div className="stat"><span className="muted">Favoritos (7 días)</span><strong>{stats.favoritesLast7Days}</strong></div>
        </div>
      )}

      <h2>Usuarios</h2>
      <Status loading={loading} error={error} onRetry={() => setAttempt(attempt + 1)} />
      {actionError && <p className="status status-error" role="alert">{actionError}</p>}

      {!loading && !error && Array.isArray(data?.content) && (
        <>
          <div className="table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Usuario</th>
                  <th>Correo</th>
                  <th>Rol</th>
                  <th>Estado</th>
                  <th>Acción</th>
                </tr>
              </thead>
              <tbody>
                {data.content.map((u) => (
                  <tr key={u.id}>
                    <td>{u.username}{u.id === me?.id && <span className="muted"> (tú)</span>}</td>
                    <td>{u.email}</td>
                    <td>
                      <select
                        value={u.role ?? ''}
                        disabled={busyId === u.id}
                        onChange={(e) => handleRole(u, e.target.value)}
                        aria-label={`Rol de ${u.username}`}
                      >
                        {!u.role && <option value="" disabled>Sin rol</option>}
                        {ROLES.map((r) => <option key={r.value} value={r.value}>{r.label}</option>)}
                      </select>
                    </td>
                    <td>
                      <span className={`badge ${u.enabled ? 'badge-buena' : 'badge-mala'}`}>
                        {u.enabled ? 'Activa' : 'Bloqueada'}
                      </span>
                    </td>
                    <td>
                      <button className="btn btn-ghost" disabled={busyId === u.id} onClick={() => handleStatus(u)}>
                        {u.enabled ? 'Bloquear' : 'Activar'}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="pager">
            <button className="btn btn-ghost" disabled={page === 0} onClick={() => setPage(page - 1)}>Anterior</button>
            <span>Página {page + 1} de {Math.max(data.totalPages, 1)}</span>
            <button className="btn btn-ghost" disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>Siguiente</button>
          </div>
        </>
      )}
    </section>
  )
}