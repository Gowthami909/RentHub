import { useState, useEffect } from 'react'
import { toast } from 'react-toastify'
import { FiRotateCcw } from 'react-icons/fi'
import Spinner from '../../components/common/Spinner'
import Pagination from '../../components/common/Pagination'
import { rentalService } from '../../services'
import { formatDate, formatCurrency, getStatusBadgeClass } from '../../utils/helpers'

const CustomerRentals = () => {
  const [data, setData] = useState(null)
  const [page, setPage] = useState(0)
  const [status, setStatus] = useState('')
  const [loading, setLoading] = useState(true)

  const load = (p = 0, s = status) => {
    setLoading(true)
    rentalService.getMyRentals({ page: p, size: 10, status: s })
      .then(res => { setData(res.data); setPage(p) })
      .catch(() => toast.error('Failed to load rentals'))
      .finally(() => setLoading(false))
  }

  useEffect(() => { load() }, [])

  const handleReturn = async (id) => {
    const note = window.prompt('Return note (optional):')
    try { await rentalService.returnAsset(id, note); toast.success('Return initiated'); load(page) }
    catch (err) { toast.error(err.response?.data?.message || 'Failed') }
  }

  return (
    <div>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h5 className="fw-bold mb-0">My Rentals</h5>
        <select className="form-select form-select-sm w-auto" value={status}
          onChange={e => { setStatus(e.target.value); load(0, e.target.value) }}>
          <option value="">All Status</option>
          {['ACTIVE','RETURNED','COMPLETED','CANCELLED'].map(s => <option key={s} value={s}>{s}</option>)}
        </select>
      </div>

      {loading ? <Spinner /> : (
        <div className="table-card">
          <div className="table-responsive">
            <table className="table table-hover mb-0 align-middle">
              <thead className="table-light">
                <tr><th>Asset</th><th>Provider</th><th>Start</th><th>Due</th><th>Amount</th><th>Status</th><th>Action</th></tr>
              </thead>
              <tbody>
                {data?.content?.map(r => (
                  <tr key={r.id}>
                    <td className="fw-semibold">{r.asset?.name}</td>
                    <td>{r.provider?.fullName}</td>
                    <td className="small">{formatDate(r.startDate)}</td>
                    <td className="small">{formatDate(r.dueDate)}</td>
                    <td>{formatCurrency(r.rentalAmount)}</td>
                    <td><span className={`badge badge-status ${getStatusBadgeClass(r.status)}`}>{r.status}</span></td>
                    <td>
                      {r.status === 'ACTIVE' && (
                        <button className="btn btn-sm btn-outline-warning" onClick={() => handleReturn(r.id)}>
                          <FiRotateCcw className="me-1" />Return
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
                {data?.content?.length === 0 && (
                  <tr><td colSpan={7} className="text-center text-muted py-4">No rentals found</td></tr>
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

export default CustomerRentals
