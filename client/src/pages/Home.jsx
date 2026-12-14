import { Link } from 'react-router-dom'
import FeatureCard from '../components/FeatureCard'

export default function Home() {
  return (
    <>
      <section className="hero">
        <p className="eyebrow">NASA · Open-Meteo</p>
        <h1>Explora el cosmos y planifica tu noche de observación</h1>
        <p className="hero-text">
          Descubre las imágenes astronómicas del día y consulta el tiempo
          para saber cuándo conviene mirar al cielo.
        </p>
        <div className="hero-actions">
          <Link to="/galeria" className="btn">Ir al explorador</Link>
          <Link to="/tiempo" className="btn btn-ghost">Ver el tiempo</Link>
        </div>
      </section>

      <section className="cards">
        <FeatureCard
          to="/galeria"
          title="Explorador"
          text="Recorre las imágenes y descripciones astronómicas de la NASA."
        />
        <FeatureCard
          to="/tiempo"
          title="Meteorología"
          text="Consulta las condiciones del cielo y recibe una recomendación."
        />
        <FeatureCard
          to="/login"
          title="Tu cuenta"
          text="Inicia sesión o crea una cuenta para acceder a tu perfil."
        />
      </section>
    </>
  )
}