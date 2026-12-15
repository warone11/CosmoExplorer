import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import FavoriteCard from '../components/FavoriteCard'
import Status from '../components/Status'
import { getFavorites, removeFavorite } from '../services/favoriteService'
import { addFavoriteToCollection, getMyCollections } from '../services/collectionService'

// página con las imágenes que el usuario ha guardado como favoritas.
// Desde aquí se pueden quitar y añadir a una de sus colecciones.
export default function Favorites() {
  const [favorites, setFavorites] = useState([])
  const [collections, setCollections] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError('')

    Promise.all([getFavorites(), getMyCollections()])
      .then(([favs, cols]) => {
        if (cancelled) return
        setFavorites(favs)
        setCollections(cols)
      })
      .catch((e) => { if (!cancelled) setError(e.message) })
      .finally(() => { if (!cancelled) setLoading(false) })

    return () => { cancelled = true }
  }, [attempt])

  async function handleRemove(fav) {
    if (!window.confirm(`¿Quitar "${fav.title}" de tus favoritos? También saldrá de tus colecciones.`)) return
    setMessage('')
    try {
      await removeFavorite(fav.id)
      setFavorites((list) => list.filter((f) => f.id !== fav.id))
      // el backend lo borra también de las colecciones: lo reflejamos aquí
      setCollections((cols) => cols.map((c) => {
        const favorites = c.favorites.filter((f) => f.id !== fav.id)
        return { ...c, favorites, itemCount: favorites.length }
      }))
    } catch (e) {
      setMessage(e.message)
    }
  }

  async function handleAddToCollection(fav, collectionId) {
    if (!collectionId) return
    setMessage('')
    try {
      const updated = await addFavoriteToCollection(collectionId, fav.id)
      setCollections((cols) => cols.map((c) => (c.id === updated.id ? updated : c)))
      setMessage(`"${fav.title}" se ha añadido a "${updated.name}".`)
    } catch (e) {
      setMessage(e.message)
    }
  }

  return (
    <section>
      <h1>Mis favoritos</h1>

      <Status loading={loading} error={error} onRetry={() => setAttempt(attempt + 1)} />

      {message && <p className="status" role="status">{message}</p>}

      {!loading && !error && favorites.length === 0 && (
        <p className="muted">
          Todavía no has guardado ninguna imagen. Entra en la <Link to="/galeria">galería</Link> y
          pulsa «Añadir a favoritos» en la que más te guste.
        </p>
      )}

      {!loading && !error && favorites.length > 0 && (
        <div className="apod-grid">
          {favorites.map((fav) => {
            // colecciones a las que todavía no se ha añadido este favorito
            const disponibles = collections.filter((c) => !c.favorites.some((f) => f.id === fav.id))
            return (
              <FavoriteCard key={fav.id} favorite={fav}>
                <select
                  aria-label={`Añadir "${fav.title}" a una colección`}
                  value=""
                  disabled={disponibles.length === 0}
                  onChange={(e) => handleAddToCollection(fav, e.target.value)}
                >
                  <option value="">
                    {collections.length === 0 ? 'Crea una colección primero' : disponibles.length === 0 ? 'Ya está en todas' : 'Añadir a colección…'}
                  </option>
                  {disponibles.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
                </select>
                <button className="btn btn-ghost" onClick={() => handleRemove(fav)}>Quitar</button>
              </FavoriteCard>
            )
          })}
        </div>
      )}

      {!loading && !error && collections.length === 0 && favorites.length > 0 && (
        <p className="muted"><Link to="/colecciones">Crea tu primera colección</Link> para organizar tus favoritos.</p>
      )}
    </section>
  )
}
