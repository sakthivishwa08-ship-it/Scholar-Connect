import { Globe } from 'lucide-react'
import { useTranslation } from 'react-i18next'
import { SUPPORTED_LANGUAGES } from '../i18n'
import { useAuth } from '../context/AuthContext'

export default function LanguageSelector({ compact = false }) {
  const { i18n, t } = useTranslation()
  const { updateLanguagePreference } = useAuth()
  const current = (i18n.language || 'en').split('-')[0]

  const onChange = (e) => {
    updateLanguagePreference(e.target.value)
  }

  return (
    <label className={compact ? 'lang-select compact' : 'lang-select'} title={t('app.language')}>
      <Globe size={16} aria-hidden="true" />
      <select aria-label={t('app.language')} value={current} onChange={onChange}>
        {SUPPORTED_LANGUAGES.map((lang) => (
          <option key={lang.code} value={lang.code}>
            {lang.nativeLabel}
          </option>
        ))}
      </select>
    </label>
  )
}
