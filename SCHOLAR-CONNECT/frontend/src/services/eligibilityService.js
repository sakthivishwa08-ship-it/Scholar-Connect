import { scholarships } from '../data'

export function checkEligibility(profile) {
  const percentage = Number(profile.percentage || 0)
  const income = Number(profile.annualIncome || 0)
  const matches = []

  const criteria = {
    1: { name: 'National Merit Scholarship', minPercentage: 80, maxIncome: 300000, categories: ['All'], gender: 'All' },
    2: { name: 'Women in STEM Award', minPercentage: 70, maxIncome: 400000, categories: ['All'], gender: 'Female' },
    3: { name: 'State Excellence Grant', minPercentage: 65, maxIncome: 500000, categories: ['All'], gender: 'All' },
    4: { name: 'First Graduate Support', minPercentage: 60, maxIncome: 300000, categories: ['All'], gender: 'All', firstGraduate: 'Yes' },
  }

  scholarships.forEach(scholarship => {
    const rule = criteria[scholarship.id]
    if (!rule) return
    const reasons = []
    if (percentage >= rule.minPercentage) reasons.push(`Marks meet the ${rule.minPercentage}% requirement`)
    if (income > 0 && income <= rule.maxIncome) reasons.push(`Family income is within ₹${rule.maxIncome.toLocaleString('en-IN')}`)
    if (rule.category && rule.category !== 'All' && String(profile.community).toLowerCase() === rule.category.toLowerCase()) reasons.push('Community category matches')
    if (rule.gender !== 'All' && String(profile.gender).toLowerCase() !== rule.gender.toLowerCase()) reasons.push(`Available only for ${rule.gender} students`)
    if (rule.firstGraduate === 'Yes' && profile.firstGraduate !== 'Yes') reasons.push('First-graduate status is required')

    const eligible = percentage >= rule.minPercentage && income > 0 && income <= rule.maxIncome
      && (rule.gender === 'All' || String(profile.gender).toLowerCase() === rule.gender.toLowerCase())
      && (rule.firstGraduate !== 'Yes' || profile.firstGraduate === 'Yes')

    if (eligible) matches.push({ ...scholarship, reasons, match: Math.min(99, scholarship.match) })
  })

  return { eligible: matches.length > 0, matches, reasons: matches.length ? matches.map(item => item.reasons.join('. ')) : ['Complete percentage and family income fields, then check again.'] }
}
