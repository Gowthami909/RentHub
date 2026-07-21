import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useDispatch } from 'react-redux'
import { toast } from 'react-toastify'
import { FiBox } from 'react-icons/fi'
import { setCredentials } from '../../redux/slices/authSlice'
import { authService } from '../../services'

const Register = () => {
  const dispatch = useDispatch()
  const navigate = useNavigate()
  const [loading, setLoading] = useState(false)
  const [form, setForm] = useState({
    fullName: '', email: '', phone: '', password: '',
    role: 'CUSTOMER', address: '', city: '', state: '', pincode: ''
  })

  const set = (field) => (e) => setForm({ ...form, [field]: e.target.value })

  const handleSubmit = async (e) => {
    e.preventDefault()
    setLoading(true)
    try {
      const { data } = await authService.register(form)
      dispatch(setCredentials(data))
      toast.success('Registration successful!')
      const roles = data.roles || []
      navigate(roles.includes('ROLE_PROVIDER') ? '/provider/dashboard' : '/customer/dashboard', { replace: true })
    } catch (err) {
      toast.error(err.response?.data?.message || 'Registration failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-vh-100 d-flex align-items-center justify-content-center bg-light py-4">
      <div className="card shadow-sm border-0 p-4" style={{ width: '100%', maxWidth: 520 }}>
        <div className="text-center mb-4">
          <div className="d-inline-flex align-items-center justify-content-center bg-primary rounded-3 p-2 mb-3">
            <FiBox size={28} color="white" />
          </div>
          <h4 className="fw-bold">Create Account</h4>
          <p className="text-muted small">Join the Rental Management Platform</p>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="mb-3">
            <label className="form-label small fw-semibold">Register As</label>
            <div className="d-flex gap-3">
              {['CUSTOMER', 'PROVIDER'].map(r => (
                <div key={r} className="form-check">
                  <input className="form-check-input" type="radio" name="role" id={r}
                    value={r} checked={form.role === r} onChange={set('role')} />
                  <label className="form-check-label" htmlFor={r}>{r}</label>
                </div>
              ))}
            </div>
          </div>

          <div className="row g-3">
            <div className="col-12">
              <label className="form-label small fw-semibold">Full Name</label>
              <input className="form-control" placeholder="John Doe" value={form.fullName} onChange={set('fullName')} required />
            </div>
            <div className="col-md-6">
              <label className="form-label small fw-semibold">Email</label>
              <input type="email" className="form-control" placeholder="you@example.com" value={form.email} onChange={set('email')} required />
            </div>
            <div className="col-md-6">
              <label className="form-label small fw-semibold">Phone</label>
              <input className="form-control" placeholder="9XXXXXXXXX" value={form.phone} onChange={set('phone')} required />
            </div>
            <div className="col-12">
              <label className="form-label small fw-semibold">Password</label>
              <input type="password" className="form-control" placeholder="Min 8 chars, upper, lower, digit"
                value={form.password} onChange={set('password')} required />
            </div>
            <div className="col-12">
              <label className="form-label small fw-semibold">Address</label>
              <input className="form-control" placeholder="Street address" value={form.address} onChange={set('address')} />
            </div>
            <div className="col-md-4">
              <label className="form-label small fw-semibold">City</label>
              <input className="form-control" placeholder="City" value={form.city} onChange={set('city')} />
            </div>
            <div className="col-md-4">
              <label className="form-label small fw-semibold">State</label>
              <input className="form-control" placeholder="State" value={form.state} onChange={set('state')} />
            </div>
            <div className="col-md-4">
              <label className="form-label small fw-semibold">Pincode</label>
              <input className="form-control" placeholder="Pincode" value={form.pincode} onChange={set('pincode')} />
            </div>
          </div>

          <button type="submit" className="btn btn-primary w-100 mt-4" disabled={loading}>
            {loading ? <span className="spinner-border spinner-border-sm me-2" /> : null}
            Create Account
          </button>
        </form>

        <p className="text-center text-muted small mt-3 mb-0">
          Already have an account? <Link to="/login" className="text-primary fw-semibold">Sign In</Link>
        </p>
      </div>
    </div>
  )
}

export default Register
