import { apiGet } from './api'

// listado de publicaciones de la NASA - APOD
export const getApodList = (page = 1, count = 12) =>
  apiGet(`/nasa/apod/list?page=${page}&count=${count}`)

// publicación de una fecha concreta de la NASA - APOD
export const getApodByDate = (date) => apiGet(`/nasa/apod/${date}`)