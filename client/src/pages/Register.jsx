import { useState } from 'react'
import { Link } from 'react-router-dom'
import { authService } from '../services/authService'
import SocialLoginButtons from '../components/SocialLoginButtons'

// Página de registro: crea la cuenta y avisa de que hay que confirmar el correo.
export default function Register() {
  const [form, setForm] = useState({ username: '', email: '', password: '' })
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [sending, setSending] = useState(false)

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setMessage('')
    setSending(true)
    try {
      const data = await authService.register(form.username, form.email, form.password)
      setMessage(data?.message || 'Cuenta creada. Revisa tu correo para activarla.')
      setForm({ username: '', email: '', password: '' })
    } catch (err) {
      setError(err.message)
    } finally {
      setSending(false)
    }
  }

  return (
    <section className="auth">
      <h1>Crear cuenta</h1>
      <form onSubmit={handleSubmit}>
        <label>Usuario<input name="username" value={form.username} onChange={handleChange} required /></label>
        <label>Correo electrónico<input name="email" type="email" value={form.email} onChange={handleChange} required /></label>
        <label>Contraseña<input name="password" type="password" value={form.password} onChange={handleChange} required /></label>
        {error && <p className="status status-error" role="alert">{error}</p>}
        {message && <p className="status" role="status">{message}</p>}
        <button className="btn" type="submit" disabled={sending}>Crear cuenta</button>
      </form>
      <SocialLoginButtons />
      <p className="muted">¿Ya tienes cuenta? <Link to="/login">Iniciar sesión</Link></p>
    </section>
  )
}
