import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { render, screen } from '@testing-library/react'
import Entrenadores from '../paginas/entrenadores/Entrenadores.jsx'
import EntrenadorAsignado from '../paginas/entrenadores/EntrenadorAsignado.jsx'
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

const entrenadores = [
  {
    idUsuario: 1,
    nombre: 'Andres Gomez',
    documento: '1000000001',
    correo: 'andres@example.com',
    telefono: '3001234567',
    estado: 'Activo',
  },
  {
    idUsuario: 2,
    nombre: 'Laura Perez',
    documento: '1000000002',
    correo: 'laura@example.com',
    telefono: '3009876543',
    estado: 'Inactivo',
  },
]

const todosLosPermisos = [
  'ENTRENADOR_REGISTRAR',
  'ENTRENADOR_EDITAR',
  'HORARIO_ENTRENADOR_DEFINIR',
  'ENTRENADOR_CAMBIAR_ESTADO',
  'ENTRENADOR_CONSULTAR_ASIGNADO',
]

function abrirConSesion(rol, permisos, componente) {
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

  return render(
    <AuthProvider>
      {componente}
    </AuthProvider>
  )
}

function verificarBotonOculto(nombre) {
  expect(
    screen.queryAllByRole('button', {
      name: nombre,
      exact: true,
    })
  ).toHaveLength(0)
}

describe('Entrenadores - permisos por rol', () => {
  beforeEach(() => {
    localStorage.removeItem(CLAVE_SESION)

    cliente.get.mockReset()
    cliente.get.mockResolvedValue({
      data: {
        data: {
          resultados: entrenadores,
        },
      },
    })
  })

  afterEach(() => {
    localStorage.removeItem(CLAVE_SESION)
  })

  it('TE-43: muestra todas las acciones al administrador autorizado', async () => {
    abrirConSesion(
      'Administrador',
      todosLosPermisos,
      <Entrenadores />
    )

    await screen.findByText('Andres Gomez')

    expect(
      screen.getByRole('button', {
        name: '+ Registrar entrenador',
      })
    ).toBeInTheDocument()

    expect(screen.getAllByRole('button', { name: 'Ver' }))
      .toHaveLength(2)

    expect(screen.getAllByRole('button', { name: 'Editar' }))
      .toHaveLength(2)

    expect(screen.getAllByRole('button', { name: 'Horario' }))
      .toHaveLength(2)

    expect(screen.getByRole('button', { name: 'Desactivar' }))
      .toBeInTheDocument()

    expect(screen.getByRole('button', { name: 'Reactivar' }))
      .toBeInTheDocument()
  })

  it('TE-44: permite gestionar horarios al recepcionista autorizado', async () => {
    abrirConSesion(
      'Recepcionista',
      todosLosPermisos,
      <Entrenadores />
    )

    await screen.findByText('Andres Gomez')

    expect(screen.getAllByRole('button', { name: 'Horario' }))
      .toHaveLength(2)

    verificarBotonOculto('Editar')
    verificarBotonOculto('Desactivar')
    verificarBotonOculto('Reactivar')
  })

  it('TE-45: restringe la edicion, horarios y cambio de estado al rol entrenador', async () => {
    abrirConSesion(
      'Entrenador',
      todosLosPermisos,
      <Entrenadores />
    )

    await screen.findByText('Andres Gomez')

    verificarBotonOculto('Editar')
    verificarBotonOculto('Horario')
    verificarBotonOculto('Desactivar')
    verificarBotonOculto('Reactivar')
  })

  it('TE-46: oculta las acciones restringidas al administrador sin permisos', async () => {
    abrirConSesion(
      'Administrador',
      [],
      <Entrenadores />
    )

    await screen.findByText('Andres Gomez')

    verificarBotonOculto('+ Registrar entrenador')
    verificarBotonOculto('Editar')
    verificarBotonOculto('Horario')
    verificarBotonOculto('Desactivar')
    verificarBotonOculto('Reactivar')

    expect(screen.getAllByRole('button', { name: 'Ver' }))
      .toHaveLength(2)
  })

  it.each([
    ['TE-47', 'Administrador'],
    ['TE-48', 'Recepcionista'],
    ['TE-49', 'Cliente'],
  ])('%s: permite consultar entrenador asignado al rol %s', async (_, rol) => {
    cliente.get.mockResolvedValueOnce({
      data: {
        data: {
          idUsuario: 1,
          nombre: 'Andres Gomez',
        },
      },
    })

    abrirConSesion(
      rol,
      ['ENTRENADOR_CONSULTAR_ASIGNADO'],
      <EntrenadorAsignado idProgramacion={10} />
    )

    expect(await screen.findByText('Andres Gomez'))
      .toBeInTheDocument()

    expect(cliente.get).toHaveBeenCalledTimes(1)

    expect(cliente.get).toHaveBeenCalledWith(
      '/entrenadores/programaciones/10/asignado'
    )
  })

  it('TE-50: impide consultar entrenador asignado a un rol no autorizado', () => {
    const { container } = abrirConSesion(
      'Entrenador',
      ['ENTRENADOR_CONSULTAR_ASIGNADO'],
      <EntrenadorAsignado idProgramacion={10} />
    )

    expect(container).toBeEmptyDOMElement()
    expect(cliente.get).not.toHaveBeenCalled()
  })

  it('TE-51: impide consultar entrenador asignado sin permiso', () => {
    const { container } = abrirConSesion(
      'Cliente',
      [],
      <EntrenadorAsignado idProgramacion={10} />
    )

    expect(container).toBeEmptyDOMElement()
    expect(cliente.get).not.toHaveBeenCalled()
  })

  it('TE-52: no consulta cuando falta el identificador de programacion', () => {
    const { container } = abrirConSesion(
      'Administrador',
      ['ENTRENADOR_CONSULTAR_ASIGNADO'],
      <EntrenadorAsignado />
    )

    expect(container).toBeEmptyDOMElement()
    expect(cliente.get).not.toHaveBeenCalled()
  })
})
