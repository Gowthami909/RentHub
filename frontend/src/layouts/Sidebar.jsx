import { NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import {
  FiHome, FiBox, FiList, FiUsers, FiShoppingCart,
  FiHeart, FiBell, FiLogOut, FiSettings, FiDollarSign,
  FiBarChart2, FiTag
} from 'react-icons/fi'

const adminLinks = [
  { to: '/admin/dashboard', icon: <FiHome />, label: 'Dashboard' },
  { to: '/admin/providers', icon: <FiUsers />, label: 'Providers' },
  { to: '/admin/customers', icon: <FiUsers />, label: 'Customers' },
  { to: '/admin/categories', icon: <FiTag />, label: 'Categories' },
  { to: '/admin/assets', icon: <FiBox />, label: 'Assets' },
  { to: '/admin/rentals', icon: <FiList />, label: 'Rentals' },
  { to: '/admin/payments', icon: <FiDollarSign />, label: 'Payments' },
]

const providerLinks = [
  { to: '/provider/dashboard', icon: <FiHome />, label: 'Dashboard' },
  { to: '/provider/assets', icon: <FiBox />, label: 'My Assets' },
  { to: '/provider/requests', icon: <FiList />, label: 'Rental Requests' },
  { to: '/provider/rentals', icon: <FiShoppingCart />, label: 'Rentals' },
  { to: '/provider/payments', icon: <FiDollarSign />, label: 'Earnings' },
]

const customerLinks = [
  { to: '/customer/dashboard', icon: <FiHome />, label: 'Dashboard' },
  { to: '/assets', icon: <FiBox />, label: 'Browse Assets' },
  { to: '/customer/rentals', icon: <FiShoppingCart />, label: 'My Rentals' },
  { to: '/customer/requests', icon: <FiList />, label: 'My Requests' },
  { to: '/customer/wishlist', icon: <FiHeart />, label: 'Wishlist' },
  { to: '/customer/payments', icon: <FiDollarSign />, label: 'Payments' },
]

const Sidebar = ({ open, onClose }) => {
  const { isAdmin, isProvider, isCustomer, handleLogout, user } = useAuth()
  const navigate = useNavigate()

  const links = isAdmin ? adminLinks : isProvider ? providerLinks : customerLinks
  const dashboardPath = isAdmin ? '/admin/dashboard' : isProvider ? '/provider/dashboard' : '/customer/dashboard'

  const doLogout = () => { handleLogout(); navigate('/login') }

  return (
    <div className={`sidebar ${open ? 'open' : ''}`}>
      <div className="p-3 border-bottom border-secondary">
        <div className="d-flex align-items-center gap-2 text-white">
          <FiBox size={24} className="text-primary" />
          <span className="fw-bold">RentalMS</span>
        </div>
      </div>

      <div className="p-3 border-bottom border-secondary">
        <div className="d-flex align-items-center gap-2">
          <img
            src={user?.profilePicture || `https://ui-avatars.com/api/?name=${encodeURIComponent(user?.fullName || 'U')}&background=2563eb&color=fff`}
            alt="avatar" className="avatar"
          />
          <div>
            <p className="text-white small fw-semibold mb-0">{user?.fullName}</p>
            <p className="text-secondary" style={{ fontSize: '0.75rem' }}>
              {isAdmin ? 'Admin' : isProvider ? 'Provider' : 'Customer'}
            </p>
          </div>
        </div>
      </div>

      <nav className="py-2 flex-grow-1">
        {links.map(({ to, icon, label }) => (
          <NavLink key={to} to={to} className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`} onClick={onClose}>
            {icon} <span>{label}</span>
          </NavLink>
        ))}
      </nav>

      <div className="p-2 border-top border-secondary">
        <NavLink to="/profile" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`} onClick={onClose}>
          <FiSettings /> <span>Profile</span>
        </NavLink>
        <NavLink to="/notifications" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`} onClick={onClose}>
          <FiBell /> <span>Notifications</span>
        </NavLink>
        <button className="sidebar-link w-100 border-0 bg-transparent text-start" onClick={doLogout}>
          <FiLogOut /> <span>Logout</span>
        </button>
      </div>
    </div>
  )
}

export default Sidebar
