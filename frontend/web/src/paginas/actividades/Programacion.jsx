import { useEffect, useState } from 'react'
import cliente, { obtenerMensajeError } from '../../api/cliente.js'
import { useAuth } from '../../contexto/AuthContext.jsx'
import Aviso from '../../componentes/Aviso.jsx'
import Boton from '../../componentes/Boton.jsx'
import Insignia from '../../componentes/Insignia.jsx'
import Modal from '../../componentes/Modal.jsx'
import './Actividades.css'

const RUTA = '/actividades'
const DIAS = ['Lunes', 'Martes', 'Miercoles', 'Jueves', 'Viernes', 'Sabado', 'Domingo']
const NOMBRES_DIA = {
  Lunes: 'Lunes',
  Martes: 'Martes',
  Miercoles: 'Miércoles',
  Jueves: 'Jueves',
  Viernes: 'Viernes',
  Sabado: 'Sábado',
  Domingo: 'Domingo',
}

function FormularioProgramacion({ actividades, espacios, entrenadores, alCerrar, alGuardar }) {
  const [datos, setDatos] = useState({
    idActividad: '',
    idEspacio: '',
    idEntrenador: '',
    diaSemana: 'Lunes',
    horaInicio: '',
    horaFin: '',
  })
  const [error, setError] = useState('')
  const [guardando, setGuardando] = useState(false)

  function cambiar(evento) {
    setDatos({ ...datos, [evento.target.name]: evento.target.value })
    setError('')
  }

  async function enviar(evento) {
    evento.preventDefault()
    if (!datos.idActividad || !datos.idEspacio || !datos.idEntrenador || !datos.horaInicio || !datos.horaFin) {
      setError('Completa todos los campos para programar la actividad.')
      return
    }
    if (datos.horaFin <= datos.horaInicio) {
      setError('La hora de fin debe ser posterior a la hora de inicio.')
      return
    }

    setGuardando(true)
    setError('')
    try {
      await cliente.post(RUTA + '/programaciones', {
        ...datos,
        idActividad: Number(datos.idActividad),
        idEspacio: Number(datos.idEspacio),
        idEntrenador: Number(datos.idEntrenador),
      })
      alGuardar()
    } catch (e) {
      setError(obtenerMensajeError(e))
    } finally {
      setGuardando(false)
    }
  }

  return (
    <Modal titulo="Programar actividad" alCerrar={alCerrar}>
      <form className="gestion-formulario" onSubmit={enviar} noValidate>
        <p className="gestion-subtitulo">
          El sistema valida el horario del espacio y del entrenador antes de guardar.
        </p>
        {error && <Aviso tipo="error">{error}</Aviso>}

        <div className="gestion-campo">
          <label htmlFor="programacion-actividad">Actividad *</label>
          <select id="programacion-actividad" name="idActividad" className="gestion-control" value={datos.idActividad} onChange={cambiar} required>
            <option value="">Selecciona una actividad</option>
            {actividades.filter((a) => a.estado === 'Activa').map((actividad) => (
              <option key={actividad.idActividad} value={actividad.idActividad}>{actividad.nombre}</option>
            ))}
          </select>
        </div>

        <div className="gestion-campo">
          <label htmlFor="programacion-dia">Día *</label>
          <select id="programacion-dia" name="diaSemana" className="gestion-control" value={datos.diaSemana} onChange={cambiar}>
            {DIAS.map((dia) => <option key={dia} value={dia}>{NOMBRES_DIA[dia]}</option>)}
          </select>
        </div>

        <div className="gestion-dos-columnas">
          <div className="gestion-campo">
            <label htmlFor="programacion-inicio">Hora de inicio *</label>
            <input id="programacion-inicio" name="horaInicio" type="time" className="gestion-control" value={datos.horaInicio} onChange={cambiar} required />
          </div>
          <div className="gestion-campo">
            <label htmlFor="programacion-fin">Hora de fin *</label>
            <input id="programacion-fin" name="horaFin" type="time" className="gestion-control" value={datos.horaFin} onChange={cambiar} required />
          </div>
        </div>

        <div className="gestion-campo">
          <label htmlFor="programacion-espacio">Espacio *</label>
          <select id="programacion-espacio" name="idEspacio" className="gestion-control" value={datos.idEspacio} onChange={cambiar} required>
            <option value="">Selecciona un espacio</option>
            {espacios.map((espacio) => <option key={espacio.idEspacio} value={espacio.idEspacio}>{espacio.nombre} · {espacio.capacidad} personas</option>)}
          </select>
        </div>

        <div className="gestion-campo">
          <label htmlFor="programacion-entrenador">Entrenador *</label>
          <select id="programacion-entrenador" name="idEntrenador" className="gestion-control" value={datos.idEntrenador} onChange={cambiar} required>
            <option value="">Selecciona un entrenador</option>
            {entrenadores.filter((e) => e.estado === 'Activo').map((entrenador) => (
              <option key={entrenador.idUsuario} value={entrenador.idUsuario}>{entrenador.nombre}</option>
            ))}
          </select>
        </div>

        <div className="modal-acciones">
          <Boton type="button" variante="secundario" onClick={alCerrar}>Cancelar</Boton>
          <Boton type="submit" disabled={guardando}>
            {guardando ? 'Programando...' : 'Programar'}
          </Boton>
        </div>
      </form>
    </Modal>
  )
}

function FormularioCambioEntrenador({ programacion, entrenadores, alCerrar, alGuardar }) {
  const [idEntrenador, setIdEntrenador] = useState(String(programacion.idEntrenador || ''))
  const [errorCambio, setErrorCambio] = useState('')
  const [guardando, setGuardando] = useState(false)

  async function enviar(evento) {
    evento.preventDefault()
    if (!idEntrenador) {
      setErrorCambio('Selecciona un entrenador activo.')
      return
    }

    setGuardando(true)
    setErrorCambio('')
    try {
      await cliente.patch(
        RUTA + '/programaciones/' + programacion.idProgramacion + '/entrenador',
        { idEntrenador: Number(idEntrenador) },
      )
      alGuardar()
    } catch (e) {
      setErrorCambio(obtenerMensajeError(e))
    } finally {
      setGuardando(false)
    }
  }

  return (
    <Modal titulo="Cambiar entrenador" alCerrar={alCerrar}>
      <form className="gestion-formulario" onSubmit={enviar}>
        <p className="gestion-subtitulo">
          {programacion.actividad} · {NOMBRES_DIA[programacion.diaSemana]} · {String(programacion.horaInicio).slice(0, 5)}
        </p>
        {errorCambio && <Aviso tipo="error">{errorCambio}</Aviso>}
        <div className="gestion-campo">
          <label htmlFor="cambiar-entrenador">Entrenador activo *</label>
          <select
            id="cambiar-entrenador"
            className="gestion-control"
            value={idEntrenador}
            onChange={(evento) => { setIdEntrenador(evento.target.value); setErrorCambio('') }}
            required
          >
            <option value="">Selecciona un entrenador</option>
            {entrenadores.filter((entrenador) => entrenador.estado === 'Activo').map((entrenador) => (
              <option key={entrenador.idUsuario} value={entrenador.idUsuario}>{entrenador.nombre}</option>
            ))}
          </select>
        </div>
        <div className="modal-acciones">
          <Boton type="button" variante="secundario" onClick={alCerrar}>Cancelar</Boton>
          <Boton type="submit" disabled={guardando || !idEntrenador || idEntrenador === String(programacion.idEntrenador)}>
            {guardando ? 'Guardando...' : 'Guardar cambio'}
          </Boton>
        </div>
      </form>
    </Modal>
  )
}

function Programacion() {
  const { sesion, tienePermiso } = useAuth()
  const administrador = sesion?.rol === 'Administrador'
  const [programaciones, setProgramaciones] = useState([])
  const [actividades, setActividades] = useState([])
  const [espacios, setEspacios] = useState([])
  const [entrenadores, setEntrenadores] = useState([])
  const [diaFiltro, setDiaFiltro] = useState('')
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [intento, setIntento] = useState(0)
  const [mostrarFormulario, setMostrarFormulario] = useState(false)
  const [programacionDetalle, setProgramacionDetalle] = useState(null)
  const [programacionCancelar, setProgramacionCancelar] = useState(null)
  const [programacionCambiarEntrenador, setProgramacionCambiarEntrenador] = useState(null)
  const [guardandoCancelacion, setGuardandoCancelacion] = useState(false)
  const [aviso, setAviso] = useState('')

  useEffect(() => {
    async function cargar() {
      setCargando(true)
      setError('')
      try {
        const llamadas = [cliente.get(RUTA + '/programaciones')]
        if (administrador) {
          llamadas.push(cliente.get('/entrenadores/'))
          llamadas.push(cliente.get(RUTA + '/catalogo'))
          llamadas.push(cliente.get(RUTA + '/espacios'))
        }
        const respuestas = await Promise.all(llamadas)
        setProgramaciones(respuestas[0].data.data.resultados || [])
        if (administrador) {
          setEntrenadores(respuestas[1].data.data.resultados || [])
          setActividades(respuestas[2].data.data.resultados || [])
          setEspacios(respuestas[3].data.data.resultados || [])
        }
      } catch (e) {
        setError(obtenerMensajeError(e))
      } finally {
        setCargando(false)
      }
    }
    cargar()
  }, [administrador, intento])

  async function abrirDetalle(programacion) {
    setProgramacionDetalle({ cargando: true, programacion })
    try {
      const respuesta = await cliente.get(RUTA + '/programaciones/' + programacion.idProgramacion + '/inscritos')
      setProgramacionDetalle({ programacion, datos: respuesta.data.data })
    } catch (e) {
      setProgramacionDetalle({ programacion, error: obtenerMensajeError(e) })
    }
  }

  async function cancelar() {
    if (!programacionCancelar) return
    setGuardandoCancelacion(true)
    setError('')
    try {
      const respuesta = await cliente.patch(
        RUTA + '/programaciones/' + programacionCancelar.idProgramacion + '/cancelar',
        { confirmado: true },
      )
      const cantidad = respuesta.data.data.inscripcionesCanceladas
      setProgramacionCancelar(null)
      setAviso('Programación cancelada. También se cancelaron ' + cantidad + ' inscripciones activas.')
      setIntento((n) => n + 1)
    } catch (e) {
      setError(obtenerMensajeError(e))
    } finally {
      setGuardandoCancelacion(false)
    }
  }

  const filtradas = programaciones
    .filter((p) => !diaFiltro || p.diaSemana === diaFiltro)
    .sort((a, b) => DIAS.indexOf(a.diaSemana) - DIAS.indexOf(b.diaSemana) || String(a.horaInicio).localeCompare(String(b.horaInicio)))
  const actividadesActivas = actividades.filter((a) => a.estado === 'Activa')
  const entrenadoresActivos = entrenadores.filter((e) => e.estado === 'Activo')
  const puedeProgramar = administrador && tienePermiso('PROGRAMACION_CREAR')
  const puedeVerInscritos = tienePermiso('INSCRIPCION_CONSULTAR_PROGRAMACION')
  const puedeCancelar = tienePermiso('PROGRAMACION_CANCELAR')
  const puedeCambiarEntrenador = administrador && tienePermiso('PROGRAMACION_ASIGNAR_ENTRENADOR')

  return (
    <section className="gestion programacion">
      <header className="gestion-encabezado">
        <div>
          <p className="gestion-kicker">AGENDA DEL GIMNASIO</p>
          <h1>Programación</h1>
          <p className="gestion-subtitulo">Consulta las actividades por día, horario, espacio y entrenador.</p>
        </div>
        {puedeProgramar && (
          <Boton
            onClick={() => setMostrarFormulario(true)}
            disabled={actividadesActivas.length === 0 || espacios.length === 0 || entrenadoresActivos.length === 0}
          >
            + Programar actividad
          </Boton>
        )}
      </header>

      {aviso && <Aviso tipo="exito" alCerrar={() => setAviso('')}>{aviso}</Aviso>}
      {error && (
        <div className="gestion-error-carga">
          <Aviso tipo="error">{error}</Aviso>
          <Boton variante="secundario" onClick={() => setIntento((n) => n + 1)}>Reintentar</Boton>
        </div>
      )}

      <div className="gestion-panel">
        <div className="gestion-panel-encabezado">
          <div>
            <h2>Agenda semanal</h2>
            <p>{programaciones.length} {programaciones.length === 1 ? 'actividad programada' : 'actividades programadas'}</p>
          </div>
        </div>
        <div className="programacion-filtros">
          <div className="gestion-campo">
            <label htmlFor="filtro-dia">Filtrar por día</label>
            <select id="filtro-dia" className="gestion-control" value={diaFiltro} onChange={(e) => setDiaFiltro(e.target.value)}>
              <option value="">Toda la semana</option>
              {DIAS.map((dia) => <option key={dia} value={dia}>{NOMBRES_DIA[dia]}</option>)}
            </select>
          </div>
        </div>

        {cargando && <p className="gestion-estado">Cargando programación...</p>}
        {!cargando && !error && programaciones.length === 0 && (
          <div className="gestion-vacio">
            <h3>No hay actividades programadas</h3>
            <p>Cuando se programe una actividad, aparecerá en esta agenda.</p>
            {puedeProgramar && (
              <Boton onClick={() => setMostrarFormulario(true)} disabled={!actividades.length || !espacios.length || !entrenadores.length}>
                Programar actividad
              </Boton>
            )}
          </div>
        )}
        {!cargando && !error && programaciones.length > 0 && filtradas.length === 0 && (
          <p className="gestion-vacio">No hay actividades para el día seleccionado.</p>
        )}
        {!cargando && !error && filtradas.length > 0 && (
          <div className="programacion-lista">
            {DIAS.filter((dia) => filtradas.some((p) => p.diaSemana === dia)).map((dia) => {
              const delDia = filtradas.filter((p) => p.diaSemana === dia)
              return (
                <section className="programacion-dia" key={dia} aria-labelledby={'programacion-dia-' + dia}>
                  <h3 id={'programacion-dia-' + dia}>
                    {NOMBRES_DIA[dia]} <Insignia tipo="neutro">{delDia.length}</Insignia>
                  </h3>
                  {delDia.map((p) => (
                    <article className="programacion-fila" key={p.idProgramacion}>
                      <div className="programacion-hora">{String(p.horaInicio).slice(0, 5)}–{String(p.horaFin).slice(0, 5)}</div>
                      <div className="programacion-dato"><strong>{p.actividad}</strong><small>{p.cupoDisponible} de {p.capacidadMaxima} cupos disponibles</small></div>
                      <div className="programacion-dato"><small>Espacio</small>{p.espacio}</div>
                      <div className="programacion-dato"><small>Entrenador</small>{p.entrenador}</div>
                      <div className="programacion-fila-acciones">
                        {puedeVerInscritos && (
                          <Boton variante="secundario" onClick={() => abrirDetalle(p)}>Inscritos</Boton>
                        )}
                        {puedeCambiarEntrenador && p.estado !== 'Cancelada' && (
                          <Boton variante="secundario" onClick={() => setProgramacionCambiarEntrenador(p)}>Cambiar entrenador</Boton>
                        )}
                        {puedeCancelar && p.estado !== 'Cancelada' && (
                          <Boton variante="peligro" onClick={() => setProgramacionCancelar(p)}>Cancelar</Boton>
                        )}
                      </div>
                    </article>
                  ))}
                </section>
              )
            })}
          </div>
        )}
      </div>

      {mostrarFormulario && (
        <FormularioProgramacion
          actividades={actividades}
          espacios={espacios}
          entrenadores={entrenadores}
          alCerrar={() => setMostrarFormulario(false)}
          alGuardar={() => {
            setMostrarFormulario(false)
            setAviso('La actividad quedó programada.')
            setIntento((n) => n + 1)
          }}
        />
      )}

      {programacionDetalle && (
        <Modal
          titulo={'Inscritos · ' + programacionDetalle.programacion.actividad}
          alCerrar={() => setProgramacionDetalle(null)}
        >
          {programacionDetalle.cargando && <p className="gestion-estado">Cargando inscritos...</p>}
          {programacionDetalle.error && <Aviso tipo="error">{programacionDetalle.error}</Aviso>}
          {programacionDetalle.datos && (
            <>
              <p className="gestion-subtitulo">
                {programacionDetalle.datos.totalInscritos} de {programacionDetalle.datos.capacidadMaxima} cupos ocupados
              </p>
              {programacionDetalle.datos.inscritos.length === 0
                ? <p className="gestion-estado">Todavía no hay personas inscritas.</p>
                : (
                  <ul className="programacion-inscritos">
                    {programacionDetalle.datos.inscritos.map((inscrito) => (
                      <li key={inscrito.idInscripcion}>
                        <span><strong>{inscrito.nombre}</strong><small>{inscrito.documento}</small></span>
                        <small>{new Intl.DateTimeFormat('es-CO').format(new Date(inscrito.fechaInscripcion + 'T00:00:00'))}</small>
                      </li>
                    ))}
                  </ul>
                )}
            </>
          )}
          <div className="modal-acciones">
            <Boton variante="secundario" onClick={() => setProgramacionDetalle(null)}>Cerrar</Boton>
          </div>
        </Modal>
      )}

      {programacionCambiarEntrenador && (
        <FormularioCambioEntrenador
          programacion={programacionCambiarEntrenador}
          entrenadores={entrenadores}
          alCerrar={() => setProgramacionCambiarEntrenador(null)}
          alGuardar={() => {
            setProgramacionCambiarEntrenador(null)
            setAviso('El entrenador de la programación fue actualizado.')
            setIntento((n) => n + 1)
          }}
        />
      )}

      {programacionCancelar && (
        <Modal
          titulo="Cancelar programación"
          alCerrar={() => setProgramacionCancelar(null)}
        >
          <p className="gestion-modal-texto">
            ¿Confirmas cancelar <strong>{programacionCancelar.actividad}</strong> del {NOMBRES_DIA[programacionCancelar.diaSemana]} a las {String(programacionCancelar.horaInicio).slice(0, 5)}?
            También se cancelarán sus inscripciones activas.
          </p>
          {error && <Aviso tipo="error">{error}</Aviso>}
          <div className="modal-acciones">
            <Boton variante="secundario" onClick={() => { setProgramacionCancelar(null); setError('') }}>Volver</Boton>
            <Boton variante="peligro" onClick={cancelar} disabled={guardandoCancelacion}>
              {guardandoCancelacion ? 'Cancelando...' : 'Confirmar cancelación'}
            </Boton>
          </div>
        </Modal>
      )}
    </section>
  )
}

export default Programacion
