import { useState } from 'react'
import { Link, NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Navbar() {
  // open indica si el menú está desplegado en móvil
  const [open, setOpen] = useState(false)
  const close = () => setOpen(false)

  const { user, isAuthenticated, isAdmin, logout } = useAuth()
  const navigate = useNavigate()

  function handleLogout() {
    logout()
    close()
    navigate('/')
  }

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <Link to="/" className="brand" onClick={close}>CosmoExplorer</Link>

        <button
        /*cambia el icono según el estado del menú*/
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
            <NavLink to="/galeria" onClick={close}>Galería</NavLink>
            <NavLink to="/tiempo" onClick={close}>Tiempo</NavLink>
            {/* secciones personales: solo con la sesión iniciada */}
            {isAuthenticated && (
              <>
                <NavLink to="/favoritos" onClick={close}>Favoritos</NavLink>
                <NavLink to="/colecciones" end onClick={close}>Colecciones</NavLink>
                <NavLink to="/comunidad" onClick={close}>Comunidad</NavLink>
              </>
            )}
            {/*solo los administradores ven este enlace */}
            {isAdmin && <NavLink to="/admin" onClick={close}>Administración</NavLink>}
          </nav>

          <div className="nav-auth">
            {isAuthenticated ? (
              <>
                <span className="muted">{user.username}</span>
                <button className="btn btn-ghost" onClick={handleLogout}>Cerrar sesión</button>
              </>
            ) : (
              <>
                <NavLink to="/login" onClick={close}>Iniciar sesión</NavLink>
                <NavLink to="/registro" className="btn" onClick={close}>Crear cuenta</NavLink>
              </>
            )}
          </div>
        </div>
      </div>
    </header>
  )
}