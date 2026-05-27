import { clearAuthStorage } from '../auth/authStorage'

const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL ?? '').trim()

function buildUrl(path, query) {
  const base = API_BASE_URL || window.location.origin
  const url = new URL(path, base)
  if (query) {
    Object.entries(query).forEach(([key, value]) => {
      if (value === undefined || value === null || value === '') return
      url.searchParams.set(key, String(value))
    })
  }
  return url.toString()
}

function formatErrorMessage(body, status) {
  if (!body) return `Request failed with status ${status}`
  try {
    const parsed = JSON.parse(body)
    if (parsed?.message) return parsed.message
    if (parsed?.error) return parsed.error
    return JSON.stringify(parsed)
  } catch {
    return body
  }
}

async function readErrorBody(response) {
  try {
    const contentType = response.headers.get('content-type') || ''
    if (contentType.includes('application/json')) {
      const json = await response.json()
      return JSON.stringify(json)
    }
    return await response.text()
  } catch {
    return null
  }
}

export async function apiFetch(path, options = {}) {
  const {
    method = 'GET',
    query,
    authenticated = true,
    body,
    headers = {},
  } = options

  const url = buildUrl(path, query)
  const nextHeaders = { ...headers }

  if (authenticated) {
    const token = localStorage.getItem('bb_token')
    if (token) nextHeaders.Authorization = `Bearer ${token}`
  }

  let nextBody = undefined
  if (body !== undefined) {
    nextHeaders['Content-Type'] = 'application/json'
    nextBody = JSON.stringify(body)
  }

  const response = await fetch(url, {
    method,
    headers: nextHeaders,
    body: nextBody,
  })

  if (!response.ok) {
    if (response.status === 401 && authenticated) {
      clearAuthStorage()
      window.location.assign('/login')
    }
    const err = await readErrorBody(response)
    throw new Error(formatErrorMessage(err, response.status))
  }

  const contentType = response.headers.get('content-type') || ''
  if (contentType.includes('application/json')) return response.json()
  return response.text()
}
