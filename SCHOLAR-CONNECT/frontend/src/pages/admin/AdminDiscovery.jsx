import { useEffect, useState } from 'react'
import { CheckCircle2, ExternalLink, RefreshCw, Play, XCircle } from 'lucide-react'
import { useTranslation } from 'react-i18next'
import api from '../../services/api'
import { LiveStatusBadge } from '../../components/ScholarshipBadges'

export default function AdminDiscovery() {
  const { t } = useTranslation()
  const [sources, setSources] = useState([])
  const [queue, setQueue] = useState([])
  const [logs, setLogs] = useState([])
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState('')
  const [newSource, setNewSource] = useState({ name: '', sourceType: 'RSS', sourceUrl: '', officialWebsiteUrl: '', providerType: 'GOVERNMENT', active: true })
  const [verifyDates, setVerifyDates] = useState({})

  const fetchAll = async () => {
    const [sRes, qRes, lRes] = await Promise.all([
      api.get('/admin/discovery/sources'),
      api.get('/admin/discovery/verification-queue'),
      api.get('/admin/discovery/logs'),
    ])
    return {
      sources: sRes.data || [],
      queue: qRes.data || [],
      logs: lRes.data || [],
    }
  }

  const loadAll = async () => {
    try {
      const data = await fetchAll()
      setSources(data.sources)
      setQueue(data.queue)
      setLogs(data.logs)
    } catch {
      setMessage('Connect the Spring Boot backend to run live external discovery and verification.')
    }
  }

  useEffect(() => {
    let active = true
    fetchAll()
      .then((data) => {
        if (!active) return
        setSources(data.sources)
        setQueue(data.queue)
        setLogs(data.logs)
      })
      .catch(() => {
        if (active) setMessage('Connect the Spring Boot backend to run live external discovery and verification.')
      })
    return () => { active = false }
  }, [])

  const toggleSource = async (id) => {
    try {
      await api.patch(`/admin/discovery/sources/${id}/toggle`)
      await loadAll()
    } catch {
      setMessage('Unable to update source state.')
    }
  }

  const deleteSource = async (id) => {
    try {
      await api.delete(`/admin/discovery/sources/${id}`)
      await loadAll()
    } catch {
      setMessage('Unable to delete source.')
    }
  }

  const runDiscovery = async () => {
    setBusy(true)
    setMessage('')
    try {
      await api.post('/admin/discovery/run')
      await loadAll()
      setMessage('External discovery completed.')
    } catch {
      setMessage('Discovery request failed or backend is offline.')
    } finally {
      setBusy(false)
    }
  }

  const refreshStatuses = async () => {
    setBusy(true)
    try {
      const { data } = await api.post('/admin/discovery/refresh-statuses')
      await loadAll()
      setMessage(`Refreshed statuses (${data.statusesUpdated} updated).`)
    } catch {
      setMessage('Unable to refresh statuses.')
    } finally {
      setBusy(false)
    }
  }

  const addSource = async (e) => {
    e.preventDefault()
    try {
      await api.post('/admin/discovery/sources', newSource)
      setNewSource({ name: '', sourceType: 'RSS', sourceUrl: '', officialWebsiteUrl: '', providerType: 'GOVERNMENT', active: true })
      await loadAll()
    } catch (err) {
      setMessage(err.response?.data?.message || 'Failed to add source (check URL validity).')
    }
  }

  const verifyItem = async (id, status, publish) => {
    const dates = verifyDates[id] || {}
    try {
      await api.post(`/admin/discovery/verify/${id}`, {
        status,
        verifiedStartDate: dates.start || null,
        verifiedDeadline: dates.deadline || null,
        notes: dates.notes || 'Reviewed by administrator',
        publish,
      })
      await loadAll()
    } catch {
      setMessage('Verification update failed.')
    }
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h1>{t('admin.discoveryTitle')}</h1>
          <p>{t('admin.discoverySub')}</p>
        </div>
        <div className="action-row">
          <button className="button outline" onClick={refreshStatuses} disabled={busy}>
            <RefreshCw size={16} /> {t('admin.refreshStatusesBtn')}
          </button>
          <button className="button primary" onClick={runDiscovery} disabled={busy}>
            <Play size={16} /> {t('admin.runDiscoveryBtn')}
          </button>
        </div>
      </div>

      {message && <div className="info-banner" style={{ marginBottom: 14 }}>{message}</div>}

      <div className="dashboard-grid" style={{ marginBottom: 16 }}>
        <section className="panel">
          <div className="panel-title"><h2>{t('admin.verificationQueueTitle')} ({queue.length})</h2></div>
          {queue.length === 0 ? (
            <p className="muted-note">No externally discovered scholarships awaiting verification.</p>
          ) : (
            queue.map((item) => (
              <div className="queue-item" key={item.id}>
                <div className="queue-head">
                  <div>
                    <strong>{item.title}</strong>
                    <small>{item.providerName}</small>
                  </div>
                  <LiveStatusBadge status={item.liveStatus} />
                </div>
                <p>{item.description}</p>
                {item.officialWebsiteUrl && (
                  <a className="text-button" href={item.officialWebsiteUrl} target="_blank" rel="noopener noreferrer">
                    <ExternalLink size={14} /> {item.officialWebsiteUrl}
                  </a>
                )}
                <div className="form-grid" style={{ marginTop: 10 }}>
                  <label>
                    {t('scholarship.startDate')}
                    <input type="date" onChange={(e) => setVerifyDates((p) => ({ ...p, [item.id]: { ...p[item.id], start: e.target.value } }))} />
                  </label>
                  <label>
                    {t('scholarship.deadline')}
                    <input type="date" defaultValue={item.applicationDeadline || ''} onChange={(e) => setVerifyDates((p) => ({ ...p, [item.id]: { ...p[item.id], deadline: e.target.value } }))} />
                  </label>
                </div>
                <div className="action-row" style={{ marginTop: 10 }}>
                  <button className="button primary small" onClick={() => verifyItem(item.id, 'VERIFIED', true)}>
                    <CheckCircle2 size={15} /> {t('admin.approvePublishBtn')}
                  </button>
                  <button className="button outline small" onClick={() => verifyItem(item.id, 'REJECTED', false)}>
                    <XCircle size={15} /> {t('admin.rejectBtn')}
                  </button>
                </div>
              </div>
            ))
          )}
        </section>

        <section className="panel">
          <div className="panel-title"><h2>{t('admin.addSourceTitle')}</h2></div>
          <form className="admin-form" onSubmit={addSource}>
            <label>Source Name<input required value={newSource.name} onChange={(e) => setNewSource({ ...newSource, name: e.target.value })} placeholder="e.g. National Scholarship Portal" /></label>
            <label style={{ marginTop: 10 }}>
              Source Type
              <select value={newSource.sourceType} onChange={(e) => setNewSource({ ...newSource, sourceType: e.target.value })}>
                <option value="RSS">RSS / Atom Feed</option>
                <option value="HTML">Public HTML Portal</option>
                <option value="API">Public API</option>
              </select>
            </label>
            <label style={{ marginTop: 10 }}>Feed / Page URL<input required type="url" value={newSource.sourceUrl} onChange={(e) => setNewSource({ ...newSource, sourceUrl: e.target.value })} placeholder="https://..." /></label>
            <label style={{ marginTop: 10 }}>Official Provider URL<input type="url" value={newSource.officialWebsiteUrl} onChange={(e) => setNewSource({ ...newSource, officialWebsiteUrl: e.target.value })} placeholder="https://..." /></label>
            <label style={{ marginTop: 10 }}>
              Provider Type
              <select value={newSource.providerType} onChange={(e) => setNewSource({ ...newSource, providerType: e.target.value })}>
                <option value="GOVERNMENT">Government</option>
                <option value="INSTITUTION">Institution / University</option>
                <option value="PRIVATE">Private Provider</option>
                <option value="THIRD_PARTY">Third-Party Reference</option>
              </select>
            </label>
            <button className="button primary" type="submit" style={{ marginTop: 14 }}>{t('common.save')}</button>
          </form>
        </section>
      </div>

      <section className="table-card" style={{ marginBottom: 16 }}>
        <div className="panel-title" style={{ padding: 16 }}><h2>Configured External Sources ({sources.length})</h2></div>
        <table>
          <thead>
            <tr><th>Name</th><th>Type</th><th>URL</th><th>Active</th><th>Last Status</th><th>Last Retrieved</th><th>Actions</th></tr>
          </thead>
          <tbody>
            {sources.map((s) => (
              <tr key={s.id}>
                <td><strong>{s.name}</strong></td>
                <td>{s.sourceType}</td>
                <td><a className="text-button" href={s.sourceUrl} target="_blank" rel="noopener noreferrer">{s.sourceUrl}</a></td>
                <td>{s.active ? 'Active' : 'Paused'}</td>
                <td>{s.lastStatus || 'Pending'}</td>
                <td>{s.lastRetrievedAt ? new Date(s.lastRetrievedAt).toLocaleString() : '—'}</td>
                <td>
                  <div className="action-row">
                    <button className="button outline small" onClick={() => toggleSource(s.id)}>{s.active ? 'Pause' : 'Enable'}</button>
                    <button className="button outline small" onClick={() => deleteSource(s.id)}>Delete</button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      <section className="table-card">
        <div className="panel-title" style={{ padding: 16 }}><h2>{t('admin.discoveryLogsTitle')}</h2></div>
        <table>
          <thead>
            <tr><th>Source</th><th>Started</th><th>Status</th><th>Found</th><th>Created</th><th>Updated</th><th>Duplicates</th></tr>
          </thead>
          <tbody>
            {logs.map((l) => (
              <tr key={l.id}>
                <td><strong>{l.sourceName}</strong></td>
                <td>{new Date(l.startedAt).toLocaleString()}</td>
                <td>{l.status}</td>
                <td>{l.recordsFound}</td>
                <td>{l.recordsCreated}</td>
                <td>{l.recordsUpdated}</td>
                <td>{l.duplicatesSkipped}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>
    </>
  )
}
