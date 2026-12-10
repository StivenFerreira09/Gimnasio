import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, act } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import RegistrarEntrenador from '../paginas/entrenadores/RegistrarEntrenador.jsx'
import cliente from '../api/cliente.js'

vi.mock('../api/cliente.js', async (importOriginal) => {
  const original = await importOriginal()

  return {
    ...original,
    default: {
      post: vi.fn(),
    },
  }
})

const datosValidos = {
  nombre: 'Andres Gomez',
  documento: '1000000001',
  correo: 'andres@example.com',
  telefono: '3001234567',
}

const alCerrar = vi.fn()
const alRegistrar = vi.fn()

function abrirFormulario() {
  render(
    <RegistrarEntrenador
      alCerrar={alCerrar}
      alRegistrar={alRegistrar}
    />
  )
}

async function llenarFormulario(user, datos = datosValidos) {
  await user.type(
    screen.getByLabelText('Nombre completo'),
    datos.nombre
  )

  await user.type(
    screen.getByLabelText('Documento'),
    datos.documento
  )

  await user.type(
    screen.getByLabelText('Correo electrónico'),
    datos.correo
  )

  if (datos.telefono) {
    await user.type(
      screen.getByLabelText('Teléfono (opcional)'),
      datos.telefono
    )
  }
}

function botonRegistrar() {
  return screen.getByRole('button', {
    name: 'Registrar',
    exact: true,
  })
}

describe('Entrenadores - registro y validaciones', () => {
  beforeEach(() => {
    cliente.post.mockReset()
    cliente.post.mockResolvedValue({})
    alCerrar.mockClear()
    alRegistrar.mockClear()
  })

  it('TE-06: registra un entrenador con datos validos', async () => {
    const user = userEvent.setup()

    abrirFormulario()

    await llenarFormulario(user)
    await user.click(botonRegistrar())

    expect(cliente.post).toHaveBeenCalledTimes(1)

    expect(cliente.post).toHaveBeenCalledWith(
      '/entrenadores/',
      datosValidos
    )

    expect(alRegistrar).toHaveBeenCalledTimes(1)
  })

  it('TE-07: impide registrar campos obligatorios vacios', async () => {
    const user = userEvent.setup()

    abrirFormulario()

    await user.click(botonRegistrar())

    expect(screen.getByLabelText('Nombre completo'))
      .toBeInvalid()

    expect(screen.getByLabelText('Documento'))
      .toBeInvalid()

    expect(screen.getByLabelText('Correo electrónico'))
      .toBeInvalid()

    expect(cliente.post).not.toHaveBeenCalled()
    expect(alRegistrar).not.toHaveBeenCalled()
  })

  it('TE-08: impide registrar un correo invalido', async () => {
    const user = userEvent.setup()

    abrirFormulario()

    await llenarFormulario(user, {
      ...datosValidos,
      correo: 'correo-invalido',
    })

    await user.click(botonRegistrar())

    expect(screen.getByLabelText('Correo electrónico'))
      .toBeInvalid()

    expect(cliente.post).not.toHaveBeenCalled()
    expect(alRegistrar).not.toHaveBeenCalled()
  })

  it('TE-09: permite registrar sin telefono', async () => {
    const user = userEvent.setup()

    abrirFormulario()

    const datos = {
      ...datosValidos,
      telefono: '',
    }

    await llenarFormulario(user, datos)
    await user.click(botonRegistrar())

    expect(cliente.post).toHaveBeenCalledWith(
      '/entrenadores/',
      datos
    )

    expect(alRegistrar).toHaveBeenCalledTimes(1)
  })

  it('TE-10: valida que el telefono tenga diez digitos numericos', async () => {
    const user = userEvent.setup()

    abrirFormulario()

    await llenarFormulario(user, {
      ...datosValidos,
      telefono: '',
    })

    const telefono = screen.getByLabelText(
      'Teléfono (opcional)'
    )

    await user.type(telefono, 'abc300')

    expect(telefono).toHaveValue('300')
    expect(telefono).toBeInvalid()

    await user.click(botonRegistrar())

    expect(cliente.post).not.toHaveBeenCalled()

    await user.type(telefono, '123456789')

    expect(telefono).toHaveValue('3001234567')
    expect(telefono).toBeValid()
  })

  it('TE-11: muestra error de documento duplicado', async () => {
    const user = userEvent.setup()

    cliente.post.mockRejectedValueOnce({
      response: {
        data: {
          error: {
            message: 'El documento ya está registrado.',
            details: {
              documento: 'Documento duplicado.',
            },
          },
        },
      },
    })

    abrirFormulario()

    await llenarFormulario(user)
    await user.click(botonRegistrar())

    expect(
      await screen.findByText(
        'El documento ya está registrado.'
      )
    ).toBeInTheDocument()

    expect(screen.getByText('Documento duplicado.'))
      .toBeInTheDocument()

    expect(alRegistrar).not.toHaveBeenCalled()
    expect(botonRegistrar()).toBeEnabled()
  })

  it('TE-12: muestra error de correo duplicado', async () => {
    const user = userEvent.setup()

    cliente.post.mockRejectedValueOnce({
      response: {
        data: {
          error: {
            message: 'El correo ya está registrado.',
            details: {
              correo: 'Correo duplicado.',
            },
          },
        },
      },
    })

    abrirFormulario()

    await llenarFormulario(user)
    await user.click(botonRegistrar())

    expect(
      await screen.findByText(
        'El correo ya está registrado.'
      )
    ).toBeInTheDocument()

    expect(screen.getByText('Correo duplicado.'))
      .toBeInTheDocument()

    expect(alRegistrar).not.toHaveBeenCalled()
    expect(botonRegistrar()).toBeEnabled()
  })

  it('TE-13: cancela el registro sin guardar datos', async () => {
    const user = userEvent.setup()

    abrirFormulario()

    await llenarFormulario(user)

    await user.click(
      screen.getByRole('button', { name: 'Cancelar' })
    )

    expect(alCerrar).toHaveBeenCalledTimes(1)
    expect(cliente.post).not.toHaveBeenCalled()
    expect(alRegistrar).not.toHaveBeenCalled()
  })

  it('TE-14: deshabilita botones durante el registro', async () => {
    const user = userEvent.setup()

    let resolver

    cliente.post.mockReturnValueOnce(
      new Promise(resolve => {
        resolver = resolve
      })
    )

    abrirFormulario()

    await llenarFormulario(user)
    await user.click(botonRegistrar())

    const botonProcesando = screen.getByRole('button', {
      name: 'Registrando...',
    })

    expect(botonProcesando).toBeDisabled()

    expect(
      screen.getByRole('button', { name: 'Cancelar' })
    ).toBeDisabled()

    await user.click(botonProcesando)

    expect(cliente.post).toHaveBeenCalledTimes(1)
    expect(alRegistrar).not.toHaveBeenCalled()

    await act(async () => {
      resolver({})
    })

    expect(alRegistrar).toHaveBeenCalledTimes(1)
    expect(botonRegistrar()).toBeEnabled()
  })
})
