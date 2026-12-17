import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import SocialLoginButtons from '../components/SocialLoginButtons'

//pagina de inicio de sesión
export default function Login() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ username: '', password: '' })
  const [error, setError] = useState('')
  const [sending, setSending] = useState(false)

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setSending(true)
    try {
      await login(form.username, form.password)
      navigate('/')
    } catch (err) {
      setError(err.message || 'Usuario o contraseña incorrectos')
    } finally {
      setSending(false)
    }
  }

  return (
    <section className="auth">
      <h1>Iniciar sesión</h1>
      <form onSubmit={handleSubmit}>
        <label>Usuario<input name="username" value={form.username} onChange={handleChange} required /></label>
        <label>Contraseña<input name="password" type="password" value={form.password} onChange={handleChange} required /></label>
        {error && <p className="status status-error" role="alert">{error}</p>}
        <button className="btn" type="submit" disabled={sending}>Iniciar sesión</button>
      </form>


  {/* Opciones de inicio de sesión mediante OAuth2 */}
  <div className="oauth-buttons">

    <p className="muted">O continúa con</p>

    {/* Redirigimos al backend para iniciar OAuth con Google */}
    <a className="btn oauth-google" href="http://localhost:8080/oauth2/authorization/google">Continuar con Google</a>

    {/* Redirigimos al backend para iniciar OAuth con GitHub */}
    <a className="btn oauth-github" href="http://localhost:8080/oauth2/authorization/github">Continuar con GitHub</a>

  </div>


      {/* Inicio de sesión mediante proveedores OAuth2 */}
    <div className="oauth-buttons">

      <p className="muted">O continúa con</p>

      {/* Spring Boot inicia la autenticación con Google */}
      <a className="btn oauth-google"href="http://localhost:8080/oauth2/authorization/google">Continuar con Google</a>

      {/* Spring Boot inicia la autenticación con GitHub */}
      <a className="btn oauth-github" href="http://localhost:8080/oauth2/authorization/github">Continuar con GitHub</a>

    </div>
      <p className="muted">¿No tienes cuenta? <Link to="/registro">Crear cuenta</Link></p>
    </section>
  )
}