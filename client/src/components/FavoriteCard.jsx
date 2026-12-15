import ApodCard from './ApodCard'

const esImagen = (url) => /\.(jpe?g|png|gif|webp)(\?.*)?$/i.test(url || '')

// Un favorito guardado se parece a una publicación de la NASA, así que reutilizamos ApodCard.
// El favorito no guarda el tipo de contenido: si la dirección no es una imagen, lo tratamos como vídeo.
export function favoriteToApod(f) {
  return {
    date: f.nasaDate,
    title: f.title,
    url: f.url,
    media_type: esImagen(f.url) ? 'image' : 'video',
  }
}

// tarjeta de favorito con espacio para botones de acción debajo
export default function FavoriteCard({ favorite, children }) {
  return (
    <div className="fav-item">
      <ApodCard apod={favoriteToApod(favorite)} />
      {children && <div className="fav-actions">{children}</div>}
    </div>
  )
}
