import { useEffect, useState } from 'react'
import CollectionCard from '../components/CollectionCard'
import Status from '../components/Status'
import { getPublicCollections } from '../services/collectionService'

const PER_PAGE = 12

// colecciones que otros usuarios han decidido compartir
export default function Community() {
  const [items, setItems] = useState([])
  const [page, setPage] = useState(0) // el backend empieza en la página 0
  const [totalPages, setTotalPages] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError('')

    getPublicCollections(page, PER_PAGE, false)
      .then((data) => {
        if (cancelled) return
        setItems(data.content)
        setTotalPages(data.totalPages)
      })
      .catch((e) => { if (!cancelled) setError(e.message) })
      .finally(() => { if (!cancelled) setLoading(false) })

    return () => { cancelled = true }
  }, [page, attempt])

  return (
    <section>
      <h1>Colecciones de la comunidad</h1>
      <p className="muted">Imágenes astronómicas seleccionadas por otros exploradores.</p>

      <Status loading={loading} error={error} onRetry={() => setAttempt(attempt + 1)} />

      {!loading && !error && items.length === 0 && (
        <p className="muted">Todavía nadie ha compartido colecciones. ¡Sé el primero!</p>
      )}

      {!loading && !error && items.length > 0 && (
        <>
          <div className="apod-grid">
            {items.map((c) => <CollectionCard key={c.id} collection={c} showOwner />)}
          </div>

          <div className="pager">
            <button className="btn btn-ghost" disabled={page === 0} onClick={() => setPage(page - 1)}>
              Anterior
            </button>
            <span>Página {page + 1} de {Math.max(totalPages, 1)}</span>
            <button className="btn btn-ghost" disabled={page + 1 >= totalPages} onClick={() => setPage(page + 1)}>
              Siguiente
            </button>
          </div>
        </>
      )}
    </section>
  )
}
