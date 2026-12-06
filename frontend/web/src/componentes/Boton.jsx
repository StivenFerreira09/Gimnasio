import './Boton.css'

// Botón reutilizable.
// variante: "primario" (verde, por defecto), "secundario" (borde) o "peligro" (rojo).
// Recibe además cualquier propiedad normal de un botón (type, onClick, disabled...).
function Boton({ variante = 'primario', children, ...propiedades }) {
  return (
    <button className={`boton boton-${variante}`} {...propiedades}>
      {children}
    </button>
  )
}

export default Boton