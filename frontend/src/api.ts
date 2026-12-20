import { request } from './http'
import type { Account, Credentials, Notice, Session } from './types'

const users = import.meta.env.VITE_USERS_URL ?? 'http://127.0.0.1:8080/api/v1'
const notifications = import.meta.env.VITE_NOTIFICATIONS_URL ?? 'http://127.0.0.1:8081/api/v1'

export const api = {
  register: (data: Credentials & { name: string }) =>
    request<Account>(users + '/auth/register', 'POST', undefined, data),
  login: (data: Credentials) => request<Session>(users + '/auth/login', 'POST', undefined, data),
  profile: (token: string) => request<Account>(users + '/users/me', 'GET', token),
  rename: (token: string, name: string) => request<Account>(users + '/users/me', 'PATCH', token, { name }),
  notice: (token: string) => request<Notice>(notifications + '/notifications/me', 'GET', token),
}
