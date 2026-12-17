import { Routes, Route, useLocation } from 'react-router-dom'
import Navbar from './components/Navbar'
import Footer from './components/Footer'
import Home from './pages/Home'
import Gallery from './pages/Gallery'
import Weather from './pages/Weather'
import Login from './pages/Login'
import Register from './pages/Register'
import OAuthCallback from './pages/OAuthCallback'
import NotFound from './pages/NotFound'
import ApodDetail from './pages/ApodDetail'
import AdminRoute from './components/AdminRoute'
import Admin from './pages/Admin'
import ErrorBoundary from './components/ErrorBoundary'
import ProtectedRoute from './components/ProtectedRoute'
import Favorites from './pages/Favorites'
import Collections from './pages/Collections'
import CollectionDetail from './pages/CollectionDetail'
import Community from './pages/Community'
import OAuthCallback from './pages/OAuthCallback'


export default function App() {
  const location = useLocation()
  return (
    <>
      <Navbar />
      <main className="container">
        <ErrorBoundary resetKey={location.pathname}>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/galeria" element={<Gallery />} />
          <Route path="/galeria/:date" element={<ApodDetail />} />
          <Route path="/tiempo" element={<Weather />} />
          <Route path="/login" element={<Login />} />
          {/* Página que recibe el token tras autenticarse con OAuth2 */}
          <Route path="/oauth2/callback" element={<OAuthCallback />}/>
          <Route path="/registro" element={<Register />} />
          <Route path="/oauth2/callback" element={<OAuthCallback />} />
          <Route path="/favoritos" element={<ProtectedRoute><Favorites /></ProtectedRoute>} />
          <Route path="/colecciones" element={<ProtectedRoute><Collections /></ProtectedRoute>} />
          <Route path="/colecciones/:id" element={<ProtectedRoute><CollectionDetail /></ProtectedRoute>} />
          <Route path="/comunidad" element={<ProtectedRoute><Community /></ProtectedRoute>} />
          <Route path="/admin" element={<AdminRoute><Admin /></AdminRoute>} />
          <Route path="*" element={<NotFound />} />
          {/* Ruta que recibe la respuesta de OAuth2 */}
          <Route path="/oauth2/callback"element={<OAuthCallback/>}/>
        </Routes>
        </ErrorBoundary>
      </main>
      <Footer />
    </>
  )
}