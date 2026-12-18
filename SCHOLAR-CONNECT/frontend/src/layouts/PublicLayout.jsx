import { Link, Outlet, useNavigate } from 'react-router-dom'
import { GraduationCap, Menu, X } from 'lucide-react'
import { useState } from 'react'

export default function PublicLayout() {
  const [open, setOpen] = useState(false)
  const navigate = useNavigate()
  return <><header className="public-nav"><div className="nav-inner"><Link className="brand public-brand" to="/"><span className="brand-mark"><GraduationCap size={22}/></span><span>Scholar <b>Connect</b></span></Link><button className="nav-toggle" onClick={() => setOpen(!open)}>{open ? <X/> : <Menu/>}</button><nav className={open ? 'public-links open' : 'public-links'}><a href="/#home" onClick={() => setOpen(false)}>Home</a><a href="/#about" onClick={() => setOpen(false)}>About</a><a href="/#scholarships" onClick={() => setOpen(false)}>Scholarships</a><a href="/#how" onClick={() => setOpen(false)}>How It Works</a><a href="/#contact" onClick={() => setOpen(false)}>Contact</a></nav><div className="nav-actions"><button className="button ghost" onClick={() => navigate('/login')}>Login</button><button className="button primary" onClick={() => navigate('/signup')}>Get Started</button></div></div></header><Outlet /></>
}
