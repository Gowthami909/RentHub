import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { toast } from 'react-toastify'
import { FiPlus, FiEdit2, FiTrash2, FiToggleLeft, FiToggleRight } from 'react-icons/fi'
import Spinner from '../../components/common/Spinner'
import Pagination from '../../components/common/Pagination'
import ConfirmModal from '../../components/common/ConfirmModal'
import { assetService } from '../../services'
import { formatCurrency, getImageUrl } from '../../utils/helpers'

const ProviderAssets = () => {
  const [data, setData] = useState(null)
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)
  const [confirm, setConfirm] = useState(null)

  const load = (p = 0) => {
    setLoading(true)
    assetService.getMyAssets({ page: p, size: 10 })
      .then(res => { setData(res.data); setPage(p) })
      .catch(() => toast.error('Failed to load assets'))
      .finally(() => setLoading(false))
  }

  useEffect(() => { load() }, [])

  const handleDelete = async () => {
    try {
      await assetService.delete(confirm.id)
      toast.success('Asset deleted')
      load(page)
    } catch (err) {
      toast.error(err.response?.data?.message || 'Delete failed')
    } finally { setConfirm(null) }
  }

  const handleToggle = async (id) => {
    try { await assetService.toggleAvailability(id); load(page) }
    catch { toast.error('Toggle failed') }
  }

  if (loading) return <Spinner />

  return (
    <div>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h5 className="fw-bold mb-0">My Assets</h5>
        <Link to="/provider/assets/create" className="btn btn-primary btn-sm">
          <FiPlus className="me-1" />Add Asset
        </Link>
      </div>

      {data?.content?.length === 0 ? (
        <div className="text-center py-5 text-muted">
          <FiPlus size={40} className="mb-3 opacity-25" />
          <p>No assets yet. Add your first asset!</p>
        </div>
      ) : (
        <div className="table-card">
          <div className="table-responsive">
            <table className="table table-hover mb-0 align-middle">
              <thead className="table-light">
                <tr><th>Image</th><th>Name</th><th>Category</th><th>Price/Day</th><th>Condition</th><th>Available</th><th>Actions</th></tr>
              </thead>
              <tbody>
                {data?.content?.map(a => (
                  <tr key={a.id}>
                    <td>
                      <img src={getImageUrl(a.primaryImageUrl)}
                        onError={e => { e.target.src = 'https://via.placeholder.com/48?text=N/A' }}
                        alt={a.name} style={{ width: 48, height: 48, objectFit: 'cover', borderRadius: 8 }} />
                    </td>
                    <td className="fw-semibold">{a.name}</td>
                    <td><span className="badge bg-primary bg-opacity-10 text-primary">{a.category?.name}</span></td>
                    <td>{formatCurrency(a.pricePerDay)}</td>
                    <td><span className="badge bg-secondary">{a.condition}</span></td>
                    <td>
                      <button className={`btn btn-sm ${a.available ? 'btn-success' : 'btn-outline-secondary'}`}
                        onClick={() => handleToggle(a.id)}>
                        {a.available ? <FiToggleRight /> : <FiToggleLeft />}
                      </button>
                    </td>
                    <td>
                      <div className="d-flex gap-1">
                        <Link to={`/provider/assets/edit/${a.id}`} className="btn btn-sm btn-outline-primary"><FiEdit2 /></Link>
                        <button className="btn btn-sm btn-outline-danger" onClick={() => setConfirm(a)}><FiTrash2 /></button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <div className="p-3">
            <Pagination pageNo={page} totalPages={data?.totalPages || 0} onPageChange={load} />
          </div>
        </div>
      )}

      <ConfirmModal show={!!confirm} title="Delete Asset"
        message={`Delete "${confirm?.name}"? This cannot be undone.`}
        onConfirm={handleDelete} onCancel={() => setConfirm(null)} danger />
    </div>
  )
}

export default ProviderAssets
