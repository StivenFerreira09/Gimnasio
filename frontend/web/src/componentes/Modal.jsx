import { useEffect, useRef } from 'react'
import './Modal.css'

// Ventana que aparece sobre la pantalla con un fondo oscuro (formularios cortos y detalles).
// titulo: texto del encabezado.
// alCerrar: se llama al tocar el fondo oscuro o al presionar Esc.
// children: contenido de la ventana (texto, campos y botones).
function Modal({ titulo, alCerrar, children }) {
  const ventana = useRef(null)

  // Al abrir, el foco del teclado pasa a la ventana; al cerrar, vuelve al botón que la abrió
  useEffect(() => {
    const anterior = document.activeElement
    ventana.current.focus()
    return () => anterior?.focus()
  }, [])

  // Cerrar con la tecla Esc
  useEffect(() => {
    function alPresionarTecla(evento) {
      if (evento.key === 'Escape') alCerrar()
    }
    document.addEventListener('keydown', alPresionarTecla)
    return () => document.removeEventListener('keydown', alPresionarTecla)
  }, [alCerrar])

  return (
    <div className="modal-fondo" onClick={alCerrar}>
      {/* stopPropagation: un clic dentro de la ventana no debe cerrarla */}
      <div
        ref={ventana}
        tabIndex={-1}
        className="modal"
        role="dialog"
        aria-modal="true"
        aria-labelledby="modal-titulo"
        onClick={(evento) => evento.stopPropagation()}
      >
        <h2 id="modal-titulo" className="modal-titulo">
          {titulo}
        </h2>
        {children}
      </div>
    </div>
  )
}

export default Modal