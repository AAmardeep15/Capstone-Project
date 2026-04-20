import React, { useState, useEffect } from 'react'
import { fraudAPI } from '../services/api'
import { formatCurrency, formatDate, getStatusBadgeClass, getStatusLabel, getRuleLabel, getErrorMessage } from '../utils/helpers'
import { useAuth } from '../context/AuthContext'
import toast from 'react-hot-toast'
import { ShieldAlert, Search, CheckCircle, X } from 'lucide-react'

const RULES = ['ALL','HIGH_AMOUNT','RAPID_TRANSACTIONS','UNUSUAL_LOCATION','BLACKLISTED_ACCOUNT']

export default function FraudAlertsPage() {
  const { isAdmin } = useAuth()
  const [flags, setFlags]          = useState([])
  const [filtered, setFiltered]    = useState([])
  const [loading, setLoading]      = useState(true)
  const [search, setSearch]        = useState('')
  const [ruleFilter, setRuleFilter] = useState('ALL')
  const [reviewedFilter, setReviewedFilter] = useState('ALL')
  const [selectedFlag, setSelectedFlag] = useState(null)

  useEffect(() => { loadFlags() }, [])

  useEffect(() => {
    let res = [...flags]
    if (ruleFilter !== 'ALL') res = res.filter(f => f.ruleType === ruleFilter)
    if (reviewedFilter === 'PENDING') res = res.filter(f => !f.reviewed)
    if (reviewedFilter === 'REVIEWED') res = res.filter(f => f.reviewed)
    if (search) {
      const q = search.toLowerCase()
      res = res.filter(f => f.referenceId?.toLowerCase().includes(q) || f.description?.toLowerCase().includes(q))
    }
    setFiltered(res)
  }, [flags, ruleFilter, reviewedFilter, search])

  async function loadFlags() {
    setLoading(true)
    try {
      const res = await fraudAPI.getAllFlags()
      setFlags(res.data.data || [])
    } catch (e) { toast.error(getErrorMessage(e)) }
    finally { setLoading(false) }
  }

  async function handleReview(flagId, notes = '') {
    try {
      await fraudAPI.reviewFlag(flagId, notes)
      toast.success('Flag marked as reviewed')
      setSelectedFlag(null)
      loadFlags()
    } catch (e) { toast.error(getErrorMessage(e)) }
  }

  const pendingCount = flags.filter(f => !f.reviewed).length

  return (
    <div>
      <div className="page-header">
        <div className="page-header-left">
          <h2>Fraud Alerts <span style={{ fontSize:'1rem', color:'var(--red)' }}>({pendingCount} pending)</span></h2>
          <p>All flagged transactions requiring investigation</p>
        </div>
        <button className="btn btn-outline btn-sm" onClick={loadFlags}>↻ Refresh</button>
      </div>

      {/* Stat mini-cards */}
      <div style={{ display:'grid', gridTemplateColumns:'repeat(auto-fit, minmax(140px,1fr))', gap:12, marginBottom:20 }}>
        {[
          { label:'Total Flags', val: flags.length, color:'var(--accent)' },
          { label:'Pending', val: pendingCount, color:'var(--red)' },
          { label:'Reviewed', val: flags.filter(f => f.reviewed).length, color:'var(--green)' },
          { label:'High Risk', val: flags.filter(f => f.riskLevel === 'HIGH_RISK').length, color:'var(--red)' },
        ].map(s => (
          <div key={s.label} className="card card-sm" style={{ textAlign:'center' }}>
            <div style={{ fontSize:'1.5rem', fontWeight:800, color:s.color }}>{s.val}</div>
            <div style={{ fontSize:'.75rem', color:'var(--text-muted)' }}>{s.label}</div>
          </div>
        ))}
      </div>

      {/* Filters */}
      <div className="filter-bar">
        <div className="search-input-wrap" style={{ flex:1 }}>
          <Search className="search-icon" size={15}/>
          <input className="form-input search-input" placeholder="Search by reference or description…"
            value={search} onChange={e => setSearch(e.target.value)} />
        </div>
        <select className="form-select filter-select" value={ruleFilter} onChange={e => setRuleFilter(e.target.value)}>
          {RULES.map(r => <option key={r} value={r}>{r === 'ALL' ? 'All Rules' : getRuleLabel(r)}</option>)}
        </select>
        <select className="form-select filter-select" value={reviewedFilter} onChange={e => setReviewedFilter(e.target.value)}>
          <option value="ALL">All Statuses</option>
          <option value="PENDING">Pending</option>
          <option value="REVIEWED">Reviewed</option>
        </select>
      </div>

      {/* Table */}
      <div className="card" style={{ padding:0 }}>
        {loading ? (
          <div className="page-loader"><div className="spinner"/></div>
        ) : filtered.length === 0 ? (
          <div className="empty-state">
            <div className="empty-state-icon"><ShieldAlert size={48}/></div>
            <h3>No fraud flags found</h3>
            <p>{flags.length === 0 ? 'The system has not detected any suspicious activity.' : 'Try adjusting your filters.'}</p>
          </div>
        ) : (
          <div className="table-wrapper">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Transaction Ref</th>
                  <th>Rule Triggered</th>
                  <th>Risk Level</th>
                  <th>Description</th>
                  <th>Flagged At</th>
                  <th>Status</th>
                  {isAdmin && <th>Action</th>}
                </tr>
              </thead>
              <tbody>
                {filtered.map(f => (
                  <tr key={f.id}>
                    <td><code style={{ fontSize:'.75rem' }}>{f.referenceId}</code></td>
                    <td>
                      <span style={{ fontSize:'.75rem', fontWeight:600, color:'var(--yellow)', background:'var(--yellow-glow)', padding:'3px 8px', borderRadius:999 }}>
                        {getRuleLabel(f.ruleType)}
                      </span>
                    </td>
                    <td><span className={getStatusBadgeClass(f.riskLevel)}>{getStatusLabel(f.riskLevel)}</span></td>
                    <td style={{ maxWidth:260, fontSize:'.8rem', color:'var(--text-secondary)' }}>
                      <span title={f.description}>{f.description?.length > 80 ? f.description.substring(0,80)+'…' : f.description}</span>
                    </td>
                    <td className="text-muted text-sm">{formatDate(f.flaggedAt)}</td>
                    <td>
                      {f.reviewed
                        ? <span style={{ color:'var(--green)', fontSize:'.75rem', display:'flex', alignItems:'center', gap:4 }}><CheckCircle size={14}/> Reviewed</span>
                        : <span style={{ color:'var(--red)', fontSize:'.75rem' }}>⏳ Pending</span>}
                    </td>
                    {isAdmin && (
                      <td>
                        <button className="btn btn-outline btn-sm" onClick={() => setSelectedFlag(f)}>
                          {f.reviewed ? 'View' : 'Review'}
                        </button>
                      </td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {selectedFlag && (
        <ReviewModal flag={selectedFlag} onClose={() => setSelectedFlag(null)} onReview={handleReview}/>
      )}
    </div>
  )
}

function ReviewModal({ flag, onClose, onReview }) {
  const [notes, setNotes] = useState(flag.reviewNotes || '')

  return (
    <div style={{ position:'fixed', inset:0, background:'rgba(0,0,0,.7)', display:'flex', alignItems:'center', justifyContent:'center', zIndex:200 }}>
      <div style={{ background:'var(--bg-card)', border:'1px solid var(--border)', borderRadius:'var(--radius-lg)', padding:28, width:'100%', maxWidth:480 }}>
        <div style={{ display:'flex', justifyContent:'space-between', alignItems:'center', marginBottom:16 }}>
          <h3>Review Fraud Flag</h3>
          <button onClick={onClose} style={{ background:'none', border:'none', cursor:'pointer', color:'var(--text-muted)' }}><X size={20}/></button>
        </div>

        <div style={{ marginBottom:16 }}>
          <div style={{ display:'flex', justifyContent:'space-between', marginBottom:8 }}>
            <span className="text-muted text-sm">Rule</span>
            <span style={{ fontWeight:600 }}>{getRuleLabel(flag.ruleType)}</span>
          </div>
          <div style={{ display:'flex', justifyContent:'space-between', marginBottom:8 }}>
            <span className="text-muted text-sm">Risk Level</span>
            <span className={getStatusBadgeClass(flag.riskLevel)}>{getStatusLabel(flag.riskLevel)}</span>
          </div>
          <div style={{ display:'flex', justifyContent:'space-between', marginBottom:8 }}>
            <span className="text-muted text-sm">Reference</span>
            <code style={{ fontSize:'.75rem' }}>{flag.referenceId}</code>
          </div>
        </div>

        <div style={{ background:'rgba(239,68,68,.08)', border:'1px solid rgba(239,68,68,.2)', borderRadius:'var(--radius-md)', padding:'12px 14px', marginBottom:16, fontSize:'.85rem', color:'var(--text-secondary)' }}>
          {flag.description}
        </div>

        {!flag.reviewed && (
          <div className="form-group">
            <label className="form-label">Analyst Notes</label>
            <textarea className="form-textarea" rows={3} value={notes}
              onChange={e => setNotes(e.target.value)} placeholder="Add review notes…"
              style={{ resize:'vertical' }}/>
          </div>
        )}

        {flag.reviewNotes && <div className="alert alert-success"><CheckCircle size={14}/> {flag.reviewNotes}</div>}

        <div style={{ display:'flex', gap:10, marginTop:8 }}>
          <button className="btn btn-outline" style={{ flex:1 }} onClick={onClose}>Close</button>
          {!flag.reviewed && (
            <button className="btn btn-success" style={{ flex:1, justifyContent:'center' }} onClick={() => onReview(flag.id, notes)}>
              <CheckCircle size={14}/> Mark Reviewed
            </button>
          )}
        </div>
      </div>
    </div>
  )
}
