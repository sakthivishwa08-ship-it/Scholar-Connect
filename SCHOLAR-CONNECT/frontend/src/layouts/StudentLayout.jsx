import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { LayoutDashboard, UserRound, Search, Heart, BadgeCheck, Sparkles, FileText, Route, Bell, MessageSquare, CircleHelp, Settings, LogOut, Menu, GraduationCap } from 'lucide-react'
import { useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { useAuth } from '../context/AuthContext'
import { getInitials } from '../services/profileService'
import LanguageSelector from '../components/LanguageSelector'
import ThemeToggle from '../components/ThemeToggle'
import api from '../services/api'

const items = [
  ['/student', LayoutDashboard, 'nav.dashboard'],
  ['/student/profile', UserRound, 'nav.profile'],
  ['/student/explore', Search, 'nav.explore'],
  ['/student/favourites', Heart, 'nav.favourites'],
  ['/student/eligibility', BadgeCheck, 'nav.eligibility'],
  ['/student/recommended', Sparkles, 'nav.recommended'],
  ['/student/applications', FileText, 'nav.applications'],
  ['/student/tracking', Route, 'nav.tracking'],
  ['/student/notifications', Bell, 'nav.notifications'],
  ['/student/feedback', MessageSquare, 'nav.feedback'],
  ['/student/help', CircleHelp, 'nav.help'],
  ['/student/settings', Settings, 'nav.settings'],
]

export default function StudentLayout() {
  const [open, setOpen] = useState(false)
  const [unreadCount, setUnreadCount] = useState(0)
  const { auth, logout } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const { t } = useTranslation()

  useEffect(() => {
    let active = true
    if (!auth?.accessToken) return undefined
    api.get('/students/notifications')
      .then((res) => {
        if (!active) return
        const rows = Array.isArray(res.data) ? res.data : []
        setUnreadCount(rows.filter((n) => !n.read).length)
      })
      .catch(() => {})
    return () => { active = false }
  }, [auth?.accessToken, location.pathname])

  const signOut = () => {
    logout()
    navigate('/login')
  }

  return (
    <div className="app-shell">
      <aside className={open ? 'sidebar open' : 'sidebar'}>
        <button className="brand" onClick={() => navigate('/')}>
          <span className="brand-mark"><GraduationCap size={22} /></span>
          <span>{t('app.brandFirst')} <b>{t('app.brandSecond')}</b></span>
        </button>
        <nav>
          {items.map(([to, Icon, key]) => (
            <NavLink key={to} to={to} end={to === '/student'} onClick={() => setOpen(false)}>
              <Icon size={18} />
              <span>{t(key)}</span>
            </NavLink>
          ))}
        </nav>
        <button className="side-logout" onClick={signOut}>
          <LogOut size={18} />
          {t('nav.logout')}
        </button>
      </aside>
      <main className="main-area">
        <header className="topbar">
          <button className="menu-button" onClick={() => setOpen(!open)} aria-label="Menu">
            <Menu size={20} />
          </button>
          <div className="topbar-actions">
            <LanguageSelector compact />
            <ThemeToggle compact />
            <button className="icon-button" onClick={() => navigate('/student/notifications')} aria-label={t('nav.notifications')}>
              <Bell size={18} />
              {unreadCount > 0 && <span className="notif-badge-count">{unreadCount > 99 ? '99+' : unreadCount}</span>}
            </button>
            <div className="avatar">{getInitials(auth?.name)}</div>
            <div>
              <strong>{auth?.name || t('app.studentRole')}</strong>
              <small>{t('app.studentRole')}</small>
            </div>
          </div>
        </header>
        <div className="content"><Outlet /></div>
      </main>
    </div>
  )
}
