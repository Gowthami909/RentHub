import { useState, useEffect } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { toast } from 'react-toastify'
import { FiUpload, FiX } from 'react-icons/fi'
import Spinner from '../../components/common/Spinner'
import { assetService, categoryService } from '../../services'

const CONDITIONS = ['NEW', 'EXCELLENT', 'GOOD', 'FAIR', 'POOR']

const AssetForm = () => {
  const { id } = useParams()
  const navigate = useNavigate()
  const isEdit = !!id

  const [categories, setCategories] = useState([])
  const [images, setImages] = useState([])
  const [previews, setPreviews] = useState([])
  const [loading, setLoading] = useState(false)
  const [initialLoading, setInitialLoading] = useState(isEdit)
  const [form, setForm] = useState({
    name: '', description: '', specifications: '', condition: 'GOOD',
    pricePerDay: '', securityDeposit: '', location: '', categoryId: '',
    quantity: 1, available: true
  })

  useEffect(() => {
    categoryService.getActive().then(res => setCategories(res.data)).catch(() => {})
    if (isEdit) {
      assetService.getById(id)
        .then(res => {
          const a = res.data
          setForm({
            name: a.name, description: a.description, specifications: a.specifications || '',
            condition: a.condition, pricePerDay: a.pricePerDay, securityDeposit: a.securityDeposit,
            location: a.location, categoryId: a.category?.id, quantity: a.quantity, available: a.available
          })
        })
        .catch(() => toast.error('Failed to load asset'))
        .finally(() => setInitialLoading(false))
    }
  }, [id, isEdit])

  const set = (field) => (e) => {
    const val = e.target.type === 'checkbox' ? e.target.checked : e.target.value
    setForm(f => ({ ...f, [field]: val }))
  }

  const handleImages = (e) => {
    const files = Array.from(e.target.files)
    setImages(files)
    setPreviews(files.map(f => URL.createObjectURL(f)))
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setLoading(true)
    try {
      if (isEdit) {
        await assetService.update(id, { ...form, categoryId: Number(form.categoryId) })
        if (images.length > 0) await assetService.addImages(id, images)
        toast.success('Asset updated')
      } else {
        const formData = new FormData()
        const assetBlob = new Blob([JSON.stringify({ ...form, categoryId: Number(form.categoryId) })], { type: 'application/json' })
        formData.append('asset', assetBlob)
        images.forEach(img => formData.append('images', img))
        await assetService.create(formData)
        toast.success('Asset created')
      }
      navigate('/provider/assets')
    } catch (err) {
      toast.error(err.response?.data?.message || 'Save failed')
    } finally { setLoading(false) }
  }

  if (initialLoading) return <Spinner />

  return (
    <div>
      <h5 className="fw-bold mb-4">{isEdit ? 'Edit Asset' : 'Add New Asset'}</h5>
      <div className="card border-0 shadow-sm">
        <div className="card-body p-4">
          <form onSubmit={handleSubmit}>
            <div className="row g-3">
              <div className="col-md-6">
                <label className="form-label small fw-semibold">Asset Name *</label>
                <input className="form-control" value={form.name} onChange={set('name')} required />
              </div>
              <div className="col-md-6">
                <label className="form-label small fw-semibold">Category *</label>
                <select className="form-select" value={form.categoryId} onChange={set('categoryId')} required>
                  <option value="">Select category</option>
                  {categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
                </select>
              </div>
              <div className="col-12">
                <label className="form-label small fw-semibold">Description *</label>
                <textarea className="form-control" rows={3} value={form.description} onChange={set('description')} required />
              </div>
              <div className="col-12">
                <label className="form-label small fw-semibold">Specifications</label>
                <textarea className="form-control" rows={2} value={form.specifications} onChange={set('specifications')} />
              </div>
              <div className="col-md-4">
                <label className="form-label small fw-semibold">Condition *</label>
                <select className="form-select" value={form.condition} onChange={set('condition')} required>
                  {CONDITIONS.map(c => <option key={c} value={c}>{c}</option>)}
                </select>
              </div>
              <div className="col-md-4">
                <label className="form-label small fw-semibold">Price Per Day (₹) *</label>
                <input type="number" min="1" step="0.01" className="form-control" value={form.pricePerDay} onChange={set('pricePerDay')} required />
              </div>
              <div className="col-md-4">
                <label className="form-label small fw-semibold">Security Deposit (₹) *</label>
                <input type="number" min="0" step="0.01" className="form-control" value={form.securityDeposit} onChange={set('securityDeposit')} required />
              </div>
              <div className="col-md-6">
                <label className="form-label small fw-semibold">Location *</label>
                <input className="form-control" value={form.location} onChange={set('location')} required />
              </div>
              <div className="col-md-3">
                <label className="form-label small fw-semibold">Quantity</label>
                <input type="number" min="1" className="form-control" value={form.quantity} onChange={set('quantity')} />
              </div>
              <div className="col-md-3 d-flex align-items-end">
                <div className="form-check mb-2">
                  <input className="form-check-input" type="checkbox" id="available" checked={form.available} onChange={set('available')} />
                  <label className="form-check-label fw-semibold" htmlFor="available">Available</label>
                </div>
              </div>
              <div className="col-12">
                <label className="form-label small fw-semibold">Images {!isEdit && '*'}</label>
                <div className="border rounded p-3 text-center" style={{ cursor: 'pointer' }}
                  onClick={() => document.getElementById('imgInput').click()}>
                  <FiUpload size={24} className="text-muted mb-2" />
                  <p className="text-muted small mb-0">Click to upload images (JPEG, PNG, WebP)</p>
                  <input id="imgInput" type="file" multiple accept="image/*" className="d-none" onChange={handleImages} />
                </div>
                {previews.length > 0 && (
                  <div className="d-flex gap-2 mt-2 flex-wrap">
                    {previews.map((src, i) => (
                      <div key={i} className="position-relative">
                        <img src={src} alt="" style={{ width: 80, height: 80, objectFit: 'cover', borderRadius: 8 }} />
                        <button type="button" className="btn btn-danger btn-sm position-absolute top-0 end-0 p-0"
                          style={{ width: 20, height: 20, fontSize: 10 }}
                          onClick={() => { setImages(imgs => imgs.filter((_, j) => j !== i)); setPreviews(p => p.filter((_, j) => j !== i)) }}>
                          <FiX />
                        </button>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>

            <div className="mt-4 d-flex gap-2">
              <button type="submit" className="btn btn-primary" disabled={loading}>
                {loading ? <span className="spinner-border spinner-border-sm me-2" /> : null}
                {isEdit ? 'Update Asset' : 'Create Asset'}
              </button>
              <button type="button" className="btn btn-secondary" onClick={() => navigate('/provider/assets')}>Cancel</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  )
}

export default AssetForm
