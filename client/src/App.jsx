import { Routes, Route, useLocation } from 'react-router-dom'
import Navbar from './components/Navbar'
import Footer from './components/Footer'
import Home from './pages/Home'
import Gallery from './pages/Gallery'
import Weather from './pages/Weather'
import Login from './pages/Login'
import Register from './pages/Register'
import NotFound from './pages/NotFound'
import ApodDetail from './pages/ApodDetail'
import AdminRoute from './components/AdminRoute'
import Admin from './pages/Admin'
import ErrorBoundary from './components/ErrorBoundary'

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
          <Route path="/registro" element={<Register />} />
          <Route path="/admin" element={<AdminRoute><Admin /></AdminRoute>} />
          <Route path="*" element={<NotFound />} />
        </Routes>
        </ErrorBoundary>
      </main>
      <Footer />
    </>
  )
}