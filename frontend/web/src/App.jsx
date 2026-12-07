import { Navigate, Route, Routes } from 'react-router-dom'
import RutaProtegida from './rutas/RutaProtegida.jsx'
import MainLayout from './layout/MainLayout.jsx'
import { OPCIONES_MENU } from './layout/menu.js'
import Login from './paginas/acceso/Login.jsx'
import RecuperarContrasena from './paginas/acceso/RecuperarContrasena.jsx'
import EnConstruccion from './paginas/general/EnConstruccion.jsx'
import RolesPermisos from './paginas/usuarios/RolesPermisos.jsx'

// Pantallas reales ya construidas: ruta -> componente.
// Cada responsable agrega aquí su pantalla cuando la termine; las rutas que no estén
// en esta lista muestran "En construcción".
const PANTALLAS = {
  // '/clientes': <Clientes />,
  '/roles': <RolesPermisos />,
}

// Todas las rutas de la aplicación
function App() {
  return (
    <Routes>
      {/* Rutas públicas: no exigen sesión */}
      <Route path="/login" element={<Login />} />
      <Route path="/recuperar-contrasena" element={<RecuperarContrasena />} />

      {/* Rutas con sesión: primero se exige sesión, luego se muestra el menú (MainLayout),
          y cada pantalla exige que el rol del usuario esté en su lista del menú */}
      <Route element={<RutaProtegida />}>
        <Route element={<MainLayout />}>
          {OPCIONES_MENU.map((opcion) => (
            <Route key={opcion.ruta} element={<RutaProtegida rolesPermitidos={opcion.roles} />}>
              <Route
                path={opcion.ruta}
                element={PANTALLAS[opcion.ruta] || <EnConstruccion titulo={opcion.texto} />}
              />
            </Route>
          ))}
        </Route>
      </Route>

      {/* Cualquier otra dirección: al login (si ya hay sesión, el login redirige a su inicio) */}
      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  )
}

export default App