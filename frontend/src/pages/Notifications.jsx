import { useState, useEffect } from 'react'
import { useDispatch } from 'react-redux'
import { toast } from 'react-toastify'
import { FiBell, FiCheckCircle } from 'react-icons/fi'
import Spinner from '../components/common/Spinner'
import Pagination from '../components/common/Pagination'
import { notificationService } from '../services'
import { clearUnread } from '../redux/slices/notificationSlice'
import { formatDateTime } from '../utils/helpers'

const Notifications = () => {
  const dispatch = useDispatch()
  const [data, setData] = useState(null)
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)

  const load = (p = 0) => {
    setLoading(true)
    notificationService.getMyNotifications({ page: p, size: 15 })
      .then(res => { setData(res.data); setPage(p) })
      .catch(() => toast.error('Failed to load notifications'))
      .finally(() => setLoading(false))
  }

  useEffect(() => { load() }, [])

  const handleMarkAll = async () => {
    try {
      await notificationService.markAllAsRead()
      dispatch(clearUnread())
      load(page)
    } catch { toast.error('Failed') }
  }

  if (loading) return <Spinner />

  return (
    <div>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h5 className="fw-bold mb-0">Notifications</h5>
        <button className="btn btn-sm btn-outline-primary" onClick={handleMarkAll}>
          <FiCheckCircle className="me-1" />Mark All Read
        </button>
      </div>

      <div className="card border-0 shadow-sm">
        {data?.content?.length === 0 && (
          <div className="text-center py-5 text-muted">
            <FiBell size={40} className="mb-3 opacity-25" />
            <p>No notifications yet</p>
          </div>
        )}
        {data?.content?.map(n => (
          <div key={n.id} className={`p-3 border-bottom d-flex gap-3 ${!n.read ? 'bg-primary bg-opacity-5' : ''}`}>
            <div className={`stat-icon flex-shrink-0 ${!n.read ? 'bg-primary bg-opacity-10 text-primary' : 'bg-light text-secondary'}`}
              style={{ width: 40, height: 40, fontSize: '1rem' }}>
              <FiBell />
            </div>
            <div className="flex-grow-1">
              <p className={`mb-1 small ${!n.read ? 'fw-semibold' : ''}`}>{n.title}</p>
              <p className="text-muted small mb-1">{n.message}</p>
              <p className="text-muted" style={{ fontSize: '0.72rem' }}>{formatDateTime(n.createdAt)}</p>
            </div>
            {!n.read && <span className="badge bg-primary rounded-pill align-self-start" style={{ fontSize: '0.6rem' }}>NEW</span>}
          </div>
        ))}
        <div className="p-3">
          <Pagination pageNo={page} totalPages={data?.totalPages || 0} onPageChange={load} />
        </div>
      </div>
    </div>
  )
}

export default Notifications
