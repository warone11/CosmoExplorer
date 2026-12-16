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

  // inicia sesión con un token que ya nos ha dado el backend (login con Google o GitHub)
  async function loginWithToken(token) {
    tokenStorage.set(token)
    try {
      setUser(await authService.me())
    } catch (e) {
      tokenStorage.clear()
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
    <AuthContext.Provider value={{ user, loading, isAdmin, isAuthenticated: !!user, login, loginWithToken, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)