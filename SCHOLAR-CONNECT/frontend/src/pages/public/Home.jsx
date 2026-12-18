import { useEffect, useState } from 'react'
import { ArrowRight, BadgeCheck, Search, Target, Landmark, BookOpen, HeartHandshake, TrendingUp, GraduationCap } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { fetchPublicStats, fetchScholarships } from '../../services/scholarshipService'
import { LiveStatusBadge } from '../../components/ScholarshipBadges'

export default function Home() {
  const navigate = useNavigate()
  const { t, i18n } = useTranslation()
  const [stats, setStats] = useState({ publishedScholarships: 0, registeredStudents: 0, submittedApplications: 0, approvedApplications: 0 })
  const [previewScholarships, setPreviewScholarships] = useState([])
  const lang = (i18n.language || 'en').split('-')[0]

  useEffect(() => {
    let active = true
    fetchPublicStats().then((s) => { if (active && s) setStats(s) })
    fetchScholarships({ lang }).then((list) => { if (active && Array.isArray(list)) setPreviewScholarships(list.slice(0, 3)) })
    return () => { active = false }
  }, [lang])

  const categories = [
    ['catGovernment', 'catGovernmentDesc', Landmark],
    ['catMerit', 'catMeritDesc', BadgeCheck],
    ['catIncome', 'catIncomeDesc', HeartHandshake],
    ['catField', 'catFieldDesc', BookOpen],
  ]

  return (
    <>
      <main id="home">
        <section className="hero-section">
          <div className="hero-copy">
            <span className="eyebrow"><span />{t('home.eyebrow')}</span>
            <h1>{t('home.heroTitleStart')} <em>{t('home.heroTitleEm')}</em></h1>
            <p>{t('home.heroSubtitle')}</p>
            <div className="hero-actions">
              <button className="button primary large" onClick={() => navigate('/student/explore')}>
                {t('home.exploreCta')} <ArrowRight size={18} />
              </button>
              <button className="button outline large" onClick={() => navigate('/signup')}>
                {t('home.getStartedCta')}
              </button>
            </div>
            <div className="trust-row">
              <div className="avatar-stack"><span>S</span><span>C</span></div>
              <div>
                <strong>{stats.publishedScholarships} {t('home.statScholarships')}</strong>
                <small>{stats.registeredStudents} {t('home.statProfiles')}</small>
              </div>
            </div>
          </div>

          <div className="hero-visual">
            <div className="hero-panel">
              <div className="panel-head">
                <div>
                  <small>{t('nav.scholarships')}</small>
                  <strong>{t('home.personalized')}</strong>
                </div>
                <span className="live-dot">{t('home.live')}</span>
              </div>
              {previewScholarships.length > 0 ? previewScholarships.map((s) => (
                <div className="match-row" key={s.id}>
                  <div className="match-icon"><BadgeCheck size={18} /></div>
                  <div className="match-name">
                    <strong>{s.title}</strong>
                    <small>{s.providerName}</small>
                  </div>
                  <div className="match-meta">
                    <strong>{s.amountDisplay}</strong>
                    <LiveStatusBadge status={s.liveStatus} />
                  </div>
                </div>
              )) : (
                <p className="muted-note" style={{ padding: '14px 0' }}>{t('student.noScholarships')}</p>
              )}
            </div>
            <div className="floating-badge">
              <Target size={20} />
              <div>
                <strong>{stats.submittedApplications}</strong>
                <small>{t('student.submittedApplications')}</small>
              </div>
            </div>
          </div>
        </section>

        <section className="logo-strip">
          <span>{t('home.partnersLabel')}</span>
          <b>NSP INDIA</b>
          <b>AICTE</b>
          <b>UGC</b>
          <b>VIDYA LAKSHMI</b>
        </section>
      </main>

      <section className="section" id="about">
        <div className="section-heading">
          <span>{t('home.aboutEyebrow')}</span>
          <h2>{t('home.aboutTitle')}</h2>
          <p>{t('home.aboutSubtitle')}</p>
        </div>
        <div className="feature-grid">
          <article>
            <div className="feature-icon"><Search /></div>
            <h3>{t('home.discoverTitle')}</h3>
            <p>{t('home.discoverDesc')}</p>
          </article>
          <article>
            <div className="feature-icon"><BadgeCheck /></div>
            <h3>{t('home.checkTitle')}</h3>
            <p>{t('home.checkDesc')}</p>
          </article>
          <article>
            <div className="feature-icon"><TrendingUp /></div>
            <h3>{t('home.trackTitle')}</h3>
            <p>{t('home.trackDesc')}</p>
          </article>
        </div>
      </section>

      <section className="section soft" id="how">
        <div className="section-heading">
          <span>{t('home.howEyebrow')}</span>
          <h2>{t('home.howTitle')}</h2>
        </div>
        <div className="steps">
          <div>
            <b>1</b>
            <h3>{t('home.step1Title')}</h3>
            <p>{t('home.step1Desc')}</p>
          </div>
          <div>
            <b>2</b>
            <h3>{t('home.step2Title')}</h3>
            <p>{t('home.step2Desc')}</p>
          </div>
          <div>
            <b>3</b>
            <h3>{t('home.step3Title')}</h3>
            <p>{t('home.step3Desc')}</p>
          </div>
        </div>
      </section>

      <section className="section" id="scholarships">
        <div className="section-heading">
          <span>{t('home.catEyebrow')}</span>
          <h2>{t('home.catTitle')}</h2>
        </div>
        <div className="category-grid">
          {categories.map(([titleKey, descKey, Icon]) => (
            <article key={titleKey}>
              <div className="feature-icon"><Icon /></div>
              <h3>{t(`home.${titleKey}`)}</h3>
              <p>{t(`home.${descKey}`)}</p>
              <button onClick={() => navigate('/student/explore')}>
                {t('home.viewScholarships')} <ArrowRight size={16} />
              </button>
            </article>
          ))}
        </div>
      </section>

      <section className="stats">
        <div><strong>{stats.publishedScholarships}</strong><span>{t('home.statScholarships')}</span></div>
        <div><strong>{stats.registeredStudents}</strong><span>{t('home.statProfiles')}</span></div>
        <div><strong>{stats.submittedApplications}</strong><span>{t('student.submittedApplications')}</span></div>
        <div><strong>{stats.approvedApplications}</strong><span>Approved Applications</span></div>
      </section>

      <footer id="contact">
        <div className="footer-brand">
          <div className="brand">
            <span className="brand-mark"><GraduationCap size={22} /></span>
            <span>{t('app.brandFirst')} <b>{t('app.brandSecond')}</b></span>
          </div>
          <p>{t('home.footerTagline')}</p>
        </div>
        <div>
          <strong>{t('home.footerPlatform')}</strong>
          <a href="#scholarships">{t('nav.scholarships')}</a>
          <a href="#how">{t('nav.howItWorks')}</a>
        </div>
        <div>
          <strong>{t('home.footerSupport')}</strong>
          <a href="mailto:help@scholarconnect.demo">{t('home.footerHelp')}</a>
          <a href="mailto:hello@scholarconnect.demo">{t('nav.contact')}</a>
        </div>
        <div>
          <strong>{t('home.footerNoticeTitle')}</strong>
          <p>{t('home.footerNotice')}</p>
        </div>
      </footer>
    </>
  )
}
