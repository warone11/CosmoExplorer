import { NavLink } from 'react-router-dom'

export default function Navbar() {
  return (
    <header className="navbar">
      <strong>CosmoExplorer</strong>
      <nav>
        <NavLink to="/">Inicio</NavLink>
        <NavLink to="/galeria">Galería</NavLink>
        <NavLink to="/tiempo">Tiempo</NavLink>
      </nav>
    </header>
  )
}