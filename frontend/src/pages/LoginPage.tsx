import { useState, type FormEvent } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../api'
import { useSession } from '../session'

export default function LoginPage() {
  const { refresh } = useSession()
  const navigate = useNavigate()
  const [mode, setMode] = useState<'login' | 'signup'>('login')
  const [form, setForm] = useState({ email: '', password: '', first_name: '', last_name: '' })
  const [error, setError] = useState('')

  const field = (name: keyof typeof form) => ({
    value: form[name],
    onChange: (e: React.ChangeEvent<HTMLInputElement>) => setForm({ ...form, [name]: e.target.value }),
  })

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setError('')
    try {
      if (mode === 'signup') await api.signUp(form)
      await api.login(form.email, form.password)
      await refresh()
      navigate('/')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Something went wrong')
    }
  }

  return (
    <form className="card narrow" onSubmit={submit}>
      <h2>{mode === 'login' ? 'Log in' : 'Create an account'}</h2>
      {mode === 'signup' && (
        <div className="row">
          <input placeholder="First name" required {...field('first_name')} />
          <input placeholder="Last name" required {...field('last_name')} />
        </div>
      )}
      <input type="email" placeholder="Email" required {...field('email')} />
      <input type="password" placeholder="Password (8+ characters)" required minLength={8} {...field('password')} />
      {error && <p className="error">{error}</p>}
      <button type="submit">{mode === 'login' ? 'Log in' : 'Sign up'}</button>
      <button type="button" className="link" onClick={() => setMode(mode === 'login' ? 'signup' : 'login')}>
        {mode === 'login' ? 'New here? Create an account' : 'Have an account? Log in'}
      </button>
    </form>
  )
}
