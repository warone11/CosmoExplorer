import { Navigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

// Envuelve las páginas que requieren haber iniciado sesión.
export default function ProtectedRoute({ children }) {
  const { loading, isAuthenticated } = useAuth()

  if (loading) return <p className="status" role="status">Cargando…</p>
  if (!isAuthenticated) return <Navigate to="/login" replace />

  return children
}
