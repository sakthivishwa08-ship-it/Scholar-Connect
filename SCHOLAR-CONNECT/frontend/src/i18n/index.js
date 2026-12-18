import i18n from 'i18next'
import LanguageDetector from 'i18next-browser-languagedetector'
import { initReactI18next } from 'react-i18next'

import en from './locales/en/translation.json'
import ta from './locales/ta/translation.json'
import hi from './locales/hi/translation.json'
import te from './locales/te/translation.json'
import ml from './locales/ml/translation.json'
import kn from './locales/kn/translation.json'

export const SUPPORTED_LANGUAGES = [
  { code: 'en', label: 'English', nativeLabel: 'English' },
  { code: 'ta', label: 'Tamil', nativeLabel: 'தமிழ்' },
  { code: 'hi', label: 'Hindi', nativeLabel: 'हिन्दी' },
  { code: 'te', label: 'Telugu', nativeLabel: 'తెలుగు' },
  { code: 'ml', label: 'Malayalam', nativeLabel: 'മലയാളം' },
  { code: 'kn', label: 'Kannada', nativeLabel: 'ಕನ್ನಡ' },
]

export const LANG_STORAGE_KEY = 'scholar-connect-lang'

i18n
  .use(LanguageDetector)
  .use(initReactI18next)
  .init({
    resources: {
      en: { translation: en },
      ta: { translation: ta },
      hi: { translation: hi },
      te: { translation: te },
      ml: { translation: ml },
      kn: { translation: kn },
    },
    fallbackLng: 'en',
    supportedLngs: ['en', 'ta', 'hi', 'te', 'ml', 'kn'],
    detection: {
      order: ['localStorage', 'navigator'],
      lookupLocalStorage: LANG_STORAGE_KEY,
      caches: ['localStorage'],
    },
    interpolation: {
      escapeValue: false,
    },
  })

i18n.on('languageChanged', (lng) => {
  const shortCode = (lng || 'en').split('-')[0]
  if (typeof document !== 'undefined') {
    document.documentElement.lang = shortCode
  }
  try {
    localStorage.setItem(LANG_STORAGE_KEY, shortCode)
  } catch {
    // Ignore storage errors in restricted environments
  }
})

export default i18n
