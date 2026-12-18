export const scholarships = [
  { id: 1, name: 'National Merit Scholarship', provider: 'Central Government', amount: '₹50,000', deadline: '30 Sep 2026', category: 'Merit', type: 'Central Government', summary: 'For high-performing undergraduate students from families with demonstrated financial need.', match: 94 },
  { id: 2, name: 'Women in STEM Award', provider: 'EduRise Foundation', amount: '₹75,000', deadline: '15 Oct 2026', category: 'Private', type: 'Private', summary: 'Supports women pursuing science, technology, engineering or mathematics degrees.', match: 91 },
  { id: 3, name: 'State Excellence Grant', provider: 'State Higher Education Dept.', amount: '₹35,000', deadline: '20 Oct 2026', category: 'State', type: 'State Government', summary: 'Academic support for students enrolled in recognized state institutions.', match: 88 },
  { id: 4, name: 'First Graduate Support', provider: 'Community Education Trust', amount: '₹40,000', deadline: '05 Nov 2026', category: 'Community', type: 'Private', summary: 'For first-generation graduates whose annual family income is below ₹3 lakh.', match: 84 },
  { id: 5, name: 'Rural Talent Fellowship', provider: 'National Youth Foundation', amount: '₹60,000', deadline: '12 Nov 2026', category: 'Income', type: 'Central Government', summary: 'Financial aid for talented students residing in rural districts.', match: 81 },
]

export const applications = [
  { id: 'SC-2026-1042', scholarship: 'National Merit Scholarship', submitted: '18 Aug 2026', deadline: '30 Sep 2026', status: 'Under Review', step: 3 },
  { id: 'SC-2026-0988', scholarship: 'Women in STEM Award', submitted: '12 Aug 2026', deadline: '15 Oct 2026', status: 'Submitted', step: 2 },
  { id: 'SC-2026-0871', scholarship: 'State Excellence Grant', submitted: '02 Aug 2026', deadline: '20 Oct 2026', status: 'Approved', step: 5 },
]

export const students = [
  { name: 'Sample Student', email: 'student@example.com', course: 'B.Tech CSE', state: 'Tamil Nadu', status: 'Active' },
  { name: 'Meera Nair', email: 'meera@example.com', course: 'B.Sc Physics', state: 'Kerala', status: 'Active' },
  { name: 'Ishaan Patel', email: 'ishaan@example.com', course: 'B.Com', state: 'Gujarat', status: 'Pending' },
]
