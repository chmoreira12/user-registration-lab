import { useEffect, useState } from 'react'
import { NameEditor } from './NameEditor'
import { Welcome } from './Welcome'
import { api } from './api'
import { ApiError, message } from './http'
import type { Account } from './types'

export type Access = { token: string; logout: () => void }

export function Profile({ token, logout }: Access) {
  const [account, setAccount] = useState<Account>()
  const [error, setError] = useState('')
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    let active = true
    setError('')
    api.profile(token).then(profile => {
      if (active) setAccount(profile)
    }).catch(error => {
      if (!active) return
      if (error instanceof ApiError && error.status === 401) logout()
      else setError(message(error))
    })
    return () => { active = false }
  }, [token, logout, attempt])

  return <section>
    <div className="row"><h1>Meu perfil</h1><button className="link" onClick={logout}>Sair</button></div>
    {error && <p role="alert">{error} <button className="link" onClick={() => setAttempt(attempt + 1)}>Tentar de novo</button></p>}
    {!account && !error && <p>Carregando perfil…</p>}
    {account && <>
      <NameEditor account={account} token={token} logout={logout} onSave={setAccount} />
      <dl>
        <dt>E-mail</dt><dd>{account.email}</dd>
        <dt>Identificador</dt><dd>#{account.id}</dd>
        <dt>Conta criada em</dt><dd>{new Date(account.createdAt).toLocaleDateString('pt-BR')}</dd>
      </dl>
      <Welcome token={token} logout={logout} />
    </>}
  </section>
}
