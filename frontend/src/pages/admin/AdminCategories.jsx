import { useState, useEffect } from 'react'
import { toast } from 'react-toastify'
import { FiPlus, FiEdit2, FiTrash2, FiToggleLeft, FiToggleRight } from 'react-icons/fi'
import Spinner from '../../components/common/Spinner'
import ConfirmModal from '../../components/common/ConfirmModal'
import { categoryService } from '../../services'

const AdminCategories = () => {
  const [categories, setCategories] = useState([])
  const [loading, setLoading] = useState(true)
  const [showForm, setShowForm] = useState(false)
  const [editing, setEditing] = useState(null)
  const [form, setForm] = useState({ name: '', description: '', iconUrl: '' })
  const [confirm, setConfirm] = useState(null)
  const [saving, setSaving] = useState(false)

  const load = () => {
    setLoading(true)
    categoryService.getAll()
      .then(res => setCategories(res.data))
      .catch(() => toast.error('Failed to load categories'))
      .finally(() => setLoading(false))
  }

  useEffect(() => { load() }, [])

  const openCreate = () => { setEditing(null); setForm({ name: '', description: '', iconUrl: '' }); setShowForm(true) }
  const openEdit = (c) => { setEditing(c); setForm({ name: c.name, description: c.description || '', iconUrl: c.iconUrl || '' }); setShowForm(true) }

  const handleSave = async (e) => {
    e.preventDefault()
    setSaving(true)
    try {
      if (editing) await categoryService.update(editing.id, form)
      else await categoryService.create(form)
      toast.success(`Category ${editing ? 'updated' : 'created'}`)
      setShowForm(false)
      load()
    } catch (err) {
      toast.error(err.response?.data?.message || 'Save failed')
    } finally { setSaving(false) }
  }

  const handleDelete = async () => {
    try {
      await categoryService.delete(confirm.id)
      toast.success('Category deleted')
      load()
    } catch (err) {
      toast.error(err.response?.data?.message || 'Delete failed')
    } finally { setConfirm(null) }
  }

  const handleToggle = async (id) => {
    try { await categoryService.toggle(id); load() }
    catch { toast.error('Toggle failed') }
  }

  if (loading) return <Spinner />

  return (
    <div>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h5 className="fw-bold mb-0">Categories</h5>
        <button className="btn btn-primary btn-sm" onClick={openCreate}><FiPlus className="me-1" />Add Category</button>
      </div>

      {showForm && (
        <div className="card border-0 shadow-sm mb-4">
          <div className="card-body">
            <h6 className="fw-semibold mb-3">{editing ? 'Edit Category' : 'New Category'}</h6>
            <form onSubmit={handleSave}>
              <div className="row g-3">
                <div className="col-md-4">
                  <label className="form-label small fw-semibold">Name *</label>
                  <input className="form-control" value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} required />
                </div>
                <div className="col-md-4">
                  <label className="form-label small fw-semibold">Description</label>
                  <input className="form-control" value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} />
                </div>
                <div className="col-md-4">
                  <label className="form-label small fw-semibold">Icon URL</label>
                  <input className="form-control" value={form.iconUrl} onChange={e => setForm({ ...form, iconUrl: e.target.value })} />
                </div>
              </div>
              <div className="mt-3 d-flex gap-2">
                <button type="submit" className="btn btn-primary btn-sm" disabled={saving}>
                  {saving ? <span className="spinner-border spinner-border-sm me-1" /> : null} Save
                </button>
                <button type="button" className="btn btn-secondary btn-sm" onClick={() => setShowForm(false)}>Cancel</button>
              </div>
            </form>
          </div>
        </div>
      )}

      <div className="table-card">
        <div className="table-responsive">
          <table className="table table-hover mb-0">
            <thead className="table-light">
              <tr><th>#</th><th>Name</th><th>Description</th><th>Assets</th><th>Status</th><th>Actions</th></tr>
            </thead>
            <tbody>
              {categories.map((c, i) => (
                <tr key={c.id}>
                  <td>{i + 1}</td>
                  <td className="fw-semibold">{c.name}</td>
                  <td className="text-muted small">{c.description || '-'}</td>
                  <td><span className="badge bg-primary bg-opacity-10 text-primary">{c.assetCount}</span></td>
                  <td>
                    <span className={`badge ${c.active ? 'bg-success' : 'bg-secondary'}`}>
                      {c.active ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td>
                    <div className="d-flex gap-1">
                      <button className="btn btn-sm btn-outline-secondary" onClick={() => openEdit(c)}><FiEdit2 /></button>
                      <button className="btn btn-sm btn-outline-warning" onClick={() => handleToggle(c.id)}>
                        {c.active ? <FiToggleRight /> : <FiToggleLeft />}
                      </button>
                      <button className="btn btn-sm btn-outline-danger" onClick={() => setConfirm(c)}><FiTrash2 /></button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <ConfirmModal show={!!confirm} title="Delete Category"
        message={`Delete "${confirm?.name}"? This cannot be undone.`}
        onConfirm={handleDelete} onCancel={() => setConfirm(null)} danger />
    </div>
  )
}

export default AdminCategories
