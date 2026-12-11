import type { ReactNode } from 'react'
import { Link } from 'react-router'
import { buttonClasses } from '../components/button-styles.ts'
import { Icon } from '../components/Icon.tsx'
import type { IconName } from '../components/icon-paths.ts'
import { Logo } from '../components/Logo.tsx'

// The landing page for signed-out visitors, from design/stitch/landing.
// PRD A1: no real wedding details here. Every name, date and number on this
// page is the made-up demo wedding ("Rahul's marriage").

const SIGN_IN = '/sign-in'
const YEAR = new Date().getFullYear()
const DEMO = '/demo'

const navLinks = [
  { href: '#features', label: 'Features' },
  { href: '#how-it-works', label: 'How it works' },
  { href: '#privacy', label: 'Privacy' },
  { href: '#demo', label: 'Demo' },
]

const steps: { icon: IconName; title: string; text: string }[] = [
  {
    icon: 'edit_calendar',
    title: 'Set up the wedding',
    text: 'The admin fills in the haldi, sangeet, wedding and reception with dates, times and venues, and adds the guest list.',
  },
  {
    icon: 'link',
    title: 'Share your invite link',
    text: 'Guests on the list get in as soon as they sign in with Google. Anyone else who opens the link waits for your approval.',
  },
  {
    icon: 'celebration',
    title: 'Celebrate together',
    text: 'Guests reply for each event, watch the live stream, share their photos and leave wishes in the guestbook.',
  },
]

type Feature = { icon: IconName; title: string; text: string }

const topFeatures: Feature[] = [
  {
    icon: 'event',
    title: 'Events',
    text: 'Haldi, sangeet, wedding and reception, each with its date, time, venue and map link. Guests see only the events they are invited to.',
  },
  {
    icon: 'how_to_reg',
    title: 'RSVP and guest counts',
    text: 'Guests reply yes or no for each event and say how many are coming. See who is attending and who has not replied yet.',
  },
  {
    icon: 'photo_library',
    title: 'Private photo gallery',
    text: 'Guests and the photographer upload photos tagged by event. Guests see the gallery only once the couple shares it.',
  },
]

const moreFeatures: Feature[] = [
  {
    icon: 'videocam',
    title: 'Live stream',
    text: 'Add a YouTube link for each event so loved ones who cannot travel can still watch.',
  },
  {
    icon: 'account_balance_wallet',
    title: 'Expenses by event',
    text: 'Log what each event costs, paid or unpaid, with a total for each event and for the whole wedding.',
  },
  {
    icon: 'checklist',
    title: 'Planning checklist',
    text: 'A to-do list with due dates, started with common wedding tasks, so nothing slips before the big day.',
  },
  {
    icon: 'menu_book',
    title: 'Guestbook',
    text: 'A lasting space for guests to leave wishes and blessings for the couple.',
  },
]

const roles: Feature[] = [
  {
    icon: 'favorite',
    title: 'The couple',
    text: 'See everything, from RSVPs to expenses, and decide when guests can see the photos.',
  },
  {
    icon: 'admin_panel_settings',
    title: 'The admin',
    text: 'Sets up the events, manages the guest list, approves guests and keeps the planning checklist.',
  },
  {
    icon: 'photo_camera',
    title: 'The photographer',
    text: 'Uploads photos straight into the wedding gallery, tagged by event.',
  },
  {
    icon: 'group',
    title: 'Your guests',
    text: 'Reply in seconds, see event details, watch the live stream, share photos and sign the guestbook.',
  },
]

const promises: Feature[] = [
  {
    icon: 'passkey',
    title: 'Google sign-in only',
    text: 'No passwords to forget or share. The site keeps only your name, email and profile picture from Google.',
  },
  {
    icon: 'gpp_good',
    title: 'Guests are approved before they get in',
    text: 'A forwarded invite link opens nothing on its own: anyone not on the guest list waits for approval.',
  },
  {
    icon: 'visibility_off',
    title: 'Photos are shared only when the couple chooses',
    text: 'Guests see the gallery after the couple presses Share, and the couple can unshare it at any time.',
  },
  {
    icon: 'lock',
    title: 'Nothing is public',
    text: 'Events, guests, photos and expenses need a sign-in. Only the live stream has a public page, showing just the video.',
  },
]

// Draft answers, written from the PRD.
const faqs: { q: string; a: string }[] = [
  {
    q: 'Who is this site for?',
    a: 'It runs one wedding: the couple, the admin who manages it, the photographer and the invited guests. Anyone else can explore the demo wedding.',
  },
  {
    q: 'How do guests join?',
    a: 'Guests added to the list by their Google email get straight in when they sign in. You can also send the invite link: anyone not on the list who opens it waits until the admin or the couple approves them.',
  },
  {
    q: 'Who can see our photos?',
    a: 'Until the couple presses Share, only the admin, the couple and the photographer can see the gallery. After that, approved guests can view and download photos. The couple can unshare the gallery at any time.',
  },
  {
    q: 'Can we add a photographer?',
    a: 'Yes. The admin gives your photographer a role using their Google email. They can upload as many photos as they need, tagged by event, and cannot see the guest list or expenses.',
  },
  {
    q: 'Can family who are not invited watch the wedding?',
    a: 'Yes. The live stream has one public page that needs no sign-in. It shows only the video and the event name, and nothing else about the wedding.',
  },
  {
    q: 'What does the demo show?',
    a: "A complete sample wedding, Rahul's marriage, with events, guests, RSVPs, photos, expenses and a checklist. Sign in with any Google account and switch roles to see what each person sees. Nothing you change is saved.",
  },
]

export default function LandingPage() {
  return (
    <div className="min-h-screen bg-surface-off-white">
      <Header />
      <main>
        <Hero />
        <HowItWorks />
        <Features />
        <Roles />
        <Privacy />
        <DemoCallout />
        <Faq />
      </main>
      <Footer />
    </div>
  )
}

function Container({ id, className = '', children }: { id?: string; className?: string; children: ReactNode }) {
  return (
    <section id={id} className={`mx-auto max-w-[1200px] scroll-mt-20 px-6 md:px-12 ${className}`}>
      {children}
    </section>
  )
}

function SectionIntro({ eyebrow, title, text }: { eyebrow: string; title: string; text?: string }) {
  return (
    <div className="mb-14 max-w-2xl">
      <p className="mb-3 font-label-sm text-label-sm uppercase tracking-widest text-secondary">{eyebrow}</p>
      <h2 className="font-headline-lg text-headline-lg text-on-surface">{title}</h2>
      {text && <p className="mt-4 font-body-lg text-body-lg text-on-surface-variant">{text}</p>}
    </div>
  )
}

function Header() {
  return (
    <header className="sticky top-0 z-50 w-full bg-surface-off-white/90 shadow-sm backdrop-blur-md">
      <div className="mx-auto flex w-full max-w-[1200px] items-center justify-between px-6 py-4 md:px-12">
        <a href="#top" aria-label="Make My Marriage, back to top">
          <Logo />
        </a>
        <nav className="hidden items-center gap-8 md:flex" aria-label="Sections">
          {navLinks.map((l) => (
            <a
              key={l.href}
              href={l.href}
              className="font-label-lg text-label-lg text-on-surface-variant transition-colors duration-200 hover:text-primary"
            >
              {l.label}
            </a>
          ))}
        </nav>
        <Link to={SIGN_IN} className={buttonClasses('primary', 'md', 'ambient-shadow-sm px-5')}>
          Sign in
        </Link>
      </div>
    </header>
  )
}

function Hero() {
  return (
    <Container id="top" className="pt-16 pb-24">
      <div className="grid grid-cols-1 items-center gap-12 lg:grid-cols-12">
        <div className="flex flex-col items-start lg:col-span-5">
          <div className="mb-6 inline-flex items-center gap-2 rounded-full bg-primary-fixed/40 px-3 py-1 font-label-sm text-label-sm text-on-primary-fixed-variant">
            <span className="size-1.5 rounded-full bg-primary-container" />
            <span>Private wedding website</span>
          </div>
          <h1 className="mb-6 font-display-lg text-display-lg text-on-surface">
            Every moment of your wedding, in one place.
          </h1>
          <p className="mb-10 max-w-md font-body-lg text-body-lg text-on-surface-variant">
            Plan your events, welcome your guests and share your memories, privately, together.
          </p>
          <div className="flex flex-wrap items-center gap-4">
            <Link to={SIGN_IN} className={buttonClasses('primary', 'lg', 'ambient-shadow-sm')}>
              Sign in
            </Link>
            <Link to={DEMO} className={buttonClasses('outline', 'lg')}>
              See a demo wedding
            </Link>
          </div>
        </div>
        <div className="lg:col-span-7">
          <HeroMockup />
        </div>
      </div>
    </Container>
  )
}

const mockEvents: { icon: IconName; name: string; when: string; going: number; highlight?: boolean }[] = [
  { icon: 'wb_sunny', name: 'Haldi', when: 'Fri, 12 Feb · 10:30 AM', going: 46 },
  { icon: 'music_note', name: 'Sangeet', when: 'Fri, 12 Feb · 7:30 PM', going: 72 },
  { icon: 'diversity_1', name: 'Wedding', when: 'Sat, 13 Feb · 4:00 PM', going: 96, highlight: true },
  { icon: 'celebration', name: 'Reception', when: 'Sun, 14 Feb · 8:00 PM', going: 88 },
]

/** A picture of the dashboard, filled with demo data. Decorative. */
function HeroMockup() {
  return (
    <div
      aria-hidden="true"
      className="ambient-shadow rounded-xl border border-outline-variant/40 bg-surface-container-lowest p-6 md:p-8"
    >
      <div className="mb-6 flex items-center justify-between border-b border-secondary/20 pb-5">
        <div className="flex items-center gap-3">
          <div className="flex size-9 items-center justify-center rounded-lg bg-primary-container font-label-lg text-label-lg text-on-primary">
            R&amp;A
          </div>
          <div>
            <div className="font-title-md text-title-md text-on-surface">Rahul &amp; Ananya</div>
            <div className="font-label-sm text-label-sm text-on-surface-variant">12–14 February 2027 · Udaipur</div>
          </div>
        </div>
        <span className="rounded-full bg-primary-fixed/50 px-3 py-1 font-label-sm text-label-sm text-on-primary-fixed-variant">
          Private
        </span>
      </div>

      <div className="grid grid-cols-1 gap-6 md:grid-cols-12">
        <div className="rounded-xl bg-surface-container-low p-5 md:col-span-7">
          <div className="mb-4 flex items-center justify-between">
            <span className="font-label-lg text-label-lg text-on-surface">Events</span>
            <span className="font-label-sm text-label-sm text-secondary">4 events</span>
          </div>
          <div className="space-y-3">
            {mockEvents.map((e) => (
              <div
                key={e.name}
                className={`ambient-shadow-sm flex items-center justify-between rounded-lg bg-surface-container-lowest p-3.5 ${
                  e.highlight ? 'border-l-2 border-primary-container' : ''
                }`}
              >
                <div className="flex items-center gap-3">
                  <Icon name={e.icon} className="size-5 text-secondary" />
                  <div>
                    <div className="font-label-lg text-label-lg text-on-surface">{e.name}</div>
                    <div className="font-body-sm text-body-sm text-on-surface-variant">{e.when}</div>
                  </div>
                </div>
                <span className="font-label-sm text-label-sm text-primary">{e.going} going</span>
              </div>
            ))}
          </div>
        </div>

        <div className="flex flex-col gap-6 md:col-span-5">
          <div className="rounded-xl bg-surface-container-low p-5">
            <div className="mb-4 font-label-lg text-label-lg text-on-surface">RSVPs</div>
            <div className="grid grid-cols-2 gap-3">
              <div className="ambient-shadow-sm rounded-lg bg-surface-container-lowest p-3">
                <div className="font-headline-md text-headline-md text-primary">34</div>
                <div className="font-label-sm text-label-sm text-on-surface-variant">Replied</div>
              </div>
              <div className="ambient-shadow-sm rounded-lg bg-surface-container-lowest p-3">
                <div className="font-headline-md text-headline-md text-secondary">6</div>
                <div className="font-label-sm text-label-sm text-on-surface-variant">No reply yet</div>
              </div>
            </div>
          </div>
          <div className="flex-1 rounded-xl bg-surface-container-low p-5">
            <div className="mb-3 flex items-center justify-between">
              <span className="font-label-lg text-label-lg text-on-surface">Photo gallery</span>
              <Icon name="lock" className="size-[18px] text-secondary" />
            </div>
            <div className="grid grid-cols-2 gap-2.5">
              {(['photo_camera', 'photo_library', 'favorite'] as const).map((name) => (
                <div key={name} className="flex aspect-square items-center justify-center rounded-lg bg-surface-container-high">
                  <Icon name={name} className="size-6 text-secondary/70" />
                </div>
              ))}
              <div className="flex aspect-square items-center justify-center rounded-lg bg-primary-fixed/40">
                <span className="font-label-sm text-label-sm font-semibold text-primary">+17</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

function HowItWorks() {
  return (
    <Container id="how-it-works" className="border-t border-secondary/20 py-20">
      <SectionIntro eyebrow="Simple by design" title="How it works" />
      <div className="grid grid-cols-1 gap-8 md:grid-cols-3">
        {steps.map((s, i) => (
          <div key={s.title} className="ambient-shadow rounded-xl bg-surface-container-lowest p-8">
            <div className="mb-6 flex size-12 items-center justify-center rounded-lg bg-surface-container-low">
              <Icon name={s.icon} className="size-6 text-secondary" />
            </div>
            <div className="mb-2 font-label-sm text-label-sm text-secondary">Step {String(i + 1).padStart(2, '0')}</div>
            <h3 className="mb-3 font-headline-sm text-headline-sm text-on-surface">{s.title}</h3>
            <p className="font-body-md text-body-md text-on-surface-variant">{s.text}</p>
          </div>
        ))}
      </div>
    </Container>
  )
}

function FeatureCard({ feature }: { feature: Feature }) {
  return (
    <div className="ambient-shadow rounded-xl bg-surface-container-lowest p-7">
      <Icon name={feature.icon} className="mb-5 size-6 text-secondary" />
      <h3 className="mb-2 font-title-md text-title-md text-on-surface">{feature.title}</h3>
      <p className="font-body-md text-body-md text-on-surface-variant">{feature.text}</p>
    </div>
  )
}

function Features() {
  return (
    <Container id="features" className="border-t border-secondary/20 py-20">
      <SectionIntro
        eyebrow="Everything you need"
        title="Designed for calm, organised celebrations"
        text="Seven focused tools that replace scattered spreadsheets, group chats and shared drives."
      />
      <div className="mb-6 grid grid-cols-1 gap-6 md:grid-cols-3">
        {topFeatures.map((f) => (
          <FeatureCard key={f.title} feature={f} />
        ))}
      </div>
      <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-4">
        {moreFeatures.map((f) => (
          <FeatureCard key={f.title} feature={f} />
        ))}
      </div>
    </Container>
  )
}

function Roles() {
  return (
    <Container className="border-t border-secondary/20 py-20">
      <SectionIntro eyebrow="Clear roles" title="Built for everyone" />
      <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-4">
        {roles.map((r) => (
          <div
            key={r.title}
            className="ambient-shadow rounded-xl border border-outline-variant/30 bg-surface-container-lowest p-7"
          >
            <div className="mb-5 flex size-10 items-center justify-center rounded-lg bg-primary-fixed/40 text-primary">
              <Icon name={r.icon} className="size-5" />
            </div>
            <h3 className="mb-2 font-headline-sm text-headline-sm text-on-surface">{r.title}</h3>
            <p className="font-body-md text-body-md text-on-surface-variant">{r.text}</p>
          </div>
        ))}
      </div>
    </Container>
  )
}

function Privacy() {
  return (
    <Container id="privacy" className="py-12">
      <div className="ambient-shadow rounded-xl bg-primary-container p-10 text-on-primary md:p-14">
        <div className="grid grid-cols-1 items-center gap-10 lg:grid-cols-12">
          <div className="lg:col-span-5">
            <div className="mb-5 inline-flex items-center gap-2 rounded-full bg-on-primary/10 px-3 py-1 font-label-sm text-label-sm text-on-primary-container">
              <Icon name="verified_user" className="size-3.5" />
              <span>Privacy first</span>
            </div>
            <h2 className="mb-4 font-headline-lg text-headline-lg text-on-primary">Your wedding is not social media.</h2>
            <p className="font-body-lg text-body-lg text-on-primary-container">
              Built to keep your celebration among the people you invite.
            </p>
          </div>
          <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:col-span-7">
            {promises.map((p) => (
              <div key={p.title} className="rounded-xl border border-on-primary/15 bg-on-primary/5 p-6">
                <Icon name={p.icon} className="mb-3 size-6 text-secondary-fixed" />
                <h3 className="mb-1 font-title-md text-title-md text-on-primary">{p.title}</h3>
                <p className="font-body-sm text-body-sm text-on-primary-container">{p.text}</p>
              </div>
            ))}
          </div>
        </div>
      </div>
    </Container>
  )
}

function DemoCallout() {
  const stats = [
    { label: 'Events', value: 4, tone: 'text-on-surface' },
    { label: 'Guests', value: 40, tone: 'text-primary' },
    { label: 'Photos', value: 20, tone: 'text-secondary' },
  ]
  return (
    <Container id="demo" className="py-20">
      <div className="ambient-shadow grid grid-cols-1 items-center gap-10 rounded-xl border border-outline-variant/40 bg-surface-container-lowest p-8 md:p-12 lg:grid-cols-12">
        <div className="lg:col-span-6">
          <p className="mb-3 font-label-sm text-label-sm uppercase tracking-widest text-secondary">Try it yourself</p>
          <h2 className="mb-4 font-headline-lg text-headline-lg text-on-surface">See Rahul&rsquo;s marriage</h2>
          <p className="mb-8 font-body-lg text-body-lg text-on-surface-variant">
            Walk through a complete sample wedding with events, RSVPs, photos and expenses, and switch roles to see what
            the couple, the admin, the photographer and a guest each see.
          </p>
          <Link to={DEMO} className={buttonClasses('primary', 'lg', 'ambient-shadow-sm')}>
            <span>Explore the demo</span>
            <Icon name="arrow_forward" className="size-[18px]" />
          </Link>
        </div>
        <div className="lg:col-span-6" aria-hidden="true">
          <div className="rounded-xl border border-outline-variant/30 bg-surface-container-low p-5">
            <div className="mb-4 flex items-center justify-between">
              <div className="flex items-center gap-2.5">
                <span className="size-2.5 rounded-full bg-primary-container" />
                <span className="font-label-lg text-label-lg text-on-surface">Demo dashboard</span>
              </div>
              <span className="font-label-sm text-label-sm text-secondary">Read-only</span>
            </div>
            <div className="mb-4 grid grid-cols-3 gap-3">
              {stats.map((s) => (
                <div key={s.label} className="ambient-shadow-sm rounded-lg bg-surface-container-lowest p-3.5">
                  <div className="mb-1 font-label-sm text-label-sm text-on-surface-variant">{s.label}</div>
                  <div className={`font-headline-sm text-headline-sm ${s.tone}`}>{s.value}</div>
                </div>
              ))}
            </div>
            <div className="ambient-shadow-sm flex items-center justify-between rounded-lg bg-surface-container-lowest p-4">
              <div className="flex items-center gap-3">
                <Icon name="auto_stories" className="size-6 text-secondary" />
                <div>
                  <div className="font-label-lg text-label-lg text-on-surface">Sangeet photos</div>
                  <div className="font-body-sm text-body-sm text-on-surface-variant">Shared with approved guests</div>
                </div>
              </div>
              <span className="rounded-full bg-primary-fixed/50 px-2.5 py-1 font-label-sm text-label-sm text-on-primary-fixed-variant">
                View
              </span>
            </div>
          </div>
        </div>
      </div>
    </Container>
  )
}

function Faq() {
  return (
    <Container className="border-t border-secondary/20 py-20">
      <div className="grid grid-cols-1 gap-12 lg:grid-cols-12">
        <div className="lg:col-span-4">
          <p className="mb-3 font-label-sm text-label-sm uppercase tracking-widest text-secondary">Questions</p>
          <h2 className="mb-4 font-headline-lg text-headline-lg text-on-surface">Frequently asked</h2>
          <p className="font-body-md text-body-md text-on-surface-variant">
            How the site works for the couple, the people helping them and their guests.
          </p>
        </div>
        <div className="space-y-4 lg:col-span-8">
          {faqs.map((f) => (
            <details
              key={f.q}
              className="group ambient-shadow-sm overflow-hidden rounded-xl border border-outline-variant/30 bg-surface-container-lowest"
            >
              <summary className="flex cursor-pointer list-none items-center justify-between gap-4 p-6 transition-colors hover:bg-surface-container-low/50 [&::-webkit-details-marker]:hidden">
                <span className="font-title-md text-title-md text-on-surface">{f.q}</span>
                <Icon name="add" className="size-6 text-secondary group-open:hidden" />
                <Icon name="remove" className="hidden size-6 text-secondary group-open:block" />
              </summary>
              <p className="px-6 pb-6 font-body-md text-body-md text-on-surface-variant">{f.a}</p>
            </details>
          ))}
        </div>
      </div>
    </Container>
  )
}

function Footer() {
  return (
    <footer className="border-t border-outline-variant/30 bg-surface-container-low">
      <div className="mx-auto flex w-full max-w-[1200px] flex-col items-center justify-between gap-6 px-6 py-10 md:flex-row md:px-12">
        <div className="flex flex-col items-center gap-1 md:items-start">
          <Logo />
          <p className="font-body-sm text-body-sm text-on-surface-variant">The calm behind your celebration.</p>
        </div>
        <nav className="flex flex-wrap items-center justify-center gap-8" aria-label="Footer">
          {navLinks.map((l) => (
            <a
              key={l.href}
              href={l.href}
              className="font-body-sm text-body-sm text-on-surface-variant transition-colors duration-200 hover:text-primary"
            >
              {l.label}
            </a>
          ))}
        </nav>
        <p className="font-body-sm text-body-sm text-on-surface-variant">
          © {YEAR} Make My Marriage
        </p>
      </div>
    </footer>
  )
}
