import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'

const ProtectedRoute = ({ children, roles }) => {
  const { isAuthenticated, user } = useAuth()
  const location = useLocation()

  if (!isAuthenticated) return <Navigate to="/login" state={{ from: location }} replace />

  if (roles && !roles.some(r => user?.roles?.includes(r))) {
    return <Navigate to="/unauthorized" replace />
  }

  return children
}

export default ProtectedRoute
