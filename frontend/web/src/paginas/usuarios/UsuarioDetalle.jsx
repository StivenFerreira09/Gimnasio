import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import cliente, { obtenerMensajeError } from '../../api/cliente.js'
import { useAuth } from '../../contexto/AuthContext.jsx'
import Boton from '../../componentes/Boton.jsx'
import Aviso from '../../componentes/Aviso.jsx'
import Insignia from '../../componentes/Insignia.jsx'
import CambiarRolModal from './CambiarRolModal.jsx'
import { COLOR_ESTADO, COLOR_ROL } from './colores.js'
import './Usuarios.css'

// Usuario – detalle. Se abre desde "Ver" en la lista de usuarios.
// Muestra los datos del usuario y permite cambiarle el rol.
function UsuarioDetalle() {
  const { idUsuario } = useParams() // el id viene en la dirección: /usuarios/5
  const { sesion } = useAuth()
  const navegar = useNavigate()

  const [usuario, setUsuario] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [exito, setExito] = useState('')
  const [cambiandoRol, setCambiandoRol] = useState(false)

  // Al abrir la pantalla se piden los datos del usuario
  useEffect(() => {
    async function cargarUsuario() {
      try {
        const respuesta = await cliente.get(`/autenticacion/usuarios/${idUsuario}`)
        setUsuario(respuesta.data.data)
      } catch (e) {
        // Ej.: el usuario no existe (404)
        setError(obtenerMensajeError(e))
      } finally {
        setCargando(false)
      }
    }
    cargarUsuario()
  }, [idUsuario])

  // Cuando el backend confirma el cambio, se muestran los datos nuevos
  function rolCambiado(usuarioGuardado) {
    setUsuario(usuarioGuardado)
    setExito(`Rol de ${usuarioGuardado.nombre} cambiado a ${usuarioGuardado.rol}.`)
    setCambiandoRol(false)
  }

  if (cargando) {
    return <p className="usuarios-mensaje">Cargando usuario...</p>
  }

  // Si no se pudo cargar, se muestra el error con el enlace para volver
  if (!usuario) {
    return (
      <section className="usuarios">
        <Aviso tipo="error">{error}</Aviso>
        <Link className="usuarios-accion" to="/usuarios">
          Volver a usuarios
        </Link>
      </section>
    )
  }

  // Nadie puede cambiar su propio rol
  const esUnoMismo = usuario.idUsuario === sesion.idUsuario

  return (
    <section className="usuarios">
      <div className="usuarios-encabezado">
        <div>
          <p className="usuarios-migas">
            <Link to="/usuarios">Usuarios</Link> / Detalle
          </p>
          <h1>{usuario.nombre}</h1>
          <p className="usuarios-subtitulo">Documento {usuario.documento}</p>
        </div>
        <div className="usuarios-botones">
          <Boton variante="secundario" onClick={() => navegar('/usuarios')}>
            Volver a usuarios
          </Boton>
          {!esUnoMismo && <Boton onClick={() => setCambiandoRol(true)}>Cambiar rol</Boton>}
        </div>
      </div>

      <div className="usuarios-tarjeta">
        <h2>Datos personales</h2>
        <div className="usuarios-insignias">
          <Insignia tipo={COLOR_ESTADO[usuario.estado]}>{usuario.estado}</Insignia>
          <Insignia tipo={COLOR_ROL[usuario.rol]}>{usuario.rol}</Insignia>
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
        {/* Se explica por qué no aparece "Cambiar rol" en el propio perfil */}
        {esUnoMismo && <p className="usuarios-nota">Este es tu usuario: tu rol solo lo puede cambiar otro administrador.</p>}
      </div>

      {cambiandoRol && (
        <CambiarRolModal usuario={usuario} alCerrar={() => setCambiandoRol(false)} alCambiar={rolCambiado} />
      )}

      {exito && (
        <Aviso tipo="exito" alCerrar={() => setExito('')} className="usuarios-aviso-flotante">
          {exito}
        </Aviso>
      )}
    </section>
  )
}

export default UsuarioDetalle