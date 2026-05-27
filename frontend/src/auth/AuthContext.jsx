import { useMemo, useState } from 'react'
import { clearAuthStorage, loadAuthFromStorage, saveAuthToStorage } from './authStorage'
import { decodeJwt } from './jwtUtils'
import { AuthContext } from './AuthContextStore'

function userIdFromToken(decoded) {
  if (decoded?.userId == null) return null
  const id = Number(decoded.userId)
  return Number.isNaN(id) ? null : id
}

export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(() => loadAuthFromStorage())

  const actions = useMemo(() => {
    return {
      setToken: (token) => {
        const decoded = decodeJwt(token)
        const next = {
          token,
          userEmail: decoded?.sub ?? null,
          role: decoded?.role ?? null,
          userId: userIdFromToken(decoded),
        }
        saveAuthToStorage(next)
        setAuth(next)
        return next
      },
      setSession: ({ token, userId, userEmail, role }) => {
        const decoded = decodeJwt(token)
        const next = {
          token,
          userEmail: userEmail ?? decoded?.sub ?? null,
          role: role ?? decoded?.role ?? null,
          userId:
            userId != null && userId !== ''
              ? Number(userId)
              : userIdFromToken(decoded),
        }
        saveAuthToStorage(next)
        setAuth(next)
        return next
      },
      setUserId: (userId) => {
        setAuth((prev) => {
          const next = {
            ...prev,
            userId: userId === '' || userId === null ? null : Number(userId),
          }
          saveAuthToStorage(next)
          return next
        })
      },
      logout: () => {
        clearAuthStorage()
        setAuth({ token: null, userEmail: null, role: null, userId: null })
      },
    }
  }, [])

  return (
    <AuthContext.Provider value={{ auth, actions }}>
      {children}
    </AuthContext.Provider>
  )
}
