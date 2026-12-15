// los datos de Open-Meteo pueden traer huecos (null), así que solo contamos los números.
const solo = (valores) => valores.filter((v) => typeof v === 'number')
const suma = (valores) => solo(valores).reduce((a, b) => a + b, 0)
const media = (valores) => {
  const n = solo(valores)
  return n.length ? suma(n) / n.length : 0
}
const maximo = (valores) => {
  const n = solo(valores)
  return n.length ? Math.max(...n) : 0
}
const minimo = (valores) => {
  const n = solo(valores)
  return n.length ? Math.min(...n) : null
}

// devuelve la fecha y hora actual en la zona horaria del lugar, con el mismo formato
// que usa la API en "time": 2026-12-15T14:00
function horaActual(timezone) {
  const formatear = (zona) =>
    new Intl.DateTimeFormat('en-CA', {
      timeZone: zona,
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      hourCycle: 'h23',
    }).formatToParts(new Date())

  let partes
  try {
    partes = formatear(timezone)
  } catch {
    partes = formatear(undefined) // si la zona no es válida, usamos la del dispositivo
  }
  const p = Object.fromEntries(partes.map((x) => [x.type, x.value]))
  return `${p.year}-${p.month}-${p.day}T${p.hour}:00`
}

// valora una noche para observar el cielo según sus horas (de 21:00 a 04:00)
function valorarNoche(datos) {
  const nubes = media(datos.nubes)
  const lluvia = suma(datos.lluvia)
  const viento = maximo(datos.viento)
  const visibilidad = minimo(datos.visibilidad) // en metros

  let nivel = 'buena'
  let texto = 'Cielo despejado y buena visibilidad. Es una gran noche para observar.'

  if (lluvia > 0.2 || nubes >= 70 || (visibilidad !== null && visibilidad < 8000)) {
    nivel = 'mala'
    texto = 'Mucha nubosidad, lluvia o poca visibilidad. Mejor dejarlo para otra noche.'
  } else if (nubes >= 30 || viento >= 30 || (visibilidad !== null && visibilidad < 15000)) {
    nivel = 'regular'
    texto = 'Se podrá ver algo, pero con nubes, viento o algo de bruma. Elige un buen sitio y abrígate.'
  }

  return { nivel, texto, nubes, lluvia, viento }
}

const NOMBRE_NIVEL = { buena: 'Buena', regular: 'Regular', mala: 'Poco recomendable' }

const nombreDia = (fecha) =>
  new Date(`${fecha}T12:00`).toLocaleDateString('es-ES', { weekday: 'short', day: 'numeric', month: 'short' })

// ---------- componente ----------
// Panel con las condiciones actuales, la recomendación de la noche y la previsión por días.
export default function WeatherPanel({ place, data }) {
  const h = data?.hourly
  if (!h?.time?.length) {
    return <p className="status">No hay datos meteorológicos para este lugar.</p>
  }

  const ahora = horaActual(data.timezone)
  const hoy = ahora.slice(0, 10)
  const indiceActual = Math.max(h.time.indexOf(ahora), 0)

  // condiciones de la hora actual
  const actual = {
    temperatura: h.temperature_2m[indiceActual],
    nubes: h.cloud_cover[indiceActual],
    viento: h.wind_speed_10m[indiceActual],
    lluvia: h.precipitation[indiceActual],
    visibilidad: h.visibility[indiceActual],
  }

  // resumen de cada día y valoración de su noche
  const fechas = [...new Set(h.time.map((t) => t.slice(0, 10)))]
  const dias = fechas.map((fecha) => {
    const indices = h.time.map((t, i) => (t.startsWith(fecha) ? i : -1)).filter((i) => i >= 0)
    const temps = indices.map((i) => h.temperature_2m[i])

    // La noche va de las 21:00 de ese día a las 04:00 del siguiente (8 horas seguidas)
    const inicio = h.time.indexOf(`${fecha}T21:00`)
    const horasNoche = inicio >= 0 ? h.time.map((_, i) => i).slice(inicio, inicio + 8) : []
    const noche = horasNoche.length >= 3
      ? valorarNoche({
          nubes: horasNoche.map((i) => h.cloud_cover[i]),
          lluvia: horasNoche.map((i) => h.precipitation[i]),
          viento: horasNoche.map((i) => h.wind_speed_10m[i]),
          visibilidad: horasNoche.map((i) => h.visibility[i]),
        })
      : null

    return {
      fecha,
      max: maximo(temps),
      min: minimo(temps),
      lluvia: suma(indices.map((i) => h.precipitation[i])),
      noche,
      finNoche: inicio + 8,
    }
  })

  // La noche que mostramos arriba: la primera que todavía no ha terminado
  const noches = dias.filter((d) => d.noche)
  const proxima = noches.find((d) => d.finNoche > indiceActual) ?? noches[0]

  const lugar = [place.name, place.region].filter(Boolean).join(', ') + (place.country ? ` (${place.country})` : '')

  return (
    <div className="weather-panel">
      <h2>{lugar}</h2>

      {proxima && (
        <section className={`recommendation recommendation-${proxima.noche.nivel}`}>
          <p className="eyebrow">
            {proxima.fecha === hoy ? 'Esta noche' : `Noche del ${nombreDia(proxima.fecha)}`}
          </p>
          <h3>{NOMBRE_NIVEL[proxima.noche.nivel]} para observar el cielo</h3>
          <p>{proxima.noche.texto}</p>
          <p className="muted">
            Nubosidad media {Math.round(proxima.noche.nubes)} % · Viento máx. {Math.round(proxima.noche.viento)} km/h ·
            Lluvia {proxima.noche.lluvia.toFixed(1)} mm
          </p>
        </section>
      )}

      <section>
        <h3>Ahora mismo</h3>
        <div className="weather-now">
          <div className="weather-item">
            <span className="muted">Temperatura</span>
            <strong>{Math.round(actual.temperatura)} °C</strong>
          </div>
          <div className="weather-item">
            <span className="muted">Nubosidad</span>
            <strong>{Math.round(actual.nubes)} %</strong>
            <div className="bar" role="presentation"><div style={{ width: `${actual.nubes}%` }} /></div>
          </div>
          <div className="weather-item">
            <span className="muted">Viento</span>
            <strong>{Math.round(actual.viento)} km/h</strong>
          </div>
          <div className="weather-item">
            <span className="muted">Precipitación</span>
            <strong>{Number(actual.lluvia).toFixed(1)} mm</strong>
          </div>
          <div className="weather-item">
            <span className="muted">Visibilidad</span>
            <strong>{(actual.visibilidad / 1000).toFixed(1)} km</strong>
          </div>
        </div>
      </section>

      <section>
        <h3>Previsión por días</h3>
        <ul className="forecast">
          {dias.map((d) => (
            <li key={d.fecha} className="day">
              <strong>{nombreDia(d.fecha)}</strong>
              <span>{Math.round(d.max)}° / {d.min === null ? '–' : Math.round(d.min)}°</span>
              <span className="muted">Lluvia {d.lluvia.toFixed(1)} mm</span>
              {d.noche && (
                <span className={`badge badge-${d.noche.nivel}`}>
                  Noche: {NOMBRE_NIVEL[d.noche.nivel]}
                </span>
              )}
            </li>
          ))}
        </ul>
      </section>
    </div>
  )
}