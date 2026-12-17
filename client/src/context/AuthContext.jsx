import { createContext, useContext, useEffect, useState } from 'react'
import { authService } from '../services/authService'
import { tokenStorage } from '../services/api'

const AuthContext = createContext(null)

// guarda quién ha iniciado sesión y ofrece login y logout a toda la aplicación.
export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true) // true mientras comprobamos si hay una sesión guardada

  // al abrir la web, si hay un token guardado, recuperamos el usuario con /api/auth/me
  useEffect(() => {
    if (!tokenStorage.get()) {
      setLoading(false)
      return
    }

    authService
      .me()
      .then(setUser)
      .catch(() => tokenStorage.clear())
      .finally(() => setLoading(false))
  }, [])

  async function login(username, password) {
    const data = await authService.login(username, password)
    tokenStorage.set(data.token)
    try {
      setUser(await authService.me())
    } catch (e) {
      tokenStorage.clear()
      throw e
    }
  }

  // Inicia sesión utilizando el token JWT recibido desde OAuth2.
  async function loginWithOAuth(token) {

    // Guardamos el token de autenticación en el navegador.
    tokenStorage.set(token)

    try {

      // Recuperamos los datos del usuario autenticado desde Spring Boot.
      const currentUser = await authService.me()

      // Actualizamos el usuario global de la aplicación.
      setUser(currentUser)

    } catch (e) {

      // Si falla la autenticación, eliminamos el token guardado.
      tokenStorage.clear()

      // Dejamos la sesión sin usuario autenticado.
      setUser(null)

      // Propagamos el error para que la página pueda mostrarlo.
      throw e
    }
  }

// Inicia sesión utilizando el JWT generado por OAuth2.
  async function loginWithOAuth(token) {

    // Guardamos el token recibido desde Spring Boot.
    tokenStorage.set(token)

    try {
      // Recuperamos los datos del usuario autenticado.
      const currentUser = await authService.me()

      if (!currentUser?.username) {
        throw new Error('No se pudo identificar al usuario')
      }

      setUser(currentUser)

    } catch (e) {

      // Si el token no es válido, eliminamos la sesión.
      tokenStorage.clear()
      setUser(null)
      throw e
    }
}



  function logout() {
    tokenStorage.clear()
    setUser(null)
  }

  // el rol puede llegar como texto o como objeto
  const roleName = typeof user?.role === 'object' ? user.role?.name : user?.role
  const isAdmin = roleName === 'ROLE_ADMIN'

  return (
  <AuthContext.Provider value={{user,loading,isAdmin,isAuthenticated: !!user,login,loginWithOAuth,logout}}>      
  {children}
  </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)