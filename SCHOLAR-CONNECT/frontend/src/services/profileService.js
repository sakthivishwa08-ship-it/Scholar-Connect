const PROFILE_KEY = 'scholar-demo-profile'

export const emptyProfile = {
  studentName: '', nameAsPerAadhaar: '', dob: '', gender: '', bloodGroup: '', nationality: '', religion: '', community: '', caste: '', communityCertificateNumber: '', aadhaarNumber: '', emisNumber: '', firstGraduate: 'No', disabilityStatus: 'None',
  mobileNumber: '', email: '', permanentAddress: '', communicationAddress: '', district: '', taluk: '', village: '', pincode: '',
  fatherName: '', fatherOccupation: '', motherName: '', motherOccupation: '', guardianName: '', parentMobileNumber: '', annualIncome: '', incomeCertificateNumber: '', rationCardNumber: '',
  bankName: '', bankBranch: '', accountNumber: '', ifscCode: '', accountType: '', accountHolderName: '',
  collegeName: '', courseName: 'B.E', department: '', yearOfJoining: '', currentYear: '1st Year', dateOfAdmission: '', registrationNumber: '', admissionType: '', studyMode: 'Regular', lateralEntry: 'No', residencyType: 'Day Scholar', previousSchools: '',
  percentage: '',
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

export function getProfileCompletion(profile) {
  const keys = Object.keys(emptyProfile)
  const filled = keys.filter(key => String(profile[key] || '').trim()).length
  return Math.round((filled / keys.length) * 100)
}

import api from './api'

export async function fetchProfile() {
  const response = await api.get('/students/profile')
  if (!response.data) return null
  return response.data
}

export async function fetchDocuments() {
  const response = await api.get('/students/profile/documents')
  return response.data || {}
}

export async function saveProfileToBackend(profile) {
  const response = await api.put('/students/profile', profile)
  return response.data
}

export async function saveDocumentsToBackend(documents) {
  const response = await api.put('/students/profile/documents', documents)
  return response.data
}

export function getInitials(name) {
  if (!name) return 'ST'
  return name.split(/\s+/).filter(Boolean).slice(0, 2).map(part => part[0]).join('').toUpperCase()
}
