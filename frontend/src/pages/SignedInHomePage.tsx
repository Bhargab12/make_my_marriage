import { Avatar, Badge, Card } from '../components/ui.tsx'
import { buttonClasses } from '../components/button-styles.ts'
import { Logo } from '../components/Logo.tsx'
import type { Me, Role } from '../auth/me.ts'

// Placeholder home for approved members until the couple dashboard and the
// guest home are built. Shows that sign-in and roles work.

const roleNames: Record<Role, string> = {
  ADMIN: 'Admin',
  COUPLE: 'Couple',
  PHOTOGRAPHER: 'Photographer',
  GUEST: 'Guest',
}

type Props = { me: Me; onSignOut: () => void }

export default function SignedInHomePage({ me, onSignOut }: Props) {
  const role = me.membership ? roleNames[me.membership.role] : ''
  return (
    <div className="min-h-screen bg-surface-off-white">
      <header className="border-b border-outline-variant/30 bg-surface-container-lowest">
        <div className="mx-auto flex max-w-[1200px] items-center justify-between px-12 py-4">
          <Logo withMark />
          <div className="flex items-center gap-4">
            <div className="flex items-center gap-2.5">
              <Avatar name={me.user.name} />
              <span className="font-label-lg text-label-lg text-on-surface">{me.user.name}</span>
            </div>
            <button type="button" onClick={onSignOut} className={buttonClasses('outline')}>
              Sign out
            </button>
          </div>
        </div>
      </header>
      <main className="mx-auto max-w-[1200px] px-12 py-16">
        <Card className="max-w-2xl p-10">
          <div className="mb-4">
            <Badge dot>{role}</Badge>
          </div>
          <h1 className="mb-3 font-headline-lg text-headline-lg text-on-surface">Welcome, {me.user.name}</h1>
          <p className="font-body-lg text-body-lg text-on-surface-variant">
            You&rsquo;re signed in as {me.user.email}. The {role === 'Guest' ? 'guest home' : 'wedding dashboard'}{' '}
            is the next page to be built; it will appear here.
          </p>
        </Card>
      </main>
    </div>
  )
}
