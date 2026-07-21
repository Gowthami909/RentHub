import { useState, useEffect } from 'react'
import { FiUsers, FiBox, FiShoppingCart, FiDollarSign, FiTag, FiCheckCircle, FiClock, FiTrendingUp } from 'react-icons/fi'
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts'
import StatCard from '../../components/dashboard/StatCard'
import Spinner from '../../components/common/Spinner'
import { adminService } from '../../services'
import { formatCurrency } from '../../utils/helpers'

const AdminDashboard = () => {
  const [stats, setStats] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    adminService.getDashboard()
      .then(res => setStats(res.data))
      .catch(() => {})
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <Spinner />
  if (!stats) return <p className="text-muted">Failed to load dashboard.</p>

  const chartData = Object.entries(stats.monthlyRevenue || {}).map(([month, revenue]) => ({ month, revenue }))

  return (
    <div>
      <h5 className="fw-bold mb-4">Admin Dashboard</h5>

      <div className="row g-3 mb-4">
        <div className="col-6 col-md-3"><StatCard title="Total Providers" value={stats.totalProviders} icon={<FiUsers />} color="primary" /></div>
        <div className="col-6 col-md-3"><StatCard title="Total Customers" value={stats.totalCustomers} icon={<FiUsers />} color="success" /></div>
        <div className="col-6 col-md-3"><StatCard title="Total Assets" value={stats.totalAssets} icon={<FiBox />} color="warning" /></div>
        <div className="col-6 col-md-3"><StatCard title="Categories" value={stats.totalCategories} icon={<FiTag />} color="info" /></div>
        <div className="col-6 col-md-3"><StatCard title="Active Rentals" value={stats.activeRentals} icon={<FiShoppingCart />} color="primary" /></div>
        <div className="col-6 col-md-3"><StatCard title="Completed Rentals" value={stats.completedRentals} icon={<FiCheckCircle />} color="success" /></div>
        <div className="col-6 col-md-3"><StatCard title="Pending Requests" value={stats.pendingRequests} icon={<FiClock />} color="warning" /></div>
        <div className="col-6 col-md-3"><StatCard title="Active Subscriptions" value={stats.activeSubscriptions} icon={<FiTrendingUp />} color="info" /></div>
      </div>

      <div className="row g-3 mb-4">
        <div className="col-md-6">
          <div className="stat-card">
            <p className="text-muted small mb-1">Total Revenue</p>
            <h3 className="fw-bold text-success">{formatCurrency(stats.totalRevenue)}</h3>
          </div>
        </div>
        <div className="col-md-6">
          <div className="stat-card">
            <p className="text-muted small mb-1">Platform Revenue (10%)</p>
            <h3 className="fw-bold text-primary">{formatCurrency(stats.platformRevenue)}</h3>
          </div>
        </div>
      </div>

      {chartData.length > 0 && (
        <div className="table-card p-4">
          <h6 className="fw-semibold mb-3">Monthly Revenue</h6>
          <ResponsiveContainer width="100%" height={280}>
            <BarChart data={chartData}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="month" />
              <YAxis tickFormatter={v => `₹${v}`} />
              <Tooltip formatter={v => formatCurrency(v)} />
              <Bar dataKey="revenue" fill="#2563eb" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      )}
    </div>
  )
}

export default AdminDashboard
