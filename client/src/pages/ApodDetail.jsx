import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import ApodMedia from '../components/ApodMedia'
import Status from '../components/Status'
import { getApodByDate } from '../services/nasaService'

// esta página muestra el detalle de una publicación concreta, que se obtiene por fecha y la fecha se obtiene de la URL useParams
export default function ApodDetail() {
  const { date } = useParams()
  const [apod, setApod] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError('')
    setApod(null)

    getApodByDate(date)
      .then((data) => { if (!cancelled) setApod(data) })
      .catch((e) => { if (!cancelled) setError(e.message) })
      .finally(() => { if (!cancelled) setLoading(false) })

    return () => { cancelled = true }
  }, [date, attempt])

  // devuelve a la galería al pulsar "Volver al explorador"
  return (
    <section className="apod-detail">
      <Link to="/galeria">◀ Volver al explorador</Link>

      <Status loading={loading} error={error} onRetry={() => setAttempt(attempt + 1)} />

      {apod && (
        <article>
          <p className="muted">{apod.date}</p>
          <h1>{apod.title}</h1>
          <ApodMedia apod={apod} />
          <p className="apod-explanation">{apod.explanation}</p>
          {apod.copyright && <p className="muted">© {apod.copyright}</p>}
        </article>
      )}
    </section>
  )
}