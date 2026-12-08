import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import cliente, { obtenerMensajeError } from '../../api/cliente.js'
import Boton from '../../componentes/Boton.jsx'
import Aviso from '../../componentes/Aviso.jsx'
import Insignia from '../../componentes/Insignia.jsx'
import Icono from '../../componentes/Icono.jsx'
import { COLOR_ESTADO, COLOR_ROL } from './colores.js'
import './Usuarios.css'

// Usuarios. Solo la ve el Administrador.
// Muestra todos los usuarios; "Ver" abre el detalle, donde se puede cambiar el rol.
function Usuarios() {
  const navegar = useNavigate()
  const [usuarios, setUsuarios] = useState([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')

  // Al abrir la pantalla se pide la lista de usuarios
  useEffect(() => {
    async function cargarUsuarios() {
      try {
        const respuesta = await cliente.get('/autenticacion/usuarios')
        setUsuarios(respuesta.data.data)
      } catch (e) {
        setError(obtenerMensajeError(e))
      } finally {
        setCargando(false)
      }
    }
    cargarUsuarios()
  }, [])

  if (cargando) {
    return <p className="usuarios-mensaje">Cargando usuarios...</p>
  }

  return (
    <section className="usuarios">
      <div className="usuarios-encabezado">
        <h1>Usuarios</h1>
        {/* Clientes y entrenadores se registran en sus propios módulos */}
        <Boton onClick={() => navegar('/usuarios/registrar')}>+ Registrar administrador o recepcionista</Boton>
      </div>

      {/* Si no se pudo cargar la lista, solo se muestra el error: una tabla vacía haría pensar que no hay usuarios */}
      {error && <Aviso tipo="error">{error}</Aviso>}

      {!error && usuarios.length === 0 && <p className="usuarios-vacio">Todavía no hay usuarios registrados.</p>}

      {/* En computador se ve como tabla; en celular cada fila se ve como tarjeta (ver Usuarios.css) */}
      {!error && usuarios.length > 0 && (
        <table className="usuarios-tabla">
          <thead>
            <tr>
              <th>Nombre</th>
              <th>Documento</th>
              <th>Correo</th>
              <th>Rol</th>
              <th>Estado</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {usuarios.map((usuario) => (
              <tr key={usuario.idUsuario}>
                <td className="usuarios-nombre">{usuario.nombre}</td>
                <td data-etiqueta="Documento" className="usuarios-documento">
                  {usuario.documento}
                </td>
                <td data-etiqueta="Correo">{usuario.correo}</td>
                <td data-etiqueta="Rol">
                  <Insignia tipo={COLOR_ROL[usuario.rol]}>{usuario.rol}</Insignia>
                </td>
                <td data-etiqueta="Estado">
                  <Insignia tipo={COLOR_ESTADO[usuario.estado]}>{usuario.estado}</Insignia>
                </td>
                <td className="usuarios-acciones">
                  <Link className="usuarios-accion" to={`/usuarios/${usuario.idUsuario}`}>
                    <Icono nombre="ver" /> Ver
                  </Link>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}

export default Usuarios