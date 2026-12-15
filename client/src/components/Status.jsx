// muestra el mensaje de carga o de error. Si no hay ninguno de los dos, no pinta nada.
export default function Status({ loading, error, onRetry }) {
  if (loading) {
    return <p className="status" role="status">Cargando…</p>
  }

  if (error) {
    return (
      <div className="status status-error" role="alert">
        <p>{error}</p>
        {onRetry && <button className="btn btn-ghost" onClick={onRetry}>Reintentar</button>}
      </div>
    )
  }

  return null
}