import { apiFetch } from '../api/apiClient'
import { decodeJwt } from './jwtUtils'

function userIdFromToken(token) {
  const decoded = decodeJwt(token)
  if (decoded?.userId == null) return null
  const id = Number(decoded.userId)
  return Number.isNaN(id) ? null : id
}

/** Resolve numeric user id from storage, JWT, or user-service APIs */
export async function resolveUserId(auth, actions) {
  if (auth.userId != null && !Number.isNaN(Number(auth.userId))) {
    return Number(auth.userId)
  }

  if (auth.token) {
    const fromJwt = userIdFromToken(auth.token)
    if (fromJwt) {
      actions.setUserId(fromJwt)
      return fromJwt
    }
  }

  try {
    const selfId = await apiFetch('/api/users/self/id')
    if (selfId?.data != null) {
      const id = Number(selfId.data)
      if (!Number.isNaN(id)) {
        actions.setUserId(id)
        return id
      }
    }
  } catch {
    // try /me next
  }

  try {
    const profile = await apiFetch('/api/users/me')
    if (profile?.data?.id) {
      actions.setUserId(profile.data.id)
      return profile.data.id
    }
  } catch {
    // user-service may need rebuild
  }

  return null
}
