import { useSelector, useDispatch } from 'react-redux'
import { selectCurrentUser, selectIsAuthenticated, logout } from '../redux/slices/authSlice'

export const useAuth = () => {
  const dispatch = useDispatch()
  const user = useSelector(selectCurrentUser)
  const isAuthenticated = useSelector(selectIsAuthenticated)

  const isAdmin = user?.roles?.includes('ROLE_ADMIN')
  const isProvider = user?.roles?.includes('ROLE_PROVIDER')
  const isCustomer = user?.roles?.includes('ROLE_CUSTOMER')

  const handleLogout = () => dispatch(logout())

  return { user, isAuthenticated, isAdmin, isProvider, isCustomer, handleLogout }
}
