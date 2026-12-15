import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// esto es para que el proxy funcione y no haya problemas de CORS al hacer peticiones a la API del backend
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
