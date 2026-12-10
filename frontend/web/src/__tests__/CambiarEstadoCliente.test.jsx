import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, act } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import CambiarEstadoCliente from '../paginas/clientes/CambiarEstadoCliente.jsx'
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

const datosCliente = {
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
    <CambiarEstadoCliente
      datosCliente={{ ...datosCliente, estado }}
      alCerrar={alCerrar}
      alCambiar={alCambiar}
    />
  )
}

describe('Clientes - cambio de estado', () => {
  beforeEach(() => {
    cliente.patch.mockReset()
    cliente.patch.mockResolvedValue({})
    alCerrar.mockClear()
    alCambiar.mockClear()
  })

  it('TC-29: solicita confirmacion antes de desactivar', () => {
    abrirConfirmacion()

    expect(screen.getByText('Desactivar cliente'))
      .toBeInTheDocument()

    expect(screen.getByText('Carlos Perez'))
      .toBeInTheDocument()

    expect(
      screen.getByText(/El cliente quedará inactivo/)
    ).toBeInTheDocument()

    expect(cliente.patch).not.toHaveBeenCalled()
    expect(alCambiar).not.toHaveBeenCalled()
  })

  it('TC-30: desactiva correctamente un cliente activo', async () => {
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
      '/clientes/1/estado',
      {
        estado: 'Inactivo',
        confirmado: true,
      }
    )

    expect(alCambiar).toHaveBeenCalledTimes(1)
  })

  it('TC-31: reactiva correctamente un cliente inactivo', async () => {
    const user = userEvent.setup()

    abrirConfirmacion('Inactivo')

    expect(screen.getByText('Reactivar cliente'))
      .toBeInTheDocument()

    await user.click(
      screen.getByRole('button', {
        name: 'Reactivar',
        exact: true,
      })
    )

    expect(cliente.patch).toHaveBeenCalledTimes(1)

    expect(cliente.patch).toHaveBeenCalledWith(
      '/clientes/1/estado',
      {
        estado: 'Activo',
        confirmado: true,
      }
    )

    expect(alCambiar).toHaveBeenCalledTimes(1)
  })

  it('TC-32: cancela la operacion sin cambiar el estado', async () => {
    const user = userEvent.setup()

    abrirConfirmacion()

    await user.click(
      screen.getByRole('button', { name: 'Cancelar' })
    )

    expect(alCerrar).toHaveBeenCalledTimes(1)
    expect(cliente.patch).not.toHaveBeenCalled()
    expect(alCambiar).not.toHaveBeenCalled()
  })

  it('TC-33: muestra el error devuelto por el backend', async () => {
    const user = userEvent.setup()

    cliente.patch.mockRejectedValueOnce({
      response: {
        data: {
          error: {
            message: 'No se pudo cambiar el estado del cliente.',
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
        'No se pudo cambiar el estado del cliente.'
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

  it('TC-34: deshabilita botones mientras cambia el estado', async () => {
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
