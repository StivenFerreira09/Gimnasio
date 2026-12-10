import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import cliente, { obtenerMensajeError } from '../../api/cliente.js'
import { useAuth } from '../../contexto/AuthContext.jsx'
import Aviso from '../../componentes/Aviso.jsx'
import Boton from '../../componentes/Boton.jsx'
import Icono from '../../componentes/Icono.jsx'
import '../actividades/Actividades.css'
import './Inicio.css'

const RUTA_PANEL = '/panel-control/indicadores'
const RUTA_PROGRAMACION = '/actividades/programaciones'
const DIA_ACTUAL = ['Domingo', 'Lunes', 'Martes', 'Miercoles', 'Jueves', 'Viernes', 'Sabado'][new Date().getDay()]
const NOMBRE_DIA = { Miercoles: 'Miércoles', Sabado: 'Sábado' }
const INDICADORES = [
  ['clientesActivos', 'Clientes activos', 'Personas con cuenta activa', 'clientes'],
  ['membresiasActivas', 'Membresías activas', 'Vigentes hoy', 'membresias'],
  ['membresiasVencidas', 'Membresías vencidas', 'Requieren seguimiento', 'membresias'],
  ['membresiasProximasAVencer', 'Próximas a vencer', 'Dentro del período de aviso', 'membresias'],
  ['actividadesProgramadas', 'Actividades programadas', 'Clases en la agenda', 'actividades'],
]

function AccesoRapido({ to, titulo, descripcion }) {
  return (
    <Link className="inicio-acceso" to={to}>
      <span><strong>{titulo}</strong><small>{descripcion}</small></span>
      <span className="inicio-flecha" aria-hidden="true">→</span>
    </Link>
  )
}

function PanelAdministrador({ permiso }) {
  const [datos, setDatos] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [intento, setIntento] = useState(0)

  useEffect(() => {
    async function cargar() {
      if (!permiso) {
        setCargando(false)
        return
      }
      setCargando(true)
      setError('')
      try {
        const respuesta = await cliente.get(RUTA_PANEL)
        setDatos(respuesta.data.data)
      } catch (e) {
        setError(obtenerMensajeError(e))
      } finally {
        setCargando(false)
      }
    }
    cargar()
  }, [permiso, intento])

  const fecha = datos?.fechaCorte
    ? new Intl.DateTimeFormat('es-CO', { dateStyle: 'long' }).format(new Date(datos.fechaCorte + 'T00:00:00'))
    : ''

  return (
    <section className="inicio">
      <header className="inicio-encabezado">
        <div>
          <p className="gestion-kicker">RESUMEN DEL GIMNASIO</p>
          <h1>Panel de control</h1>
          <p className="gestion-subtitulo">{fecha ? 'Datos consultados al ' + fecha : 'Indicadores actuales de operación.'}</p>
        </div>
        <Boton variante="secundario" onClick={() => setIntento((n) => n + 1)} disabled={cargando}>
          {cargando ? 'Actualizando...' : 'Actualizar'}
        </Boton>
      </header>

      {!permiso && <Aviso tipo="error">Tu cuenta no tiene permiso para consultar el panel de control.</Aviso>}
      {error && (
        <div className="gestion-error-carga">
          <Aviso tipo="error">{error}</Aviso>
          <Boton variante="secundario" onClick={() => setIntento((n) => n + 1)}>Reintentar</Boton>
        </div>
      )}
      {cargando && <p className="gestion-estado">Cargando indicadores...</p>}
      {!cargando && !error && datos && (
        <>
          <div className="inicio-indicadores">
            {INDICADORES.map(([clave, titulo, detalle, icono]) => (
              <article key={clave} className={'inicio-tarjeta' + (clave.toLowerCase().includes('venc') && datos[clave] > 0 ? ' tiene-alerta' : '')}>
                <div className="inicio-icono"><Icono nombre={icono} tamano={20} /></div>
                <p className="inicio-valor">{Number(datos[clave] || 0).toLocaleString('es-CO')}</p>
                <h2>{titulo}</h2>
                <p className="inicio-detalle">{detalle}</p>
              </article>
            ))}
          </div>
          <section className="inicio-panel-atajos">
            <h2>Accesos rápidos</h2>
            <p>Continúa con las tareas de administración del gimnasio.</p>
            <div className="inicio-atajos">
              <AccesoRapido to="/actividades" titulo="Actividades" descripcion="Administrar el catálogo" />
              <AccesoRapido to="/programacion" titulo="Programación" descripcion="Consultar agenda e inscritos" />
              <AccesoRapido to="/clientes" titulo="Clientes" descripcion="Buscar y gestionar clientes" />
            </div>
            <p className="inicio-nota">El aviso de vencimiento está configurado para {datos.diasAvisoVencimiento} {datos.diasAvisoVencimiento === 1 ? 'día' : 'días'}.</p>
          </section>
        </>
      )}
    </section>
  )
}

function InicioRecepcionista() {
  const [programaciones, setProgramaciones] = useState([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [intento, setIntento] = useState(0)

  useEffect(() => {
    async function cargar() {
      setCargando(true)
      setError('')
      try {
        const respuesta = await cliente.get(RUTA_PROGRAMACION)
        setProgramaciones(respuesta.data.data.resultados || [])
      } catch (e) {
        setError(obtenerMensajeError(e))
      } finally {
        setCargando(false)
      }
    }
    cargar()
  }, [intento])

  const deHoy = programaciones
    .filter((p) => p.diaSemana === DIA_ACTUAL)
    .sort((a, b) => String(a.horaInicio).localeCompare(String(b.horaInicio)))

  return (
    <section className="inicio">
      <header className="inicio-encabezado">
        <div>
          <p className="gestion-kicker">CENTRO DE ATENCIÓN</p>
          <h1>Inicio</h1>
          <p className="gestion-subtitulo">Accede a las consultas y operaciones de recepción.</p>
        </div>
      </header>
      <section className="inicio-panel-atajos">
        <h2>¿Qué necesitas hacer?</h2>
        <p>Elige una tarea para continuar.</p>
        <div className="inicio-atajos">
          <AccesoRapido to="/clientes" titulo="Buscar clientes" descripcion="Consultar datos y estado" />
          <AccesoRapido to="/membresias" titulo="Membresías" descripcion="Consultar, asignar o renovar" />
          <AccesoRapido to="/programacion" titulo="Programación" descripcion="Ver actividades e inscritos" />
          <AccesoRapido to="/entrenadores" titulo="Entrenadores" descripcion="Consultar equipo y horarios" />
        </div>
      </section>
      <section className="inicio-panel-hoy">
        <div className="inicio-seccion-titulo">
          <div><p className="gestion-kicker">AGENDA SEMANAL</p><h2>Actividades de hoy · {NOMBRE_DIA[DIA_ACTUAL] || DIA_ACTUAL}</h2></div>
          <Link to="/programacion">Ver programación</Link>
        </div>
        {error && (
          <div className="gestion-error-carga">
            <Aviso tipo="error">{error}</Aviso>
            <Boton variante="secundario" onClick={() => setIntento((n) => n + 1)}>Reintentar</Boton>
          </div>
        )}
        {cargando && <p className="gestion-estado">Cargando actividades...</p>}
        {!cargando && !error && deHoy.length === 0 && <p className="gestion-vacio">No hay actividades programadas para hoy.</p>}
        {!cargando && !error && deHoy.length > 0 && (
          <ul className="inicio-agenda">
            {deHoy.map((actividad) => (
              <li key={actividad.idProgramacion}>
                <time>{String(actividad.horaInicio).slice(0, 5)}</time>
                <span><strong>{actividad.actividad}</strong><small>{actividad.espacio} · {actividad.entrenador}</small></span>
                <small>{actividad.cupoDisponible} cupos libres</small>
              </li>
            ))}
          </ul>
        )}
      </section>
    </section>
  )
}

function Inicio() {
  const { sesion, tienePermiso } = useAuth()
  if (sesion?.rol === 'Recepcionista') return <InicioRecepcionista />
  return <PanelAdministrador permiso={tienePermiso('DASHBOARD_CONSULTAR')} />
}

export default Inicio
