import { Link } from 'react-router-dom'

// Página de registro. Por ahora no hace nada, solo muestra el formulario.
export default function Register() {
  function handleSubmit(e) {
    e.preventDefault()
  }

  return (
    <section className="auth">
      <h1>Crear cuenta</h1>
      <form onSubmit={handleSubmit}>
        <label>Usuario<input name="username" required /></label>
        <label>Correo electrónico<input name="email" type="email" required /></label>
        <label>Contraseña<input name="password" type="password" required /></label>
        <button className="btn" type="submit">Crear cuenta</button>
      </form>
      <p className="muted">¿Ya tienes cuenta? <Link to="/login">Iniciar sesión</Link></p>
    </section>
  )
}