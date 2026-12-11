import type { ReactNode } from 'react'
import { Link } from 'react-router'
import { Avatar } from './ui.tsx'
import { Icon } from './Icon.tsx'
import type { IconName } from './icon-paths.ts'
import { Logo } from './Logo.tsx'

// The split layout shared by the sign-in, waiting, not-invited and invalid-link
// screens (design/stitch/sign-in and friends): a burgundy brand panel on the
// left, one white card on the right. PRD A1: these screens are seen by people
// who are not approved, so the preview card shows only the made-up demo wedding.

const promises: { icon: IconName; text: string }[] = [
  { icon: 'lock', text: 'Private by design: only approved guests can get in' },
  { icon: 'photo_library', text: 'Photos are shared only when the couple chooses' },
  { icon: 'verified_user', text: 'One secure sign-in with your Google account' },
]

type AuthLayoutProps = {
  /** Show the demo dashboard card at the bottom of the brand panel. */
  preview?: boolean
  children: ReactNode
}

export function AuthLayout({ preview = false, children }: AuthLayoutProps) {
  return (
    <main className="flex min-h-screen w-full flex-col lg:flex-row">
      <section className="relative flex w-full flex-col justify-between overflow-hidden bg-gradient-to-br from-primary-container via-primary-container to-primary p-8 text-on-primary md:p-12 lg:w-[55%] lg:p-16">
        <div className="gold-grid pointer-events-none absolute inset-0" />
        <div className="pointer-events-none absolute -top-32 -right-32 size-96 rounded-full border border-muted-gold/20" />
        <div className="pointer-events-none absolute top-1/2 -left-24 size-72 rounded-full border border-muted-gold/15" />

        <header className="relative z-10">
          <Link to="/" aria-label="Make My Marriage home">
            <Logo tone="light" withMark />
          </Link>
        </header>

        <div className="relative z-10 my-12 max-w-xl lg:my-auto">
          <h1 className="mb-8 font-display-lg text-display-lg text-on-primary">
            Welcome to your wedding, all in one place.
          </h1>
          <ul className="space-y-4">
            {promises.map((p) => (
              <li key={p.icon} className="flex items-start gap-3.5">
                <Icon name={p.icon} className="mt-0.5 size-5 text-muted-gold" />
                <span className="font-body-md text-body-md text-on-primary/90">{p.text}</span>
              </li>
            ))}
          </ul>
        </div>

        {preview ? <DemoPreviewCard /> : <div />}
      </section>

      <section className="flex w-full flex-col items-center justify-between bg-surface-off-white p-6 md:p-12 lg:min-h-screen lg:w-[45%]">
        <div className="hidden h-6 lg:block" />
        <div className="my-auto w-full max-w-[420px] rounded-xl border border-outline-variant/40 bg-surface-container-lowest p-8 shadow-sm md:p-10">
          {children}
        </div>
        <footer className="w-full max-w-[420px] pt-8 text-center">
          <Link
            to="/"
            className="font-label-sm text-label-sm text-on-surface-variant transition-colors hover:text-primary-container"
          >
            Back to home
          </Link>
        </footer>
      </section>
    </main>
  )
}

const previewEvents = [
  { name: 'Haldi', when: 'Fri, 10:30 AM', venue: 'Courtyard Lawn', icon: 'wb_sunny' },
  { name: 'Sangeet', when: 'Fri, 7:30 PM', venue: 'Grand Ballroom', icon: 'music_note' },
  { name: 'Wedding', when: 'Sat, 4:00 PM', venue: 'Main Mandap', icon: 'event', highlight: true },
] as const

function DemoPreviewCard() {
  return (
    <div className="relative z-10 mt-8 max-w-lg lg:mt-10" aria-hidden="true">
      <div className="rounded-xl border border-muted-gold/25 bg-surface-container-lowest p-5 text-on-surface shadow-2xl">
        <div className="mb-3.5 flex items-center justify-between border-b border-outline-variant/40 pb-3.5">
          <div>
            <p className="font-label-sm text-label-sm uppercase tracking-wider text-secondary">Demo wedding</p>
            <p className="font-headline-sm text-headline-sm text-primary-container">Rahul &amp; Ananya</p>
          </div>
          <span className="inline-flex items-center gap-1.5 rounded-full bg-primary-fixed/40 px-2.5 py-1 font-label-sm text-label-sm text-primary-container">
            <span className="size-1.5 rounded-full bg-primary-container" />
            Private
          </span>
        </div>
        <div className="grid grid-cols-3 gap-3">
          {previewEvents.map((e) => {
            const highlight = 'highlight' in e
            return (
              <div
                key={e.name}
                className={`rounded-lg border p-3 ${
                  highlight
                    ? 'border-primary-container/20 bg-primary-fixed/25'
                    : 'border-outline-variant/30 bg-surface-container-low'
                }`}
              >
                <div className="mb-1.5 flex items-center justify-between">
                  <span
                    className={`font-label-sm text-label-sm ${highlight ? 'text-primary-container' : 'text-on-surface-variant'}`}
                  >
                    {e.when}
                  </span>
                  <Icon name={e.icon} className={`size-4 ${highlight ? 'text-primary-container' : 'text-muted-gold'}`} />
                </div>
                <p className={`font-title-md text-title-md ${highlight ? 'text-primary-container' : 'text-on-surface'}`}>
                  {e.name}
                </p>
                <p className="mt-0.5 font-body-sm text-body-sm text-on-surface-variant">{e.venue}</p>
              </div>
            )
          })}
        </div>
      </div>
    </div>
  )
}

/** Round icon at the top of a status card (waiting, not invited, invalid link). */
export function StatusIcon({ name, tone }: { name: IconName; tone: 'gold' | 'burgundy' }) {
  return (
    <div
      className={`mx-auto mb-6 flex size-12 items-center justify-center rounded-full border ${
        tone === 'gold'
          ? 'border-muted-gold/30 bg-muted-gold/15 text-muted-gold'
          : 'border-primary-container/20 bg-primary-container/10 text-primary-container'
      }`}
    >
      <Icon name={name} className="size-6" />
    </div>
  )
}

/** "Priya Sharma · priya@gmail.com" pill showing who is signed in. */
export function SignedInAs({ name, email }: { name: string; email: string }) {
  return (
    <div className="mb-6 inline-flex max-w-full items-center gap-2.5 rounded-full border border-outline-variant/60 bg-surface-container-low px-4 py-2">
      <Avatar name={name} className="size-6" small />
      <span className="truncate font-body-sm text-body-sm text-on-surface">
        {name} · {email}
      </span>
    </div>
  )
}

/** The signed-in person, as the status screens need it. Filled from GET /api/me in step 6. */
export type SignedInUser = { name: string; email: string }
