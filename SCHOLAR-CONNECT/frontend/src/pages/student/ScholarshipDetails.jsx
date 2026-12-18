import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { ArrowLeft, CalendarDays, ExternalLink, Heart, Info, Landmark, Share2, ShieldCheck } from 'lucide-react'
import { useTranslation } from 'react-i18next'
import { fetchScholarshipById, toggleScholarshipFavourite } from '../../services/scholarshipService'
import { LiveStatusBadge, SourceOriginBadge } from '../../components/ScholarshipBadges'

export default function ScholarshipDetails() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { t, i18n } = useTranslation()
  const [scholarship, setScholarship] = useState(null)
  const [loading, setLoading] = useState(true)
  const [copied, setCopied] = useState(false)

  const currentLang = (i18n.language || 'en').split('-')[0]

  useEffect(() => {
    let active = true
    fetchScholarshipById(id, currentLang)
      .then((data) => {
        if (active) setScholarship(data)
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => { active = false }
  }, [id, currentLang])

  if (loading) {
    return <div className="panel">{t('common.loading')}</div>
  }

  if (!scholarship) {
    return (
      <div className="panel">
        <p>{t('student.noScholarships')}</p>
        <button className="button outline" onClick={() => navigate('/student/explore')}>{t('scholarship.backToExplore')}</button>
      </div>
    )
  }

  const handleToggleFav = async () => {
    const nextState = await toggleScholarshipFavourite(scholarship.id)
    setScholarship((prev) => ({ ...prev, favourite: nextState }))
  }

  const handleShare = async () => {
    const shareUrl = window.location.href
    try {
      if (navigator.share) {
        await navigator.share({ title: scholarship.title, text: scholarship.description, url: shareUrl })
      } else if (navigator.clipboard) {
        await navigator.clipboard.writeText(shareUrl)
        setCopied(true)
        setTimeout(() => setCopied(false), 2500)
      }
    } catch {
      // User dismissed share dialog
    }
  }

  const hasPortal = scholarship.applicationPortalUrl && scholarship.applicationPortalUrl !== scholarship.officialWebsiteUrl

  return (
    <div className="details-wrap">
      <button className="button outline small" onClick={() => navigate('/student/explore')}>
        <ArrowLeft size={16} />
        {t('scholarship.backToExplore')}
      </button>

      <section className="panel details-card">
        <div className="details-header">
          <div>
            <SourceOriginBadge
              providerType={scholarship.providerType}
              officialDomain={scholarship.officialDomain}
              sample={scholarship.sample}
              externallyDiscovered={scholarship.externallyDiscovered}
            />
            <h1>{scholarship.title}</h1>
            <p className="provider-line">
              <Landmark size={16} />
              <strong>{t('scholarship.officialProvider')}:</strong> {scholarship.providerName}
            </p>
          </div>
          <div className="details-header-right">
            <LiveStatusBadge status={scholarship.liveStatus} />
            <button className="button outline small" onClick={handleShare}>
              <Share2 size={15} />
              {copied ? 'Link Copied' : 'Share'}
            </button>
            <button className={scholarship.favourite ? 'button primary small' : 'button outline small'} onClick={handleToggleFav}>
              <Heart size={15} fill={scholarship.favourite ? 'currentColor' : 'none'} />
              {scholarship.favourite ? t('scholarship.savedFavourite') : t('scholarship.saveFavourite')}
            </button>
          </div>
        </div>

        {scholarship.translationFallbackUsed && (
          <div className="info-banner">
            <Info size={16} />
            <span>{t('scholarship.englishFallbackNote')}</span>
          </div>
        )}

        <div className="details-metrics">
          <div>
            <small>{t('scholarship.amount')}</small>
            <strong>{scholarship.amountDisplay || '—'}</strong>
          </div>
          <div>
            <small>{t('scholarship.deadline')}</small>
            <strong><CalendarDays size={15} /> {scholarship.applicationDeadline || t('scholarship.status.VERIFICATION_REQUIRED')}</strong>
          </div>
          <div>
            <small>{t('scholarship.category')}</small>
            <strong>{scholarship.category}</strong>
          </div>
          <div>
            <small>{t('scholarship.educationLevel')}</small>
            <strong>{scholarship.educationLevel || 'All'}</strong>
          </div>
        </div>

        <div className="details-section">
          <h2>{t('nav.about')}</h2>
          <p>{scholarship.description}</p>
        </div>

        <div className="details-section">
          <h2>{t('scholarship.eligibility')}</h2>
          <p>{scholarship.eligibilitySummary || t('student.preliminaryDisclaimer')}</p>
          <div className="criteria-chips">
            {scholarship.minPercentage != null && <span>{t('scholarship.minMarks')}: {scholarship.minPercentage}%</span>}
            {scholarship.maxFamilyIncome != null && <span>{t('scholarship.incomeLimit')}: ₹{Number(scholarship.maxFamilyIncome).toLocaleString('en-IN')}</span>}
          </div>
        </div>

        {scholarship.instructions && (
          <div className="details-section">
            <h2>{t('scholarship.instructions')}</h2>
            <p>{scholarship.instructions}</p>
          </div>
        )}

        <div className="official-links-box">
          <h3>{t('scholarship.moreInformation')} / {t('scholarship.applyHere')}</h3>
          <div className="links-row">
            <button type="button" className="button primary" onClick={() => navigate(`/student/apply/${scholarship.id}`)}>
              {t('scholarship.applyNow')}
            </button>
            {scholarship.officialWebsiteUrl && (
              <a
                className="button outline"
                href={scholarship.officialWebsiteUrl}
                target="_blank"
                rel="noopener noreferrer"
              >
                <ExternalLink size={16} />
                {t('scholarship.moreInformation')}: {t('scholarship.visitOfficialWebsite')}
              </a>
            )}
            {scholarship.applicationPortalUrl && hasPortal && (
              <a
                className="button outline"
                href={scholarship.applicationPortalUrl}
                target="_blank"
                rel="noopener noreferrer"
              >
                <ExternalLink size={16} />
                {t('scholarship.applyHere')}: {t('scholarship.visitApplicationPortal')}
              </a>
            )}
            {scholarship.sourceReferenceUrl && scholarship.sourceReferenceUrl !== scholarship.officialWebsiteUrl && (
              <a
                className="button ghost"
                href={scholarship.sourceReferenceUrl}
                target="_blank"
                rel="noopener noreferrer"
              >
                <ExternalLink size={15} />
                {t('scholarship.referenceSource')}: {t('scholarship.viewReference')}
              </a>
            )}
          </div>
          {!scholarship.officialWebsiteUrl && <p className="muted-note" style={{ marginTop: 10 }}>{t('scholarship.noOfficialUrl')}</p>}
        </div>

        <div className="source-box">
          <h4><ShieldCheck size={16} /> {t('scholarship.sourceVerification')}</h4>
          <div className="source-meta-grid">
            <span><strong>{t('scholarship.verificationStatus')}:</strong> {scholarship.verificationStatus}</span>
            <span><strong>{t('scholarship.lastRetrieved')}:</strong> {scholarship.lastRetrievedAt ? new Date(scholarship.lastRetrievedAt).toLocaleString() : '—'}</span>
            <span><strong>{t('scholarship.lastVerified')}:</strong> {scholarship.lastVerifiedAt ? new Date(scholarship.lastVerifiedAt).toLocaleString() : '—'}</span>
          </div>
        </div>
      </section>
    </div>
  )
}
