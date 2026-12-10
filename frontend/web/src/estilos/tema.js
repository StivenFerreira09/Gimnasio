// Tema de la aplicación: "oscuro" o "claro".
// La elección se guarda en el navegador, así cada persona conserva la suya en su equipo.
// Los colores de cada tema están en variables.css: aquí solo se pone data-tema en <html>.

const CLAVE_TEMA = 'gymrat-tema'

// Devuelve el tema guardado; si no hay ninguno (o el navegador no deja leer), el oscuro
export function leerTema() {
  try {
    return localStorage.getItem(CLAVE_TEMA) === 'claro' ? 'claro' : 'oscuro'
  } catch {
    return 'oscuro'
  }
}

// Aplica el tema en la página y lo guarda para la próxima vez
export function aplicarTema(tema) {
  document.documentElement.dataset.tema = tema
  try {
    localStorage.setItem(CLAVE_TEMA, tema)
  } catch {
    // Si el navegador no deja guardar, el tema igual se aplica mientras la página esté abierta
  }
}