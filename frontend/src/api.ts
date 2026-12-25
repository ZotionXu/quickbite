// Types match the JSON the Spring Boot API returns (snake_case).

export type MenuItem = { id: number; name: string; description: string; price: number; image_url: string }
export type Restaurant = {
  id: number; name: string; address: string; phone: string; image_url: string; menu_items: MenuItem[]
}
export type Customer = { id: number; email: string; first_name: string; last_name: string }
export type CartLine = {
  menu_item_id: number; restaurant_id: number; name: string; price: number; quantity: number; line_total: number
}
export type Cart = { items: CartLine[]; total_price: number }
export type Order = {
  id: number; total_price: number; created_at: string
  items: { menu_item_id: number; name: string; price: number; quantity: number }[]
}

export class ApiError extends Error {
  constructor(public status: number, message: string) {
    super(message)
  }
}

// Every call goes to /api on the same origin, so the browser sends the session cookie by itself.
async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const res = await fetch(`/api${path}`, { credentials: 'same-origin', ...init })
  if (!res.ok) {
    let message = res.statusText
    try {
      const body = await res.json()
      message = body.detail ?? message
    } catch {
      /* no JSON body */
    }
    throw new ApiError(res.status, message)
  }
  const text = await res.text()
  return (text ? JSON.parse(text) : undefined) as T
}

const json = (method: string, body: unknown): RequestInit => ({
  method,
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify(body),
})

export const api = {
  restaurants: (q = '') => request<Restaurant[]>(`/restaurants${q ? `?q=${encodeURIComponent(q)}` : ''}`),

  signUp: (body: { email: string; password: string; first_name: string; last_name: string }) =>
    request<Customer>('/auth/signup', json('POST', body)),
  login: (email: string, password: string) =>
    request<void>('/auth/login', { method: 'POST', body: new URLSearchParams({ email, password }) }),
  logout: () => request<void>('/auth/logout', { method: 'POST' }),
  me: () => request<Customer>('/auth/me'),

  cart: () => request<Cart>('/cart'),
  addToCart: (menuItemId: number, quantity = 1) =>
    request<Cart>('/cart/items', json('POST', { menu_item_id: menuItemId, quantity })),
  setQuantity: (menuItemId: number, quantity: number) =>
    request<Cart>(`/cart/items/${menuItemId}`, json('PATCH', { quantity })),
  checkout: () => request<Order>('/cart/checkout', { method: 'POST' }),
  orders: () => request<Order[]>('/orders'),
}

export const money = (n: number) => `$${n.toFixed(2)}`
