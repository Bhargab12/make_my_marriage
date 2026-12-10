import { useEffect, useState } from 'react'

// Phase 0 placeholder: proves the React build, the dev proxy and the backend's
// connection to MongoDB all work. Replaced by the sign-in page in phase 1.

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
    <main className="page">
      <h1>Make My Marriage</h1>
      <p>
        Backend: <strong className={status === 'UP' ? 'ok' : 'bad'}>{status}</strong>
      </p>
    </main>
  )
}
