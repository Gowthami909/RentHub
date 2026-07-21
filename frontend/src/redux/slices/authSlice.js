import { createSlice } from '@reduxjs/toolkit'
import { jwtDecode } from 'jwt-decode'

const getInitialState = () => {
  try {
    const token = localStorage.getItem('accessToken')
    const user = JSON.parse(localStorage.getItem('user') || 'null')
    if (token && user) {
      const decoded = jwtDecode(token)
      if (decoded.exp * 1000 > Date.now()) return { token, user, isAuthenticated: true }
    }
  } catch {}
  return { token: null, user: null, isAuthenticated: false }
}

const authSlice = createSlice({
  name: 'auth',
  initialState: getInitialState(),
  reducers: {
    setCredentials: (state, action) => {
      const { accessToken, refreshToken, ...user } = action.payload
      state.token = accessToken
      state.user = user
      state.isAuthenticated = true
      localStorage.setItem('accessToken', accessToken)
      localStorage.setItem('refreshToken', refreshToken)
      localStorage.setItem('user', JSON.stringify(user))
    },
    logout: (state) => {
      state.token = null
      state.user = null
      state.isAuthenticated = false
      localStorage.removeItem('accessToken')
      localStorage.removeItem('refreshToken')
      localStorage.removeItem('user')
    },
    updateUser: (state, action) => {
      state.user = { ...state.user, ...action.payload }
      localStorage.setItem('user', JSON.stringify(state.user))
    }
  }
})

export const { setCredentials, logout, updateUser } = authSlice.actions
export const selectCurrentUser = (state) => state.auth.user
export const selectIsAuthenticated = (state) => state.auth.isAuthenticated
export const selectToken = (state) => state.auth.token
export default authSlice.reducer
