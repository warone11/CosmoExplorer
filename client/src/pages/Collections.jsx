import { useEffect, useState } from 'react'
import CollectionCard from '../components/CollectionCard'
import CollectionForm from '../components/CollectionForm'
import Status from '../components/Status'
import { createCollection, getMyCollections } from '../services/collectionService'

// página con las colecciones del usuario y el formulario para crear una nueva
export default function Collections() {
  const [collections, setCollections] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [attempt, setAttempt] = useState(0)
  const [creating, setCreating] = useState(false)

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError('')

    getMyCollections()
      .then((data) => { if (!cancelled) setCollections(data) })
      .catch((e) => { if (!cancelled) setError(e.message) })
      .finally(() => { if (!cancelled) setLoading(false) })

    return () => { cancelled = true }
  }, [attempt])

  async function handleCreate(data) {
    const created = await createCollection(data)
    setCollections((list) => [created, ...list])
    setCreating(false)
  }

  return (
    <section>
      <div className="page-head">
        <h1>Mis colecciones</h1>
        {!creating && <button className="btn" onClick={() => setCreating(true)}>Nueva colección</button>}
      </div>

      {creating && (
        <div className="panel">
          <h2>Nueva colección</h2>
          <CollectionForm submitLabel="Crear colección" onSubmit={handleCreate} onCancel={() => setCreating(false)} />
        </div>
      )}

      <Status loading={loading} error={error} onRetry={() => setAttempt(attempt + 1)} />

      {!loading && !error && collections.length === 0 && !creating && (
        <p className="muted">Aún no tienes colecciones. Crea una y ve añadiendo tus imágenes favoritas.</p>
      )}

      {!loading && !error && collections.length > 0 && (
        <div className="apod-grid">
          {collections.map((c) => <CollectionCard key={c.id} collection={c} />)}
        </div>
      )}
    </section>
  )
}
