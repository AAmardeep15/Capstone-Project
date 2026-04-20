import React, { useState, useEffect } from 'react'
import { useAuth } from '../context/AuthContext'
import { fraudAPI, transactionsAPI } from '../services/api'
import { formatCurrency, formatDate, getStatusBadgeClass, getStatusLabel, getRuleLabel } from '../utils/helpers'
import {
  BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer,
  PieChart, Pie, Cell, Legend
} from 'recharts'
import { TrendingUp, ShieldAlert, Users, ArrowLeftRight, AlertTriangle, CheckCircle } from 'lucide-react'

const COLORS = ['#10b981', '#f59e0b', '#ef4444', '#a855f7', '#3b82f6']

export default function DashboardPage() {
  const { isAdmin, user } = useAuth()
  const [stats, setStats]   = useState(null)
  const [recent, setRecent] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => { loadData() }, [])

  async function loadData() {
    setLoading(true)
    try {
      if (isAdmin) {
        const [statsRes, txnRes] = await Promise.all([
          fraudAPI.getDashboardStats(),
          transactionsAPI.getAll(),
        ])
        setStats(statsRes.data.data)
        setRecent((txnRes.data.data || []).slice(0, 8))
      } else {
        const txnRes = await transactionsAPI.getMy()
        const txns   = txnRes.data.data || []
        setRecent(txns.slice(0, 8))
        // Compute mini-stats from user's own transactions
        setStats({
          totalTransactions:    txns.length,
          normalTransactions:   txns.filter(t => t.status === 'NORMAL').length,
          suspiciousTransactions: txns.filter(t => t.status === 'SUSPICIOUS').length,
          highRiskTransactions: txns.filter(t => t.status === 'HIGH_RISK').length,
        })
      }
    } catch (e) { console.error(e) }
    finally { setLoading(false) }
  }

  if (loading) return <div className="page-loader"><div className="spinner" /></div>

  const pieData = stats ? [
    { name: 'Normal',    value: stats.normalTransactions || 0 },
    { name: 'Suspicious', value: stats.suspiciousTransactions || 0 },
    { name: 'High Risk', value: stats.highRiskTransactions || 0 },
  ] : []

  const ruleData = stats?.flagsByRuleType
    ? Object.entries(stats.flagsByRuleType).map(([k, v]) => ({ name: getRuleLabel(k), count: Number(v) }))
    : []

  return (
    <div>
      <div className="page-header">
        <div className="page-header-left">
          <h2>Welcome back, {user?.fullName?.split(' ')[0]} 👋</h2>
          <p>{isAdmin ? 'System-wide fraud analytics overview' : 'Your transaction activity summary'}</p>
        </div>
        <button className="btn btn-outline btn-sm" onClick={loadData}>↻ Refresh</button>
      </div>

      {/* Stat Cards */}
      <div className="stat-grid">
        <div className="stat-card">
          <div className="stat-icon" style={{ background: 'var(--accent-glow)' }}>
            <ArrowLeftRight size={20} color="var(--accent)" />
          </div>
          <div className="stat-label">Total Transactions</div>
          <div className="stat-value">{stats?.totalTransactions ?? 0}</div>
          {isAdmin && <div className="stat-delta">Vol: {formatCurrency(stats?.totalTransactionVolume)}</div>}
        </div>

        <div className="stat-card green">
          <div className="stat-icon" style={{ background: 'var(--green-glow)' }}>
            <CheckCircle size={20} color="var(--green)" />
          </div>
          <div className="stat-label">Normal</div>
          <div className="stat-value" style={{ color: 'var(--green)' }}>{stats?.normalTransactions ?? 0}</div>
        </div>

        <div className="stat-card yellow">
          <div className="stat-icon" style={{ background: 'var(--yellow-glow)' }}>
            <AlertTriangle size={20} color="var(--yellow)" />
          </div>
          <div className="stat-label">Suspicious</div>
          <div className="stat-value" style={{ color: 'var(--yellow)' }}>{stats?.suspiciousTransactions ?? 0}</div>
        </div>

        <div className="stat-card red">
          <div className="stat-icon" style={{ background: 'var(--red-glow)' }}>
            <ShieldAlert size={20} color="var(--red)" />
          </div>
          <div className="stat-label">High Risk</div>
          <div className="stat-value" style={{ color: 'var(--red)' }}>{stats?.highRiskTransactions ?? 0}</div>
        </div>

        {isAdmin && (
          <>
            <div className="stat-card purple">
              <div className="stat-icon" style={{ background: 'rgba(168,85,247,.2)' }}>
                <Users size={20} color="var(--purple)" />
              </div>
              <div className="stat-label">Total Users</div>
              <div className="stat-value" style={{ color: 'var(--purple)' }}>{stats?.totalUsers ?? 0}</div>
              <div className="stat-delta">Blacklisted: {stats?.blacklistedUsers ?? 0}</div>
            </div>

            <div className="stat-card red">
              <div className="stat-icon" style={{ background: 'var(--red-glow)' }}>
                <AlertTriangle size={20} color="var(--red)" />
              </div>
              <div className="stat-label">Unreviewed Flags</div>
              <div className="stat-value" style={{ color: 'var(--red)' }}>{stats?.unreviewedFlags ?? 0}</div>
              <div className="stat-delta">of {stats?.totalFraudFlags ?? 0} total</div>
            </div>
          </>
        )}
      </div>

      {/* Charts row */}
      {stats && (
        <div style={{ display: 'grid', gridTemplateColumns: isAdmin ? '1fr 1fr' : '1fr', gap: 16, marginBottom: 24 }}>
          {/* Pie chart */}
          <div className="card">
            <div className="card-header">
              <h3>Transaction Risk Distribution</h3>
            </div>
            <div className="chart-container">
              <ResponsiveContainer>
                <PieChart>
                  <Pie data={pieData} dataKey="value" nameKey="name" cx="50%" cy="50%" outerRadius={90} label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}>
                    {pieData.map((_, i) => <Cell key={i} fill={COLORS[i]} />)}
                  </Pie>
                  <Tooltip contentStyle={{ background: 'var(--bg-card)', border: '1px solid var(--border)', borderRadius: 8, color: 'var(--text-primary)' }} />
                  <Legend />
                </PieChart>
              </ResponsiveContainer>
            </div>
          </div>

          {/* Bar chart — admin only */}
          {isAdmin && ruleData.length > 0 && (
            <div className="card">
              <div className="card-header"><h3>Flags by Fraud Rule</h3></div>
              <div className="chart-container">
                <ResponsiveContainer>
                  <BarChart data={ruleData} margin={{ left: -20 }}>
                    <XAxis dataKey="name" tick={{ fill: 'var(--text-muted)', fontSize: 11 }} />
                    <YAxis tick={{ fill: 'var(--text-muted)', fontSize: 11 }} />
                    <Tooltip contentStyle={{ background: 'var(--bg-card)', border: '1px solid var(--border)', borderRadius: 8, color: 'var(--text-primary)' }} />
                    <Bar dataKey="count" fill="var(--accent)" radius={[4,4,0,0]} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>
          )}
        </div>
      )}

      {/* Recent transactions */}
      <div className="card">
        <div className="card-header">
          <h3>Recent Transactions</h3>
          <span className="text-muted text-sm">{recent.length} entries</span>
        </div>
        {recent.length === 0 ? (
          <div className="empty-state">
            <div className="empty-state-icon">💳</div>
            <h3>No transactions yet</h3>
            <p>Transactions will appear here once initiated.</p>
          </div>
        ) : (
          <div className="table-wrapper">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Reference</th>
                  <th>Sender</th>
                  <th>Receiver</th>
                  <th>Amount</th>
                  <th>Status</th>
                  <th>Date</th>
                </tr>
              </thead>
              <tbody>
                {recent.map(t => (
                  <tr key={t.id}>
                    <td><code>{t.referenceId}</code></td>
                    <td>{t.senderName}</td>
                    <td>{t.receiverName}</td>
                    <td style={{ fontWeight: 600 }}>{formatCurrency(t.amount)}</td>
                    <td><span className={getStatusBadgeClass(t.status)}>{getStatusLabel(t.status)}</span></td>
                    <td className="text-muted text-sm">{formatDate(t.timestamp)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  )
}
