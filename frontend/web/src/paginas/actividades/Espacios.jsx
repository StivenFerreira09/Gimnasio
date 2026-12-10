import { useEffect, useState } from 'react'
import cliente, { obtenerMensajeError } from '../../api/cliente.js'
import { useAuth } from '../../contexto/AuthContext.jsx'
import Aviso from '../../componentes/Aviso.jsx'
import Boton from '../../componentes/Boton.jsx'
import CampoTexto from '../../componentes/CampoTexto.jsx'
import Modal from '../../componentes/Modal.jsx'
import './Actividades.css'

const RUTA = '/actividades/espacios'

function FormularioEspacio({ espacio, alCerrar, alGuardar }) {
  const [nombre, setNombre] = useState(espacio?.nombre || '')
  const [capacidad, setCapacidad] = useState(espacio?.capacidad || '')
  const [errores, setErrores] = useState({})
  const [error, setError] = useState('')
  const [guardando, setGuardando] = useState(false)

  async function enviar(evento) {
    evento.preventDefault()
    const nuevosErrores = {}
    if (!nombre.trim()) nuevosErrores.nombre = 'Escribe el nombre del espacio'
    if (!/^\d+$/.test(String(capacidad)) || Number(capacidad) < 1) {
      nuevosErrores.capacidad = 'La capacidad debe ser un número entero mayor que cero'
    }
    setErrores(nuevosErrores)
    if (Object.keys(nuevosErrores).length) return

    setGuardando(true)
    setError('')
    try {
      const solicitud = { nombre: nombre.trim(), capacidad: Number(capacidad) }
      if (espacio) await cliente.put(RUTA + '/' + espacio.idEspacio, solicitud)
      else await cliente.post(RUTA, solicitud)
      alGuardar()
    } catch (e) {
      setError(obtenerMensajeError(e))
    } finally {
      setGuardando(false)
    }
  }

  return (
    <Modal titulo={espacio ? 'Editar espacio' : 'Registrar espacio'} alCerrar={alCerrar}>
      <form className="gestion-formulario" onSubmit={enviar} noValidate>
        {error && <Aviso tipo="error">{error}</Aviso>}
        <CampoTexto
          id="espacio-nombre"
          etiqueta="Nombre *"
          maxLength={100}
          value={nombre}
          onChange={(e) => { setNombre(e.target.value); setErrores({ ...errores, nombre: '' }) }}
          error={errores.nombre}
          required
        />
        <CampoTexto
          id="espacio-capacidad"
          etiqueta="Capacidad *"
          type="number"
          min="1"
          step="1"
          inputMode="numeric"
          value={capacidad}
          onChange={(e) => { setCapacidad(e.target.value); setErrores({ ...errores, capacidad: '' }) }}
          error={errores.capacidad}
          required
        />
        <div className="modal-acciones">
          <Boton type="button" variante="secundario" onClick={alCerrar}>Cancelar</Boton>
          <Boton type="submit" disabled={guardando}>
            {guardando ? 'Guardando...' : espacio ? 'Guardar cambios' : 'Registrar espacio'}
          </Boton>
        </div>
      </form>
    </Modal>
  )
}

function Espacios() {
  const { tienePermiso } = useAuth()
  const [espacios, setEspacios] = useState([])
  const [espacioEditar, setEspacioEditar] = useState(null)
  const [mostrarFormulario, setMostrarFormulario] = useState(false)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [aviso, setAviso] = useState('')
  const [actualizacion, setActualizacion] = useState(0)

  useEffect(() => {
    async function cargar() {
      setCargando(true)
      setError('')
      try {
        const respuesta = await cliente.get(RUTA)
        setEspacios(respuesta.data.data.resultados || [])
      } catch (e) {
        setError(obtenerMensajeError(e))
      } finally {
        setCargando(false)
      }
    }
    cargar()
  }, [actualizacion])

  const puedeGestionar = tienePermiso('ESPACIO_GESTIONAR')

  return (
    <section className="gestion espacios">
      <header className="gestion-encabezado">
        <div>
          <p className="gestion-kicker">ORGANIZACIÓN DEL GIMNASIO</p>
          <h1>Espacios</h1>
          <p className="gestion-subtitulo">Consulta y administra los lugares donde se realizan las actividades.</p>
        </div>
        {puedeGestionar && <Boton onClick={() => setMostrarFormulario(true)}>+ Registrar espacio</Boton>}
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
            <h2>Espacios registrados</h2>
            <p>{espacios.length} {espacios.length === 1 ? 'espacio' : 'espacios'}</p>
          </div>
        </div>

        {cargando && <p className="gestion-estado">Cargando espacios...</p>}
        {!cargando && !error && espacios.length === 0 && (
          <div className="gestion-vacio">
            <h3>Aún no hay espacios</h3>
            <p>Registra salones o zonas para asignarlos a una programación.</p>
            {puedeGestionar && <Boton onClick={() => setMostrarFormulario(true)}>Registrar espacio</Boton>}
          </div>
        )}
        {!cargando && !error && espacios.length > 0 && (
          <div className="gestion-tabla-contenedor">
            <table className="gestion-tabla">
              <thead><tr><th>Espacio</th><th>Capacidad</th><th>Acciones</th></tr></thead>
              <tbody>
                {espacios.map((espacio) => (
                  <tr key={espacio.idEspacio}>
                    <td data-etiqueta="Espacio"><strong>{espacio.nombre}</strong></td>
                    <td data-etiqueta="Capacidad">{espacio.capacidad} personas</td>
                    <td data-etiqueta="Acciones">
                      {puedeGestionar && (
                        <div className="gestion-acciones">
                          <Boton variante="secundario" onClick={() => setEspacioEditar(espacio)}>Editar</Boton>
                        </div>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {(mostrarFormulario || espacioEditar) && (
        <FormularioEspacio
          espacio={espacioEditar}
          alCerrar={() => { setMostrarFormulario(false); setEspacioEditar(null) }}
          alGuardar={() => {
            setMostrarFormulario(false)
            setEspacioEditar(null)
            setAviso('El espacio se guardó correctamente.')
            setActualizacion((n) => n + 1)
          }}
        />
      )}
    </section>
  )
}

export default Espacios
