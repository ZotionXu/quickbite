import { useEffect, useState } from 'react'
import { api, money, type Order } from '../api'

export default function OrdersPage() {
  const [orders, setOrders] = useState<Order[] | null>(null)

  useEffect(() => {
    api.orders().then(setOrders)
  }, [])

  if (!orders) return null
  if (orders.length === 0) return <p className="muted">No orders yet.</p>

  return (
    <>
      {orders.map((o) => (
        <div key={o.id} className="card">
          <h3>Order #{o.id} <span className="muted">{new Date(o.created_at).toLocaleString()}</span></h3>
          <ul className="lines">
            {o.items.map((i) => (
              <li key={i.menu_item_id}>
                <span className="grow">{i.quantity} × {i.name}</span>
                <span className="price">{money(i.price * i.quantity)}</span>
              </li>
            ))}
          </ul>
          <p className="total">Total <strong>{money(o.total_price)}</strong></p>
        </div>
      ))}
    </>
  )
}
