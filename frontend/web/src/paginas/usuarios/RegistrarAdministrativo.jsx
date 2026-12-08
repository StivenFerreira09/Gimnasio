import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import cliente, { obtenerCodigoError, obtenerDetallesError, obtenerMensajeError } from '../../api/cliente.js'
import Boton from '../../componentes/Boton.jsx'
import CampoTexto from '../../componentes/CampoTexto.jsx'
import Aviso from '../../componentes/Aviso.jsx'
import Modal from '../../componentes/Modal.jsx'
import './Usuarios.css'

// Por esta pantalla solo se registran estos dos roles.
// Clientes y entrenadores se registran desde sus propios módulos.
const ROLES_ADMINISTRATIVOS = ['Administrador', 'Recepcionista']

const FORMULARIO_VACIO = { nombre: '', documento: '', telefono: '', correo: '', rol: 'Recepcionista' }

// Revisa el formulario con las mismas reglas de CrearUsuarioRequest en ms-autenticacion.
// Devuelve un objeto con el error de cada campo; si está vacío, el formulario es válido.
function validar(datos) {
  const errores = {}
  if (datos.nombre.trim() === '') errores.nombre = 'Escribe el nombre completo'
  if (datos.documento.trim() === '') errores.documento = 'Escribe el número de documento'
  else if (datos.documento.trim().length > 20) errores.documento = 'El documento debe tener máximo 20 caracteres'
  if (datos.telefono.trim().length > 10) errores.telefono = 'El teléfono debe tener máximo 10 caracteres'
  if (datos.correo.trim() === '') errores.correo = 'Escribe el correo electrónico'
  else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(datos.correo.trim())) errores.correo = 'El correo no tiene un formato válido'
  return errores
}

// Registrar administrador o recepcionista. Solo la ve el Administrador.
// No se escribe contraseña: al registrar, ms-autenticacion genera un enlace de un solo uso
// para que el usuario cree la suya. Al terminar se muestra el resultado.
function RegistrarAdministrativo() {
  const navegar = useNavigate()

  const [datos, setDatos] = useState(FORMULARIO_VACIO)
  const [erroresCampos, setErroresCampos] = useState({}) // error de cada campo
  const [error, setError] = useState('') // error general
  const [guardando, setGuardando] = useState(false)
  const [registrado, setRegistrado] = useState(null) // usuario creado: abre la ventana de éxito

  // Actualiza un campo y borra su error mientras el usuario lo corrige
  function cambiarCampo(evento) {
    const { name, value } = evento.target
    setDatos({ ...datos, [name]: value })
    if (erroresCampos[name]) setErroresCampos({ ...erroresCampos, [name]: undefined })
  }

  async function registrar(evento) {
    evento.preventDefault()
    setError('')

    const errores = validar(datos)
    setErroresCampos(errores)
    if (Object.keys(errores).length > 0) return

    setGuardando(true)
    try {
      await cliente.post('/autenticacion/usuarios/administrativos', {
        nombre: datos.nombre.trim(),
        documento: datos.documento.trim(),
        telefono: datos.telefono.trim() === '' ? null : datos.telefono.trim(),
        correo: datos.correo.trim(),
        rol: datos.rol,
      })
      setRegistrado({ nombre: datos.nombre.trim(), rol: datos.rol, correo: datos.correo.trim().toLowerCase() })
    } catch (e) {
      const codigo = obtenerCodigoError(e)
      if (codigo === 'DATO_DUPLICADO' || codigo === 'DATOS_INVALIDOS') {
        // El backend indica el campo con problema (ej.: correo o documento repetido)
        setErroresCampos(obtenerDetallesError(e))
      } else {
        setError(obtenerMensajeError(e))
      }
    } finally {
      setGuardando(false)
    }
  }

  // "Registrar otro usuario": deja el formulario limpio
  function registrarOtro() {
    setRegistrado(null)
    setDatos(FORMULARIO_VACIO)
    setErroresCampos({})
  }

  return (
    <section className="usuarios">
      <div className="usuarios-encabezado">
        <div>
          <p className="usuarios-migas">
            <Link to="/usuarios">Usuarios</Link> / Registrar
          </p>
          <h1>Registrar administrador o recepcionista</h1>
          <p className="usuarios-subtitulo">El correo registrado será su acceso. Los campos con * son obligatorios.</p>
        </div>
      </div>

      {error && <Aviso tipo="error">{error}</Aviso>}

      <form className="usuarios-tarjeta usuarios-formulario" onSubmit={registrar} noValidate>
        <div className="usuarios-campos">
          <CampoTexto
            id="nombre"
            name="nombre"
            etiqueta="Nombre completo *"
            value={datos.nombre}
            onChange={cambiarCampo}
            maxLength={150}
            autoComplete="off"
            error={erroresCampos.nombre}
          />
          <CampoTexto
            id="documento"
            name="documento"
            etiqueta="Número de documento *"
            value={datos.documento}
            onChange={cambiarCampo}
            maxLength={20}
            inputMode="numeric"
            autoComplete="off"
            error={erroresCampos.documento}
          />
          <CampoTexto
            id="telefono"
            name="telefono"
            etiqueta="Teléfono (opcional)"
            type="tel"
            value={datos.telefono}
            onChange={cambiarCampo}
            maxLength={10}
            autoComplete="off"
            error={erroresCampos.telefono}
          />
          <div>
            <CampoTexto
              id="correo"
              name="correo"
              etiqueta="Correo electrónico *"
              type="email"
              placeholder="correo@ejemplo.com"
              value={datos.correo}
              onChange={cambiarCampo}
              maxLength={150}
              autoComplete="off"
              error={erroresCampos.correo}
            />
            {!erroresCampos.correo && (
              <p className="usuarios-ayuda usuarios-ayuda-campo">Debe tener formato válido y ser único en el sistema.</p>
            )}
          </div>

          <div className="campo usuarios-campo-ancho">
            <label htmlFor="rol">Rol *</label>
            <select id="rol" name="rol" className="campo-input" value={datos.rol} onChange={cambiarCampo}>
              {ROLES_ADMINISTRATIVOS.map((rol) => (
                <option key={rol} value={rol}>
                  {rol}
                </option>
              ))}
            </select>
          </div>
        </div>

        {/* Reemplaza los campos de contraseña: la contraseña la crea el propio usuario */}
        <Aviso tipo="info">
          No se escribe contraseña: el usuario recibirá en su correo un enlace para crearla. El enlace vence en 24
          horas.
        </Aviso>

        <div className="usuarios-botones usuarios-botones-formulario">
          <Boton type="button" variante="secundario" onClick={() => navegar('/usuarios')}>
            Cancelar
          </Boton>
          <Boton type="submit" disabled={guardando}>
            {guardando ? 'Registrando...' : 'Registrar usuario'}
          </Boton>
        </div>
      </form>

      {/* Usuario registrado correctamente */}
      {registrado && (
        <Modal titulo="¡Usuario registrado correctamente!" alCerrar={registrarOtro}>
          <p className="usuarios-ayuda">
            {registrado.nombre} · {registrado.rol} · {registrado.correo}
          </p>
          <p>Se envió a su correo un enlace para crear la contraseña. Cuando la cree, podrá iniciar sesión.</p>
          <div className="modal-acciones">
            <Boton variante="secundario" onClick={registrarOtro}>
              Registrar otro usuario
            </Boton>
            <Boton onClick={() => navegar('/usuarios')}>Ver usuarios</Boton>
          </div>
        </Modal>
      )}
    </section>
  )
}

export default RegistrarAdministrativo