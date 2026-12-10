import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import cliente, {
  obtenerCodigoError,
  obtenerDetallesError,
  obtenerMensajeError,
} from '../../api/cliente.js'
import Boton from '../../componentes/Boton.jsx'
import CampoTexto from '../../componentes/CampoTexto.jsx'
import CampoCodigo from '../../componentes/CampoCodigo.jsx'
import Aviso from '../../componentes/Aviso.jsx'
import AccesoLayout from './AccesoLayout.jsx'
import Pasos from './Pasos.jsx'
import iconoVolver from '../../assets/icono-volver.svg'

// Reglas que también valida ms-autenticacion
const MINUTOS_VIGENCIA = 15
const INTENTOS_PERMITIDOS = 3
const MINIMO_CONTRASENA = 8
const MAXIMO_CONTRASENA = 20

// Oculta parte del correo para mostrarlo en pantalla: "stiven@correo.com" -> "s***@correo.com"
function enmascararCorreo(correo) {
  const [usuario, dominio] = correo.split('@')
  return `${usuario[0]}***@${dominio}`
}

// Convierte segundos en "mm:ss" para mostrar cuánto le queda al código
function formatearTiempo(segundos) {
  const minutos = String(Math.floor(segundos / 60)).padStart(2, '0')
  const resto = String(segundos % 60).padStart(2, '0')
  return `${minutos}:${resto}`
}

// Recuperar contraseña con código al correo, en 3 pasos:
//   1. Escribir el correo y pedir el código
//   2. Escribir el código de 6 dígitos. ms-autenticacion lo verifica; si es incorrecto
//      o venció, se muestra el error con los intentos que quedan
//   3. Escribir la nueva contraseña. El backend vuelve a validar el código al guardarla,
//      por si venció mientras tanto.
// Al terminar, vuelve al login con el aviso de contraseña actualizada
function RecuperarContrasena() {
  const navegar = useNavigate()

  const [paso, setPaso] = useState(1)
  const [correo, setCorreo] = useState('')
  const [codigo, setCodigo] = useState('')
  const [contrasena, setContrasena] = useState('')
  const [confirmacion, setConfirmacion] = useState('')

  const [error, setError] = useState('') // mensaje general del paso actual
  const [erroresCampos, setErroresCampos] = useState({}) // errores de la nueva contraseña
  const [cargando, setCargando] = useState(false)

  // Datos del código enviado
  const [venceEn, setVenceEn] = useState(null) // fecha en que vence el código
  const [intentos, setIntentos] = useState(INTENTOS_PERMITIDOS) // intentos que quedan
  const [codigoInvalido, setCodigoInvalido] = useState(false) // venció o se agotaron los intentos
  const [ahora, setAhora] = useState(() => Date.now()) // la función solo se ejecuta la primera vez

  // Actualiza la hora cada segundo para la cuenta regresiva del código
  useEffect(() => {
    const reloj = setInterval(() => setAhora(Date.now()), 1000)
    return () => clearInterval(reloj) // se detiene al salir de la pantalla
  }, [])

  const segundosRestantes = venceEn ? Math.max(0, Math.floor((venceEn - ahora) / 1000)) : 0
  const codigoVencido = paso === 2 && venceEn !== null && segundosRestantes === 0

  // Paso 1 (y "Reenviar código"): pide a ms-autenticacion un código nuevo
  async function solicitarCodigo() {
    setError('')
    setCargando(true)
    try {
      await cliente.post('/autenticacion/contrasena/recuperar/solicitar', { correo })
      // Cada código nuevo reemplaza al anterior: se reinician el tiempo y los intentos
      setVenceEn(Date.now() + MINUTOS_VIGENCIA * 60 * 1000)
      setIntentos(INTENTOS_PERMITIDOS)
      setCodigoInvalido(false)
      setCodigo('')
      setPaso(2)
    } catch (e) {
      // Ej.: el correo no pertenece a ninguna cuenta
      setError(obtenerMensajeError(e))
    } finally {
      setCargando(false)
    }
  }

  function enviarCorreo(evento) {
    evento.preventDefault()
    solicitarCodigo()
  }

  // Muestra el error de un código incorrecto o inválido en el paso 2
  // Devuelve true si el error era de código, para que quien llama sepa que ya se manejó
  function mostrarErrorDeCodigo(e) {
    const codigoError = obtenerCodigoError(e)
    if (codigoError === 'CODIGO_INCORRECTO') {
      // El backend descontó un intento
      setIntentos(intentos - 1)
    } else if (codigoError === 'CODIGO_INVALIDO') {
      // Venció o se agotaron los intentos: hay que pedir otro código
      setCodigoInvalido(true)
      setIntentos(0)
    } else {
      return false
    }
    setError(obtenerMensajeError(e))
    setCodigo('')
    setPaso(2)
    return true
  }

  // Paso 2: ms-autenticacion verifica el código; si es correcto, pasa a la nueva contraseña
  async function verificarCodigo(evento) {
    evento.preventDefault()
    if (codigoVencido) {
      setCodigoInvalido(true)
      setError('El código venció. Solicita un código nuevo.')
      return
    }
    if (codigo.length !== 6) {
      setError('Escribe los 6 dígitos del código.')
      return
    }

    setError('')
    setCargando(true)
    try {
      await cliente.post('/autenticacion/contrasena/recuperar/verificar', { correo, codigo })
      setPaso(3)
    } catch (e) {
      if (!mostrarErrorDeCodigo(e)) {
        setError(obtenerMensajeError(e))
      }
    } finally {
      setCargando(false)
    }
  }

  // Paso 3: valida la contraseña y envía todo a ms-autenticacion
  async function guardarContrasena(evento) {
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
      await cliente.post('/autenticacion/contrasena/recuperar/restablecer', {
        correo,
        codigo,
        contrasena,
        confirmacion,
      })
      // vuelve al login con el correo escrito y el aviso de éxito
      navegar('/login', {
        replace: true,
        state: { correo, mensaje: 'Contraseña actualizada. Ya puedes iniciar sesión.' },
      })
    } catch (e) {
      // Si el código venció mientras escribía la contraseña, vuelve al paso 2
      if (mostrarErrorDeCodigo(e)) return
      if (obtenerCodigoError(e) === 'IDENTIDAD_NO_VERIFICADA') {
        setError(obtenerMensajeError(e))
        setPaso(1)
      } else {
        // Contraseña inválida o confirmación distinta: se muestran los errores por campo
        setErroresCampos(obtenerDetallesError(e))
        setError(obtenerMensajeError(e))
      }
    } finally {
      setCargando(false)
    }
  }

  return (
    <AccesoLayout>
      {/* ---------- Paso 1: correo ---------- */}
      {paso === 1 && (
        <form className="acceso-formulario" onSubmit={enviarCorreo}>
          <Link className="acceso-enlace acceso-volver" to="/login">
            <img src={iconoVolver} alt="" width="16" height="16" />
            Volver a iniciar sesión
          </Link>
          <Pasos actual={1} />
          <h1>Recuperar contraseña</h1>
          <p className="acceso-descripcion">
            Escribe el correo electrónico asociado a tu cuenta. Te enviaremos un código de un solo
            uso.
          </p>

          {error && <Aviso tipo="error">{error}</Aviso>}

          <CampoTexto
            id="correo"
            etiqueta="Correo electrónico"
            type="email"
            placeholder="nombre@ejemplo.com"
            value={correo}
            onChange={(e) => setCorreo(e.target.value)}
            autoComplete="email"
            required
          />
          <Boton type="submit" disabled={cargando}>
            {cargando ? 'Enviando...' : 'Enviar código'}
          </Boton>
        </form>
      )}

      {/* ---------- Paso 2: código ---------- */}
      {paso === 2 && (
        <form className="acceso-formulario" onSubmit={verificarCodigo}>
          <Pasos actual={2} />
          <h1>Ingresa el código</h1>

          {error ? (
            <Aviso tipo="error">{error}</Aviso>
          ) : (
            <p className="acceso-descripcion">
              Enviamos un código de 6 dígitos al correo {enmascararCorreo(correo)}.
            </p>
          )}

          <CampoCodigo valor={codigo} alCambiar={setCodigo} conError={error !== ''} />

          {!codigoInvalido && (
            <p className="acceso-detalle">
              {codigoVencido
                ? 'El código venció.'
                : `El código vence en ${formatearTiempo(segundosRestantes)}`}{' '}
              · Intentos restantes: {intentos}
            </p>
          )}

          <Boton type="submit" disabled={codigoInvalido || cargando}>
            {cargando ? 'Verificando...' : 'Verificar código'}
          </Boton>

          <button
            type="button"
            className="acceso-enlace"
            onClick={solicitarCodigo}
            disabled={cargando}
          >
            {codigoInvalido ? 'Solicitar un código nuevo' : 'Reenviar código'}
          </button>
        </form>
      )}

      {/* ---------- Paso 3: nueva contraseña ---------- */}
      {paso === 3 && (
        <form className="acceso-formulario" onSubmit={guardarContrasena}>
          <Pasos actual={3} />
          <h1>Crea una contraseña nueva</h1>

          {error && <Aviso tipo="error">{error}</Aviso>}

          <div>
            <CampoTexto
              id="contrasena"
              etiqueta="Nueva contraseña"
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
            {cargando ? 'Guardando...' : 'Guardar contraseña'}
          </Boton>
        </form>
      )}
    </AccesoLayout>
  )
}

export default RecuperarContrasena