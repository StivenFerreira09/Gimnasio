import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '../contexto/AuthContext.jsx'
import { rutaInicial } from './rutaInicial.js'

// Protege las pantallas que exigen sesión.
// - Sin sesión: envía al login.
// - Con sesión, pero con un rol que no está en rolesPermitidos: envía a la pantalla inicial de su rol.
// - Si todo está bien: muestra la pantalla (Outlet).
// La seguridad real la hace el backend; esto evita mostrar pantallas que el usuario no puede usar.
function RutaProtegida({ rolesPermitidos }) {
  const { sesion } = useAuth()

  if (!sesion) {
    return <Navigate to="/login" replace />
  }

  if (rolesPermitidos && !rolesPermitidos.includes(sesion.rol)) {
    return <Navigate to={rutaInicial(sesion.rol)} replace />
  }

  return <Outlet />
}

export default RutaProtegida