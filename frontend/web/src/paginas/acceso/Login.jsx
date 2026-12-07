import { useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../../contexto/AuthContext.jsx'
import { obtenerMensajeError } from '../../api/cliente.js'
import { rutaInicial } from '../../rutas/rutaInicial.js'
import Boton from '../../componentes/Boton.jsx'
import CampoTexto from '../../componentes/CampoTexto.jsx'
import Aviso from '../../componentes/Aviso.jsx'
import AccesoLayout from './AccesoLayout.jsx'

// Iniciar sesión, Error de credenciales
// y Aviso de contraseña actualizada (llega desde Recuperar contraseña)
function Login() {
  const { sesion, iniciarSesion } = useAuth()
  const navegar = useNavigate()
  const ubicacion = useLocation()

  // Si viene de recuperar la contraseña, trae el correo y el mensaje de éxito
  const datosRecibidos = ubicacion.state || {}

  // Datos del formulario y estado de la pantalla
  const [correo, setCorreo] = useState(datosRecibidos.correo || '')
  const [contrasena, setContrasena] = useState('')
  const [error, setError] = useState('') // mensaje que devuelve el backend
  const [exito, setExito] = useState(datosRecibidos.mensaje || '') 
  const [cargando, setCargando] = useState(false) // evita enviar dos veces

  // Si ya hay sesión, no tiene sentido mostrar el login: va a la pantalla inicial de su rol
  if (sesion) {
    return <Navigate to={rutaInicial(sesion.rol)} replace />
  }

  async function enviar(evento) {
    evento.preventDefault() // evita que el formulario recargue la página
    setError('')
    setExito('')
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
    <AccesoLayout>
      <form className="acceso-formulario" onSubmit={enviar}>
        <h1>Iniciar sesión</h1>
        <p className="acceso-descripcion">Ingresa con tu correo electrónico y contraseña.</p>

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
        <CampoTexto
          id="contrasena"
          etiqueta="Contraseña"
          type="password"
          value={contrasena}
          onChange={(e) => setContrasena(e.target.value)}
          autoComplete="current-password"
          required
        />

        <Link className="acceso-enlace" to="/recuperar-contrasena">
          ¿Olvidaste tu contraseña?
        </Link>

        <Boton type="submit" disabled={cargando}>
          {cargando ? 'Ingresando...' : 'Ingresar'}
        </Boton>

        <p className="acceso-nota">Las cuentas las crea el gimnasio; no hay registro público.</p>
      </form>

      {exito && (
        <Aviso tipo="exito" alCerrar={() => setExito('')} className="acceso-aviso-flotante">
          {exito}
        </Aviso>
      )}
    </AccesoLayout>
  )
}

export default Login