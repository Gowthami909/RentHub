import { useState, useEffect } from 'react'
import { toast } from 'react-toastify'
import Spinner from '../../components/common/Spinner'
import AssetCard from '../../components/assets/AssetCard'
import { wishlistService } from '../../services'

const CustomerWishlist = () => {
  const [assets, setAssets] = useState([])
  const [loading, setLoading] = useState(true)

  const load = () => {
    setLoading(true)
    wishlistService.getMyWishlist()
      .then(res => setAssets(res.data))
      .catch(() => toast.error('Failed to load wishlist'))
      .finally(() => setLoading(false))
  }

  useEffect(() => { load() }, [])

  const handleRemove = async (assetId) => {
    try {
      await wishlistService.remove(assetId)
      setAssets(prev => prev.filter(a => a.id !== assetId))
      toast.success('Removed from wishlist')
    } catch { toast.error('Failed to remove') }
  }

  if (loading) return <Spinner />

  return (
    <div>
      <h5 className="fw-bold mb-4">My Wishlist ({assets.length})</h5>
      {assets.length === 0 ? (
        <div className="text-center py-5 text-muted">
          <p>Your wishlist is empty. Browse assets to add some!</p>
        </div>
      ) : (
        <div className="row g-3">
          {assets.map(asset => (
            <div key={asset.id} className="col-sm-6 col-md-4 col-lg-3">
              <AssetCard asset={asset} onWishlist={handleRemove} isWishlisted={true} />
            </div>
          ))}
        </div>
      )}
    </div>
  )
}

export default CustomerWishlist
