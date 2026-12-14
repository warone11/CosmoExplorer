import { Link } from 'react-router-dom'

// Página de inicio de sesión. Por ahora no hace nada, solo muestra el formulario.
export default function Login() {
  function handleSubmit(e) {
    e.preventDefault()
  }

  return (
    <section className="auth">
      <h1>Iniciar sesión</h1>
      <form onSubmit={handleSubmit}>
        <label>Usuario<input name="username" required /></label>
        <label>Contraseña<input name="password" type="password" required /></label>
        <button className="btn" type="submit">Iniciar sesión</button>
      </form>
      <p className="muted">¿No tienes cuenta? <Link to="/registro">Crear cuenta</Link></p>
    </section>
  )
}