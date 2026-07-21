import { useState, useEffect } from 'react'
import { FiBox, FiShoppingCart, FiCheckCircle, FiClock } from 'react-icons/fi'
import StatCard from '../../components/dashboard/StatCard'
import Spinner from '../../components/common/Spinner'
import { rentalService, rentalRequestService, assetService } from '../../services'
import { useAuth } from '../../hooks/useAuth'

const ProviderDashboard = () => {
  const { user } = useAuth()
  const [stats, setStats] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    Promise.all([
      assetService.getMyAssets({ page: 0, size: 1 }),
      rentalService.getProviderRentals({ page: 0, size: 1, status: 'ACTIVE' }),
      rentalService.getProviderRentals({ page: 0, size: 1, status: 'COMPLETED' }),
      rentalRequestService.getProviderRequests({ page: 0, size: 1, status: 'PENDING' }),
    ]).then(([assets, active, completed, pending]) => {
      setStats({
        totalAssets: assets.data.totalElements,
        activeRentals: active.data.totalElements,
        completedRentals: completed.data.totalElements,
        pendingRequests: pending.data.totalElements,
      })
    }).catch(() => {}).finally(() => setLoading(false))
  }, [])

  if (loading) return <Spinner />

  return (
    <div>
      <h5 className="fw-bold mb-1">Provider Dashboard</h5>
      <p className="text-muted small mb-4">Welcome back, {user?.fullName}</p>
      <div className="row g-3">
        <div className="col-6 col-md-3">
          <StatCard title="My Assets" value={stats?.totalAssets ?? 0} icon={<FiBox />} color="primary" />
        </div>
        <div className="col-6 col-md-3">
          <StatCard title="Active Rentals" value={stats?.activeRentals ?? 0} icon={<FiShoppingCart />} color="success" />
        </div>
        <div className="col-6 col-md-3">
          <StatCard title="Completed" value={stats?.completedRentals ?? 0} icon={<FiCheckCircle />} color="info" />
        </div>
        <div className="col-6 col-md-3">
          <StatCard title="Pending Requests" value={stats?.pendingRequests ?? 0} icon={<FiClock />} color="warning" />
        </div>
      </div>
    </div>
  )
}

export default ProviderDashboard
