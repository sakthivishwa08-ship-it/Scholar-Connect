import { useEffect, useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import { Search, CalendarDays, BadgeCheck, ArrowRight, Check, Bell, HelpCircle, ExternalLink, Heart, AlertCircle, Upload, Eye, XCircle, Globe2, ShieldCheck } from 'lucide-react'
import { useTranslation } from 'react-i18next'
import { useAuth } from '../../context/AuthContext'
import { getProfile, fetchProfileFromApi, saveProfileToApi, getProfileCompletion, getInitials } from '../../services/profileService'
import { checkEligibility, checkEligibilityWithApi } from '../../services/eligibilityService'
import { fetchScholarships, fetchHighlights, fetchFavourites, fetchRecommendations, toggleScholarshipFavourite, fetchExternalPortals } from '../../services/scholarshipService'
import { LiveStatusBadge, SourceOriginBadge } from '../../components/ScholarshipBadges'
import { SUPPORTED_LANGUAGES } from '../../i18n'
import api from '../../services/api'

const Head = ({ title, subtitle, action }) => (
  <div className="page-head">
    <div>
      <h1>{title}</h1>
      {subtitle && <p>{subtitle}</p>}
    </div>
    {action}
  </div>
)

export function StudentDashboard() {
  const { auth } = useAuth()
  const { t, i18n } = useTranslation()
  const navigate = useNavigate()
  const [profile, setProfile] = useState(() => getProfile(auth?.email))
  const [highlights, setHighlights] = useState({ recentlyDiscovered: [], closingSoon: [] })
  const [allCount, setAllCount] = useState(0)
  const [recommendedCount, setRecommendedCount] = useState(0)
  const [apps, setApps] = useState([])
  const lang = (i18n.language || 'en').split('-')[0]

  useEffect(() => {
    fetchProfileFromApi(auth?.email).then(setProfile)
    fetchHighlights(lang).then(setHighlights)
    fetchScholarships({ lang }).then((list) => setAllCount(Array.isArray(list) ? list.length : 0))
    fetchRecommendations(lang).then((res) => {
      if (res) setRecommendedCount(res.eligibleCount ?? res.recommendations.length)
      else setRecommendedCount(checkEligibility(getProfile(auth?.email)).recommendations.length)
    })
    api.get('/applications').then(({ data }) => {
      if (Array.isArray(data)) setApps(data)
    }).catch(() => setApps([]))
  }, [auth?.email, lang])

  const completion = getProfileCompletion(profile)

  return (
    <>
      <Head
        title={`${t('student.welcome')}, ${profile.studentName || auth?.name || t('app.studentRole')}`}
        subtitle={t('student.dashboardSub')}
      />
      <div className="stat-grid">
        <div className="stat-card">
          <span className="stat-icon purple"><BadgeCheck /></span>
          <div><small>{t('student.profileCompletion')}</small><strong>{completion}%</strong></div>
          <div className="progress"><i style={{ width: `${completion}%` }} /></div>
        </div>
        <div className="stat-card">
          <span className="stat-icon blue"><Search /></span>
          <div><small>{t('student.availableScholarships')}</small><strong>{allCount}</strong></div>
        </div>
        <div className="stat-card">
          <span className="stat-icon green"><Check /></span>
          <div><small>{t('student.matchingScholarships')}</small><strong>{recommendedCount}</strong></div>
        </div>
        <div className="stat-card">
          <span className="stat-icon amber"><CalendarDays /></span>
          <div><small>{t('student.submittedApplications')}</small><strong>{apps.length}</strong></div>
        </div>
      </div>

      <div className="dashboard-grid">
        <section className="panel">
          <div className="panel-title">
            <div>
              <h2>{t('student.closingSoonTitle')}</h2>
              <p>{t('student.closingSoonSub')}</p>
            </div>
            <button className="text-button" onClick={() => navigate('/student/explore')}>{t('student.viewAll')}</button>
          </div>
          {highlights.closingSoon.slice(0, 4).map((s) => (
            <div className="scholarship-row clickable" key={s.id} onClick={() => navigate(`/student/scholarships/${s.id}`)}>
              <div className="scholarship-logo">{(s.title || 'S')[0]}</div>
              <div>
                <strong>{s.title}</strong>
                <small>{s.providerName}</small>
              </div>
              <b>{s.amountDisplay}</b>
              <LiveStatusBadge status={s.liveStatus} />
            </div>
          ))}
        </section>

        <section className="panel">
          <div className="panel-title"><h2>{t('student.applicationStatus')}</h2></div>
          <div className="status-ring">
            <div><strong>{apps.length}</strong><small>{t('nav.applications')}</small></div>
          </div>
          <div className="status-list">
            <span><i className="dot purple-dot" />Under Review <b>{apps.filter((a) => /review/i.test(a.status)).length}</b></span>
            <span><i className="dot green-dot" />Approved <b>{apps.filter((a) => /approved/i.test(a.status)).length}</b></span>
            <span><i className="dot blue-dot" />Submitted <b>{apps.filter((a) => /submitted/i.test(a.status)).length}</b></span>
          </div>
        </section>
      </div>

      {highlights.recentlyDiscovered.length > 0 && (
        <section className="panel" style={{ marginTop: 14 }}>
          <div className="panel-title">
            <div>
              <h2>{t('student.recentUpdates')}</h2>
              <p>{t('student.recentUpdatesSub')}</p>
            </div>
            <button className="text-button" onClick={() => navigate('/student/explore')}>{t('student.viewAll')}</button>
          </div>
          {highlights.recentlyDiscovered.slice(0, 4).map((s) => (
            <div className="scholarship-row clickable" key={s.id} onClick={() => navigate(`/student/scholarships/${s.id}`)}>
              <div className="scholarship-logo">{(s.title || 'S')[0]}</div>
              <div>
                <strong>{s.title}</strong>
                <small>{s.providerName}</small>
              </div>
              <b>{s.amountDisplay || '—'}</b>
              <LiveStatusBadge status={s.liveStatus} />
            </div>
          ))}
        </section>
      )}
    </>
  )
}

export function Profile() {
  const { auth } = useAuth()
  const { t } = useTranslation()
  const [profile, setProfile] = useState(() => getProfile(auth?.email))
  const [saved, setSaved] = useState(false)
  const [readyDocuments, setReadyDocuments] = useState([])

  useEffect(() => {
    fetchProfileFromApi(auth?.email).then((data) => {
      setProfile(data)
      if (data.readyDocuments) {
        setReadyDocuments(String(data.readyDocuments).split(',').map((s) => s.trim()).filter(Boolean))
      }
    })
  }, [auth?.email])

  const completion = getProfileCompletion(profile)
  const set = (key, value) => setProfile((current) => ({ ...current, [key]: value }))

  const submit = async (e) => {
    e.preventDefault()
    await saveProfileToApi({ ...profile, readyDocuments: readyDocuments.join(', ') })
    setSaved(true)
  }

  const text = (key, label, type = 'text', required = false) => (
    <label>
      {label}
      <input type={type} required={required} value={profile[key] || ''} onChange={(e) => set(key, e.target.value)} placeholder={label} />
    </label>
  )
  const select = (key, label, options) => (
    <label>
      {label}
      <select value={profile[key] || ''} onChange={(e) => set(key, e.target.value)}>
        {options.map((option) => <option key={option} value={option}>{option}</option>)}
      </select>
    </label>
  )

  return (
    <>
      <Head title={t('student.profileTitle')} subtitle={t('student.profileSub')} />
      <div className="profile-layout">
        <aside className="profile-card">
          <div className="profile-avatar">{getInitials(profile.studentName || auth?.name)}</div>
          <h2>{profile.studentName || auth?.name || t('app.studentRole')}</h2>
          <p>{profile.registrationNumber ? `Registration · ${profile.registrationNumber}` : t('student.profileSub')}</p>
          <div className="profile-progress">
            <div><span>{t('student.profileCompletion')}</span><b>{completion}%</b></div>
            <div className="progress"><i style={{ width: `${completion}%` }} /></div>
          </div>
        </aside>

        <form className="profile-content" onSubmit={submit}>
          <section className="profile-section">
            <div className="section-title"><h2>{t('student.personalDetails')}</h2></div>
            <div className="form-grid">
              {text('studentName', 'Student name as per 10th certificate', 'text', true)}
              {text('nameAsPerAadhaar', 'Name as per Aadhaar', 'text', true)}
              {text('dob', 'Date of birth', 'date')}
              {select('gender', 'Gender', ['', 'Female', 'Male', 'Other'])}
              {select('bloodGroup', 'Blood group', ['', 'A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'])}
              {text('nationality', 'Nationality')}
              {text('religion', 'Religion')}
              {select('minorityStatus', 'Minority status', ['No', 'Yes'])}
              {select('community', 'Community', ['', 'OC', 'BC', 'BCM', 'MBC', 'MBC/DNC', 'SC', 'SCA', 'ST'])}
              {text('caste', 'Caste')}
              {text('communityCertificateNumber', 'Community certificate number')}
              {text('aadhaarLast4', 'Aadhaar last 4 digits')}
              {text('emisNumber', 'EMIS number')}
              {select('firstGraduate', 'First graduate status', ['No', 'Yes'])}
              {text('disabilityStatus', 'Disability status (if applicable)')}
            </div>
          </section>

          <section className="profile-section">
            <div className="section-title"><h2>{t('student.contactAddress')}</h2></div>
            <div className="form-grid">
              {text('mobileNumber', 'Student mobile number', 'tel')}
              {text('email', 'Email ID', 'email')}
              {text('state', 'State')}
              {text('district', 'District')}
              {text('taluk', 'Taluk')}
              {text('village', 'Village')}
              {select('ruralArea', 'Rural area domicile', ['No', 'Yes'])}
              {text('pincode', 'Pincode')}
              {text('permanentAddress', 'Permanent address')}
              {text('communicationAddress', 'Communication address')}
            </div>
          </section>

          <section className="profile-section">
            <div className="section-title"><h2>{t('student.familyDetails')}</h2></div>
            <div className="form-grid">
              {text('fatherName', 'Father name')}
              {text('fatherOccupation', 'Father occupation')}
              {text('motherName', 'Mother name')}
              {text('motherOccupation', 'Mother occupation')}
              {text('guardianName', 'Guardian name (if applicable)')}
              {text('parentMobileNumber', 'Parent mobile number', 'tel')}
              {text('annualIncome', 'Annual family income (₹)', 'number')}
              {text('incomeCertificateNumber', 'Income certificate number')}
              {text('rationCardNumber', 'Family card / ration card number')}
            </div>
          </section>

          <section className="profile-section">
            <div className="section-title"><h2>{t('student.bankDetails')}</h2></div>
            <div className="form-grid">
              {text('bankName', 'Bank name')}
              {text('bankBranch', 'Branch name')}
              {text('accountNumberMasked', 'Account number')}
              {text('ifscCode', 'IFSC code')}
              {select('accountType', 'Account type', ['', 'Savings', 'Current'])}
              {text('accountHolderName', 'Account holder name')}
            </div>
          </section>

          <section className="profile-section">
            <div className="section-title"><h2>{t('student.academicDetails')}</h2></div>
            <div className="form-grid">
              {select('educationLevel', 'Education level', ['School', 'Diploma', 'Undergraduate', 'Postgraduate', 'PhD'])}
              {text('collegeName', 'Institution / College name')}
              {select('institutionType', 'Institution type', ['Government', 'Private', 'Aided'])}
              {text('courseName', 'Course name')}
              {text('department', 'Department / Branch')}
              {text('yearOfJoining', 'Year of joining', 'number')}
              {select('currentYear', 'Current year of study', ['1st Year', '2nd Year', '3rd Year', '4th Year'])}
              {text('dateOfAdmission', 'Date of admission', 'date')}
              {text('registrationNumber', 'Registration / Roll number')}
              {select('admissionType', 'Admission type', ['', 'Government', 'Management', 'Counselling'])}
              {select('studyMode', 'Mode of study', ['Regular', 'Part-time', 'Distance'])}
              {select('lateralEntry', 'Lateral entry', ['No', 'Yes'])}
              {select('residencyType', 'Hosteller / Day scholar', ['Day Scholar', 'Hosteller'])}
              {select('gradingSystem', 'Grading system', ['PERCENTAGE', 'CGPA'])}
              {text('percentage', 'Academic percentage (0-100)', 'number')}
              {text('cgpa', 'CGPA (0-10 scale)', 'number')}
              {text('previousSchools', 'Previous school details (6th-12th)')}
            </div>
          </section>

          <section className="profile-section">
            <div className="section-title">
              <h2>{t('student.documentsReady')}</h2>
              <b>{readyDocuments.length}/10</b>
            </div>
            <div className="form-grid">
              {['Aadhaar card', '10th marksheet', '12th marksheet', 'Transfer Certificate (TC)', 'Community Certificate', 'Income Certificate', 'First Graduate Certificate', 'Student bank passbook - first page', 'Aadhaar-linked mobile phone for OTP', 'Ration card / Family card'].map((docName) => (
                <label className="check" key={docName}>
                  <input
                    type="checkbox"
                    checked={readyDocuments.includes(docName)}
                    onChange={(e) => setReadyDocuments((cur) => (e.target.checked ? [...cur, docName] : cur.filter((item) => item !== docName)))}
                  />
                  {docName}
                </label>
              ))}
            </div>
          </section>

          <button className="button primary" type="submit">{t('student.saveProfileBtn')}</button>
          {saved && <div className="form-success">{t('student.profileSavedMsg')}</div>}
        </form>
      </div>
    </>
  )
}

export function Explore() {
  const { t, i18n } = useTranslation()
  const navigate = useNavigate()
  const [activeTab, setActiveTab] = useState('demo')
  const [query, setQuery] = useState('')
  const [category, setCategory] = useState('All')
  const [statusFilter, setStatusFilter] = useState('')
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)

  const [portals, setPortals] = useState([])
  const [portalsLoading, setPortalsLoading] = useState(true)
  const [portalQuery, setPortalQuery] = useState('')
  const [portalType, setPortalType] = useState('ALL')
  const [portalState, setPortalState] = useState('ALL')
  const [portalEdu, setPortalEdu] = useState('ALL')

  const lang = (i18n.language || 'en').split('-')[0]

  useEffect(() => {
    let active = true
    setLoading(true)
    fetchScholarships({ lang, search: query, category, status: statusFilter })
      .then((data) => { if (active) setItems(data) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [lang, query, category, statusFilter])

  useEffect(() => {
    let active = true
    setPortalsLoading(true)
    fetchExternalPortals()
      .then((data) => { if (active) setPortals(data) })
      .catch(() => { if (active) setPortals([]) })
      .finally(() => { if (active) setPortalsLoading(false) })
    return () => { active = false }
  }, [])

  const toggleFav = async (id) => {
    const nextState = await toggleScholarshipFavourite(id)
    setItems((prev) => prev.map((item) => (item.id === id ? { ...item, favourite: nextState } : item)))
  }

  const filteredPortals = portals.filter((p) => {
    const q = portalQuery.trim().toLowerCase()
    const matchesSearch = !q ||
      (p.name || '').toLowerCase().includes(q) ||
      (p.organisation || '').toLowerCase().includes(q) ||
      (p.description || '').toLowerCase().includes(q)
    const matchesType = portalType === 'ALL' || p.providerType === portalType
    const matchesState = portalState === 'ALL' || (p.stateScope || '').toLowerCase().includes(portalState.toLowerCase())
    const matchesEdu = portalEdu === 'ALL' || (p.educationLevel || '').toLowerCase().includes(portalEdu.toLowerCase())
    return matchesSearch && matchesType && matchesState && matchesEdu
  })

  return (
    <>
      <Head
        title={t('student.exploreTitle')}
        subtitle={
          activeTab === 'demo'
            ? `${items.length} Demo Scholarships – For Testing (in-app application workflow)`
            : `${filteredPortals.length} verified official & discovery scholarship portals`
        }
      />

      <div className="explore-tabs">
        <button
          type="button"
          className={`tab-pill ${activeTab === 'demo' ? 'active' : ''}`}
          onClick={() => setActiveTab('demo')}
        >
          <BadgeCheck size={16} />
          Demo Scholarships – For Testing ({items.length})
        </button>
        <button
          type="button"
          className={`tab-pill ${activeTab === 'real' ? 'active' : ''}`}
          onClick={() => setActiveTab('real')}
        >
          <Globe2 size={16} />
          Explore Real Scholarships ({portals.length})
        </button>
      </div>

      {activeTab === 'demo' ? (
        <>
          <div className="info-banner" style={{ marginBottom: 14, marginTop: 0 }}>
            <AlertCircle size={16} />
            <span>
              <strong>Demo Scholarship – For Testing:</strong> These scholarships are curated demonstration records inside Scholar Connect for testing eligibility checking, document uploads, application tracking, and admin approvals.
            </span>
          </div>

          <div className="filter-bar">
            <div className="search-field">
              <Search />
              <input value={query} onChange={(e) => setQuery(e.target.value)} placeholder={t('student.searchPlaceholder')} />
            </div>
            <select value={category} onChange={(e) => setCategory(e.target.value)}>
              <option value="All">{t('student.allCategories')}</option>
              <option value="Merit">Merit</option>
              <option value="Government">Government</option>
              <option value="State">State</option>
              <option value="Private">Private</option>
              <option value="Community">Community</option>
              <option value="Income">Income</option>
            </select>
            <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
              <option value="">{t('student.allStatuses')}</option>
              <option value="CURRENTLY_OPEN">{t('scholarship.status.CURRENTLY_OPEN')}</option>
              <option value="CLOSING_SOON">{t('scholarship.status.CLOSING_SOON')}</option>
              <option value="UPCOMING">{t('scholarship.status.UPCOMING')}</option>
              <option value="VERIFICATION_REQUIRED">{t('scholarship.status.VERIFICATION_REQUIRED')}</option>
              <option value="EXPIRED">{t('scholarship.status.EXPIRED')}</option>
            </select>
          </div>

          {loading ? (
            <div className="panel">{t('common.loading')}</div>
          ) : items.length === 0 ? (
            <div className="panel">{t('student.noScholarships')}</div>
          ) : (
            <div className="scholarship-grid">
              {items.map((s) => (
                <article className="scholarship-card" key={s.id}>
                  <div className="card-top">
                    <span className="scholarship-logo large">{(s.title || 'S')[0]}</span>
                    <div className="card-top-right">
                      <LiveStatusBadge status={s.liveStatus} />
                      <button className="fav-icon-btn" onClick={() => toggleFav(s.id)} title={t('scholarship.saveFavourite')}>
                        <Heart size={16} fill={s.favourite ? '#6C3BCE' : 'none'} color={s.favourite ? '#6C3BCE' : '#77728A'} />
                      </button>
                    </div>
                  </div>

                  <div className="badge-group">
                    <span className="origin-badge sample">Demo Scholarship – For Testing</span>
                  </div>

                  <SourceOriginBadge
                    providerType={s.providerType}
                    officialDomain={s.officialDomain}
                    sample={false}
                    externallyDiscovered={s.externallyDiscovered}
                  />

                  <h2>{s.title}</h2>
                  <p><strong>{t('scholarship.officialProvider')}:</strong> {s.providerName}</p>
                  <strong className="amount">{s.amountDisplay}</strong>
                  <p className="summary">{s.description}</p>
                  <div className="criteria-chips">
                    {s.minPercentage != null && <span>Min {s.minPercentage}%</span>}
                    {s.minCgpa != null && <span>Min {s.minCgpa} CGPA</span>}
                    {s.maxFamilyIncome != null && <span>Income &le; ₹{Number(s.maxFamilyIncome).toLocaleString('en-IN')}</span>}
                  </div>
                  {s.eligibilitySummary && <p className="elig-line"><strong>{t('scholarship.eligibility')}:</strong> {s.eligibilitySummary}</p>}

                  <div className="card-meta">
                    <span><CalendarDays />{t('scholarship.deadline')}: <b>{s.applicationDeadline || t('scholarship.status.VERIFICATION_REQUIRED')}</b></span>
                    <span>{s.category}</span>
                  </div>

                  {s.officialWebsiteUrl && (
                    <div className="card-external-links">
                      <a href={s.officialWebsiteUrl} target="_blank" rel="noopener noreferrer">
                        <ExternalLink size={13} /> {t('scholarship.visitOfficialWebsite')}
                      </a>
                      {s.applicationPortalUrl && s.applicationPortalUrl !== s.officialWebsiteUrl && (
                        <a href={s.applicationPortalUrl} target="_blank" rel="noopener noreferrer">
                          <ExternalLink size={13} /> {t('scholarship.visitApplicationPortal')}
                        </a>
                      )}
                    </div>
                  )}

                  <div className="card-actions">
                    <button className="button outline" onClick={() => navigate(`/student/scholarships/${s.id}`)}>
                      {t('scholarship.viewDetails')}
                    </button>
                    <button className="button primary" onClick={() => navigate(`/student/apply/${s.id}`)}>
                      {t('scholarship.applyNow')}
                    </button>
                  </div>
                </article>
              ))}
            </div>
          )}
        </>
      ) : (
        <>
          <div className="redirect-banner">
            <ExternalLink size={18} style={{ flexShrink: 0, marginTop: 2 }} />
            <div>
              <strong>External Provider Redirect Notice:</strong> Clicking <b>Visit Official Website</b> opens the external portal in a new browser tab. Third-party discovery platforms are clearly marked as External Discovery Portals. External applications are submitted on those websites directly, not inside Scholar Connect.
            </div>
          </div>

          <div className="filter-bar">
            <div className="search-field">
              <Search />
              <input
                value={portalQuery}
                onChange={(e) => setPortalQuery(e.target.value)}
                placeholder="Search real portals by scholarship name or provider"
              />
            </div>
            <select value={portalType} onChange={(e) => setPortalType(e.target.value)}>
              <option value="ALL">All Source Types</option>
              <option value="GOVERNMENT">Government</option>
              <option value="INSTITUTION">University / Institution</option>
              <option value="THIRD_PARTY">External Discovery Portal</option>
            </select>
            <select value={portalState} onChange={(e) => setPortalState(e.target.value)}>
              <option value="ALL">All States</option>
              <option value="All India">All India</option>
              <option value="Tamil Nadu">Tamil Nadu</option>
            </select>
            <select value={portalEdu} onChange={(e) => setPortalEdu(e.target.value)}>
              <option value="ALL">All Education Levels</option>
              <option value="School">School</option>
              <option value="Undergraduate">Undergraduate</option>
              <option value="Postgraduate">Postgraduate</option>
            </select>
          </div>

          {portalsLoading ? (
            <div className="panel">{t('common.loading')}</div>
          ) : filteredPortals.length === 0 ? (
            <div className="panel">No external portals matched your filter criteria.</div>
          ) : (
            <div className="scholarship-grid">
              {filteredPortals.map((p) => {
                const isThirdParty = p.providerType === 'THIRD_PARTY'
                return (
                  <article className="scholarship-card" key={p.id}>
                    <div className="card-top">
                      <span className="scholarship-logo large"><Globe2 size={20} /></span>
                      <span className={`origin-badge ${isThirdParty ? 'third-party' : 'official'}`}>
                        {isThirdParty ? <ExternalLink size={12} /> : <ShieldCheck size={12} />}
                        {p.sourceTypeLabel}
                      </span>
                    </div>

                    <h2>{p.name}</h2>
                    <p><strong>Organisation:</strong> {p.organisation}</p>
                    <p className="summary">{p.description}</p>

                    <div className="criteria-chips">
                      <span>{p.stateScope}</span>
                      <span>{p.educationLevel}</span>
                    </div>

                    <p className="elig-line" style={{ marginTop: 12 }}>
                      <strong>Official URL:</strong> {p.officialWebsiteUrl}
                    </p>

                    <div className="card-meta">
                      <span>Last Verified: <b>{p.lastVerifiedAt ? new Date(p.lastVerifiedAt).toLocaleDateString('en-IN') : 'Verified'}</b></span>
                      <span>External Portal</span>
                    </div>

                    <div className="card-actions" style={{ gridTemplateColumns: '1fr' }}>
                      <a
                        className="button primary"
                        href={p.officialWebsiteUrl}
                        target="_blank"
                        rel="noopener noreferrer"
                      >
                        <ExternalLink size={15} /> Visit Official Website
                      </a>
                    </div>
                  </article>
                )
              })}
            </div>
          )}
        </>
      )}
    </>
  )
}

export function Favourites() {
  const { t, i18n } = useTranslation()
  const navigate = useNavigate()
  const [items, setItems] = useState([])
  const lang = (i18n.language || 'en').split('-')[0]

  useEffect(() => {
    fetchFavourites(lang).then(setItems)
  }, [lang])

  const removeFav = async (id) => {
    await toggleScholarshipFavourite(id)
    setItems((prev) => prev.filter((item) => item.id !== id))
  }

  return (
    <>
      <Head title={t('student.favouritesTitle')} subtitle={t('student.favouritesSub')} />
      {items.length === 0 ? (
        <section className="panel"><p>{t('student.noFavourites')}</p></section>
      ) : (
        <div className="scholarship-grid">
          {items.map((s) => (
            <article className="scholarship-card" key={s.id}>
              <div className="card-top">
                <span className="scholarship-logo large">{(s.title || 'S')[0]}</span>
                <LiveStatusBadge status={s.liveStatus} />
              </div>
              <h2>{s.title}</h2>
              <p>{s.providerName}</p>
              <strong className="amount">{s.amountDisplay}</strong>
              <p className="summary">{s.description}</p>
              <div className="card-actions">
                <button className="button outline" onClick={() => removeFav(s.id)}>{t('common.delete')}</button>
                <button className="button primary" onClick={() => navigate(`/student/scholarships/${s.id}`)}>{t('scholarship.viewDetails')}</button>
              </div>
            </article>
          ))}
        </div>
      )}
    </>
  )
}

export function Eligibility() {
  const { auth } = useAuth()
  const { t, i18n } = useTranslation()
  const navigate = useNavigate()
  const [profile, setProfile] = useState(() => getProfile(auth?.email))
  const [result, setResult] = useState(null)
  const [checking, setChecking] = useState(true)
  const lang = (i18n.language || 'en').split('-')[0]

  useEffect(() => {
    let active = true
    async function loadAndCheck() {
      const p = await fetchProfileFromApi(auth?.email)
      const res = await checkEligibilityWithApi(null, lang)
      if (active) {
        setProfile(p)
        setResult(res)
        setChecking(false)
      }
    }
    loadAndCheck()
    return () => { active = false }
  }, [auth?.email, lang])

  const check = async (e) => {
    e.preventDefault()
    setChecking(true)
    const res = await checkEligibilityWithApi(profile, lang)
    setResult(res)
    setChecking(false)
  }

  return (
    <>
      <Head title={t('student.eligibilityTitle')} subtitle={t('student.eligibilitySub')} />
      <div className="eligibility-layout">
        <form className="panel eligibility-form" onSubmit={check}>
          <div className="section-title">
            <h2>{t('student.savedProfileSummary')}</h2>
            <button type="button" className="button outline small" onClick={() => navigate('/student/profile')}>Update Profile</button>
          </div>
          <div className="form-grid">
            <label>Grading & Score<input readOnly value={profile.gradingSystem === 'CGPA' ? `CGPA: ${profile.cgpa || 'Not entered'}` : `Percentage: ${profile.percentage || 'Not entered'}%`} /></label>
            <label>Annual family income<input readOnly value={profile.annualIncome ? `₹${Number(profile.annualIncome).toLocaleString('en-IN')}` : t('common.notEntered')} /></label>
            <label>Community<input readOnly value={profile.community || t('common.notEntered')} /></label>
            <label>Gender<input readOnly value={profile.gender || t('common.notEntered')} /></label>
            <label>Course & Year<input readOnly value={`${profile.courseName || '—'} (${profile.currentYear || '—'})`} /></label>
            <label>State / Rural / Minority<input readOnly value={`${profile.state || '—'} · Rural: ${profile.ruralArea || 'No'} · Minority: ${profile.minorityStatus || 'No'}`} /></label>
          </div>
          <button className="button primary" type="submit" disabled={checking}>{checking ? 'Evaluating...' : t('student.checkEligibilityBtn')}</button>
        </form>

        <aside className="panel result-panel">
          <h2>{t('student.eligibilityResultTitle')}</h2>
          {result ? (
            <div className="eligibility-result" style={{ textAlign: 'left', padding: 10 }}>
              <div className="stat-summary-bar">
                <span>Total Evaluated: <b>{result.totalEvaluated ?? result.recommendations.length}</b></span>
                <span>Eligible: <b>{result.eligibleCount ?? result.recommendations.length}</b></span>
                <span>Need Info: <b>{result.additionalInfoCount ?? 0}</b></span>
                <span>Ineligible: <b>{result.ineligibleCount ?? 0}</b></span>
              </div>
              <p>{result.disclaimer}</p>
            </div>
          ) : (
            <div className="empty-result"><BadgeCheck /><p>{t('student.preliminaryDisclaimer')}</p></div>
          )}
        </aside>
      </div>

      {result && (
        <>
          <section className="panel" style={{ marginTop: 16 }}>
            <div className="panel-title"><h2>Eligible Scholarships ({result.recommendations.length})</h2></div>
            {result.recommendations.length === 0 ? (
              <p className="muted-note">No scholarships currently pass all mandatory conditions for your saved profile.</p>
            ) : (
              <div className="scholarship-grid" style={{ marginTop: 12 }}>
                {result.recommendations.map((item) => (
                  <article className="scholarship-card" key={item.scholarship.id}>
                    <div className="card-top">
                      <span className="scholarship-logo large">{item.scholarship.title[0]}</span>
                      <LiveStatusBadge status={item.scholarship.liveStatus} />
                    </div>
                    <h2>{item.scholarship.title}</h2>
                    <p>{item.scholarship.providerName}</p>
                    <strong className="amount">{item.scholarship.amountDisplay}</strong>
                    <div className="reason"><BadgeCheck /><span><b>Why eligible</b><small>{item.reasons.join(' · ')}</small></span></div>
                    <div className="card-actions">
                      <button className="button outline" onClick={() => navigate(`/student/scholarships/${item.scholarship.id}`)}>{t('scholarship.viewDetails')}</button>
                      <button className="button primary" onClick={() => navigate(`/student/apply/${item.scholarship.id}`)}>{t('scholarship.applyNow')}</button>
                    </div>
                  </article>
                ))}
              </div>
            )}
          </section>

          {result.additionalInfoRequired?.length > 0 && (
            <section className="panel" style={{ marginTop: 14 }}>
              <div className="panel-title">
                <h2>Additional Profile Information Required ({result.additionalInfoRequired.length})</h2>
                <button className="button outline small" onClick={() => navigate('/student/profile')}>Update Profile</button>
              </div>
              {result.additionalInfoRequired.map((item) => (
                <div className="reason" key={item.scholarship.id}>
                  <AlertCircle />
                  <span>
                    <b>{item.scholarship.title} ({item.scholarship.amountDisplay})</b>
                    <small>Missing / Unverified: {(item.unverifiedChecks || []).join(' · ')}</small>
                  </span>
                </div>
              ))}
            </section>
          )}

          {result.ineligible?.length > 0 && (
            <section className="panel" style={{ marginTop: 14 }}>
              <div className="panel-title"><h2>Not Eligible ({result.ineligible.length})</h2></div>
              {result.ineligible.map((item) => (
                <div className="reason" key={item.scholarship.id}>
                  <XCircle />
                  <span>
                    <b>{item.scholarship.title}</b>
                    <small>{(item.failedReasons || []).join(' · ')}</small>
                  </span>
                </div>
              ))}
            </section>
          )}
        </>
      )}
    </>
  )
}

export function Recommended() {
  const { auth } = useAuth()
  const { t, i18n } = useTranslation()
  const navigate = useNavigate()
  const [data, setData] = useState(null)
  const lang = (i18n.language || 'en').split('-')[0]

  useEffect(() => {
    fetchRecommendations(lang).then((res) => {
      if (res) setData(res)
      else setData(checkEligibility(getProfile(auth?.email)))
    })
  }, [auth?.email, lang])

  const items = data?.recommendations || []

  return (
    <>
      <Head title={t('student.recommendedTitle')} subtitle={t('student.recommendedSub')} />
      <div className="info-banner" style={{ marginBottom: 14 }}>
        <AlertCircle size={16} />
        <span>{data?.disclaimer || t('student.preliminaryDisclaimer')}</span>
      </div>

      {data?.missingProfileFields?.length > 0 && (
        <div className="panel" style={{ marginBottom: 14 }}>
          <strong>{t('student.missingFieldsPrompt')}</strong> {data.missingProfileFields.join(', ')}
        </div>
      )}

      <div className="recommend-grid">
        {items.length ? (
          items.map(({ scholarship: s, matchScore, reasons }) => (
            <article className="recommend-card" key={s.id}>
              <div className="match-score"><strong>{matchScore}%</strong><small>match</small></div>
              <span className="scholarship-logo large">{(s.title || 'S')[0]}</span>
              <div style={{ marginTop: 10 }}><LiveStatusBadge status={s.liveStatus} /></div>
              <h2>{s.title}</h2>
              <p>{s.providerName}</p>
              <strong className="amount">{s.amountDisplay}</strong>
              <div className="reason">
                <BadgeCheck />
                <span>
                  <b>{t('student.whyRecommended')}</b>
                  <small>{reasons.join('. ')}</small>
                </span>
              </div>
              <div className="card-actions">
                <button className="button outline" onClick={() => navigate(`/student/scholarships/${s.id}`)}>
                  {t('scholarship.viewDetails')}
                </button>
                <button className="button primary" onClick={() => navigate(`/student/apply/${s.id}`)}>
                  {t('scholarship.applyNow')}
                </button>
              </div>
            </article>
          ))
        ) : (
          <section className="panel">
            <h2>{t('student.noMatchesTitle')}</h2>
            <p>{t('student.noMatchesDesc')}</p>
          </section>
        )}
      </div>
    </>
  )
}

export function Applications() {
  const { t } = useTranslation()
  const navigate = useNavigate()
  const [rows, setRows] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    api.get('/applications')
      .then(({ data }) => {
        if (Array.isArray(data)) setRows(data)
      })
      .catch(() => setRows([]))
      .finally(() => setLoading(false))
  }, [])

  return (
    <>
      <Head title={t('student.applicationsTitle')} subtitle={t('student.applicationsSub')} />
      {loading ? (
        <div className="panel">{t('common.loading')}</div>
      ) : rows.length === 0 ? (
        <section className="panel">
          <p>No applications submitted yet.</p>
          <button className="button primary" onClick={() => navigate('/student/explore')}>{t('nav.explore')}</button>
        </section>
      ) : (
        <section className="table-card">
          <table>
            <thead>
              <tr>
                <th>{t('nav.scholarships')}</th>
                <th>Application ID</th>
                <th>Submitted</th>
                <th>{t('scholarship.deadline')}</th>
                <th>Docs</th>
                <th>{t('common.status')}</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {rows.map((a) => (
                <tr key={a.applicationCode}>
                  <td><strong>{a.scholarshipTitle}</strong></td>
                  <td>{a.applicationCode}</td>
                  <td>{a.submittedAt ? new Date(a.submittedAt).toLocaleDateString() : '—'}</td>
                  <td>{a.deadline}</td>
                  <td>{a.docVerificationStatus}</td>
                  <td><span className={`status ${String(a.status).toLowerCase().replace(/[ _]/g, '-')}`}>{a.status}</span></td>
                  <td><button className="text-button" onClick={() => navigate(`/student/tracking?code=${encodeURIComponent(a.applicationCode)}`)}>Track <ArrowRight size={14} /></button></td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
      )}
    </>
  )
}

export function Tracking() {
  const { t } = useTranslation()
  const navigate = useNavigate()
  const [searchParams, setSearchParams] = useSearchParams()
  const [apps, setApps] = useState([])
  const [loading, setLoading] = useState(true)
  const [uploading, setUploading] = useState(false)
  const [msg, setMsg] = useState('')
  const selectedCode = searchParams.get('code')

  const reloadApps = () => {
    api.get('/applications')
      .then(({ data }) => { if (Array.isArray(data)) setApps(data) })
      .catch(() => setApps([]))
      .finally(() => setLoading(false))
  }

  useEffect(() => {
    reloadApps()
  }, [])

  if (loading) return <div className="panel">{t('common.loading')}</div>
  if (apps.length === 0) {
    return (
      <>
        <Head title={t('nav.tracking')} subtitle="Track your scholarship application milestones." />
        <section className="panel">
          <p>No applications found to track yet.</p>
          <button className="button primary" onClick={() => navigate('/student/explore')}>{t('nav.explore')}</button>
        </section>
      </>
    )
  }

  const active = apps.find((a) => a.applicationCode === selectedCode) || apps[0]
  const currentStep = Number(active.currentStep || 1)
  const finalLabel = active.status === 'REJECTED' ? 'Rejected' : active.status === 'WITHDRAWN' ? 'Withdrawn' : 'Approved'

  const uploadRequested = async (docType, file) => {
    if (!file) return
    setUploading(true)
    setMsg('')
    try {
      const formData = new FormData()
      formData.append('documentType', docType)
      formData.append('file', file)
      await api.post(`/applications/${active.id}/documents`, formData, { headers: { 'Content-Type': 'multipart/form-data' } })
      setMsg(`Uploaded ${docType} successfully. Your application is back under Document Verification.`)
      reloadApps()
    } catch (err) {
      setMsg(err.response?.data?.message || 'Upload failed.')
    } finally {
      setUploading(false)
    }
  }

  const previewDoc = async (docId) => {
    const res = await api.get(`/applications/documents/${docId}/file`, { responseType: 'blob' })
    window.open(URL.createObjectURL(res.data), '_blank', 'noopener,noreferrer')
  }

  const withdraw = async () => {
    if (!window.confirm(`Withdraw application ${active.applicationCode}?`)) return
    await api.post(`/applications/${active.id}/withdraw`)
    reloadApps()
  }

  return (
    <>
      <Head
        title={t('nav.tracking')}
        subtitle={`${active.scholarshipTitle} · ${active.applicationCode}`}
        action={apps.length > 1 && (
          <select value={active.applicationCode} onChange={(e) => setSearchParams({ code: e.target.value })}>
            {apps.map((a) => <option key={a.applicationCode} value={a.applicationCode}>{a.applicationCode} — {a.scholarshipTitle}</option>)}
          </select>
        )}
      />
      {msg && <div className="info-banner" style={{ marginBottom: 12 }}>{msg}</div>}
      <section className="tracking-card">
        <div className="tracking-summary">
          <div className="scholarship-logo large">{(active.scholarshipTitle || 'S')[0]}</div>
          <div>
            <h2>{active.scholarshipTitle}</h2>
            <p>{active.providerName} · Submitted {active.submittedAt ? new Date(active.submittedAt).toLocaleString() : '—'} · Last Updated {active.updatedAt ? new Date(active.updatedAt).toLocaleString() : '—'}</p>
            <small>Document Verification: <b>{active.docVerificationStatus}</b></small>
          </div>
          <span className={`status ${String(active.status).toLowerCase().replace(/[ _]/g, '-')}`}>{active.status}</span>
        </div>

        <div className="timeline">
          {['Submitted', 'Under Review', 'Document Verification', finalLabel].map((step, i) => {
            const stepNum = i + 1
            const cls = stepNum < currentStep || (stepNum === 4 && active.status === 'APPROVED')
              ? 'timeline-step complete'
              : stepNum === currentStep ? 'timeline-step current' : 'timeline-step'
            return (
              <div className={cls} key={step}>
                <div className="timeline-marker">{stepNum < currentStep || (stepNum === 4 && active.status === 'APPROVED') ? <Check /> : stepNum}</div>
                <div>
                  <strong>{step}</strong>
                  <small>{stepNum < currentStep ? 'Completed' : stepNum === currentStep ? 'Current stage' : 'Pending'}</small>
                </div>
              </div>
            )
          })}
        </div>

        {active.status === 'REJECTED' && active.rejectionReason && (
          <div className="form-error" style={{ marginTop: 16 }}>
            <strong>Rejection Reason:</strong> {active.rejectionReason}
          </div>
        )}

        {active.adminRemarks && active.status !== 'REJECTED' && (
          <div className="info-banner" style={{ marginTop: 16 }}>
            <strong>Admin Remarks:</strong> {active.adminRemarks}
          </div>
        )}

        {active.status === 'ADDITIONAL_DOCUMENTS_REQUIRED' && (
          <div className="official-links-box" style={{ marginTop: 16 }}>
            <h3>Additional Documents Requested ({active.requestedDocumentTypes || 'Document'})</h3>
            <p>{active.adminRemarks}</p>
            <label className="button primary small upload-btn-label" style={{ width: 'fit-content' }}>
              <Upload size={14} /> {uploading ? 'Uploading...' : `Upload ${active.requestedDocumentTypes || 'INCOME_CERTIFICATE'}`}
              <input
                type="file"
                accept=".pdf,.jpg,.jpeg,.png,image/*"
                style={{ display: 'none' }}
                disabled={uploading}
                onChange={(e) => {
                  const file = e.target.files?.[0]
                  if (file) uploadRequested((active.requestedDocumentTypes || 'INCOME_CERTIFICATE').split(',')[0].trim(), file)
                  e.target.value = ''
                }}
              />
            </label>
          </div>
        )}

        <div className="details-section" style={{ marginTop: 20 }}>
          <h3>Uploaded Documents ({(active.documents || []).length})</h3>
          <div className="doc-upload-list">
            {(active.documents || []).map((d) => (
              <div className="doc-upload-row" key={d.id}>
                <div>
                  <strong>{d.documentType}</strong>
                  <div className="muted-note">{d.originalFilename} · Verification: <b>{d.verificationStatus}</b> {d.reviewerRemark ? `(${d.reviewerRemark})` : ''}</div>
                </div>
                <button type="button" className="button outline small" onClick={() => previewDoc(d.id)}><Eye size={14} /> Preview</button>
              </div>
            ))}
          </div>
        </div>

        {(active.statusHistory || []).length > 0 && (
          <div className="details-section" style={{ marginTop: 20 }}>
            <h3>Status History</h3>
            <div className="source-box">
              {active.statusHistory.map((h) => (
                <div key={h.id} style={{ padding: '4px 0', fontSize: 13 }}>
                  <strong>{h.toStatus}</strong> · {new Date(h.changedAt).toLocaleString()} {h.remarks ? `— ${h.remarks}` : ''}
                </div>
              ))}
            </div>
          </div>
        )}

        {(active.status === 'SUBMITTED' || active.status === 'UNDER_REVIEW') && (
          <div style={{ marginTop: 16 }}>
            <button type="button" className="button outline small" onClick={withdraw}>Withdraw Application</button>
          </div>
        )}
      </section>
    </>
  )
}

export function Notifications() {
  const { t } = useTranslation()
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    api.get('/students/notifications')
      .then(({ data }) => { if (Array.isArray(data)) setItems(data) })
      .catch(() => {})
      .finally(() => setLoading(false))
  }, [])

  const markRead = async (id) => {
    try {
      await api.post(`/students/notifications/${id}/read`)
      setItems((prev) => prev.map((n) => (n.id === id ? { ...n, read: true } : n)))
    } catch {
      // Ignore offline error
    }
  }

  const markAllRead = async () => {
    try {
      const { data } = await api.post('/students/notifications/read-all')
      if (Array.isArray(data)) setItems(data)
    } catch {
      setItems((prev) => prev.map((n) => ({ ...n, read: true })))
    }
  }

  return (
    <>
      <Head
        title={t('student.notificationsTitle')}
        subtitle={t('student.notificationsSub')}
        action={items.some((n) => !n.read) && (
          <button className="button outline small" onClick={markAllRead}>Mark all as read</button>
        )}
      />
      {loading ? (
        <div className="panel">{t('common.loading')}</div>
      ) : items.length === 0 ? (
        <section className="panel"><p>No notifications yet. New scholarship matches and deadline reminders will appear here.</p></section>
      ) : (
        <section className="notification-list">
          {items.map((n) => (
            <article key={n.id}>
              <span className="notification-icon"><Bell /></span>
              <div>
                <strong>{n.title}</strong>
                <small>{n.message} {n.createdAt ? `· ${new Date(n.createdAt).toLocaleString()}` : ''}</small>
              </div>
              {!n.read && (
                <button className="button outline small" style={{ marginLeft: 'auto' }} onClick={() => markRead(n.id)}>
                  Mark as read
                </button>
              )}
            </article>
          ))}
        </section>
      )}
    </>
  )
}

export function Help() {
  const { t } = useTranslation()
  return (
    <>
      <Head title={t('student.helpTitle')} subtitle={t('student.helpSub')} />
      <div className="help-grid">
        <section className="panel">
          <h2>Frequently asked questions</h2>
          {[
            ['How is eligibility calculated?', 'Eligibility is assessed preliminarily from your percentage, annual family income, education level, course, state, and category. Always confirm on the official provider website.'],
            ['Are external scholarship links official?', 'Scholar Connect validates URLs and separates official government/institution portals from third-party reference articles.'],
            ['How do I switch languages?', 'Use the language selector in the header or update your preferred notification language in Settings.'],
          ].map(([q, a]) => (
            <details key={q}>
              <summary>{q}</summary>
              <p>{a}</p>
            </details>
          ))}
        </section>
        <section className="panel">
          <HelpCircle />
          <h2>{t('student.helpTitle')}</h2>
          <p>{t('home.footerNotice')}</p>
        </section>
      </div>
    </>
  )
}

export function Settings() {
  const { t } = useTranslation()
  const { auth, updateLanguagePreference } = useAuth()
  const [prefs, setPrefs] = useState({
    emailEnabled: true,
    newScholarshipAlerts: true,
    deadlineReminders: true,
    applicationUpdates: true,
    preferredLanguage: 'en',
  })
  const [saved, setSaved] = useState(false)
  const [pwForm, setPwForm] = useState({ currentPassword: '', newPassword: '', confirmPassword: '' })
  const [pwMsg, setPwMsg] = useState('')
  const [pwErr, setPwErr] = useState('')
  const [verifySent, setVerifySent] = useState(false)

  useEffect(() => {
    api.get('/students/notification-preferences').then(({ data }) => {
      if (data) {
        setPrefs({
          emailEnabled: Boolean(data.emailEnabled),
          newScholarshipAlerts: Boolean(data.newScholarshipAlerts),
          deadlineReminders: Boolean(data.deadlineReminders),
          applicationUpdates: Boolean(data.applicationUpdates),
          preferredLanguage: data.preferredLanguage || 'en',
        })
      }
    }).catch(() => {})
  }, [])

  const save = async (e) => {
    e.preventDefault()
    try {
      await api.put('/students/notification-preferences', prefs)
    } catch {
      localStorage.setItem('scholar-demo-notif-prefs', JSON.stringify(prefs))
    }
    await updateLanguagePreference(prefs.preferredLanguage)
    setSaved(true)
  }

  const changePassword = async (e) => {
    e.preventDefault()
    setPwErr('')
    setPwMsg('')
    if (pwForm.newPassword !== pwForm.confirmPassword) {
      setPwErr('New passwords do not match.')
      return
    }
    try {
      await api.post('/auth/change-password', {
        currentPassword: pwForm.currentPassword,
        newPassword: pwForm.newPassword,
      })
      setPwMsg('Password changed successfully.')
      setPwForm({ currentPassword: '', newPassword: '', confirmPassword: '' })
    } catch (err) {
      setPwErr(err.response?.data?.message || 'Unable to change password.')
    }
  }

  const resendVerification = async () => {
    try {
      await api.post('/auth/resend-verification')
      setVerifySent(true)
    } catch {
      // Ignore error
    }
  }

  return (
    <>
      <Head title={t('student.settingsTitle')} subtitle={t('student.settingsSub')} />
      <form className="panel settings-panel" onSubmit={save}>
        <h2>{t('student.emailPreferences')}</h2>
        {!auth?.emailVerified && (
          <div className="info-banner" style={{ marginBottom: 12, justifyContent: 'space-between' }}>
            <span>Email verification is pending for {auth?.email}.</span>
            <button type="button" className="button outline small" onClick={resendVerification}>
              {verifySent ? 'Verification Queued' : 'Resend Verification'}
            </button>
          </div>
        )}
        <label className="toggle-row">
          <span><strong>{t('student.enableEmailNotif')}</strong><small>{t('student.enableEmailNotifDesc')}</small></span>
          <input type="checkbox" checked={prefs.emailEnabled} onChange={(e) => setPrefs((p) => ({ ...p, emailEnabled: e.target.checked }))} />
        </label>
        <label className="toggle-row">
          <span><strong>{t('student.newScholarshipAlerts')}</strong><small>{t('student.newScholarshipAlertsDesc')}</small></span>
          <input type="checkbox" checked={prefs.newScholarshipAlerts} onChange={(e) => setPrefs((p) => ({ ...p, newScholarshipAlerts: e.target.checked }))} />
        </label>
        <label className="toggle-row">
          <span><strong>{t('student.deadlineReminders')}</strong><small>{t('student.deadlineRemindersDesc')}</small></span>
          <input type="checkbox" checked={prefs.deadlineReminders} onChange={(e) => setPrefs((p) => ({ ...p, deadlineReminders: e.target.checked }))} />
        </label>
        <label className="toggle-row">
          <span><strong>{t('student.applicationUpdates')}</strong><small>{t('student.applicationUpdatesDesc')}</small></span>
          <input type="checkbox" checked={prefs.applicationUpdates} onChange={(e) => setPrefs((p) => ({ ...p, applicationUpdates: e.target.checked }))} />
        </label>
        <label style={{ marginTop: 16 }}>
          {t('student.preferredNotifLang')}
          <select value={prefs.preferredLanguage} onChange={(e) => setPrefs((p) => ({ ...p, preferredLanguage: e.target.value }))}>
            {SUPPORTED_LANGUAGES.map((l) => <option key={l.code} value={l.code}>{l.nativeLabel} ({l.label})</option>)}
          </select>
        </label>
        <button className="button primary" type="submit" style={{ marginTop: 16 }}>{t('student.savePreferences')}</button>
        {saved && <div className="form-success">{t('student.preferencesSaved')}</div>}
      </form>

      <form className="panel settings-panel" style={{ marginTop: 14 }} onSubmit={changePassword}>
        <h2>Account Security — Change Password</h2>
        <div className="form-grid">
          <label>Current password<input type="password" required value={pwForm.currentPassword} onChange={(e) => setPwForm((p) => ({ ...p, currentPassword: e.target.value }))} /></label>
          <label>New password<input type="password" required minLength="6" value={pwForm.newPassword} onChange={(e) => setPwForm((p) => ({ ...p, newPassword: e.target.value }))} /></label>
          <label>Confirm new password<input type="password" required minLength="6" value={pwForm.confirmPassword} onChange={(e) => setPwForm((p) => ({ ...p, confirmPassword: e.target.value }))} /></label>
        </div>
        {pwErr && <div className="form-error">{pwErr}</div>}
        {pwMsg && <div className="form-success">{pwMsg}</div>}
        <button className="button outline" type="submit" style={{ marginTop: 14 }}>Update Password</button>
      </form>
    </>
  )
}
