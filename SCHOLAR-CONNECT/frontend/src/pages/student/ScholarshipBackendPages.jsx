import { useEffect, useState } from 'react'
import { Search, CalendarDays, BadgeCheck, Check, SlidersHorizontal } from 'lucide-react'
import api from '../../services/api'

const Head = ({ title, subtitle }) => <div className="page-head"><div><h1>{title}</h1>{subtitle && <p>{subtitle}</p>}</div></div>

export function BackendExplore() {
  const [items, setItems] = useState([])
  const [matching, setMatching] = useState([])
  const [bookmarks, setBookmarks] = useState([])
  const [applications, setApplications] = useState([])
  const [profile, setProfile] = useState(null)
  const [query, setQuery] = useState('')
  const [category, setCategory] = useState('All')
  const [view, setView] = useState('all')
  const [selected, setSelected] = useState(null)
  const [message, setMessage] = useState('')

  const load = () => {
    Promise.all([
      api.get('/scholarships'), api.get('/eligibility/check'), api.get('/scholarships/bookmarks'),
      api.get('/applications'), api.get('/students/profile')
    ]).then(([all, matches, saved, applied, profileResponse]) => {
      setItems(all.data || []); setMatching(matches.data || []); setBookmarks(saved.data || []);
      setApplications(applied.data || []); setProfile(profileResponse.data || null)
    }).catch(() => setMessage('Could not load scholarships. Please retry.'))
  }

  useEffect(load, [])

  const toggleBookmark = async item => {
    const saved = bookmarks.some(bookmark => bookmark.id === item.id)
    await api[saved ? 'delete' : 'post'](`/scholarships/${item.id}/bookmark`)
    load()
  }

  const submitApplication = async item => {
    try {
      await api.post('/applications', { scholarshipId: item.id })
      setMessage('Application submitted successfully.')
      setSelected(null)
      load()
    } catch (error) {
      setMessage(error?.response?.data?.message || 'Unable to submit application.')
    }
  }

  const eligibleIds = new Set(matching.filter(item => item.status === 'Eligible').map(item => item.scholarshipId))
  const appliedIds = new Set(applications.map(item => item.scholarshipId))
  const bookmarkIds = new Set(bookmarks.map(item => item.id))

  const displayed = items.filter(item => {
    const closingSoon = item.deadline && (new Date(item.deadline) - new Date()) / 86400000 <= 30
    const tabMatch = view === 'all' || (view === 'eligible' && eligibleIds.has(item.id)) || (view === 'saved' && bookmarkIds.has(item.id)) || (view === 'closing' && closingSoon) || (view === 'applied' && appliedIds.has(item.id))
    return tabMatch && (category === 'All' || item.category === category) && (!query || `${item.name} ${item.provider}`.toLowerCase().includes(query.toLowerCase()))
  })

  const statusFor = item => {
    if (appliedIds.has(item.id)) return 'Already Applied'
    if (item.deadline && new Date(item.deadline) < new Date()) return 'Application Closed'
    return matching.find(match => match.scholarshipId === item.id)?.status || 'Additional Information Required'
  }

  return <>
    <Head title="Explore Scholarships" subtitle="Database-backed scholarship catalog with live eligibility."/>
    {message && <div className="form-success"><span>{message}</span><button className="text-button" onClick={load}>Retry</button></div>}
    <div className="filter-bar"><div className="search-field"><Search/><input value={query} onChange={event => setQuery(event.target.value)} placeholder="Search scholarship or provider"/></div><select value={category} onChange={event => setCategory(event.target.value)}><option>All</option><option>Merit</option><option>Private</option><option>State</option><option>Community</option><option>Income</option></select><button className="button outline" onClick={() => {setQuery('');setCategory('All');setView('all')}}><SlidersHorizontal size={17}/>Clear Filters</button></div>
    <div className="tab-row"><button className={view==='all'?'active':''} onClick={()=>setView('all')}>All Scholarships ({items.length})</button><button className={view==='eligible'?'active':''} onClick={()=>setView('eligible')}>Eligible ({eligibleIds.size})</button><button className={view==='saved'?'active':''} onClick={()=>setView('saved')}>Saved ({bookmarks.length})</button><button className={view==='closing'?'active':''} onClick={()=>setView('closing')}>Closing Soon</button><button className={view==='applied'?'active':''} onClick={()=>setView('applied')}>Already Applied ({applications.length})</button></div>
    <div className="scholarship-grid">{displayed.map(item => {
      const status=statusFor(item)
      return <article className="scholarship-card" key={item.id}><div className="card-top"><span className="scholarship-logo large">{item.name[0]}</span><span className={`tag status-${status.toLowerCase().replaceAll(' ', '-')}`}>{status}</span></div><h2>{item.name}</h2><p>{item.provider}</p><strong className="amount">₹{Number(item.amount || 0).toLocaleString('en-IN')}</strong><p className="summary">{item.description}</p><div className="card-meta"><span><CalendarDays/>Deadline <b>{item.deadline}</b></span><span>Max income ₹{Number(item.maxFamilyIncome || 0).toLocaleString('en-IN')}</span></div><div className="card-actions"><button className="button outline" onClick={()=>setSelected(item)}>View Details</button><button className={`button ${bookmarkIds.has(item.id)?'outline':'primary'}`} onClick={()=>toggleBookmark(item)}>{bookmarkIds.has(item.id)?'Saved':'Save'}</button></div></article>
    })}</div>
    {!displayed.length && <section className="panel"><h2>No scholarships found</h2><p>No active scholarship matches the selected filters. Try clearing the filters.</p></section>}
    {selected && <div className="modal-backdrop"><section className="panel scholarship-modal"><div className="section-title"><h2>{selected.name}</h2><button className="text-button" onClick={()=>setSelected(null)}>Close</button></div><p>{selected.provider}</p><strong className="amount">₹{Number(selected.amount || 0).toLocaleString('en-IN')}</strong><p>{selected.description}</p><div className="form-grid"><span><b>Start date</b><p>{selected.startDate || 'Not specified'}</p></span><span><b>Deadline</b><p>{selected.deadline}</p></span><span><b>Required documents</b><p>{selected.requiredDocuments || 'Not specified'}</p></span></div><h3>Eligibility analysis</h3>{matching.find(match => match.scholarshipId === selected.id)?.reasons?.map(reason => <p key={reason}>- {reason}</p>) || <p>Complete the profile before eligibility can be verified.</p>}<div className="card-actions"><button className="button outline" onClick={()=>setSelected(null)}>Back</button>{appliedIds.has(selected.id)?<button className="button outline">View Application</button>:<button className="button primary" disabled={statusFor(selected)!=='Eligible'} onClick={()=>submitApplication(selected)}>Apply Now</button>}</div></section></div>}
  </>
}

export function BackendEligibility() {
  const [results, setResults] = useState([])
  const [profile, setProfile] = useState(null)
  const [checked, setChecked] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => { api.get('/students/profile').then(response => setProfile(response.data)).catch(() => setProfile(null)) }, [])

  const check = async event => {
    event.preventDefault(); setError('')
    try { const response = await api.post('/eligibility/check'); setResults(response.data || []); setChecked(true) }
    catch (requestError) { setError(requestError?.response?.data?.message || 'Eligibility could not be calculated. Please retry.') }
  }

  const eligibleCount = results.filter(result => result.status === 'Eligible').length
  const failedCount = results.filter(result => result.status === 'Not Eligible').length
  const incompleteCount = results.filter(result => result.status !== 'Eligible' && result.status !== 'Not Eligible').length

  return <>
    <Head title="Eligibility Checker" subtitle="Calculated from the saved student profile and backend scholarship criteria."/>
    {error && <div className="form-error"><span>{error}</span><button className="text-button" onClick={check}>Retry</button></div>}
    {checked && <div className="stat-grid"><div className="stat-card"><small>Total Evaluated</small><strong>{results.length}</strong></div><div className="stat-card"><small>Eligible</small><strong>{eligibleCount}</strong></div><div className="stat-card"><small>Not Eligible</small><strong>{failedCount}</strong></div><div className="stat-card"><small>Profile Incomplete</small><strong>{incompleteCount}</strong></div></div>}
    <div className="eligibility-layout"><form className="panel eligibility-form" onSubmit={check}><h2>Saved Profile Summary</h2><div className="form-grid"><label>Academic marks<input readOnly value={profile ? `${profile.academicMarks ?? 'Not entered'} ${profile.gradingSystem || ''}` : 'Loading...'}/></label><label>Annual family income<input readOnly value={profile?.annualFamilyIncome ? `₹${Number(profile.annualFamilyIncome).toLocaleString('en-IN')}` : 'Not entered'}/></label><label>Community category<input readOnly value={profile?.communityCategory || 'Not entered'}/></label><label>Course<input readOnly value={profile?.degreeCourse || 'Not entered'}/></label><label>Year of study<input readOnly value={profile?.yearOfStudy || 'Not entered'}/></label><label>State of domicile<input readOnly value={profile?.stateOfDomicile || 'Not entered'}/></label></div><button className="button primary" type="submit">Check My Eligibility</button></form><aside className="panel result-panel"><h2>Eligibility Results</h2>{checked ? results.map(result => <article className="eligibility-result detail-result" key={result.scholarshipId}><div className="card-top"><strong>{result.scholarshipName}</strong><span className={`status status-${result.status.toLowerCase().replaceAll(' ', '-')}`}>{result.status}</span></div><p>{result.reasons?.join(' ')}</p><table className="breakdown-table"><thead><tr><th>Parameter</th><th>Result</th></tr></thead><tbody>{Object.entries(result.breakdown || {}).map(([parameter, value]) => <tr key={parameter}><td>{parameter}</td><td>{value}</td></tr>)}</tbody></table></article>) : <div className="empty-result"><BadgeCheck/><p>Run the check to compare the latest saved profile with every database scholarship.</p></div>}</aside></div>
  </>
}

export function BackendRecommended() {
  const [items, setItems] = useState([])
  useEffect(() => { api.get('/eligibility/recommendations').then(response => setItems(response.data || [])).catch(() => setItems([])) }, [])
  return <><Head title="Recommended Scholarships" subtitle="Calculated by the backend EligibilityService."/><div className="recommend-grid">{items.length ? items.map(item => <article className="recommend-card" key={item.scholarshipId}><span className="scholarship-logo large">{item.scholarshipName[0]}</span><h2>{item.scholarshipName}</h2><p>{item.provider}</p><strong className="amount">₹{Number(item.amount || 0).toLocaleString('en-IN')}</strong><div className="reason"><BadgeCheck/><span><b>Why it matches</b><small>{item.reasons?.join(' ')}</small></span></div><div className="card-actions"><button className="button outline">View Details</button><button className="button primary">Apply Now</button></div></article>) : <section className="panel"><h2>No eligible recommendations yet</h2><p>Save a complete profile, then run the eligibility checker.</p></section>}</div></>
}
