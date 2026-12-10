import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { render, screen } from '@testing-library/react'
import Clientes from '../paginas/clientes/Clientes.jsx'
import { AuthProvider } from '../contexto/AuthContext.jsx'
import cliente, { CLAVE_SESION } from '../api/cliente.js'

vi.mock('../api/cliente.js', async (importOriginal) => {
  const original = await importOriginal()

  return {
    ...original,
    default: {
      get: vi.fn(),
    },
  }
})

const clientes = [
  {
    idUsuario: 1,
    nombre: 'Carlos Perez',
    documento: '1000000001',
    correo: 'carlos@example.com',
    telefono: '3001234567',
    estado: 'Activo',
  },
  {
    idUsuario: 2,
    nombre: 'Maria Gomez',
    documento: '1000000002',
    correo: 'maria@example.com',
    telefono: '3009876543',
    estado: 'Inactivo',
  },
]

const todosLosPermisos = [
  'CLIENTE_REGISTRAR',
  'CLIENTE_BUSCAR',
  'CLIENTE_EDITAR',
  'CLIENTE_CAMBIAR_ESTADO',
]

function abrirClientes(rol, permisos) {
  localStorage.setItem(
    CLAVE_SESION,
    JSON.stringify({
      token: 'token-simulado',
      expiraEn: Date.now() + 3600000,
      idUsuario: 99,
      nombre: 'Usuario de prueba',
      rol,
      permisos,
    })
  )

  render(
    <AuthProvider>
      <Clientes />
    </AuthProvider>
  )
}

function boton(nombre) {
  return screen.queryByRole('button', {
    name: nombre,
    exact: true,
  })
}

function verificarCambioEstadoOculto() {
  expect(boton('Desactivar')).not.toBeInTheDocument()
  expect(boton('Reactivar')).not.toBeInTheDocument()
}

describe('Clientes - permisos por rol', () => {
  beforeEach(() => {
    localStorage.removeItem(CLAVE_SESION)

    cliente.get.mockReset()
    cliente.get.mockResolvedValue({
      data: {
        data: {
          resultados: clientes,
        },
      },
    })
  })

  afterEach(() => {
    localStorage.removeItem(CLAVE_SESION)
  })

  it('TC-35: muestra todas las acciones al administrador autorizado', async () => {
    abrirClientes('Administrador', todosLosPermisos)

    await screen.findByText('Carlos Perez')

    expect(boton('+ Registrar cliente'))
      .toBeInTheDocument()

    expect(boton('Buscar'))
      .toBeInTheDocument()

    expect(boton('Limpiar'))
      .toBeInTheDocument()

    expect(screen.getAllByRole('button', { name: 'Ver' }))
      .toHaveLength(2)

    expect(screen.getAllByRole('button', { name: 'Editar' }))
      .toHaveLength(2)

    expect(boton('Desactivar'))
      .toBeInTheDocument()

    expect(boton('Reactivar'))
      .toBeInTheDocument()
  })

  it('TC-36: oculta las acciones restringidas al usuario sin permisos', async () => {
    abrirClientes('Recepcionista', [])

    await screen.findByText('Carlos Perez')

    expect(boton('+ Registrar cliente'))
      .not.toBeInTheDocument()

    expect(boton('Buscar'))
      .not.toBeInTheDocument()

    expect(boton('Limpiar'))
      .not.toBeInTheDocument()

    expect(screen.queryAllByRole('button', { name: 'Editar' }))
      .toHaveLength(0)

    verificarCambioEstadoOculto()

    expect(screen.getAllByRole('button', { name: 'Ver' }))
      .toHaveLength(2)
  })

  it('TC-37: impide mostrar cambio de estado a un usuario no administrador', async () => {
    abrirClientes('Recepcionista', todosLosPermisos)

    await screen.findByText('Carlos Perez')

    expect(boton('+ Registrar cliente'))
      .toBeInTheDocument()

    expect(boton('Buscar'))
      .toBeInTheDocument()

    expect(screen.getAllByRole('button', { name: 'Editar' }))
      .toHaveLength(2)

    verificarCambioEstadoOculto()
  })

  it('TC-38: oculta cambio de estado al administrador sin el permiso', async () => {
    abrirClientes('Administrador', [
      'CLIENTE_REGISTRAR',
      'CLIENTE_BUSCAR',
      'CLIENTE_EDITAR',
    ])

    await screen.findByText('Carlos Perez')

    expect(boton('+ Registrar cliente'))
      .toBeInTheDocument()

    expect(screen.getAllByRole('button', { name: 'Editar' }))
      .toHaveLength(2)

    verificarCambioEstadoOculto()
  })

  it('TC-39: permite buscar cuando tiene el permiso correspondiente', async () => {
    abrirClientes('Recepcionista', [
      'CLIENTE_BUSCAR',
    ])

    await screen.findByText('Carlos Perez')

    expect(screen.getByPlaceholderText('Nombre o documento'))
      .toBeInTheDocument()

    expect(boton('Buscar'))
      .toBeInTheDocument()

    expect(boton('Limpiar'))
      .toBeInTheDocument()

    expect(boton('+ Registrar cliente'))
      .not.toBeInTheDocument()

    expect(screen.queryAllByRole('button', { name: 'Editar' }))
      .toHaveLength(0)

    verificarCambioEstadoOculto()
  })

  it('TC-40: permite editar cuando tiene el permiso correspondiente', async () => {
    abrirClientes('Recepcionista', [
      'CLIENTE_EDITAR',
    ])

    await screen.findByText('Carlos Perez')

    expect(screen.getAllByRole('button', { name: 'Editar' }))
      .toHaveLength(2)

    expect(boton('+ Registrar cliente'))
      .not.toBeInTheDocument()

    expect(boton('Buscar'))
      .not.toBeInTheDocument()

    verificarCambioEstadoOculto()
  })
})
