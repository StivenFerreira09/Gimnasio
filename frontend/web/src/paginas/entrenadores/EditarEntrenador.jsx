import { useState } from 'react'
import cliente, { obtenerMensajeError, obtenerDetallesError } from '../../api/cliente.js'
import Modal from '../../componentes/Modal.jsx'
import CampoTexto from '../../componentes/CampoTexto.jsx'
import Boton from '../../componentes/Boton.jsx'
import Aviso from '../../componentes/Aviso.jsx'

function EditarEntrenador({ datosEntrenador, alCerrar, alEditar }) {
  const [datos, setDatos] = useState({
    nombre: datosEntrenador.nombre || '',
    documento: datosEntrenador.documento || '',
    correo: datosEntrenador.correo || '',
    telefono: datosEntrenador.telefono || '',
  })
  const [error, setError] = useState('')
  const [detalles, setDetalles] = useState({})
  const [guardando, setGuardando] = useState(false)

  function actualizar(evento) {
    const { name, value } = evento.target
    const valor = name === 'telefono'
      ? value.replace(/[^0-9]/g, '').slice(0, 10)
      : value
    setDatos(anterior => ({ ...anterior, [name]: valor }))
  }

  async function registrar(evento) {
    evento.preventDefault()
    setGuardando(true)
    setError('')
    setDetalles({})

    try {
      await cliente.put(`/entrenadores/${datosEntrenador.idUsuario}`, datos)
      alEditar()
    } catch (e) {
      setError(obtenerMensajeError(e))
      setDetalles(obtenerDetallesError(e))
    } finally {
      setGuardando(false)
    }
  }

  return (
    <Modal titulo="Editar entrenador"
      alCerrar={() => !guardando && alCerrar()}>

      <form onSubmit={registrar}>
        {error && <Aviso tipo="error">{error}</Aviso>}

        <CampoTexto
          id="nombre"
          name="nombre"
          etiqueta="Nombre completo"
          value={datos.nombre}
          onChange={actualizar}
          error={detalles.nombre}
          maxLength={150}
          required
        />

        <CampoTexto
          id="documento"
          name="documento"
          etiqueta="Documento"
          value={datos.documento}
          onChange={actualizar}
          error={detalles.documento}
          maxLength={20}
          required
        />

        <CampoTexto
          id="correo"
          name="correo"
          etiqueta="Correo electrónico"
          type="email"
          value={datos.correo}
          onChange={actualizar}
          error={detalles.correo}
          maxLength={150}
          required
        />

        <CampoTexto
          id="telefono"
          name="telefono"
          etiqueta="Teléfono (opcional)"
          type="tel"
          inputMode="numeric"
          pattern="[0-9]{10}"
          title="Ingrese un teléfono de 10 dígitos"
          value={datos.telefono}
          onChange={actualizar}
          error={detalles.telefono}
          maxLength={10}
        />

        <div className="modal-acciones">
          <Boton
            type="button"
            variante="secundario"
            onClick={alCerrar}
            disabled={guardando}>
            Cancelar
          </Boton>

          <Boton type="submit" disabled={guardando}>
            {guardando ? 'Guardando...' : 'Guardar cambios'}
          </Boton>
        </div>
      </form>
    </Modal>
  )
}

export default EditarEntrenador
