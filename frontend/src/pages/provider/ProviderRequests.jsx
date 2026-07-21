import { useState, useEffect } from 'react'
import { toast } from 'react-toastify'
import { FiCheck, FiX } from 'react-icons/fi'
import Spinner from '../../components/common/Spinner'
import Pagination from '../../components/common/Pagination'
import { rentalRequestService } from '../../services'
import { formatDate, formatCurrency, getStatusBadgeClass } from '../../utils/helpers'

const ProviderRequests = () => {
  const [data, setData] = useState(null)
  const [page, setPage] = useState(0)
  const [status, setStatus] = useState('')
  const [loading, setLoading] = useState(true)

  const load = (p = 0, s = status) => {
    setLoading(true)
    rentalRequestService.getProviderRequests({ page: p, size: 10, status: s })
      .then(res => { setData(res.data); setPage(p) })
      .catch(() => toast.error('Failed to load requests'))
      .finally(() => setLoading(false))
  }

  useEffect(() => { load() }, [])

  const handleApprove = async (id) => {
    try { await rentalRequestService.approve(id); toast.success('Request approved'); load(page) }
    catch (err) { toast.error(err.response?.data?.message || 'Failed') }
  }

  const handleReject = async (id) => {
    const note = window.prompt('Reason for rejection (optional):')
    try { await rentalRequestService.reject(id, note); toast.success('Request rejected'); load(page) }
    catch (err) { toast.error(err.response?.data?.message || 'Failed') }
  }

  return (
    <div>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h5 className="fw-bold mb-0">Rental Requests</h5>
        <select className="form-select form-select-sm w-auto" value={status}
          onChange={e => { setStatus(e.target.value); load(0, e.target.value) }}>
          <option value="">All Status</option>
          {['PENDING','APPROVED','REJECTED','CANCELLED'].map(s => <option key={s} value={s}>{s}</option>)}
        </select>
      </div>

      {loading ? <Spinner /> : (
        <div className="table-card">
          <div className="table-responsive">
            <table className="table table-hover mb-0 align-middle">
              <thead className="table-light">
                <tr><th>Customer</th><th>Asset</th><th>Dates</th><th>Days</th><th>Amount</th><th>Status</th><th>Actions</th></tr>
              </thead>
              <tbody>
                {data?.content?.map(r => (
                  <tr key={r.id}>
                    <td>{r.customer?.fullName}</td>
                    <td className="fw-semibold">{r.asset?.name}</td>
                    <td className="small">{formatDate(r.startDate)} – {formatDate(r.endDate)}</td>
                    <td>{r.rentalDays}d</td>
                    <td>{formatCurrency(r.totalAmount)}</td>
                    <td><span className={`badge badge-status ${getStatusBadgeClass(r.status)}`}>{r.status}</span></td>
                    <td>
                      {r.status === 'PENDING' && (
                        <div className="d-flex gap-1">
                          <button className="btn btn-sm btn-success" onClick={() => handleApprove(r.id)}><FiCheck /></button>
                          <button className="btn btn-sm btn-danger" onClick={() => handleReject(r.id)}><FiX /></button>
                        </div>
                      )}
                    </td>
                  </tr>
                ))}
                {data?.content?.length === 0 && (
                  <tr><td colSpan={7} className="text-center text-muted py-4">No requests found</td></tr>
                )}
              </tbody>
            </table>
          </div>
          <div className="p-3">
            <Pagination pageNo={page} totalPages={data?.totalPages || 0} onPageChange={p => load(p)} />
          </div>
        </div>
      )}
    </div>
  )
}

export default ProviderRequests
