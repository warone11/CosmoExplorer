// indica si una dirección es una imagen o un archivo de vídeo (por su extensión)
const esImagen = (url) => /\.(jpe?g|png|gif|webp)(\?.*)?$/i.test(url || '')
const esArchivoVideo = (url) => /\.(mp4|webm|ogg)(\?.*)?$/i.test(url || '')

// La API de NASA no envía el vídeo en un campo propio, pero suele enlazarlo en la explicación.
// Esta función busca en ese texto un vídeo de YouTube, de Vimeo o un archivo y devuelve
// { tipo: 'iframe' | 'archivo', src } o null si no encuentra nada.
function buscarVideoEnTexto(texto = '') {
  // YouTube: youtube.com/watch?v=ID, youtu.be/ID, /embed/ID, /shorts/ID, /live/ID
  const youtube = texto.match(
    /(?:youtube(?:-nocookie)?\.com\/(?:watch\?(?:[^"'\s]*[&;])?v=|embed\/|shorts\/|live\/)|youtu\.be\/)([\w-]{11})/
  )
  if (youtube) return { tipo: 'iframe', src: `https://www.youtube.com/embed/${youtube[1]}` }

  // Vimeo: vimeo.com/123456 o vimeo.com/video/123456
  const vimeo = texto.match(/vimeo\.com\/(?:video\/)?(\d+)/)
  if (vimeo) return { tipo: 'iframe', src: `https://player.vimeo.com/video/${vimeo[1]}` }

  // Archivo de vídeo enlazado en el texto
  const archivo = texto.match(/https?:\/\/[^"'\s<>]+\.(?:mp4|webm|ogg)/i)
  if (archivo) return { tipo: 'archivo', src: archivo[0] }

  return null
}

// muestra la imagen o el vídeo de una publicación en la vista de detalle.
export default function ApodMedia({ apod }) {
  const type = apod.media_type ?? apod.mediaType

  // imagen normal
  if (type !== 'video') {
    return <img className="apod-media" src={apod.hdurl || apod.url} alt={apod.title} />
  }

  const enlaces = [apod.hdurl, apod.url].filter(Boolean)
  const portada = enlaces.find(esImagen)

  // Buscamos el vídeo en los campos de enlace y, si no está, dentro de la explicación
  const directo = enlaces.find((url) => url.includes('youtube.com/embed') || url.includes('player.vimeo.com'))
  const archivoDirecto = enlaces.find(esArchivoVideo)
  const video = directo
    ? { tipo: 'iframe', src: directo }
    : archivoDirecto
      ? { tipo: 'archivo', src: archivoDirecto }
      : buscarVideoEnTexto(apod.explanation)

  // 1. YouTube o Vimeo: se reproduce dentro de la página
  if (video?.tipo === 'iframe') {
    return (
      <iframe
        className="apod-media apod-iframe"
        src={video.src}
        title={apod.title}
        allow="encrypted-media; picture-in-picture; fullscreen"
        referrerPolicy="strict-origin-when-cross-origin"
        allowFullScreen
      />
    )
  }

  // 2. Archivo de vídeo: reproductor del navegador
  if (video?.tipo === 'archivo') {
    return <video className="apod-media" src={video.src} poster={portada} controls />
  }

  // 3. Sin vídeo reproducible: portada y enlace a la página de NASA de ese día
  return (
    <>
      {portada && <img className="apod-media" src={portada} alt={apod.title} />}
      <p>
        <a className="btn" href={apod.url} target="_blank" rel="noreferrer">
          Ver el vídeo en la web de NASA
        </a>
      </p>
    </>
  )
}