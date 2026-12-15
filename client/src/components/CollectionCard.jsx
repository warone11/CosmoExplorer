import { Link } from 'react-router-dom'

// tarjeta resumen de una colección; enlaza a su detalle
export default function CollectionCard({ collection, showOwner = false }) {
  const c = collection
  const portada = c.favorites?.[0]?.url
  const esImagen = /\.(jpe?g|png|gif|webp)(\?.*)?$/i.test(portada || '')

  return (
    <Link to={`/colecciones/${c.id}`} className="apod-card">
      {portada && esImagen
        ? <img className="apod-miniatura" src={portada} alt="" loading="lazy" />
        : <div className="apod-miniatura apod-miniatura-video">{c.itemCount === 0 ? 'Vacía' : '🌌'}</div>}
      <div className="apod-body">
        <h3>{c.name}</h3>
        <p className="muted collection-meta">
          {c.itemCount} {c.itemCount === 1 ? 'imagen' : 'imágenes'}
          {showOwner && c.ownerUsername && <> · por {c.ownerUsername}</>}
        </p>
        <span className={`badge ${c.shared ? 'badge-buena' : 'badge-regular'}`}>
          {c.shared ? 'Pública' : 'Privada'}
        </span>
      </div>
    </Link>
  )
}
