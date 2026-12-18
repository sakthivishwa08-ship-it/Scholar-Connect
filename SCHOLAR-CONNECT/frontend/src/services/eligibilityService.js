import api from './api'
import { scholarships } from '../data'
import { normalizeScholarship } from './scholarshipService'

export function checkEligibility(profile) {
  const percentage = Number(profile.percentage || 0)
  const income = Number(profile.annualIncome || 0)
  const matches = []

  const criteria = {
    1: { minPercentage: 80, maxIncome: 300000, gender: 'All' },
    2: { minPercentage: 70, maxIncome: 400000, gender: 'Female' },
    3: { minPercentage: 65, maxIncome: 500000, gender: 'All' },
    4: { minPercentage: 60, maxIncome: 300000, gender: 'All', firstGraduate: 'Yes' },
  }

  scholarships.forEach((scholarship) => {
    const rule = criteria[scholarship.id]
    if (!rule) return
    const reasons = []
    if (percentage >= rule.minPercentage) reasons.push(`Marks (${percentage}%) meet the ${rule.minPercentage}% requirement`)
    if (income > 0 && income <= rule.maxIncome) reasons.push(`Family income is within ₹${rule.maxIncome.toLocaleString('en-IN')}`)
    if (rule.gender !== 'All' && String(profile.gender).toLowerCase() === rule.gender.toLowerCase()) reasons.push(`Matches ${rule.gender} eligibility`)
    if (rule.firstGraduate === 'Yes' && profile.firstGraduate === 'Yes') reasons.push('Matches first-graduate requirement')

    const eligible = percentage >= rule.minPercentage
      && income > 0 && income <= rule.maxIncome
      && (rule.gender === 'All' || String(profile.gender).toLowerCase() === rule.gender.toLowerCase())
      && (rule.firstGraduate !== 'Yes' || profile.firstGraduate === 'Yes')

    if (eligible) {
      matches.push({
        scholarship: normalizeScholarship(scholarship),
        matchScore: Math.min(99, scholarship.match || 85),
        reasons,
        unverifiedChecks: ['Preliminary offline check — verify deadlines on official website.'],
      })
    }
  })

  return {
    hasMatches: matches.length > 0,
    disclaimer: 'Preliminary assessment only based on your entered profile details. Confirm final eligibility directly on the official scholarship provider\'s website.',
    recommendations: matches,
  }
}

export async function checkEligibilityWithApi(profile, lang = 'en') {
  try {
    const hasOverrides = profile && (
      profile.percentage != null || profile.cgpa != null || profile.annualIncome != null
    )
    const body = hasOverrides ? {
      academicPercentage: profile.percentage !== '' && profile.percentage != null ? Number(profile.percentage) : null,
      cgpa: profile.cgpa !== '' && profile.cgpa != null ? Number(profile.cgpa) : null,
      gradingSystem: profile.gradingSystem || null,
      annualFamilyIncome: profile.annualIncome !== '' && profile.annualIncome != null ? Number(profile.annualIncome) : null,
      communityCategory: profile.community || null,
      course: profile.courseName || null,
      state: profile.state || null,
      educationLevel: profile.educationLevel || null,
      currentYear: profile.currentYear || null,
      firstGraduate: profile.firstGraduate === 'Yes',
      gender: profile.gender || null,
      minorityStatus: profile.minorityStatus === 'Yes',
      ruralArea: profile.ruralArea === 'Yes',
    } : null
    const { data } = await api.post('/eligibility/check', body, { params: { lang } })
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
    return checkEligibility(profile)
  }
}
