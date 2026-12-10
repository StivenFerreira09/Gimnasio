import { useEffect, useState } from 'react'
import cliente, { obtenerCodigoError, obtenerDetallesError, obtenerMensajeError } from '../../api/cliente.js'
import Boton from '../../componentes/Boton.jsx'
import CampoTexto from '../../componentes/CampoTexto.jsx'
import Aviso from '../../componentes/Aviso.jsx'
import './Configuracion.css'

// Ruta de ms-panel-control a través del gateway
const RUTA_CONFIGURACION = '/panel-control/configuracion'

// Revisa los días con la misma regla del backend: entero mayor o igual a 1.
// Devuelve el mensaje de error, o una cadena vacía si el valor es válido
function validarDias(texto) {
  if (texto.trim() === '') return 'Escribe los días de aviso'
  if (!/^\d+$/.test(texto.trim())) return 'Escribe un número entero, sin decimales'
  if (Number(texto) < 1) return 'Los días de aviso deben ser 1 o más'
  return ''
}

// Configuracion. Solo la ve el Administrador.
// Define con cuántos días de anticipación una membresía activa se considera
// "próxima a vencer". El valor lo guarda ms-panel-control y aplica en todo el gimnasio.
function Configuracion() {
  const [diasGuardados, setDiasGuardados] = useState(null) // valor que tiene el backend
  const [dias, setDias] = useState('') // lo que está escrito en el campo
  const [errorCampo, setErrorCampo] = useState('')
  const [error, setError] = useState('') // error general
  const [exito, setExito] = useState('')
  const [cargando, setCargando] = useState(true)
  const [guardando, setGuardando] = useState(false)
  const [intento, setIntento] = useState(0) // al aumentarlo se vuelve a consultar (botón "Reintentar")

  // Consulta el valor actual al entrar a la pantalla y cada vez que se reintenta
  useEffect(() => {
    async function cargar() {
      try {
        const respuesta = await cliente.get(RUTA_CONFIGURACION)
        const valor = respuesta.data.data.diasAvisoVencimiento // ApiResponse: los datos van en "data"
        setDiasGuardados(valor)
        setDias(String(valor))
      } catch (e) {
        setError(obtenerMensajeError(e))
      } finally {
        setCargando(false)
      }
    }
    cargar()
  }, [intento])

  function reintentar() {
    setError('')
    setCargando(true)
    setIntento(intento + 1)
  }

  // Actualiza el campo y borra los mensajes mientras el usuario corrige
  function cambiarDias(evento) {
    setDias(evento.target.value)
    setErrorCampo('')
    setExito('')
  }

  async function guardar(evento) {
    evento.preventDefault()
    setError('')
    setExito('')

    const mensaje = validarDias(dias)
    setErrorCampo(mensaje)
    if (mensaje) return

    setGuardando(true)
    try {
      const respuesta = await cliente.put(RUTA_CONFIGURACION, { diasAvisoVencimiento: Number(dias) })
      const valor = respuesta.data.data.diasAvisoVencimiento
      setDiasGuardados(valor)
      setDias(String(valor))
      setExito(`Configuración guardada. Los listados usan ahora ${valor} ${valor === 1 ? 'día' : 'días'} de aviso.`)
    } catch (e) {
      if (obtenerCodigoError(e) === 'DATOS_INVALIDOS') {
        // El backend indica el error del campo diasAvisoVencimiento
        setErrorCampo(obtenerDetallesError(e).diasAvisoVencimiento || obtenerMensajeError(e))
      } else {
        setError(obtenerMensajeError(e))
      }
    } finally {
      setGuardando(false)
    }
  }

  // El botón se activa solo si el valor escrito es distinto al guardado
  const sinCambios = diasGuardados !== null && dias.trim() === String(diasGuardados)

  return (
    <section className="configuracion">
      <h1>Configuración</h1>

      {cargando && <p className="configuracion-mensaje">Cargando configuración...</p>}

      {/* No se pudo consultar el valor: se puede reintentar */}
      {!cargando && diasGuardados === null && (
        <div className="configuracion-tarjeta">
          <Aviso tipo="error">{error || 'No se pudo cargar la configuración.'}</Aviso>
          <div className="configuracion-botones">
            <Boton variante="secundario" onClick={reintentar}>
              Reintentar
            </Boton>
          </div>
        </div>
      )}

      {!cargando && diasGuardados !== null && (
        <form className="configuracion-tarjeta" onSubmit={guardar} noValidate>
          <h2>Aviso de vencimiento de membresías</h2>
          <p className="configuracion-ayuda">
            Una membresía activa se considera «próxima a vencer» cuando le faltan estos días o menos para su fecha de
            vencimiento.
          </p>

          {error && <Aviso tipo="error">{error}</Aviso>}

          <div className="configuracion-campo">
            <CampoTexto
              id="diasAviso"
              etiqueta="Días de aviso *"
              type="number"
              inputMode="numeric"
              min={1}
              step={1}
              value={dias}
              onChange={cambiarDias}
              error={errorCampo}
            />
            {!errorCampo && <p className="configuracion-ayuda configuracion-ayuda-campo">Número entero, mínimo 1.</p>}
          </div>

          <div className="configuracion-botones">
            <Boton type="submit" disabled={guardando || sinCambios}>
              {guardando ? 'Guardando...' : 'Guardar'}
            </Boton>
          </div>
        </form>
      )}

      {/* Confirmación flotante, como en Roles y permisos */}
      {exito && (
        <Aviso tipo="exito" alCerrar={() => setExito('')} className="configuracion-aviso-flotante">
          {exito}
        </Aviso>
      )}
    </section>
  )
}

export default Configuracion