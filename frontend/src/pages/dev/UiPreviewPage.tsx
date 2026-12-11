import { Button } from '../../components/Button.tsx'
import { buttonClasses } from '../../components/button-styles.ts'
import { GoogleLogo } from '../../components/GoogleLogo.tsx'
import { Icon } from '../../components/Icon.tsx'
import { iconPaths, type IconName } from '../../components/icon-paths.ts'
import { Logo, LogoMark } from '../../components/Logo.tsx'
import { Avatar, Badge, Card, Eyebrow, SectionHeading } from '../../components/ui.tsx'

// Development only (/dev/ui): every shared piece on one page, for checking
// against the Stitch designs. Not part of the production build.

const swatches = [
  'primary', 'primary-container', 'muted-gold', 'secondary', 'secondary-container',
  'surface-off-white', 'surface-container-low', 'surface-container', 'outline-variant', 'on-surface',
  'on-surface-variant', 'primary-fixed',
]

const type = [
  ['font-display-lg text-display-lg', 'Display large'],
  ['font-headline-lg text-headline-lg', 'Headline large'],
  ['font-headline-md text-headline-md', 'Headline medium'],
  ['font-headline-sm text-headline-sm', 'Headline small'],
  ['font-title-md text-title-md', 'Title medium (Inter)'],
  ['font-body-lg text-body-lg', 'Body large — Plan your events, welcome your guests.'],
  ['font-body-md text-body-md', 'Body medium — Use your Google account to continue.'],
  ['font-body-sm text-body-sm text-on-surface-variant', 'Body small — 142 photos · 3 uploaders'],
  ['font-label-lg text-label-lg', 'Label large'],
  ['font-label-sm text-label-sm uppercase tracking-wider text-secondary', 'Label small eyebrow'],
]

export default function UiPreviewPage() {
  return (
    <main className="mx-auto max-w-5xl space-y-12 px-6 py-10">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <Logo withMark />
        <Badge dot>Dev preview</Badge>
      </div>

      <section className="space-y-4">
        <SectionHeading eyebrow="Design tokens" title="Colours" />
        <div className="grid grid-cols-2 gap-3 sm:grid-cols-4 lg:grid-cols-6">
          {swatches.map((name) => (
            <div key={name} className="space-y-1">
              <div className="h-14 rounded-lg border border-outline-variant/40" style={{ background: `var(--color-${name})` }} />
              <p className="font-body-sm text-body-sm text-on-surface-variant">{name}</p>
            </div>
          ))}
        </div>
      </section>

      <section className="space-y-4">
        <SectionHeading eyebrow="Playfair Display + Inter" title="Type" />
        {type.map(([cls, text]) => (
          <p key={cls} className={cls}>
            {text}
          </p>
        ))}
      </section>

      <section className="space-y-4">
        <SectionHeading eyebrow="Actions" title="Buttons" />
        <div className="flex flex-wrap items-center gap-3">
          <Button>Primary</Button>
          <Button size="lg">Primary large</Button>
          <Button variant="outline">See a demo wedding</Button>
          <Button variant="google" size="lg" className="w-72">
            <GoogleLogo />
            Continue with Google
          </Button>
          <Button variant="text">Explore the demo →</Button>
          <a href="#buttons" className={buttonClasses('primary', 'md')}>
            <Icon name="content_copy" className="size-4" /> Link styled as button
          </a>
          <Button disabled>Disabled</Button>
        </div>
      </section>

      <section className="space-y-4">
        <SectionHeading eyebrow="Containers" title="Cards, badges, avatars" />
        <div className="grid gap-4 md:grid-cols-2">
          <Card className="p-6">
            <Eyebrow>Wedding dashboard</Eyebrow>
            <h3 className="font-headline-sm text-headline-sm text-primary-container">Rahul &amp; Anjali</h3>
            <p className="mt-2 font-body-md text-body-md text-on-surface-variant">A white card with a thin border.</p>
            <div className="mt-4 flex flex-wrap gap-2">
              <Badge dot>Private Space</Badge>
              <Badge tone="gold">Reply needed</Badge>
              <Badge tone="neutral">Not shared yet</Badge>
            </div>
          </Card>
          <div className="relative overflow-hidden rounded-xl bg-gradient-to-br from-primary-container to-primary p-6 text-on-primary">
            <div className="gold-grid pointer-events-none absolute inset-0" />
            <div className="relative space-y-3">
              <Logo tone="light" withMark />
              <p className="font-headline-md text-headline-md">68 days to go</p>
              <div className="flex items-center gap-2">
                <Avatar name="Priya Sharma" />
                <Avatar name="Meera" className="size-10 bg-secondary-container text-on-secondary-container" />
                <LogoMark tone="light" className="size-8" />
              </div>
            </div>
          </div>
        </div>
      </section>

      <section className="space-y-4">
        <SectionHeading eyebrow="Material Symbols, outlined 300" title={`Icons (${Object.keys(iconPaths).length})`} />
        <div className="grid grid-cols-3 gap-3 sm:grid-cols-6">
          {(Object.keys(iconPaths) as IconName[]).map((name) => (
            <div key={name} className="flex flex-col items-center gap-1 rounded-lg p-2 text-primary-container">
              <Icon name={name} className="size-6" />
              <span className="text-center font-body-sm text-[11px] text-on-surface-variant">{name}</span>
            </div>
          ))}
        </div>
      </section>
    </main>
  )
}
