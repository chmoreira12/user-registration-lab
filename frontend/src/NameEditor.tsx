import { useState, type FormEvent } from 'react'
import { api } from './api'
import { ApiError, message } from './http'
import { Field } from './Field'
import type { Account } from './types'
import type { Access } from './Profile'

type Props = Access & { account: Account; onSave: (account: Account) => void }

export function NameEditor({ account, token, logout, onSave }: Props) {
  const [editing, setEditing] = useState(false)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const name = String(new FormData(event.currentTarget).get('name')).trim()
    if (!name) return setError('Informe seu nome.')
    setBusy(true)
    try {
      onSave(await api.rename(token, name))
      setEditing(false)
    } catch (error) {
      if (error instanceof ApiError && error.status === 401) logout()
      else setError(message(error))
    } finally {
      setBusy(false)
    }
  }

  if (!editing) return <div className="row identity">
    <strong>{account.name}</strong>
    <button className="link" onClick={() => { setError(''); setEditing(true) }}>Editar nome</button>
  </div>

  return <form onSubmit={submit}>
    <Field name="name" label="Nome" initial={account.name} autoComplete="name" />
    {error && <p role="alert">{error}</p>}
    <div className="row">
      <button disabled={busy} className="primary">Salvar</button>
      <button disabled={busy} type="button" className="link" onClick={() => setEditing(false)}>Cancelar</button>
    </div>
  </form>
}
