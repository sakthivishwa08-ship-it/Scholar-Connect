import { createContext, useContext, useState } from 'react'
import i18n, { LANG_STORAGE_KEY } from '../i18n'
import api, { AUTH_STORAGE_KEY } from '../services/api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(() => {
    try {
      const stored = localStorage.getItem(AUTH_STORAGE_KEY)
      if (!stored) return null
      const saved = JSON.parse(stored)
      if (saved?.preferredLanguage) {
        i18n.changeLanguage(saved.preferredLanguage)
      }
      return saved
    } catch {
      return null
    }
  })

  const persistSession = (session) => {
    localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(session))
    if (session?.preferredLanguage) {
      i18n.changeLanguage(session.preferredLanguage)
    }
    setAuth(session)
  }

  const login = (role, name, email = '', extra = {}) => {
    const lang = extra.preferredLanguage || localStorage.getItem(LANG_STORAGE_KEY) || i18n.language || 'en'
    const next = {
      role: (role || 'student').toLowerCase(),
      name: name || (role === 'admin' ? 'Administrator' : 'Student'),
      email,
      accessToken: extra.accessToken || null,
      preferredLanguage: lang,
      emailVerified: Boolean(extra.emailVerified),
      mode: extra.accessToken ? 'api' : 'demo',
    }
    persistSession(next)
    return next
  }

  const authenticateWithApi = async (email, password, fallbackRole = 'student', fallbackName = '') => {
    try {
      const { data } = await api.post('/auth/login', {
        email,
        password,
        expectedRole: fallbackRole ? fallbackRole.toUpperCase() : null,
      })
      const actualRole = (data.role || fallbackRole).toLowerCase()
      if (fallbackRole && actualRole !== fallbackRole.toLowerCase()) {
        throw new Error(`Please use the ${actualRole === 'admin' ? 'Admin' : 'Student'} Login portal for this account.`)
      }
      return login(
        actualRole,
        data.fullName || fallbackName,
        data.email || email,
        {
          accessToken: data.accessToken,
          preferredLanguage: data.preferredLanguage,
          emailVerified: data.emailVerified,
        },
      )
    } catch (error) {
      // If server responded with 401/400/403 or role mismatch, surface error directly instead of falling back
      if (error.response || !error.request) {
        throw error
      }
      // Backend offline: preserve existing demo login behaviour
      const savedAcc = JSON.parse(localStorage.getItem('scholar-demo-account') || 'null')
      return login(fallbackRole, fallbackRole === 'admin' ? 'Administrator' : (savedAcc?.name || fallbackName || 'Student'), email)
    }
  }

  const registerWithApi = async ({ fullName, email, password, mobileNumber, preferredLanguage }) => {
    const lang = preferredLanguage || i18n.language || 'en'
    try {
      const { data } = await api.post('/auth/register', {
        fullName,
        email,
        password,
        mobileNumber,
        preferredLanguage: lang,
      })
      return login('student', data.fullName, data.email, {
        accessToken: data.accessToken,
        preferredLanguage: data.preferredLanguage,
        emailVerified: data.emailVerified,
      })
    } catch (error) {
      if (error.response) {
        throw error
      }
      localStorage.setItem('scholar-demo-account', JSON.stringify({ name: fullName, email, preferredLanguage: lang }))
      return login('student', fullName, email, { preferredLanguage: lang })
    }
  }

  const registerAdminWithApi = async ({
    fullName,
    email,
    mobileNumber,
    username,
    password,
    confirmPassword,
    invitationCode,
    preferredLanguage,
  }) => {
    const lang = preferredLanguage || i18n.language || 'en'
    const { data } = await api.post('/auth/admin/register', {
      fullName,
      email,
      mobileNumber,
      username,
      password,
      confirmPassword,
      invitationCode,
      preferredLanguage: lang,
    })
    return login('admin', data.fullName, data.email, {
      accessToken: data.accessToken,
      preferredLanguage: data.preferredLanguage,
      emailVerified: data.emailVerified,
    })
  }

  const updateLanguagePreference = async (lang) => {
    await i18n.changeLanguage(lang)
    if (auth) {
      const updated = { ...auth, preferredLanguage: lang }
      localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(updated))
      setAuth(updated)
      if (auth.accessToken) {
        try {
          await api.put('/students/language', { preferredLanguage: lang })
        } catch {
          // Local preference remains persisted even if API call fails
        }
      }
    }
  }

  const logout = () => {
    if (auth?.accessToken) {
      api.post('/auth/logout').catch(() => {})
    }
    localStorage.removeItem(AUTH_STORAGE_KEY)
    setAuth(null)
  }

  return (
    <AuthContext.Provider value={{ auth, login, logout, authenticateWithApi, registerWithApi, registerAdminWithApi, updateLanguagePreference }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)
