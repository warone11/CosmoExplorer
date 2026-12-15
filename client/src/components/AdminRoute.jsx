import { Link, Navigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

// Envuelve las páginas que solo puede ver un administrador.
export default function AdminRoute({ children }) {
  const { loading, isAuthenticated, isAdmin } = useAuth()

  if (loading) return <p className="status" role="status">Cargando…</p>

  // sin sesion al login
  if (!isAuthenticated) return <Navigate to="/login" replace />

  // con sesion pero sin ser administrador acceso denegado
  if (!isAdmin) {
    return (
      <section>
        <h1>Acceso denegado</h1>
        <p>Esta zona es solo para administradores.</p>
        <p><Link to="/">Volver al inicio</Link></p>
      </section>
    )
  }

  return children
}