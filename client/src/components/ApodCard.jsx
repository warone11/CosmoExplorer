import { Link } from 'react-router-dom'

// indica si una dirección es una imagen (por su extensión)
const esImagen = (url) => /\.(jpe?g|png|gif|webp)(\?.*)?$/i.test(url || '')

// tarjeta que muestra la imagen astronómica del día (APOD) con su título y fecha.
// Si es un vídeo, muestra su portada con un icono de reproducir encima.
export default function ApodCard({ apod }) {
  // el backend envía el campo como "media_type"; aceptamos también "mediaType" por si acaso
  const type = apod.media_type ?? apod.mediaType
  const esVideo = type === 'video'
  const enlaces = [apod.hdurl, apod.url].filter(Boolean)

  let media
  let mostrarPlay = esVideo // el icono ▶ solo se pone encima de las portadas de vídeos

  if (!esVideo) {
    // imagen normal
    media = <img className="apod-miniatura" src={apod.hdurl || apod.url} alt="" loading="lazy" />
  } else {
    // en un vídeo, buscamos una imagen de portada y el enlace del vídeo
    const portada = enlaces.find(esImagen)
    const video = enlaces.find((url) => !esImagen(url))
    const youtube = video?.match(/youtube(?:-nocookie)?\.com\/embed\/([\w-]+)/)

    if (portada) {
      media = <img className="apod-miniatura" src={portada} alt="" loading="lazy" />
    } else if (youtube) {
      media = <img className="apod-miniatura" src={`https://img.youtube.com/vi/${youtube[1]}/hqdefault.jpg`} alt="" loading="lazy" />
    } else if (video && !video.includes('embed') && !video.includes('vimeo')) {
      // archivo de vídeo: primer fotograma, sin descargar el vídeo entero
      media = <video className="apod-miniatura" src={`${video}#t=0.1`} preload="metadata" muted />
    } else {
      // sin portada: recuadro con el texto, no hace falta el icono encima
      media = <div className="apod-miniatura apod-miniatura-video">▶ Vídeo</div>
      mostrarPlay = false
    }
  }

  return (
    <Link to={`/galeria/${apod.date}`} className="apod-card">
      <div className="apod-media-wrap">
        {media}
        {mostrarPlay && <span className="apod-play" aria-label="Vídeo">▶</span>}
      </div>
      <div className="apod-body">
        <h3>{apod.title}</h3>
        <time>{apod.date}</time>
      </div>
    </Link>
  )
}