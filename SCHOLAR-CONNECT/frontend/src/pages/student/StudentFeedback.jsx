import { useEffect, useState } from 'react'
import { MessageSquare, Star, Send, Clock, CheckCircle2 } from 'lucide-react'
import api from '../../services/api'

const CATEGORIES = [
  'Website Issue',
  'Scholarship Information',
  'Application Process',
  'Document Upload',
  'Email Notifications',
  'General Suggestion',
]

export default function StudentFeedback() {
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [category, setCategory] = useState(CATEGORIES[0])
  const [subject, setSubject] = useState('')
  const [message, setMessage] = useState('')
  const [rating, setRating] = useState(0)
  const [notice, setNotice] = useState('')
  const [error, setError] = useState('')

  const loadFeedback = () => {
    setLoading(true)
    api.get('/feedback')
      .then((res) => setItems(Array.isArray(res.data) ? res.data : []))
      .catch(() => setItems([]))
      .finally(() => setLoading(false))
  }

  useEffect(() => {
    loadFeedback()
  }, [])

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    setNotice('')
    if (!subject.trim() || !message.trim()) {
      setError('Please enter both a subject and your feedback message.')
      return
    }
    setSubmitting(true)
    try {
      await api.post('/feedback', {
        category,
        subject: subject.trim(),
        message: message.trim(),
        rating: rating > 0 ? rating : null,
      })
      setSubject('')
      setMessage('')
      setRating(0)
      setNotice('Thank you! Your feedback has been submitted to the Scholar Connect team.')
      loadFeedback()
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to submit feedback right now.')
    } finally {
      setSubmitting(false)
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
          <h1>Student Feedback</h1>
          <p>Share suggestions, report issues, and track responses from administrators.</p>
        </div>
      </div>

      <div className="dashboard-grid">
        <form className="panel admin-form" onSubmit={submit}>
          <div className="panel-title">
            <div>
              <h2>Submit Feedback</h2>
              <p>Saved directly to your Scholar Connect record for admin review.</p>
            </div>
            <MessageSquare size={18} />
          </div>

          {error && <div className="form-error">{error}</div>}
          {notice && <div className="form-success">{notice}</div>}

          <div className="form-grid" style={{ marginTop: 14 }}>
            <label>
              Feedback Category
              <select value={category} onChange={(e) => setCategory(e.target.value)}>
                {CATEGORIES.map((cat) => <option key={cat} value={cat}>{cat}</option>)}
              </select>
            </label>
            <label>
              Optional Rating (1–5)
              <div className="star-rating">
                {[1, 2, 3, 4, 5].map((value) => (
                  <button
                    key={value}
                    type="button"
                    className={`star-btn ${rating >= value ? 'active' : ''}`}
                    onClick={() => setRating(rating === value ? 0 : value)}
                    aria-label={`Rate ${value} star`}
                  >
                    <Star size={16} fill={rating >= value ? 'currentColor' : 'none'} />
                  </button>
                ))}
                {rating > 0 && <small className="muted-note">{rating}/5</small>}
              </div>
            </label>
            <label style={{ gridColumn: '1 / -1' }}>
              Subject
              <input
                value={subject}
                onChange={(e) => setSubject(e.target.value)}
                required
                maxLength={180}
                placeholder="Brief summary of your feedback"
              />
            </label>
            <label style={{ gridColumn: '1 / -1' }}>
              Feedback Message
              <textarea
                rows="4"
                value={message}
                onChange={(e) => setMessage(e.target.value)}
                required
                placeholder="Describe your suggestion or issue in detail..."
              />
            </label>
          </div>

          <button className="button primary" type="submit" disabled={submitting} style={{ marginTop: 16 }}>
            <Send size={15} /> {submitting ? 'Submitting...' : 'Submit Feedback'}
          </button>
        </form>

        <section className="panel">
          <div className="panel-title">
            <div>
              <h2>My Submitted Feedback</h2>
              <p>{items.length} total submission(s)</p>
            </div>
          </div>

          {loading ? (
            <p className="muted-note" style={{ marginTop: 14 }}>Loading your feedback history...</p>
          ) : items.length === 0 ? (
            <p className="muted-note" style={{ marginTop: 14 }}>You have not submitted any feedback yet.</p>
          ) : (
            <div style={{ marginTop: 12 }}>
              {items.map((item) => (
                <div className="queue-item" key={item.id}>
                  <div className="queue-head">
                    <div>
                      <strong>{item.subject}</strong>
                      <small>{item.category} • {new Date(item.createdAt).toLocaleDateString('en-IN')}{item.rating ? ` • ${item.rating}/5 ★` : ''}</small>
                    </div>
                    <span className={statusClass(item.status)}>{item.status}</span>
                  </div>
                  <p className="elig-line" style={{ marginTop: 8 }}>{item.message}</p>
                  {item.adminResponse ? (
                    <div className="info-banner" style={{ marginTop: 8 }}>
                      <CheckCircle2 size={15} />
                      <span><strong>Admin Response:</strong> {item.adminResponse}</span>
                    </div>
                  ) : (
                    <small className="muted-note" style={{ display: 'inline-flex', alignItems: 'center', gap: 5 }}>
                      <Clock size={12} /> Awaiting administrator review
                    </small>
                  )}
                </div>
              ))}
            </div>
          )}
        </section>
      </div>
    </>
  )
}
