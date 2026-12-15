import { apiGet } from './api'

// pide al backend el tiempo por horas de unas coordenadas
export const getWeather = (latitude, longitude) =>
  apiGet(`/weather?latitude=${latitude}&longitude=${longitude}&timezone=auto`)

// busca ciudades por nombre con el buscador gratuito de Open-Meteo (no necesita clave).
// devuelve una lista; si no hay resultados, la lista está vacía.
export async function searchCities(name) {
  let response

  try {
    response = await fetch(
      `https://geocoding-api.open-meteo.com/v1/search?name=${encodeURIComponent(name)}&count=5&language=es`
    )
  } catch {
    throw new Error('No se puede buscar la ciudad. Comprueba tu conexión')
  }

  if (!response.ok) throw new Error('No se ha podido buscar la ciudad')

  const data = await response.json()
  return data.results ?? [] // si no hay resultados, la API no envía results
}