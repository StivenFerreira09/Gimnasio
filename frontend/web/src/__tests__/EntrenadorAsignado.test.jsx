import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, act } from '@testing-library/react'
import EntrenadorAsignado from '../paginas/entrenadores/EntrenadorAsignado.jsx'
import cliente from '../api/cliente.js'

vi.mock('../api/cliente.js', async (importOriginal) => {
  const original = await importOriginal()

  return {
    ...original,
    default: {
      get: vi.fn(),
    },
  }
})

vi.mock('../contexto/AuthContext.jsx', () => ({
  useAuth: () => ({
    sesion: { rol: 'Cliente' },
    tienePermiso: permiso =>
      permiso === 'ENTRENADOR_CONSULTAR_ASIGNADO',
  }),
}))

const idProgramacion = 10

const ruta = '/entrenadores/programaciones/10/asignado'

function respuesta(datos) {
  return {
    data: {
      data: datos,
    },
  }
}

describe('Entrenadores - entrenador asignado', () => {
  beforeEach(() => {
    cliente.get.mockReset()
  })

  it('TE-40: muestra el entrenador asignado a la programacion', async () => {
    let resolver

    cliente.get.mockReturnValueOnce(
      new Promise(resolve => {
        resolver = resolve
      })
    )

    render(
      <EntrenadorAsignado
        idProgramacion={idProgramacion}
      />
    )

    expect(screen.getByText('Consultando entrenador...'))
      .toBeInTheDocument()

    expect(cliente.get).toHaveBeenCalledTimes(1)
    expect(cliente.get).toHaveBeenCalledWith(ruta)

    await act(async () => {
      resolver(
        respuesta({
          idUsuario: 1,
          nombre: 'Andres Gomez',
        })
      )
    })

    expect(screen.getByText('Entrenador asignado:'))
      .toBeInTheDocument()

    expect(screen.getByText('Andres Gomez'))
      .toBeInTheDocument()

    expect(screen.queryByText('Consultando entrenador...'))
      .not.toBeInTheDocument()
  })

  it('TE-41: muestra un aviso cuando no hay entrenador asignado', async () => {
    cliente.get.mockResolvedValueOnce(
      respuesta(null)
    )

    render(
      <EntrenadorAsignado
        idProgramacion={idProgramacion}
      />
    )

    expect(
      await screen.findByText('Sin entrenador asignado')
    ).toBeInTheDocument()

    expect(cliente.get).toHaveBeenCalledWith(ruta)
  })

  it('TE-42: muestra el error devuelto por el backend', async () => {
    cliente.get.mockRejectedValueOnce({
      response: {
        data: {
          error: {
            message: 'No se pudo consultar el entrenador asignado.',
          },
        },
      },
    })

    render(
      <EntrenadorAsignado
        idProgramacion={idProgramacion}
      />
    )

    expect(
      await screen.findByText(
        'No se pudo consultar el entrenador asignado.'
      )
    ).toBeInTheDocument()

    expect(screen.queryByText('Consultando entrenador...'))
      .not.toBeInTheDocument()

    expect(screen.queryByText('Sin entrenador asignado'))
      .not.toBeInTheDocument()
  })
})
