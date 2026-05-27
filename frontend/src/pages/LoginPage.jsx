import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { apiFetch } from '../api/apiClient'
import { useAuth } from '../auth/useAuth'

export default function LoginPage() {
  const navigate = useNavigate()
  const { actions } = useAuth()

  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')

  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  const handleSubmit = async (e) => {
    e.preventDefault()
    setLoading(true)
    setError(null)

    try {
      const res = await apiFetch('/api/users/login', {
        method: 'POST',
        authenticated: false,
        body: { email, password },
      })

      if (!res?.success || !res?.data) {
        throw new Error(res?.message || 'Login failed')
      }

      const data = res.data

      // New API: { token, userId, email, role }
      if (typeof data === 'object' && data.token) {
        actions.setSession({
          token: data.token,
          userId: data.userId,
          userEmail: data.email,
          role: data.role,
        })
      } else if (typeof data === 'string') {
        actions.setToken(data)
        try {
          const selfId = await apiFetch('/api/users/self/id')
          if (selfId?.data != null) {
            actions.setUserId(Number(selfId.data))
          } else {
            const profile = await apiFetch('/api/users/me')
            if (profile?.data?.id) {
              actions.setUserId(profile.data.id)
            }
          }
        } catch {
          // resolved on next page via AuthBootstrap / Cart
        }
      } else {
        throw new Error('Unexpected login response')
      }

      navigate('/', { replace: true })
    } catch (err) {
      setError(err.message || 'Login failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="auth-page">
      <div className="card auth-page__card">
        <h1 className="auth-page__title">Login</h1>

        <form className="form" onSubmit={handleSubmit}>
          <label className="field">
            <span className="field__label">Email</span>
            <input
              className="input"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              type="email"
              required
              placeholder="you@example.com"
            />
          </label>

          <label className="field">
            <span className="field__label">Password</span>
            <input
              className="input"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              type="password"
              required
              placeholder="Your password"
            />
          </label>

          {error ? <div className="alert alert--error">{error}</div> : null}

          <button className="btn btn-primary" type="submit" disabled={loading}>
            {loading ? 'Logging in...' : 'Login'}
          </button>

          <p className="auth-page__hint">
            No account?{' '}
            <Link className="link" to="/register">
              Register here
            </Link>
          </p>
        </form>
      </div>
    </div>
  )
}
