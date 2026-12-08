import './Insignia.css'

// Etiqueta pequeña de color para mostrar un rol o un estado.
// tipo: "primario" (verde de marca), "exito", "info", "alerta", "peligro" o "neutro".
function Insignia({ tipo = 'neutro', children }) {
  return <span className={`insignia insignia-${tipo}`}>{children}</span>
}

export default Insignia