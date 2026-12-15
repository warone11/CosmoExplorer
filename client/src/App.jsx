import { Routes, Route } from 'react-router-dom'
import Navbar from './components/Navbar'
import Footer from './components/Footer'
import Home from './pages/Home'
import Gallery from './pages/Gallery'
import Weather from './pages/Weather'
import Login from './pages/Login'
import Register from './pages/Register'
import NotFound from './pages/NotFound'
import ApodDetail from './pages/ApodDetail'

export default function App() {
  return (
    <>
      <Navbar />
      <main className="container">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/galeria" element={<Gallery />} />
          <Route path="/galeria/:date" element={<ApodDetail />} />
          <Route path="/tiempo" element={<Weather />} />
          <Route path="/login" element={<Login />} />
          <Route path="/registro" element={<Register />} />
          <Route path="*" element={<NotFound />} />
        </Routes>
      </main>
      <Footer />
    </>
  )
}