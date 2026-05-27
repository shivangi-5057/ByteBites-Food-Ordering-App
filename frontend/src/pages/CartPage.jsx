import { useCallback, useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { apiFetch } from '../api/apiClient'
import { useAuth } from '../auth/useAuth'
import { resolveUserId } from '../auth/resolveUserId'

export default function CartPage() {
  const navigate = useNavigate()
  const { auth, actions } = useAuth()

  const [cartItems, setCartItems] = useState([])
  const [menuDetails, setMenuDetails] = useState({})

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [toast, setToast] = useState(null)

  const [address, setAddress] = useState('')

  const loadCart = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const data = await apiFetch('/api/orders/cart')
      setCartItems(Array.isArray(data) ? data : [])
    } catch (err) {
      setError(err.message || 'Failed to load cart')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadCart()
  }, [loadCart])

  const uniqueMenuIds = useMemo(() => {
    return Array.from(new Set(cartItems.map((ci) => ci.menuItemId)))
  }, [cartItems])

  useEffect(() => {
    let cancelled = false

    async function loadMenuDetails() {
      if (uniqueMenuIds.length === 0) {
        setMenuDetails({})
        return
      }

      try {
        const pairs = await Promise.all(
          uniqueMenuIds.map(async (id) => {
            try {
              const item = await apiFetch(`/api/restaurants/menu/item/${id}`)
              return [id, item]
            } catch {
              return [id, null]
            }
          }),
        )

        if (cancelled) return
        const map = {}
        pairs.forEach(([id, item]) => {
          map[id] = item
        })
        setMenuDetails(map)
      } catch {
        // menu details are optional
      }
    }

    loadMenuDetails()
    return () => {
      cancelled = true
    }
  }, [uniqueMenuIds])

  const totalAmount = useMemo(() => {
    return cartItems.reduce(
      (sum, ci) => sum + (ci.priceAtTime || 0) * (ci.quantity || 0),
      0,
    )
  }, [cartItems])

  const handleRemove = async (cartItemId) => {
    setToast(null)
    try {
      await apiFetch(`/api/orders/cart/${cartItemId}`, { method: 'DELETE' })
      setCartItems((prev) => prev.filter((ci) => ci.cartItemId !== cartItemId))
      setToast({ kind: 'success', text: 'Item removed' })
    } catch (err) {
      setToast({ kind: 'error', text: err.message || 'Failed to remove item' })
    }
  }

  const handlePlaceOrder = async () => {
    setToast(null)

    if (!address.trim()) {
      setToast({ kind: 'error', text: 'Delivery address is required.' })
      return
    }

    const userId = await resolveUserId(auth, actions)

    if (!userId) {
      setToast({
        kind: 'error',
        text: 'Could not resolve your user id. Log out, run: docker compose build --no-cache user-service && docker compose up -d user-service, then log in again.',
      })
      return
    }

    try {
      await apiFetch('/api/orders/place', {
        method: 'POST',
        query: { userId, address },
      })

      setToast({ kind: 'success', text: 'Order placed successfully!' })
      navigate('/orders', { replace: true })
    } catch (err) {
      setToast({ kind: 'error', text: err.message || 'Failed to place order' })
    }
  }

  return (
    <div className="page">
      <div className="page__header page__header--row">
        <div>
          <h1 className="page__title">Cart</h1>
          <p className="page__subtitle">Review items before placing your order.</p>
        </div>
      </div>

      {loading ? <div className="muted">Loading...</div> : null}
      {error ? <div className="alert alert--error">{error}</div> : null}

      {toast ? (
        <div
          className={
            toast.kind === 'success' ? 'alert' : 'alert alert--error'
          }
        >
          {toast.text}
        </div>
      ) : null}

      <div className="grid grid--cart">
        <div className="card cart-card">
          <h2 className="section-title">Items</h2>

          {cartItems.length === 0 ? (
            <div className="muted">Your cart is empty.</div>
          ) : (
            <div className="cart-list">
              {cartItems.map((ci) => {
                const item = menuDetails[ci.menuItemId]
                return (
                  <div key={ci.cartItemId} className="cart-row">
                    <div className="cart-row__main">
                      <div className="cart-row__name">
                        {item?.name || `Item #${ci.menuItemId}`}
                      </div>
                      <div className="cart-row__meta">
                        Qty: {ci.quantity} &nbsp;|&nbsp; Unit: $
                        {ci.priceAtTime != null ? ci.priceAtTime : '—'}
                      </div>
                    </div>
                    <div className="cart-row__actions">
                      <div className="cart-row__price">
                        ${(ci.priceAtTime || 0) * (ci.quantity || 0)}
                      </div>
                      <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={() => handleRemove(ci.cartItemId)}
                      >
                        Remove
                      </button>
                    </div>
                  </div>
                )
              })}
            </div>
          )}

          {cartItems.length > 0 ? (
            <div className="cart-summary">
              <div className="cart-summary__line">
                <span>Total</span>
                <strong>${totalAmount}</strong>
              </div>
            </div>
          ) : null}
        </div>

        <div className="card checkout-card">
          <h2 className="section-title">Checkout</h2>

          <label className="field">
            <span className="field__label">Delivery address</span>
            <input
              className="input"
              value={address}
              onChange={(e) => setAddress(e.target.value)}
              placeholder="House no., street, city..."
            />
          </label>

          <button
            className="btn btn-primary"
            type="button"
            onClick={handlePlaceOrder}
            disabled={cartItems.length === 0}
          >
            Place Order
          </button>
        </div>
      </div>
    </div>
  )
}
