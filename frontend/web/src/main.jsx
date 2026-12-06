import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'
import { AuthProvider } from './contexto/AuthContext.jsx'
import App from './App.jsx'
import './estilos/variables.css'
import './estilos/global.css'

// Punto de arranque de la aplicación.
// BrowserRouter: permite navegar entre pantallas con URLs (/login, /clientes...).
// AuthProvider: comparte la sesión (usuario, rol, token) con todas las pantallas.
createRoot(document.getElementById('root')).render(
  <StrictMode>
    <BrowserRouter>
      <AuthProvider>
        <App />
      </AuthProvider>
    </BrowserRouter>
  </StrictMode>,
)