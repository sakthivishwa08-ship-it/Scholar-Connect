import { Link, Outlet, useNavigate } from 'react-router-dom'
import { GraduationCap, Menu, X } from 'lucide-react'
import { useState } from 'react'
import { useTranslation } from 'react-i18next'
import LanguageSelector from '../components/LanguageSelector'
import ThemeToggle from '../components/ThemeToggle'

export default function PublicLayout() {
  const [open, setOpen] = useState(false)
  const navigate = useNavigate()
  const { t } = useTranslation()

  return (
    <>
      <header className="public-nav">
        <div className="nav-inner">
          <Link className="brand public-brand" to="/">
            <span className="brand-mark"><GraduationCap size={22} /></span>
            <span>{t('app.brandFirst')} <b>{t('app.brandSecond')}</b></span>
          </Link>
          <button className="nav-toggle" onClick={() => setOpen(!open)} aria-label="Menu">
            {open ? <X /> : <Menu />}
          </button>
          <nav className={open ? 'public-links open' : 'public-links'}>
            <a href="/#home" onClick={() => setOpen(false)}>{t('nav.home')}</a>
            <a href="/#about" onClick={() => setOpen(false)}>{t('nav.about')}</a>
            <a href="/#scholarships" onClick={() => setOpen(false)}>{t('nav.scholarships')}</a>
            <a href="/#how" onClick={() => setOpen(false)}>{t('nav.howItWorks')}</a>
            <a href="/#contact" onClick={() => setOpen(false)}>{t('nav.contact')}</a>
          </nav>
          <div className="nav-actions">
            <LanguageSelector compact />
            <ThemeToggle compact />
            <button className="button ghost" onClick={() => navigate('/login')}>{t('nav.login')}</button>
            <button className="button primary" onClick={() => navigate('/signup')}>{t('nav.getStarted')}</button>
          </div>
        </div>
      </header>
      <Outlet />
    </>
  )
}
