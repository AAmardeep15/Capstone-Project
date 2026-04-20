import React, { useState, useEffect } from 'react'
import { usersAPI, fraudAPI } from '../services/api'
import { formatDate, getRoleLabel, getErrorMessage, getInitials } from '../utils/helpers'
import toast from 'react-hot-toast'
import { Search, UserX, UserCheck, Trash2, Shield, Plus, X } from 'lucide-react'

export default function AdminPanel() {
  const [users, setUsers]             = useState([])
  const [filtered, setFiltered]       = useState([])
  const [search, setSearch]           = useState('')
  const [loading, setLoading]         = useState(true)
  const [blacklistAcct, setBlacklistAcct] = useState('')
  const [blacklistReason, setBlacklistReason] = useState('')
  const [blacklist, setBlacklist]     = useState([])
  const [activeTab, setActiveTab]     = useState('users')
  const [addingBL, setAddingBL]       = useState(false)

  useEffect(() => { loadAll() }, [])
  useEffect(() => {
    const q = search.toLowerCase()
    setFiltered(users.filter(u =>
      u.fullName?.toLowerCase().includes(q) ||
      u.email?.toLowerCase().includes(q) ||
      u.accountNumber?.includes(q)
    ))
  }, [users, search])

  async function loadAll() {
    setLoading(true)
    try {
      const [uRes, blRes] = await Promise.all([usersAPI.getAll(), fraudAPI.getBlacklist()])
      setUsers(uRes.data.data || [])
      setBlacklist(blRes.data.data || [])
    } catch (e) { toast.error(getErrorMessage(e)) }
    finally { setLoading(false) }
  }

  async function toggleBlacklist(user) {
    try {
      await usersAPI.blacklist(user.id, !user.blacklisted)
      toast.success(`${user.fullName} ${user.blacklisted ? 'removed from' : 'added to'} blacklist`)
      loadAll()
    } catch (e) { toast.error(getErrorMessage(e)) }
  }

  async function deleteUser(user) {
    if (!window.confirm(`Deactivate ${user.fullName}?`)) return
    try {
      await usersAPI.delete(user.id)
      toast.success(`${user.fullName} deactivated`)
      loadAll()
    } catch (e) { toast.error(getErrorMessage(e)) }
  }

  async function addToBlacklist() {
    if (!blacklistAcct.trim()) { toast.error('Account number required'); return }
    setAddingBL(true)
    try {
      await fraudAPI.addBlacklist({ accountNumber: blacklistAcct, reason: blacklistReason })
      toast.success(`${blacklistAcct} blacklisted`)
      setBlacklistAcct(''); setBlacklistReason('')
      loadAll()
    } catch (e) { toast.error(getErrorMessage(e)) }
    finally { setAddingBL(false) }
  }

  async function removeFromBlacklist(acct) {
    try {
      await fraudAPI.removeBlacklist(acct)
      toast.success(`${acct} removed from blacklist`)
      loadAll()
    } catch (e) { toast.error(getErrorMessage(e)) }
  }

  const tabStyle = active => ({
    padding: '8px 18px', borderRadius: 'var(--radius-md)', fontWeight: 600, fontSize: '.875rem',
    cursor: 'pointer', border: 'none', transition: 'all var(--transition)',
    background: active ? 'var(--accent)' : 'transparent',
    color: active ? '#fff' : 'var(--text-muted)',
  })

  return (
    <div>
      <div className="page-header">
        <div className="page-header-left">
          <h2>Admin Panel</h2>
          <p>Manage users and blacklisted accounts</p>
        </div>
        <div style={{ display:'flex', gap:8 }}>
          <div style={{ display:'flex', background:'var(--bg-card)', border:'1px solid var(--border)', borderRadius:'var(--radius-md)', padding:4, gap:4 }}>
            <button style={tabStyle(activeTab==='users')} onClick={() => setActiveTab('users')}>Users ({users.length})</button>
            <button style={tabStyle(activeTab==='blacklist')} onClick={() => setActiveTab('blacklist')}>Blacklist ({blacklist.length})</button>
          </div>
          <button className="btn btn-outline btn-sm" onClick={loadAll}>↻</button>
        </div>
      </div>

      {/* Users Tab */}
      {activeTab === 'users' && (
        <>
          <div className="filter-bar">
            <div className="search-input-wrap" style={{ flex:1 }}>
              <Search className="search-icon" size={15}/>
              <input className="form-input search-input" placeholder="Search users by name, email, account…"
                value={search} onChange={e => setSearch(e.target.value)} />
            </div>
          </div>

          <div className="card" style={{ padding:0 }}>
            {loading ? <div className="page-loader"><div className="spinner"/></div> : (
              <div className="table-wrapper">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>User</th>
                      <th>Account</th>
                      <th>Role</th>
                      <th>Location</th>
                      <th>Status</th>
                      <th>Joined</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {filtered.map(u => (
                      <tr key={u.id}>
                        <td>
                          <div style={{ display:'flex', alignItems:'center', gap:10 }}>
                            <div className="user-avatar" style={{ width:34, height:34, fontSize:'.8rem' }}>{getInitials(u.fullName)}</div>
                            <div>
                              <div style={{ fontWeight:600, fontSize:'.875rem' }}>{u.fullName}</div>
                              <div style={{ fontSize:'.72rem', color:'var(--text-muted)' }}>{u.email}</div>
                            </div>
                          </div>
                        </td>
                        <td><code style={{ fontSize:'.75rem' }}>{u.accountNumber}</code></td>
                        <td>
                          <span className={`badge ${u.role === 'ROLE_ADMIN' ? 'badge-admin' : 'badge-user'}`}>
                            {getRoleLabel(u.role)}
                          </span>
                        </td>
                        <td style={{ fontSize:'.8rem', color:'var(--text-muted)' }}>{u.location || '—'}</td>
                        <td>
                          {u.blacklisted
                            ? <span className="badge badge-high_risk">Blacklisted</span>
                            : u.active
                              ? <span className="badge badge-normal">Active</span>
                              : <span className="badge badge-suspicious">Inactive</span>}
                        </td>
                        <td style={{ fontSize:'.8rem', color:'var(--text-muted)' }}>{formatDate(u.createdAt)}</td>
                        <td>
                          <div style={{ display:'flex', gap:6 }}>
                            <button className="btn btn-outline btn-sm" title={u.blacklisted ? 'Remove blacklist' : 'Blacklist user'}
                              onClick={() => toggleBlacklist(u)} style={{ color: u.blacklisted ? 'var(--green)' : 'var(--yellow)', borderColor: u.blacklisted ? 'var(--green)' : 'var(--yellow)' }}>
                              {u.blacklisted ? <UserCheck size={13}/> : <UserX size={13}/>}
                            </button>
                            <button className="btn btn-danger btn-sm" title="Deactivate user" onClick={() => deleteUser(u)}>
                              <Trash2 size={13}/>
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </>
      )}

      {/* Blacklist Tab */}
      {activeTab === 'blacklist' && (
        <>
          {/* Add to blacklist form */}
          <div className="card" style={{ marginBottom:16 }}>
            <h3 style={{ marginBottom:14, fontSize:'.95rem' }}>Blacklist Account</h3>
            <div style={{ display:'flex', gap:10, flexWrap:'wrap' }}>
              <input className="form-input" placeholder="Account number (e.g. AC123456789012)"
                value={blacklistAcct} onChange={e => setBlacklistAcct(e.target.value)} style={{ flex:2, minWidth:200 }} />
              <input className="form-input" placeholder="Reason (optional)"
                value={blacklistReason} onChange={e => setBlacklistReason(e.target.value)} style={{ flex:3, minWidth:200 }} />
              <button className="btn btn-danger" onClick={addToBlacklist} disabled={addingBL}>
                <Shield size={14}/> {addingBL ? 'Adding…' : 'Blacklist'}
              </button>
            </div>
          </div>

          <div className="card" style={{ padding:0 }}>
            {blacklist.length === 0 ? (
              <div className="empty-state">
                <div className="empty-state-icon"><Shield size={48}/></div>
                <h3>No blacklisted accounts</h3>
                <p>Use the form above to add accounts to the blacklist.</p>
              </div>
            ) : (
              <div className="table-wrapper">
                <table className="data-table">
                  <thead>
                    <tr><th>Account Number</th><th>Action</th></tr>
                  </thead>
                  <tbody>
                    {blacklist.map(acct => (
                      <tr key={acct}>
                        <td><code>{acct}</code></td>
                        <td>
                          <button className="btn btn-outline btn-sm" style={{ color:'var(--green)', borderColor:'var(--green)' }}
                            onClick={() => removeFromBlacklist(acct)}>
                            <X size={12}/> Remove
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </>
      )}
    </div>
  )
}
