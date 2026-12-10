import { useEffect, useState } from 'react'
import cliente, { obtenerMensajeError } from '../../api/cliente.js'
import { useAuth } from '../../contexto/AuthContext.jsx'
import Aviso from '../../componentes/Aviso.jsx'
import Boton from '../../componentes/Boton.jsx'
import CampoTexto from '../../componentes/CampoTexto.jsx'
import Insignia from '../../componentes/Insignia.jsx'
import Modal from '../../componentes/Modal.jsx'
import './Actividades.css'

const RUTA = '/actividades/catalogo'

function validar(datos) {
  const errores = {}
  if (!datos.nombre.trim()) errores.nombre = 'Escribe el nombre de la actividad'
  if (!datos.descripcion.trim()) errores.descripcion = 'Escribe una descripción'
  if (!/^\d+$/.test(String(datos.capacidadMaxima)) || Number(datos.capacidadMaxima) < 1) {
    errores.capacidadMaxima = 'La capacidad debe ser un número entero mayor que cero'
  }
  return errores
}

function FormularioActividad({ actividad, alCerrar, alGuardar }) {
  const [datos, setDatos] = useState({
    nombre: actividad?.nombre || '',
    descripcion: actividad?.descripcion || '',
    capacidadMaxima: actividad?.capacidadMaxima || '',
  })
  const [errores, setErrores] = useState({})
  const [error, setError] = useState('')
  const [guardando, setGuardando] = useState(false)

  function cambiar(evento) {
    setDatos({ ...datos, [evento.target.name]: evento.target.value })
    setErrores({ ...errores, [evento.target.name]: '' })
    setError('')
  }

  async function enviar(evento) {
    evento.preventDefault()
    const nuevosErrores = validar(datos)
    setErrores(nuevosErrores)
    if (Object.keys(nuevosErrores).length) return

    setGuardando(true)
    setError('')
    try {
      const solicitud = {
        nombre: datos.nombre.trim(),
        descripcion: datos.descripcion.trim(),
        capacidadMaxima: Number(datos.capacidadMaxima),
      }
      if (actividad) {
        await cliente.put(RUTA + '/' + actividad.idActividad, solicitud)
      } else {
        await cliente.post(RUTA, solicitud)
      }
      alGuardar()
    } catch (e) {
      setError(obtenerMensajeError(e))
    } finally {
      setGuardando(false)
    }
  }

  return (
    <Modal titulo={actividad ? 'Editar actividad' : 'Registrar actividad'} alCerrar={alCerrar}>
      <form className="gestion-formulario" onSubmit={enviar} noValidate>
        {error && <Aviso tipo="error">{error}</Aviso>}
        <CampoTexto
          id="actividad-nombre"
          name="nombre"
          etiqueta="Nombre *"
          maxLength={100}
          value={datos.nombre}
          onChange={cambiar}
          error={errores.nombre}
          required
        />
        <div className="gestion-campo">
          <label htmlFor="actividad-descripcion">Descripción *</label>
          <textarea
            id="actividad-descripcion"
            name="descripcion"
            className={errores.descripcion ? 'gestion-control con-error' : 'gestion-control'}
            maxLength={255}
            rows={3}
            value={datos.descripcion}
            onChange={cambiar}
            required
          />
          {errores.descripcion && <span className="gestion-error">{errores.descripcion}</span>}
        </div>
        <CampoTexto
          id="actividad-capacidad"
          name="capacidadMaxima"
          etiqueta="Capacidad máxima *"
          type="number"
          min="1"
          step="1"
          inputMode="numeric"
          value={datos.capacidadMaxima}
          onChange={cambiar}
          error={errores.capacidadMaxima}
          required
        />
        <div className="modal-acciones">
          <Boton type="button" variante="secundario" onClick={alCerrar}>Cancelar</Boton>
          <Boton type="submit" disabled={guardando}>
            {guardando ? 'Guardando...' : actividad ? 'Guardar cambios' : 'Registrar actividad'}
          </Boton>
        </div>
      </form>
    </Modal>
  )
}

function Actividades() {
  const { tienePermiso } = useAuth()
  const [actividades, setActividades] = useState([])
  const [busqueda, setBusqueda] = useState('')
  const [actividadEditar, setActividadEditar] = useState(null)
  const [actividadEstado, setActividadEstado] = useState(null)
  const [mostrarFormulario, setMostrarFormulario] = useState(false)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [actualizacion, setActualizacion] = useState(0)
  const [guardandoEstado, setGuardandoEstado] = useState(false)
  const [aviso, setAviso] = useState('')

  useEffect(() => {
    async function cargar() {
      setCargando(true)
      setError('')
      try {
        const respuesta = await cliente.get(RUTA)
        setActividades(respuesta.data.data.resultados || [])
      } catch (e) {
        setError(obtenerMensajeError(e))
      } finally {
        setCargando(false)
      }
    }
    cargar()
  }, [actualizacion])

  async function cambiarEstado() {
    if (!actividadEstado) return
    setGuardandoEstado(true)
    setError('')
    try {
      const estado = actividadEstado.estado === 'Activa' ? 'Inactiva' : 'Activa'
      await cliente.patch(RUTA + '/' + actividadEstado.idActividad + '/estado', {
        estado,
        confirmado: true,
      })
      setActividadEstado(null)
      setAviso('Estado de la actividad actualizado.')
      setActualizacion((n) => n + 1)
    } catch (e) {
      setError(obtenerMensajeError(e))
    } finally {
      setGuardandoEstado(false)
    }
  }

  const filtradas = actividades.filter((actividad) => {
    const termino = busqueda.trim().toLocaleLowerCase('es')
    return !termino || (actividad.nombre + ' ' + actividad.descripcion).toLocaleLowerCase('es').includes(termino)
  })
  const puedeGestionar = tienePermiso('ACTIVIDAD_GESTIONAR')

  return (
    <section className="gestion actividades">
      <header className="gestion-encabezado">
        <div>
          <p className="gestion-kicker">CATÁLOGO DEL GIMNASIO</p>
          <h1>Actividades</h1>
          <p className="gestion-subtitulo">Administra las actividades disponibles para la programación.</p>
        </div>
        {puedeGestionar && (
          <Boton onClick={() => setMostrarFormulario(true)}>+ Registrar actividad</Boton>
        )}
      </header>

      {aviso && <Aviso tipo="exito" alCerrar={() => setAviso('')}>{aviso}</Aviso>}
      {error && (
        <div className="gestion-error-carga">
          <Aviso tipo="error">{error}</Aviso>
          <Boton variante="secundario" onClick={() => setActualizacion((n) => n + 1)}>Reintentar</Boton>
        </div>
      )}

      <div className="gestion-panel">
        <div className="gestion-panel-encabezado">
          <div>
            <h2>Catálogo registrado</h2>
            <p>{actividades.length} {actividades.length === 1 ? 'actividad' : 'actividades'}</p>
          </div>
          <div className="gestion-busqueda">
            <label htmlFor="buscar-actividad">Buscar</label>
            <input
              id="buscar-actividad"
              className="gestion-control"
              type="search"
              placeholder="Nombre o descripción"
              value={busqueda}
              onChange={(evento) => setBusqueda(evento.target.value)}
            />
          </div>
        </div>

        {cargando && <p className="gestion-estado">Cargando actividades...</p>}
        {!cargando && !error && actividades.length === 0 && (
          <div className="gestion-vacio">
            <h3>Aún no hay actividades</h3>
            <p>Registra la primera actividad para empezar a programar clases.</p>
            {puedeGestionar && <Boton onClick={() => setMostrarFormulario(true)}>Registrar actividad</Boton>}
          </div>
        )}
        {!cargando && !error && actividades.length > 0 && filtradas.length === 0 && (
          <p className="gestion-vacio">No encontramos actividades con ese texto.</p>
        )}
        {!cargando && !error && filtradas.length > 0 && (
          <div className="gestion-tabla-contenedor">
            <table className="gestion-tabla">
              <thead>
                <tr><th>Actividad</th><th>Capacidad</th><th>Estado</th><th>Acciones</th></tr>
              </thead>
              <tbody>
                {filtradas.map((actividad) => (
                  <tr key={actividad.idActividad}>
                    <td data-etiqueta="Actividad">
                      <strong>{actividad.nombre}</strong>
                      <span className="gestion-descripcion">{actividad.descripcion}</span>
                    </td>
                    <td data-etiqueta="Capacidad">{actividad.capacidadMaxima} personas</td>
                    <td data-etiqueta="Estado">
                      <Insignia tipo={actividad.estado === 'Activa' ? 'exito' : 'neutro'}>{actividad.estado}</Insignia>
                    </td>
                    <td data-etiqueta="Acciones">
                      <div className="gestion-acciones">
                        {puedeGestionar && (
                          <>
                            <Boton variante="secundario" onClick={() => setActividadEditar(actividad)}>Editar</Boton>
                            <Boton
                              variante={actividad.estado === 'Activa' ? 'peligro' : 'secundario'}
                              onClick={() => setActividadEstado(actividad)}
                            >
                              {actividad.estado === 'Activa' ? 'Desactivar' : 'Activar'}
                            </Boton>
                          </>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {(mostrarFormulario || actividadEditar) && (
        <FormularioActividad
          actividad={actividadEditar}
          alCerrar={() => { setMostrarFormulario(false); setActividadEditar(null) }}
          alGuardar={() => {
            setMostrarFormulario(false)
            setActividadEditar(null)
            setAviso('La actividad se guardó correctamente.')
            setActualizacion((n) => n + 1)
          }}
        />
      )}
      {actividadEstado && (
        <Modal
          titulo={actividadEstado.estado === 'Activa' ? 'Desactivar actividad' : 'Activar actividad'}
          alCerrar={() => setActividadEstado(null)}
        >
          <p className="gestion-modal-texto">
            {actividadEstado.estado === 'Activa'
              ? 'La actividad dejará de estar disponible para nuevas programaciones. Las programaciones existentes se conservarán.'
              : 'La actividad volverá a estar disponible para programarla.'}
          </p>
          <div className="modal-acciones">
            <Boton variante="secundario" onClick={() => setActividadEstado(null)}>Volver</Boton>
            <Boton
              variante={actividadEstado.estado === 'Activa' ? 'peligro' : 'primario'}
              onClick={cambiarEstado}
              disabled={guardandoEstado}
            >
              {guardandoEstado ? 'Guardando...' : 'Confirmar'}
            </Boton>
          </div>
        </Modal>
      )}
    </section>
  )
}

export default Actividades
