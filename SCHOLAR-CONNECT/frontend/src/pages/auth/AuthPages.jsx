import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { GraduationCap, ShieldCheck, ArrowLeft, Eye, EyeOff } from 'lucide-react'
import { useAuth } from '../../context/AuthContext'

export function LoginSelection() {
  const navigate = useNavigate()
  return <main className="auth-page"><div className="auth-brand"><Link to="/"><GraduationCap/><b>Scholar Connect</b></Link></div><div className="auth-card selection-card"><span className="eyebrow"><span/>Choose your account</span><h1>Welcome back</h1><p>Continue to the Scholar Connect demo experience.</p><button className="role-option" onClick={() => navigate('/student/login')}><span className="role-icon"><GraduationCap/></span><span><strong>Continue as Student</strong><small>Discover and track scholarships</small></span><b>→</b></button><button className="role-option" onClick={() => navigate('/admin/login')}><span className="role-icon admin-role"><ShieldCheck/></span><span><strong>Continue as Administrator</strong><small>Manage students and applications</small></span><b>→</b></button><p className="auth-switch">New student? <Link to="/signup">Create an account</Link></p></div></main>
}

function AuthForm({ role }) {
  const isAdmin = role === 'admin'
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [show, setShow] = useState(false)
  const [error, setError] = useState('')
  const { login } = useAuth()
  const navigate = useNavigate()
  const submit = (event) => { event.preventDefault(); if (!email || password.length < 6) { setError('Enter an email and password of at least 6 characters.'); return } const accountName = isAdmin ? 'Administrator' : (JSON.parse(localStorage.getItem('scholar-demo-account') || 'null')?.name || 'Student'); login(role, accountName, email); if (!isAdmin) { const profile = localStorage.getItem('scholar-demo-profile'); navigate(profile ? '/student' : '/student/profile') } else navigate('/admin') }
  return <main className="auth-page"><Link className="back-link" to="/login"><ArrowLeft size={17}/>Back</Link><div className="auth-brand"><Link to="/"><span className="brand-mark">{isAdmin ? <ShieldCheck/> : <GraduationCap/>}</span><b>Scholar Connect</b></Link></div><form className="auth-card" onSubmit={submit}><span className="eyebrow"><span/>{isAdmin ? 'Administrator access' : 'Student access'}</span><h1>{isAdmin ? 'Admin sign in' : 'Student sign in'}</h1><p>Use any valid demo email and password.</p>{error && <div className="form-error">{error}</div>}<label>Email address<input type="email" value={email} onChange={e => setEmail(e.target.value)} placeholder="you@example.com"/></label><label>Password<div className="password-field"><input type={show ? 'text' : 'password'} value={password} onChange={e => setPassword(e.target.value)} placeholder="At least 6 characters"/><button type="button" onClick={() => setShow(!show)}>{show ? <EyeOff/> : <Eye/>}</button></div></label><div className="form-row"><label className="check"><input type="checkbox"/> Remember me</label><Link to="/forgot-password">Forgot password?</Link></div><button className="button primary full" type="submit">Sign in</button>{!isAdmin && <p className="auth-switch">Don't have an account? <Link to="/signup">Sign up</Link></p>}</form></main>
}

export function StudentLogin(){return <AuthForm role="student"/>}
export function AdminLogin(){return <AuthForm role="admin"/>}

export function StudentSignup() {
  const [sent, setSent] = useState(false)
  const navigate = useNavigate()
  const { login } = useAuth()
  const submit = e => {
    e.preventDefault()
    const form = new FormData(e.currentTarget)
    const name = String(form.get('name') || '').trim()
    const email = String(form.get('email') || '').trim()
    localStorage.setItem('scholar-demo-account', JSON.stringify({ name, email }))
    login('student', name, email)
    setSent(true)
    setTimeout(() => navigate('/student/profile'), 600)
  }
  return <main className="auth-page"><Link className="back-link" to="/"><ArrowLeft size={17}/>Back</Link><form className="auth-card signup-card" onSubmit={submit}><span className="eyebrow"><span/>Student registration</span><h1>Create your account</h1><p>Build a profile and discover your matches.</p>{sent && <div className="form-success">Account created. Redirecting to your profile...</div>}<div className="form-grid"><label>Full name<input name="name" required placeholder="Enter your full name"/></label><label>Email address<input name="email" required type="email" placeholder="name@example.com"/></label><label>Password<input required type="password" minLength="6" placeholder="Create a password"/></label><label>Mobile number<input required pattern="[0-9]{10}" placeholder="10-digit mobile number"/></label></div><label className="check terms"><input required type="checkbox"/> I agree to the demo terms and privacy notice</label><button className="button primary full" type="submit">Create account</button><p className="auth-switch">Already have an account? <Link to="/student/login">Sign in</Link></p></form></main>
}

export function ForgotPassword(){const [sent,setSent]=useState(false);return <main className="auth-page"><form className="auth-card" onSubmit={e=>{e.preventDefault();setSent(true)}}><h1>Reset your password</h1><p>Enter your email to receive a demo reset link.</p>{sent&&<div className="form-success">Reset instructions have been prepared.</div>}<label>Email address<input required type="email" placeholder="you@example.com"/></label><button className="button primary full">Continue</button><Link className="auth-switch" to="/login">Back to login</Link></form></main>}
export function ResetPassword(){const [sent,setSent]=useState(false);return <main className="auth-page"><form className="auth-card" onSubmit={e=>{e.preventDefault();setSent(true)}}><h1>Choose a new password</h1>{sent&&<div className="form-success">Demo password updated.</div>}<label>New password<input required type="password" minLength="6"/></label><label>Confirm password<input required type="password" minLength="6"/></label><button className="button primary full">Update password</button></form></main>}
