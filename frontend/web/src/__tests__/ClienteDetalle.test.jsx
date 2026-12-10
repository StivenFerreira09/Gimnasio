import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, act } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import ClienteDetalle from '../paginas/clientes/ClienteDetalle.jsx'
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

const datosCliente = {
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
    <ClienteDetalle
      idUsuario={datosCliente.idUsuario}
      alCerrar={alCerrar}
    />
  )
}

describe('Clientes - consulta de detalles', () => {
  beforeEach(() => {
    cliente.get.mockReset()
    cliente.get.mockResolvedValue(respuesta(datosCliente))
    alCerrar.mockClear()
  })

  it('TC-24: muestra los datos del cliente consultado', async () => {
    abrirDetalle()

    expect(await screen.findByText(datosCliente.nombre))
      .toBeInTheDocument()

    expect(screen.getByText(datosCliente.documento))
      .toBeInTheDocument()

    expect(screen.getByText(datosCliente.correo))
      .toBeInTheDocument()

    expect(screen.getByText(datosCliente.telefono))
      .toBeInTheDocument()

    expect(screen.getByText('Activo'))
      .toBeInTheDocument()

    expect(cliente.get).toHaveBeenCalledTimes(1)

    expect(cliente.get).toHaveBeenCalledWith('/clientes/1')
  })

  it('TC-25: muestra un aviso cuando no tiene telefono', async () => {
    cliente.get.mockResolvedValueOnce(
      respuesta({
        ...datosCliente,
        telefono: null,
      })
    )

    abrirDetalle()

    expect(await screen.findByText('Sin teléfono'))
      .toBeInTheDocument()
  })

  it('TC-26: muestra el estado de carga durante la consulta', async () => {
    let resolver

    cliente.get.mockReturnValueOnce(
      new Promise(resolve => {
        resolver = resolve
      })
    )

    abrirDetalle()

    expect(screen.getByText('Cargando información...'))
      .toBeInTheDocument()

    expect(screen.queryByText(datosCliente.nombre))
      .not.toBeInTheDocument()

    await act(async () => {
      resolver(respuesta(datosCliente))
    })

    expect(await screen.findByText(datosCliente.nombre))
      .toBeInTheDocument()

    expect(screen.queryByText('Cargando información...'))
      .not.toBeInTheDocument()
  })

  it('TC-27: muestra el error devuelto por el backend', async () => {
    cliente.get.mockRejectedValueOnce({
      response: {
        data: {
          error: {
            message: 'Cliente no encontrado.',
          },
        },
      },
    })

    abrirDetalle()

    expect(await screen.findByText('Cliente no encontrado.'))
      .toBeInTheDocument()

    expect(screen.queryByText(datosCliente.nombre))
      .not.toBeInTheDocument()

    expect(screen.queryByText('Cargando información...'))
      .not.toBeInTheDocument()
  })

  it('TC-28: permite cerrar el detalle del cliente', async () => {
    const user = userEvent.setup()

    abrirDetalle()

    await screen.findByText(datosCliente.nombre)

    await user.click(
      screen.getByText('Cerrar', { selector: 'button' })
    )

    expect(alCerrar).toHaveBeenCalledTimes(1)
  })
})
