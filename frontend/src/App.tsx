import { useCallback, useEffect, useState } from 'react'
import { Routes, Route, Navigate } from 'react-router-dom'
import { Profile } from './Profile'
import { Login } from './Login'
import { Register } from './Register'
import type { Session } from './types'

export function App() {
  const [session, setSession] = useState<Session | null>(null)
  const logout = useCallback(() => setSession(null), [])
  useEffect(() => {
    if (!session) return
    const timer = setTimeout(logout, session.expiresIn * 1000)
    return () => clearTimeout(timer)
  }, [session, logout])

  const home = <Navigate to={session ? '/perfil' : '/entrar'} replace />
  return <Routes>
    <Route path="/entrar" element={session ? home : <Login onLogin={setSession} />} />
    <Route path="/cadastro" element={session ? home : <Register />} />
    <Route path="/perfil" element={session ? <Profile token={session.accessToken} logout={logout} /> : home} />
    <Route path="*" element={home} />
  </Routes>
}
