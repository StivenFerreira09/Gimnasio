import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, within, fireEvent } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import HorarioEntrenador from '../paginas/entrenadores/HorarioEntrenador.jsx'
import cliente from '../api/cliente.js'

vi.mock('../api/cliente.js', async (importOriginal) => {
  const original = await importOriginal()

  return {
    ...original,
    default: {
      get: vi.fn(),
      put: vi.fn(),
    },
  }
})

const datosEntrenador = {
  idUsuario: 1,
  nombre: 'Andres Gomez',
  estado: 'Activo',
}

const ruta = '/entrenadores/1/horario'

const bloqueLunes = {
  diaSemana: 'Lunes',
  horaInicio: '08:00',
  horaFin: '12:00',
}

const bloqueMartes = {
  diaSemana: 'Martes',
  horaInicio: '14:00',
  horaFin: '18:00',
}

const alCerrar = vi.fn()

function respuesta(bloques) {
  return {
    data: {
      data: bloques,
    },
  }
}

function abrirHorario() {
  render(
    <HorarioEntrenador
      datosEntrenador={datosEntrenador}
      alCerrar={alCerrar}
    />
  )
}

describe('Entrenadores - registro de horarios', () => {
  beforeEach(() => {
    cliente.get.mockReset()
    cliente.put.mockReset()
    cliente.get.mockResolvedValue(respuesta([]))
    cliente.put.mockResolvedValue({})
    alCerrar.mockClear()
  })

  it('TE-33: muestra los horarios existentes del entrenador', async () => {
    cliente.get.mockResolvedValueOnce(
      respuesta([bloqueLunes, bloqueMartes])
    )

    abrirHorario()

    const primero = await screen.findByRole('group', {
      name: 'Bloque 1',
    })

    const segundo = screen.getByRole('group', {
      name: 'Bloque 2',
    })

    expect(screen.getByText('Andres Gomez'))
      .toBeInTheDocument()

    expect(within(primero).getByLabelText('Día de la semana'))
      .toHaveValue('Lunes')

    expect(within(primero).getByLabelText('Hora de inicio'))
      .toHaveValue('08:00')

    expect(within(primero).getByLabelText('Hora de fin'))
      .toHaveValue('12:00')

    expect(within(segundo).getByLabelText('Día de la semana'))
      .toHaveValue('Martes')

    expect(within(segundo).getByLabelText('Hora de inicio'))
      .toHaveValue('14:00')

    expect(within(segundo).getByLabelText('Hora de fin'))
      .toHaveValue('18:00')

    expect(cliente.get).toHaveBeenCalledWith(ruta)
    expect(cliente.put).not.toHaveBeenCalled()
  })

  it('TE-34: permite agregar y guardar un horario valido', async () => {
    const user = userEvent.setup()

    abrirHorario()

    expect(
      await screen.findByText('No hay horarios definidos.')
    ).toBeInTheDocument()

    await user.click(
      screen.getByRole('button', {
        name: '+ Agregar bloque',
      })
    )

    const bloque = screen.getByRole('group', {
      name: 'Bloque 1',
    })

    await user.selectOptions(
      within(bloque).getByLabelText('Día de la semana'),
      'Martes'
    )

    fireEvent.change(
      within(bloque).getByLabelText('Hora de inicio'),
      { target: { value: '14:00' } }
    )

    fireEvent.change(
      within(bloque).getByLabelText('Hora de fin'),
      { target: { value: '18:00' } }
    )

    expect(screen.queryByText('No hay horarios definidos.'))
      .not.toBeInTheDocument()

    await user.click(
      screen.getByRole('button', {
        name: 'Guardar horario',
      })
    )

    expect(cliente.put).toHaveBeenCalledTimes(1)

    expect(cliente.put).toHaveBeenCalledWith(
      ruta,
      { bloques: [bloqueMartes] }
    )

    expect(alCerrar).toHaveBeenCalledTimes(1)
  })

  it('TE-35: permite quitar un bloque y guardar los restantes', async () => {
    const user = userEvent.setup()

    cliente.get.mockResolvedValueOnce(
      respuesta([bloqueLunes, bloqueMartes])
    )

    abrirHorario()

    const primero = await screen.findByRole('group', {
      name: 'Bloque 1',
    })

    await user.click(
      within(primero).getByRole('button', {
        name: 'Quitar bloque',
      })
    )

    expect(screen.getAllByRole('group'))
      .toHaveLength(1)

    expect(screen.getByLabelText('Día de la semana'))
      .toHaveValue('Martes')

    await user.click(
      screen.getByRole('button', {
        name: 'Guardar horario',
      })
    )

    expect(cliente.put).toHaveBeenCalledTimes(1)

    expect(cliente.put).toHaveBeenCalledWith(
      ruta,
      { bloques: [bloqueMartes] }
    )

    expect(alCerrar).toHaveBeenCalledTimes(1)
  })
})

describe('Entrenadores - validaciones de horarios', () => {
  beforeEach(() => {
    cliente.get.mockReset()
    cliente.put.mockReset()
    cliente.get.mockResolvedValue(respuesta([]))
    cliente.put.mockResolvedValue({})
    alCerrar.mockClear()
  })

  it('TE-36: impide guardar un horario sin bloques', async () => {
    const user = userEvent.setup()

    abrirHorario()

    await screen.findByText('No hay horarios definidos.')

    await user.click(
      screen.getByRole('button', {
        name: 'Guardar horario',
      })
    )

    expect(
      screen.getByText(
        'Debes agregar al menos un bloque de horario.'
      )
    ).toBeInTheDocument()

    expect(cliente.put).not.toHaveBeenCalled()
    expect(alCerrar).not.toHaveBeenCalled()
  })

  it('TE-37: rechaza una hora final anterior o igual a la inicial', async () => {
    const user = userEvent.setup()

    cliente.get.mockResolvedValueOnce(
      respuesta([bloqueLunes])
    )

    abrirHorario()

    const bloque = await screen.findByRole('group', {
      name: 'Bloque 1',
    })

    const horaFin = within(bloque).getByLabelText(
      'Hora de fin'
    )

    for (const hora of ['07:00', '08:00']) {
      fireEvent.change(horaFin, {
        target: { value: hora },
      })

      await user.click(
        screen.getByRole('button', {
          name: 'Guardar horario',
        })
      )

      expect(
        screen.getByText(
          'La hora de fin debe ser posterior a la de inicio.'
        )
      ).toBeInTheDocument()

      expect(cliente.put).not.toHaveBeenCalled()
      expect(alCerrar).not.toHaveBeenCalled()
    }
  })

  it('TE-38: rechaza bloques superpuestos el mismo dia', async () => {
    const user = userEvent.setup()

    cliente.get.mockResolvedValueOnce(
      respuesta([
        bloqueLunes,
        {
          diaSemana: 'Lunes',
          horaInicio: '10:00',
          horaFin: '14:00',
        },
      ])
    )

    abrirHorario()

    await screen.findByRole('group', {
      name: 'Bloque 2',
    })

    await user.click(
      screen.getByRole('button', {
        name: 'Guardar horario',
      })
    )

    expect(
      screen.getByText(
        'Existen horarios superpuestos el día Lunes.'
      )
    ).toBeInTheDocument()

    expect(cliente.put).not.toHaveBeenCalled()
    expect(alCerrar).not.toHaveBeenCalled()
  })

  it('TE-39: permite guardar bloques consecutivos sin superposicion', async () => {
    const user = userEvent.setup()

    const bloques = [
      bloqueLunes,
      {
        diaSemana: 'Lunes',
        horaInicio: '12:00',
        horaFin: '16:00',
      },
    ]

    cliente.get.mockResolvedValueOnce(
      respuesta(bloques)
    )

    abrirHorario()

    await screen.findByRole('group', {
      name: 'Bloque 2',
    })

    await user.click(
      screen.getByRole('button', {
        name: 'Guardar horario',
      })
    )

    expect(cliente.put).toHaveBeenCalledTimes(1)

    expect(cliente.put).toHaveBeenCalledWith(
      ruta,
      { bloques }
    )

    expect(alCerrar).toHaveBeenCalledTimes(1)

    expect(
      screen.queryByText(/Existen horarios superpuestos/)
    ).not.toBeInTheDocument()
  })
})
