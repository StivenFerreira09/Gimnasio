import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, within, act } from '@testing-library/react'
import Entrenadores from '../paginas/entrenadores/Entrenadores.jsx'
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
    sesion: { rol: 'Administrador' },
    tienePermiso: () => true,
  }),
}))

const andres = {
  idUsuario: 1,
  nombre: 'Andres Gomez',
  documento: '1000000001',
  correo: 'andres@example.com',
  telefono: '3001234567',
  estado: 'Activo',
}

const laura = {
  idUsuario: 2,
  nombre: 'Laura Perez',
  documento: '1000000002',
  correo: 'laura@example.com',
  telefono: null,
  estado: 'Inactivo',
}

function respuesta(resultados) {
  return {
    data: {
      data: { resultados },
    },
  }
}

describe('Entrenadores - listado', () => {
  beforeEach(() => {
    cliente.get.mockReset()
    cliente.get.mockResolvedValue(
      respuesta([andres, laura])
    )
  })

  it('TE-01: muestra los entrenadores registrados', async () => {
    render(<Entrenadores />)

    const filaAndres = await screen.findByRole('row', {
      name: /Andres Gomez/,
    })

    expect(within(filaAndres).getByText(andres.documento))
      .toBeInTheDocument()

    expect(within(filaAndres).getByText(andres.correo))
      .toBeInTheDocument()

    expect(within(filaAndres).getByText(andres.telefono))
      .toBeInTheDocument()

    expect(within(filaAndres).getByText('Activo'))
      .toBeInTheDocument()

    const filaLaura = screen.getByRole('row', {
      name: /Laura Perez/,
    })

    expect(within(filaLaura).getByText(laura.documento))
      .toBeInTheDocument()

    expect(within(filaLaura).getByText(laura.correo))
      .toBeInTheDocument()

    expect(within(filaLaura).getByText('Inactivo'))
      .toBeInTheDocument()

    expect(cliente.get).toHaveBeenCalledTimes(1)

    expect(cliente.get).toHaveBeenCalledWith(
      '/entrenadores/'
    )
  })

  it('TE-02: muestra un aviso cuando no hay entrenadores', async () => {
    cliente.get.mockResolvedValueOnce(respuesta([]))

    render(<Entrenadores />)

    expect(
      await screen.findByText(
        'Todavía no hay entrenadores registrados.'
      )
    ).toBeInTheDocument()

    expect(screen.queryByRole('table'))
      .not.toBeInTheDocument()
  })

  it('TE-03: muestra un guion cuando no tiene telefono', async () => {
    render(<Entrenadores />)

    const fila = await screen.findByRole('row', {
      name: /Laura Perez/,
    })

    expect(within(fila).getByText('—'))
      .toBeInTheDocument()
  })

  it('TE-04: muestra el estado de carga durante la consulta', async () => {
    let resolver

    cliente.get.mockReturnValueOnce(
      new Promise(resolve => {
        resolver = resolve
      })
    )

    render(<Entrenadores />)

    expect(
      screen.getByText('Cargando entrenadores...')
    ).toBeInTheDocument()

    expect(screen.queryByRole('table'))
      .not.toBeInTheDocument()

    await act(async () => {
      resolver(respuesta([andres, laura]))
    })

    expect(await screen.findByText('Andres Gomez'))
      .toBeInTheDocument()

    expect(screen.queryByText('Cargando entrenadores...'))
      .not.toBeInTheDocument()

    expect(screen.getByRole('table'))
      .toBeInTheDocument()
  })

  it('TE-05: muestra el mensaje de error del backend', async () => {
    cliente.get.mockRejectedValueOnce({
      response: {
        data: {
          error: {
            message: 'Error al consultar entrenadores.',
          },
        },
      },
    })

    render(<Entrenadores />)

    expect(
      await screen.findByText(
        'Error al consultar entrenadores.'
      )
    ).toBeInTheDocument()

    expect(screen.queryByRole('table'))
      .not.toBeInTheDocument()

    expect(screen.queryByText('Cargando entrenadores...'))
      .not.toBeInTheDocument()
  })
})
