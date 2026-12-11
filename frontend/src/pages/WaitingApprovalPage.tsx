import { Link } from 'react-router'
import { AuthLayout, SignedInAs, StatusIcon, type SignedInUser } from '../components/AuthLayout.tsx'
import { buttonClasses } from '../components/button-styles.ts'

// From design/stitch/waiting-approval. Shown to a signed-in user whose
// membership is PENDING. PRD A1: no couple names or wedding details here.

type Props = { user: SignedInUser; onSignOut: () => void }

export default function WaitingApprovalPage({ user, onSignOut }: Props) {
  return (
    <AuthLayout preview>
      <div className="text-center">
        <StatusIcon name="hourglass_top" tone="gold" />
        <h2 className="mb-4 font-headline-md text-headline-md text-on-surface">Waiting for approval</h2>
        <p className="mb-6 font-body-md text-body-md text-on-surface-variant">
          Thanks for signing in, {user.name}. The couple will approve your access soon. You can close this page; you
          will get in the next time you visit.
        </p>
        <SignedInAs name={user.name} email={user.email} />
        <div className="mb-2">
          <Link to="/demo" className={buttonClasses('text')}>
            Explore the demo wedding while you wait →
          </Link>
        </div>
        <div className="mt-4 border-t border-outline-variant/30 pt-4">
          <button type="button" onClick={onSignOut} className={buttonClasses('text')}>
            Sign out
          </button>
        </div>
      </div>
    </AuthLayout>
  )
}
