import { Link } from 'react-router-dom'
import FeatureCard from '../components/FeatureCard'

export default function Home() {
  return (
    <>
      <section className="portada">
        <p className="etiqueta">NASA · Open-Meteo</p>
        <h1>Explora el cosmos y planifica tu noche de observación</h1>
        <p className="portada-texto">
          Descubre las imágenes astronómicas del día y consulta el tiempo
          para saber cuándo conviene mirar al cielo.
        </p>
        <div className="portada-acciones">
          <Link to="/galeria" className="btn">Ir a la galería</Link>
          <Link to="/tiempo" className="btn btn-ghost">Ver el tiempo</Link>
        </div>
      </section>

      <section className="cards">
        <FeatureCard
          to="/galeria"
          title="Galería"
          text="Recorre las imágenes y descripciones astronómicas de la NASA."
        />
        <FeatureCard
          to="/tiempo"
          title="Meteorología"
          text="Consulta el tiempo y recibe una recomendación."
        />
        <FeatureCard
          to="/colecciones"
          title="Colecciones"
          text="Guarda tus imágenes favoritas, organízalas y descubre las de otros usuarios."
        />
      </section>
    </>
  )
}