import { useState, useEffect } from 'react'
import { toast } from 'react-toastify'
import Spinner from '../../components/common/Spinner'
import Pagination from '../../components/common/Pagination'
import { paymentService } from '../../services'
import { formatCurrency, formatDateTime } from '../../utils/helpers'

const AdminPayments = () => {
  const [data, setData] = useState(null)
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)

  const load = (p = 0) => {
    setLoading(true)
    paymentService.getAllPayments({ page: p, size: 10 })
      .then(res => { setData(res.data); setPage(p) })
      .catch(() => toast.error('Failed to load payments'))
      .finally(() => setLoading(false))
  }

  useEffect(() => { load() }, [])

  if (loading) return <Spinner />

  return (
    <div>
      <h5 className="fw-bold mb-4">All Payments</h5>
      <div className="table-card">
        <div className="table-responsive">
          <table className="table table-hover mb-0 align-middle">
            <thead className="table-light">
              <tr><th>#</th><th>Transaction ID</th><th>Rental</th><th>Security</th><th>Platform Fee</th><th>Total</th><th>Method</th><th>Status</th><th>Date</th></tr>
            </thead>
            <tbody>
              {data?.content?.map((p, i) => (
                <tr key={p.id}>
                  <td>{(page * 10) + i + 1}</td>
                  <td className="small font-monospace text-muted">{p.transactionId?.substring(0, 12)}...</td>
                  <td>{formatCurrency(p.rentalAmount)}</td>
                  <td>{formatCurrency(p.securityDeposit)}</td>
                  <td>{formatCurrency(p.platformFee)}</td>
                  <td className="fw-semibold">{formatCurrency(p.totalAmount)}</td>
                  <td><span className="badge bg-secondary">{p.paymentMethod}</span></td>
                  <td><span className={`badge ${p.status === 'COMPLETED' ? 'bg-success' : 'bg-warning text-dark'}`}>{p.status}</span></td>
                  <td className="small">{formatDateTime(p.createdAt)}</td>
                </tr>
              ))}
              {data?.content?.length === 0 && (
                <tr><td colSpan={9} className="text-center text-muted py-4">No payments found</td></tr>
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

export default AdminPayments
