import { Link } from 'react-router'
import { AuthLayout } from '../components/AuthLayout.tsx'
import { buttonClasses } from '../components/button-styles.ts'
import { GoogleLogo } from '../components/GoogleLogo.tsx'
import { LogoMark } from '../components/Logo.tsx'

// From design/stitch/sign-in. Spring Security starts Google sign-in at this
// path; it is a full page load, not a React Router link.
const GOOGLE_SIGN_IN = '/oauth2/authorization/google'

export default function SignInPage() {
  return (
    <AuthLayout preview>
      <LogoMark className="mb-6 size-10" />
      <h2 className="mb-2 font-headline-md text-headline-md text-on-surface">Sign in</h2>
      <p className="mb-8 font-body-md text-body-md text-on-surface-variant">
        Use your Google account to continue to the wedding.
      </p>

      <a href={GOOGLE_SIGN_IN} className={buttonClasses('google', 'lg', 'w-full gap-3')}>
        <GoogleLogo className="size-5" />
        <span>Continue with Google</span>
      </a>

      <div className="flex items-center py-6">
        <div className="flex-grow border-t border-muted-gold/50" />
        <span className="mx-4 font-label-sm text-label-sm text-on-surface-variant">or</span>
        <div className="flex-grow border-t border-muted-gold/50" />
      </div>

      <div className="mb-6 text-center">
        <Link to="/demo" className={buttonClasses('text')}>
          Explore the demo wedding →
        </Link>
      </div>

      <div className="rounded-lg border border-outline-variant/30 bg-surface-container-low p-4">
        <p className="font-body-sm text-body-sm text-on-surface-variant">
          Invited as a guest? If the couple added your Google account to the guest list, just sign in. If you were
          sent an invite link, open it first, and the couple will approve your access.
        </p>
      </div>
    </AuthLayout>
  )
}
