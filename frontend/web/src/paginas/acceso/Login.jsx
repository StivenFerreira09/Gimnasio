import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../../contexto/AuthContext.jsx'
import { obtenerMensajeError } from '../../api/cliente.js'
import { rutaInicial } from '../../rutas/rutaInicial.js'
import Boton from '../../componentes/Boton.jsx'
import CampoTexto from '../../componentes/CampoTexto.jsx'
import './Acceso.css'

// A1. Iniciar sesión  y A2. Error de credenciales
function Login() {
  const { sesion, iniciarSesion } = useAuth()
  const navegar = useNavigate()

  // Datos del formulario y estado de la pantalla
  const [correo, setCorreo] = useState('')
  const [contrasena, setContrasena] = useState('')
  const [error, setError] = useState('') // mensaje que devuelve el backend
  const [cargando, setCargando] = useState(false) // evita enviar dos veces

  // Si ya hay sesión, no tiene sentido mostrar el login: va a la pantalla inicial de su rol
  if (sesion) {
    return <Navigate to={rutaInicial(sesion.rol)} replace />
  }

  async function enviar(evento) {
    evento.preventDefault() // evita que el formulario recargue la página
    setError('')
    setCargando(true)
    try {
      const nuevaSesion = await iniciarSesion(correo, contrasena)
      navegar(rutaInicial(nuevaSesion.rol), { replace: true })
    } catch (e) {
      // Ej.: "Correo o contraseña incorrectos" (401) o cuenta inactiva (403)
      setError(obtenerMensajeError(e))
    } finally {
      setCargando(false)
    }
  }

  return (
    <div className="acceso">
      <form className="acceso-tarjeta" onSubmit={enviar}>
        <div className="acceso-logo">Gymrat</div>
        <h1>Iniciar sesión</h1>

        {error && <div className="acceso-error">{error}</div>}

        <CampoTexto
          id="correo"
          etiqueta="Correo"
          type="email"
          value={correo}
          onChange={(e) => setCorreo(e.target.value)}
          autoComplete="email"
          required
        />
        <CampoTexto
          id="contrasena"
          etiqueta="Contraseña"
          type="password"
          value={contrasena}
          onChange={(e) => setContrasena(e.target.value)}
          autoComplete="current-password"
          required
        />

        <Boton type="submit" disabled={cargando}>
          {cargando ? 'Ingresando...' : 'Ingresar'}
        </Boton>

        <Link className="acceso-enlace" to="/recuperar-contrasena">
          ¿Olvidaste tu contraseña?
        </Link>
      </form>
    </div>
  )
}

export default Login