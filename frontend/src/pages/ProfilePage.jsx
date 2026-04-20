import React, { useState, useEffect } from 'react'
import { usersAPI } from '../services/api'
import { useAuth } from '../context/AuthContext'
import { formatDate, getRoleLabel, getErrorMessage, getInitials } from '../utils/helpers'
import toast from 'react-hot-toast'
import { Save } from 'lucide-react'

export default function ProfilePage() {
  const { user: authUser } = useAuth()
  const [profile, setProfile] = useState(null)
  const [form, setForm]       = useState({})
  const [loading, setLoading] = useState(true)
  const [saving, setSaving]   = useState(false)
  const [editing, setEditing] = useState(false)

  useEffect(() => { loadProfile() }, [])

  async function loadProfile() {
    setLoading(true)
    try {
      const res = await usersAPI.getMe()
      const data = res.data.data
      setProfile(data)
      setForm({ firstName: data.firstName, lastName: data.lastName, location: data.location || '', phoneNumber: data.phoneNumber || '' })
    } catch (e) { toast.error(getErrorMessage(e)) }
    finally { setLoading(false) }
  }

  async function handleSave() {
    setSaving(true)
    try {
      await usersAPI.update(profile.id, form)
      toast.success('Profile updated successfully')
      setEditing(false)
      loadProfile()
    } catch (e) { toast.error(getErrorMessage(e)) }
    finally { setSaving(false) }
  }

  if (loading) return <div className="page-loader"><div className="spinner"/></div>

  return (
    <div style={{ maxWidth: 700 }}>
      <div className="page-header">
        <div className="page-header-left">
          <h2>My Profile</h2>
          <p>View and manage your account information</p>
        </div>
        {!editing
          ? <button className="btn btn-outline" onClick={() => setEditing(true)}>Edit Profile</button>
          : <div style={{ display:'flex', gap:8 }}>
              <button className="btn btn-outline" onClick={() => setEditing(false)}>Cancel</button>
              <button className="btn btn-primary" onClick={handleSave} disabled={saving}>
                <Save size={14}/> {saving ? 'Saving…' : 'Save Changes'}
              </button>
            </div>
        }
      </div>

      {/* Profile card */}
      <div className="card" style={{ marginBottom:16 }}>
        <div style={{ display:'flex', alignItems:'center', gap:20, marginBottom:24 }}>
          <div className="user-avatar" style={{ width:72, height:72, fontSize:'1.5rem' }}>
            {getInitials(profile?.fullName)}
          </div>
          <div>
            <h3 style={{ marginBottom:4 }}>{profile?.fullName}</h3>
            <span className={`badge ${profile?.role === 'ROLE_ADMIN' ? 'badge-admin' : 'badge-user'}`}>
              {getRoleLabel(profile?.role)}
            </span>
            {profile?.blacklisted && <span className="badge badge-high_risk" style={{ marginLeft:6 }}>Blacklisted</span>}
          </div>
        </div>

        {/* Account info — read-only */}
        <div style={{ display:'grid', gridTemplateColumns:'1fr 1fr', gap:16, marginBottom:20 }}>
          {[
            ['Email', profile?.email],
            ['Account Number', profile?.accountNumber],
            ['Member Since', formatDate(profile?.createdAt)],
            ['Last Updated', formatDate(profile?.updatedAt)],
          ].map(([label, value]) => (
            <div key={label} style={{ background:'var(--bg-secondary)', borderRadius:'var(--radius-md)', padding:'12px 14px' }}>
              <div style={{ fontSize:'.7rem', textTransform:'uppercase', letterSpacing:'.06em', color:'var(--text-muted)', marginBottom:4 }}>{label}</div>
              <div style={{ fontWeight:600, fontSize:'.875rem', fontFamily: label === 'Account Number' ? 'var(--font-mono)' : 'inherit' }}>{value || '—'}</div>
            </div>
          ))}
        </div>

        {/* Editable fields */}
        {editing ? (
          <div style={{ display:'grid', gridTemplateColumns:'1fr 1fr', gap:12 }}>
            <div className="form-group">
              <label className="form-label">First Name</label>
              <input className="form-input" value={form.firstName} onChange={e => setForm(p=>({...p,firstName:e.target.value}))} />
            </div>
            <div className="form-group">
              <label className="form-label">Last Name</label>
              <input className="form-input" value={form.lastName} onChange={e => setForm(p=>({...p,lastName:e.target.value}))} />
            </div>
            <div className="form-group">
              <label className="form-label">Location</label>
              <input className="form-input" value={form.location} placeholder="City, State"
                onChange={e => setForm(p=>({...p,location:e.target.value}))} />
            </div>
            <div className="form-group">
              <label className="form-label">Phone Number</label>
              <input className="form-input" value={form.phoneNumber} placeholder="+91-9000000000"
                onChange={e => setForm(p=>({...p,phoneNumber:e.target.value}))} />
            </div>
          </div>
        ) : (
          <div style={{ display:'grid', gridTemplateColumns:'1fr 1fr', gap:12 }}>
            {[
              ['Location', profile?.location],
              ['Phone', profile?.phoneNumber],
            ].map(([label, value]) => (
              <div key={label} style={{ background:'var(--bg-secondary)', borderRadius:'var(--radius-md)', padding:'12px 14px' }}>
                <div style={{ fontSize:'.7rem', textTransform:'uppercase', letterSpacing:'.06em', color:'var(--text-muted)', marginBottom:4 }}>{label}</div>
                <div style={{ fontWeight:500, fontSize:'.875rem' }}>{value || '—'}</div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Security card */}
      <div className="card">
        <h3 style={{ marginBottom:14, fontSize:'.95rem' }}>Security</h3>
        <div style={{ display:'flex', justifyContent:'space-between', alignItems:'center', padding:'12px 0', borderBottom:'1px solid var(--border)' }}>
          <span style={{ fontSize:'.875rem' }}>Account Status</span>
          <span className={`badge ${profile?.active ? 'badge-normal' : 'badge-suspicious'}`}>
            {profile?.active ? 'Active' : 'Inactive'}
          </span>
        </div>
        <div style={{ display:'flex', justifyContent:'space-between', alignItems:'center', padding:'12px 0' }}>
          <span style={{ fontSize:'.875rem' }}>Blacklist Status</span>
          <span className={`badge ${profile?.blacklisted ? 'badge-high_risk' : 'badge-normal'}`}>
            {profile?.blacklisted ? 'Blacklisted' : 'Clean'}
          </span>
        </div>
      </div>
    </div>
  )
}
