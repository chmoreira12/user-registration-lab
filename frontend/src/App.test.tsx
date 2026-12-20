// @vitest-environment jsdom
import { afterEach, expect, test, vi } from 'vitest'
import { cleanup, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { App } from './App'
import { api } from './api'

afterEach(() => {
  cleanup()
  vi.restoreAllMocks()
})

function open(path: string) {
  render(<MemoryRouter initialEntries={[path]}><App /></MemoryRouter>)
  return userEvent.setup()
}

test('redireciona uma sessão ausente', () => {
  open('/perfil')
  expect(screen.getByRole('heading').textContent).toBe('Entrar')
})

test('bloqueia confirmação diferente antes do POST', async () => {
  const post = vi.spyOn(api, 'register')
  const user = open('/cadastro')
  await user.type(screen.getByLabelText('Nome'), 'Ana')
  await user.type(screen.getByLabelText('E-mail'), 'ana@example.com')
  await user.type(screen.getByLabelText('Senha'), 'senha-local')
  await user.type(screen.getByLabelText('Confirmar senha'), 'outra-senha')
  await user.click(screen.getByRole('button', { name: 'Criar conta' }))
  expect(screen.getByRole('alert').textContent).toContain('iguais')
  expect(post).not.toHaveBeenCalled()
})
