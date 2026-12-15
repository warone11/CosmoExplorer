import { useState } from 'react'
import { searchCities } from '../services/weatherService'

// buscador de ciudad. Cuando el usuario elige un lugar, avisa con onSelect({ name, region, country, latitude, longitude }).
export default function CitySearch({ onSelect }) {
  const [text, setText] = useState('')
  const [results, setResults] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [searched, setSearched] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()
    const name = text.trim()
    if (name.length < 2) {
      setError('Escribe al menos 2 letras')
      return
    }

    setLoading(true)
    setError('')
    setSearched(false)
    try {
      setResults(await searchCities(name))
      setSearched(true)
    } catch (err) {
      setError(err.message)
      setResults([])
    } finally {
      setLoading(false)
    }
  }

  function choose(city) {
    setResults([])
    setSearched(false)
    onSelect({
      name: city.name,
      region: city.admin1,
      country: city.country,
      latitude: city.latitude,
      longitude: city.longitude,
    })
  }

  // usa la ubicación del dispositivo
  function useMyLocation() {
    if (!navigator.geolocation) {
      setError('Tu navegador no permite usar la ubicación')
      return
    }
    setError('')
    navigator.geolocation.getCurrentPosition(
      (pos) => onSelect({ name: 'Mi ubicación', latitude: pos.coords.latitude, longitude: pos.coords.longitude }),
      () => setError('No se ha podido obtener tu ubicación')
    )
  }

  return (
    <div className="city-search">
      <form onSubmit={handleSubmit}>
        <label>
          Ciudad
          <input
            type="text"
            value={text}
            onChange={(e) => setText(e.target.value)}
            placeholder="Por ejemplo: Sevilla"
          />
        </label>
        <button className="btn" type="submit" disabled={loading}>Buscar</button>
        <button className="btn btn-ghost" type="button" onClick={useMyLocation}>Usar mi ubicación</button>
      </form>

      {loading && <p className="status" role="status">Buscando…</p>}
      {error && <p className="status status-error" role="alert">{error}</p>}
      {searched && results.length === 0 && <p className="status">No se han encontrado ciudades con ese nombre.</p>}

      {results.length > 0 && (
        <ul className="city-results">
          {results.map((city) => (
            <li key={city.id}>
              <button type="button" onClick={() => choose(city)}>
                <strong>{city.name}</strong>
                <span className="muted">{[city.admin1, city.country].filter(Boolean).join(', ')}</span>
              </button>
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}