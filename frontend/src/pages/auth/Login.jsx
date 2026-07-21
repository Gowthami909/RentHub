import { useState } from 'react'
import { Link, useNavigate, useLocation } from 'react-router-dom'
import { useDispatch } from 'react-redux'
import { toast } from 'react-toastify'
import { FiMail, FiLock, FiEye, FiEyeOff, FiBox } from 'react-icons/fi'
import { setCredentials } from '../../redux/slices/authSlice'
import { authService } from '../../services'

const Login = () => {
  const dispatch = useDispatch()
  const navigate = useNavigate()
  const location = useLocation()
  const from = location.state?.from?.pathname || null

  const [form, setForm] = useState({ email: '', password: '' })
  const [showPass, setShowPass] = useState(false)
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e) => {
    e.preventDefault()
    setLoading(true)
    try {
      const { data } = await authService.login(form)
      dispatch(setCredentials(data))
      toast.success('Welcome back!')
      const roles = data.roles || []
      const redirect = from || (roles.includes('ROLE_ADMIN') ? '/admin/dashboard'
        : roles.includes('ROLE_PROVIDER') ? '/provider/dashboard' : '/customer/dashboard')
      navigate(redirect, { replace: true })
    } catch (err) {
      toast.error(err.response?.data?.message || 'Login failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-vh-100 d-flex align-items-center justify-content-center bg-light">
      <div className="card shadow-sm border-0 p-4" style={{ width: '100%', maxWidth: 420 }}>
        <div className="text-center mb-4">
          <div className="d-inline-flex align-items-center justify-content-center bg-primary rounded-3 p-2 mb-3">
            <FiBox size={28} color="white" />
          </div>
          <h4 className="fw-bold">Welcome Back</h4>
          <p className="text-muted small">Sign in to your account</p>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="mb-3">
            <label className="form-label small fw-semibold">Email</label>
            <div className="input-group">
              <span className="input-group-text"><FiMail /></span>
              <input type="email" className="form-control" placeholder="you@example.com"
                value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} required />
            </div>
          </div>

          <div className="mb-4">
            <label className="form-label small fw-semibold">Password</label>
            <div className="input-group">
              <span className="input-group-text"><FiLock /></span>
              <input type={showPass ? 'text' : 'password'} className="form-control" placeholder="••••••••"
                value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} required />
              <button type="button" className="input-group-text bg-white" onClick={() => setShowPass(!showPass)}>
                {showPass ? <FiEyeOff /> : <FiEye />}
              </button>
            </div>
            <div className="text-end mt-1">
              <Link to="/forgot-password" className="small text-primary">Forgot password?</Link>
            </div>
          </div>

          <button type="submit" className="btn btn-primary w-100" disabled={loading}>
            {loading ? <span className="spinner-border spinner-border-sm me-2" /> : null}
            Sign In
          </button>
        </form>

        <p className="text-center text-muted small mt-3 mb-0">
          Don't have an account? <Link to="/register" className="text-primary fw-semibold">Register</Link>
        </p>
      </div>
    </div>
  )
}

export default Login
