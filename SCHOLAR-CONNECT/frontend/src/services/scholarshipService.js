import api from './api'
import { scholarships as sampleScholarships } from '../data'

const FAV_STORAGE_KEY = 'scholar-demo-favourites'

function getLocalFavourites() {
  try {
    return JSON.parse(localStorage.getItem(FAV_STORAGE_KEY) || '[]')
  } catch {
    return []
  }
}

export function normalizeScholarship(s) {
  return {
    id: s.id,
    title: s.title || s.name,
    originalTitle: s.originalTitle || s.title || s.name,
    providerName: s.providerName || s.provider,
    providerType: s.providerType || (s.type === 'Private' ? 'PRIVATE' : 'GOVERNMENT'),
    category: s.category || 'Merit',
    amountDisplay: s.amountDisplay || s.amount || 'Check official portal',
    description: s.description || s.summary || '',
    eligibilitySummary: s.eligibilitySummary || '',
    instructions: s.instructions || '',
    requiredDocuments: Array.isArray(s.requiredDocuments) ? s.requiredDocuments : [],
    officialWebsiteUrl: s.officialWebsiteUrl || null,
    applicationPortalUrl: s.applicationPortalUrl || null,
    sourceReferenceUrl: s.sourceReferenceUrl || null,
    officialDomain: Boolean(s.officialDomain),
    educationLevel: s.educationLevel || '',
    eligibleCourses: s.eligibleCourses || 'All',
    eligibleStudyYears: s.eligibleStudyYears || 'All',
    institutionTypes: s.institutionTypes || 'All',
    eligibleStates: s.eligibleStates || 'All',
    eligibleCategories: s.eligibleCategories || 'All',
    eligibleGender: s.eligibleGender || 'All',
    firstGraduateRequired: Boolean(s.firstGraduateRequired),
    ruralOnly: Boolean(s.ruralOnly),
    minorityRequired: Boolean(s.minorityRequired),
    minPercentage: s.minPercentage ?? null,
    maxPercentage: s.maxPercentage ?? null,
    minCgpa: s.minCgpa ?? null,
    maxCgpa: s.maxCgpa ?? null,
    minIncome: s.minIncome ?? null,
    maxFamilyIncome: s.maxFamilyIncome ?? null,
    applicationStartDate: s.applicationStartDate || null,
    applicationDeadline: s.applicationDeadline || s.deadline || null,
    liveStatus: s.liveStatus || 'VERIFICATION_REQUIRED',
    active: s.active ?? true,
    archived: Boolean(s.archived),
    published: s.published ?? true,
    externallyDiscovered: Boolean(s.externallyDiscovered),
    sample: Boolean(s.sample),
    lastRetrievedAt: s.lastRetrievedAt || null,
    verificationStatus: s.verificationStatus || 'PENDING',
    lastVerifiedAt: s.lastVerifiedAt || null,
    resolvedLanguage: s.resolvedLanguage || 'en',
    translationFallbackUsed: Boolean(s.translationFallbackUsed),
    favourite: Boolean(s.favourite),
    match: s.match || 0,
  }
}

export async function fetchScholarships({ lang = 'en', search = '', category = 'All', status = '' } = {}) {
  try {
    const params = { lang }
    if (search) params.search = search
    if (category && category !== 'All') params.category = category
    if (status) params.status = status
    const { data } = await api.get('/scholarships', { params })
    return data.map(normalizeScholarship)
  } catch {
    const favs = new Set(getLocalFavourites())
    return sampleScholarships
      .map((s) => ({ ...normalizeScholarship(s), sample: true, favourite: favs.has(s.id) }))
      .filter((s) => (category === 'All' || s.category === category))
      .filter((s) => (!status || s.liveStatus === status))
      .filter((s) => !search || s.title.toLowerCase().includes(search.toLowerCase()) || s.providerName.toLowerCase().includes(search.toLowerCase()))
  }
}

export async function fetchHighlights(lang = 'en') {
  try {
    const { data } = await api.get('/scholarships/highlights', { params: { lang } })
    return {
      recentlyDiscovered: (data.recentlyDiscovered || []).map(normalizeScholarship),
      closingSoon: (data.closingSoon || []).map(normalizeScholarship),
    }
  } catch {
    return {
      recentlyDiscovered: [],
      closingSoon: sampleScholarships.slice(0, 3).map((s) => ({ ...normalizeScholarship(s), sample: true })),
    }
  }
}

export async function fetchScholarshipById(id, lang = 'en') {
  try {
    const { data } = await api.get(`/scholarships/${id}`, { params: { lang } })
    return normalizeScholarship(data)
  } catch {
    const local = sampleScholarships.find((s) => String(s.id) === String(id))
    return local ? { ...normalizeScholarship(local), sample: true } : null
  }
}

export async function toggleScholarshipFavourite(id) {
  try {
    const { data } = await api.post(`/scholarships/${id}/favourite`)
    return Boolean(data.favourite)
  } catch {
    const current = getLocalFavourites()
    const exists = current.includes(id)
    const next = exists ? current.filter((item) => item !== id) : [...current, id]
    localStorage.setItem(FAV_STORAGE_KEY, JSON.stringify(next))
    return !exists
  }
}

export async function fetchFavourites(lang = 'en') {
  try {
    const { data } = await api.get('/scholarships/favourites', { params: { lang } })
    return data.map(normalizeScholarship)
  } catch {
    const favs = new Set(getLocalFavourites())
    return sampleScholarships.filter((s) => favs.has(s.id)).map((s) => ({ ...normalizeScholarship(s), sample: true, favourite: true }))
  }
}

export async function fetchRecommendations(lang = 'en') {
  try {
    const { data } = await api.get('/recommendations', { params: { lang } })
    return {
      ...data,
      recommendations: (data.recommendations || []).map((item) => ({
        ...item,
        scholarship: normalizeScholarship(item.scholarship),
      })),
      additionalInfoRequired: (data.additionalInfoRequired || []).map((item) => ({
        ...item,
        scholarship: normalizeScholarship(item.scholarship),
      })),
      ineligible: (data.ineligible || []).map((item) => ({
        ...item,
        scholarship: normalizeScholarship(item.scholarship),
      })),
    }
  } catch {
    return null
  }
}

export async function fetchPublicStats() {
  try {
    const { data } = await api.get('/scholarships/public-stats')
    return data
  } catch {
    return { publishedScholarships: 0, registeredStudents: 0, submittedApplications: 0, approvedApplications: 0 }
  }
}

export async function fetchExternalPortals() {
  const { data } = await api.get('/scholarships/external-portals')
  return Array.isArray(data) ? data : []
}
