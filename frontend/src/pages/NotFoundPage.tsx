import { Link } from 'react-router'
import { buttonClasses } from '../components/button-styles.ts'
import { Logo } from '../components/Logo.tsx'

export default function NotFoundPage() {
  return (
    <main className="mx-auto flex min-h-screen max-w-md flex-col items-center justify-center gap-6 px-6 text-center">
      <Logo />
      <h1 className="font-headline-md text-headline-md text-on-surface">Page not found</h1>
      <p className="font-body-md text-body-md text-on-surface-variant">
        The page you were looking for doesn't exist or has moved.
      </p>
      <Link to="/" className={buttonClasses('primary', 'lg')}>
        Go to the home page
      </Link>
    </main>
  )
}
