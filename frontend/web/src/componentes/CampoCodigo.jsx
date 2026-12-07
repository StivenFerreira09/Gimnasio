import { useRef } from 'react'
import './CampoCodigo.css'

// Campo para el código de 6 dígitos: una casilla por dígito
// valor: texto con los dígitos escritos
// alCambiar: recibe el nuevo texto cada vez que cambia.
// conError: pinta las casillas en rojo
function CampoCodigo({ valor, alCambiar, conError = false, longitud = 6 }) {
  const casillas = useRef([]) // referencias a cada casilla, para mover el cursor

  // Al escribir un dígito se guarda y el cursor pasa a la siguiente casilla.
  // Los dígitos se llenan en orden: si se escribe más adelante, va en la primera casilla vacía
  function escribir(indice, texto) {
    const digito = texto.replace(/\D/g, '').slice(-1) // solo números, el último escrito
    if (!digito) return
    const posicion = Math.min(indice, valor.length)
    const nuevo = (valor.slice(0, posicion) + digito + valor.slice(posicion + 1)).slice(0, longitud)
    alCambiar(nuevo)
    if (posicion < longitud - 1) casillas.current[posicion + 1].focus()
  }

  // Con la tecla de borrar se quita el dígito; si la casilla ya estaba vacía,
  // se borra el anterior y el cursor vuelve a esa casilla
  function teclear(indice, evento) {
    if (evento.key !== 'Backspace') return
    evento.preventDefault()
    if (indice < valor.length) {
      alCambiar(valor.slice(0, indice))
    } else if (indice > 0) {
      alCambiar(valor.slice(0, indice - 1))
      casillas.current[indice - 1].focus()
    }
  }

  // Si el usuario pega el código completo, se reparte en las casillas
  function pegar(evento) {
    evento.preventDefault()
    const pegado = evento.clipboardData.getData('text').replace(/\D/g, '').slice(0, longitud)
    alCambiar(pegado)
    casillas.current[Math.min(pegado.length, longitud - 1)].focus()
  }

  return (
    <div className="campo-codigo" onPaste={pegar}>
      {Array.from({ length: longitud }, (_, indice) => (
        <input
          key={indice}
          ref={(elemento) => (casillas.current[indice] = elemento)}
          className={conError ? 'casilla con-error' : 'casilla'}
          type="text"
          inputMode="numeric"
          autoComplete={indice === 0 ? 'one-time-code' : 'off'}
          maxLength={2}
          value={valor[indice] || ''}
          onChange={(e) => escribir(indice, e.target.value)}
          onKeyDown={(e) => teclear(indice, e)}
          aria-label={`Dígito ${indice + 1}`}
        />
      ))}
    </div>
  )
}

export default CampoCodigo