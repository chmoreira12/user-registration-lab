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

test('entra, mostra a mensagem, edita o nome e sai', async () => {
  const account = { id: 1, name: 'Ana', email: 'ana@example.com', createdAt: '2026-01-01T12:00:00Z' }
  vi.spyOn(api, 'login').mockResolvedValue({ accessToken: 'teste', tokenType: 'Bearer', expiresIn: 900 })
  vi.spyOn(api, 'profile').mockResolvedValue(account)
  vi.spyOn(api, 'notice').mockResolvedValue({ status: 'PROCESSED', message: 'Olá, Ana!', createdAt: account.createdAt })
  vi.spyOn(api, 'rename').mockResolvedValue({ ...account, name: 'Lia' })
  const user = open('/entrar')
  await user.type(screen.getByLabelText('E-mail'), account.email)
  await user.type(screen.getByLabelText('Senha'), 'senha-local')
  await user.click(screen.getByRole('button', { name: 'Entrar' }))
  await screen.findByText('Olá, Ana!')
  await user.click(screen.getByText('Editar nome'))
  await user.clear(screen.getByLabelText('Nome'))
  await user.type(screen.getByLabelText('Nome'), 'Lia')
  await user.click(screen.getByText('Salvar'))
  expect(api.rename).toHaveBeenCalledWith('teste', 'Lia')
  await screen.findByText('Lia')
  await user.click(screen.getByText('Sair'))
  expect(screen.getByRole('heading').textContent).toBe('Entrar')
})
