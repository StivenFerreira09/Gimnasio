import { useState } from 'react'
import entrenador, { obtenerMensajeError } from '../../api/cliente.js'
import Modal from '../../componentes/Modal.jsx'
import Boton from '../../componentes/Boton.jsx'
import Aviso from '../../componentes/Aviso.jsx'

function CambiarEstadoEntrenador({ datosEntrenador, alCerrar, alCambiar }) {
  const [guardando, setGuardando] = useState(false)
  const [error, setError] = useState('')

  const desactivar = datosEntrenador.estado === 'Activo'
  const accion = desactivar ? 'Desactivar' : 'Reactivar'
  const nuevoEstado = desactivar ? 'Inactivo' : 'Activo'

  async function confirmar() {
    if (guardando) return

    setGuardando(true)
    setError('')

    try {
      await entrenador.patch(`/entrenadores/${datosEntrenador.idUsuario}/estado`, {
        estado: nuevoEstado,
        confirmado: true,
      })

      alCambiar()
    } catch (e) {
      setError(obtenerMensajeError(e))
    } finally {
      setGuardando(false)
    }
  }

  return (
    <Modal
      titulo={`${accion} entrenador`}
      alCerrar={() => !guardando && alCerrar()}
    >
      {error && <Aviso tipo="error">{error}</Aviso>}

      <p>
        ¿Estás seguro de que deseas {accion.toLowerCase()} a{' '}
        <strong>{datosEntrenador.nombre}</strong>?
      </p>

      <p style={{ marginTop: '12px' }}>
        {desactivar
          ? 'El entrenador quedará inactivo. Si tiene actividades programadas, deberá reasignarlas antes de desactivarlo.'
          : 'El entrenador volverá a tener el estado activo.'}
      </p>

      <div className="modal-acciones">
        <Boton
          type="button"
          variante="secundario"
          onClick={alCerrar}
          disabled={guardando}
        >
          Cancelar
        </Boton>

        <Boton
          type="button"
          onClick={confirmar}
          disabled={guardando}
        >
          {guardando ? 'Procesando...' : accion}
        </Boton>
      </div>
    </Modal>
  )
}

export default CambiarEstadoEntrenador
