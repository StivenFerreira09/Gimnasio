import { useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import cliente, { obtenerCodigoError, obtenerDetallesError, obtenerMensajeError } from '../../api/cliente.js'
import Boton from '../../componentes/Boton.jsx'
import CampoTexto from '../../componentes/CampoTexto.jsx'
import Aviso from '../../componentes/Aviso.jsx'
import AccesoLayout from './AccesoLayout.jsx'

// Mismas reglas que CrearContrasenaRequest en ms-autenticacion
const MINIMO_CONTRASENA = 8
const MAXIMO_CONTRASENA = 20

// Crear contraseña. Pantalla pública: se abre desde el enlace que llega al correo
// después de registrar al usuario, por ejemplo: /crear-contrasena?token=abc123
// El enlace es de un solo uso y vence a las 24 horas.
function CrearContrasena() {
  const navegar = useNavigate()
  const [parametros] = useSearchParams()
  const token = parametros.get('token') || ''

  const [contrasena, setContrasena] = useState('')
  const [confirmacion, setConfirmacion] = useState('')
  const [erroresCampos, setErroresCampos] = useState({})
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(false)

  // Mensaje del enlace inválido: si la dirección no trae token, no hace falta preguntarle al backend
  const [enlaceInvalido, setEnlaceInvalido] = useState(
    token === '' ? 'El enlace no es válido. Revisa que lo hayas copiado completo desde el correo.' : '',
  )

  async function crearContrasena(evento) {
    evento.preventDefault()

    // Validación en pantalla, con las mismas reglas del backend
    const errores = {}
    if (contrasena.length < MINIMO_CONTRASENA || contrasena.length > MAXIMO_CONTRASENA) {
      errores.contrasena = `La contraseña debe tener entre ${MINIMO_CONTRASENA} y ${MAXIMO_CONTRASENA} caracteres`
    }
    if (contrasena !== confirmacion) {
      errores.confirmacion = 'La contraseña y su confirmación no coinciden'
    }
    setErroresCampos(errores)
    if (Object.keys(errores).length > 0) return

    setError('')
    setCargando(true)
    try {
      await cliente.post('/autenticacion/contrasena/crear', { token, contrasena, confirmacion })
      // Vuelve al login con el aviso de éxito
      navegar('/login', {
        replace: true,
        state: { mensaje: 'Contraseña creada. Ya puedes iniciar sesión.' },
      })
    } catch (e) {
      const codigo = obtenerCodigoError(e)
      if (codigo === 'ENLACE_INVALIDO') {
        // El enlace no existe, ya se usó o venció (A10)
        setEnlaceInvalido(obtenerMensajeError(e))
      } else if (codigo === 'CONTRASENAS_NO_COINCIDEN' || codigo === 'DATOS_INVALIDOS') {
        setErroresCampos(obtenerDetallesError(e))
        setError(obtenerMensajeError(e))
      } else {
        setError(obtenerMensajeError(e))
      }
    } finally {
      setCargando(false)
    }
  }

  // ---------- Enlace inválido o vencido ----------
  if (enlaceInvalido) {
    return (
      <AccesoLayout>
        <div className="acceso-formulario">
          <h1>Enlace no válido</h1>
          <Aviso tipo="error">{enlaceInvalido}</Aviso>
          <p className="acceso-descripcion">
            Si ya habías creado tu contraseña, inicia sesión. Si no, recupérala con un código que te enviaremos al
            correo.
          </p>
          <Boton type="button" onClick={() => navegar('/recuperar-contrasena')}>
            Recuperar contraseña
          </Boton>
          <Link className="acceso-enlace" to="/login">
            Ir a iniciar sesión
          </Link>
        </div>
      </AccesoLayout>
    )
  }

  // ---------- Crear contraseña ----------
  return (
    <AccesoLayout>
      <form className="acceso-formulario" onSubmit={crearContrasena}>
        <h1>Crea tu contraseña</h1>
        <p className="acceso-descripcion">
          Escribe la contraseña con la que vas a iniciar sesión. Este enlace solo se puede usar una vez.
        </p>

        {error && <Aviso tipo="error">{error}</Aviso>}

        <div>
          <CampoTexto
            id="contrasena"
            etiqueta="Contraseña"
            type="password"
            value={contrasena}
            onChange={(e) => setContrasena(e.target.value)}
            autoComplete="new-password"
            error={erroresCampos.contrasena}
            required
          />
          {!erroresCampos.contrasena && (
            <p className="acceso-detalle">
              Entre {MINIMO_CONTRASENA} y {MAXIMO_CONTRASENA} caracteres
            </p>
          )}
        </div>
        <CampoTexto
          id="confirmacion"
          etiqueta="Confirmar contraseña"
          type="password"
          value={confirmacion}
          onChange={(e) => setConfirmacion(e.target.value)}
          autoComplete="new-password"
          error={erroresCampos.confirmacion}
          required
        />
        <Boton type="submit" disabled={cargando}>
          {cargando ? 'Guardando...' : 'Crear contraseña'}
        </Boton>
      </form>
    </AccesoLayout>
  )
}

export default CrearContrasena