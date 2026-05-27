import { useEffect } from 'react'
import { useAuth } from './useAuth'
import { resolveUserId } from './resolveUserId'

/** Loads user id when a token exists but userId is missing. */
export default function AuthBootstrap() {
  const { auth, actions } = useAuth()

  useEffect(() => {
    if (!auth.token || auth.userId != null) return

    let cancelled = false

    async function load() {
      const id = await resolveUserId(auth, actions)
      if (!cancelled && id) {
        actions.setUserId(id)
      }
    }

    load()
    return () => {
      cancelled = true
    }
  }, [auth.token, auth.userId, actions])

  return null
}
