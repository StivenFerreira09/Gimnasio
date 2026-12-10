import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, act } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import EntrenadorDetalle from '../paginas/entrenadores/EntrenadorDetalle.jsx'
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

const datosEntrenador = {
  idUsuario: 1,
  nombre: 'Carlos Perez',
  documento: '1000000001',
  correo: 'carlos@example.com',
  telefono: '3001234567',
  estado: 'Activo',
}

const alCerrar = vi.fn()

function respuesta(datos) {
  return {
    data: {
      data: datos,
    },
  }
}

function abrirDetalle() {
  render(
    <EntrenadorDetalle
      idUsuario={datosEntrenador.idUsuario}
      alCerrar={alCerrar}
    />
  )
}

describe('Entrenadores - consulta de detalles', () => {
  beforeEach(() => {
    cliente.get.mockReset()
    cliente.get.mockResolvedValue(respuesta(datosEntrenador))
    alCerrar.mockClear()
  })

  it('TE-22: muestra los datos del entrenador consultado', async () => {
    abrirDetalle()

    expect(await screen.findByText(datosEntrenador.nombre))
      .toBeInTheDocument()

    expect(screen.getByText(datosEntrenador.documento))
      .toBeInTheDocument()

    expect(screen.getByText(datosEntrenador.correo))
      .toBeInTheDocument()

    expect(screen.getByText(datosEntrenador.telefono))
      .toBeInTheDocument()

    expect(screen.getByText('Activo'))
      .toBeInTheDocument()

    expect(cliente.get).toHaveBeenCalledTimes(1)

    expect(cliente.get).toHaveBeenCalledWith('/entrenadores/1')
  })

  it('TE-23: muestra un aviso cuando no tiene telefono', async () => {
    cliente.get.mockResolvedValueOnce(
      respuesta({
        ...datosEntrenador,
        telefono: null,
      })
    )

    abrirDetalle()

    expect(await screen.findByText('Sin teléfono'))
      .toBeInTheDocument()
  })

  it('TE-24: muestra el estado de carga durante la consulta', async () => {
    let resolver

    cliente.get.mockReturnValueOnce(
      new Promise(resolve => {
        resolver = resolve
      })
    )

    abrirDetalle()

    expect(screen.getByText('Cargando información...'))
      .toBeInTheDocument()

    expect(screen.queryByText(datosEntrenador.nombre))
      .not.toBeInTheDocument()

    await act(async () => {
      resolver(respuesta(datosEntrenador))
    })

    expect(await screen.findByText(datosEntrenador.nombre))
      .toBeInTheDocument()

    expect(screen.queryByText('Cargando información...'))
      .not.toBeInTheDocument()
  })

  it('TE-25: muestra el error devuelto por el backend', async () => {
    cliente.get.mockRejectedValueOnce({
      response: {
        data: {
          error: {
            message: 'Entrenador no encontrado.',
          },
        },
      },
    })

    abrirDetalle()

    expect(await screen.findByText('Entrenador no encontrado.'))
      .toBeInTheDocument()

    expect(screen.queryByText(datosEntrenador.nombre))
      .not.toBeInTheDocument()

    expect(screen.queryByText('Cargando información...'))
      .not.toBeInTheDocument()
  })

  it('TE-26: permite cerrar el detalle del entrenador', async () => {
    const user = userEvent.setup()

    abrirDetalle()

    await screen.findByText(datosEntrenador.nombre)

    await user.click(
      screen.getByText('Cerrar', { selector: 'button' })
    )

    expect(alCerrar).toHaveBeenCalledTimes(1)
  })
})
