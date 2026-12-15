import { useEffect, useState } from 'react'
import CitySearch from '../components/CitySearch'
import Status from '../components/Status'
import WeatherPanel from '../components/WeatherPanel'
import { getWeather } from '../services/weatherService'

// pagina del tiempo: el usuario elige un lugar y se muestran sus datos meteorológicos.
export default function Weather() {
  const [place, setPlace] = useState(null) // lugar elegido
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [attempt, setAttempt] = useState(0) // sirve para volver a intentar la carga

  // cada vez que se elige un lugar (o se pulsa "Reintentar"), pedimos el tiempo al backend
  useEffect(() => {
    if (!place) return

    let cancelled = false
    setLoading(true)
    setError('')
    setData(null)

    getWeather(place.latitude, place.longitude)
      .then((result) => { if (!cancelled) setData(result) })
      .catch((e) => { if (!cancelled) setError(e.message) })
      .finally(() => { if (!cancelled) setLoading(false) })

    return () => { cancelled = true }
  }, [place, attempt])

  return (
    <section>
      <h1>Tiempo</h1>

      <CitySearch onSelect={setPlace} />

      {!place && <p className="muted">Busca una ciudad para ver su previsión y saber si es buena noche para observar el cielo.</p>}

      <Status loading={loading} error={error} onRetry={() => setAttempt(attempt + 1)} />

      {data && <WeatherPanel place={place} data={data} />}
    </section>
  )
}