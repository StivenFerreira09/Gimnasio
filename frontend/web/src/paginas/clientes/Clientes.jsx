import { useEffect, useState } from 'react'
import cliente, { obtenerMensajeError } from '../../api/cliente.js'
import { useAuth } from '../../contexto/AuthContext.jsx'
import RegistrarCliente from './RegistrarCliente.jsx'
import EditarCliente from './EditarCliente.jsx'
import ClienteDetalle from './ClienteDetalle.jsx'
import CambiarEstadoCliente from './CambiarEstadoCliente.jsx'
import Boton from '../../componentes/Boton.jsx'
import CampoTexto from '../../componentes/CampoTexto.jsx'
import Aviso from '../../componentes/Aviso.jsx'
import Insignia from '../../componentes/Insignia.jsx'
import '../usuarios/Usuarios.css'

function Clientes() {
  const { sesion, tienePermiso } = useAuth()
  const [clientes, setClientes] = useState([])
  const [busqueda, setBusqueda] = useState('')
  const [criterio, setCriterio] = useState('')
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [mostrarRegistro, setMostrarRegistro] = useState(false)
  const [clienteSeleccionado, setClienteSeleccionado] = useState(null)
  const [clienteEditar, setClienteEditar] = useState(null)
  const [clienteEstado, setClienteEstado] = useState(null)
  const [actualizacion, setActualizacion] = useState(0)

  useEffect(() => {
    let vigente = true
    async function cargarClientes() {
      try {
        setCargando(true)
        setError('')
        const respuesta = criterio
          ? await cliente.get('/clientes/buscar', { params: { criterio } })
          : await cliente.get('/clientes/')
        if (vigente) setClientes(respuesta.data.data.resultados)
      } catch (e) {
        if (vigente) setError(obtenerMensajeError(e))
      } finally {
        if (vigente) setCargando(false)
      }
    }
    cargarClientes()
    return () => { vigente = false }
  }, [actualizacion, criterio])

  const actualizar = () => setActualizacion(anterior => anterior + 1)

  return (
    <section className="usuarios">
      <div className="usuarios-encabezado">
        <h1>Clientes</h1>
        {tienePermiso('CLIENTE_REGISTRAR') && <Boton onClick={() => setMostrarRegistro(true)}>+ Registrar cliente</Boton>}
      </div>
      {tienePermiso('CLIENTE_BUSCAR') && (
        <form onSubmit={e => { e.preventDefault(); setCriterio(busqueda.trim()) }}
          style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'end', gap: '12px', marginBottom: '24px' }}>
          <div style={{ flex: '1', minWidth: '220px' }}>
            <CampoTexto id="buscar-cliente" etiqueta="Buscar cliente" placeholder="Nombre o documento"
              value={busqueda} onChange={e => setBusqueda(e.target.value)} />
          </div>
          <Boton type="submit">Buscar</Boton>
          <Boton type="button" variante="secundario" onClick={() => { setBusqueda(''); setCriterio('') }}>Limpiar</Boton>
        </form>
      )}
      {cargando && <p>Cargando clientes...</p>}
      {error && <Aviso tipo="error">{error}</Aviso>}
      {!cargando && !error && clientes.length === 0 && (
        <p className="usuarios-vacio">{criterio ? 'No se encontraron clientes.' : 'Todavía no hay clientes registrados.'}</p>
      )}
      {!cargando && !error && clientes.length > 0 && (
        <table className="usuarios-tabla">
          <thead><tr><th>Nombre</th><th>Documento</th><th>Correo</th><th>Teléfono</th><th>Estado</th><th>Acciones</th></tr></thead>
          <tbody>
            {clientes.map(c => (
              <tr key={c.idUsuario}>
                <td className="usuarios-nombre">{c.nombre}</td>
                <td data-etiqueta="Documento">{c.documento}</td>
                <td data-etiqueta="Correo">{c.correo}</td>
                <td data-etiqueta="Teléfono">{c.telefono}</td>
                <td data-etiqueta="Estado"><Insignia tipo={c.estado === 'Activo' ? 'exito' : 'peligro'}>{c.estado}</Insignia></td>
                <td data-etiqueta="Acciones">
                  <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
                    <Boton variante="secundario" onClick={() => setClienteSeleccionado(c.idUsuario)}>Ver</Boton>
                    {tienePermiso('CLIENTE_EDITAR') && <Boton variante="secundario" onClick={() => setClienteEditar(c)}>Editar</Boton>}
                    {sesion?.rol === 'Administrador' && tienePermiso('CLIENTE_CAMBIAR_ESTADO') && (
                      <Boton variante="secundario" onClick={() => setClienteEstado(c)}>{c.estado === 'Activo' ? 'Desactivar' : 'Reactivar'}</Boton>
                    )}
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      {mostrarRegistro && <RegistrarCliente alCerrar={() => setMostrarRegistro(false)} alRegistrar={() => { setMostrarRegistro(false); actualizar() }} />}
      {clienteSeleccionado !== null && <ClienteDetalle idUsuario={clienteSeleccionado} alCerrar={() => setClienteSeleccionado(null)} />}
      {clienteEditar && <EditarCliente datosCliente={clienteEditar} alCerrar={() => setClienteEditar(null)} alEditar={() => { setClienteEditar(null); actualizar() }} />}
      {clienteEstado && <CambiarEstadoCliente datosCliente={clienteEstado} alCerrar={() => setClienteEstado(null)} alCambiar={() => { setClienteEstado(null); actualizar() }} />}
    </section>
  )
}
export default Clientes
