import { createContext, useCallback, useContext, useEffect, useState, type ReactNode } from 'react'
import { api, type Cart, type Customer } from './api'

// Who is logged in, and their cart, shared by every page.
type Session = {
  user: Customer | null
  cart: Cart | null
  loading: boolean
  refresh: () => Promise<void>
  setCart: (cart: Cart) => void
  logout: () => Promise<void>
}

const SessionContext = createContext<Session | null>(null)

export function SessionProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<Customer | null>(null)
  const [cart, setCart] = useState<Cart | null>(null)
  const [loading, setLoading] = useState(true)

  const refresh = useCallback(async () => {
    try {
      const me = await api.me()
      setUser(me)
      setCart(await api.cart())
    } catch {
      setUser(null) // 401: not logged in
      setCart(null)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    refresh()
  }, [refresh])

  const logout = async () => {
    await api.logout()
    setUser(null)
    setCart(null)
  }

  return (
    <SessionContext.Provider value={{ user, cart, loading, refresh, setCart, logout }}>
      {children}
    </SessionContext.Provider>
  )
}

export function useSession() {
  const s = useContext(SessionContext)
  if (!s) throw new Error('useSession must be used inside SessionProvider')
  return s
}
