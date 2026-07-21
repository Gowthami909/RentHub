import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { FiBell, FiMenu } from 'react-icons/fi'
import { useDispatch, useSelector } from 'react-redux'
import { selectUnreadCount, setUnreadCount } from '../redux/slices/notificationSlice'
import { notificationService } from '../services'

const Navbar = ({ onMenuClick }) => {
  const dispatch = useDispatch()
  const unreadCount = useSelector(selectUnreadCount)

  useEffect(() => {
    notificationService.getUnreadCount()
      .then(res => dispatch(setUnreadCount(res.data)))
      .catch(() => {})
  }, [dispatch])

  return (
    <div className="navbar-top justify-content-between">
      <button className="btn btn-sm btn-light d-md-none" onClick={onMenuClick}>
        <FiMenu />
      </button>
      <div className="ms-auto d-flex align-items-center gap-3">
        <Link to="/notifications" className="btn btn-sm btn-light position-relative">
          <FiBell />
          {unreadCount > 0 && (
            <span className="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger" style={{ fontSize: '0.65rem' }}>
              {unreadCount > 99 ? '99+' : unreadCount}
            </span>
          )}
        </Link>
      </div>
    </div>
  )
}

export default Navbar
