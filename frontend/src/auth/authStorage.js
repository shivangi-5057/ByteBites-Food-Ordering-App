const KEYS = {
  token: 'bb_token',
  userEmail: 'bb_userEmail',
  role: 'bb_role',
  userId: 'bb_userId',
}

export function loadAuthFromStorage() {
  const token = localStorage.getItem(KEYS.token)
  const userEmail = localStorage.getItem(KEYS.userEmail)
  const role = localStorage.getItem(KEYS.role)
  const userIdRaw = localStorage.getItem(KEYS.userId)

  return {
    token: token || null,
    userEmail: userEmail || null,
    role: role || null,
    userId: userIdRaw ? Number(userIdRaw) : null,
  }
}

export function saveAuthToStorage(nextAuth) {
  if (nextAuth.token) localStorage.setItem(KEYS.token, nextAuth.token)
  else localStorage.removeItem(KEYS.token)

  if (nextAuth.userEmail) localStorage.setItem(KEYS.userEmail, nextAuth.userEmail)
  else localStorage.removeItem(KEYS.userEmail)

  if (nextAuth.role) localStorage.setItem(KEYS.role, nextAuth.role)
  else localStorage.removeItem(KEYS.role)

  if (nextAuth.userId !== null && nextAuth.userId !== undefined) {
    localStorage.setItem(KEYS.userId, String(nextAuth.userId))
  } else {
    localStorage.removeItem(KEYS.userId)
  }
}

export function clearAuthStorage() {
  Object.values(KEYS).forEach((key) => localStorage.removeItem(key))
}

