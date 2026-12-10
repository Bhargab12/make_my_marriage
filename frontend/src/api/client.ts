// One place for calls to the Spring Boot API. Later phases add the CSRF header
// for writes and turn error responses ({ code, message, fields }) into ApiError.

export class ApiError extends Error {
  readonly status: number
  readonly code: string

  constructor(status: number, code: string, message: string) {
    super(message)
    this.status = status
    this.code = code
  }
}

export async function getJson<T>(path: string): Promise<T> {
  const response = await fetch(path, { headers: { Accept: 'application/json' } })
  if (!response.ok) {
    const body = await response.json().catch(() => null)
    throw new ApiError(response.status, body?.code ?? 'INTERNAL_ERROR', body?.message ?? response.statusText)
  }
  return response.json() as Promise<T>
}
