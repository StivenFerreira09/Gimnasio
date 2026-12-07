import iconoPesa from '../assets/icono-pesa.svg'
import './Logo.css'

// Logo de Gymrat: cuadro verde con la pesa y el nombre
function Logo() {
  return (
    <span className="logo">
      <span className="logo-marca">
        <img src={iconoPesa} alt="" width="22" height="22" />
      </span>
      <span className="logo-texto">Gymrat</span>
    </span>
  )
}

export default Logo