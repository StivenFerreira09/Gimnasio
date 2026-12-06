import './CampoTexto.css'

// Campo de formulario con su etiqueta y, si hay, su mensaje de error.
// id: identifica el campo y une la etiqueta con el input (al tocar la etiqueta se enfoca el campo).
// error: texto que se muestra debajo en rojo, por ejemplo los details que devuelve el backend.
// Recibe además cualquier propiedad normal de un input (type, value, onChange, required...).
function CampoTexto({ id, etiqueta, error, ...propiedades }) {
  return (
    <div className="campo">
      <label htmlFor={id}>{etiqueta}</label>
      <input id={id} className={error ? 'campo-input con-error' : 'campo-input'} {...propiedades} />
      {error && <span className="campo-error">{error}</span>}
    </div>
  )
}

export default CampoTexto