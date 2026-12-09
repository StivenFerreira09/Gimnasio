import { useEffect, useState } from 'react'
import cliente, { obtenerMensajeError } from '../../api/cliente.js'
import { useAuth } from '../../contexto/AuthContext.jsx'
import Aviso from '../../componentes/Aviso.jsx'

function EntrenadorAsignado({ idProgramacion }) {
  const { sesion, tienePermiso } = useAuth()
  const [entrenador, setEntrenador] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')

  const autorizado =
    ['Administrador', 'Recepcionista', 'Cliente'].includes(sesion?.rol) &&
    tienePermiso('ENTRENADOR_CONSULTAR_ASIGNADO')

  useEffect(() => {
    if (!autorizado || !idProgramacion) return

    let vigente = true

    async function consultar() {
      setCargando(true)
      setError('')
      setEntrenador(null)

      try {
        const respuesta = await cliente.get(
          `/entrenadores/programaciones/${idProgramacion}/asignado`
        )

        if (vigente) setEntrenador(respuesta.data.data)
      } catch (e) {
        if (vigente) setError(obtenerMensajeError(e))
      } finally {
        if (vigente) setCargando(false)
      }
    }

    consultar()

    return () => {
      vigente = false
    }
  }, [idProgramacion, autorizado])

  if (!autorizado || !idProgramacion) return null

  if (cargando) return <p>Consultando entrenador...</p>

  if (error) return <Aviso tipo="error">{error}</Aviso>

  return (
    <div>
      <span>Entrenador asignado: </span>
      <strong>
        {entrenador?.nombre || 'Sin entrenador asignado'}
      </strong>
    </div>
  )
}

export default EntrenadorAsignado
