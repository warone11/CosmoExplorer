
import { useEffect, useRef, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

// Página que recibe el JWT generado por Spring Boot
// después de iniciar sesión mediante Google o GitHub.
export default function OAuthCallback() {

  // Accedemos al sistema de autenticación de la aplicación.
  const { loginWithOAuth, loading } = useAuth()

  // Permite redirigir al usuario a otras páginas.
  const navigate = useNavigate()

  // Estado para mostrar errores de autenticación.
  const [error, setError] = useState('')

  // Evitamos procesar dos veces el token en React StrictMode.
  const processed = useRef(false)

  useEffect(() => {

    // Esperamos a que AuthContext termine de inicializarse.
    if (loading || processed.current) return

    // Marcamos que ya estamos procesando la autenticación.
    processed.current = true

    // Recuperamos los parámetros de la URL.
    const params = new URLSearchParams(window.location.search)

    // Obtenemos el JWT enviado por el backend.
    const token = params.get('token')

    // Limpiamos la URL para retirar el token de la barra del navegador.
    window.history.replaceState(
      window.history.state,
      '',
      window.location.pathname
    )

    // Comprobamos que el backend haya enviado un token.
    if (!token) {
      setError('No se ha recibido el token de autenticación')
      return
    }

    // Guardamos el token y recuperamos los datos del usuario.
    loginWithOAuth(token)
      .then(() => {

        // Si todo funciona, volvemos a la página principal.
        navigate('/', { replace: true })

      })
      .catch((err) => {

        // Si falla la autenticación, mostramos el error.
        setError(err.message || 'Error al iniciar sesión')

      })

  }, [loading, loginWithOAuth, navigate])

  return (
    <section className="auth">

      <h1>Autenticación externa</h1>

      {error ? (
        <>
          <p className="status status-error" role="alert">
            {error}
          </p>

          <Link to="/login" className="btn">
            Volver al inicio de sesión
          </Link>
        </>
      ) : (
        <p>Completando el inicio de sesión...</p>
      )}

    </section>
  )
}
