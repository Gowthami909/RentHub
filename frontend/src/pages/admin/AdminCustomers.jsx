import { useState, useEffect } from 'react'
import { toast } from 'react-toastify'
import { FiUserCheck, FiUserX } from 'react-icons/fi'
import Spinner from '../../components/common/Spinner'
import Pagination from '../../components/common/Pagination'
import ConfirmModal from '../../components/common/ConfirmModal'
import { adminService } from '../../services'
import { formatDate } from '../../utils/helpers'

const AdminCustomers = () => {
  const [data, setData] = useState(null)
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)
  const [confirm, setConfirm] = useState(null)

  const load = (p = 0) => {
    setLoading(true)
    adminService.getAllCustomers({ page: p, size: 10 })
      .then(res => { setData(res.data); setPage(p) })
      .catch(() => toast.error('Failed to load customers'))
      .finally(() => setLoading(false))
  }

  useEffect(() => { load() }, [])

  const handleToggle = async () => {
    try {
      if (confirm.active) await adminService.suspendUser(confirm.userId)
      else await adminService.activateUser(confirm.userId)
      toast.success(`User ${confirm.active ? 'suspended' : 'activated'}`)
      load(page)
    } catch { toast.error('Action failed') }
    finally { setConfirm(null) }
  }

  if (loading) return <Spinner />

  return (
    <div>
      <h5 className="fw-bold mb-4">Customers</h5>
      <div className="table-card">
        <div className="table-responsive">
          <table className="table table-hover mb-0 align-middle">
            <thead className="table-light">
              <tr><th>#</th><th>Name</th><th>Email</th><th>Phone</th><th>City</th><th>Status</th><th>Joined</th><th>Actions</th></tr>
            </thead>
            <tbody>
              {data?.content?.map((c, i) => (
                <tr key={c.id}>
                  <td>{(page * 10) + i + 1}</td>
                  <td>
                    <div className="d-flex align-items-center gap-2">
                      <img src={c.profilePicture || `https://ui-avatars.com/api/?name=${encodeURIComponent(c.fullName)}&size=32&background=16a34a&color=fff`}
                        alt="" style={{ width: 32, height: 32, borderRadius: '50%' }} />
                      {c.fullName}
                    </div>
                  </td>
                  <td>{c.email}</td>
                  <td>{c.phone}</td>
                  <td>{c.city || '-'}</td>
                  <td>
                    <span className={`badge ${c.active ? 'bg-success' : 'bg-danger'}`}>
                      {c.active ? 'Active' : 'Suspended'}
                    </span>
                  </td>
                  <td>{formatDate(c.createdAt)}</td>
                  <td>
                    <button
                      className={`btn btn-sm ${c.active ? 'btn-outline-danger' : 'btn-outline-success'}`}
                      onClick={() => setConfirm({ userId: c.userId, active: c.active, name: c.fullName })}>
                      {c.active ? <><FiUserX /> Suspend</> : <><FiUserCheck /> Activate</>}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        <div className="p-3">
          <Pagination pageNo={page} totalPages={data?.totalPages || 0} onPageChange={load} />
        </div>
      </div>
      <ConfirmModal show={!!confirm} title={confirm?.active ? 'Suspend User' : 'Activate User'}
        message={`Are you sure you want to ${confirm?.active ? 'suspend' : 'activate'} ${confirm?.name}?`}
        onConfirm={handleToggle} onCancel={() => setConfirm(null)} danger={confirm?.active} />
    </div>
  )
}

export default AdminCustomers
