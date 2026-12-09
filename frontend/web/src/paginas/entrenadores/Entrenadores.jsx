import { useEffect, useState } from 'react'
import cliente, { obtenerMensajeError } from '../../api/cliente.js'
import { useAuth } from '../../contexto/AuthContext.jsx'
import Aviso from '../../componentes/Aviso.jsx'
import CambiarEstadoEntrenador from './CambiarEstadoEntrenador.jsx'
import HorarioEntrenador from './HorarioEntrenador.jsx'
import EditarEntrenador from './EditarEntrenador.jsx'
import EntrenadorDetalle from './EntrenadorDetalle.jsx'
import RegistrarEntrenador from './RegistrarEntrenador.jsx'
import Boton from '../../componentes/Boton.jsx'
import Insignia from '../../componentes/Insignia.jsx'
import '../usuarios/Usuarios.css'

function Entrenadores() {
  const { sesion, tienePermiso } = useAuth()
  const [entrenadores, setEntrenadores] = useState([])
  const [entrenadorEstado, setEntrenadorEstado] = useState(null)
  const [entrenadorHorario, setEntrenadorHorario] = useState(null)
  const [entrenadorEditar, setEntrenadorEditar] = useState(null)
  const [entrenadorSeleccionado, setEntrenadorSeleccionado] = useState(null)
  const [mostrarRegistro, setMostrarRegistro] = useState(false)
  const [actualizacion, setActualizacion] = useState(0)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function cargarEntrenadores() {
      try {
        const respuesta = await cliente.get('/entrenadores/')
        setEntrenadores(respuesta.data.data.resultados)
      } catch (e) {
        setError(obtenerMensajeError(e))
      } finally {
        setCargando(false)
      }
    }

    cargarEntrenadores()
  }, [actualizacion])

  return (
    <section className="usuarios">
      <div className="usuarios-encabezado">
        <h1>Entrenadores</h1>

        {tienePermiso('ENTRENADOR_REGISTRAR') && (
          <Boton onClick={() => setMostrarRegistro(true)}>+ Registrar entrenador</Boton>
        )}
      </div>

      {cargando && <p>Cargando entrenadores...</p>}

      {error && <Aviso tipo="error">{error}</Aviso>}

      {!cargando && !error && entrenadores.length === 0 && (
        <p className="usuarios-vacio">
          Todavía no hay entrenadores registrados.
        </p>
      )}

      {!cargando && !error && entrenadores.length > 0 && (
        <table className="usuarios-tabla entrenadores-tabla">
          <thead>
            <tr>
              <th>Nombre</th>
              <th>Documento</th>
              <th>Correo</th>
              <th>Teléfono</th>
              <th>Estado</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {entrenadores.map((e) => (
              <tr key={e.idUsuario}>
                <td className="usuarios-nombre">{e.nombre}</td>
                <td data-etiqueta="Documento">{e.documento}</td>
                <td data-etiqueta="Correo">{e.correo}</td>
                <td data-etiqueta="Teléfono">{e.telefono || '—'}</td>
                <td data-etiqueta="Estado">
                  <Insignia tipo={e.estado === 'Activo' ? 'exito' : 'peligro'}>
                    {e.estado}
                  </Insignia>
                </td>
                <td data-etiqueta="Acciones">
                  <div className="entrenadores-acciones">
                    <Boton
                      variante="secundario"
                      onClick={() => setEntrenadorSeleccionado(e.idUsuario)}
                    >
                      Ver
                    </Boton>

                    {sesion?.rol === 'Administrador' &&
                      tienePermiso('ENTRENADOR_EDITAR') && (
                      <Boton
                        variante="secundario"
                        onClick={() => setEntrenadorEditar(e)}
                      >
                        Editar
                      </Boton>
                    )}
                    {['Administrador', 'Recepcionista'].includes(sesion?.rol) &&
                      tienePermiso('HORARIO_ENTRENADOR_DEFINIR') && (
                      <Boton
                        variante="secundario"
                        onClick={() => setEntrenadorHorario(e)}
                      >
                        Horario
                      </Boton>
                    )}
                    {sesion?.rol === 'Administrador' &&
                      tienePermiso('ENTRENADOR_CAMBIAR_ESTADO') && (
                      <Boton
                        variante="secundario"
                        onClick={() => setEntrenadorEstado(e)}
                      >
                        {e.estado === 'Activo' ? 'Desactivar' : 'Reactivar'}
                      </Boton>
                    )}
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    {mostrarRegistro && (
        <RegistrarEntrenador
          alCerrar={() => setMostrarRegistro(false)}
          alRegistrar={() => {
            setMostrarRegistro(false)
            setActualizacion(anterior => anterior + 1)
          }}
        />
      )}
    {entrenadorSeleccionado !== null && (
        <EntrenadorDetalle
          idUsuario={entrenadorSeleccionado}
          alCerrar={() => setEntrenadorSeleccionado(null)}
        />
      )}
    {entrenadorEditar && (
        <EditarEntrenador
          datosEntrenador={entrenadorEditar}
          alCerrar={() => setEntrenadorEditar(null)}
          alEditar={() => {
            setEntrenadorEditar(null)
            setActualizacion(anterior => anterior + 1)
          }}
        />
      )}
    {entrenadorHorario && (
        <HorarioEntrenador
          datosEntrenador={entrenadorHorario}
          alCerrar={() => setEntrenadorHorario(null)}
        />
      )}
    {entrenadorEstado && (
        <CambiarEstadoEntrenador
          datosEntrenador={entrenadorEstado}
          alCerrar={() => setEntrenadorEstado(null)}
          alCambiar={() => {
            setEntrenadorEstado(null)
            setActualizacion(anterior => anterior + 1)
          }}
        />
      )}
    </section>
  )
}

export default Entrenadores
