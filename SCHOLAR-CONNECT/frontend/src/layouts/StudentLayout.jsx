import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { LayoutDashboard, UserRound, Search, BadgeCheck, Sparkles, FileText, Route, Bell, CircleHelp, Settings, LogOut, Menu, GraduationCap } from 'lucide-react'
import { useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { getInitials } from '../services/profileService'

const items = [
  ['/student', LayoutDashboard, 'Dashboard'], ['/student/profile', UserRound, 'My Profile'], ['/student/explore', Search, 'Explore Scholarships'], ['/student/eligibility', BadgeCheck, 'Eligibility Checker'], ['/student/recommended', Sparkles, 'Recommended'], ['/student/applications', FileText, 'My Applications'], ['/student/tracking', Route, 'Application Tracking'], ['/student/notifications', Bell, 'Notifications'], ['/student/help', CircleHelp, 'Help & Support'], ['/student/settings', Settings, 'Settings'],
]

export default function StudentLayout() {
  const [open, setOpen] = useState(false)
  const { auth, logout } = useAuth()
  const navigate = useNavigate()
  const signOut = () => { logout(); navigate('/login') }
  return <div className="app-shell">
    <aside className={open ? 'sidebar open' : 'sidebar'}>
      <button className="brand" onClick={() => navigate('/')}><span className="brand-mark"><GraduationCap size={22}/></span><span>Scholar <b>Connect</b></span></button>
      <nav>{items.map(([to, Icon, label]) => <NavLink key={to} to={to} end={to === '/student'} onClick={() => setOpen(false)}><Icon size={18}/><span>{label}</span></NavLink>)}</nav>
      <button className="side-logout" onClick={signOut}><LogOut size={18}/>Logout</button>
    </aside>
    <main className="main-area">
      <header className="topbar"><button className="menu-button" onClick={() => setOpen(!open)}><Menu size={20}/></button><div className="topbar-actions"><button className="icon-button"><Bell size={18}/><i/></button><div className="avatar">{getInitials(auth?.name)}</div><div><strong>{auth?.name || 'Student'}</strong><small>Student</small></div></div></header>
      <div className="content"><Outlet /></div>
    </main>
  </div>
}
