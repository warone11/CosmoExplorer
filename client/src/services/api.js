export const API_URL = '/api'

// hace una petición GET y devuelve el JSON.
// si algo falla, lanza un error con un mensaje que se pueda enseñar al usuario.
export async function apiGet(path) {
  let response

  try {
    response = await fetch(API_URL + path)
  } catch {
    throw new Error('No se puede conectar con el servidor')
  }

  if (!response.ok) {
    let message = 'No se ha podido conectar con el servidor'
    try {
      const data = await response.json()
      if (data.error) message = data.error
    } catch {
      // si la respuesta no es JSON, nos quedamos con el mensaje por defecto
    }
    throw new Error(message)
  }

  return response.json()
}