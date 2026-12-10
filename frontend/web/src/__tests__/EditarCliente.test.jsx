import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import EditarCliente from '../paginas/clientes/EditarCliente.jsx'
import cliente from '../api/cliente.js'

vi.mock('../api/cliente.js', async (importOriginal) => {
  const original = await importOriginal()

  return {
    ...original,
    default: {
      put: vi.fn(),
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
const alEditar = vi.fn()

function abrirFormulario() {
  render(
    <EditarCliente
      datosCliente={datosCliente}
      alCerrar={alCerrar}
      alEditar={alEditar}
    />
  )
}

function botonGuardar() {
  return screen.getByRole('button', {
    name: 'Guardar cambios',
  })
}

describe('Clientes - edicion', () => {
  beforeEach(() => {
    cliente.put.mockReset()
    cliente.put.mockResolvedValue({})
    alCerrar.mockClear()
    alEditar.mockClear()
  })

  it('TC-17: carga los datos actuales del cliente', () => {
    abrirFormulario()

    expect(screen.getByLabelText('Nombre completo'))
      .toHaveValue(datosCliente.nombre)

    expect(screen.getByLabelText('Documento'))
      .toHaveValue(datosCliente.documento)

    expect(screen.getByLabelText('Correo electrónico'))
      .toHaveValue(datosCliente.correo)

    expect(screen.getByLabelText('Teléfono (opcional)'))
      .toHaveValue(datosCliente.telefono)
  })

  it('TC-18: guarda correctamente los cambios', async () => {
    const user = userEvent.setup()

    abrirFormulario()

    const nombre = screen.getByLabelText('Nombre completo')
    const telefono = screen.getByLabelText('Teléfono (opcional)')

    await user.clear(nombre)
    await user.type(nombre, 'Carlos Gomez')

    await user.clear(telefono)
    await user.type(telefono, '3119876543')

    await user.click(botonGuardar())

    expect(cliente.put).toHaveBeenCalledTimes(1)

    expect(cliente.put).toHaveBeenCalledWith(
      '/clientes/1',
      {
        nombre: 'Carlos Gomez',
        documento: datosCliente.documento,
        correo: datosCliente.correo,
        telefono: '3119876543',
      }
    )

    expect(alEditar).toHaveBeenCalledTimes(1)
  })

  it('TC-19: impide guardar campos obligatorios vacios', async () => {
    const user = userEvent.setup()

    abrirFormulario()

    const nombre = screen.getByLabelText('Nombre completo')
    const documento = screen.getByLabelText('Documento')
    const correo = screen.getByLabelText('Correo electrónico')

    await user.clear(nombre)
    await user.clear(documento)
    await user.clear(correo)
    await user.click(botonGuardar())

    expect(nombre).toBeInvalid()
    expect(documento).toBeInvalid()
    expect(correo).toBeInvalid()
    expect(cliente.put).not.toHaveBeenCalled()
    expect(alEditar).not.toHaveBeenCalled()
  })

  it('TC-20: impide guardar un correo invalido', async () => {
    const user = userEvent.setup()

    abrirFormulario()

    const correo = screen.getByLabelText('Correo electrónico')

    await user.clear(correo)
    await user.type(correo, 'correo-invalido')
    await user.click(botonGuardar())

    expect(correo).toBeInvalid()
    expect(cliente.put).not.toHaveBeenCalled()
    expect(alEditar).not.toHaveBeenCalled()
  })

  it('TC-21: muestra los errores del backend', async () => {
    const user = userEvent.setup()

    cliente.put.mockRejectedValueOnce({
      response: {
        data: {
          error: {
            message: 'No se pudo actualizar el cliente.',
            details: {
              correo: 'Correo duplicado.',
            },
          },
        },
      },
    })

    abrirFormulario()

    const correo = screen.getByLabelText('Correo electrónico')

    await user.clear(correo)
    await user.type(correo, 'duplicado@example.com')
    await user.click(botonGuardar())

    expect(
      await screen.findByText('No se pudo actualizar el cliente.')
    ).toBeInTheDocument()

    expect(screen.getByText('Correo duplicado.'))
      .toBeInTheDocument()

    expect(alEditar).not.toHaveBeenCalled()
    expect(botonGuardar()).toBeEnabled()
  })

  it('TC-22: cancela la edicion sin guardar', async () => {
    const user = userEvent.setup()

    abrirFormulario()

    const nombre = screen.getByLabelText('Nombre completo')

    await user.clear(nombre)
    await user.type(nombre, 'Nombre modificado')

    await user.click(
      screen.getByRole('button', { name: 'Cancelar' })
    )

    expect(alCerrar).toHaveBeenCalledTimes(1)
    expect(cliente.put).not.toHaveBeenCalled()
    expect(alEditar).not.toHaveBeenCalled()
  })

  it('TC-23: deshabilita botones mientras guarda', async () => {
    const user = userEvent.setup()

    let resolver

    cliente.put.mockReturnValueOnce(
      new Promise(resolve => {
        resolver = resolve
      })
    )

    abrirFormulario()

    await user.click(botonGuardar())

    expect(
      screen.getByRole('button', { name: 'Guardando...' })
    ).toBeDisabled()

    expect(
      screen.getByRole('button', { name: 'Cancelar' })
    ).toBeDisabled()

    expect(alEditar).not.toHaveBeenCalled()

    resolver({})

    await waitFor(() => {
      expect(alEditar).toHaveBeenCalledTimes(1)
      expect(botonGuardar()).toBeEnabled()
    })
  })
})
