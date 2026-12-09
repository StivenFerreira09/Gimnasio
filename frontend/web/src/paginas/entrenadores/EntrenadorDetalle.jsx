import { useEffect, useState } from 'react'
import cliente, { obtenerMensajeError } from '../../api/cliente.js'
import Modal from '../../componentes/Modal.jsx'
import Boton from '../../componentes/Boton.jsx'
import Aviso from '../../componentes/Aviso.jsx'
import Insignia from '../../componentes/Insignia.jsx'

function EntrenadorDetalle({ idUsuario, alCerrar }) {
  const [datos, setDatos] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function consultar() {
      try {
        const respuesta = await cliente.get(`/entrenadores/${idUsuario}`)
        setDatos(respuesta.data.data)
      } catch (e) {
        setError(obtenerMensajeError(e))
      } finally {
        setCargando(false)
      }
    }

    consultar()
  }, [idUsuario])

  return (
    <Modal titulo="Detalle del entrenador" alCerrar={alCerrar}>
      {cargando && <p>Cargando información...</p>}
      {error && <Aviso tipo="error">{error}</Aviso>}

      {datos && (
        <dl className="usuarios-datos">
          <div>
            <dt>Nombre completo</dt>
            <dd>{datos.nombre}</dd>
          </div>
          <div>
            <dt>Documento</dt>
            <dd>{datos.documento}</dd>
          </div>
          <div>
            <dt>Correo electrónico</dt>
            <dd>{datos.correo}</dd>
          </div>
          <div>
            <dt>Teléfono</dt>
            <dd>{datos.telefono || 'Sin teléfono'}</dd>
          </div>
          <div>
            <dt>Estado</dt>
            <dd>
              <Insignia tipo={datos.estado === 'Activo' ? 'exito' : 'peligro'}>
                {datos.estado}
              </Insignia>
            </dd>
          </div>
        </dl>
      )}

      <div className="modal-acciones">
        <Boton variante="secundario" onClick={alCerrar}>
          Cerrar
        </Boton>
      </div>
    </Modal>
  )
}

export default EntrenadorDetalle
