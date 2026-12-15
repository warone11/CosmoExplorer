import { Component } from 'react'

// Evita que un error al pintar una página deje toda la web en blanco.
// Si cambia resetKey (por ejemplo, al navegar a otra ruta) se vuelve a intentar.
export default class ErrorBoundary extends Component {
  state = { error: null }

  static getDerivedStateFromError(error) {
    return { error }
  }

  componentDidCatch(error, info) {
    console.error('Error al pintar la página:', error, info)
  }

  componentDidUpdate(prevProps) {
    if (this.state.error && prevProps.resetKey !== this.props.resetKey) {
      this.setState({ error: null })
    }
  }

  render() {
    if (this.state.error) {
      return (
        <section>
          <h1>Algo ha fallado</h1>
          <p>No se ha podido mostrar esta página. Puedes volver a intentarlo.</p>
          <button className="btn" onClick={() => this.setState({ error: null })}>Reintentar</button>
        </section>
      )
    }
    return this.props.children
  }
}
