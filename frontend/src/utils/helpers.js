// ── Status helpers ────────────────────────────────────────────────────────────

export function getStatusBadgeClass(status) {
  switch (status?.toUpperCase()) {
    case 'NORMAL':    return 'badge badge-normal'
    case 'SUSPICIOUS': return 'badge badge-suspicious'
    case 'HIGH_RISK': return 'badge badge-high_risk'
    default: return 'badge'
  }
}

export function getStatusLabel(status) {
  switch (status?.toUpperCase()) {
    case 'NORMAL':    return '✓ Normal'
    case 'SUSPICIOUS': return '⚠ Suspicious'
    case 'HIGH_RISK': return '🚨 High Risk'
    default: return status
  }
}

export function getRoleLabel(role) {
  return role === 'ROLE_ADMIN' ? 'Admin' : 'User'
}

// ── Currency formatting ──────────────────────────────────────────────────────
export function formatCurrency(amount) {
  if (amount == null) return '—'
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    minimumFractionDigits: 2,
  }).format(amount)
}

// ── Date formatting ──────────────────────────────────────────────────────────
export function formatDate(dateStr) {
  if (!dateStr) return '—'
  return new Date(dateStr).toLocaleString('en-IN', {
    day: '2-digit', month: 'short', year: 'numeric',
    hour: '2-digit', minute: '2-digit',
  })
}

export function formatDateShort(dateStr) {
  if (!dateStr) return '—'
  return new Date(dateStr).toLocaleDateString('en-IN', {
    day: '2-digit', month: 'short', year: 'numeric',
  })
}

// ── Rule type label mapping ──────────────────────────────────────────────────
export function getRuleLabel(rule) {
  const map = {
    HIGH_AMOUNT:          'High Amount',
    RAPID_TRANSACTIONS:   'Rapid Transactions',
    UNUSUAL_LOCATION:     'Unusual Location',
    BLACKLISTED_ACCOUNT:  'Blacklisted Account',
    MULTIPLE_RULES:       'Multiple Rules',
  }
  return map[rule] || rule
}

// ── Helper to extract error message ─────────────────────────────────────────
export function getErrorMessage(err) {
  return err?.response?.data?.message || err?.message || 'An error occurred'
}

// ── Initials from name ───────────────────────────────────────────────────────
export function getInitials(name) {
  if (!name) return '?'
  return name.split(' ').map(p => p[0]).join('').toUpperCase().slice(0, 2)
}
