import { useParams } from 'react-router'
import InviteInvalidPage from '../InviteInvalidPage.tsx'
import NotFoundPage from '../NotFoundPage.tsx'
import NotInvitedPage from '../NotInvitedPage.tsx'
import WaitingApprovalPage from '../WaitingApprovalPage.tsx'

// Development only: shows the status screens with a sample user until step 6
// routes to them from GET /api/me. Open /dev/screens/waiting, /not-invited or
// /invite-invalid.

const sample = { name: 'Priya Sharma', email: 'priya.sharma@gmail.com' }
const noop = () => {}

export default function StatusScreensPage() {
  const { name } = useParams()
  switch (name) {
    case 'waiting':
      return <WaitingApprovalPage user={sample} onSignOut={noop} />
    case 'not-invited':
      return <NotInvitedPage user={sample} onSignOut={noop} />
    case 'invite-invalid':
      return <InviteInvalidPage />
    default:
      return <NotFoundPage />
  }
}
