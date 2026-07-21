import { useState, useEffect } from 'react'
import { toast } from 'react-toastify'
import Spinner from '../../components/common/Spinner'
import Pagination from '../../components/common/Pagination'
import { paymentService } from '../../services'
import { formatCurrency, formatDateTime } from '../../utils/helpers'

const CustomerPayments = () => {
  const [data, setData] = useState(null)
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)

  const load = (p = 0) => {
    setLoading(true)
    paymentService.getMyPayments({ page: p, size: 10 })
      .then(res => { setData(res.data); setPage(p) })
      .catch(() => toast.error('Failed to load payments'))
      .finally(() => setLoading(false))
  }

  useEffect(() => { load() }, [])

  if (loading) return <Spinner />

  return (
    <div>
      <h5 className="fw-bold mb-4">My Payments</h5>
      <div className="table-card">
        <div className="table-responsive">
          <table className="table table-hover mb-0 align-middle">
            <thead className="table-light">
              <tr><th>Transaction ID</th><th>Rental Amount</th><th>Security Deposit</th><th>Platform Fee</th><th>Total</th><th>Method</th><th>Date</th></tr>
            </thead>
            <tbody>
              {data?.content?.map(p => (
                <tr key={p.id}>
                  <td className="small text-muted font-monospace">{p.transactionId?.substring(0, 16)}...</td>
                  <td>{formatCurrency(p.rentalAmount)}</td>
                  <td>{formatCurrency(p.securityDeposit)}</td>
                  <td>{formatCurrency(p.platformFee)}</td>
                  <td className="fw-semibold">{formatCurrency(p.totalAmount)}</td>
                  <td><span className="badge bg-secondary">{p.paymentMethod}</span></td>
                  <td className="small">{formatDateTime(p.createdAt)}</td>
                </tr>
              ))}
              {data?.content?.length === 0 && (
                <tr><td colSpan={7} className="text-center text-muted py-4">No payments found</td></tr>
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

export default CustomerPayments
