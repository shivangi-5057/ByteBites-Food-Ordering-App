import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { apiFetch } from '../api/apiClient'
import { useAuth } from '../auth/useAuth'

export default function RegisterPage() {
  const navigate = useNavigate()
  const { actions } = useAuth()

  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [phone, setPhone] = useState('')
  const [password, setPassword] = useState('')

  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  const handleSubmit = async (e) => {
    e.preventDefault()
    setLoading(true)
    setError(null)

    try {
      const res = await apiFetch('/api/users/register', {
        method: 'POST',
        authenticated: false,
        body: { name, email, phone, password, role: 'USER' },
      })

      if (!res?.success || !res?.data) {
        throw new Error(res?.message || 'Register failed')
      }

      const user = res.data
      actions.setUserId(user.id)

      try {
        const loginRes = await apiFetch('/api/users/login', {
          method: 'POST',
          authenticated: false,
          body: { email, password },
        })
        if (loginRes?.success && loginRes?.data) {
          const loginData = loginRes.data
          if (typeof loginData === 'object' && loginData.token) {
            actions.setSession({
              token: loginData.token,
              userId: loginData.userId ?? user.id,
              userEmail: loginData.email ?? user.email,
              role: loginData.role ?? user.role,
            })
          } else if (typeof loginData === 'string') {
            actions.setSession({
              token: loginData,
              userId: user.id,
              userEmail: user.email,
              role: user.role,
            })
          }
          navigate('/', { replace: true })
          return
        }
      } catch {
        // fall back to login page
      }

      navigate('/login', { replace: true, state: { email } })
    } catch (err) {
      setError(err.message || 'Register failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="auth-page">
      <div className="card auth-page__card">
        <h1 className="auth-page__title">Register</h1>

        <form className="form" onSubmit={handleSubmit}>
          <label className="field">
            <span className="field__label">Name</span>
            <input
              className="input"
              value={name}
              onChange={(e) => setName(e.target.value)}
              required
              placeholder="Your name"
            />
          </label>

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
            <span className="field__label">Phone (optional)</span>
            <input
              className="input"
              value={phone}
              onChange={(e) => setPhone(e.target.value)}
              placeholder="Phone number"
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
            {loading ? 'Creating account...' : 'Register'}
          </button>

          <p className="auth-page__hint">
            Already have an account?{' '}
            <Link className="link" to="/login">
              Login
            </Link>
          </p>
        </form>
      </div>
    </div>
  )
}
