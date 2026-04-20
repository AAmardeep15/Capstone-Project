import React from 'react'
import { useLocation } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { Bell, Shield } from 'lucide-react'

const pageTitles = {
  '/dashboard':    { title: 'Dashboard', desc: 'Overview of fraud activity and system metrics' },
  '/transactions': { title: 'Transactions', desc: 'Monitor and manage financial transactions' },
  '/fraud-alerts': { title: 'Fraud Alerts', desc: 'Investigate flagged suspicious activities' },
  '/admin':        { title: 'Admin Panel', desc: 'User management and system administration' },
  '/profile':      { title: 'My Profile',  desc: 'Manage your account settings' },
}

export default function Topbar() {
  const { user } = useAuth()
  const location = useLocation()
  const page = pageTitles[location.pathname] || { title: 'FinCrime Shield', desc: '' }

  return (
    <header className="topbar">
      <div>
        <h3 style={{ fontSize: '1rem', marginBottom: '2px' }}>{page.title}</h3>
        <p style={{ fontSize: '.75rem', color: 'var(--text-muted)' }}>{page.desc}</p>
      </div>

      <div style={{ display: 'flex', alignItems: 'center', gap: '14px' }}>
        {/* Live indicator */}
        <div style={{ display: 'flex', alignItems: 'center', gap: '6px', fontSize: '.75rem', color: 'var(--green)' }}>
          <span style={{ width: 8, height: 8, borderRadius: '50%', background: 'var(--green)', display: 'inline-block', animation: 'pulse-red 2s infinite' }} />
          System Online
        </div>

        <div style={{
          display: 'flex', alignItems: 'center', gap: '8px',
          background: 'var(--bg-card)', border: '1px solid var(--border)',
          borderRadius: 'var(--radius-md)', padding: '6px 12px', fontSize: '.8rem'
        }}>
          <Shield size={14} color="var(--accent)" />
          <span style={{ color: 'var(--text-secondary)' }}>{user?.accountNumber || '—'}</span>
        </div>
      </div>
    </header>
  )
}
