import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import CollectionForm from '../components/CollectionForm'
import FavoriteCard from '../components/FavoriteCard'
import Status from '../components/Status'
import { useAuth } from '../context/AuthContext'
import {
  deleteCollection,
  getCollection,
  removeFavoriteFromCollection,
  updateCollection,
} from '../services/collectionService'

// detalle de una colección. Si es del usuario puede editarla, borrarla y quitar imágenes;
// si es de otra persona (y está compartida) solo se puede ver.
export default function CollectionDetail() {
  const { id } = useParams()
  const { user } = useAuth()
  const navigate = useNavigate()
  const [collection, setCollection] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [editing, setEditing] = useState(false)
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError('')
    setCollection(null)

    getCollection(id)
      .then((data) => { if (!cancelled) setCollection(data) })
      .catch((e) => { if (!cancelled) setError(e.message) })
      .finally(() => { if (!cancelled) setLoading(false) })

    return () => { cancelled = true }
  }, [id, attempt])

  const isOwner = collection && user && collection.ownerId === user.id

  async function handleUpdate(data) {
    const updated = await updateCollection(collection.id, data)
    setCollection(updated)
    setEditing(false)
  }

  async function handleDelete() {
    if (!window.confirm(`¿Eliminar la colección "${collection.name}"? Tus favoritos no se borrarán.`)) return
    setMessage('')
    try {
      await deleteCollection(collection.id)
      navigate('/colecciones')
    } catch (e) {
      setMessage(e.message)
    }
  }

  async function handleRemove(fav) {
    setMessage('')
    try {
      setCollection(await removeFavoriteFromCollection(collection.id, fav.id))
    } catch (e) {
      setMessage(e.message)
    }
  }

  return (
    <section>
      <Link to={isOwner === false ? '/comunidad' : '/colecciones'}>◀ Volver</Link>

      <Status loading={loading} error={error} onRetry={() => setAttempt(attempt + 1)} />

      {collection && (
        <>
          <div className="page-head">
            <div>
              <h1>{collection.name}</h1>
              <p className="muted">
                {isOwner ? 'Tu colección' : `Por ${collection.ownerUsername}`} · {collection.itemCount}{' '}
                {collection.itemCount === 1 ? 'imagen' : 'imágenes'} ·{' '}
                {collection.shared ? 'Pública' : 'Privada'}
              </p>
            </div>
            {isOwner && !editing && (
              <div className="form-actions">
                <button className="btn btn-ghost" onClick={() => setEditing(true)}>Editar</button>
                <button className="btn btn-ghost" onClick={handleDelete}>Eliminar</button>
              </div>
            )}
          </div>

          {editing ? (
            <div className="panel">
              <CollectionForm
                initial={collection}
                submitLabel="Guardar cambios"
                onSubmit={handleUpdate}
                onCancel={() => setEditing(false)}
              />
            </div>
          ) : (
            collection.description && <p>{collection.description}</p>
          )}

          {message && <p className="status status-error" role="alert">{message}</p>}

          {collection.favorites.length === 0 ? (
            <p className="muted">
              Esta colección está vacía.{' '}
              {isOwner && <>Añade imágenes desde <Link to="/favoritos">tus favoritos</Link>.</>}
            </p>
          ) : (
            <div className="apod-grid">
              {collection.favorites.map((fav) => (
                <FavoriteCard key={fav.id} favorite={fav}>
                  {isOwner && (
                    <button className="btn btn-ghost" onClick={() => handleRemove(fav)}>Quitar de la colección</button>
                  )}
                </FavoriteCard>
              ))}
            </div>
          )}
        </>
      )}
    </section>
  )
}
