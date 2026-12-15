import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import ApodMedia from '../components/ApodMedia'
import FavoriteButton from '../components/FavoriteButton'
import Status from '../components/Status'
import { getApodByDate } from '../services/nasaService'

// Convierte un nodo del HTML de NASA en elementos de React.
// Solo se permiten enlaces, negrita, cursiva y saltos de línea; el resto se muestra como texto.
function convertirNodo(nodo, clave) {
  // texto normal
  if (nodo.nodeType === Node.TEXT_NODE) return nodo.textContent
  if (nodo.nodeType !== Node.ELEMENT_NODE) return null

  const hijos = Array.from(nodo.childNodes).map((hijo, i) => convertirNodo(hijo, i))

  switch (nodo.tagName) {
    case 'BR':
      return <br key={clave} />
    case 'STRONG':
    case 'B':
      return <strong key={clave}>{hijos}</strong>
    case 'EM':
    case 'I':
      return <em key={clave}>{hijos}</em>
    case 'A': {
      const href = nodo.getAttribute('href') || ''
      // solo enlaces http/https, para evitar direcciones peligrosas
      if (!/^https?:\/\//i.test(href)) return <span key={clave}>{hijos}</span>
      return <a key={clave} href={href} target="_blank" rel="noreferrer">{hijos}</a>
    }
    default:
      return <span key={clave}>{hijos}</span>
  }
}

// Muestra un texto con HTML (la explicación y el copyright que envía NASA).
function HtmlSeguro({ html = '' }) {
  // DOMParser analiza el HTML sin ejecutar scripts
  const doc = new DOMParser().parseFromString(html, 'text/html')
  return <>{Array.from(doc.body.childNodes).map((nodo, i) => convertirNodo(nodo, i))}</>
}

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

  // devuelve a la galería al pulsar "Volver a la galería"
  return (
    <section className="apod-detail">
      <Link to="/galeria">◀ Volver a la galería</Link>

      <Status loading={loading} error={error} onRetry={() => setAttempt(attempt + 1)} />

      {apod && (
        <article>
          <p className="muted">{apod.date}</p>
          <h1>{apod.title}</h1>
          <ApodMedia apod={apod} />
          <FavoriteButton apod={apod} />
          <p className="apod-explanation"><HtmlSeguro html={apod.explanation} /></p>
          {apod.copyright && <p className="muted">© <HtmlSeguro html={apod.copyright} /></p>}
        </article>
      )}
    </section>
  )
}