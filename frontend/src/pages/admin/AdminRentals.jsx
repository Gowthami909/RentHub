import { useState, useEffect } from 'react'
import { toast } from 'react-toastify'
import Spinner from '../../components/common/Spinner'
import Pagination from '../../components/common/Pagination'
import { rentalService } from '../../services'
import { formatDate, formatCurrency, getStatusBadgeClass } from '../../utils/helpers'

const AdminRentals = () => {
  const [data, setData] = useState(null)
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)

  const load = (p = 0) => {
    setLoading(true)
    rentalService.getAllRentals({ page: p, size: 10 })
      .then(res => { setData(res.data); setPage(p) })
      .catch(() => toast.error('Failed to load rentals'))
      .finally(() => setLoading(false))
  }

  useEffect(() => { load() }, [])

  if (loading) return <Spinner />

  return (
    <div>
      <h5 className="fw-bold mb-4">All Rentals</h5>
      <div className="table-card">
        <div className="table-responsive">
          <table className="table table-hover mb-0 align-middle">
            <thead className="table-light">
              <tr><th>#</th><th>Customer</th><th>Asset</th><th>Provider</th><th>Start</th><th>Due</th><th>Amount</th><th>Status</th></tr>
            </thead>
            <tbody>
              {data?.content?.map((r, i) => (
                <tr key={r.id}>
                  <td>{(page * 10) + i + 1}</td>
                  <td>{r.customer?.fullName}</td>
                  <td className="fw-semibold">{r.asset?.name}</td>
                  <td>{r.provider?.fullName}</td>
                  <td className="small">{formatDate(r.startDate)}</td>
                  <td className="small">{formatDate(r.dueDate)}</td>
                  <td>{formatCurrency(r.rentalAmount)}</td>
                  <td><span className={`badge badge-status ${getStatusBadgeClass(r.status)}`}>{r.status}</span></td>
                </tr>
              ))}
              {data?.content?.length === 0 && (
                <tr><td colSpan={8} className="text-center text-muted py-4">No rentals found</td></tr>
              )}
            </tbody>
          </table>
        </div>
        <div className="p-3">
          <Pagination pageNo={page} totalPages={data?.totalPages || 0} onPageChange={load} />
        </div>
      </div>
    </div>
  )
}

export default AdminRentals
