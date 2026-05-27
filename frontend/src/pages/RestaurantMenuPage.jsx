import { useEffect, useMemo, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { apiFetch } from '../api/apiClient'

export default function RestaurantMenuPage() {
  const { restaurantId } = useParams()

  const [menuItems, setMenuItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [toast, setToast] = useState(null)

  const [quantities, setQuantities] = useState({})

  const rid = useMemo(() => Number(restaurantId), [restaurantId])

  useEffect(() => {
    let cancelled = false

    async function loadMenu() {
      setLoading(true)
      setError(null)
      try {
        const data = await apiFetch(`/api/restaurants/${rid}/menu`)
        if (!cancelled) setMenuItems(Array.isArray(data) ? data : [])
      } catch (err) {
        if (!cancelled) setError(err.message || 'Failed to load menu')
      } finally {
        if (!cancelled) setLoading(false)
      }
    }

    loadMenu()
    return () => {
      cancelled = true
    }
  }, [rid])

  const setQty = (menuItemId, qty) => {
    setQuantities((prev) => ({
      ...prev,
      [menuItemId]: qty,
    }))
  }

  const handleAddToCart = async (menuItemId) => {
    const quantity = quantities[menuItemId] || 1
    try {
      setToast(null)
      await apiFetch('/api/orders/cart', {
        method: 'POST',
        body: { menuItemId, quantity },
      })
      setToast({ kind: 'success', text: 'Added to cart' })
    } catch (err) {
      setToast({ kind: 'error', text: err.message || 'Failed to add to cart' })
    }
  }

  return (
    <div className="page">
      <div className="page__header page__header--row">
        <div>
          <h1 className="page__title">Menu</h1>
          <p className="page__subtitle">Restaurant ID: {restaurantId}</p>
        </div>

        <div className="page__header-actions">
          <Link to="/cart" className="btn btn-secondary">
            Go to Cart
          </Link>
        </div>
      </div>

      {loading ? <div className="muted">Loading...</div> : null}
      {error ? <div className="alert alert--error">{error}</div> : null}
      {toast ? (
        <div className={toast.kind === 'success' ? 'alert' : 'alert alert--error'}>
          {toast.text}
        </div>
      ) : null}

      <div className="grid grid--menu">
        {menuItems.map((item) => (
          <div key={item.id} className="card menu-item-card">
            <div className="menu-item-card__top">
              <h2 className="menu-item-card__name">{item.name}</h2>
              <span
                className={
                  item.isAvailable
                    ? 'badge badge--open'
                    : 'badge badge--closed'
                }
              >
                {item.isAvailable ? 'Available' : 'Unavailable'}
              </span>
            </div>

            <p className="menu-item-card__desc">{item.description}</p>

            <div className="menu-item-card__bottom">
              <div className="price">
                ${item.price != null ? item.price : '—'}
              </div>

              <div className="menu-item-card__actions">
                <label className="qty">
                  <span className="qty__label">Qty</span>
                  <input
                    className="qty__input"
                    type="number"
                    min="1"
                    value={quantities[item.id] || 1}
                    onChange={(e) =>
                      setQty(item.id, Math.max(1, Number(e.target.value || 1)))
                    }
                  />
                </label>

                <button
                  type="button"
                  className="btn btn-primary"
                  onClick={() => handleAddToCart(item.id)}
                  disabled={!item.isAvailable}
                >
                  Add
                </button>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}

