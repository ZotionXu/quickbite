import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api, money } from '../api'
import { useSession } from '../session'

export default function CartPage() {
  const { cart, setCart } = useSession()
  const navigate = useNavigate()
  const [placing, setPlacing] = useState(false)
  const [error, setError] = useState('')

  if (!cart) return null
  if (cart.items.length === 0) return <p className="muted">Your cart is empty.</p>

  const change = async (menuItemId: number, quantity: number) => setCart(await api.setQuantity(menuItemId, quantity))

  const checkout = async () => {
    setPlacing(true) // disable the button so a double click doesn't send two checkouts
    setError('')
    try {
      await api.checkout()
      setCart(await api.cart())
      navigate('/orders')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Checkout failed')
    } finally {
      setPlacing(false)
    }
  }

  return (
    <div className="card">
      <h2>Your cart</h2>
      <ul className="lines">
        {cart.items.map((l) => (
          <li key={l.menu_item_id}>
            <span className="grow">{l.name}</span>
            <button onClick={() => change(l.menu_item_id, l.quantity - 1)}>−</button>
            <span className="qty">{l.quantity}</span>
            <button onClick={() => change(l.menu_item_id, l.quantity + 1)}>+</button>
            <span className="price">{money(l.line_total)}</span>
          </li>
        ))}
      </ul>
      <p className="total">Total <strong>{money(cart.total_price)}</strong></p>
      {error && <p className="error">{error}</p>}
      <button className="primary" disabled={placing} onClick={checkout}>
        {placing ? 'Placing order…' : 'Place order'}
      </button>
    </div>
  )
}
