import React, { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { getErrorMessage } from '../utils/helpers'
import toast from 'react-hot-toast'
import { Eye, EyeOff } from 'lucide-react'

export default function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const [form, setForm]       = useState({ firstName:'', lastName:'', email:'', password:'', location:'', phoneNumber:'' })
  const [showPwd, setShowPwd] = useState(false)
  const [loading, setLoading] = useState(false)
  const [errors, setErrors]   = useState({})

  const handleChange = e => {
    setForm(p => ({ ...p, [e.target.name]: e.target.value }))
    if (errors[e.target.name]) setErrors(p => ({ ...p, [e.target.name]: '' }))
  }

  const validate = () => {
    const e = {}
    if (!form.firstName.trim()) e.firstName = 'First name is required'
    if (!form.lastName.trim())  e.lastName  = 'Last name is required'
    if (!form.email.match(/^[^\s@]+@[^\s@]+\.[^\s@]+$/)) e.email = 'Valid email required'
    if (form.password.length < 8) e.password = 'Minimum 8 characters'
    setErrors(e)
    return Object.keys(e).length === 0
  }

  const handleSubmit = async e => {
    e.preventDefault()
    if (!validate()) return
    setLoading(true)
    try {
      await register(form)
      toast.success('Account created! Welcome aboard.')
      navigate('/dashboard')
    } catch (err) {
      toast.error(getErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="auth-page">
      <div className="auth-left">
        <div className="auth-hero">
          <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: 24 }}>
            <div className="brand-icon" style={{ width: 48, height: 48, fontSize: '1.4rem' }}>🛡️</div>
            <span style={{ fontWeight: 800, fontSize: '1.1rem' }}>FinCrime Shield</span>
          </div>
          <h1>Join the<br /><span>Safety Network.</span></h1>
          <p>Register your account to begin monitoring transactions and receive real-time fraud alerts powered by our detection engine.</p>
          <p style={{ marginTop: 20, fontSize: '.85rem' }}>Already have an account? <Link to="/login">Sign in here</Link></p>
        </div>
      </div>

      <div className="auth-right">
        <div className="auth-card">
          <h2 className="auth-title">Create Account</h2>
          <p className="auth-subtitle">Fill in your details to get started</p>

          <form onSubmit={handleSubmit}>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0 12px' }}>
              <div className="form-group">
                <label className="form-label form-required">First Name</label>
                <input id="firstName" name="firstName" className="form-input" placeholder="Arjun"
                  value={form.firstName} onChange={handleChange} />
                {errors.firstName && <span className="form-error">{errors.firstName}</span>}
              </div>
              <div className="form-group">
                <label className="form-label form-required">Last Name</label>
                <input id="lastName" name="lastName" className="form-input" placeholder="Sharma"
                  value={form.lastName} onChange={handleChange} />
                {errors.lastName && <span className="form-error">{errors.lastName}</span>}
              </div>
            </div>

            <div className="form-group">
              <label className="form-label form-required">Email</label>
              <input id="reg-email" name="email" type="email" className="form-input"
                placeholder="arjun@example.com" value={form.email} onChange={handleChange} />
              {errors.email && <span className="form-error">{errors.email}</span>}
            </div>

            <div className="form-group">
              <label className="form-label form-required">Password</label>
              <div style={{ position: 'relative' }}>
                <input id="reg-password" name="password" type={showPwd ? 'text' : 'password'}
                  className="form-input" placeholder="Min. 8 characters"
                  value={form.password} onChange={handleChange} style={{ paddingRight: 44 }} />
                <button type="button" onClick={() => setShowPwd(p => !p)}
                  style={{ position:'absolute', right:12, top:'50%', transform:'translateY(-50%)',
                    background:'none', border:'none', cursor:'pointer', color:'var(--text-muted)' }}>
                  {showPwd ? <EyeOff size={16}/> : <Eye size={16}/>}
                </button>
              </div>
              {errors.password && <span className="form-error">{errors.password}</span>}
            </div>

            <div className="form-group">
              <label className="form-label">Location (City)</label>
              <input id="location" name="location" className="form-input" placeholder="Mumbai, Maharashtra"
                value={form.location} onChange={handleChange} />
            </div>

            <div className="form-group">
              <label className="form-label">Phone Number</label>
              <input id="phoneNumber" name="phoneNumber" className="form-input" placeholder="+91-9000000000"
                value={form.phoneNumber} onChange={handleChange} />
            </div>

            <button id="register-btn" type="submit" className="btn btn-primary" disabled={loading}
              style={{ width:'100%', justifyContent:'center', marginTop: 4 }}>
              {loading ? <><span className="spinner" style={{ width:16, height:16 }} /> Creating Account…</> : 'Create Account'}
            </button>
          </form>

          <p style={{ textAlign:'center', marginTop:16, fontSize:'.85rem', color:'var(--text-muted)' }}>
            Already have an account? <Link to="/login">Sign in</Link>
          </p>
        </div>
      </div>
    </div>
  )
}
