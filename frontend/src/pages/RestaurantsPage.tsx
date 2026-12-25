import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api, money, type Restaurant } from '../api'
import { useSession } from '../session'

export default function RestaurantsPage() {
  const { user, setCart } = useSession()
  const navigate = useNavigate()
  const [query, setQuery] = useState('')
  const [restaurants, setRestaurants] = useState<Restaurant[]>([])
  const [error, setError] = useState('')

  // Search 300 ms after the user stops typing, not on every key.
  useEffect(() => {
    const timer = setTimeout(() => {
      api.restaurants(query).then(setRestaurants).catch((e) => setError(e.message))
    }, 300)
    return () => clearTimeout(timer)
  }, [query])

  const add = async (menuItemId: number) => {
    if (!user) return navigate('/login')
    setCart(await api.addToCart(menuItemId))
  }

  return (
    <>
      <input
        className="search"
        placeholder="Search restaurants or dishes"
        value={query}
        onChange={(e) => setQuery(e.target.value)}
      />
      {error && <p className="error">{error}</p>}
      {restaurants.length === 0 && <p className="muted">No matches.</p>}
      {restaurants.map((r) => (
        <section key={r.id} className="restaurant">
          <img src={r.image_url} alt="" className="cover" />
          <div>
            <h2>{r.name}</h2>
            <p className="muted">{r.address} · {r.phone}</p>
            <ul className="menu">
              {r.menu_items.map((m) => (
                <li key={m.id}>
                  <img src={m.image_url} alt="" />
                  <div className="grow">
                    <strong>{m.name}</strong>
                    <p className="muted">{m.description}</p>
                  </div>
                  <span>{money(m.price)}</span>
                  <button onClick={() => add(m.id)}>Add</button>
                </li>
              ))}
            </ul>
          </div>
        </section>
      ))}
    </>
  )
}
