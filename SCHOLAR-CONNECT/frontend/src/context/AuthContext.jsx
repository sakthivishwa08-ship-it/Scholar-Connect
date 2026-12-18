import { createContext, useContext, useState } from 'react'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(() => {
    const stored = localStorage.getItem('scholar-demo-auth')
    if (!stored) return null
    const saved = JSON.parse(stored)
    if (saved.role === 'student' && (!saved.name || /aarav|sharma/i.test(saved.name))) {
      const cleaned = { ...saved, name: 'Student' }
      localStorage.setItem('scholar-demo-auth', JSON.stringify(cleaned))
      return cleaned
    }
    return saved
  })

  const login = (role, name, email = '') => {
    const next = { role, name: name || (role === 'admin' ? 'Administrator' : 'Student'), email }
    localStorage.setItem('scholar-demo-auth', JSON.stringify(next))
    setAuth(next)
  }

  const logout = () => {
    localStorage.removeItem('scholar-demo-auth')
    setAuth(null)
  }

  return <AuthContext.Provider value={{ auth, login, logout }}>{children}</AuthContext.Provider>
}

export const useAuth = () => useContext(AuthContext)
