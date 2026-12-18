import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
  headers: { 'Content-Type': 'application/json' },
})

api.interceptors.request.use(config => {
  const stored = localStorage.getItem('scholar-demo-auth')
  const auth = stored ? JSON.parse(stored) : null
  if (auth?.email) config.headers['X-Demo-Email'] = auth.email
  return config
})

export default api
