export class ApiError extends Error {
  constructor(public status: number, message: string) {
    super(message)
  }
}

export async function request<T>(url: string, method: string, token?: string, data?: unknown): Promise<T> {
  const headers = new Headers()
  if (token) headers.set('Authorization', 'Bearer ' + token)
  if (data) headers.set('Content-Type', 'application/json')

  let response: Response
  try {
    response = await fetch(url, {
      method, headers, body: JSON.stringify(data), signal: AbortSignal.timeout(8000),
    })
  } catch {
    throw new ApiError(0, 'Não foi possível conectar ao serviço. Tente novamente.')
  }
  if (!response.ok) {
    const problem = await response.json().catch(() => null)
    throw new ApiError(response.status, problem?.detail ?? 'O serviço não concluiu a solicitação.')
  }
  return response.json()
}

export function message(error: unknown) {
  return error instanceof ApiError ? error.message : 'Não foi possível concluir. Tente novamente.'
}
