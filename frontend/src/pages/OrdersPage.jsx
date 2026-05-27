import { useEffect, useState } from 'react'
import { useAuth } from '../auth/useAuth'
import { apiFetch } from '../api/apiClient'

const ORDER_STATUSES = [
  'CREATED',
  'CONFIRMED',
  'PREPARING',
  'OUT_FOR_DELIVERY',
  'DELIVERED',
  'CANCELLED',
]

export default function OrdersPage() {
  const { auth } = useAuth()

  const [orders, setOrders] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [toast, setToast] = useState(null)

  useEffect(() => {
    let cancelled = false

    async function loadOrders() {
      setLoading(true)
      setError(null)
      try {
        const data = await apiFetch('/api/orders/history/me')
        if (cancelled) return
        setOrders(Array.isArray(data) ? data : [])
      } catch (err) {
        if (!cancelled) setError(err.message || 'Failed to load orders')
      } finally {
        if (!cancelled) setLoading(false)
      }
    }

    loadOrders()

    return () => {
      cancelled = true
    }
  }, [])

  const handleUpdateStatus = async (orderId, nextStatus) => {
    setToast(null)
    try {
      await apiFetch(`/api/orders/${orderId}/status`, {
        method: 'PUT',
        body: { status: nextStatus },
      })
      setToast({ kind: 'success', text: 'Order status updated.' })
      const data = await apiFetch('/api/orders/history/me')
      setOrders(Array.isArray(data) ? data : [])
    } catch (err) {
      setToast({ kind: 'error', text: err.message || 'Failed to update status' })
    }
  }

  return (
    <div className="page">
      <div className="page__header">
        <h1 className="page__title">Orders</h1>
        <p className="page__subtitle">Your order history.</p>
      </div>

      {toast ? (
        <div
          className={toast.kind === 'success' ? 'alert' : 'alert alert--error'}
        >
          {toast.text}
        </div>
      ) : null}

      {loading ? <div className="muted">Loading...</div> : null}
      {error ? <div className="alert alert--error">{error}</div> : null}

      {!loading && !error ? (
        <div className="card">
          <h2 className="section-title">History</h2>

          {orders.length === 0 ? (
            <div className="muted">No orders found.</div>
          ) : (
            <div className="orders-list">
              {orders.map((o) => (
                <div key={o.orderId} className="order-row">
                  <div className="order-row__main">
                    <div className="order-row__id">Order #{o.orderId}</div>
                    <div className="order-row__meta">
                      Total: ${o.totalAmount ?? 0}
                    </div>
                    <div className="order-row__status">
                      Status: <strong>{o.status}</strong>
                    </div>
                  </div>

                  {auth.role === 'ADMIN' ? (
                    <div className="order-row__admin">
                      <label className="field field--inline">
                        <span className="field__label">Update</span>
                        <select
                          className="input"
                          defaultValue={o.status}
                          onChange={(e) => {
                            handleUpdateStatus(o.orderId, e.target.value)
                          }}
                        >
                          {ORDER_STATUSES.map((s) => (
                            <option key={s} value={s}>
                              {s}
                            </option>
                          ))}
                        </select>
                      </label>
                    </div>
                  ) : null}
                </div>
              ))}
            </div>
          )}
        </div>
      ) : null}
    </div>
  )
}
