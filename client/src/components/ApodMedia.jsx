// muestra la imagen o el vídeo de una publicación en la vista de detalle.
export default function ApodMedia({ apod }) {
  const type = apod.media_type ?? apod.mediaType

  if (type === 'video') {
    // Si la URL contiene "embed", es un vídeo de YouTube y podemos mostrarlo en un iframe. Si no, es un vídeo de otro tipo y mostramos un enlace para abrirlo en otra pestaña.
    if (apod.url.includes('embed')) {
      return <iframe className="apod-media apod-iframe" src={apod.url} title={apod.title} allowFullScreen />
    }
    return <a className="btn" href={apod.url} target="_blank" rel="noreferrer">Ver vídeo</a>
  }

  return <img className="apod-media" src={apod.url || apod.hdurl} alt={apod.title} />
}