import { useState, type FormEvent } from 'react'
import { Link, useLocation } from 'react-router-dom'
import { Field } from './Field'
import { api } from './api'
import { message } from './http'
import type { Session } from './types'

export function Login({ onLogin }: { onLogin: (session: Session) => void }) {
  const email = useLocation().state?.email
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const data = new FormData(event.currentTarget)
    setBusy(true)
    setError('')
    try {
      onLogin(await api.login({ email: String(data.get('email')).trim(), password: String(data.get('password')) }))
    } catch (error) {
      setError(message(error))
      setBusy(false)
    }
  }

  return <form onSubmit={submit}>
    <h1>Entrar</h1>
    <p>{email ? 'Conta criada! Entre com sua senha.' : 'Acesse seu perfil e suas notificações.'}</p>
    <Field name="email" label="E-mail" type="email" autoComplete="email" initial={email} placeholder="voce@exemplo.com" />
    <Field name="password" label="Senha" type="password" autoComplete="current-password" placeholder="Sua senha" />
    {error && <p role="alert">{error}</p>}
    <button className="primary" disabled={busy}>{busy ? 'Entrando…' : 'Entrar'}</button>
    <p className="foot">Primeiro acesso? <Link to="/cadastro">Criar conta</Link></p>
  </form>
}
