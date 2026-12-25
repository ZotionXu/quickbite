import { Link, Navigate, Route, Routes } from 'react-router-dom'
import { useSession } from './session'
import RestaurantsPage from './pages/RestaurantsPage'
import LoginPage from './pages/LoginPage'
import CartPage from './pages/CartPage'
import OrdersPage from './pages/OrdersPage'

export default function App() {
  const { user, cart, logout } = useSession()
  const count = cart?.items.reduce((sum, l) => sum + l.quantity, 0) ?? 0

  return (
    <>
      <header className="topbar">
        <Link to="/" className="logo">QuickBite</Link>
        <nav>
          {user ? (
            <>
              <Link to="/orders">Orders</Link>
              <Link to="/cart" className="cart-link">Cart{count > 0 && <span className="badge">{count}</span>}</Link>
              <span className="muted">Hi, {user.first_name}</span>
              <button className="link" onClick={logout}>Log out</button>
            </>
          ) : (
            <Link to="/login">Log in</Link>
          )}
        </nav>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<RestaurantsPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/cart" element={<RequireLogin><CartPage /></RequireLogin>} />
          <Route path="/orders" element={<RequireLogin><OrdersPage /></RequireLogin>} />
          <Route path="*" element={<Navigate to="/" />} />
        </Routes>
      </main>
    </>
  )
}

function RequireLogin({ children }: { children: React.ReactNode }) {
  const { user, loading } = useSession()
  if (loading) return null
  return user ? <>{children}</> : <Navigate to="/login" />
}
