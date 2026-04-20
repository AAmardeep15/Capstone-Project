import React, { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { getErrorMessage } from '../utils/helpers'
import toast from 'react-hot-toast'
import { Shield, Eye, EyeOff, Zap, Lock, BarChart3, AlertTriangle } from 'lucide-react'

export default function LoginPage() {
  const { login } = useAuth()
  const navigate  = useNavigate()
  const [form, setForm]       = useState({ email: '', password: '' })
  const [showPwd, setShowPwd] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError]     = useState('')

  const handleChange = e => setForm(p => ({ ...p, [e.target.name]: e.target.value }))

  const handleSubmit = async e => {
    e.preventDefault()
    if (!form.email || !form.password) { setError('All fields are required'); return }
    setLoading(true); setError('')
    try {
      await login(form.email, form.password)
      toast.success('Welcome back!')
      navigate('/dashboard')
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  const fillDemo = (email, pwd) => setForm({ email, password: pwd })

  return (
    <div className="auth-page">
      {/* Left hero */}
      <div className="auth-left">
        <div className="auth-hero">
          <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: 24 }}>
            <div className="brand-icon" style={{ width: 48, height: 48, fontSize: '1.4rem' }}>🛡️</div>
            <span style={{ fontWeight: 800, fontSize: '1.1rem', letterSpacing: '-.01em' }}>FinCrime Shield</span>
          </div>
          <h1>Detect Fraud.<br /><span>Protect Finances.</span></h1>
          <p>AI-powered rule-based financial crime detection that monitors every transaction in real time and flags suspicious activity instantly.</p>

          <div className="auth-features">
            {[
              { icon: <Zap size={16} color="var(--accent)" />, text: 'Real-time transaction monitoring' },
              { icon: <AlertTriangle size={16} color="var(--yellow)" />, text: 'Multi-rule fraud detection engine' },
              { icon: <BarChart3 size={16} color="var(--purple)" />, text: 'Admin analytics & fraud reports' },
              { icon: <Lock size={16} color="var(--green)" />, text: 'JWT-secured role-based access' },
            ].map((f, i) => (
              <div key={i} className="auth-feature">
                <div className="auth-feature-icon">{f.icon}</div>
                {f.text}
              </div>
            ))}
          </div>

          {/* Demo credentials helper */}
          <div style={{ marginTop: 36, padding: '14px 18px', background: 'var(--bg-card)', border: '1px solid var(--border)', borderRadius: 'var(--radius-md)' }}>
            <div style={{ fontSize: '.7rem', textTransform: 'uppercase', letterSpacing: '.08em', color: 'var(--text-muted)', marginBottom: 10 }}>Quick Demo Login</div>
            <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
              <button className="btn btn-outline btn-sm" onClick={() => fillDemo('admin@fincrime.com','Admin@1234')}>
                ⚡ Admin
              </button>
              <button className="btn btn-outline btn-sm" onClick={() => fillDemo('arjun@demo.com','User@1234')}>
                👤 User
              </button>
            </div>
          </div>
        </div>
      </div>

      {/* Right form */}
      <div className="auth-right">
        <div className="auth-card">
          <div style={{ marginBottom: 28 }}>
            <h2 className="auth-title">Sign In</h2>
            <p className="auth-subtitle">Enter your credentials to access the system</p>
          </div>

          {error && <div className="alert alert-error">{error}</div>}

          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label className="form-label form-required">Email Address</label>
              <input id="email" name="email" type="email" className="form-input"
                placeholder="admin@fincrime.com" value={form.email} onChange={handleChange} autoComplete="email" />
            </div>

            <div className="form-group">
              <label className="form-label form-required">Password</label>
              <div style={{ position: 'relative' }}>
                <input id="password" name="password" type={showPwd ? 'text' : 'password'}
                  className="form-input" placeholder="••••••••"
                  value={form.password} onChange={handleChange} autoComplete="current-password"
                  style={{ paddingRight: 44 }} />
                <button type="button" onClick={() => setShowPwd(p => !p)}
                  style={{ position: 'absolute', right: 12, top: '50%', transform: 'translateY(-50%)',
                    background: 'none', border: 'none', cursor: 'pointer', color: 'var(--text-muted)' }}>
                  {showPwd ? <EyeOff size={16} /> : <Eye size={16} />}
                </button>
              </div>
            </div>

            <button id="login-btn" type="submit" className="btn btn-primary w-full" disabled={loading}
              style={{ width: '100%', justifyContent: 'center', marginTop: 8 }}>
              {loading ? <><span className="spinner" style={{ width: 16, height: 16 }} /> Signing In…</> : 'Sign In'}
            </button>
          </form>

          <p style={{ textAlign: 'center', marginTop: 20, fontSize: '.85rem', color: 'var(--text-muted)' }}>
            Don't have an account?{' '}
            <Link to="/register">Create one</Link>
          </p>
        </div>
      </div>
    </div>
  )
}
