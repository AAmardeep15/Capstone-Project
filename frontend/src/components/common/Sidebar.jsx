import React from 'react'
import { NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { getInitials } from '../../utils/helpers'
import {
  LayoutDashboard, ArrowLeftRight, ShieldAlert,
  Users, LogOut, UserCircle, Shield
} from 'lucide-react'

export default function Sidebar() {
  const { user, logout, isAdmin } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  const navClass = ({ isActive }) => `nav-link${isActive ? ' active' : ''}`

  return (
    <aside className="sidebar">
      {/* Brand */}
      <div className="sidebar-brand">
        <div className="brand-logo">
          <div className="brand-icon">🛡️</div>
          <div className="brand-text">
            FinCrime Shield
            <span>Detection System</span>
          </div>
        </div>
      </div>

      {/* Navigation */}
      <nav className="sidebar-nav">
        <div className="nav-section-label">Main</div>

        <NavLink to="/dashboard" className={navClass}>
          <LayoutDashboard className="nav-icon" size={18} />
          Dashboard
        </NavLink>

        <NavLink to="/transactions" className={navClass}>
          <ArrowLeftRight className="nav-icon" size={18} />
          Transactions
        </NavLink>

        <NavLink to="/fraud-alerts" className={navClass}>
          <ShieldAlert className="nav-icon" size={18} />
          Fraud Alerts
        </NavLink>

        {isAdmin && (
          <>
            <div className="nav-section-label">Admin</div>
            <NavLink to="/admin" className={navClass}>
              <Users className="nav-icon" size={18} />
              Admin Panel
            </NavLink>
          </>
        )}

        <div className="nav-section-label">Account</div>

        <NavLink to="/profile" className={navClass}>
          <UserCircle className="nav-icon" size={18} />
          My Profile
        </NavLink>

        <button className="nav-link" onClick={handleLogout}>
          <LogOut className="nav-icon" size={18} />
          Logout
        </button>
      </nav>

      {/* User block */}
      <div className="sidebar-user">
        <div className="user-avatar">{getInitials(user?.fullName)}</div>
        <div className="user-info">
          <div className="user-name">{user?.fullName || 'User'}</div>
          <div className="user-role">{isAdmin ? '⚡ Admin' : '👤 User'}</div>
        </div>
      </div>
    </aside>
  )
}
