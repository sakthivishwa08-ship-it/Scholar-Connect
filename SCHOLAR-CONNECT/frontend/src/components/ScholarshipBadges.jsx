import { ShieldCheck, ExternalLink, AlertTriangle } from 'lucide-react'
import { useTranslation } from 'react-i18next'

export function LiveStatusBadge({ status }) {
  const { t } = useTranslation()
  const normalized = status || 'VERIFICATION_REQUIRED'
  const cssClass = `live-pill status-${normalized.toLowerCase().replace(/_/g, '-')}`
  return <span className={cssClass}>{t(`scholarship.status.${normalized}`, normalized)}</span>
}

export function SourceOriginBadge({ providerType, officialDomain, sample, externallyDiscovered }) {
  const { t } = useTranslation()
  return (
    <div className="badge-group">
      {officialDomain || providerType === 'GOVERNMENT' || providerType === 'INSTITUTION' ? (
        <span className="origin-badge official">
          <ShieldCheck size={13} />
          {t('scholarship.officialSourceBadge')}
        </span>
      ) : providerType === 'THIRD_PARTY' ? (
        <span className="origin-badge third-party">
          <ExternalLink size={13} />
          {t('scholarship.thirdPartyBadge')}
        </span>
      ) : (
        <span className="origin-badge private">{t('scholarship.privateSourceBadge')}</span>
      )}
      {externallyDiscovered && <span className="origin-badge discovered">{t('scholarship.discoveredTag')}</span>}
      {sample && (
        <span className="origin-badge sample">
          <AlertTriangle size={12} />
          {t('scholarship.sampleTag')}
        </span>
      )}
    </div>
  )
}
