import { useEffect, useState } from 'react'
import cliente, { obtenerMensajeError } from '../../api/cliente.js'
import Aviso from '../../componentes/Aviso.jsx'
import Insignia from '../../componentes/Insignia.jsx'
import { COLOR_ESTADO } from '../usuarios/colores.js'
import '../usuarios/Usuarios.css'

// Mi información (H1). La abre el Cliente desde la tarjeta del usuario en el menú.
// Muestra sus datos personales; solo los consulta (RES-09): si algo está mal,
// lo corrige la recepción (RF-04).
function MiInformacion() {
  const [usuario, setUsuario] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')

  // Al abrir la pantalla se piden los datos de quien tiene la sesión iniciada
  useEffect(() => {
    async function cargarPerfil() {
      try {
        const respuesta = await cliente.get('/autenticacion/perfil')
        setUsuario(respuesta.data.data)
      } catch (e) {
        setError(obtenerMensajeError(e))
      } finally {
        setCargando(false)
      }
    }
    cargarPerfil()
  }, [])

  if (cargando) {
    return <p className="usuarios-mensaje">Cargando tu información...</p>
  }

  if (!usuario) {
    return (
      <section className="usuarios">
        <div className="usuarios-encabezado">
          <h1>Mi información</h1>
        </div>
        <Aviso tipo="error">{error || 'No se pudo cargar tu información.'}</Aviso>
      </section>
    )
  }

  return (
    <section className="usuarios">
      <div className="usuarios-encabezado">
        <div>
          <h1>Mi información</h1>
          <p className="usuarios-subtitulo">Tus datos registrados en el gimnasio.</p>
        </div>
      </div>

      <div className="usuarios-tarjeta">
        <h2>{usuario.nombre}</h2>
        <div className="usuarios-insignias">
          <Insignia tipo={COLOR_ESTADO[usuario.estado]}>{usuario.estado}</Insignia>
        </div>
        <dl className="usuarios-datos">
          <div>
            <dt>Documento</dt>
            <dd>{usuario.documento}</dd>
          </div>
          <div>
            <dt>Teléfono</dt>
            {/* Sin dato: en gris, para que no se lea como un valor registrado */}
            <dd className={usuario.telefono ? undefined : 'usuarios-sin-dato'}>{usuario.telefono || 'Sin teléfono'}</dd>
          </div>
          <div>
            <dt>Correo</dt>
            <dd>{usuario.correo}</dd>
          </div>
        </dl>
        <p className="usuarios-nota">Si algún dato no es correcto, pídele a la recepción que lo actualice.</p>
      </div>
    </section>
  )
}

export default MiInformacion