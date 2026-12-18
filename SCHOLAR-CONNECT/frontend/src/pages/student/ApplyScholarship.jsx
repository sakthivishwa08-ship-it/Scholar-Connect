import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { ArrowLeft, CheckCircle2, Eye, FileText, Trash2, Upload, AlertCircle, ShieldCheck } from 'lucide-react'
import { useAuth } from '../../context/AuthContext'
import { fetchProfileFromApi } from '../../services/profileService'
import { fetchScholarshipById } from '../../services/scholarshipService'
import { checkEligibilityWithApi } from '../../services/eligibilityService'
import { LiveStatusBadge } from '../../components/ScholarshipBadges'
import api from '../../services/api'

const DOCUMENT_LABELS = {
  TENTH_CERTIFICATE: '10th Standard Marksheet / Certificate',
  TWELFTH_CERTIFICATE: '12th Standard Marksheet / Certificate',
  COMMUNITY_CERTIFICATE: 'Community Certificate',
  INCOME_CERTIFICATE: 'Income Certificate',
  AADHAAR_CARD: 'Aadhaar Card (Sample / Masked for Demo)',
  COLLEGE_MARKSHEET: 'College Marksheet / Academic Performance Certificate',
  FIRST_GRADUATE_CERTIFICATE: 'First Graduate Certificate',
  DOMICILE_PROOF: 'Domicile / Rural Residence Proof',
  MINORITY_CERTIFICATE: 'Minority Certificate',
}

export default function ApplyScholarship() {
  const { scholarshipId } = useParams()
  const navigate = useNavigate()
  const { auth } = useAuth()

  const [scholarship, setScholarship] = useState(null)
  const [profile, setProfile] = useState(null)
  const [eligibilityItem, setEligibilityItem] = useState(null)
  const [application, setApplication] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [uploadingType, setUploadingType] = useState('')
  const [notes, setNotes] = useState('')
  const [confirming, setConfirming] = useState(false)
  const [submitting, setSubmitting] = useState(false)
  const [submittedApp, setSubmittedApp] = useState(null)

  useEffect(() => {
    let active = true
    async function load() {
      try {
        const [schol, prof, eligRes, draftRes] = await Promise.all([
          fetchScholarshipById(scholarshipId, 'en'),
          fetchProfileFromApi(auth?.email),
          checkEligibilityWithApi({}, 'en'),
          api.post(`/applications/draft/${scholarshipId}`).then((r) => r.data),
        ])
        if (!active) return
        setScholarship(schol)
        setProfile(prof)
        setApplication(draftRes)
        if (draftRes && draftRes.status !== 'DRAFT' && draftRes.status !== 'WITHDRAWN') {
          setSubmittedApp(draftRes)
        }
        const allEvaluated = [
          ...(eligRes.recommendations || []),
          ...(eligRes.additionalInfoRequired || []),
          ...(eligRes.ineligible || []),
        ]
        const found = allEvaluated.find((item) => String(item.scholarship.id) === String(scholarshipId))
        setEligibilityItem(found || null)
      } catch (err) {
        if (active) setError(err.response?.data?.message || 'Unable to load scholarship application form.')
      } finally {
        if (active) setLoading(false)
      }
    }
    load()
    return () => { active = false }
  }, [scholarshipId, auth?.email])

  const handleFileUpload = async (docType, file) => {
    if (!file || !application) return
    setError('')
    setUploadingType(docType)
    try {
      const formData = new FormData()
      formData.append('documentType', docType)
      formData.append('file', file)
      const { data } = await api.post(`/applications/${application.id}/documents`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
      })
      setApplication((prev) => ({
        ...prev,
        documents: [...(prev.documents || []).filter((d) => d.documentType !== docType), data],
      }))
    } catch (err) {
      setError(err.response?.data?.message || `Failed to upload ${DOCUMENT_LABELS[docType] || docType}.`)
    } finally {
      setUploadingType('')
    }
  }

  const handleDeleteDoc = async (docId) => {
    if (!application) return
    setError('')
    try {
      await api.delete(`/applications/${application.id}/documents/${docId}`)
      setApplication((prev) => ({
        ...prev,
        documents: (prev.documents || []).filter((d) => d.id !== docId),
      }))
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to remove document.')
    }
  }

  const handlePreview = async (doc) => {
    try {
      const response = await api.get(`/applications/documents/${doc.id}/file`, { responseType: 'blob' })
      const url = URL.createObjectURL(response.data)
      window.open(url, '_blank', 'noopener,noreferrer')
    } catch {
      setError('Unable to preview document.')
    }
  }

  const handleFinalSubmit = async () => {
    if (!application) return
    setSubmitting(true)
    setError('')
    try {
      const { data } = await api.post(`/applications/${application.id}/submit`, { notes })
      setSubmittedApp(data)
      setConfirming(false)
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to submit application.')
      setConfirming(false)
    } finally {
      setSubmitting(false)
    }
  }

  if (loading) return <div className="panel">Loading scholarship application form...</div>
  if (!scholarship) return <div className="panel form-error">{error || 'Scholarship not found.'}</div>

  if (submittedApp) {
    return (
      <div className="details-wrap">
        <section className="panel details-card">
          <div className="eligibility-result" style={{ padding: '20px 10px' }}>
            <span className="result-icon"><CheckCircle2 size={28} /></span>
            <strong>Application Submitted</strong>
            <p>Your application for <b>{submittedApp.scholarshipTitle}</b> has been recorded in MySQL.</p>
            <div className="source-box" style={{ textAlign: 'left', marginTop: 16 }}>
              <div><strong>Application Reference:</strong> {submittedApp.applicationCode}</div>
              <div><strong>Status:</strong> {submittedApp.status}</div>
              <div><strong>Submitted At:</strong> {new Date(submittedApp.submittedAt).toLocaleString()}</div>
              <div><strong>Documents Uploaded:</strong> {(submittedApp.documents || []).length}</div>
            </div>
            <div className="action-row" style={{ justifyContent: 'center', marginTop: 18 }}>
              <button className="button outline" onClick={() => navigate('/student/explore')}>Back to Explore</button>
              <button className="button primary" onClick={() => navigate(`/student/tracking?code=${encodeURIComponent(submittedApp.applicationCode)}`)}>
                Track Application
              </button>
            </div>
          </div>
        </section>
      </div>
    )
  }

  const requiredDocs = scholarship.requiredDocuments?.length
    ? scholarship.requiredDocuments
    : ['TENTH_CERTIFICATE', 'TWELFTH_CERTIFICATE', 'COLLEGE_MARKSHEET', 'INCOME_CERTIFICATE', 'AADHAAR_CARD']

  const docMap = {}
  ;(application?.documents || []).forEach((d) => { docMap[d.documentType] = d })
  const missingDocs = requiredDocs.filter((type) => !docMap[type])
  const isEligible = eligibilityItem?.eligibilityStatus === 'ELIGIBLE'
  const canSubmit = isEligible && missingDocs.length === 0 && Boolean(application)

  return (
    <div className="details-wrap">
      <button className="button outline small" onClick={() => navigate(-1)}>
        <ArrowLeft size={16} /> Back
      </button>

      {error && <div className="form-error">{error}</div>}

      <section className="panel details-card">
        <div className="details-header">
          <div>
            <h1>Apply: {scholarship.title}</h1>
            <p className="provider-line">{scholarship.providerName} · {scholarship.amountDisplay} · Deadline: {scholarship.applicationDeadline || 'Open'}</p>
          </div>
          <LiveStatusBadge status={scholarship.liveStatus} />
        </div>

        {eligibilityItem && (
          <div className={isEligible ? 'form-success' : 'form-error'} style={{ marginTop: 14 }}>
            <strong>Eligibility Status: {eligibilityItem.eligibilityStatus}</strong>
            <div>
              {isEligible
                ? eligibilityItem.reasons.join(' · ')
                : [...(eligibilityItem.failedReasons || []), ...(eligibilityItem.unverifiedChecks || [])].join(' · ')}
            </div>
            {!isEligible && (
              <button className="button outline small" style={{ marginTop: 8 }} onClick={() => navigate('/student/profile')}>
                Update Profile
              </button>
            )}
          </div>
        )}

        <div className="details-section">
          <div className="section-title">
            <h2>1. Auto-Filled Student Profile Details (Read-Only)</h2>
            <button type="button" className="button outline small" onClick={() => navigate('/student/profile')}>Edit Profile</button>
          </div>
          <div className="form-grid">
            <label>Full Name<input readOnly disabled value={profile?.studentName || 'Not entered'} /></label>
            <label>Date of Birth<input readOnly disabled value={profile?.dob || 'Not entered'} /></label>
            <label>Gender<input readOnly disabled value={profile?.gender || 'Not entered'} /></label>
            <label>Community<input readOnly disabled value={profile?.community || 'Not entered'} /></label>
            <label>Nationality<input readOnly disabled value={profile?.nationality || 'Indian'} /></label>
            <label>Email Address<input readOnly disabled value={profile?.email || auth?.email || 'Not entered'} /></label>
            <label>Mobile Number<input readOnly disabled value={profile?.mobileNumber || 'Not entered'} /></label>
            <label>State / District<input readOnly disabled value={`${profile?.state || '—'} / ${profile?.district || '—'}`} /></label>
            <label>College Name<input readOnly disabled value={profile?.collegeName || 'Not entered'} /></label>
            <label>Institution Type<input readOnly disabled value={profile?.institutionType || 'Not entered'} /></label>
            <label>Degree / Course<input readOnly disabled value={profile?.courseName || 'Not entered'} /></label>
            <label>Education Level / Year<input readOnly disabled value={`${profile?.educationLevel || '—'} · ${profile?.currentYear || '—'}`} /></label>
            <label>Grading System & Score<input readOnly disabled value={profile?.gradingSystem === 'CGPA' ? `CGPA: ${profile?.cgpa ?? '—'}/10` : `Percentage: ${profile?.percentage ?? '—'}%`} /></label>
            <label>Annual Family Income<input readOnly disabled value={profile?.annualIncome != null ? `₹${Number(profile.annualIncome).toLocaleString('en-IN')}` : 'Not entered'} /></label>
            <label>First Graduate / Minority / Rural<input readOnly disabled value={`FG: ${profile?.firstGraduate || 'No'} · Minority: ${profile?.minorityStatus || 'No'} · Rural: ${profile?.ruralArea || 'No'}`} /></label>
          </div>
        </div>

        <div className="details-section" style={{ marginTop: 24 }}>
          <h2>2. Upload Required Documents (PDF, JPG, JPEG, PNG — max 5 MB)</h2>
          <p className="muted-note">Each file is uploaded to and verified by the Spring Boot backend. Click Upload to select a file from your device.</p>

          <div className="doc-upload-list">
            {requiredDocs.map((docType) => {
              const uploaded = docMap[docType]
              const isBusy = uploadingType === docType
              return (
                <div className="doc-upload-row" key={docType}>
                  <div className="doc-upload-info">
                    <div className="doc-title-line">
                      <FileText size={16} />
                      <strong>{DOCUMENT_LABELS[docType] || docType}</strong>
                      <span className="origin-badge official">Required</span>
                    </div>
                    {uploaded ? (
                      <small className="doc-meta-ok">
                        <ShieldCheck size={13} /> Uploaded: {uploaded.originalFilename} ({Math.round(uploaded.fileSize / 1024)} KB)
                      </small>
                    ) : (
                      <small className="muted-note">No file uploaded yet</small>
                    )}
                  </div>

                  <div className="action-row">
                    {uploaded && (
                      <>
                        <button type="button" className="button outline small" onClick={() => handlePreview(uploaded)}>
                          <Eye size={14} /> Preview
                        </button>
                        <button type="button" className="button outline small" onClick={() => handleDeleteDoc(uploaded.id)}>
                          <Trash2 size={14} /> Remove
                        </button>
                      </>
                    )}
                    <label className="button primary small upload-btn-label">
                      <Upload size={14} />
                      {isBusy ? 'Uploading...' : uploaded ? 'Replace' : 'Upload'}
                      <input
                        type="file"
                        accept=".pdf,.jpg,.jpeg,.png,image/*"
                        style={{ display: 'none' }}
                        disabled={isBusy}
                        onChange={(e) => {
                          const file = e.target.files?.[0]
                          if (file) handleFileUpload(docType, file)
                          e.target.value = ''
                        }}
                      />
                    </label>
                  </div>
                </div>
              )
            })}
          </div>
        </div>

        <div className="details-section" style={{ marginTop: 20 }}>
          <label style={{ display: 'flex', flexDirection: 'column', gap: 6, fontWeight: 700, fontSize: 13 }}>
            Additional Notes (Optional)
            <textarea rows="2" value={notes} onChange={(e) => setNotes(e.target.value)} placeholder="Any remarks for the scholarship reviewer" style={{ padding: 10, border: '1px solid var(--line)', borderRadius: 7 }} />
          </label>
        </div>

        {!canSubmit && (
          <div className="info-banner" style={{ marginTop: 14 }}>
            <AlertCircle size={16} />
            <span>
              {!isEligible
                ? 'Your profile must meet all mandatory eligibility rules before submitting.'
                : `Upload remaining required document(s): ${missingDocs.map((d) => DOCUMENT_LABELS[d] || d).join(', ')}`}
            </span>
          </div>
        )}

        {!confirming ? (
          <div className="action-row" style={{ marginTop: 18 }}>
            <button type="button" className="button primary" disabled={!canSubmit} onClick={() => setConfirming(true)}>
              Submit Application
            </button>
          </div>
        ) : (
          <div className="official-links-box" style={{ marginTop: 18 }}>
            <h3>Confirm Final Submission</h3>
            <p>
              Applying for <strong>{scholarship.title}</strong> as <strong>{profile?.studentName}</strong> with{' '}
              <strong>{requiredDocs.length}</strong> required documents uploaded. Submit now?
            </p>
            <div className="action-row">
              <button type="button" className="button outline" onClick={() => setConfirming(false)}>Cancel</button>
              <button type="button" className="button primary" disabled={submitting} onClick={handleFinalSubmit}>
                {submitting ? 'Submitting...' : 'Confirm & Submit Application'}
              </button>
            </div>
          </div>
        )}
      </section>
    </div>
  )
}
