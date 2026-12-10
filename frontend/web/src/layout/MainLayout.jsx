import { useState } from 'react'
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../contexto/AuthContext.jsx'
import { opcionesDelRol, usaBarraInferior } from './menu.js'
import Logo from '../componentes/Logo.jsx'
import Icono from '../componentes/Icono.jsx'
import { aplicarTema, leerTema } from '../estilos/tema.js'
import './MainLayout.css'

// Iniciales del nombre para el avatar: "Ana Martínez" -> "AM"
function obtenerIniciales(nombre) {
  return nombre
    .split(' ')
    .filter((parte) => parte !== '')
    .slice(0, 2)
    .map((parte) => parte[0].toUpperCase())
    .join('')
}

// Nombre y rol del usuario dentro de la tarjeta del menú
function DatosUsuario({ nombre, rol }) {
  return (
    <div className="menu-usuario-texto">
      <div className="menu-usuario-nombre" title={nombre}>
        {nombre}
      </div>
      <div className="menu-usuario-rol">{rol}</div>
    </div>
  )
}

// Estructura común de las pantallas con sesión: menú + encabezado + contenido.
// - Computador: menú lateral fijo a la izquierda para todos los roles; sin encabezado.
// - Celular: Administrador y Recepcionista abren el menú con el botón ☰ del encabezado;
//   Cliente y Entrenador usan una barra de opciones en la parte inferior.
function MainLayout() {
  const { sesion, cerrarSesion } = useAuth()
  const navegar = useNavigate()
  const [menuAbierto, setMenuAbierto] = useState(false) // menú lateral en celular
  const [tema, setTema] = useState(leerTema) // "oscuro" o "claro"

  const opciones = opcionesDelRol(sesion.rol)
  const barraInferior = usaBarraInferior(sesion.rol)
  // El Cliente abre "Mi información" desde la tarjeta del usuario
  const RUTA_MI_INFORMACION = '/cliente/informacion'
  const esCliente = sesion.rol === 'Cliente'
  const iniciales = obtenerIniciales(sesion.nombre)

  function salir() {
    cerrarSesion()
    navegar('/login', { replace: true })
  }

  // Pasa de oscuro a claro o al revés, y lo guarda en el navegador
  function cambiarTema() {
    const nuevoTema = tema === 'oscuro' ? 'claro' : 'oscuro'
    aplicarTema(nuevoTema)
    setTema(nuevoTema)
  }

  // Texto del botón: muestra el tema al que se va a cambiar
  const textoTema = tema === 'oscuro' ? 'Tema claro' : 'Tema oscuro'

  // Clase de cada opción del menú: "activa" cuando es la pantalla actual
  const claseOpcion = ({ isActive }) => (isActive ? 'menu-opcion activa' : 'menu-opcion')

  return (
    <div className={barraInferior ? 'layout con-barra-inferior' : 'layout'}>
      {/* Menú lateral */}
      <aside className={menuAbierto ? 'menu-lateral abierto' : 'menu-lateral'}>
        <div className="menu-logo">
          <Logo />
        </div>

        <nav className="menu-opciones">
          {opciones.map((opcion) => (
            <NavLink
              key={opcion.ruta}
              to={opcion.ruta}
              className={claseOpcion}
              onClick={() => setMenuAbierto(false)}
            >
              <Icono nombre={opcion.icono} tamano={20} />
              {opcion.texto}
            </NavLink>
          ))}
        </nav>

        {/* Tarjeta del usuario abajo del menú: nombre, rol y botón para cambiar el tema.
            Para el Cliente, el nombre es un enlace a "Mi información" */}
        <div className="menu-usuario">
          {esCliente ? (
            <NavLink
              to={RUTA_MI_INFORMACION}
              className="menu-usuario-datos menu-usuario-enlace"
              title="Ver mi información"
              onClick={() => setMenuAbierto(false)}
            >
              <span className="avatar">{iniciales}</span>
              <DatosUsuario nombre={sesion.nombre} rol={sesion.rol} />
            </NavLink>
          ) : (
            <div className="menu-usuario-datos">
              <span className="avatar">{iniciales}</span>
              <DatosUsuario nombre={sesion.nombre} rol={sesion.rol} />
            </div>
          )}
          <button type="button" className="boton-tema" aria-label={textoTema} title={textoTema} onClick={cambiarTema}>
            <Icono nombre="tema" tamano={20} />
          </button>
        </div>

        <button type="button" className="menu-opcion menu-salir" onClick={salir}>
          <Icono nombre="salir" tamano={20} />
          Cerrar sesión
        </button>
      </aside>

      {/* Fondo oscuro detrás del menú abierto en celular: al tocarlo se cierra */}
      {menuAbierto && <div className="menu-fondo" onClick={() => setMenuAbierto(false)} />}

      <div className="layout-principal">
        {/* Encabezado: solo en celular, con el botón ☰, el logo y el cambio de tema */}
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
          {/* En celular el Cliente no ve el menú lateral: su avatar abre "Mi información" */}
          {esCliente && (
            <Link to={RUTA_MI_INFORMACION} className="avatar" aria-label="Ver mi información" title="Ver mi información">
              {iniciales}
            </Link>
          )}
          <button type="button" className="boton-tema" aria-label={textoTema} title={textoTema} onClick={cambiarTema}>
            <Icono nombre="tema" tamano={22} />
          </button>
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
              <Icono nombre={opcion.icono} tamano={20} />
              {opcion.texto}
            </NavLink>
          ))}
          <button type="button" className="menu-opcion" onClick={salir}>
            <Icono nombre="salir" tamano={20} />
            Salir
          </button>
        </nav>
      )}
    </div>
  )
}

export default MainLayout