import { useState } from 'react'
import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../contexto/AuthContext.jsx'
import { opcionesDelRol, usaBarraInferior } from './menu.js'
import './MainLayout.css'
import Logo from '../componentes/Logo.jsx'

// Iniciales del nombre para el avatar: "Ana Martínez" -> "AM"
function obtenerIniciales(nombre) {
  return nombre
    .split(' ')
    .filter((parte) => parte !== '')
    .slice(0, 2)
    .map((parte) => parte[0].toUpperCase())
    .join('')
}

// Estructura común de las pantallas con sesión: menú + encabezado + contenido.
// - Computador: menú lateral fijo a la izquierda para todos los roles.
// - Celular: Administrador y Recepcionista abren el menú con el botón ☰;
//   Cliente y Entrenador usan una barra de opciones en la parte inferior.
function MainLayout() {
  const { sesion, cerrarSesion } = useAuth()
  const navegar = useNavigate()
  const [menuAbierto, setMenuAbierto] = useState(false) // menú lateral en celular

  const opciones = opcionesDelRol(sesion.rol)
  const barraInferior = usaBarraInferior(sesion.rol)

  function salir() {
    cerrarSesion()
    navegar('/login', { replace: true })
  }

  // Clase de cada opción del menú: "activa" cuando es la pantalla actual
  const claseOpcion = ({ isActive }) => (isActive ? 'menu-opcion activa' : 'menu-opcion')

  return (
    <div className={barraInferior ? 'layout con-barra-inferior' : 'layout'}>
      {/* Menú lateral */}
      <aside className={menuAbierto ? 'menu-lateral abierto' : 'menu-lateral'}>
        <div className="menu-logo">
          <Logo />
        </div>

        <div className="menu-usuario">
          <span className="avatar">{obtenerIniciales(sesion.nombre)}</span>
          <div>
            <div className="menu-usuario-nombre">{sesion.nombre}</div>
            <div className="menu-usuario-rol">{sesion.rol}</div>
          </div>
        </div>

        <nav className="menu-opciones">
          {opciones.map((opcion) => (
            <NavLink
              key={opcion.ruta}
              to={opcion.ruta}
              className={claseOpcion}
              onClick={() => setMenuAbierto(false)}
            >
              {opcion.texto}
            </NavLink>
          ))}
        </nav>

        <button type="button" className="menu-salir" onClick={salir}>
          Cerrar sesión
        </button>
      </aside>

      {/* Fondo oscuro detrás del menú abierto en celular: al tocarlo se cierra */}
      {menuAbierto && <div className="menu-fondo" onClick={() => setMenuAbierto(false)} />}

      <div className="layout-principal">
        <header className="encabezado">
          {!barraInferior && (
            <button
              type="button"
              className="boton-menu"
              aria-label="Abrir menú"
              onClick={() => setMenuAbierto(true)}
            >
              ☰
            </button>
          )}
          <span className="encabezado-marca">
            <Logo />
          </span>
          <span className="avatar">{obtenerIniciales(sesion.nombre)}</span>
        </header>

        {/* Aquí se muestra la pantalla de la ruta actual */}
        <main className="contenido">
          <Outlet />
        </main>
      </div>

      {/* Barra inferior: solo Cliente y Entrenador, solo en celular */}
      {barraInferior && (
        <nav className="barra-inferior">
          {opciones.map((opcion) => (
            <NavLink key={opcion.ruta} to={opcion.ruta} className={claseOpcion}>
              {opcion.texto}
            </NavLink>
          ))}
          <button type="button" className="menu-opcion" onClick={salir}>
            Salir
          </button>
        </nav>
      )}
    </div>
  )
}

export default MainLayout