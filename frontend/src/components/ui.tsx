import type { HTMLAttributes, ReactNode } from 'react'

/** White card with a thin border and soft shadow, as on every Stitch screen. */
export function Card({ className = '', ...rest }: HTMLAttributes<HTMLDivElement>) {
  return (
    <div
      className={`rounded-xl border border-outline-variant/40 bg-surface-container-lowest shadow-sm ${className}`}
      {...rest}
    />
  )
}

type BadgeTone = 'burgundy' | 'gold' | 'neutral'

const badgeTones: Record<BadgeTone, string> = {
  burgundy: 'bg-primary-fixed/40 text-primary-container',
  gold: 'bg-secondary-container/60 text-on-secondary-container',
  neutral: 'bg-surface-container text-on-surface-variant',
}

/** Small pill, e.g. "Private Space", "Reply needed", "6 pending". */
export function Badge({ tone = 'burgundy', dot = false, children }: { tone?: BadgeTone; dot?: boolean; children: ReactNode }) {
  return (
    <span
      className={`inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 font-label-sm text-label-sm ${badgeTones[tone]}`}
    >
      {dot && <span className="size-1.5 rounded-full bg-current" />}
      {children}
    </span>
  )
}

/** Small uppercase gold label above a heading ("SIMPLE BY DESIGN"). */
export function Eyebrow({ children, className = '' }: { children: ReactNode; className?: string }) {
  return (
    <p className={`font-label-sm text-label-sm uppercase tracking-wider text-secondary ${className}`}>{children}</p>
  )
}

/** Eyebrow plus a Playfair heading, the pattern that opens most sections. */
export function SectionHeading({ eyebrow, title, className = '' }: { eyebrow?: string; title: string; className?: string }) {
  return (
    <div className={className}>
      {eyebrow && <Eyebrow className="mb-2">{eyebrow}</Eyebrow>}
      <h2 className="font-headline-lg-mobile text-headline-lg-mobile text-on-surface md:font-headline-lg md:text-headline-lg">
        {title}
      </h2>
    </div>
  )
}

/** Round avatar with the first letter of a name. */
export function Avatar({
  name,
  className = 'size-8',
  small = false,
}: {
  name: string
  className?: string
  /** Smaller letter, for 24 px avatars. */
  small?: boolean
}) {
  return (
    <span
      aria-hidden="true"
      className={`inline-flex shrink-0 items-center justify-center rounded-full bg-primary-container text-on-primary ${
        small ? 'font-label-sm text-label-sm' : 'font-label-lg text-label-lg'
      } ${className}`}
    >
      {name.trim().charAt(0).toUpperCase()}
    </span>
  )
}
