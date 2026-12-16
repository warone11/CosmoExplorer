import { useEffect, useRef, useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

// A esta página vuelve el backend tras el login con Google o GitHub:
//   /oauth2/callback?token=...   -> todo bien, guardamos el token e iniciamos sesión
//   /oauth2/callback?error=...   -> el proveedor ha rechazado o cancelado el login
export default function OAuthCallback() {
  const { loginWithToken } = useAuth()
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const [error, setError] = useState('')
  const started = useRef(false) // en desarrollo React ejecuta los efectos dos veces; solo queremos un intento

  useEffect(() => {
    if (started.current) return
    started.current = true

    const token = searchParams.get('token')
    if (!token) {
      setError(
        searchParams.get('error')
          ? 'No se ha podido iniciar sesión con ese proveedor. Inténtalo de nuevo.'
          : 'No se ha recibido ninguna sesión. Inténtalo de nuevo.'
      )
      return
    }

    loginWithToken(token)
      // replace: la URL con el token no queda en el historial del navegador
      .then(() => navigate('/', { replace: true }))
      .catch(() =>
        setError('No se ha podido iniciar sesión. Si tu correo ya está registrado, confirma antes tu cuenta desde el correo que te enviamos.')
      )
  }, [searchParams, loginWithToken, navigate])

  if (error) {
    return (
      <section className="auth">
        <h1>No se pudo iniciar sesión</h1>
        <p className="status status-error" role="alert">{error}</p>
        <p><Link to="/login">Volver a iniciar sesión</Link></p>
      </section>
    )
  }

  return (
    <section className="auth">
      <p className="status" role="status">Iniciando sesión…</p>
    </section>
  )
}
