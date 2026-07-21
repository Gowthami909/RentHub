import { useState, useEffect } from 'react'
import { useDispatch } from 'react-redux'
import { toast } from 'react-toastify'
import { FiCamera, FiSave, FiLock } from 'react-icons/fi'
import { authService } from '../services'
import { updateUser } from '../redux/slices/authSlice'
import { useAuth } from '../hooks/useAuth'

const Profile = () => {
  const dispatch = useDispatch()
  const { user } = useAuth()
  const [loading, setLoading] = useState(false)
  const [savingPw, setSavingPw] = useState(false)
  const [form, setForm] = useState({ fullName: '', phone: '', address: '', city: '', state: '', pincode: '', businessName: '', businessDescription: '' })
  const [pwForm, setPwForm] = useState({ currentPassword: '', newPassword: '' })

  useEffect(() => {
    authService.getProfile().then(res => {
      const u = res.data
      setForm(f => ({ ...f, fullName: u.fullName || '', phone: u.phone || '' }))
    }).catch(() => {})
  }, [])

  const set = (field) => (e) => setForm(f => ({ ...f, [field]: e.target.value }))

  const handleSave = async (e) => {
    e.preventDefault()
    setLoading(true)
    try {
      const res = await authService.updateProfile(form)
      dispatch(updateUser({ fullName: res.data.fullName, profilePicture: res.data.profilePicture }))
      toast.success('Profile updated')
    } catch (err) { toast.error(err.response?.data?.message || 'Update failed') }
    finally { setLoading(false) }
  }

  const handlePicture = async (e) => {
    const file = e.target.files[0]
    if (!file) return
    try {
      const res = await authService.uploadProfilePicture(file)
      dispatch(updateUser({ profilePicture: res.data.profilePicture }))
      toast.success('Profile picture updated')
    } catch { toast.error('Upload failed') }
  }

  const handleChangePassword = async (e) => {
    e.preventDefault()
    setSavingPw(true)
    try {
      await authService.changePassword(pwForm)
      toast.success('Password changed')
      setPwForm({ currentPassword: '', newPassword: '' })
    } catch (err) { toast.error(err.response?.data?.message || 'Failed') }
    finally { setSavingPw(false) }
  }

  return (
    <div className="row g-4">
      <div className="col-md-4">
        <div className="card border-0 shadow-sm p-4 text-center">
          <div className="position-relative d-inline-block mx-auto mb-3">
            <img
              src={user?.profilePicture || `https://ui-avatars.com/api/?name=${encodeURIComponent(user?.fullName || 'U')}&size=100&background=2563eb&color=fff`}
              alt="avatar" style={{ width: 100, height: 100, borderRadius: '50%', objectFit: 'cover' }} />
            <label htmlFor="picInput" className="btn btn-sm btn-primary position-absolute bottom-0 end-0 rounded-circle p-1" style={{ cursor: 'pointer' }}>
              <FiCamera size={14} />
            </label>
            <input id="picInput" type="file" accept="image/*" className="d-none" onChange={handlePicture} />
          </div>
          <h6 className="fw-bold">{user?.fullName}</h6>
          <p className="text-muted small">{user?.email}</p>
          <div className="d-flex justify-content-center gap-1 flex-wrap">
            {user?.roles?.map(r => <span key={r} className="badge bg-primary bg-opacity-10 text-primary small">{r.replace('ROLE_', '')}</span>)}
          </div>
        </div>
      </div>

      <div className="col-md-8">
        <div className="card border-0 shadow-sm p-4 mb-4">
          <h6 className="fw-semibold mb-3">Edit Profile</h6>
          <form onSubmit={handleSave}>
            <div className="row g-3">
              <div className="col-md-6">
                <label className="form-label small fw-semibold">Full Name</label>
                <input className="form-control" value={form.fullName} onChange={set('fullName')} required />
              </div>
              <div className="col-md-6">
                <label className="form-label small fw-semibold">Phone</label>
                <input className="form-control" value={form.phone} onChange={set('phone')} required />
              </div>
              <div className="col-12">
                <label className="form-label small fw-semibold">Address</label>
                <input className="form-control" value={form.address} onChange={set('address')} />
              </div>
              <div className="col-md-4">
                <label className="form-label small fw-semibold">City</label>
                <input className="form-control" value={form.city} onChange={set('city')} />
              </div>
              <div className="col-md-4">
                <label className="form-label small fw-semibold">State</label>
                <input className="form-control" value={form.state} onChange={set('state')} />
              </div>
              <div className="col-md-4">
                <label className="form-label small fw-semibold">Pincode</label>
                <input className="form-control" value={form.pincode} onChange={set('pincode')} />
              </div>
            </div>
            <button type="submit" className="btn btn-primary btn-sm mt-3" disabled={loading}>
              {loading ? <span className="spinner-border spinner-border-sm me-1" /> : <FiSave className="me-1" />}
              Save Changes
            </button>
          </form>
        </div>

        <div className="card border-0 shadow-sm p-4">
          <h6 className="fw-semibold mb-3"><FiLock className="me-2" />Change Password</h6>
          <form onSubmit={handleChangePassword}>
            <div className="row g-3">
              <div className="col-md-6">
                <label className="form-label small fw-semibold">Current Password</label>
                <input type="password" className="form-control" value={pwForm.currentPassword}
                  onChange={e => setPwForm(f => ({ ...f, currentPassword: e.target.value }))} required />
              </div>
              <div className="col-md-6">
                <label className="form-label small fw-semibold">New Password</label>
                <input type="password" className="form-control" value={pwForm.newPassword}
                  onChange={e => setPwForm(f => ({ ...f, newPassword: e.target.value }))} required />
              </div>
            </div>
            <button type="submit" className="btn btn-outline-primary btn-sm mt-3" disabled={savingPw}>
              {savingPw ? <span className="spinner-border spinner-border-sm me-1" /> : null}
              Update Password
            </button>
          </form>
        </div>
      </div>
    </div>
  )
}

export default Profile
