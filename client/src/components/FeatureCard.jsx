import { Link } from 'react-router-dom'

// El componente FeatureCard que muestra una tarjeta con un título, un texto y un enlace a otra página.
export default function FeatureCard({ to, title, text }) {
  return (
    <Link to={to} className="card">
      <h2>{title}</h2>
      <p>{text}</p>
    </Link>
  )
}