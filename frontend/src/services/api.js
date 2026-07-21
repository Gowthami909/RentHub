import axios from 'axios'
import { store } from '../redux/store'
import { logout } from '../redux/slices/authSlice'

const api = axios.create({
  baseURL: '/api/v1',
  headers: { 'Content-Type': 'application/json' }
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('accessToken')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const original = error.config
    if (error.response?.status === 401 && !original._retry) {
      original._retry = true
      const refreshToken = localStorage.getItem('refreshToken')
      if (refreshToken) {
        try {
          const { data } = await axios.post('/api/v1/auth/refresh-token', null, {
            params: { refreshToken }
          })
          localStorage.setItem('accessToken', data.accessToken)
          original.headers.Authorization = `Bearer ${data.accessToken}`
          return api(original)
        } catch {
          store.dispatch(logout())
          window.location.href = '/login'
        }
      } else {
        store.dispatch(logout())
        window.location.href = '/login'
      }
    }
    return Promise.reject(error)
  }
)

export default api
