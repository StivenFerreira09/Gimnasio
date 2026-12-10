import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, act } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import CambiarEstadoEntrenador from '../paginas/entrenadores/CambiarEstadoEntrenador.jsx'
import cliente from '../api/cliente.js'

vi.mock('../api/cliente.js', async (importOriginal) => {
  const original = await importOriginal()

  return {
    ...original,
    default: {
      patch: vi.fn(),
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
const alCambiar = vi.fn()

function abrirConfirmacion(estado = 'Activo') {
  render(
    <CambiarEstadoEntrenador
      datosEntrenador={{ ...datosEntrenador, estado }}
      alCerrar={alCerrar}
      alCambiar={alCambiar}
    />
  )
}

describe('Entrenadores - cambio de estado', () => {
  beforeEach(() => {
    cliente.patch.mockReset()
    cliente.patch.mockResolvedValue({})
    alCerrar.mockClear()
    alCambiar.mockClear()
  })

  it('TE-27: solicita confirmacion antes de desactivar', () => {
    abrirConfirmacion()

    expect(screen.getByText('Desactivar entrenador'))
      .toBeInTheDocument()

    expect(screen.getByText('Carlos Perez'))
      .toBeInTheDocument()

    expect(
      screen.getByText(/deberá reasignarlas antes de desactivarlo/)
    ).toBeInTheDocument()

    expect(cliente.patch).not.toHaveBeenCalled()
    expect(alCambiar).not.toHaveBeenCalled()
  })

  it('TE-28: desactiva correctamente un entrenador activo', async () => {
    const user = userEvent.setup()

    abrirConfirmacion('Activo')

    await user.click(
      screen.getByRole('button', {
        name: 'Desactivar',
        exact: true,
      })
    )

    expect(cliente.patch).toHaveBeenCalledTimes(1)

    expect(cliente.patch).toHaveBeenCalledWith(
      '/entrenadores/1/estado',
      {
        estado: 'Inactivo',
        confirmado: true,
      }
    )

    expect(alCambiar).toHaveBeenCalledTimes(1)
  })

  it('TE-29: reactiva correctamente un entrenador inactivo', async () => {
    const user = userEvent.setup()

    abrirConfirmacion('Inactivo')

    expect(screen.getByText('Reactivar entrenador'))
      .toBeInTheDocument()

    await user.click(
      screen.getByRole('button', {
        name: 'Reactivar',
        exact: true,
      })
    )

    expect(cliente.patch).toHaveBeenCalledTimes(1)

    expect(cliente.patch).toHaveBeenCalledWith(
      '/entrenadores/1/estado',
      {
        estado: 'Activo',
        confirmado: true,
      }
    )

    expect(alCambiar).toHaveBeenCalledTimes(1)
  })

  it('TE-30: cancela la operacion sin cambiar el estado', async () => {
    const user = userEvent.setup()

    abrirConfirmacion()

    await user.click(
      screen.getByRole('button', { name: 'Cancelar' })
    )

    expect(alCerrar).toHaveBeenCalledTimes(1)
    expect(cliente.patch).not.toHaveBeenCalled()
    expect(alCambiar).not.toHaveBeenCalled()
  })

  it('TE-31: muestra el rechazo por actividades programadas', async () => {
    const user = userEvent.setup()

    cliente.patch.mockRejectedValueOnce({
      response: {
        data: {
          error: {
            message: 'El entrenador tiene actividades programadas pendientes de reasignar.',
          },
        },
      },
    })

    abrirConfirmacion()

    await user.click(
      screen.getByRole('button', {
        name: 'Desactivar',
        exact: true,
      })
    )

    expect(
      await screen.findByText(
        'El entrenador tiene actividades programadas pendientes de reasignar.'
      )
    ).toBeInTheDocument()

    expect(alCambiar).not.toHaveBeenCalled()

    expect(
      screen.getByRole('button', {
        name: 'Desactivar',
        exact: true,
      })
    ).toBeEnabled()
  })

  it('TE-32: deshabilita botones mientras cambia el estado', async () => {
    const user = userEvent.setup()

    let resolver

    cliente.patch.mockReturnValueOnce(
      new Promise(resolve => {
        resolver = resolve
      })
    )

    abrirConfirmacion()

    await user.click(
      screen.getByRole('button', {
        name: 'Desactivar',
        exact: true,
      })
    )

    expect(
      screen.getByRole('button', { name: 'Procesando...' })
    ).toBeDisabled()

    expect(
      screen.getByRole('button', { name: 'Cancelar' })
    ).toBeDisabled()

    expect(alCambiar).not.toHaveBeenCalled()

    await act(async () => {
      resolver({})
    })

    expect(alCambiar).toHaveBeenCalledTimes(1)

    expect(
      screen.getByRole('button', {
        name: 'Desactivar',
        exact: true,
      })
    ).toBeEnabled()
  })
})
