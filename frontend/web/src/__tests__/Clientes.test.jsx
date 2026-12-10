import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import Clientes from '../paginas/clientes/Clientes.jsx'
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

const carlos = {
  idUsuario: 1,
  nombre: 'Carlos Perez',
  documento: '1000000001',
  correo: 'carlos@example.com',
  telefono: '3001234567',
  estado: 'Activo',
}

const maria = {
  idUsuario: 2,
  nombre: 'Maria Gomez',
  documento: '1000000002',
  correo: 'maria@example.com',
  telefono: '3009876543',
  estado: 'Inactivo',
}

function respuesta(resultados) {
  return {
    data: {
      data: { resultados },
    },
  }
}

describe('Clientes - listado y busqueda', () => {
  beforeEach(() => {
    cliente.get.mockReset()
    cliente.get.mockResolvedValue(
      respuesta([carlos, maria])
    )
  })

  it('TC-01: muestra los clientes registrados', async () => {
    render(<Clientes />)

    const fila = await screen.findByRole('row', {
      name: /Carlos Perez/,
    })

    expect(within(fila).getByText(carlos.documento))
      .toBeInTheDocument()

    expect(within(fila).getByText(carlos.correo))
      .toBeInTheDocument()

    expect(within(fila).getByText(carlos.telefono))
      .toBeInTheDocument()

    expect(within(fila).getByText('Activo'))
      .toBeInTheDocument()

    expect(screen.getByText('Maria Gomez'))
      .toBeInTheDocument()

    expect(cliente.get).toHaveBeenCalledWith('/clientes/')
  })

  it('TC-02: muestra un aviso cuando no hay clientes', async () => {
    cliente.get.mockResolvedValueOnce(respuesta([]))

    render(<Clientes />)

    expect(
      await screen.findByText(
        'Todavía no hay clientes registrados.'
      )
    ).toBeInTheDocument()

    expect(screen.queryByRole('table'))
      .not.toBeInTheDocument()
  })

  it('TC-03: permite buscar por nombre', async () => {
    const user = userEvent.setup()

    render(<Clientes />)

    await screen.findByText('Maria Gomez')

    cliente.get.mockResolvedValueOnce(respuesta([carlos]))

    await user.type(
      screen.getByPlaceholderText('Nombre o documento'),
      'Carlos'
    )

    await user.click(
      screen.getByRole('button', { name: 'Buscar', exact: true })
    )

    expect(cliente.get).toHaveBeenLastCalledWith(
      '/clientes/buscar',
      { params: { criterio: 'Carlos' } }
    )

    expect(await screen.findByText('Carlos Perez'))
      .toBeInTheDocument()

    expect(screen.queryByText('Maria Gomez'))
      .not.toBeInTheDocument()
  })

  it('TC-04: permite buscar por documento', async () => {
    const user = userEvent.setup()

    render(<Clientes />)

    await screen.findByText('Carlos Perez')

    cliente.get.mockResolvedValueOnce(respuesta([maria]))

    await user.type(
      screen.getByPlaceholderText('Nombre o documento'),
      maria.documento
    )

    await user.click(
      screen.getByRole('button', { name: 'Buscar', exact: true })
    )

    expect(cliente.get).toHaveBeenLastCalledWith(
      '/clientes/buscar',
      { params: { criterio: maria.documento } }
    )

    expect(await screen.findByText('Maria Gomez'))
      .toBeInTheDocument()

    expect(screen.queryByText('Carlos Perez'))
      .not.toBeInTheDocument()
  })

  it('TC-05: muestra un aviso si la busqueda no tiene resultados', async () => {
    const user = userEvent.setup()

    render(<Clientes />)

    await screen.findByText('Carlos Perez')

    cliente.get.mockResolvedValueOnce(respuesta([]))

    await user.type(
      screen.getByPlaceholderText('Nombre o documento'),
      'NoExiste'
    )

    await user.click(
      screen.getByRole('button', { name: 'Buscar', exact: true })
    )

    expect(
      await screen.findByText('No se encontraron clientes.')
    ).toBeInTheDocument()
  })

  it('TC-06: permite limpiar la busqueda', async () => {
    const user = userEvent.setup()

    render(<Clientes />)

    await screen.findByText('Maria Gomez')

    cliente.get.mockResolvedValueOnce(respuesta([carlos]))

    const campo = screen.getByPlaceholderText(
      'Nombre o documento'
    )

    await user.type(campo, 'Carlos')

    await user.click(
      screen.getByRole('button', { name: 'Buscar', exact: true })
    )

    await screen.findByText('Carlos Perez')

    expect(screen.queryByText('Maria Gomez'))
      .not.toBeInTheDocument()

    await user.click(
      screen.getByRole('button', { name: 'Limpiar' })
    )

    expect(campo).toHaveValue('')

    expect(await screen.findByText('Maria Gomez'))
      .toBeInTheDocument()

    expect(screen.getByText('Carlos Perez'))
      .toBeInTheDocument()

    expect(cliente.get).toHaveBeenLastCalledWith('/clientes/')
  })

  it('TC-07: muestra el mensaje de error del backend', async () => {
    cliente.get.mockRejectedValueOnce({
      response: {
        data: {
          error: {
            message: 'Error al consultar clientes.',
          },
        },
      },
    })

    render(<Clientes />)

    expect(
      await screen.findByText('Error al consultar clientes.')
    ).toBeInTheDocument()

    expect(screen.queryByRole('table'))
      .not.toBeInTheDocument()
  })
})
