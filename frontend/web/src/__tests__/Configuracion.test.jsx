import { describe, it, expect } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'

describe('Configuracion de pruebas', () => {
  it('permite renderizar componentes React', () => {
    render(<h1>Gymrat</h1>)

    expect(screen.getByRole('heading', {
      name: 'Gymrat'
    })).toBeInTheDocument()
  })

  it('permite simular la escritura del usuario', async () => {
    const user = userEvent.setup()

    render(<input aria-label="Nombre" />)

    const campo = screen.getByRole('textbox', {
      name: 'Nombre'
    })

    await user.type(campo, 'Carlos')

    expect(campo).toHaveValue('Carlos')
  })
})
