import { Link } from 'react-router'
import { AuthLayout, StatusIcon } from '../components/AuthLayout.tsx'
import { buttonClasses } from '../components/button-styles.ts'

// From design/stitch/invite-invalid. Shown when /join/{code} has a wrong or
// replaced invite code (API error INVITE_NOT_FOUND).

export default function InviteInvalidPage() {
  return (
    <AuthLayout>
      <div className="text-center">
        <StatusIcon name="link_off" tone="gold" />
        <h2 className="mb-4 font-headline-md text-headline-md text-on-surface">This invite link isn&rsquo;t valid</h2>
        <p className="mb-6 font-body-md text-body-md text-on-surface-variant">
          The link may be mistyped, or the couple may have replaced it with a new one. Ask the person who invited you
          for the current link.
        </p>
        <Link to="/" className={buttonClasses('primary', 'lg', 'mb-4 w-full')}>
          Back to home
        </Link>
        <p className="font-body-sm text-body-sm text-outline">
          Already a guest?{' '}
          <Link to="/sign-in" className="font-medium text-primary-container hover:underline">
            Sign in
          </Link>
          ; you don&rsquo;t need the link again.
        </p>
      </div>
    </AuthLayout>
  )
}
