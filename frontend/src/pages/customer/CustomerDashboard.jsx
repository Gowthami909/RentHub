import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { FiShoppingCart, FiCheckCircle, FiClock, FiHeart } from 'react-icons/fi'
import StatCard from '../../components/dashboard/StatCard'
import Spinner from '../../components/common/Spinner'
import { rentalService, rentalRequestService, wishlistService } from '../../services'
import { useAuth } from '../../hooks/useAuth'

const CustomerDashboard = () => {
  const { user } = useAuth()
  const [stats, setStats] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    Promise.all([
      rentalService.getMyRentals({ page: 0, size: 1, status: 'ACTIVE' }),
      rentalService.getMyRentals({ page: 0, size: 1, status: 'COMPLETED' }),
      rentalRequestService.getMyRequests({ page: 0, size: 1, status: 'PENDING' }),
      wishlistService.getMyWishlist(),
    ]).then(([active, completed, pending, wishlist]) => {
      setStats({
        activeRentals: active.data.totalElements,
        completedRentals: completed.data.totalElements,
        pendingRequests: pending.data.totalElements,
        wishlistCount: wishlist.data.length,
      })
    }).catch(() => {}).finally(() => setLoading(false))
  }, [])

  if (loading) return <Spinner />

  return (
    <div>
      <h5 className="fw-bold mb-1">My Dashboard</h5>
      <p className="text-muted small mb-4">Welcome back, {user?.fullName}</p>

      <div className="row g-3 mb-4">
        <div className="col-6 col-md-3">
          <StatCard title="Active Rentals" value={stats?.activeRentals ?? 0} icon={<FiShoppingCart />} color="primary" />
        </div>
        <div className="col-6 col-md-3">
          <StatCard title="Completed" value={stats?.completedRentals ?? 0} icon={<FiCheckCircle />} color="success" />
        </div>
        <div className="col-6 col-md-3">
          <StatCard title="Pending Requests" value={stats?.pendingRequests ?? 0} icon={<FiClock />} color="warning" />
        </div>
        <div className="col-6 col-md-3">
          <StatCard title="Wishlist" value={stats?.wishlistCount ?? 0} icon={<FiHeart />} color="danger" />
        </div>
      </div>

      <div className="row g-3">
        <div className="col-md-6">
          <div className="stat-card text-center">
            <h6 className="fw-semibold mb-2">Browse Assets</h6>
            <p className="text-muted small mb-3">Find and rent assets from providers near you</p>
            <Link to="/assets" className="btn btn-primary btn-sm">Browse Now</Link>
          </div>
        </div>
        <div className="col-md-6">
          <div className="stat-card text-center">
            <h6 className="fw-semibold mb-2">My Wishlist</h6>
            <p className="text-muted small mb-3">View your saved assets</p>
            <Link to="/customer/wishlist" className="btn btn-outline-danger btn-sm">View Wishlist</Link>
          </div>
        </div>
      </div>
    </div>
  )
}

export default CustomerDashboard
