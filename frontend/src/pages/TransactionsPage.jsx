import React, { useState, useEffect } from 'react'
import { transactionsAPI } from '../services/api'
import { useAuth } from '../context/AuthContext'
import { formatCurrency, formatDate, getStatusBadgeClass, getStatusLabel, getErrorMessage } from '../utils/helpers'
import toast from 'react-hot-toast'
import { Plus, Search, X, ChevronDown } from 'lucide-react'

const TXN_TYPES = ['TRANSFER','DEPOSIT','WITHDRAWAL','PAYMENT','REFUND']
const STATUSES   = ['ALL','NORMAL','SUSPICIOUS','HIGH_RISK']

export default function TransactionsPage() {
  const { isAdmin } = useAuth()
  const [transactions, setTxns] = useState([])
  const [filtered, setFiltered] = useState([])
  const [loading, setLoading]   = useState(true)
  const [search, setSearch]     = useState('')
  const [statusFilter, setStatusFilter] = useState('ALL')
  const [showModal, setShowModal] = useState(false)
  const [selectedTxn, setSelectedTxn] = useState(null)

  useEffect(() => { loadTxns() }, [])

  useEffect(() => {
    let res = [...transactions]
    if (statusFilter !== 'ALL') res = res.filter(t => t.status === statusFilter)
    if (search) {
      const q = search.toLowerCase()
      res = res.filter(t =>
        t.referenceId?.toLowerCase().includes(q) ||
        t.senderName?.toLowerCase().includes(q) ||
        t.receiverName?.toLowerCase().includes(q) ||
        t.senderAccountNumber?.includes(q) ||
        t.receiverAccountNumber?.includes(q)
      )
    }
    setFiltered(res)
  }, [transactions, search, statusFilter])

  async function loadTxns() {
    setLoading(true)
    try {
      const res = isAdmin ? await transactionsAPI.getAll() : await transactionsAPI.getMy()
      setTxns(res.data.data || [])
    } catch (e) { toast.error(getErrorMessage(e)) }
    finally { setLoading(false) }
  }

  return (
    <div>
      <div className="page-header">
        <div className="page-header-left">
          <h2>Transactions</h2>
          <p>{filtered.length} of {transactions.length} transactions</p>
        </div>
        <button id="new-txn-btn" className="btn btn-primary" onClick={() => setShowModal(true)}>
          <Plus size={16} /> New Transaction
        </button>
      </div>

      {/* Filters */}
      <div className="filter-bar">
        <div className="search-input-wrap" style={{ flex: 1 }}>
          <Search className="search-icon" size={15} />
          <input id="txn-search" className="form-input search-input" placeholder="Search by reference, name, account…"
            value={search} onChange={e => setSearch(e.target.value)} />
        </div>
        <select id="status-filter" className="form-select filter-select"
          value={statusFilter} onChange={e => setStatusFilter(e.target.value)}>
          {STATUSES.map(s => <option key={s} value={s}>{s === 'ALL' ? 'All Statuses' : s.replace('_',' ')}</option>)}
        </select>
        <button className="btn btn-outline btn-sm" onClick={loadTxns}>↻ Refresh</button>
      </div>

      {/* Table */}
      <div className="card" style={{ padding: 0 }}>
        {loading ? (
          <div className="page-loader"><div className="spinner" /></div>
        ) : filtered.length === 0 ? (
          <div className="empty-state">
            <div className="empty-state-icon">💳</div>
            <h3>No transactions found</h3>
            <p>Try adjusting your search or filters.</p>
          </div>
        ) : (
          <div className="table-wrapper">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Reference ID</th>
                  <th>Type</th>
                  <th>Sender</th>
                  <th>Receiver</th>
                  <th>Amount</th>
                  <th>Status</th>
                  <th>Date & Time</th>
                  <th>Details</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map(t => (
                  <tr key={t.id}>
                    <td><code style={{ fontSize: '.75rem' }}>{t.referenceId}</code></td>
                    <td><span style={{ fontSize: '.75rem', color: 'var(--text-muted)', textTransform: 'uppercase' }}>{t.type}</span></td>
                    <td>
                      <div style={{ fontWeight: 500 }}>{t.senderName}</div>
                      <div style={{ fontSize: '.7rem', color: 'var(--text-muted)', fontFamily: 'var(--font-mono)' }}>{t.senderAccountNumber}</div>
                    </td>
                    <td>
                      <div style={{ fontWeight: 500 }}>{t.receiverName}</div>
                      <div style={{ fontSize: '.7rem', color: 'var(--text-muted)', fontFamily: 'var(--font-mono)' }}>{t.receiverAccountNumber}</div>
                    </td>
                    <td style={{ fontWeight: 700, color: 'var(--text-primary)' }}>{formatCurrency(t.amount)}</td>
                    <td><span className={getStatusBadgeClass(t.status)}>{getStatusLabel(t.status)}</span></td>
                    <td className="text-muted text-sm">{formatDate(t.timestamp)}</td>
                    <td>
                      <button className="btn btn-outline btn-sm" onClick={() => setSelectedTxn(t)}>
                        View
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* New Transaction Modal */}
      {showModal && <NewTransactionModal onClose={() => setShowModal(false)} onSuccess={() => { setShowModal(false); loadTxns() }} />}

      {/* Detail Modal */}
      {selectedTxn && <TransactionDetailModal txn={selectedTxn} onClose={() => setSelectedTxn(null)} />}
    </div>
  )
}

// ── New Transaction Modal ─────────────────────────────────────────────────────
function NewTransactionModal({ onClose, onSuccess }) {
  const [form, setForm] = useState({ amount: '', receiverAccountNumber: '', type: 'TRANSFER', description: '', senderLocation: '' })
  const [loading, setLoading] = useState(false)
  const [error, setError]     = useState('')

  const handleChange = e => setForm(p => ({ ...p, [e.target.name]: e.target.value }))

  const handleSubmit = async e => {
    e.preventDefault()
    if (!form.amount || !form.receiverAccountNumber) { setError('Amount and receiver account are required'); return }
    setLoading(true); setError('')
    try {
      const res = await transactionsAPI.create({ ...form, amount: parseFloat(form.amount) })
      const txn = res.data.data
      const statusMsg = txn.status === 'HIGH_RISK' ? '🚨 HIGH RISK flagged!' : txn.status === 'SUSPICIOUS' ? '⚠️ Marked suspicious' : '✅ Transaction completed'
      toast.success(statusMsg)
      onSuccess()
    } catch (err) { setError(getErrorMessage(err)) }
    finally { setLoading(false) }
  }

  return (
    <div style={{ position:'fixed', inset:0, background:'rgba(0,0,0,.7)', display:'flex', alignItems:'center', justifyContent:'center', zIndex:200 }}>
      <div style={{ background:'var(--bg-card)', border:'1px solid var(--border)', borderRadius:'var(--radius-lg)', padding:'28px', width:'100%', maxWidth:'480px', maxHeight:'90vh', overflowY:'auto' }}>
        <div style={{ display:'flex', justifyContent:'space-between', alignItems:'center', marginBottom:20 }}>
          <h3>New Transaction</h3>
          <button onClick={onClose} style={{ background:'none', border:'none', cursor:'pointer', color:'var(--text-muted)' }}><X size={20}/></button>
        </div>

        {error && <div className="alert alert-error">{error}</div>}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label form-required">Amount (₹)</label>
            <input id="txn-amount" name="amount" type="number" step="0.01" min="0.01" className="form-input"
              placeholder="e.g. 50000" value={form.amount} onChange={handleChange} />
            <span className="form-error" style={{ color:'var(--text-muted)', fontSize:'.7rem' }}>
              ⚠️ Amounts &gt; ₹1,00,000 will trigger fraud analysis
            </span>
          </div>

          <div className="form-group">
            <label className="form-label form-required">Receiver Account Number</label>
            <input id="receiver-account" name="receiverAccountNumber" className="form-input"
              placeholder="e.g. AC123456789012" value={form.receiverAccountNumber} onChange={handleChange} />
          </div>

          <div className="form-group">
            <label className="form-label form-required">Transaction Type</label>
            <select id="txn-type" name="type" className="form-select" value={form.type} onChange={handleChange}>
              {TXN_TYPES.map(t => <option key={t} value={t}>{t}</option>)}
            </select>
          </div>

          <div className="form-group">
            <label className="form-label">Description</label>
            <input id="txn-desc" name="description" className="form-input"
              placeholder="e.g. Monthly rent" value={form.description} onChange={handleChange} />
          </div>

          <div className="form-group">
            <label className="form-label">Current Location (optional)</label>
            <input id="txn-location" name="senderLocation" className="form-input"
              placeholder="e.g. Delhi, India" value={form.senderLocation} onChange={handleChange} />
          </div>

          <div style={{ display:'flex', gap:10, marginTop:8 }}>
            <button type="button" className="btn btn-outline" style={{ flex:1 }} onClick={onClose}>Cancel</button>
            <button id="submit-txn" type="submit" className="btn btn-primary" style={{ flex:1, justifyContent:'center' }} disabled={loading}>
              {loading ? <><span className="spinner" style={{ width:14, height:14 }}/> Processing…</> : 'Send Transaction'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

// ── Transaction Detail Modal ──────────────────────────────────────────────────
function TransactionDetailModal({ txn, onClose }) {
  return (
    <div style={{ position:'fixed', inset:0, background:'rgba(0,0,0,.7)', display:'flex', alignItems:'center', justifyContent:'center', zIndex:200 }}>
      <div style={{ background:'var(--bg-card)', border:'1px solid var(--border)', borderRadius:'var(--radius-lg)', padding:'28px', width:'100%', maxWidth:'520px', maxHeight:'90vh', overflowY:'auto' }}>
        <div style={{ display:'flex', justifyContent:'space-between', alignItems:'center', marginBottom:20 }}>
          <h3>Transaction Details</h3>
          <button onClick={onClose} style={{ background:'none', border:'none', cursor:'pointer', color:'var(--text-muted)' }}><X size={20}/></button>
        </div>

        <div style={{ display:'flex', justifyContent:'space-between', alignItems:'flex-start', marginBottom:20 }}>
          <code style={{ fontSize:'.8rem', color:'var(--text-muted)' }}>{txn.referenceId}</code>
          <span className={getStatusBadgeClass(txn.status)}>{getStatusLabel(txn.status)}</span>
        </div>

        <div style={{ fontSize:'2rem', fontWeight:800, marginBottom:20 }}>{formatCurrency(txn.amount)}</div>

        {[
          ['From', `${txn.senderName} (${txn.senderAccountNumber})`],
          ['To', `${txn.receiverName} (${txn.receiverAccountNumber})`],
          ['Type', txn.type],
          ['Location', txn.senderLocation || '—'],
          ['Description', txn.description || '—'],
          ['Timestamp', formatDate(txn.timestamp)],
        ].map(([label, value]) => (
          <div key={label} style={{ display:'flex', justifyContent:'space-between', padding:'10px 0', borderBottom:'1px solid var(--border)', fontSize:'.875rem' }}>
            <span style={{ color:'var(--text-muted)' }}>{label}</span>
            <span style={{ fontWeight:500, textAlign:'right', maxWidth:'60%' }}>{value}</span>
          </div>
        ))}

        {txn.fraudFlags?.length > 0 && (
          <div style={{ marginTop:16 }}>
            <h4 style={{ marginBottom:10, color:'var(--red)', fontSize:'.9rem' }}>🚨 Fraud Flags ({txn.fraudFlags.length})</h4>
            {txn.fraudFlags.map(f => (
              <div key={f.id} style={{ background:'var(--red-glow)', border:'1px solid rgba(239,68,68,.3)', borderRadius:'var(--radius-md)', padding:'10px 14px', marginBottom:8 }}>
                <div style={{ fontWeight:600, fontSize:'.8rem', color:'var(--red)', textTransform:'uppercase' }}>{f.ruleType?.replace('_',' ')}</div>
                <div style={{ fontSize:'.8rem', marginTop:4, color:'var(--text-secondary)' }}>{f.description}</div>
              </div>
            ))}
          </div>
        )}

        <button className="btn btn-outline" style={{ width:'100%', justifyContent:'center', marginTop:16 }} onClick={onClose}>Close</button>
      </div>
    </div>
  )
}
