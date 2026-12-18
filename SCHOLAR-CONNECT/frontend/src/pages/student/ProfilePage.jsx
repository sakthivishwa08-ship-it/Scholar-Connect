import { useEffect, useState } from 'react'
import { Check } from 'lucide-react'
import { useAuth } from '../../context/AuthContext'
import { fetchProfile, saveProfileToBackend, fetchDocuments, saveDocumentsToBackend, getInitials } from '../../services/profileService'

const emptyProfile = {
  fullName:'', dateOfBirth:'', gender:'', communityCategory:'', nationality:'', email:'', mobileNumber:'', stateOfDomicile:'', district:'',
  educationLevel:'', collegeName:'', institutionType:'', degreeCourse:'', department:'', yearOfStudy:'', gradingSystem:'Percentage', academicMarks:'', maxCgpaScale:'10', annualFamilyIncome:'',
  nameAsPerAadhaar:'', bloodGroup:'', religion:'', caste:'', communityCertificateNumber:'', aadhaarNumber:'', emisNumber:'', firstGraduateStatus:'No', disabilityStatus:'',
  permanentAddress:'', communicationAddress:'', taluk:'', village:'', pincode:'', fatherName:'', fatherOccupation:'', motherName:'', motherOccupation:'', guardianName:'', parentMobileNumber:'', incomeCertificateNumber:'', rationCardNumber:'',
  bankName:'', bankBranch:'', accountNumber:'', ifscCode:'', accountType:'', accountHolderName:'', yearOfJoining:'', dateOfAdmission:'', registrationNumber:'', admissionType:'', studyMode:'Regular', lateralEntry:'No', residencyType:'Day Scholar', previousSchools:''
}

const documentNames = [
  'Aadhaar card','10th marksheet','12th marksheet','Transfer Certificate (TC)','Community Certificate','Income Certificate','First Graduate Certificate','Student bank passbook - first page','Aadhaar-linked mobile phone for OTP','Ration card / Family card'
]

const sampleProfile = {
  fullName:'Demo Student', dateOfBirth:'2005-08-15', gender:'Female', communityCategory:'BC', nationality:'Indian', email:'demo.student@example.com', mobileNumber:'9876543210', stateOfDomicile:'Tamil Nadu', district:'Chennai',
  educationLevel:'Undergraduate', collegeName:'Demo Engineering College', institutionType:'Government', degreeCourse:'B.E. Computer Science and Engineering', department:'Computer Science and Engineering', yearOfStudy:'2nd Year', gradingSystem:'Percentage', academicMarks:'85', maxCgpaScale:'10', annualFamilyIncome:'30000',
  nameAsPerAadhaar:'Demo Student', bloodGroup:'O+', religion:'Hindu', caste:'Demo Caste', communityCertificateNumber:'TN/BC/DEMO/2026', aadhaarNumber:'XXXX XXXX 1234', emisNumber:'EMIS-DEMO-2026', firstGraduateStatus:'Yes', disabilityStatus:'None',
  permanentAddress:'12 Demo Nagar, Chennai', communicationAddress:'12 Demo Nagar, Chennai', taluk:'Egmore', village:'Chennai', pincode:'600001', fatherName:'Demo Father', fatherOccupation:'Office Assistant', motherName:'Demo Mother', motherOccupation:'Homemaker', guardianName:'', parentMobileNumber:'9876543211', incomeCertificateNumber:'INC-DEMO-2026', rationCardNumber:'RC-DEMO-2026',
  bankName:'Demo Bank', bankBranch:'Chennai Main', accountNumber:'XXXXXXXX1234', ifscCode:'DEMO0001234', accountType:'Savings', accountHolderName:'Demo Student', yearOfJoining:'2024', dateOfAdmission:'2024-08-15', registrationNumber:'DEMO-CSE-2026', admissionType:'Counselling', studyMode:'Regular', lateralEntry:'No', residencyType:'Day Scholar', previousSchools:'Demo High School, 6th-12th'
}

export default function ProfilePage() {
  const { auth } = useAuth()
  const [profile, setProfile] = useState({ ...emptyProfile, email: auth?.email || 'demo.student@example.com' })
  const [documents, setDocuments] = useState({})
  const [editing, setEditing] = useState(false)
  const [loading, setLoading] = useState(true)
  const [saved, setSaved] = useState(false)
  const [errors, setErrors] = useState({})

  useEffect(() => {
    let active = true
    Promise.all([fetchProfile(), fetchDocuments()]).then(([savedProfile, savedDocuments]) => {
      if (!active) return
      if (savedProfile) {
        setProfile({ ...emptyProfile, ...savedProfile, academicMarks: savedProfile.academicMarks ?? '', annualFamilyIncome: savedProfile.annualFamilyIncome ?? '', yearOfJoining: savedProfile.yearOfJoining ?? '' })
        setEditing(false)
      } else {
        setEditing(true)
      }
      setDocuments(savedDocuments || {})
      setLoading(false)
    }).catch(() => {
      if (active) setLoading(false)
    })
    return () => { active = false }
  }, [])

  const set = (key, value) => {
    setProfile(current => ({ ...current, [key]: value }))
    setErrors(current => ({ ...current, [key]: '' }))
  }

  const validate = () => {
    const next = {}
    const required = {
      fullName:'Full Name', dateOfBirth:'Date of Birth', gender:'Gender', communityCategory:'Community Category', nationality:'Nationality',
      email:'Email Address', mobileNumber:'Mobile Number', stateOfDomicile:'State of Domicile', district:'District', educationLevel:'Education Level',
      collegeName:'College Name', institutionType:'Institution Type', degreeCourse:'Degree / Course', yearOfStudy:'Year of Study', gradingSystem:'Grading System', academicMarks:'Previous Academic Marks', annualFamilyIncome:'Annual Family Income'
    }
    Object.entries(required).forEach(([key, label]) => {
      if (String(profile[key] ?? '').trim() === '') next[key] = `${label} is required.`
    })
    if (profile.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(profile.email)) next.email = 'Enter a valid email address.'
    if (profile.mobileNumber && !/^([6-9][0-9]{9})$/.test(profile.mobileNumber)) next.mobileNumber = 'Enter a valid 10-digit Indian mobile number.'
    if (profile.dateOfBirth && new Date(profile.dateOfBirth + 'T00:00:00') > new Date()) next.dateOfBirth = 'Date of birth cannot be in the future.'
    const marks = Number(profile.academicMarks)
    if (profile.academicMarks !== '' && (!Number.isFinite(marks) || marks < 0)) next.academicMarks = 'Academic marks must be non-negative.'
    else if (profile.gradingSystem === 'Percentage' && marks > 100) next.academicMarks = 'Percentage must be from 0 to 100.'
    else if (profile.gradingSystem === 'CGPA' && marks > 10) next.academicMarks = 'CGPA must be within a 10-point scale.'
    if (profile.annualFamilyIncome !== '' && (!Number.isFinite(Number(profile.annualFamilyIncome)) || Number(profile.annualFamilyIncome) < 0)) next.annualFamilyIncome = 'Annual family income must be a non-negative amount.'
    setErrors(next)
    return Object.keys(next).length === 0
  }

  const fillSample = () => {
    setProfile({ ...sampleProfile, email: auth?.email || sampleProfile.email })
    setDocuments(Object.fromEntries(documentNames.map(name => [name, true])))
    setEditing(true)
    setSaved(false)
  }

  const submit = async event => {
    event.preventDefault()
    if (!validate()) return
    try {
      await saveProfileToBackend({ ...profile, documents })
      await saveDocumentsToBackend(documents)
      setSaved(true)
      setEditing(false)
      const refreshed = await fetchProfile()
      if (refreshed) setProfile({ ...emptyProfile, ...refreshed, academicMarks: refreshed.academicMarks ?? '', annualFamilyIncome: refreshed.annualFamilyIncome ?? '' })
    } catch (error) {
      const data = error?.response?.data
      setErrors(data?.errors || { form: data?.message || 'Could not save the profile.' })
    }
  }

  const field = (key, label, options = {}) => {
    const mandatory = options.mandatory
    return <label>{label}{mandatory && <b className="required-mark"> *</b>}<input
      type={options.type || 'text'}
      value={profile[key] ?? ''}
      readOnly={!editing}
      min={options.min}
      max={options.max}
      onChange={event => set(key, event.target.value)}
      placeholder={options.placeholder || `Enter ${label.toLowerCase()}`}
      className={errors[key] ? 'field-error' : ''}
    />{errors[key] && <small className="field-error-text">{errors[key]}</small>}</label>
  }

  const select = (key, label, options, mandatory=false) => <label>{label}{mandatory && <b className="required-mark"> *</b>}<select
      value={profile[key] ?? ''}
      disabled={!editing}
      onChange={event => set(key, event.target.value)}
      className={errors[key] ? 'field-error' : ''}
    ><option value="">Select</option>{options.map(option => <option key={option} value={option}>{option}</option>)}</select>{errors[key] && <small className="field-error-text">{errors[key]}</small>}</label>

  const completion = profile.profileCompletion || 0

  if (loading) return <><div className="page-head"><div><h1>My Profile</h1><p>Loading saved profile...</p></div></div></>

  return <>
    <div className="page-head">
      <div><h1>My Profile</h1><p>Complete and maintain your scholarship profile.</p></div>
      <div className="card-actions"><button type="button" className="button outline" onClick={fillSample}>Fill Sample Data</button>{profile.fullName && !editing && <button type="button" className="button primary" onClick={() => setEditing(true)}>Edit Profile</button>}</div>
    </div>
    <div className="profile-layout">
      <aside className="profile-card">
        <div className="profile-avatar">{getInitials(profile.fullName || auth?.name)}</div>
        <h2>{profile.fullName || 'Student'}</h2><p>{profile.registrationNumber ? `Registration · ${profile.registrationNumber}` : 'Student profile'}</p>
        <div className="profile-progress"><div><span>Profile completion</span><b>{profile.profileCompletion || completion}%</b></div><div className="progress"><i style={{width:`${profile.profileCompletion || completion}%`}}/></div></div>
      </aside>
      <form className="profile-content" onSubmit={submit}>
        {errors.form && <div className="form-error">{errors.form}</div>}
        <section className="profile-section"><div className="section-title"><h2>Personal Details</h2></div><div className="form-grid">
          {field('fullName','Full Name',{mandatory:true})}{field('nameAsPerAadhaar','Name as per Aadhaar')}{field('dateOfBirth','Date of Birth',{type:'date',mandatory:true})}
          {select('gender','Gender',['Female','Male','Other'],true)}{select('bloodGroup','Blood Group',['A+','A-','B+','B-','AB+','AB-','O+','O-'])}{field('nationality','Nationality',{mandatory:true})}
          {select('communityCategory','Community Category',['OC','BC','BCM','MBC / DNC','SC','SCA','ST'],true)}{field('caste','Caste')}{field('communityCertificateNumber','Community Certificate Number')}
          {field('aadhaarNumber','Aadhaar Number')}{field('emisNumber','EMIS Number')}{select('firstGraduateStatus','First Graduate Status',['No','Yes'])}{field('disabilityStatus','Disability Status')}{field('religion','Religion')}
        </div></section>
        <section className="profile-section"><div className="section-title"><h2>Contact and Address</h2></div><div className="form-grid">
          {field('mobileNumber','Mobile Number',{type:'tel',mandatory:true})}{field('email','Email Address',{type:'email',mandatory:true})}{select('stateOfDomicile','State of Domicile',['Tamil Nadu','Kerala','Karnataka','Andhra Pradesh','Telangana','Maharashtra','Delhi','Gujarat','West Bengal','Other'],true)}{field('district','District',{mandatory:true})}
          {field('permanentAddress','Permanent Address')}{field('communicationAddress','Communication Address')}{field('taluk','Taluk')}{field('village','Village')}{field('pincode','Pincode')}
        </div></section>
        <section className="profile-section"><div className="section-title"><h2>Academic Details</h2></div><div className="form-grid">
          {select('educationLevel','Education Level',['Undergraduate','Postgraduate','Diploma','Higher Secondary'],true)}{field('collegeName','College Name',{mandatory:true})}{select('institutionType','Institution Type',['Government','Private','Deemed','Government Aided'],true)}
          {field('degreeCourse','Degree / Course',{mandatory:true})}{field('department','Department')}{select('yearOfStudy','Year of Study',['1st Year','2nd Year','3rd Year','4th Year','5th Year'],true)}
          {select('gradingSystem','Grading System',['Percentage','CGPA'],true)}{field('academicMarks','Previous Academic Marks',{type:'number',mandatory:true,min:0,max:profile.gradingSystem==='Percentage'?100:profile.maxCgpaScale||10,placeholder:profile.gradingSystem==='Percentage'?'Enter marks out of 100':'Enter CGPA using the selected scale'})}{field('maxCgpaScale','Maximum CGPA Scale',{type:'number',min:1,placeholder:'Default 10-point scale'})}
          {field('yearOfJoining','Year of Joining',{type:'number'})}{field('dateOfAdmission','Date of Admission',{type:'date'})}{field('registrationNumber','Registration / Roll Number')}{select('admissionType','Admission Type',['Government','Management','Counselling'])}{select('studyMode','Mode of Study',['Regular','Part-time','Distance'])}{select('lateralEntry','Lateral Entry',['No','Yes'])}{select('residencyType','Hosteller / Day Scholar',['Day Scholar','Hosteller'])}{field('previousSchools','Previous School Details (6th-12th)')}
        </div></section>
        <section className="profile-section"><div className="section-title"><h2>Financial and Family Details</h2></div><div className="form-grid">
          {field('annualFamilyIncome','Annual Family Income (INR)',{type:'number',mandatory:true,min:0,placeholder:'e.g. 30000'})}{field('fatherName','Father Name')}{field('fatherOccupation','Father Occupation')}{field('motherName','Mother Name')}{field('motherOccupation','Mother Occupation')}{field('guardianName','Guardian Name')}{field('parentMobileNumber','Parent Mobile Number',{type:'tel'})}{field('incomeCertificateNumber','Income Certificate Number')}{field('rationCardNumber','Family Card / Ration Card Number')}
        </div></section>
        <section className="profile-section"><div className="section-title"><h2>Bank Details</h2></div><div className="form-grid">
          {field('bankName','Bank Name')}{field('bankBranch','Branch Name')}{field('accountNumber','Account Number')}{field('ifscCode','IFSC Code')}{select('accountType','Account Type',['Savings','Current'])}{field('accountHolderName','Account Holder Name')}
        </div></section>
        <section className="profile-section"><div className="section-title"><h2>Documents to Be Ready</h2><b>{Object.values(documents).filter(Boolean).length}/10 ready</b></div><div className="form-grid">{documentNames.map(name => <label className="check" key={name}><input type="checkbox" checked={Boolean(documents[name])} disabled={!editing} onChange={event => setDocuments(current => ({ ...current, [name]: event.target.checked }))}/>{name}</label>)}</div></section>
        {editing && <div className="card-actions"><button type="button" className="button outline" onClick={() => setEditing(false)}>Cancel</button><button type="submit" className="button primary">Save Profile</button></div>}
        {saved && <div className="form-success"><Check size={18}/> Profile saved successfully.</div>}
      </form>
    </div>
  </>
}
