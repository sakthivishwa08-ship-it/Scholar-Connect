import api from './api'

const PROFILE_KEY = 'scholar-demo-profile'

export const emptyProfile = {
  studentName: '', nameAsPerAadhaar: '', dob: '', gender: '', bloodGroup: '', nationality: 'Indian', religion: '', minorityStatus: 'No', community: '', caste: '', communityCertificateNumber: '', aadhaarLast4: '', emisNumber: '', firstGraduate: 'No', disabilityStatus: 'None',
  mobileNumber: '', email: '', permanentAddress: '', communicationAddress: '', state: '', district: '', taluk: '', village: '', ruralArea: 'No', pincode: '',
  fatherName: '', fatherOccupation: '', motherName: '', motherOccupation: '', guardianName: '', parentMobileNumber: '', annualIncome: '', incomeCertificateNumber: '', rationCardNumber: '',
  bankName: '', bankBranch: '', accountNumberMasked: '', ifscCode: '', accountType: '', accountHolderName: '',
  educationLevel: 'Undergraduate', collegeName: '', institutionType: 'Private', courseName: 'B.Tech CSE', department: '', yearOfJoining: '', currentYear: '1st Year', dateOfAdmission: '', registrationNumber: '', admissionType: '', studyMode: 'Regular', lateralEntry: 'No', residencyType: 'Day Scholar', previousSchools: '',
  percentage: '', gradingSystem: 'PERCENTAGE', cgpa: '',
}

export function getProfile(email) {
  const stored = localStorage.getItem(PROFILE_KEY)
  if (!stored) return { ...emptyProfile, email: email || '' }
  const profile = JSON.parse(stored)
  return { ...emptyProfile, ...profile, email: email || profile.email || '' }
}

export function saveProfile(profile) {
  localStorage.setItem(PROFILE_KEY, JSON.stringify(profile))
  return profile
}

export async function fetchProfileFromApi(email) {
  try {
    const { data } = await api.get('/students/profile')
    const merged = { ...emptyProfile, ...data, email: data.email || email || '' }
    saveProfile(merged)
    return merged
  } catch {
    return getProfile(email)
  }
}

export async function saveProfileToApi(profile) {
  saveProfile(profile)
  try {
    const payload = {
      ...profile,
      annualIncome: profile.annualIncome !== '' && profile.annualIncome != null ? Number(profile.annualIncome) : null,
      percentage: profile.percentage !== '' && profile.percentage != null ? Number(profile.percentage) : null,
      cgpa: profile.cgpa !== '' && profile.cgpa != null ? Number(profile.cgpa) : null,
      yearOfJoining: profile.yearOfJoining ? Number(profile.yearOfJoining) : null,
      minorityFlag: profile.minorityStatus === 'Yes',
      ruralAreaFlag: profile.ruralArea === 'Yes',
    }
    const { data } = await api.put('/students/profile', payload)
    const merged = { ...emptyProfile, ...data }
    saveProfile(merged)
    return merged
  } catch {
    return profile
  }
}

export function getProfileCompletion(profile) {
  const keys = Object.keys(emptyProfile)
  const filled = keys.filter((key) => String(profile[key] ?? '').trim()).length
  return Math.round((filled / keys.length) * 100)
}

export function getInitials(name) {
  if (!name) return 'ST'
  return name.split(/\s+/).filter(Boolean).slice(0, 2).map((part) => part[0]).join('').toUpperCase()
}
