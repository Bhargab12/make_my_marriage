import { useEffect, useState } from 'react'
import { Logo } from '../components/Logo.tsx'

// Phase 0 placeholder: proves the React build, the dev proxy and the backend's
// connection to MongoDB all work. Replaced by the landing page in the next step.

type Health = { status: string }

export default function HomePage() {
  const [status, setStatus] = useState('checking…')

  useEffect(() => {
    // Spring answers 503 with { status: "DOWN" } when MongoDB is unreachable.
    fetch('/actuator/health')
      .then((r) => r.json() as Promise<Health>)
      .then((h) => setStatus(h.status))
      .catch(() => setStatus('unreachable'))
  }, [])

  return (
    <main className="mx-auto max-w-5xl px-6 py-10">
      <Logo withMark />
      <p className="mt-6 font-body-md text-body-md text-on-surface-variant">
        Backend:{' '}
        <strong className={status === 'UP' ? 'text-tertiary-container' : 'text-error'}>{status}</strong>
      </p>
    </main>
  )
}
