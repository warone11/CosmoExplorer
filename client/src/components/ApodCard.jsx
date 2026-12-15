import { Link } from 'react-router-dom'

// tarjeta que muestra la imagen astronómica del día (APOD) con su título y fecha. Si es un vídeo, muestra un placeholder.
export default function ApodCard({ apod }) {
  // la propiedad media_type se llama mediaType en la API de la NASA, pero en la API de Open-Meteo se llama media_type. Por eso usamos el operador ?? para usar el valor que esté definido.
  const type = apod.media_type ?? apod.mediaType

  return (
    <Link to={`/galeria/${apod.date}`} className="apod-card">
      {type === 'video' ? (
        <div className="apod-miniatura apod-miniatura-video">▶ Vídeo</div>
      ) : (
        <img className="apod-miniatura" src={apod.hdurl} alt="" loading="lazy" />
      )}
      <div className="apod-body">
        <h3>{apod.title}</h3>
        <time>{apod.date}</time>
      </div>
    </Link>
  )
}