import { useEffect, useState } from 'react'
import { Search, MessageSquare, MailCheck, X } from 'lucide-react'
import api from '../../services/api'

const CATEGORIES = [
  'ALL',
  'Website Issue',
  'Scholarship Information',
  'Application Process',
  'Document Upload',
  'Email Notifications',
  'General Suggestion',
]

export default function AdminFeedback() {
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [search, setSearch] = useState('')
  const [category, setCategory] = useState('ALL')
  const [statusFilter, setStatusFilter] = useState('ALL')
  const [sort, setSort] = useState('newest')
  const [selected, setSelected] = useState(null)
  const [nextStatus, setNextStatus] = useState('IN_PROGRESS')
  const [adminResponse, setAdminResponse] = useState('')
  const [saving, setSaving] = useState(false)
  const [notice, setNotice] = useState('')
  const [error, setError] = useState('')

  const load = () => {
    setLoading(true)
    api.get('/admin/feedback', {
      params: {
        category: category === 'ALL' ? '' : category,
        status: statusFilter === 'ALL' ? '' : statusFilter,
        search: search.trim(),
        sort,
      },
    })
      .then((res) => setItems(Array.isArray(res.data) ? res.data : []))
      .catch(() => setItems([]))
      .finally(() => setLoading(false))
  }

  useEffect(() => {
    load()
  }, [category, statusFilter, sort])

  const openItem = (item) => {
    setSelected(item)
    setNextStatus(item.status || 'NEW')
    setAdminResponse(item.adminResponse || '')
    setError('')
    setNotice('')
  }

  const handleSave = async (e) => {
    e.preventDefault()
    if (!selected) return
    setSaving(true)
    setError('')
    setNotice('')
    try {
      const { data } = await api.put(`/admin/feedback/${selected.id}`, {
        status: nextStatus,
        adminResponse: adminResponse.trim(),
      })
      setSelected(data)
      setNotice(
        adminResponse.trim()
          ? 'Feedback updated and notification email triggered for the student.'
          : 'Feedback status updated.',
      )
      load()
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to update feedback.')
    } finally {
      setSaving(false)
    }
  }

  const statusClass = (st) => {
    if (st === 'RESOLVED') return 'status approved'
    if (st === 'IN_PROGRESS') return 'status under-review'
    return 'status submitted'
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Feedback Management</h1>
          <p>{items.length} feedback item(s) matching current filters</p>
        </div>
      </div>

      {notice && <div className="form-success" style={{ marginBottom: 14 }}>{notice}</div>}
      {error && <div className="form-error" style={{ marginBottom: 14 }}>{error}</div>}

      <div className="filter-bar">
        <div className="search-field">
          <Search />
          <input
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            onKeyDown={(e) => e.key === 'Enter' && load()}
            placeholder="Search by subject, student name, email, or message"
          />
        </div>
        <select value={category} onChange={(e) => setCategory(e.target.value)}>
          {CATEGORIES.map((cat) => (
            <option key={cat} value={cat}>{cat === 'ALL' ? 'All Categories' : cat}</option>
          ))}
        </select>
        <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
          <option value="ALL">All Statuses</option>
          <option value="NEW">NEW</option>
          <option value="IN_PROGRESS">IN_PROGRESS</option>
          <option value="RESOLVED">RESOLVED</option>
        </select>
        <select value={sort} onChange={(e) => setSort(e.target.value)}>
          <option value="newest">Newest First</option>
          <option value="oldest">Oldest First</option>
        </select>
        <button className="button outline" type="button" onClick={load}>Search</button>
      </div>

      <div className="table-card">
        <table>
          <thead>
            <tr>
              <th>Student</th>
              <th>Category</th>
              <th>Subject</th>
              <th>Rating</th>
              <th>Status</th>
              <th>Date</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan="7">Loading feedback...</td></tr>
            ) : items.length === 0 ? (
              <tr><td colSpan="7">No student feedback found.</td></tr>
            ) : (
              items.map((item) => (
                <tr key={item.id}>
                  <td>
                    <div style={{ display: 'flex', flexDirection: 'column' }}>
                      <strong>{item.studentName}</strong>
                      <small className="muted-note">{item.studentEmail}</small>
                    </div>
                  </td>
                  <td>{item.category}</td>
                  <td>{item.subject}</td>
                  <td>{item.rating ? `${item.rating}/5 ★` : '—'}</td>
                  <td><span className={statusClass(item.status)}>{item.status}</span></td>
                  <td>{item.createdAt ? new Date(item.createdAt).toLocaleDateString('en-IN') : '—'}</td>
                  <td>
                    <button className="button outline small" onClick={() => openItem(item)}>
                      <MessageSquare size={14} /> Open / Respond
                    </button>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {selected && (
        <div className="modal-backdrop" onClick={() => setSelected(null)}>
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <div className="modal-head">
              <div>
                <h2>{selected.subject}</h2>
                <small className="muted-note">
                  {selected.studentName} ({selected.studentEmail}) • {selected.category}
                  {selected.rating ? ` • ${selected.rating}/5 ★` : ''}
                </small>
              </div>
              <button className="modal-close-btn" type="button" onClick={() => setSelected(null)} aria-label="Close">
                <X size={16} />
              </button>
            </div>

            <div className="source-box" style={{ marginTop: 0, marginBottom: 16 }}>
              <h4>Student Message</h4>
              <p style={{ margin: '6px 0 0', lineHeight: 1.6 }}>{selected.message}</p>
            </div>

            <form className="admin-form" onSubmit={handleSave}>
              <label>
                Status
                <select value={nextStatus} onChange={(e) => setNextStatus(e.target.value)}>
                  <option value="NEW">NEW</option>
                  <option value="IN_PROGRESS">IN_PROGRESS</option>
                  <option value="RESOLVED">RESOLVED</option>
                </select>
              </label>

              <label style={{ marginTop: 12 }}>
                Admin Response (sent via email notification if provided)
                <textarea
                  rows="4"
                  value={adminResponse}
                  onChange={(e) => setAdminResponse(e.target.value)}
                  placeholder="Write a helpful response for the student..."
                />
              </label>

              <div className="action-row" style={{ marginTop: 16 }}>
                <button className="button primary" type="submit" disabled={saving}>
                  <MailCheck size={15} /> {saving ? 'Saving...' : 'Save Status & Send Response'}
                </button>
                <button className="button outline" type="button" onClick={() => setSelected(null)}>
                  Close
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </>
  )
}
