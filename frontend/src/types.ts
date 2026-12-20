export type Credentials = { email: string; password: string }
export type Account = { id: number; name: string; email: string; createdAt: string }
export type Session = { accessToken: string; expiresIn: number; tokenType: string }
export type Notice = {
  status: 'PENDING' | 'PROCESSED' | 'FAILED'
  message: string
  createdAt: string | null
}
