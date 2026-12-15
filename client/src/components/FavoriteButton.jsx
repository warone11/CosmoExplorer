import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { addFavorite, getFavorites, removeFavorite } from '../services/favoriteService'

// botón para guardar o quitar una publicación de la NASA de los favoritos del usuario.
// Si no ha iniciado sesión, invita a hacerlo.
export default function FavoriteButton({ apod }) {
  const { isAuthenticated } = useAuth()
  const [favorite, setFavorite] = useState(null) // el favorito guardado, o null si no lo es
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  // al abrir la página, miramos si esta fecha ya está en los favoritos del usuario
  useEffect(() => {
    if (!isAuthenticated) return
    let cancelled = false
    getFavorites()
      .then((list) => { if (!cancelled) setFavorite(list.find((f) => f.nasaDate === apod.date) ?? null) })
      .catch(() => {}) // si falla, el botón sigue funcionando
    return () => { cancelled = true }
  }, [isAuthenticated, apod.date])

  if (!isAuthenticated) {
    return <p className="muted"><Link to="/login">Inicia sesión</Link> para guardar esta imagen en tus favoritos.</p>
  }

  async function toggle() {
    setBusy(true)
    setError('')
    try {
      if (favorite) {
        await removeFavorite(favorite.id)
        setFavorite(null)
      } else {
        setFavorite(await addFavorite({
          nasaDate: apod.date,
          title: apod.title,
          explanation: apod.explanation,
          url: apod.hdurl || apod.url, // para los vídeos, la dirección del vídeo
        }))
      }
    } catch (e) {
      setError(e.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="favorite-button">
      <button className={favorite ? 'btn' : 'btn btn-ghost'} onClick={toggle} disabled={busy} aria-pressed={!!favorite}>
        {favorite ? '★ En favoritos' : '☆ Añadir a favoritos'}
      </button>
      {favorite && <Link to="/favoritos">Ver mis favoritos</Link>}
      {error && <span className="status status-error" role="alert">{error}</span>}
    </div>
  )
}
