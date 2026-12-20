import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Field } from './Field'
import { api } from './api'
import { message } from './http'

export function Register() {
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const data = new FormData(event.currentTarget)
    const name = String(data.get('name')).trim()
    const email = String(data.get('email')).trim()
    const password = String(data.get('password'))
    if (!name) return setError('Informe seu nome.')
    if (password !== data.get('confirm')) return setError('As senhas precisam ser iguais.')
    if (new TextEncoder().encode(password).length > 72) return setError('Use até 72 bytes na senha.')
    setBusy(true)
    setError('')
    try {
      await api.register({ name, email, password })
      navigate('/entrar', { replace: true, state: { email } })
    } catch (error) {
      setError(message(error))
      setBusy(false)
    }
  }

  return <form onSubmit={submit}>
    <h1>Criar conta</h1>
    <p>Preencha seus dados para começar.</p>
    <Field name="name" label="Nome" autoComplete="name" placeholder="Seu nome" />
    <Field name="email" label="E-mail" type="email" autoComplete="email" placeholder="voce@exemplo.com" />
    <Field name="password" label="Senha" type="password" autoComplete="new-password" placeholder="Pelo menos 8 caracteres" />
    <Field name="confirm" label="Confirmar senha" type="password" autoComplete="new-password" />
    {error && <p role="alert">{error}</p>}
    <button className="primary" disabled={busy}>{busy ? 'Criando…' : 'Criar conta'}</button>
    <p className="foot">Já tem conta? <Link to="/entrar">Entrar</Link></p>
  </form>
}
