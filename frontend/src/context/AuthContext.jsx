import React, { createContext, useContext, useState, useEffect, useCallback } from 'react'
import { authAPI } from '../services/api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser]       = useState(null)
  const [token, setToken]     = useState(localStorage.getItem('fcd_token'))
  const [loading, setLoading] = useState(true)

  // Restore user from localStorage on page reload
  useEffect(() => {
    const stored = localStorage.getItem('fcd_user')
    if (stored && token) {
      try { setUser(JSON.parse(stored)) }
      catch { logout() }
    }
    setLoading(false)
  }, [])

  const login = useCallback(async (email, password) => {
    const res = await authAPI.login({ email, password })
    const data = res.data.data
    localStorage.setItem('fcd_token', data.accessToken)
    localStorage.setItem('fcd_user', JSON.stringify(data))
    setToken(data.accessToken)
    setUser(data)
    return data
  }, [])

  const register = useCallback(async (payload) => {
    const res = await authAPI.register(payload)
    const data = res.data.data
    localStorage.setItem('fcd_token', data.accessToken)
    localStorage.setItem('fcd_user', JSON.stringify(data))
    setToken(data.accessToken)
    setUser(data)
    return data
  }, [])

  const logout = useCallback(() => {
    localStorage.removeItem('fcd_token')
    localStorage.removeItem('fcd_user')
    setToken(null)
    setUser(null)
  }, [])

  const isAdmin = user?.role === 'ROLE_ADMIN'

  return (
    <AuthContext.Provider value={{ user, token, loading, login, register, logout, isAdmin }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}
