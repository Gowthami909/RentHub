import { useState, useEffect } from 'react'
import { toast } from 'react-toastify'
import { FiDollarSign } from 'react-icons/fi'
import Spinner from '../../components/common/Spinner'
import { paymentService } from '../../services'
import { useAuth } from '../../hooks/useAuth'
import { formatCurrency, formatDateTime } from '../../utils/helpers'

const ProviderPayments = () => {
  const { user } = useAuth()
  const [payments, setPayments] = useState([])
  const [loading, setLoading] = useState(true)
  const [payingFee, setPayingFee] = useState(false)

  useEffect(() => {
    // Provider sees their rental income via admin payments filtered by provider
    setLoading(false)
  }, [])

  const handlePayPlatformFee = async () => {
    const billingMonth = new Date().toISOString().substring(0, 7)
    setPayingFee(true)
    try {
      await paymentService.payPlatformFee(user?.providerId, billingMonth)
      toast.success(`Platform fee paid for ${billingMonth}`)
    } catch (err) {
      toast.error(err.response?.data?.message || 'Payment failed')
    } finally { setPayingFee(false) }
  }

  if (loading) return <Spinner />

  return (
    <div>
      <h5 className="fw-bold mb-4">Earnings & Payments</h5>
      <div className="row g-3 mb-4">
        <div className="col-md-6">
          <div className="stat-card">
            <div className="d-flex align-items-center justify-content-between">
              <div>
                <p className="text-muted small mb-1">Platform Subscription</p>
                <p className="text-muted small mb-2">Pay monthly fee to keep your listings active</p>
                <button className="btn btn-primary btn-sm" onClick={handlePayPlatformFee} disabled={payingFee}>
                  {payingFee ? <span className="spinner-border spinner-border-sm me-1" /> : <FiDollarSign className="me-1" />}
                  Pay ₹499 for {new Date().toISOString().substring(0, 7)}
                </button>
              </div>
              <div className="stat-icon bg-primary bg-opacity-10 text-primary">
                <FiDollarSign />
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default ProviderPayments
