import { useState, useEffect } from 'react'
import { toast } from 'react-toastify'
import { FiX } from 'react-icons/fi'
import Spinner from '../../components/common/Spinner'
import Pagination from '../../components/common/Pagination'
import { rentalRequestService } from '../../services'
import { formatDate, formatCurrency, getStatusBadgeClass } from '../../utils/helpers'

const CustomerRequests = () => {
  const [data, setData] = useState(null)
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)

  const load = (p = 0) => {
    setLoading(true)
    rentalRequestService.getMyRequests({ page: p, size: 10 })
      .then(res => { setData(res.data); setPage(p) })
      .catch(() => toast.error('Failed to load requests'))
      .finally(() => setLoading(false))
  }

  useEffect(() => { load() }, [])

  const handleCancel = async (id) => {
    if (!window.confirm('Cancel this request?')) return
    try { await rentalRequestService.cancel(id); toast.success('Request cancelled'); load(page) }
    catch (err) { toast.error(err.response?.data?.message || 'Failed') }
  }

  return (
    <div>
      <h5 className="fw-bold mb-4">My Rental Requests</h5>
      {loading ? <Spinner /> : (
        <div className="table-card">
          <div className="table-responsive">
            <table className="table table-hover mb-0 align-middle">
              <thead className="table-light">
                <tr><th>Asset</th><th>Provider</th><th>Dates</th><th>Days</th><th>Amount</th><th>Status</th><th>Note</th><th>Action</th></tr>
              </thead>
              <tbody>
                {data?.content?.map(r => (
                  <tr key={r.id}>
                    <td className="fw-semibold">{r.asset?.name}</td>
                    <td>{r.provider?.fullName}</td>
                    <td className="small">{formatDate(r.startDate)} – {formatDate(r.endDate)}</td>
                    <td>{r.rentalDays}d</td>
                    <td>{formatCurrency(r.totalAmount)}</td>
                    <td><span className={`badge badge-status ${getStatusBadgeClass(r.status)}`}>{r.status}</span></td>
                    <td className="small text-muted">{r.providerNote || '-'}</td>
                    <td>
                      {r.status === 'PENDING' && (
                        <button className="btn btn-sm btn-outline-danger" onClick={() => handleCancel(r.id)}>
                          <FiX className="me-1" />Cancel
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
                {data?.content?.length === 0 && (
                  <tr><td colSpan={8} className="text-center text-muted py-4">No requests found</td></tr>
                )}
              </tbody>
            </table>
          </div>
          <div className="p-3">
            <Pagination pageNo={page} totalPages={data?.totalPages || 0} onPageChange={load} />
          </div>
        </div>
      )}
    </div>
  )
}

export default CustomerRequests
