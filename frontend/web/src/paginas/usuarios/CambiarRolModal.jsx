import { useState } from 'react'
import cliente, { obtenerMensajeError } from '../../api/cliente.js'
import Boton from '../../componentes/Boton.jsx'
import Aviso from '../../componentes/Aviso.jsx'
import Modal from '../../componentes/Modal.jsx'

// Roles del sistema (enum NombreRol de ms-autenticacion)
const ROLES = ['Administrador', 'Recepcionista', 'Entrenador', 'Cliente']

// Cambiar el rol de un usuario. Se abre desde el detalle del usuario.
// usuario: usuario al que se le cambia el rol.
// alCerrar: se llama al cancelar.
// alCambiar: se llama con el usuario actualizado que devolvió el backend.
function CambiarRolModal({ usuario, alCerrar, alCambiar }) {
  const [rolElegido, setRolElegido] = useState(usuario.rol) // empieza con el rol actual
  const [error, setError] = useState('')
  const [guardando, setGuardando] = useState(false)

  // Envía el nuevo rol a ms-autenticacion
  async function cambiarRol(evento) {
    evento.preventDefault()
    setError('')
    setGuardando(true)
    try {
      const respuesta = await cliente.put(`/autenticacion/usuarios/${usuario.idUsuario}/rol`, {
        rol: rolElegido,
      })
      alCambiar(respuesta.data.data)
    } catch (e) {
      // Ej.: CAMBIO_ROL_PROPIO o sin permiso para administrar roles
      setError(obtenerMensajeError(e))
      setGuardando(false)
    }
  }

  return (
    <Modal titulo="Cambiar rol" alCerrar={alCerrar}>
      <form onSubmit={cambiarRol}>
        <p className="usuarios-ayuda">{usuario.nombre}</p>

        {error && <Aviso tipo="error">{error}</Aviso>}

        <div className="campo">
          <label htmlFor="rol">Nuevo rol *</label>
          <select id="rol" className="campo-input" value={rolElegido} onChange={(e) => setRolElegido(e.target.value)}>
            {ROLES.map((rol) => (
              <option key={rol} value={rol}>
                {rol}
              </option>
            ))}
          </select>
          <span className="usuarios-ayuda">El usuario verá los permisos del nuevo rol al volver a iniciar sesión.</span>
        </div>

        <div className="modal-acciones">
          <Boton type="button" variante="secundario" onClick={alCerrar}>
            Cancelar
          </Boton>
          {/* Si se deja el mismo rol no hay nada que guardar */}
          <Boton type="submit" disabled={guardando || rolElegido === usuario.rol}>
            {guardando ? 'Cambiando...' : 'Cambiar rol'}
          </Boton>
        </div>
      </form>
    </Modal>
  )
}

export default CambiarRolModal