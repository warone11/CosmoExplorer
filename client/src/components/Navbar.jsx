import { useState } from 'react'
import { Link, NavLink } from 'react-router-dom'

export default function Navbar() {
  // open indica si el menú está desplegado en móvil
  const [open, setOpen] = useState(false)
  const close = () => setOpen(false)

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <Link to="/" className="brand" onClick={close}>CosmoExplorer</Link>

        <button
        /*Cambia el icono según el estado del menú*/
          className="menu-toggle"
          aria-label="Abrir o cerrar el menú"
          aria-expanded={open}
          onClick={() => setOpen(!open)}
        >
          {open ? '✕' : '☰'}
        </button>

        <div className={`menu ${open ? 'open' : ''}`}>
          <nav className="nav-links">
            <NavLink to="/" end onClick={close}>Inicio</NavLink>
            <NavLink to="/galeria" onClick={close}>Explorador</NavLink>
            <NavLink to="/tiempo" onClick={close}>Tiempo</NavLink>
          </nav>
          <div className="nav-auth">
            <NavLink to="/login" onClick={close}>Iniciar sesión</NavLink>
            <NavLink to="/registro" className="btn" onClick={close}>Crear cuenta</NavLink>
          </div>
        </div>
      </div>
    </header>
  )
}