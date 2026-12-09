import { useEffect, useState } from 'react'
import cliente, { obtenerMensajeError } from '../../api/cliente.js'
import Modal from '../../componentes/Modal.jsx'
import Boton from '../../componentes/Boton.jsx'
import Aviso from '../../componentes/Aviso.jsx'
import './Entrenadores.css'

const DIAS = [
  ['Lunes', 'Lunes'],
  ['Martes', 'Martes'],
  ['Miercoles', 'Miércoles'],
  ['Jueves', 'Jueves'],
  ['Viernes', 'Viernes'],
  ['Sabado', 'Sábado'],
  ['Domingo', 'Domingo'],
]

function HorarioEntrenador({ datosEntrenador, alCerrar }) {
  const [bloques, setBloques] = useState([])
  const [cargando, setCargando] = useState(true)
  const [guardando, setGuardando] = useState(false)
  const [error, setError] = useState('')
  const [errorCarga, setErrorCarga] = useState(false)

  const ruta = `/entrenadores/${datosEntrenador.idUsuario}/horario`

  useEffect(() => {
    async function consultar() {
      try {
        const respuesta = await cliente.get(ruta)
        setBloques(respuesta.data.data)
      } catch (e) {
        setError(obtenerMensajeError(e))
        setErrorCarga(true)
      } finally {
        setCargando(false)
      }
    }

    consultar()
  }, [ruta])

  function agregar() {
    setBloques(anterior => [
      ...anterior,
      {
        diaSemana: 'Lunes',
        horaInicio: '08:00',
        horaFin: '12:00',
      },
    ])
  }

  function actualizar(indice, campo, valor) {
    setBloques(anterior =>
      anterior.map((bloque, i) =>
        i === indice ? { ...bloque, [campo]: valor } : bloque
      )
    )
  }

  function quitar(indice) {
    setBloques(anterior =>
      anterior.filter((_, i) => i !== indice)
    )
  }

  function segundos(hora) {
    const [h, m, s = 0] = hora.split(':').map(Number)
    return h * 3600 + m * 60 + s
  }

  async function guardar(evento) {
    evento.preventDefault()
    if (guardando || errorCarga) return
    setError('')

    if (bloques.length === 0) {
      setError('Debes agregar al menos un bloque de horario.')
      return
    }

    for (const bloque of bloques) {
      if (!bloque.horaInicio || !bloque.horaFin ||
          segundos(bloque.horaFin) <= segundos(bloque.horaInicio)) {
        setError('La hora de fin debe ser posterior a la de inicio.')
        return
      }
    }

    for (let i = 0; i < bloques.length; i++) {
      for (let j = i + 1; j < bloques.length; j++) {
        const a = bloques[i]
        const b = bloques[j]

        if (
          a.diaSemana === b.diaSemana &&
          segundos(a.horaInicio) < segundos(b.horaFin) &&
          segundos(b.horaInicio) < segundos(a.horaFin)
        ) {
          setError(`Existen horarios superpuestos el día ${a.diaSemana}.`)
          return
        }
      }
    }

    setGuardando(true)

    try {
      await cliente.put(ruta, { bloques })
      alCerrar()
    } catch (e) {
      setError(obtenerMensajeError(e))
    } finally {
      setGuardando(false)
    }
  }

  return (
    <Modal
      titulo="Horario fijo del entrenador"
      alCerrar={() => !guardando && alCerrar()}
    >
      <p className="horario-nombre">
        {datosEntrenador.nombre}
      </p>

      {cargando && <p>Cargando horario...</p>}
      {error && <Aviso tipo="error">{error}</Aviso>}

      {!cargando && !errorCarga && (
        <form onSubmit={guardar}>
          {bloques.length === 0 && (
            <p className="usuarios-vacio">
              No hay horarios definidos.
            </p>
          )}

          {bloques.map((bloque, i) => (
            <fieldset
              className="horario-bloque"
              key={i}
              disabled={guardando}
            >
              <legend>Bloque {i + 1}</legend>

              <label>
                Día de la semana
                <select
                  value={bloque.diaSemana}
                  onChange={e =>
                    actualizar(i, 'diaSemana', e.target.value)
                  }
                  required
                >
                  {DIAS.map(([valor, texto]) => (
                    <option key={valor} value={valor}>
                      {texto}
                    </option>
                  ))}
                </select>
              </label>

              <div className="horario-horas">
                <label>
                  Hora de inicio
                  <input
                    type="time"
                    value={bloque.horaInicio}
                    onChange={e =>
                      actualizar(i, 'horaInicio', e.target.value)
                    }
                    required
                  />
                </label>

                <label>
                  Hora de fin
                  <input
                    type="time"
                    value={bloque.horaFin}
                    onChange={e =>
                      actualizar(i, 'horaFin', e.target.value)
                    }
                    required
                  />
                </label>
              </div>

              <Boton
                type="button"
                variante="secundario"
                onClick={() => quitar(i)}
              >
                Quitar bloque
              </Boton>
            </fieldset>
          ))}

          <Boton
            type="button"
            variante="secundario"
            onClick={agregar}
            disabled={guardando}
          >
            + Agregar bloque
          </Boton>

          <div className="modal-acciones">
            <Boton
              type="button"
              variante="secundario"
              onClick={alCerrar}
              disabled={guardando}
            >
              Cancelar
            </Boton>

            <Boton type="submit" disabled={guardando}>
              {guardando ? 'Guardando...' : 'Guardar horario'}
            </Boton>
          </div>
        </form>
      )}
    </Modal>
  )
}

export default HorarioEntrenador
