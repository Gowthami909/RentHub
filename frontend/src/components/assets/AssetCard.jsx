import { Link } from 'react-router-dom'
import { FiMapPin, FiStar, FiHeart } from 'react-icons/fi'
import { formatCurrency, getImageUrl, renderStars } from '../../utils/helpers'

const AssetCard = ({ asset, onWishlist, isWishlisted }) => (
  <div className="asset-card h-100">
    <div className="position-relative">
      <img
        src={getImageUrl(asset.primaryImageUrl)}
        alt={asset.name}
        onError={(e) => { e.target.src = 'https://via.placeholder.com/400x200?text=No+Image' }}
      />
      {onWishlist && (
        <button
          className={`btn btn-sm position-absolute top-0 end-0 m-2 rounded-circle ${isWishlisted ? 'btn-danger' : 'btn-light'}`}
          onClick={(e) => { e.preventDefault(); onWishlist(asset.id) }}
          style={{ width: 36, height: 36, padding: 0 }}
        >
          <FiHeart fill={isWishlisted ? 'white' : 'none'} />
        </button>
      )}
      {!asset.available && (
        <span className="badge bg-danger position-absolute top-0 start-0 m-2">Unavailable</span>
      )}
    </div>
    <div className="p-3">
      <div className="d-flex justify-content-between align-items-start mb-1">
        <span className="badge bg-primary bg-opacity-10 text-primary small">{asset.category?.name}</span>
        <span className="text-warning small">{renderStars(asset.averageRating)} ({asset.totalReviews})</span>
      </div>
      <h6 className="fw-semibold mb-1 mt-2">{asset.name}</h6>
      <p className="text-muted small mb-2 d-flex align-items-center gap-1">
        <FiMapPin size={12} /> {asset.location}
      </p>
      <div className="d-flex justify-content-between align-items-center mt-3">
        <div>
          <span className="fw-bold text-primary">{formatCurrency(asset.pricePerDay)}</span>
          <span className="text-muted small">/day</span>
        </div>
        <Link to={`/assets/${asset.id}`} className="btn btn-sm btn-outline-primary">View Details</Link>
      </div>
    </div>
  </div>
)

export default AssetCard
