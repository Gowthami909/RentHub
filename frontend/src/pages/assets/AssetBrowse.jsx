import { useState, useEffect, useCallback } from 'react'
import { toast } from 'react-toastify'
import { FiSearch, FiFilter } from 'react-icons/fi'
import AssetCard from '../../components/assets/AssetCard'
import Spinner from '../../components/common/Spinner'
import Pagination from '../../components/common/Pagination'
import { assetService, categoryService, wishlistService } from '../../services'
import { useAuth } from '../../hooks/useAuth'

const AssetBrowse = () => {
  const { isCustomer } = useAuth()
  const [data, setData] = useState(null)
  const [categories, setCategories] = useState([])
  const [wishlisted, setWishlisted] = useState(new Set())
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)
  const [filters, setFilters] = useState({
    name: '', categoryId: '', location: '', minPrice: '', maxPrice: '',
    sortBy: 'createdAt', sortDir: 'desc'
  })

  useEffect(() => {
    categoryService.getActive().then(res => setCategories(res.data)).catch(() => {})
    if (isCustomer) {
      wishlistService.getMyWishlist()
        .then(res => setWishlisted(new Set(res.data.map(a => a.id))))
        .catch(() => {})
    }
  }, [isCustomer])

  const load = useCallback((p = 0) => {
    setLoading(true)
    const params = { page: p, size: 12, ...filters }
    Object.keys(params).forEach(k => !params[k] && delete params[k])
    assetService.search(params)
      .then(res => { setData(res.data); setPage(p) })
      .catch(() => toast.error('Failed to load assets'))
      .finally(() => setLoading(false))
  }, [filters])

  useEffect(() => { load(0) }, [])

  const handleSearch = (e) => { e.preventDefault(); load(0) }

  const handleWishlist = async (assetId) => {
    if (!isCustomer) { toast.info('Login as customer to wishlist'); return }
    try {
      if (wishlisted.has(assetId)) {
        await wishlistService.remove(assetId)
        setWishlisted(prev => { const s = new Set(prev); s.delete(assetId); return s })
        toast.success('Removed from wishlist')
      } else {
        await wishlistService.add(assetId)
        setWishlisted(prev => new Set([...prev, assetId]))
        toast.success('Added to wishlist')
      }
    } catch (err) { toast.error(err.response?.data?.message || 'Failed') }
  }

  const setFilter = (k) => (e) => setFilters(f => ({ ...f, [k]: e.target.value }))

  return (
    <div>
      <h5 className="fw-bold mb-4">Browse Assets</h5>

      <form onSubmit={handleSearch} className="card border-0 shadow-sm p-3 mb-4">
        <div className="row g-2 align-items-end">
          <div className="col-md-3">
            <input className="form-control" placeholder="Search by name..." value={filters.name} onChange={setFilter('name')} />
          </div>
          <div className="col-md-2">
            <select className="form-select" value={filters.categoryId} onChange={setFilter('categoryId')}>
              <option value="">All Categories</option>
              {categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
          </div>
          <div className="col-md-2">
            <input className="form-control" placeholder="Location" value={filters.location} onChange={setFilter('location')} />
          </div>
          <div className="col-md-1">
            <input type="number" className="form-control" placeholder="Min ₹" value={filters.minPrice} onChange={setFilter('minPrice')} />
          </div>
          <div className="col-md-1">
            <input type="number" className="form-control" placeholder="Max ₹" value={filters.maxPrice} onChange={setFilter('maxPrice')} />
          </div>
          <div className="col-md-2">
            <select className="form-select" value={`${filters.sortBy}_${filters.sortDir}`}
              onChange={e => { const [sb, sd] = e.target.value.split('_'); setFilters(f => ({ ...f, sortBy: sb, sortDir: sd })) }}>
              <option value="createdAt_desc">Newest</option>
              <option value="createdAt_asc">Oldest</option>
              <option value="pricePerDay_asc">Price: Low to High</option>
              <option value="pricePerDay_desc">Price: High to Low</option>
              <option value="averageRating_desc">Highest Rated</option>
            </select>
          </div>
          <div className="col-md-1">
            <button type="submit" className="btn btn-primary w-100"><FiSearch /></button>
          </div>
        </div>
      </form>

      {loading ? <Spinner /> : (
        <>
          <p className="text-muted small mb-3">{data?.totalElements ?? 0} assets found</p>
          <div className="row g-3">
            {data?.content?.map(asset => (
              <div key={asset.id} className="col-sm-6 col-md-4 col-lg-3">
                <AssetCard asset={asset} onWishlist={isCustomer ? handleWishlist : null} isWishlisted={wishlisted.has(asset.id)} />
              </div>
            ))}
            {data?.content?.length === 0 && (
              <div className="col-12 text-center py-5 text-muted">No assets found matching your criteria.</div>
            )}
          </div>
          <div className="mt-4">
            <Pagination pageNo={page} totalPages={data?.totalPages || 0} onPageChange={load} />
          </div>
        </>
      )}
    </div>
  )
}

export default AssetBrowse
