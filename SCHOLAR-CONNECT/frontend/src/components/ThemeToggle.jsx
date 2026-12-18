import { Moon, Sun } from 'lucide-react'
import { useTheme } from '../context/ThemeContext'

export default function ThemeToggle({ compact = false }) {
  const { isDark, toggleTheme } = useTheme()
  const label = isDark ? 'Switch to Light Mode' : 'Switch to Dark Mode'

  return (
    <button
      type="button"
      className={`theme-toggle-btn ${compact ? 'compact' : ''}`}
      onClick={toggleTheme}
      aria-label={label}
      title={label}
    >
      {isDark ? <Sun size={16} /> : <Moon size={16} />}
      {!compact && <span>{isDark ? 'Light' : 'Dark'}</span>}
    </button>
  )
}
