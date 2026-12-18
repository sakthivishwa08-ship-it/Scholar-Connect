import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { LayoutDashboard, Users, BadgeDollarSign, PlusCircle, FileCheck2, SlidersHorizontal, ChartNoAxesCombined, Bell, Settings, LogOut, Menu, ShieldCheck } from 'lucide-react'
import { useState } from 'react'
import { useAuth } from '../context/AuthContext'

const items = [
  ['/admin', LayoutDashboard, 'Dashboard'], ['/admin/students', Users, 'Manage Students'], ['/admin/scholarships', BadgeDollarSign, 'Manage Scholarships'], ['/admin/scholarships/add', PlusCircle, 'Add Scholarship'], ['/admin/applications', FileCheck2, 'Manage Applications'], ['/admin/criteria', SlidersHorizontal, 'Eligibility Criteria'], ['/admin/reports', ChartNoAxesCombined, 'Reports & Analytics'], ['/admin/notifications', Bell, 'Notifications'], ['/admin/settings', Settings, 'Settings'],
]

export default function AdminLayout() {
  const [open, setOpen] = useState(false)
  const { auth, logout } = useAuth()
  const navigate = useNavigate()
  const signOut = () => { logout(); navigate('/admin/login') }
  return <div className="app-shell admin-shell">
    <aside className={open ? 'sidebar open' : 'sidebar'}>
      <button className="brand" onClick={() => navigate('/')}><span className="brand-mark admin-mark"><ShieldCheck size={22}/></span><span>Scholar <b>Connect</b></span></button>
      <nav>{items.map(([to, Icon, label]) => <NavLink key={to} to={to} end={to === '/admin'} onClick={() => setOpen(false)}><Icon size={18}/><span>{label}</span></NavLink>)}</nav>
      <button className="side-logout" onClick={signOut}><LogOut size={18}/>Logout</button>
    </aside>
    <main className="main-area"><header className="topbar"><button className="menu-button" onClick={() => setOpen(!open)}><Menu size={20}/></button><div className="topbar-actions"><button className="icon-button"><Bell size={18}/><i/></button><div className="avatar admin-avatar">AD</div><div><strong>{auth?.name}</strong><small>Administrator</small></div></div></header><div className="content"><Outlet /></div></main>
  </div>
}
