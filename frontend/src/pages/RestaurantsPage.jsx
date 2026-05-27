import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { apiFetch } from '../api/apiClient'

export default function RestaurantsPage() {
  const [restaurants, setRestaurants] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    let cancelled = false

    async function load() {
      setLoading(true)
      setError(null)
      try {
        const data = await apiFetch('/api/restaurants', {
          query: { page: 0, size: 8 },
        })
        if (!cancelled) setRestaurants(Array.isArray(data) ? data : [])
      } catch (err) {
        if (!cancelled) setError(err.message || 'Failed to load restaurants')
      } finally {
        if (!cancelled) setLoading(false)
      }
    }

    load()
    return () => {
      cancelled = true
    }
  }, [])

  return (
    <div className="page">
      <div className="page__header">
        <h1 className="page__title">Restaurants</h1>
        <p className="page__subtitle">Pick a restaurant to see the menu.</p>
      </div>

      {loading ? <div className="muted">Loading...</div> : null}
      {error ? <div className="alert alert--error">{error}</div> : null}

      <div className="grid grid--restaurants">
        {restaurants.map((r) => (
          <div key={r.id} className="card restaurant-card">
            <div className="restaurant-card__top">
              <h2 className="restaurant-card__name">{r.name}</h2>
              <span
                className={
                  r.isOpen ? 'badge badge--open' : 'badge badge--closed'
                }
              >
                {r.isOpen ? 'Open' : 'Closed'}
              </span>
            </div>

            <p className="restaurant-card__desc">{r.description}</p>

            <div className="restaurant-card__meta">
              <span className="muted">City: {r.city || '—'}</span>
              <span className="muted">Rating: {r.rating || '—'}</span>
            </div>

            <div className="restaurant-card__actions">
              <Link to={`/restaurants/${r.id}`} className="btn btn-primary">
                View Menu
              </Link>
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}

