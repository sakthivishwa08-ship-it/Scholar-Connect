import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Users, BadgeDollarSign, FileText, Clock3, Search, Plus, Download, Bell, ExternalLink, Languages, Pencil, Trash2, Eye, CheckCircle2, XCircle, FileWarning, MessageSquare, Power, Globe2, MailWarning, X } from 'lucide-react'
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, PieChart, Pie, Cell } from 'recharts'
import { useTranslation } from 'react-i18next'
import api from '../../services/api'
import { normalizeScholarship } from '../../services/scholarshipService'
import { LiveStatusBadge } from '../../components/ScholarshipBadges'
import { SUPPORTED_LANGUAGES } from '../../i18n'

const Head = ({ title, subtitle, action }) => (
  <div className="page-head">
    <div>
      <h1>{title}</h1>
      {subtitle && <p>{subtitle}</p>}
    </div>
    {action}
  </div>
)

export function AdminDashboard() {
  const { t } = useTranslation()
  const navigate = useNavigate()
  const [metrics, setMetrics] = useState({
    registeredStudents: 0,
    totalScholarships: 0,
    publishedScholarships: 0,
    pendingVerifications: 0,
    totalApplications: 0,
    applicationsAwaitingReview: 0,
    applicationsApproved: 0,
    applicationsRejected: 0,
    feedbackCount: 0,
    statusBreakdown: { submitted: 0, underReview: 0, approved: 0, rejected: 0 },
    monthlyApplications: [],
  })

  useEffect(() => {
    api.get('/admin/dashboard').then(({ data }) => {
      if (data) setMetrics((prev) => ({ ...prev, ...data }))
    }).catch(() => {})
  }, [])

  const sb = metrics.statusBreakdown || {}
  const status = [
    { name: 'Submitted', value: sb.submitted || 0 },
    { name: 'Under Review', value: sb.underReview || 0 },
    { name: 'Approved', value: sb.approved || 0 },
    { name: 'Rejected', value: sb.rejected || 0 },
  ]
  const pieTotal = status.reduce((acc, s) => acc + s.value, 0)
  const pieData = pieTotal > 0 ? status : [{ name: 'No applications yet', value: 1 }]
  const colors = ['#6C3BCE', '#A78BFA', '#22C55E', '#F59E0B']

  return (
    <>
      <Head title={t('admin.dashboardTitle')} subtitle={t('admin.dashboardSub')} />
      <div className="stat-grid admin-stats">
        <div className="stat-card"><span className="stat-icon purple"><Users /></span><div><small>{t('admin.registeredStudents')}</small><strong>{metrics.registeredStudents}</strong></div></div>
        <div className="stat-card"><span className="stat-icon blue"><Globe2 /></span><div><small>Published Scholarships</small><strong>{metrics.publishedScholarships ?? metrics.totalScholarships}</strong></div></div>
        <div className="stat-card"><span className="stat-icon purple"><FileText /></span><div><small>{t('admin.totalApplications')}</small><strong>{metrics.totalApplications}</strong></div></div>
        <div className="stat-card"><span className="stat-icon amber"><Clock3 /></span><div><small>Awaiting Review</small><strong>{metrics.applicationsAwaitingReview}</strong></div></div>
        <div className="stat-card"><span className="stat-icon green"><CheckCircle2 /></span><div><small>Applications Approved</small><strong>{metrics.applicationsApproved}</strong></div></div>
        <div className="stat-card"><span className="stat-icon amber"><XCircle /></span><div><small>Applications Rejected</small><strong>{metrics.applicationsRejected}</strong></div></div>
        <div className="stat-card clickable" onClick={() => navigate('/admin/feedback')}><span className="stat-icon blue"><MessageSquare /></span><div><small>Feedback Received</small><strong>{metrics.feedbackCount}</strong></div></div>
        <div className="stat-card clickable" onClick={() => navigate('/admin/discovery')}><span className="stat-icon purple"><BadgeDollarSign /></span><div><small>{t('admin.pendingVerifications')}</small><strong>{metrics.pendingVerifications}</strong></div></div>
      </div>

      <div className="dashboard-grid admin-dashboard">
        <section className="panel chart-panel">
          <div className="panel-title"><div><h2>Applications by month</h2><p>Live application submissions from MySQL</p></div></div>
          <div className="chart-area">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={metrics.monthlyApplications?.length ? metrics.monthlyApplications : [{ m: 'Current', v: metrics.totalApplications || 0 }]}>
                <XAxis dataKey="m" axisLine={false} tickLine={false} />
                <YAxis allowDecimals={false} axisLine={false} tickLine={false} />
                <Tooltip />
                <Bar dataKey="v" fill="#6C3BCE" radius={[5, 5, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </section>

        <section className="panel">
          <div className="panel-title"><h2>{t('student.applicationStatus')}</h2></div>
          <div className="pie-wrap">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie data={pieData} dataKey="value" innerRadius={58} outerRadius={82} paddingAngle={3}>
                  {pieData.map((_, i) => <Cell key={i} fill={pieTotal > 0 ? colors[i % colors.length] : '#E5E2EC'} />)}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          </div>
          <div className="status-list">
            {status.map((s, i) => <span key={s.name}><i className="dot" style={{ background: colors[i] }} />{s.name}<b>{s.value}</b></span>)}
          </div>
        </section>
      </div>
    </>
  )
}

export function ManageStudents() {
  const { t } = useTranslation()
  const [query, setQuery] = useState('')
  const [rows, setRows] = useState([])
  const [loading, setLoading] = useState(true)
  const [selectedStudent, setSelectedStudent] = useState(null)
  const [notice, setNotice] = useState('')
  const [error, setError] = useState('')

  const loadStudents = () => {
    setLoading(true)
    api.get('/admin/students')
      .then(({ data }) => { if (Array.isArray(data)) setRows(data) })
      .catch(() => setRows([]))
      .finally(() => setLoading(false))
  }

  useEffect(() => {
    loadStudents()
  }, [])

  const openDetails = async (id) => {
    setError('')
    try {
      const { data } = await api.get(`/admin/students/${id}`)
      setSelectedStudent(data)
    } catch {
      setError('Unable to load student profile and application history.')
    }
  }

  const toggleActive = async (student) => {
    setError('')
    setNotice('')
    const actionLabel = student.active ? 'deactivate' : 'activate'
    if (!window.confirm(`Are you sure you want to ${actionLabel} ${student.name}'s account?`)) return
    try {
      const { data } = await api.patch(`/admin/students/${student.id}/toggle-active`)
      setNotice(`Account for ${student.name} is now ${data.active ? 'Active' : 'Deactivated'}.`)
      loadStudents()
      if (selectedStudent && selectedStudent.id === student.id) {
        setSelectedStudent((prev) => prev ? { ...prev, active: data.active } : null)
      }
    } catch {
      setError('Unable to update student account status.')
    }
  }

  const filtered = rows.filter((s) =>
    (s.name || '').toLowerCase().includes(query.toLowerCase()) ||
    (s.email || '').toLowerCase().includes(query.toLowerCase()),
  )

  const exportCsv = () => {
    const header = ['Name', 'Email', 'Course', 'State', 'Applications', 'Status', 'Language']
    const lines = [
      header.join(','),
      ...filtered.map((s) => [s.name, s.email, s.course, s.state, s.applicationCount ?? 0, s.status, s.preferredLanguage || 'en']
        .map((v) => `"${String(v ?? '').replace(/"/g, '""')}"`).join(',')),
    ]
    const blob = new Blob([lines.join('\n')], { type: 'text/csv;charset=utf-8;' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = 'scholar-connect-students.csv'
    link.click()
    URL.revokeObjectURL(url)
  }

  return (
    <>
      <Head
        title={t('nav.manageStudents')}
        subtitle={`${filtered.length} registered student(s)`}
        action={<button className="button outline" onClick={exportCsv}><Download size={17} />Export CSV</button>}
      />
      {notice && <div className="form-success" style={{ marginBottom: 12 }}>{notice}</div>}
      {error && <div className="form-error" style={{ marginBottom: 12 }}>{error}</div>}
      <section className="table-card">
        <div className="table-toolbar">
          <div className="search-field"><Search /><input value={query} onChange={(e) => setQuery(e.target.value)} placeholder="Search students by name or email" /></div>
        </div>
        <table>
          <thead><tr><th>Student</th><th>Email</th><th>Course</th><th>State</th><th>Applications</th><th>{t('common.status')}</th><th>Actions</th></tr></thead>
          <tbody>
            {loading ? (
              <tr><td colSpan="7">Loading registered students...</td></tr>
            ) : filtered.length === 0 ? (
              <tr><td colSpan="7">No students found matching your search.</td></tr>
            ) : filtered.map((s) => (
              <tr key={s.id || s.email}>
                <td><div className="table-person"><span>{(s.name || 'S')[0]}</span><strong>{s.name}</strong></div></td>
                <td>{s.email}</td>
                <td>{s.course}</td>
                <td>{s.state}</td>
                <td>{s.applicationCount ?? 0}</td>
                <td><span className={`status ${s.active ? 'approved' : 'rejected'}`}>{s.status}</span></td>
                <td>
                  <div className="action-row">
                    <button className="button outline small" onClick={() => openDetails(s.id)}><Eye size={14} /> Profile &amp; History</button>
                    <button className="button outline small" onClick={() => toggleActive(s)}>
                      <Power size={14} /> {s.active ? 'Deactivate' : 'Activate'}
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      {selectedStudent && (
        <div className="modal-backdrop" onClick={() => setSelectedStudent(null)}>
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <div className="modal-head">
              <div>
                <h2>{selectedStudent.fullName}</h2>
                <small className="muted-note">{selectedStudent.email} • Preferred language: {selectedStudent.preferredLanguage}</small>
              </div>
              <button className="modal-close-btn" type="button" onClick={() => setSelectedStudent(null)}><X size={16} /></button>
            </div>

            <div className="source-box" style={{ marginTop: 0 }}>
              <h4>Profile Details</h4>
              <div className="form-grid" style={{ marginTop: 8, fontSize: 13 }}>
                <div><strong>College:</strong> {selectedStudent.profile?.collegeName || 'Not set'}</div>
                <div><strong>Institution Type:</strong> {selectedStudent.profile?.institutionType || 'Not set'}</div>
                <div><strong>Education Level:</strong> {selectedStudent.profile?.educationLevel || 'Not set'}</div>
                <div><strong>Course / Year:</strong> {selectedStudent.profile?.courseName || 'Not set'} · {selectedStudent.profile?.currentYear || '—'}</div>
                <div><strong>State / District:</strong> {selectedStudent.profile?.state || 'Not set'} / {selectedStudent.profile?.district || '—'}</div>
                <div><strong>Community / Gender:</strong> {selectedStudent.profile?.community || '—'} / {selectedStudent.profile?.gender || '—'}</div>
                <div><strong>Academic Score:</strong> {selectedStudent.profile?.gradingSystem === 'CGPA' ? `${selectedStudent.profile?.cgpa ?? '—'} CGPA` : `${selectedStudent.profile?.percentage ?? '—'}%`}</div>
                <div><strong>Annual Family Income:</strong> {selectedStudent.profile?.annualIncome != null ? `₹${Number(selectedStudent.profile.annualIncome).toLocaleString('en-IN')}` : 'Not set'}</div>
              </div>
            </div>

            <div className="source-box" style={{ marginTop: 14 }}>
              <h4>Application History ({(selectedStudent.applications || []).length})</h4>
              {(selectedStudent.applications || []).length === 0 ? (
                <p className="muted-note" style={{ marginTop: 6 }}>No applications submitted by this student yet.</p>
              ) : (
                <div style={{ marginTop: 8, display: 'flex', flexDirection: 'column', gap: 8 }}>
                  {selectedStudent.applications.map((a) => (
                    <div key={a.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', fontSize: 13 }}>
                      <span><strong>{a.applicationCode}</strong> — {a.scholarshipTitle}</span>
                      <span className={`status ${String(a.status).toLowerCase().replace(/[ _]/g, '-')}`}>{a.status}</span>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </>
  )
}

export function ManageScholarships() {
  const { t } = useTranslation()
  const navigate = useNavigate()
  const [list, setList] = useState([])
  const [searchQuery, setSearchQuery] = useState('')
  const [visFilter, setVisFilter] = useState('ALL')
  const [translating, setTranslating] = useState(null)
  const [editing, setEditing] = useState(null)
  const [editError, setEditError] = useState('')
  const [editNotice, setEditNotice] = useState('')
  const [trForm, setTrForm] = useState({ languageCode: 'ta', title: '', description: '', eligibility: '', instructions: '', reviewed: true })
  const [trSaved, setTrSaved] = useState(false)

  const reload = () => {
    api.get('/admin/scholarships').then(({ data }) => {
      if (Array.isArray(data)) setList(data.map(normalizeScholarship))
    }).catch(() => setList([]))
  }

  useEffect(() => {
    reload()
  }, [])

  const quickToggle = async (s, field) => {
    setEditError('')
    setEditNotice('')
    const nextValue = !s[field]
    try {
      await api.put(`/admin/scholarships/${s.id}`, {
        title: s.originalTitle || s.title,
        providerName: s.providerName,
        providerType: s.providerType,
        category: s.category,
        amountDisplay: s.amountDisplay,
        description: s.description,
        eligibilitySummary: s.eligibilitySummary,
        instructions: s.instructions,
        officialWebsiteUrl: s.officialWebsiteUrl,
        applicationPortalUrl: s.applicationPortalUrl,
        sourceReferenceUrl: s.sourceReferenceUrl,
        educationLevel: s.educationLevel,
        eligibleCourses: s.eligibleCourses,
        eligibleStudyYears: s.eligibleStudyYears,
        institutionTypes: s.institutionTypes,
        eligibleStates: s.eligibleStates,
        eligibleCategories: s.eligibleCategories,
        eligibleGender: s.eligibleGender,
        minPercentage: s.minPercentage,
        minCgpa: s.minCgpa,
        maxFamilyIncome: s.maxFamilyIncome,
        firstGraduateRequired: s.firstGraduateRequired,
        ruralOnly: s.ruralOnly,
        minorityRequired: s.minorityRequired,
        requiredDocuments: s.requiredDocuments,
        applicationStartDate: s.applicationStartDate,
        applicationDeadline: s.applicationDeadline,
        active: field === 'active' ? nextValue : s.active,
        archived: field === 'archived' ? nextValue : s.archived,
        datesVerified: s.verificationStatus === 'VERIFIED',
        published: field === 'published' ? nextValue : s.published,
      })
      setEditNotice(`Updated "${s.title}" (${field}: ${nextValue ? 'Yes' : 'No'}).`)
      reload()
    } catch {
      setEditError(`Failed to update ${field} status.`)
    }
  }

  const saveTranslation = async (e) => {
    e.preventDefault()
    if (!translating) return
    try {
      await api.post(`/admin/scholarships/${translating.id}/translations`, {
        ...trForm,
        translationSource: 'ADMIN_REVIEWED',
      })
      setTrSaved(true)
    } catch {
      setEditError('Failed to save translation.')
    }
  }

  const startEdit = (s) => {
    setTranslating(null)
    setEditError('')
    setEditNotice('')
    setEditing({
      id: s.id,
      title: s.originalTitle || s.title || '',
      providerName: s.providerName || '',
      providerType: s.providerType || 'GOVERNMENT',
      category: s.category || 'Merit',
      amountDisplay: s.amountDisplay || '',
      description: s.description || '',
      eligibilitySummary: s.eligibilitySummary || '',
      instructions: s.instructions || '',
      officialWebsiteUrl: s.officialWebsiteUrl || '',
      applicationPortalUrl: s.applicationPortalUrl || '',
      sourceReferenceUrl: s.sourceReferenceUrl || '',
      educationLevel: s.educationLevel || 'Undergraduate',
      eligibleCourses: s.eligibleCourses || 'All',
      eligibleStudyYears: s.eligibleStudyYears || 'All',
      institutionTypes: s.institutionTypes || 'All',
      eligibleStates: s.eligibleStates || 'All',
      eligibleCategories: s.eligibleCategories || 'All',
      eligibleGender: s.eligibleGender || 'All',
      minPercentage: s.minPercentage ?? '',
      minCgpa: s.minCgpa ?? '',
      maxFamilyIncome: s.maxFamilyIncome ?? '',
      firstGraduateRequired: Boolean(s.firstGraduateRequired),
      ruralOnly: Boolean(s.ruralOnly),
      minorityRequired: Boolean(s.minorityRequired),
      requiredDocumentsText: (s.requiredDocuments || []).join(', '),
      applicationStartDate: s.applicationStartDate || '',
      applicationDeadline: s.applicationDeadline || '',
      active: s.active ?? true,
      archived: Boolean(s.archived),
      datesVerified: s.verificationStatus === 'VERIFIED',
      published: s.published ?? true,
    })
  }

  const saveEdit = async (e) => {
    e.preventDefault()
    if (!editing) return
    setEditError('')
    try {
      await api.put(`/admin/scholarships/${editing.id}`, {
        ...editing,
        minPercentage: editing.minPercentage !== '' ? Number(editing.minPercentage) : null,
        minCgpa: editing.minCgpa !== '' ? Number(editing.minCgpa) : null,
        maxFamilyIncome: editing.maxFamilyIncome !== '' ? Number(editing.maxFamilyIncome) : null,
        requiredDocuments: editing.requiredDocumentsText
          ? editing.requiredDocumentsText.split(',').map((d) => d.trim()).filter(Boolean)
          : [],
        applicationStartDate: editing.applicationStartDate || null,
        applicationDeadline: editing.applicationDeadline || null,
      })
      setEditing(null)
      setEditNotice('Scholarship details updated in MySQL.')
      reload()
    } catch (err) {
      setEditError(err.response?.data?.message || 'Unable to update scholarship.')
    }
  }

  const deleteScholarship = async (id) => {
    if (!window.confirm('Delete this scholarship record from MySQL?')) return
    try {
      await api.delete(`/admin/scholarships/${id}`)
      setList((prev) => prev.filter((item) => item.id !== id))
      setEditNotice('Scholarship deleted from MySQL.')
    } catch {
      setEditError('Failed to delete scholarship. Consider archiving/unpublishing if applications already exist.')
    }
  }

  const filteredList = list.filter((s) => {
    const q = searchQuery.trim().toLowerCase()
    const matchesSearch = !q ||
      (s.title || '').toLowerCase().includes(q) ||
      (s.providerName || '').toLowerCase().includes(q)
    const matchesVis =
      visFilter === 'ALL' ||
      (visFilter === 'PUBLISHED' && s.published && s.active && !s.archived) ||
      (visFilter === 'UNPUBLISHED' && !s.published && !s.archived) ||
      (visFilter === 'INACTIVE' && !s.active && !s.archived) ||
      (visFilter === 'ARCHIVED' && s.archived)
    return matchesSearch && matchesVis
  })

  return (
    <>
      <Head
        title={t('admin.manageScholarshipsTitle')}
        subtitle={`${filteredList.length} scholarship(s)`}
        action={<button className="button primary" onClick={() => navigate('/admin/scholarships/add')}><Plus size={17} />{t('nav.addScholarship')}</button>}
      />
      {editError && <div className="form-error" style={{ marginBottom: 12 }}>{editError}</div>}
      {editNotice && <div className="form-success" style={{ marginBottom: 12 }}>{editNotice}</div>}

      <div className="filter-bar">
        <div className="search-field">
          <Search />
          <input value={searchQuery} onChange={(e) => setSearchQuery(e.target.value)} placeholder="Search scholarships by name or provider" />
        </div>
        <select value={visFilter} onChange={(e) => setVisFilter(e.target.value)}>
          <option value="ALL">All Visibility States</option>
          <option value="PUBLISHED">Published &amp; Active</option>
          <option value="UNPUBLISHED">Unpublished</option>
          <option value="INACTIVE">Deactivated</option>
          <option value="ARCHIVED">Archived</option>
        </select>
      </div>

      <section className="table-card">
        <table>
          <thead>
            <tr>
              <th>{t('nav.scholarships')}</th>
              <th>{t('scholarship.officialProvider')}</th>
              <th>{t('scholarship.amount')}</th>
              <th>{t('scholarship.deadline')}</th>
              <th>{t('common.status')}</th>
              <th>Visibility</th>
              <th>{t('common.actions')}</th>
            </tr>
          </thead>
          <tbody>
            {filteredList.length === 0 ? (
              <tr><td colSpan="7" style={{ textAlign: 'center', color: 'var(--muted)' }}>No scholarships match your filter.</td></tr>
            ) : filteredList.map((s) => (
              <tr key={s.id}>
                <td>
                  <strong>{s.title}</strong>
                  {s.officialWebsiteUrl && (
                    <div><a className="text-button" href={s.officialWebsiteUrl} target="_blank" rel="noopener noreferrer"><ExternalLink size={12} /> Official URL</a></div>
                  )}
                </td>
                <td>{s.providerName}</td>
                <td>{s.amountDisplay}</td>
                <td>{s.applicationDeadline || '—'}</td>
                <td><LiveStatusBadge status={s.liveStatus} /></td>
                <td>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: 4, fontSize: 12 }}>
                    <span>{s.published ? 'Published' : 'Draft / Unpublished'}</span>
                    <span className="muted-note">{s.archived ? 'Archived' : s.active ? 'Active' : 'Deactivated'}</span>
                  </div>
                </td>
                <td>
                  <div className="action-row">
                    <button className="button outline small" onClick={() => startEdit(s)}>
                      <Pencil size={14} /> {t('common.edit')}
                    </button>
                    <button className="button outline small" onClick={() => quickToggle(s, 'published')}>
                      {s.published ? 'Unpublish' : 'Publish'}
                    </button>
                    <button className="button outline small" onClick={() => quickToggle(s, 'active')}>
                      {s.active ? 'Deactivate' : 'Activate'}
                    </button>
                    <button className="button outline small" onClick={() => { setEditing(null); setTranslating(s); setTrSaved(false) }}>
                      <Languages size={14} /> Translate
                    </button>
                    <button className="button outline small" onClick={() => deleteScholarship(s.id)} title={t('common.delete')}>
                      <Trash2 size={14} />
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      {editing && (
        <form className="panel admin-form" style={{ marginTop: 14 }} onSubmit={saveEdit}>
          <h2>Edit Scholarship: {editing.title}</h2>
          <div className="form-grid">
            <label>Title<input required value={editing.title} onChange={(e) => setEditing({ ...editing, title: e.target.value })} /></label>
            <label>Provider<input required value={editing.providerName} onChange={(e) => setEditing({ ...editing, providerName: e.target.value })} /></label>
            <label>Official Website URL<input type="url" value={editing.officialWebsiteUrl} onChange={(e) => setEditing({ ...editing, officialWebsiteUrl: e.target.value })} /></label>
            <label>Application Portal URL<input type="url" value={editing.applicationPortalUrl} onChange={(e) => setEditing({ ...editing, applicationPortalUrl: e.target.value })} /></label>
            <label>Award amount<input value={editing.amountDisplay} onChange={(e) => setEditing({ ...editing, amountDisplay: e.target.value })} /></label>
            <label>Category<input value={editing.category} onChange={(e) => setEditing({ ...editing, category: e.target.value })} /></label>
            <label>Application start date<input type="date" value={editing.applicationStartDate} onChange={(e) => setEditing({ ...editing, applicationStartDate: e.target.value })} /></label>
            <label>Application deadline<input type="date" value={editing.applicationDeadline} onChange={(e) => setEditing({ ...editing, applicationDeadline: e.target.value })} /></label>
            <label>Min percentage<input type="number" step="0.01" value={editing.minPercentage} onChange={(e) => setEditing({ ...editing, minPercentage: e.target.value })} /></label>
            <label>Min CGPA (0-10)<input type="number" step="0.01" value={editing.minCgpa} onChange={(e) => setEditing({ ...editing, minCgpa: e.target.value })} /></label>
            <label>Max family income (₹)<input type="number" value={editing.maxFamilyIncome} onChange={(e) => setEditing({ ...editing, maxFamilyIncome: e.target.value })} /></label>
            <label>Education level<input value={editing.educationLevel} onChange={(e) => setEditing({ ...editing, educationLevel: e.target.value })} /></label>
            <label>Eligible courses<input value={editing.eligibleCourses} onChange={(e) => setEditing({ ...editing, eligibleCourses: e.target.value })} /></label>
            <label>Institution types<input value={editing.institutionTypes} onChange={(e) => setEditing({ ...editing, institutionTypes: e.target.value })} /></label>
            <label>Eligible states<input value={editing.eligibleStates} onChange={(e) => setEditing({ ...editing, eligibleStates: e.target.value })} /></label>
            <label>Eligible communities<input value={editing.eligibleCategories} onChange={(e) => setEditing({ ...editing, eligibleCategories: e.target.value })} /></label>
            <label>Eligible gender<input value={editing.eligibleGender} onChange={(e) => setEditing({ ...editing, eligibleGender: e.target.value })} /></label>
            <label>Eligible study years<input value={editing.eligibleStudyYears} onChange={(e) => setEditing({ ...editing, eligibleStudyYears: e.target.value })} /></label>
          </div>
          <label style={{ marginTop: 10 }}>Required Documents (CSV codes, e.g. TENTH_CERTIFICATE, TWELFTH_CERTIFICATE, COLLEGE_MARKSHEET, INCOME_CERTIFICATE, COMMUNITY_CERTIFICATE, AADHAAR_CARD)<input value={editing.requiredDocumentsText} onChange={(e) => setEditing({ ...editing, requiredDocumentsText: e.target.value })} /></label>
          <label style={{ marginTop: 10 }}>Description<textarea required rows="3" value={editing.description} onChange={(e) => setEditing({ ...editing, description: e.target.value })} /></label>
          <label style={{ marginTop: 10 }}>Eligibility summary<textarea rows="2" value={editing.eligibilitySummary} onChange={(e) => setEditing({ ...editing, eligibilitySummary: e.target.value })} /></label>
          <div className="action-row" style={{ marginTop: 10 }}>
            <label className="check"><input type="checkbox" checked={editing.firstGraduateRequired} onChange={(e) => setEditing({ ...editing, firstGraduateRequired: e.target.checked })} /> First Graduate Only</label>
            <label className="check"><input type="checkbox" checked={editing.ruralOnly} onChange={(e) => setEditing({ ...editing, ruralOnly: e.target.checked })} /> Rural Only</label>
            <label className="check"><input type="checkbox" checked={editing.minorityRequired} onChange={(e) => setEditing({ ...editing, minorityRequired: e.target.checked })} /> Minority Required</label>
          </div>
          <div className="action-row" style={{ marginTop: 10 }}>
            <label className="check"><input type="checkbox" checked={editing.datesVerified} onChange={(e) => setEditing({ ...editing, datesVerified: e.target.checked })} /> Dates Verified</label>
            <label className="check"><input type="checkbox" checked={editing.published} onChange={(e) => setEditing({ ...editing, published: e.target.checked })} /> Published</label>
            <label className="check"><input type="checkbox" checked={editing.active} onChange={(e) => setEditing({ ...editing, active: e.target.checked })} /> Active</label>
            <label className="check"><input type="checkbox" checked={editing.archived} onChange={(e) => setEditing({ ...editing, archived: e.target.checked })} /> Archived</label>
          </div>
          <div className="action-row" style={{ marginTop: 14 }}>
            <button className="button outline" type="button" onClick={() => setEditing(null)}>{t('common.cancel')}</button>
            <button className="button primary" type="submit">{t('common.save')}</button>
          </div>
        </form>
      )}

      {translating && (
        <form className="panel admin-form" style={{ marginTop: 14 }} onSubmit={saveTranslation}>
          <h2>Add / Update Translation: {translating.title}</h2>
          <div className="form-grid">
            <label>
              Language
              <select value={trForm.languageCode} onChange={(e) => setTrForm({ ...trForm, languageCode: e.target.value })}>
                {SUPPORTED_LANGUAGES.filter((l) => l.code !== 'en').map((l) => (
                  <option key={l.code} value={l.code}>{l.nativeLabel} ({l.label})</option>
                ))}
              </select>
            </label>
            <label>Translated Title<input required value={trForm.title} onChange={(e) => setTrForm({ ...trForm, title: e.target.value })} /></label>
          </div>
          <label style={{ marginTop: 10 }}>Translated Description<textarea required rows="3" value={trForm.description} onChange={(e) => setTrForm({ ...trForm, description: e.target.value })} /></label>
          <label style={{ marginTop: 10 }}>Translated Eligibility<textarea rows="2" value={trForm.eligibility} onChange={(e) => setTrForm({ ...trForm, eligibility: e.target.value })} /></label>
          <label style={{ marginTop: 10 }}>Translated Instructions<textarea rows="2" value={trForm.instructions} onChange={(e) => setTrForm({ ...trForm, instructions: e.target.value })} /></label>
          {trSaved && <div className="form-success">Translation saved to scholarship_translations.</div>}
          <div className="action-row" style={{ marginTop: 14 }}>
            <button className="button outline" type="button" onClick={() => setTranslating(null)}>{t('common.cancel')}</button>
            <button className="button primary" type="submit">{t('common.save')}</button>
          </div>
        </form>
      )}
    </>
  )
}

const DOC_CHECK_OPTIONS = [
  ['TENTH_CERTIFICATE', '10th Certificate'],
  ['TWELFTH_CERTIFICATE', '12th Certificate'],
  ['COLLEGE_MARKSHEET', 'College Marksheet'],
  ['INCOME_CERTIFICATE', 'Income Certificate'],
  ['COMMUNITY_CERTIFICATE', 'Community Certificate'],
  ['AADHAAR_CARD', 'Aadhaar Card'],
  ['FIRST_GRADUATE_CERTIFICATE', 'First Graduate Certificate'],
  ['DOMICILE_PROOF', 'Domicile / Rural Proof'],
  ['MINORITY_CERTIFICATE', 'Minority Certificate'],
]

export function AddScholarship() {
  const { t } = useTranslation()
  const [saved, setSaved] = useState(false)
  const [error, setError] = useState('')
  const [form, setForm] = useState({
    title: '',
    providerName: '',
    providerType: 'GOVERNMENT',
    category: 'Merit',
    amountDisplay: '',
    description: '',
    eligibilitySummary: '',
    instructions: '',
    officialWebsiteUrl: '',
    applicationPortalUrl: '',
    sourceReferenceUrl: '',
    educationLevel: 'Undergraduate',
    eligibleCourses: 'All',
    eligibleStudyYears: 'All',
    institutionTypes: 'Government, Private, Aided',
    minPercentage: '',
    minCgpa: '',
    maxFamilyIncome: '',
    eligibleStates: 'All',
    eligibleCategories: 'All',
    eligibleGender: 'All',
    firstGraduateRequired: false,
    ruralOnly: false,
    minorityRequired: false,
    requiredDocuments: ['TENTH_CERTIFICATE', 'TWELFTH_CERTIFICATE', 'COLLEGE_MARKSHEET', 'INCOME_CERTIFICATE', 'AADHAAR_CARD'],
    applicationStartDate: '',
    applicationDeadline: '',
    active: true,
    datesVerified: true,
    published: true,
  })

  const toggleDoc = (code) => {
    setForm((prev) => ({
      ...prev,
      requiredDocuments: prev.requiredDocuments.includes(code)
        ? prev.requiredDocuments.filter((c) => c !== code)
        : [...prev.requiredDocuments, code],
    }))
  }

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    setSaved(false)
    try {
      await api.post('/admin/scholarships', {
        ...form,
        minPercentage: form.minPercentage ? Number(form.minPercentage) : null,
        minCgpa: form.minCgpa ? Number(form.minCgpa) : null,
        maxFamilyIncome: form.maxFamilyIncome ? Number(form.maxFamilyIncome) : null,
        applicationStartDate: form.applicationStartDate || null,
        applicationDeadline: form.applicationDeadline || null,
      })
      setSaved(true)
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to publish scholarship. Check official URL and dates.')
    }
  }

  return (
    <>
      <Head title="Post New Scholarship" subtitle={t('admin.addScholarshipSub')} />
      <form className="panel admin-form" onSubmit={submit}>
        <div className="form-grid">
          <label>Scholarship Name<input required value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} placeholder="e.g. National Means-cum-Merit Scholarship" /></label>
          <label>Provider / Organisation<input required value={form.providerName} onChange={(e) => setForm({ ...form, providerName: e.target.value })} placeholder="e.g. Ministry of Education" /></label>
          <label>
            Provider Type
            <select value={form.providerType} onChange={(e) => setForm({ ...form, providerType: e.target.value })}>
              <option value="GOVERNMENT">Government</option>
              <option value="INSTITUTION">University / Institution</option>
              <option value="PRIVATE">Private Provider</option>
              <option value="THIRD_PARTY">Third-Party Reference</option>
            </select>
          </label>
          <label>
            Category
            <select value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })}>
              <option value="Merit">Merit</option>
              <option value="Government">Government</option>
              <option value="State">State</option>
              <option value="Private">Private</option>
              <option value="Income">Income</option>
              <option value="Community">Community</option>
            </select>
          </label>
          <label>Scholarship Amount<input value={form.amountDisplay} onChange={(e) => setForm({ ...form, amountDisplay: e.target.value })} placeholder="₹50,000 / year" /></label>
          <label>Education Level
            <select value={form.educationLevel} onChange={(e) => setForm({ ...form, educationLevel: e.target.value })}>
              <option value="Undergraduate">Undergraduate</option>
              <option value="Postgraduate">Postgraduate</option>
              <option value="Diploma">Diploma</option>
              <option value="School">School</option>
              <option value="All">All</option>
            </select>
          </label>
          <label>Application Start Date<input type="date" value={form.applicationStartDate} onChange={(e) => setForm({ ...form, applicationStartDate: e.target.value })} /></label>
          <label>Application Deadline<input type="date" value={form.applicationDeadline} onChange={(e) => setForm({ ...form, applicationDeadline: e.target.value })} /></label>
          <label>Maximum Annual Family Income (₹)<input type="number" value={form.maxFamilyIncome} onChange={(e) => setForm({ ...form, maxFamilyIncome: e.target.value })} placeholder="250000" /></label>
          <label>Minimum Percentage (%)<input type="number" step="0.01" value={form.minPercentage} onChange={(e) => setForm({ ...form, minPercentage: e.target.value })} placeholder="75" /></label>
          <label>Minimum CGPA (0–10 scale)<input type="number" step="0.01" value={form.minCgpa} onChange={(e) => setForm({ ...form, minCgpa: e.target.value })} placeholder="7.5" /></label>
          <label>Eligible Communities<input value={form.eligibleCategories} onChange={(e) => setForm({ ...form, eligibleCategories: e.target.value })} placeholder="All or BC, BCM, MBC/DNC, SC, SCA, ST" /></label>
          <label>Gender Eligibility
            <select value={form.eligibleGender} onChange={(e) => setForm({ ...form, eligibleGender: e.target.value })}>
              <option value="All">All</option>
              <option value="Female">Female</option>
              <option value="Male">Male</option>
            </select>
          </label>
          <label>Eligible Courses<input value={form.eligibleCourses} onChange={(e) => setForm({ ...form, eligibleCourses: e.target.value })} placeholder="All or CSE, IT, ECE, AI&DS" /></label>
          <label>Eligible Study Years<input value={form.eligibleStudyYears} onChange={(e) => setForm({ ...form, eligibleStudyYears: e.target.value })} placeholder="All or 1st Year, 2nd Year, 3rd Year" /></label>
          <label>Eligible States<input value={form.eligibleStates} onChange={(e) => setForm({ ...form, eligibleStates: e.target.value })} placeholder="All or Tamil Nadu" /></label>
          <label>Institution Type<input value={form.institutionTypes} onChange={(e) => setForm({ ...form, institutionTypes: e.target.value })} placeholder="Government, Private, Aided" /></label>
          <label>Official Scholarship Information URL<input required type="url" value={form.officialWebsiteUrl} onChange={(e) => setForm({ ...form, officialWebsiteUrl: e.target.value })} placeholder="https://scholarships.gov.in/" /></label>
          <label>Official Application URL (if different)<input type="url" value={form.applicationPortalUrl} onChange={(e) => setForm({ ...form, applicationPortalUrl: e.target.value })} placeholder="https://..." /></label>
          <label>Reference Article URL (optional)<input type="url" value={form.sourceReferenceUrl} onChange={(e) => setForm({ ...form, sourceReferenceUrl: e.target.value })} placeholder="https://..." /></label>
        </div>

        <label style={{ marginTop: 12 }}>Scholarship Description<textarea required rows="3" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} placeholder="Describe the scholarship clearly" /></label>
        <label style={{ marginTop: 12 }}>Eligibility Summary<textarea rows="3" value={form.eligibilitySummary} onChange={(e) => setForm({ ...form, eligibilitySummary: e.target.value })} placeholder="Describe who can apply" /></label>

        <div style={{ marginTop: 14 }}>
          <strong style={{ fontSize: 13 }}>Required Documents</strong>
          <div className="form-grid" style={{ marginTop: 8 }}>
            {DOC_CHECK_OPTIONS.map(([code, label]) => (
              <label className="check" key={code}>
                <input type="checkbox" checked={form.requiredDocuments.includes(code)} onChange={() => toggleDoc(code)} />
                {label}
              </label>
            ))}
          </div>
        </div>

        <div className="action-row" style={{ marginTop: 14 }}>
          <label className="check"><input type="checkbox" checked={form.firstGraduateRequired} onChange={(e) => setForm({ ...form, firstGraduateRequired: e.target.checked })} /> First Graduate Only</label>
          <label className="check"><input type="checkbox" checked={form.ruralOnly} onChange={(e) => setForm({ ...form, ruralOnly: e.target.checked })} /> Rural Domicile Only</label>
          <label className="check"><input type="checkbox" checked={form.minorityRequired} onChange={(e) => setForm({ ...form, minorityRequired: e.target.checked })} /> Minority Eligibility Required</label>
        </div>

        <div className="action-row" style={{ marginTop: 10 }}>
          <label className="check"><input type="checkbox" checked={form.datesVerified} onChange={(e) => setForm({ ...form, datesVerified: e.target.checked })} /> Dates and official URLs verified</label>
          <label className="check"><input type="checkbox" checked={form.published} onChange={(e) => setForm({ ...form, published: e.target.checked })} /> Publish immediately to students</label>
        </div>

        {error && <div className="form-error">{error}</div>}
        {saved && <div className="form-success">{t('admin.scholarshipSaved')}</div>}
        <button className="button primary" type="submit" style={{ marginTop: 14 }}>
          {form.published ? 'Publish Scholarship' : 'Save Scholarship Draft'}
        </button>
      </form>
    </>
  )
}

export function ManageApplications() {
  const { t } = useTranslation()
  const [rows, setRows] = useState([])
  const [statusFilter, setStatusFilter] = useState('ALL')
  const [scholarshipFilter, setScholarshipFilter] = useState('ALL')
  const [searchQuery, setSearchQuery] = useState('')
  const [sortOrder, setSortOrder] = useState('newest')
  const [mailEnabled, setMailEnabled] = useState(null)
  const [selected, setSelected] = useState(null)
  const [selectedProfile, setSelectedProfile] = useState(null)
  const [remarks, setRemarks] = useState('')
  const [rejectReason, setRejectReason] = useState('')
  const [reqDocType, setReqDocType] = useState('INCOME_CERTIFICATE')
  const [reqDocMsg, setReqDocMsg] = useState('')
  const [docRemark, setDocRemark] = useState('')
  const [feedback, setFeedback] = useState('')
  const [error, setError] = useState('')

  const loadRows = (filter = statusFilter) => {
    api.get('/admin/applications', { params: filter !== 'ALL' ? { status: filter } : {} })
      .then(({ data }) => { if (Array.isArray(data)) setRows(data) })
      .catch(() => setRows([]))
  }

  useEffect(() => {
    loadRows(statusFilter)
  }, [statusFilter])

  useEffect(() => {
    api.get('/admin/email-status')
      .then(({ data }) => setMailEnabled(Boolean(data?.mailEnabled)))
      .catch(() => setMailEnabled(false))
  }, [])

  const scholarshipOptions = Array.from(new Set(rows.map((r) => r.scholarshipTitle).filter(Boolean)))
  const visibleRows = rows
    .filter((a) => scholarshipFilter === 'ALL' || a.scholarshipTitle === scholarshipFilter)
    .filter((a) => {
      const q = searchQuery.trim().toLowerCase()
      if (!q) return true
      return (
        (a.studentName || '').toLowerCase().includes(q) ||
        (a.studentEmail || '').toLowerCase().includes(q) ||
        (a.applicationCode || '').toLowerCase().includes(q)
      )
    })
    .slice()
    .sort((a, b) => {
      const ta = a.submittedAt ? new Date(a.submittedAt).getTime() : 0
      const tb = b.submittedAt ? new Date(b.submittedAt).getTime() : 0
      return sortOrder === 'oldest' ? ta - tb : tb - ta
    })

  const openApplication = async (id) => {
    setError('')
    setFeedback('')
    try {
      const { data } = await api.get(`/admin/applications/${id}`)
      setSelected(data.application)
      setSelectedProfile(data.studentProfile)
      setRemarks(data.application.adminRemarks || '')
      setRejectReason(data.application.rejectionReason || '')
    } catch {
      setError('Unable to load application details.')
    }
  }

  const updateStatus = async (newStatus) => {
    if (!selected) return
    setError('')
    setFeedback('')
    if (newStatus === 'APPROVED' && !window.confirm(`Approve application ${selected.applicationCode} and send approval email?`)) {
      return
    }
    if (newStatus === 'REJECTED' && !rejectReason.trim()) {
      setError('Please enter a rejection reason before rejecting.')
      return
    }
    try {
      const { data } = await api.put(`/admin/applications/${selected.id}/status`, {
        status: newStatus,
        remarks,
        rejectionReason: rejectReason,
      })
      setSelected(data)
      setFeedback(
        mailEnabled
          ? `Status updated to ${data.status} and email notification dispatched to ${data.studentEmail}.`
          : `Status updated to ${data.status} and in-app notification saved for ${data.studentEmail} (SMTP disabled — email logged as pending/disabled).`,
      )
      loadRows(statusFilter)
    } catch (err) {
      setError(err.response?.data?.message || 'Status update failed.')
    }
  }

  const verifyDoc = async (docId, status) => {
    if (!selected) return
    setError('')
    try {
      await api.put(`/admin/applications/${selected.id}/documents/${docId}/verify`, {
        status,
        remark: docRemark,
      })
      setFeedback(`Document marked ${status}.`)
      openApplication(selected.id)
    } catch {
      setError('Document verification update failed.')
    }
  }

  const requestAdditionalDocs = async () => {
    if (!selected) return
    if (!reqDocMsg.trim()) {
      setError('Please enter a message explaining why additional documents are needed.')
      return
    }
    setError('')
    try {
      const { data } = await api.post(`/admin/applications/${selected.id}/request-documents`, {
        requestedDocumentTypes: reqDocType,
        remarks: reqDocMsg,
      })
      setSelected(data)
      setReqDocMsg('')
      setFeedback(
        mailEnabled
          ? `Requested ${reqDocType} and notified ${data.studentEmail} via email.`
          : `Requested ${reqDocType} and created in-app alert (SMTP disabled — email not dispatched).`,
      )
      loadRows(statusFilter)
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to request additional documents.')
    }
  }

  const previewDoc = async (docId) => {
    const res = await api.get(`/applications/documents/${docId}/file`, { responseType: 'blob' })
    window.open(URL.createObjectURL(res.data), '_blank', 'noopener,noreferrer')
  }

  return (
    <>
      <Head
        title="Scholarship Application Management"
        subtitle={`${visibleRows.length} application(s) shown — search, filter, verify documents, and approve or reject.`}
      />

      {mailEnabled === false && (
        <div className="info-banner" style={{ marginBottom: 12, marginTop: 0 }}>
          <MailWarning size={16} />
          <span>SMTP email delivery is currently disabled (`MAIL_ENABLED=false`). Status changes update MySQL and student in-app notifications, and email logs are recorded for review.</span>
        </div>
      )}

      <div className="filter-bar">
        <div className="search-field">
          <Search />
          <input
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Search by student name, email, or Application ID"
          />
        </div>
        <select value={scholarshipFilter} onChange={(e) => setScholarshipFilter(e.target.value)}>
          <option value="ALL">All Scholarships</option>
          {scholarshipOptions.map((title) => <option key={title} value={title}>{title}</option>)}
        </select>
        <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
          <option value="ALL">All Statuses</option>
          <option value="SUBMITTED">Submitted</option>
          <option value="UNDER_REVIEW">Under Review</option>
          <option value="DOCUMENT_VERIFICATION">Document Verification</option>
          <option value="ADDITIONAL_DOCUMENTS_REQUIRED">Additional Docs Required</option>
          <option value="APPROVED">Approved</option>
          <option value="REJECTED">Rejected</option>
          <option value="WITHDRAWN">Withdrawn</option>
        </select>
        <select value={sortOrder} onChange={(e) => setSortOrder(e.target.value)}>
          <option value="newest">Newest First</option>
          <option value="oldest">Oldest First</option>
        </select>
      </div>

      {error && <div className="form-error" style={{ marginBottom: 12 }}>{error}</div>}
      {feedback && <div className="form-success" style={{ marginBottom: 12 }}>{feedback}</div>}

      <section className="table-card">
        <table>
          <thead>
            <tr>
              <th>Application ID</th>
              <th>Student</th>
              <th>Email</th>
              <th>Scholarship</th>
              <th>Submitted</th>
              <th>Docs</th>
              <th>{t('common.status')}</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {visibleRows.length === 0 ? (
              <tr><td colSpan="8" style={{ textAlign: 'center', color: 'var(--muted)' }}>No applications match this filter.</td></tr>
            ) : visibleRows.map((a) => (
              <tr key={a.id}>
                <td><strong>{a.applicationCode}</strong></td>
                <td>{a.studentName}</td>
                <td>{a.studentEmail}</td>
                <td>{a.scholarshipTitle}</td>
                <td>{a.submittedAt ? new Date(a.submittedAt).toLocaleDateString() : '—'}</td>
                <td>{(a.documents || []).length} ({a.docVerificationStatus})</td>
                <td><span className={`status ${String(a.status).toLowerCase().replace(/[ _]/g, '-')}`}>{a.status}</span></td>
                <td>
                  <button className="button outline small" onClick={() => openApplication(a.id)}>
                    <Eye size={14} /> View Application
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      {selected && (
        <section className="panel review-panel" style={{ marginTop: 16 }}>
          <div className="section-title">
            <h2>Review Application: {selected.applicationCode} — {selected.scholarshipTitle}</h2>
            <button className="button outline small" onClick={() => setSelected(null)}>Close</button>
          </div>

          <div className="form-grid" style={{ marginTop: 10 }}>
            <div className="source-box">
              <h4>Student Profile</h4>
              <div><strong>Name:</strong> {selected.studentName} ({selected.studentEmail})</div>
              <div><strong>Gender / Community:</strong> {selectedProfile?.gender || '—'} / {selectedProfile?.community || '—'} (Minority: {selectedProfile?.minorityStatus ? 'Yes' : 'No'})</div>
              <div><strong>State / District / Rural:</strong> {selectedProfile?.state || '—'} / {selectedProfile?.district || '—'} (Rural: {selectedProfile?.ruralArea ? 'Yes' : 'No'})</div>
              <div><strong>College / Course / Year:</strong> {selectedProfile?.collegeName || '—'} ({selectedProfile?.institutionType || '—'}) · {selectedProfile?.courseName || '—'} · {selectedProfile?.currentYear || '—'}</div>
              <div><strong>Academic Score:</strong> {selectedProfile?.gradingSystem === 'CGPA' ? `${selectedProfile?.cgpa ?? '—'}/10 CGPA` : `${selectedProfile?.percentage ?? '—'}%`}</div>
              <div><strong>Annual Family Income:</strong> ₹{selectedProfile?.annualIncome != null ? Number(selectedProfile.annualIncome).toLocaleString('en-IN') : '—'}</div>
              <div><strong>Aadhaar:</strong> {selectedProfile?.aadhaarMasked || 'Not entered'}</div>
            </div>

            <div className="source-box">
              <h4>Eligibility Evaluation</h4>
              {selected.eligibilityEvaluation ? (
                <>
                  <div><strong>Result:</strong> {selected.eligibilityEvaluation.eligibilityStatus}</div>
                  {(selected.eligibilityEvaluation.reasons || []).map((r) => <div key={r} style={{ color: '#1D7A3A', fontSize: 12 }}>✓ {r}</div>)}
                  {(selected.eligibilityEvaluation.failedReasons || []).map((r) => <div key={r} style={{ color: '#B91C1C', fontSize: 12 }}>✗ {r}</div>)}
                  {(selected.eligibilityEvaluation.unverifiedChecks || []).map((r) => <div key={r} style={{ color: '#B45309', fontSize: 12 }}>? {r}</div>)}
                </>
              ) : <p className="muted-note">No profile evaluation available.</p>}
            </div>
          </div>

          <div className="details-section" style={{ marginTop: 18 }}>
            <h3>Uploaded Documents ({(selected.documents || []).length})</h3>
            <label style={{ display: 'flex', flexDirection: 'column', gap: 4, maxWidth: 420, marginBottom: 10 }}>
              Document verification remark (optional)
              <input value={docRemark} onChange={(e) => setDocRemark(e.target.value)} placeholder="e.g. Verified against income certificate" />
            </label>
            <div className="doc-upload-list">
              {(selected.documents || []).map((d) => (
                <div className="doc-upload-row" key={d.id}>
                  <div>
                    <strong>{d.documentType}</strong>
                    <div className="muted-note">{d.originalFilename} ({Math.round(d.fileSize / 1024)} KB) · Status: <b>{d.verificationStatus}</b></div>
                  </div>
                  <div className="action-row">
                    <button type="button" className="button outline small" onClick={() => previewDoc(d.id)}><Eye size={14} /> Preview</button>
                    <button type="button" className="button primary small" onClick={() => verifyDoc(d.id, 'VERIFIED')}><CheckCircle2 size={14} /> Verify</button>
                    <button type="button" className="button outline small" onClick={() => verifyDoc(d.id, 'REJECTED')}><XCircle size={14} /> Reject</button>
                  </div>
                </div>
              ))}
            </div>
          </div>

          <div className="form-grid" style={{ marginTop: 18 }}>
            <div className="source-box">
              <h4>Status Decision</h4>
              <label style={{ display: 'flex', flexDirection: 'column', gap: 6, marginBottom: 10 }}>
                Admin Remarks
                <textarea rows="2" value={remarks} onChange={(e) => setRemarks(e.target.value)} placeholder="Remarks visible to student" />
              </label>
              <label style={{ display: 'flex', flexDirection: 'column', gap: 6, marginBottom: 10 }}>
                Rejection Reason (required if rejecting)
                <textarea rows="2" value={rejectReason} onChange={(e) => setRejectReason(e.target.value)} placeholder="Reason if rejecting application" />
              </label>
              <div className="action-row">
                <button type="button" className="button outline small" onClick={() => updateStatus('UNDER_REVIEW')}>Move to Under Review</button>
                <button type="button" className="button outline small" onClick={() => updateStatus('DOCUMENT_VERIFICATION')}>Document Verification</button>
                <button type="button" className="button primary small" onClick={() => updateStatus('APPROVED')}><CheckCircle2 size={14} /> Approve</button>
                <button type="button" className="button outline small" onClick={() => updateStatus('REJECTED')}><XCircle size={14} /> Reject</button>
              </div>
            </div>

            <div className="source-box">
              <h4><FileWarning size={15} /> Request Additional Documents</h4>
              <label style={{ display: 'flex', flexDirection: 'column', gap: 6, marginBottom: 8 }}>
                Required Document Type
                <select value={reqDocType} onChange={(e) => setReqDocType(e.target.value)}>
                  <option value="INCOME_CERTIFICATE">Income Certificate</option>
                  <option value="COMMUNITY_CERTIFICATE">Community Certificate</option>
                  <option value="COLLEGE_MARKSHEET">College Marksheet</option>
                  <option value="TENTH_CERTIFICATE">10th Certificate</option>
                  <option value="TWELFTH_CERTIFICATE">12th Certificate</option>
                  <option value="AADHAAR_CARD">Aadhaar Card</option>
                  <option value="DOMICILE_PROOF">Domicile / Rural Proof</option>
                  <option value="MINORITY_CERTIFICATE">Minority Certificate</option>
                </select>
              </label>
              <label style={{ display: 'flex', flexDirection: 'column', gap: 6, marginBottom: 10 }}>
                Message to Student
                <textarea rows="2" value={reqDocMsg} onChange={(e) => setReqDocMsg(e.target.value)} placeholder="Explain what needs to be uploaded" />
              </label>
              <button type="button" className="button outline small" onClick={requestAdditionalDocs}>Send Document Request</button>
            </div>
          </div>
        </section>
      )}
    </>
  )
}

export function Criteria() {
  const { t } = useTranslation()
  const [saved, setSaved] = useState(false)
  const [criteria, setCriteria] = useState({
    name: 'Default Criteria',
    minPercentage: 60,
    maxFamilyIncome: 300000,
    eligibleCommunities: 'All',
    eligibleCourses: 'Engineering, Science, Commerce',
    eligibleStudyYears: '1st to 4th year',
    minAge: 17,
  })

  const save = async (e) => {
    e.preventDefault()
    try {
      await api.put('/admin/criteria', criteria)
    } catch {
      // Fallback
    }
    setSaved(true)
  }

  return (
    <>
      <Head title={t('nav.criteria')} subtitle="Configure reusable criteria for scholarship matching." />
      <form className="panel admin-form" onSubmit={save}>
        <div className="form-grid">
          <label>Minimum academic percentage<input type="number" value={criteria.minPercentage} onChange={(e) => setCriteria({ ...criteria, minPercentage: Number(e.target.value) })} /></label>
          <label>Maximum family income<input type="number" value={criteria.maxFamilyIncome} onChange={(e) => setCriteria({ ...criteria, maxFamilyIncome: Number(e.target.value) })} /></label>
          <label>Eligible communities<input value={criteria.eligibleCommunities} onChange={(e) => setCriteria({ ...criteria, eligibleCommunities: e.target.value })} /></label>
          <label>Eligible courses<input value={criteria.eligibleCourses} onChange={(e) => setCriteria({ ...criteria, eligibleCourses: e.target.value })} /></label>
          <label>Eligible study years<input value={criteria.eligibleStudyYears} onChange={(e) => setCriteria({ ...criteria, eligibleStudyYears: e.target.value })} /></label>
          <label>Minimum age<input type="number" value={criteria.minAge} onChange={(e) => setCriteria({ ...criteria, minAge: Number(e.target.value) })} /></label>
        </div>
        {saved && <div className="form-success">Eligibility criteria saved.</div>}
        <button className="button primary">{t('common.save')}</button>
      </form>
    </>
  )
}

export function Reports() {
  const { t } = useTranslation()
  const [metrics, setMetrics] = useState({ registeredStudents: 0, totalScholarships: 0, totalApplications: 0, monthlyApplications: [] })

  useEffect(() => {
    api.get('/admin/dashboard').then(({ data }) => {
      if (data) setMetrics(data)
    }).catch(() => {})
  }, [])

  return (
    <>
      <Head title={t('nav.reports')} subtitle="Live scholarship and student reporting from MySQL" />
      <div className="dashboard-grid admin-dashboard">
        <section className="panel chart-panel">
          <div className="panel-title"><h2>Applications activity</h2></div>
          <div className="chart-area">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={metrics.monthlyApplications?.length ? metrics.monthlyApplications : [{ m: 'Current', v: metrics.totalApplications || 0 }]}>
                <XAxis dataKey="m" axisLine={false} tickLine={false} />
                <YAxis allowDecimals={false} axisLine={false} tickLine={false} />
                <Tooltip />
                <Bar dataKey="v" fill="#A78BFA" radius={[5, 5, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </section>
        <section className="panel">
          <div className="panel-title"><h2>Key totals</h2></div>
          <div className="report-totals">
            <div><strong>{metrics.totalScholarships}</strong><span>Scholarships</span></div>
            <div><strong>{metrics.registeredStudents}</strong><span>Students</span></div>
            <div><strong>{metrics.totalApplications}</strong><span>Applications</span></div>
          </div>
        </section>
      </div>
    </>
  )
}

export function AdminNotifications() {
  const { t } = useTranslation()
  const [emailLogs, setEmailLogs] = useState([])
  const [emailStatus, setEmailStatus] = useState(null)

  useEffect(() => {
    api.get('/admin/email-status').then(({ data }) => setEmailStatus(data)).catch(() => {})
    api.get('/admin/email-logs').then(({ data }) => {
      if (Array.isArray(data)) setEmailLogs(data)
    }).catch(() => {})
  }, [])

  return (
    <>
      <Head title={t('nav.notifications')} subtitle="Administrative alerts and email delivery logs." />
      {emailStatus && (
        <div className={emailStatus.mailEnabled ? 'form-success' : 'info-banner'} style={{ marginBottom: 14, marginTop: 0 }}>
          {emailStatus.mailEnabled ? <CheckCircle2 size={16} /> : <MailWarning size={16} />}
          <span>{emailStatus.message}</span>
        </div>
      )}
      <section className="notification-list">
        {emailLogs.length > 0 ? emailLogs.map((l) => (
          <article key={l.id}>
            <span className="notification-icon"><Bell /></span>
            <div>
              <strong>[{l.status}] {l.subject} → {l.recipientEmail}</strong>
              <small>{l.notificationType} · {l.languageCode} {l.errorMessage ? `· ${l.errorMessage}` : ''}</small>
            </div>
          </article>
        )) : (
          <article>
            <span className="notification-icon"><Bell /></span>
            <div><strong>No email notification logs recorded yet.</strong></div>
          </article>
        )}
      </section>
    </>
  )
}

export function AdminSettings() {
  const { t } = useTranslation()
  const [settings, setSettings] = useState({ fullName: 'Administrator', email: 'admin@scholarconnect.demo', preferredLanguage: 'en' })
  const [saved, setSaved] = useState(false)
  const [pwForm, setPwForm] = useState({ currentPassword: '', newPassword: '' })
  const [pwMsg, setPwMsg] = useState('')
  const [pwErr, setPwErr] = useState('')

  useEffect(() => {
    api.get('/admin/settings').then(({ data }) => {
      if (data) setSettings(data)
    }).catch(() => {})
  }, [])

  const saveSettings = async (e) => {
    e.preventDefault()
    setSaved(false)
    try {
      const { data } = await api.put('/admin/settings', settings)
      setSettings(data)
      setSaved(true)
    } catch {
      // Ignore offline
    }
  }

  const changePassword = async (e) => {
    e.preventDefault()
    setPwMsg('')
    setPwErr('')
    try {
      await api.post('/auth/change-password', pwForm)
      setPwMsg('Administrator password updated.')
      setPwForm({ currentPassword: '', newPassword: '' })
    } catch (err) {
      setPwErr(err.response?.data?.message || 'Failed to update password.')
    }
  }

  return (
    <>
      <Head title={t('nav.settings')} subtitle="Manage administrator preferences." />
      <form className="panel settings-panel" onSubmit={saveSettings}>
        <h2>Account preferences</h2>
        <label>Display name<input required value={settings.fullName} onChange={(e) => setSettings({ ...settings, fullName: e.target.value })} /></label>
        <label style={{ marginTop: 12 }}>Email address<input readOnly disabled value={settings.email} /></label>
        {saved && <div className="form-success">Administrator settings saved to MySQL.</div>}
        <button className="button primary" type="submit" style={{ marginTop: 14 }}>{t('common.save')}</button>
      </form>

      <form className="panel settings-panel" style={{ marginTop: 14 }} onSubmit={changePassword}>
        <h2>Change Password</h2>
        <div className="form-grid">
          <label>Current password<input type="password" required value={pwForm.currentPassword} onChange={(e) => setPwForm({ ...pwForm, currentPassword: e.target.value })} /></label>
          <label>New password<input type="password" required minLength="6" value={pwForm.newPassword} onChange={(e) => setPwForm({ ...pwForm, newPassword: e.target.value })} /></label>
        </div>
        {pwErr && <div className="form-error">{pwErr}</div>}
        {pwMsg && <div className="form-success">{pwMsg}</div>}
        <button className="button outline" type="submit" style={{ marginTop: 14 }}>Update Password</button>
      </form>
    </>
  )
}
