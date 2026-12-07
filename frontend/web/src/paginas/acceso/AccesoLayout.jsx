import Logo from '../../componentes/Logo.jsx'
import panelMarca from '../../assets/panel-marca.png'
import './Acceso.css'

// Estructura común de las pantallas de acceso
// a la izquierda, el panel con la foto, el logo y el lema; a la derecha, la tarjeta del formulario.
// En celular el panel se oculta y el logo queda encima de la tarjeta.
function AccesoLayout({ children }) {
  return (
    <div className="acceso">
      <aside className="acceso-panel" style={{ backgroundImage: `url(${panelMarca})` }}>
        <Logo />
        <div className="acceso-panel-lema">
          <span className="acceso-panel-barra" />
          <p>
            Gestiona tu gimnasio
            <br />
            en un solo lugar.
          </p>
        </div>
      </aside>

      <main className="acceso-contenido">
        <div className="acceso-logo-movil">
          <Logo />
        </div>
        <div className="acceso-tarjeta">{children}</div>
      </main>
    </div>
  )
}

export default AccesoLayout