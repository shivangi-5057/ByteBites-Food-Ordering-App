import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../../auth/useAuth'

export default function TopNav() {
  const navigate = useNavigate()
  const { auth, actions } = useAuth()

  const handleLogout = () => {
    actions.logout()
    navigate('/login', { replace: true })
  }

  return (
    <header className="top-nav">
      <div className="top-nav__inner">
        <div className="brand">
          <Link to="/" className="brand__link">
            <span className="brand__logo" aria-hidden="true">
              [BB]
            </span>
            <span className="brand__name">ByteBites</span>
          </Link>
        </div>

        <nav className="nav-links" aria-label="Main navigation">
          <Link to="/" className="nav-link">
            Restaurants
          </Link>
          <Link to="/cart" className="nav-link">
            Cart
          </Link>
          <Link to="/orders" className="nav-link">
            Orders
          </Link>
        </nav>

        <div className="top-nav__right">
          <div className="meta">
            <div className="meta__line">
              <span className="meta__label">Email:</span>
              <span className="meta__value">{auth.userEmail || '—'}</span>
            </div>
            <div className="meta__line">
              <span className="meta__label">User ID:</span>
              <span className="meta__value">
                {auth.userId !== null && auth.userId !== undefined ? auth.userId : '—'}
              </span>
            </div>
          </div>

          <button type="button" className="btn btn-secondary" onClick={handleLogout}>
            Logout
          </button>
        </div>
      </div>
    </header>
  )
}

