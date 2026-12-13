import { Link, useSearchParams } from 'react-router'
import { GOOGLE_SIGN_IN_URL } from '../auth/me.ts'
import { AuthLayout } from '../components/AuthLayout.tsx'
import { buttonClasses } from '../components/button-styles.ts'
import { GoogleLogo } from '../components/GoogleLogo.tsx'
import { Icon } from '../components/Icon.tsx'
import { LogoMark } from '../components/Logo.tsx'

// From design/stitch/sign-in. "Continue with Google" is a full page load to
// Spring Security, not a React Router link. Spring sends people back here with
// ?error when sign-in fails or Google gives no verified email.

export default function SignInPage() {
  const [params] = useSearchParams()
  const failed = params.has('error')
  return (
    <AuthLayout preview>
      <LogoMark className="mb-6 size-10" />
      <h2 className="mb-2 font-headline-md text-headline-md text-on-surface">Sign in</h2>
      <p className="mb-8 font-body-md text-body-md text-on-surface-variant">
        Use your Google account to continue to the wedding.
      </p>

      {failed && (
        <div role="alert" className="mb-6 flex items-start gap-3 rounded-lg border border-error/30 bg-error-container/40 p-4">
          <Icon name="close" className="mt-0.5 size-5 text-error" />
          <p className="font-body-sm text-body-sm text-on-error-container">
            Sign-in didn&rsquo;t work. Please try again, using a Google account with a verified email.
          </p>
        </div>
      )}

      <a href={GOOGLE_SIGN_IN_URL} className={buttonClasses('google', 'lg', 'w-full gap-3')}>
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
