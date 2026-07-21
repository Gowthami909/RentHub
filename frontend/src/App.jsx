import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { ToastContainer } from 'react-toastify'

import ProtectedRoute from './routes/ProtectedRoute'
import DashboardLayout from './layouts/DashboardLayout'

// Auth pages
import Login from './pages/auth/Login'
import Register from './pages/auth/Register'

// Shared pages
import Profile from './pages/Profile'
import Notifications from './pages/Notifications'

// Asset pages
import AssetBrowse from './pages/assets/AssetBrowse'
import AssetDetail from './pages/assets/AssetDetail'

// Admin pages
import AdminDashboard from './pages/admin/AdminDashboard'
import AdminProviders from './pages/admin/AdminProviders'
import AdminCustomers from './pages/admin/AdminCustomers'
import AdminCategories from './pages/admin/AdminCategories'
import AdminRentals from './pages/admin/AdminRentals'
import AdminPayments from './pages/admin/AdminPayments'

// Provider pages
import ProviderDashboard from './pages/provider/ProviderDashboard'
import ProviderAssets from './pages/provider/ProviderAssets'
import AssetForm from './pages/provider/AssetForm'
import ProviderRequests from './pages/provider/ProviderRequests'
import ProviderRentals from './pages/provider/ProviderRentals'
import ProviderPayments from './pages/provider/ProviderPayments'

// Customer pages
import CustomerDashboard from './pages/customer/CustomerDashboard'
import CustomerRentals from './pages/customer/CustomerRentals'
import CustomerRequests from './pages/customer/CustomerRequests'
import CustomerWishlist from './pages/customer/CustomerWishlist'
import CustomerPayments from './pages/customer/CustomerPayments'

const ADMIN = ['ROLE_ADMIN']
const PROVIDER = ['ROLE_PROVIDER']
const CUSTOMER = ['ROLE_CUSTOMER']
const ALL = ['ROLE_ADMIN', 'ROLE_PROVIDER', 'ROLE_CUSTOMER']

const App = () => (
  <BrowserRouter>
    <ToastContainer position="top-right" autoClose={3000} hideProgressBar={false} newestOnTop closeOnClick pauseOnHover />
    <Routes>
      {/* Public */}
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/" element={<Navigate to="/login" replace />} />
      <Route path="/unauthorized" element={<div className="text-center py-5"><h3>403 - Access Denied</h3></div>} />

      {/* Protected layout */}
      <Route element={<ProtectedRoute roles={ALL}><DashboardLayout /></ProtectedRoute>}>

        {/* Shared */}
        <Route path="/profile" element={<Profile />} />
        <Route path="/notifications" element={<Notifications />} />
        <Route path="/assets" element={<AssetBrowse />} />
        <Route path="/assets/:id" element={<AssetDetail />} />

        {/* Admin */}
        <Route path="/admin/dashboard" element={<ProtectedRoute roles={ADMIN}><AdminDashboard /></ProtectedRoute>} />
        <Route path="/admin/providers" element={<ProtectedRoute roles={ADMIN}><AdminProviders /></ProtectedRoute>} />
        <Route path="/admin/customers" element={<ProtectedRoute roles={ADMIN}><AdminCustomers /></ProtectedRoute>} />
        <Route path="/admin/categories" element={<ProtectedRoute roles={ADMIN}><AdminCategories /></ProtectedRoute>} />
        <Route path="/admin/assets" element={<ProtectedRoute roles={ADMIN}><AssetBrowse /></ProtectedRoute>} />
        <Route path="/admin/rentals" element={<ProtectedRoute roles={ADMIN}><AdminRentals /></ProtectedRoute>} />
        <Route path="/admin/payments" element={<ProtectedRoute roles={ADMIN}><AdminPayments /></ProtectedRoute>} />

        {/* Provider */}
        <Route path="/provider/dashboard" element={<ProtectedRoute roles={PROVIDER}><ProviderDashboard /></ProtectedRoute>} />
        <Route path="/provider/assets" element={<ProtectedRoute roles={PROVIDER}><ProviderAssets /></ProtectedRoute>} />
        <Route path="/provider/assets/create" element={<ProtectedRoute roles={PROVIDER}><AssetForm /></ProtectedRoute>} />
        <Route path="/provider/assets/edit/:id" element={<ProtectedRoute roles={PROVIDER}><AssetForm /></ProtectedRoute>} />
        <Route path="/provider/requests" element={<ProtectedRoute roles={PROVIDER}><ProviderRequests /></ProtectedRoute>} />
        <Route path="/provider/rentals" element={<ProtectedRoute roles={PROVIDER}><ProviderRentals /></ProtectedRoute>} />
        <Route path="/provider/payments" element={<ProtectedRoute roles={PROVIDER}><ProviderPayments /></ProtectedRoute>} />

        {/* Customer */}
        <Route path="/customer/dashboard" element={<ProtectedRoute roles={CUSTOMER}><CustomerDashboard /></ProtectedRoute>} />
        <Route path="/customer/rentals" element={<ProtectedRoute roles={CUSTOMER}><CustomerRentals /></ProtectedRoute>} />
        <Route path="/customer/requests" element={<ProtectedRoute roles={CUSTOMER}><CustomerRequests /></ProtectedRoute>} />
        <Route path="/customer/wishlist" element={<ProtectedRoute roles={CUSTOMER}><CustomerWishlist /></ProtectedRoute>} />
        <Route path="/customer/payments" element={<ProtectedRoute roles={CUSTOMER}><CustomerPayments /></ProtectedRoute>} />
      </Route>

      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  </BrowserRouter>
)

export default App
