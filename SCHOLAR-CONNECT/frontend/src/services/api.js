import axios from 'axios'
import { LANG_STORAGE_KEY } from '../i18n'

export const AUTH_STORAGE_KEY = 'scholar-demo-auth'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
  headers: { 'Content-Type': 'application/json' },
  timeout: 8000,
})

api.interceptors.request.use((config) => {
  try {
    const rawAuth = localStorage.getItem(AUTH_STORAGE_KEY)
    if (rawAuth) {
      const parsed = JSON.parse(rawAuth)
      if (parsed?.accessToken) {
        config.headers.Authorization = `Bearer ${parsed.accessToken}`
      }
    }
    const lang = localStorage.getItem(LANG_STORAGE_KEY) || 'en'
    config.headers['Accept-Language'] = lang
  } catch {
    // Ignore storage read errors
  }
  return config
})

export default api
