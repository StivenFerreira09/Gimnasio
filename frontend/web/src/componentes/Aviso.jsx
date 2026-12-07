import './Aviso.css'

// Ícono de cada tipo de aviso
const ICONOS = { exito: '✓', error: '⚠', info: 'i' }

// Aviso de confirmación, error o información
// tipo: "exito", "error" o "info".
// alCerrar: si se pasa, muestra la ✕ para cerrarlo.
// className: clases extra, por ejemplo para mostrarlo flotante en una esquina.
function Aviso({ tipo = 'info', children, alCerrar, className = '' }) {
  return (
    <div className={`aviso aviso-${tipo} ${className}`} role={tipo === 'error' ? 'alert' : 'status'}>
      <span className="aviso-icono" aria-hidden="true">
        {ICONOS[tipo]}
      </span>
      <div className="aviso-texto">{children}</div>
      {alCerrar && (
        <button type="button" className="aviso-cerrar" aria-label="Cerrar" onClick={alCerrar}>
          ✕
        </button>
      )}
    </div>
  )
}

export default Aviso