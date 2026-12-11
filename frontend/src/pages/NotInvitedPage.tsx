import { Link } from 'react-router'
import { AuthLayout, SignedInAs, StatusIcon, type SignedInUser } from '../components/AuthLayout.tsx'
import { buttonClasses } from '../components/button-styles.ts'

// From design/stitch/not-invited. Shown to a signed-in user with no
// membership (signed in without the invite link) or a rejected one.

type Props = { user: SignedInUser; onSignOut: () => void }

export default function NotInvitedPage({ user, onSignOut }: Props) {
  return (
    <AuthLayout>
      <div className="text-center">
        <StatusIcon name="person_off" tone="burgundy" />
        <h2 className="mb-4 font-headline-md text-headline-md text-on-surface">This account isn&rsquo;t on the guest list</h2>
        <p className="mb-6 font-body-md text-body-md text-on-surface-variant">
          You&rsquo;re signed in, but this Google account hasn&rsquo;t been invited. If you think this is a mistake,
          contact the couple, or sign in with the Google account they invited.
        </p>
        <SignedInAs name={user.name} email={user.email} />
        <button type="button" onClick={onSignOut} className={buttonClasses('google', 'md', 'mb-6 w-full rounded-lg')}>
          Use a different account
        </button>
        <div className="border-t border-outline-variant/30 pt-4">
          <Link to="/demo" className={buttonClasses('text')}>
            Explore the demo wedding instead →
          </Link>
        </div>
      </div>
    </AuthLayout>
  )
}
