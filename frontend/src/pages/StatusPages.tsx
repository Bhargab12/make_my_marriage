import { Logo } from '../components/Logo.tsx'
import { buttonClasses } from '../components/button-styles.ts'

// Full-page states shown while GET /api/me is loading or when it fails.

export function LoadingPage() {
  return (
    <main className="flex min-h-screen items-center justify-center bg-surface-off-white" aria-busy="true">
      <div className="animate-pulse">
        <Logo withMark />
      </div>
    </main>
  )
}

export function ServerErrorPage({ onRetry }: { onRetry: () => void }) {
  return (
    <main className="mx-auto flex min-h-screen max-w-md flex-col items-center justify-center gap-6 px-6 text-center">
      <Logo />
      <h1 className="font-headline-md text-headline-md text-on-surface">We couldn&rsquo;t reach the server</h1>
      <p className="font-body-md text-body-md text-on-surface-variant">
        Please check your connection and try again. If the site has been quiet for a while, it can take up to a
        minute to wake up.
      </p>
      <button type="button" onClick={onRetry} className={buttonClasses('primary', 'lg')}>
        Try again
      </button>
    </main>
  )
}
