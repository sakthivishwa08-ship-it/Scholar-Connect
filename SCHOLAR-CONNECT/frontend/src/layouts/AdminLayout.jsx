import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { LayoutDashboard, Users, BadgeDollarSign, PlusCircle, Globe2, FileCheck2, MessageSquare, SlidersHorizontal, ChartNoAxesCombined, Bell, Settings, LogOut, Menu, ShieldCheck } from 'lucide-react'
import { useState } from 'react'
import { useTranslation } from 'react-i18next'
import { useAuth } from '../context/AuthContext'
import LanguageSelector from '../components/LanguageSelector'
import ThemeToggle from '../components/ThemeToggle'

const items = [
  ['/admin', LayoutDashboard, 'nav.dashboard'],
  ['/admin/students', Users, 'nav.manageStudents'],
  ['/admin/scholarships', BadgeDollarSign, 'nav.manageScholarships'],
  ['/admin/scholarships/add', PlusCircle, 'nav.addScholarship'],
  ['/admin/discovery', Globe2, 'nav.discoveryQueue'],
  ['/admin/applications', FileCheck2, 'nav.manageApplications'],
  ['/admin/feedback', MessageSquare, 'nav.feedbackManagement'],
  ['/admin/criteria', SlidersHorizontal, 'nav.criteria'],
  ['/admin/reports', ChartNoAxesCombined, 'nav.reports'],
  ['/admin/notifications', Bell, 'nav.notifications'],
  ['/admin/settings', Settings, 'nav.settings'],
]

export default function AdminLayout() {
  const [open, setOpen] = useState(false)
  const { auth, logout } = useAuth()
  const navigate = useNavigate()
  const { t } = useTranslation()
  const signOut = () => {
    logout()
    navigate('/admin/login')
  }

  return (
    <div className="app-shell admin-shell">
      <aside className={open ? 'sidebar open' : 'sidebar'}>
        <button className="brand" onClick={() => navigate('/')}>
          <span className="brand-mark admin-mark"><ShieldCheck size={22} /></span>
          <span>{t('app.brandFirst')} <b>{t('app.brandSecond')}</b></span>
        </button>
        <nav>
          {items.map(([to, Icon, key]) => (
            <NavLink key={to} to={to} end={to === '/admin'} onClick={() => setOpen(false)}>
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
            <button className="icon-button" onClick={() => navigate('/admin/notifications')} aria-label={t('nav.notifications')}>
              <Bell size={18} />
            </button>
            <div className="avatar admin-avatar">AD</div>
            <div>
              <strong>{auth?.name || t('app.adminRole')}</strong>
              <small>{t('app.adminRole')}</small>
            </div>
          </div>
        </header>
        <div className="content"><Outlet /></div>
      </main>
    </div>
  )
}
