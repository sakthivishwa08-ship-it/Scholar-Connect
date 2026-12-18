import { useEffect, useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { GraduationCap, ShieldCheck, ArrowLeft, Eye, EyeOff } from 'lucide-react'
import { useTranslation } from 'react-i18next'
import { useAuth } from '../../context/AuthContext'
import LanguageSelector from '../../components/LanguageSelector'
import ThemeToggle from '../../components/ThemeToggle'
import { SUPPORTED_LANGUAGES } from '../../i18n'
import api from '../../services/api'

export function LoginSelection() {
  const navigate = useNavigate()
  const { t } = useTranslation()

  return (
    <main className="auth-page">
      <div className="auth-brand">
        <Link to="/"><GraduationCap /><b>{t('app.brandFirst')} {t('app.brandSecond')}</b></Link>
        <LanguageSelector compact />
        <ThemeToggle compact />
      </div>
      <div className="auth-card selection-card">
        <span className="eyebrow"><span />{t('auth.chooseAccount')}</span>
        <h1>{t('auth.welcomeBack')}</h1>
        <p>{t('auth.continueDesc')}</p>
        <button className="role-option" onClick={() => navigate('/student/login')}>
          <span className="role-icon"><GraduationCap /></span>
          <span><strong>{t('auth.continueStudent')}</strong><small>{t('auth.continueStudentSub')}</small></span>
          <b>→</b>
        </button>
        <button className="role-option" onClick={() => navigate('/admin/login')}>
          <span className="role-icon admin-role"><ShieldCheck /></span>
          <span><strong>{t('auth.continueAdmin')}</strong><small>{t('auth.continueAdminSub')}</small></span>
          <b>→</b>
        </button>
        <p className="auth-switch">{t('auth.newStudent')} <Link to="/signup">{t('auth.createAccount')}</Link></p>
        <p className="auth-switch">{t('auth.newAdmin')} <Link to="/admin/signup">{t('auth.adminSignUp')}</Link></p>
      </div>
    </main>
  )
}

function AuthForm({ role }) {
  const isAdmin = role === 'admin'
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [show, setShow] = useState(false)
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const { authenticateWithApi } = useAuth()
  const navigate = useNavigate()
  const { t } = useTranslation()

  const submit = async (event) => {
    event.preventDefault()
    if (!email || password.length < 6) {
      setError(t('auth.invalidAuth'))
      return
    }
    setError('')
    setSubmitting(true)
    try {
      const session = await authenticateWithApi(email, password, role)
      if (session.role === 'admin') {
        navigate('/admin')
      } else {
        const profile = localStorage.getItem('scholar-demo-profile')
        navigate(profile ? '/student' : '/student/profile')
      }
    } catch (err) {
      setError(err.response?.data?.message || err.message || t('auth.loginFailed'))
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <main className="auth-page">
      <Link className="back-link" to="/login"><ArrowLeft size={17} />{t('auth.back')}</Link>
      <div className="auth-brand">
        <Link to="/">
          <span className="brand-mark">{isAdmin ? <ShieldCheck /> : <GraduationCap />}</span>
          <b>{t('app.brandFirst')} {t('app.brandSecond')}</b>
        </Link>
        <LanguageSelector compact />
        <ThemeToggle compact />
      </div>
      <form className="auth-card" onSubmit={submit}>
        <span className="eyebrow"><span />{isAdmin ? t('auth.adminAccess') : t('auth.studentAccess')}</span>
        <h1>{isAdmin ? t('auth.adminSignIn') : t('auth.studentSignIn')}</h1>
        <p>{t('auth.signInHint')}</p>
        {error && <div className="form-error">{error}</div>}
        <label>
          {isAdmin ? t('auth.officialEmailLabel') : t('auth.emailLabel')}
          <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="you@example.com" />
        </label>
        <label>
          {t('auth.passwordLabel')}
          <div className="password-field">
            <input type={show ? 'text' : 'password'} value={password} onChange={(e) => setPassword(e.target.value)} placeholder={t('auth.passwordPlaceholder')} />
            <button type="button" onClick={() => setShow(!show)}>{show ? <EyeOff /> : <Eye />}</button>
          </div>
        </label>
        <div className="form-row">
          <label className="check"><input type="checkbox" /> {t('auth.rememberMe')}</label>
          <Link to="/forgot-password">{t('auth.forgotPassword')}</Link>
        </div>
        <button className="button primary full" type="submit" disabled={submitting}>{t('auth.signInBtn')}</button>
        {!isAdmin ? (
          <p className="auth-switch">{t('auth.noAccount')} <Link to="/signup">{t('auth.signUpLink')}</Link></p>
        ) : (
          <p className="auth-switch">{t('auth.needAdminAccount')} <Link to="/admin/signup">{t('auth.adminSignUp')}</Link></p>
        )}
      </form>
    </main>
  )
}

export function StudentLogin() { return <AuthForm role="student" /> }
export function AdminLogin() { return <AuthForm role="admin" /> }

export function StudentSignup() {
  const [sent, setSent] = useState(false)
  const [error, setError] = useState('')
  const navigate = useNavigate()
  const { registerWithApi } = useAuth()
  const { t, i18n } = useTranslation()
  const [lang, setLang] = useState((i18n.language || 'en').split('-')[0])

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    const form = new FormData(e.currentTarget)
    const fullName = String(form.get('name') || '').trim()
    const email = String(form.get('email') || '').trim()
    const password = String(form.get('password') || '')
    const mobileNumber = String(form.get('mobileNumber') || '').trim()

    try {
      await registerWithApi({ fullName, email, password, mobileNumber, preferredLanguage: lang })
      setSent(true)
      setTimeout(() => navigate('/student/profile'), 600)
    } catch (err) {
      setError(err.response?.data?.message || t('auth.invalidAuth'))
    }
  }

  return (
    <main className="auth-page">
      <Link className="back-link" to="/"><ArrowLeft size={17} />{t('auth.back')}</Link>
      <div className="auth-brand">
        <Link to="/"><GraduationCap /><b>{t('app.brandFirst')} {t('app.brandSecond')}</b></Link>
        <LanguageSelector compact />
        <ThemeToggle compact />
      </div>
      <form className="auth-card signup-card" onSubmit={submit}>
        <span className="eyebrow"><span />{t('auth.registrationEyebrow')}</span>
        <h1>{t('auth.createYourAccount')}</h1>
        <p>{t('auth.signupSubtitle')}</p>
        {error && <div className="form-error">{error}</div>}
        {sent && <div className="form-success">{t('auth.accountCreated')}</div>}
        <div className="form-grid">
          <label>{t('auth.fullName')}<input name="name" required placeholder={t('auth.fullName')} /></label>
          <label>{t('auth.emailLabel')}<input name="email" required type="email" placeholder="name@example.com" /></label>
          <label>{t('auth.passwordLabel')}<input name="password" required type="password" minLength="6" placeholder={t('auth.passwordPlaceholder')} /></label>
          <label>{t('auth.mobileNumber')}<input name="mobileNumber" required pattern="[0-9]{10}" placeholder="10-digit mobile" /></label>
          <label>
            {t('auth.preferredLanguage')}
            <select value={lang} onChange={(e) => { setLang(e.target.value); i18n.changeLanguage(e.target.value) }}>
              {SUPPORTED_LANGUAGES.map((l) => <option key={l.code} value={l.code}>{l.nativeLabel} ({l.label})</option>)}
            </select>
          </label>
        </div>
        <label className="check terms"><input required type="checkbox" /> {t('auth.agreeTerms')}</label>
        <button className="button primary full" type="submit">{t('auth.createAccountBtn')}</button>
        <p className="auth-switch">{t('auth.alreadyAccount')} <Link to="/student/login">{t('auth.signInBtn')}</Link></p>
      </form>
    </main>
  )
}

export function AdminSignup() {
  const [sent, setSent] = useState(false)
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const navigate = useNavigate()
  const { registerAdminWithApi } = useAuth()
  const { t, i18n } = useTranslation()

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    const form = new FormData(e.currentTarget)
    const fullName = String(form.get('fullName') || '').trim()
    const email = String(form.get('email') || '').trim()
    const mobileNumber = String(form.get('mobileNumber') || '').trim()
    const username = String(form.get('username') || '').trim()
    const password = String(form.get('password') || '')
    const confirmPassword = String(form.get('confirmPassword') || '')
    const invitationCode = String(form.get('invitationCode') || '').trim()

    if (!fullName || !email || !mobileNumber || !username || !invitationCode) {
      setError('All fields including Admin Registration Code are required.')
      return
    }
    if (password.length < 6) {
      setError('Password must be at least 6 characters.')
      return
    }
    if (password !== confirmPassword) {
      setError('Password and Confirm Password do not match.')
      return
    }

    setSubmitting(true)
    try {
      await registerAdminWithApi({
        fullName,
        email,
        mobileNumber,
        username,
        password,
        confirmPassword,
        invitationCode,
        preferredLanguage: (i18n.language || 'en').split('-')[0],
      })
      setSent(true)
      setTimeout(() => navigate('/admin'), 600)
    } catch (err) {
      setError(err.response?.data?.message || 'Admin registration failed. Please check your invitation code and details.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <main className="auth-page">
      <Link className="back-link" to="/login"><ArrowLeft size={17} />{t('auth.back')}</Link>
      <div className="auth-brand">
        <Link to="/">
          <span className="brand-mark"><ShieldCheck /></span>
          <b>{t('app.brandFirst')} {t('app.brandSecond')}</b>
        </Link>
        <LanguageSelector compact />
        <ThemeToggle compact />
      </div>
      <form className="auth-card signup-card" onSubmit={submit}>
        <span className="eyebrow"><span />{t('auth.adminAccess')}</span>
        <h1>{t('auth.adminSignUpTitle')}</h1>
        <p>{t('auth.adminSignUpSub')}</p>
        {error && <div className="form-error">{error}</div>}
        {sent && <div className="form-success">Admin account created! Verify your official email. Redirecting to Admin Dashboard...</div>}
        <div className="form-grid">
          <label>{t('auth.fullName')}<input name="fullName" required placeholder={t('auth.fullName')} /></label>
          <label>{t('auth.officialEmailLabel')}<input name="email" required type="email" placeholder="admin@institution.edu" /></label>
          <label>{t('auth.mobileNumber')}<input name="mobileNumber" required pattern="[0-9]{10}" placeholder="10-digit mobile" /></label>
          <label>{t('auth.adminUsername')}<input name="username" required minLength="3" placeholder="e.g. admin_scholar" /></label>
          <label>{t('auth.passwordLabel')}<input name="password" required type="password" minLength="6" placeholder={t('auth.passwordPlaceholder')} /></label>
          <label>{t('auth.confirmPassword')}<input name="confirmPassword" required type="password" minLength="6" placeholder={t('auth.passwordPlaceholder')} /></label>
          <label style={{ gridColumn: '1 / -1' }}>
            {t('auth.adminInvitationCode')}
            <input name="invitationCode" required type="password" placeholder={t('auth.adminInvitationPlaceholder')} />
          </label>
        </div>
        <button className="button primary full" type="submit" disabled={submitting}>{t('auth.adminSignUp')}</button>
        <p className="auth-switch">{t('auth.alreadyAdmin')} <Link to="/admin/login">{t('auth.adminSignIn')}</Link></p>
      </form>
    </main>
  )
}

export function ForgotPassword() {
  const [sent, setSent] = useState(false)
  const [error, setError] = useState('')
  const [email, setEmail] = useState('')
  const { t } = useTranslation()

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    try {
      await api.post('/auth/forgot-password', { email })
      setSent(true)
    } catch (err) {
      if (err.response) {
        setError(err.response.data?.message || 'Unable to process reset request.')
      } else {
        setSent(true)
      }
    }
  }

  return (
    <main className="auth-page">
      <div className="auth-floating-controls"><LanguageSelector compact /><ThemeToggle compact /></div>
      <form className="auth-card" onSubmit={submit}>
        <h1>{t('auth.resetTitle')}</h1>
        <p>{t('auth.resetSubtitle')}</p>
        {error && <div className="form-error">{error}</div>}
        {sent && <div className="form-success">Reset instructions have been sent if your account exists and your email is verified.</div>}
        <label>{t('auth.emailLabel')}<input required type="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="you@example.com" /></label>
        <button className="button primary full">{t('auth.continueBtn')}</button>
        <Link className="auth-switch" to="/login">{t('auth.backToLogin')}</Link>
      </form>
    </main>
  )
}

export function ResetPassword() {
  const [sent, setSent] = useState(false)
  const [error, setError] = useState('')
  const [searchParams] = useSearchParams()
  const [token, setToken] = useState(() => searchParams.get('token') || '')
  const [password, setPassword] = useState('')
  const [confirm, setConfirm] = useState('')
  const { t } = useTranslation()

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    setSent(false)
    if (password !== confirm) {
      setError('Passwords do not match.')
      return
    }
    try {
      await api.post('/auth/reset-password', { token: token.trim(), newPassword: password })
      setSent(true)
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to reset password. Check your reset token.')
    }
  }

  return (
    <main className="auth-page">
      <div className="auth-floating-controls"><LanguageSelector compact /><ThemeToggle compact /></div>
      <form className="auth-card" onSubmit={submit}>
        <h1>{t('auth.chooseNewPassword')}</h1>
        {error && <div className="form-error">{error}</div>}
        {sent && <div className="form-success">Password updated successfully. You can now sign in.</div>}
        <label>Reset Token<input required value={token} onChange={(e) => setToken(e.target.value)} placeholder="Paste token from email" /></label>
        <label>{t('auth.newPassword')}<input required type="password" minLength="6" value={password} onChange={(e) => setPassword(e.target.value)} /></label>
        <label>{t('auth.confirmPassword')}<input required type="password" minLength="6" value={confirm} onChange={(e) => setConfirm(e.target.value)} /></label>
        <button className="button primary full">{t('auth.updatePassword')}</button>
        <Link className="auth-switch" to="/login">{t('auth.backToLogin')}</Link>
      </form>
    </main>
  )
}

export function VerifyEmail() {
  const [searchParams] = useSearchParams()
  const token = searchParams.get('token')
  const [status, setStatus] = useState(token ? 'loading' : 'error')
  const { t } = useTranslation()

  useEffect(() => {
    if (!token) return
    api.get('/auth/verify-email', { params: { token } })
      .then(() => setStatus('success'))
      .catch(() => setStatus('error'))
  }, [token])

  return (
    <main className="auth-page">
      <div className="auth-floating-controls"><LanguageSelector compact /><ThemeToggle compact /></div>
      <div className="auth-card">
        <h1>{t('auth.verifyEmailTitle')}</h1>
        {status === 'loading' && <p>{t('common.loading')}</p>}
        {status === 'success' && <div className="form-success">{t('auth.verifyEmailSuccess')}</div>}
        {status === 'error' && <div className="form-error">{t('auth.verifyEmailError')}</div>}
        <Link className="auth-switch" to="/login">{t('auth.backToLogin')}</Link>
      </div>
    </main>
  )
}
