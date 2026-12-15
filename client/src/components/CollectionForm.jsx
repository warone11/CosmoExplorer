import { useState } from 'react'

// formulario para crear o editar una colección.
// onSubmit recibe { name, description, shared } y puede ser asíncrono; si lanza un error, se muestra.
export default function CollectionForm({ initial, submitLabel, onSubmit, onCancel }) {
  const [form, setForm] = useState({
    name: initial?.name ?? '',
    description: initial?.description ?? '',
    shared: initial?.shared ?? false,
  })
  const [error, setError] = useState('')
  const [sending, setSending] = useState(false)

  const handleChange = (e) => {
    const { name, type, checked, value } = e.target
    setForm({ ...form, [name]: type === 'checkbox' ? checked : value })
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setSending(true)
    try {
      await onSubmit({ ...form, name: form.name.trim() })
      if (!initial) setForm({ name: '', description: '', shared: false }) // al crear, limpiamos el formulario
    } catch (err) {
      setError(err.message)
    } finally {
      setSending(false)
    }
  }

  return (
    <form className="collection-form" onSubmit={handleSubmit}>
      <label>
        Nombre
        <input name="name" value={form.name} onChange={handleChange} maxLength={100} required />
      </label>
      <label>
        Descripción (opcional)
        <textarea name="description" rows={3} maxLength={255} value={form.description} onChange={handleChange} />
      </label>
      <label className="check">
        <input name="shared" type="checkbox" checked={form.shared} onChange={handleChange} />
        Compartir con la comunidad (otros usuarios podrán verla)
      </label>
      {error && <p className="status status-error" role="alert">{error}</p>}
      <div className="form-actions">
        <button className="btn" type="submit" disabled={sending || !form.name.trim()}>{submitLabel}</button>
        {onCancel && <button className="btn btn-ghost" type="button" onClick={onCancel}>Cancelar</button>}
      </div>
    </form>
  )
}
