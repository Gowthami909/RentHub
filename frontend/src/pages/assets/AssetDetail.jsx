import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { toast } from 'react-toastify'
import { FiMapPin, FiStar, FiHeart, FiCalendar, FiShield } from 'react-icons/fi'
import Spinner from '../../components/common/Spinner'
import Pagination from '../../components/common/Pagination'
import { assetService, feedbackService, rentalRequestService, wishlistService } from '../../services'
import { formatCurrency, formatDate, renderStars } from '../../utils/helpers'
import { useAuth } from '../../hooks/useAuth'

const AssetDetail = () => {
  const { id } = useParams()
  const navigate = useNavigate()
  const { isCustomer, isAuthenticated } = useAuth()

  const [asset, setAsset] = useState(null)
  const [reviews, setReviews] = useState(null)
  const [reviewPage, setReviewPage] = useState(0)
  const [isWishlisted, setIsWishlisted] = useState(false)
  const [loading, setLoading] = useState(true)
  const [activeImg, setActiveImg] = useState(0)
  const [showRentForm, setShowRentForm] = useState(false)
  const [rentForm, setRentForm] = useState({ startDate: '', endDate: '', customerNote: '' })
  const [renting, setRenting] = useState(false)

  useEffect(() => {
    Promise.all([
      assetService.getById(id),
      feedbackService.getByAsset(id, { page: 0, size: 5 }),
      isCustomer ? wishlistService.isWishlisted(id) : Promise.resolve({ data: false })
    ]).then(([assetRes, reviewRes, wishRes]) => {
      setAsset(assetRes.data)
      setReviews(reviewRes.data)
      setIsWishlisted(wishRes.data)
    }).catch(() => toast.error('Failed to load asset'))
      .finally(() => setLoading(false))
  }, [id, isCustomer])

  const loadReviews = (p) => {
    feedbackService.getByAsset(id, { page: p, size: 5 })
      .then(res => { setReviews(res.data); setReviewPage(p) })
  }

  const handleWishlist = async () => {
    if (!isCustomer) { toast.info('Login as customer'); return }
    try {
      if (isWishlisted) { await wishlistService.remove(id); setIsWishlisted(false); toast.success('Removed from wishlist') }
      else { await wishlistService.add(id); setIsWishlisted(true); toast.success('Added to wishlist') }
    } catch (err) { toast.error(err.response?.data?.message || 'Failed') }
  }

  const handleRent = async (e) => {
    e.preventDefault()
    if (!isAuthenticated) { navigate('/login'); return }
    setRenting(true)
    try {
      await rentalRequestService.create({ assetId: Number(id), ...rentForm })
      toast.success('Rental request sent!')
      setShowRentForm(false)
    } catch (err) {
      toast.error(err.response?.data?.message || 'Request failed')
    } finally { setRenting(false) }
  }

  if (loading) return <Spinner />
  if (!asset) return <p className="text-muted">Asset not found.</p>

  const images = asset.imageUrls?.length > 0 ? asset.imageUrls : ['https://via.placeholder.com/600x400?text=No+Image']

  return (
    <div className="row g-4">
      <div className="col-md-7">
        <div className="card border-0 shadow-sm overflow-hidden">
          <img src={images[activeImg]} alt={asset.name}
            onError={e => { e.target.src = 'https://via.placeholder.com/600x400?text=No+Image' }}
            style={{ width: '100%', height: 380, objectFit: 'cover' }} />
          {images.length > 1 && (
            <div className="d-flex gap-2 p-2 overflow-auto">
              {images.map((img, i) => (
                <img key={i} src={img} alt="" onClick={() => setActiveImg(i)}
                  style={{ width: 72, height: 56, objectFit: 'cover', borderRadius: 6, cursor: 'pointer',
                    border: i === activeImg ? '2px solid #2563eb' : '2px solid transparent' }} />
              ))}
            </div>
          )}
        </div>

        <div className="card border-0 shadow-sm mt-3 p-4">
          <h6 className="fw-semibold mb-3">Reviews ({asset.totalReviews})</h6>
          {reviews?.content?.length === 0 && <p className="text-muted small">No reviews yet.</p>}
          {reviews?.content?.map(r => (
            <div key={r.id} className="border-bottom pb-3 mb-3">
              <div className="d-flex align-items-center gap-2 mb-1">
                <img src={r.customerProfilePicture || `https://ui-avatars.com/api/?name=${encodeURIComponent(r.customerName)}&size=32&background=2563eb&color=fff`}
                  alt="" style={{ width: 32, height: 32, borderRadius: '50%' }} />
                <div>
                  <p className="fw-semibold small mb-0">{r.customerName}</p>
                  <span className="text-warning small">{renderStars(r.rating)}</span>
                </div>
                <span className="ms-auto text-muted small">{formatDate(r.createdAt)}</span>
              </div>
              {r.review && <p className="text-muted small mb-0">{r.review}</p>}
            </div>
          ))}
          <Pagination pageNo={reviewPage} totalPages={reviews?.totalPages || 0} onPageChange={loadReviews} />
        </div>
      </div>

      <div className="col-md-5">
        <div className="card border-0 shadow-sm p-4 mb-3">
          <div className="d-flex justify-content-between align-items-start mb-2">
            <span className="badge bg-primary bg-opacity-10 text-primary">{asset.category?.name}</span>
            <button className={`btn btn-sm ${isWishlisted ? 'btn-danger' : 'btn-outline-danger'}`} onClick={handleWishlist}>
              <FiHeart fill={isWishlisted ? 'white' : 'none'} />
            </button>
          </div>
          <h4 className="fw-bold mb-1">{asset.name}</h4>
          <div className="d-flex align-items-center gap-2 mb-3">
            <span className="text-warning">{renderStars(asset.averageRating)}</span>
            <span className="text-muted small">({asset.totalReviews} reviews)</span>
          </div>
          <p className="text-muted small d-flex align-items-center gap-1 mb-3">
            <FiMapPin size={14} /> {asset.location}
          </p>
          <p className="text-muted small mb-3">{asset.description}</p>

          <div className="row g-2 mb-3">
            <div className="col-6">
              <div className="bg-light rounded p-2 text-center">
                <p className="text-muted small mb-0">Price/Day</p>
                <p className="fw-bold text-primary mb-0">{formatCurrency(asset.pricePerDay)}</p>
              </div>
            </div>
            <div className="col-6">
              <div className="bg-light rounded p-2 text-center">
                <p className="text-muted small mb-0">Security Deposit</p>
                <p className="fw-bold mb-0">{formatCurrency(asset.securityDeposit)}</p>
              </div>
            </div>
          </div>

          <div className="d-flex gap-2 mb-2">
            <span className="badge bg-secondary">{asset.condition}</span>
            <span className={`badge ${asset.available ? 'bg-success' : 'bg-danger'}`}>
              {asset.available ? 'Available' : 'Unavailable'}
            </span>
          </div>

          {asset.available && isCustomer && (
            <button className="btn btn-primary w-100 mt-3" onClick={() => setShowRentForm(!showRentForm)}>
              <FiCalendar className="me-2" />Request Rental
            </button>
          )}
        </div>

        {showRentForm && (
          <div className="card border-0 shadow-sm p-4">
            <h6 className="fw-semibold mb-3">Rental Request</h6>
            <form onSubmit={handleRent}>
              <div className="mb-3">
                <label className="form-label small fw-semibold">Start Date *</label>
                <input type="date" className="form-control" min={new Date().toISOString().split('T')[0]}
                  value={rentForm.startDate} onChange={e => setRentForm(f => ({ ...f, startDate: e.target.value }))} required />
              </div>
              <div className="mb-3">
                <label className="form-label small fw-semibold">End Date *</label>
                <input type="date" className="form-control" min={rentForm.startDate || new Date().toISOString().split('T')[0]}
                  value={rentForm.endDate} onChange={e => setRentForm(f => ({ ...f, endDate: e.target.value }))} required />
              </div>
              {rentForm.startDate && rentForm.endDate && rentForm.endDate > rentForm.startDate && (
                <div className="alert alert-info small py-2">
                  {Math.ceil((new Date(rentForm.endDate) - new Date(rentForm.startDate)) / 86400000)} days ×{' '}
                  {formatCurrency(asset.pricePerDay)} = {formatCurrency(
                    Math.ceil((new Date(rentForm.endDate) - new Date(rentForm.startDate)) / 86400000) * asset.pricePerDay
                  )}
                </div>
              )}
              <div className="mb-3">
                <label className="form-label small fw-semibold">Note (optional)</label>
                <textarea className="form-control" rows={2} value={rentForm.customerNote}
                  onChange={e => setRentForm(f => ({ ...f, customerNote: e.target.value }))} />
              </div>
              <button type="submit" className="btn btn-primary w-100" disabled={renting}>
                {renting ? <span className="spinner-border spinner-border-sm me-2" /> : null}
                Send Request
              </button>
            </form>
          </div>
        )}

        <div className="card border-0 shadow-sm p-4 mt-3">
          <h6 className="fw-semibold mb-3">Provider</h6>
          <div className="d-flex align-items-center gap-3">
            <img src={asset.provider?.profilePicture || `https://ui-avatars.com/api/?name=${encodeURIComponent(asset.provider?.fullName || 'P')}&background=2563eb&color=fff`}
              alt="" style={{ width: 48, height: 48, borderRadius: '50%' }} />
            <div>
              <p className="fw-semibold mb-0">{asset.provider?.fullName}</p>
              <p className="text-muted small mb-0">{asset.provider?.businessName || asset.provider?.city}</p>
              <span className="text-warning small">{renderStars(asset.provider?.averageRating || 0)}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default AssetDetail
