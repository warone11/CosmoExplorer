// import de React y hooks necesarios
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import ApodCard from '../components/ApodCard'
import Status from '../components/Status'
import { getApodList } from '../services/nasaService'

const PER_PAGE = 12 // número de publicaciones por página
const MIN_DATE = '1995-06-16' // fecha de la primera publicación de NASA APOD

export default function Gallery() {
  const navigate = useNavigate()
  const [items, setItems] = useState([])
  const [page, setPage] = useState(1)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [attempt, setAttempt] = useState(0)
  const [date, setDate] = useState('')

  const today = new Date().toISOString().slice(0, 10)

  // carga el listado cada vez que cambia la página o se pulsa "Reintentar"
  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError('')

    getApodList(page, PER_PAGE)
      .then((data) => { 
            if (!cancelled) setItems(data) 
            })

      .catch((e) => { 
            if (!cancelled) setError(e.message) 
            })

      .finally(() => {
                    if (!cancelled) setLoading(false) 
                    })

    return () => { cancelled = true }
  }, [page, attempt])

  // al buscar por fecha, abrimos directamente la vista de detalle de ese día
  function handleSearch(e) {
    e.preventDefault()
    if (date) navigate(`/galeria/${date}`)
  }

  return (
    <section>
      <h1>Galería</h1>

      <form className="date-search" onSubmit={handleSearch}>
        <label>
          Buscar por fecha
          <input
            type="date"
            value={date}
            min={MIN_DATE}
            max={today}
            onChange={(e) => setDate(e.target.value)}
            required
          />
        </label>
        <button className="btn" type="submit">Buscar</button>
      </form>

      <Status loading={loading} error={error} onRetry={() => setAttempt(attempt + 1)} />

      {!loading && !error && (
        <>
          <div className="apod-grid">
            {items.map((apod) => <ApodCard key={apod.date} apod={apod} />)}
          </div>

          <div className="pager">
            <button className="btn btn-ghost" disabled={page === 1} onClick={() => setPage(page - 1)}>
              Anterior
            </button>
            <span>Página {page}</span>
            <button className="btn btn-ghost" disabled={items.length < PER_PAGE} onClick={() => setPage(page + 1)}>
              Siguiente
            </button>
          </div>
        </>
      )}
    </section>
  )
}