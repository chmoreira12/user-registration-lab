import { useEffect, useState } from 'react'
import { api } from './api'
import { ApiError } from './http'
import type { Access } from './Profile'
import type { Notice } from './types'

const labels = { PENDING: 'Pendente', PROCESSED: 'Processada', FAILED: 'Falhou' }

export function Welcome({ token, logout }: Access) {
  const [notice, setNotice] = useState<Notice>()
  const [offline, setOffline] = useState(false)
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    let active = true
    let timer: ReturnType<typeof setTimeout>
    async function update() {
      try {
        const result = await api.notice(token)
        if (!active) return
        setOffline(false)
        setNotice(result)
        if (result.status === 'PENDING') timer = setTimeout(update, 2500)
      } catch (error) {
        if (!active) return
        if (error instanceof ApiError && error.status === 401) logout()
        else setOffline(true)
      }
    }
    update()
    return () => { active = false; clearTimeout(timer) }
  }, [token, logout, attempt])

  return <aside className="notice" aria-live="polite">
    <div className="row"><b>Boas-vindas</b>
      {notice && !offline && <span className={notice.status}>{labels[notice.status]}</span>}
    </div>
    <p>{offline ? 'Serviço de notificações indisponível.' : notice?.message ?? 'Consultando…'}</p>
    {(offline || notice?.status === 'FAILED') &&
      <button className="link" onClick={() => setAttempt(attempt + 1)}>Consultar novamente</button>}
  </aside>
}
