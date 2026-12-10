import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import EditarEntrenador from '../paginas/entrenadores/EditarEntrenador.jsx'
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

const datosEntrenador = {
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
    <EditarEntrenador
      datosEntrenador={datosEntrenador}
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

describe('Entrenadores - edicion', () => {
  beforeEach(() => {
    cliente.put.mockReset()
    cliente.put.mockResolvedValue({})
    alCerrar.mockClear()
    alEditar.mockClear()
  })

  it('TE-15: carga los datos actuales del entrenador', () => {
    abrirFormulario()

    expect(screen.getByLabelText('Nombre completo'))
      .toHaveValue(datosEntrenador.nombre)

    expect(screen.getByLabelText('Documento'))
      .toHaveValue(datosEntrenador.documento)

    expect(screen.getByLabelText('Correo electrónico'))
      .toHaveValue(datosEntrenador.correo)

    expect(screen.getByLabelText('Teléfono (opcional)'))
      .toHaveValue(datosEntrenador.telefono)
  })

  it('TE-16: guarda correctamente los cambios', async () => {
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
      '/entrenadores/1',
      {
        nombre: 'Carlos Gomez',
        documento: datosEntrenador.documento,
        correo: datosEntrenador.correo,
        telefono: '3119876543',
      }
    )

    expect(alEditar).toHaveBeenCalledTimes(1)
  })

  it('TE-17: impide guardar campos obligatorios vacios', async () => {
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

  it('TE-18: impide guardar un correo invalido', async () => {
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

  it('TE-19: muestra los errores del backend', async () => {
    const user = userEvent.setup()

    cliente.put.mockRejectedValueOnce({
      response: {
        data: {
          error: {
            message: 'No se pudo actualizar el entrenador.',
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
      await screen.findByText('No se pudo actualizar el entrenador.')
    ).toBeInTheDocument()

    expect(screen.getByText('Correo duplicado.'))
      .toBeInTheDocument()

    expect(alEditar).not.toHaveBeenCalled()
    expect(botonGuardar()).toBeEnabled()
  })

  it('TE-20: cancela la edicion sin guardar', async () => {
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

  it('TE-21: deshabilita botones mientras guarda', async () => {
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
