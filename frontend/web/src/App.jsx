import { Navigate, Route, Routes } from 'react-router-dom'
import RutaProtegida from './rutas/RutaProtegida.jsx'
import MainLayout from './layout/MainLayout.jsx'
import { OPCIONES_MENU } from './layout/menu.js'
import Login from './paginas/acceso/Login.jsx'
import RecuperarContrasena from './paginas/acceso/RecuperarContrasena.jsx'
import CrearContrasena from './paginas/acceso/CrearContrasena.jsx'
import EnConstruccion from './paginas/general/EnConstruccion.jsx'
import RolesPermisos from './paginas/usuarios/RolesPermisos.jsx'
import Usuarios from './paginas/usuarios/Usuarios.jsx'
import Clientes from './paginas/clientes/Clientes.jsx'
import Entrenadores from './paginas/entrenadores/Entrenadores.jsx'
import UsuarioDetalle from './paginas/usuarios/UsuarioDetalle.jsx'
import RegistrarAdministrativo from './paginas/usuarios/RegistrarAdministrativo.jsx'
import Configuracion from './paginas/usuarios/Configuracion.jsx'
import Actividades from './paginas/actividades/Actividades.jsx'
import Espacios from './paginas/actividades/Espacios.jsx'
import Programacion from './paginas/actividades/Programacion.jsx'
import Inicio from './paginas/panel/Inicio.jsx'
import MiInformacion from './paginas/cliente/MiInformacion.jsx'

// Pantallas reales ya construidas: ruta -> componente.
// Cada responsable agrega aquí su pantalla cuando la termine; las rutas que no estén
// en esta lista muestran "En construcción".
const PANTALLAS = {
  '/inicio': <Inicio />,
  '/clientes': <Clientes />,
  '/actividades': <Actividades />,
  '/espacios': <Espacios />,
  '/programacion': <Programacion />,
  '/entrenadores': <Entrenadores />,
  '/usuarios': <Usuarios />,
  '/roles': <RolesPermisos />,
  '/configuracion': <Configuracion />,
}

// Todas las rutas de la aplicación
function App() {
  return (
    <Routes>
      {/* Rutas públicas: no exigen sesión */}
      <Route path="/login" element={<Login />} />
      <Route path="/recuperar-contrasena" element={<RecuperarContrasena />} />
      <Route path="/crear-contrasena" element={<CrearContrasena />} />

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

          {/* Pantallas que no están en el menú (detalles). El menú marca la opción padre:
              en /usuarios/5 queda resaltado "Usuarios" */}
          <Route element={<RutaProtegida rolesPermitidos={['Administrador']} />}>
            <Route path="/usuarios/registrar" element={<RegistrarAdministrativo />} />
            <Route path="/usuarios/:idUsuario" element={<UsuarioDetalle />} />
          </Route>

          {/* Mi información: se abre desde la tarjeta del usuario (no está en el menú) */}
          <Route element={<RutaProtegida rolesPermitidos={['Cliente']} />}>
            <Route path="/cliente/informacion" element={<MiInformacion />} />
          </Route>
        </Route>
      </Route>

      {/* Cualquier otra dirección: al login (si ya hay sesión, el login redirige a su inicio) */}
      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  )
}

export default App