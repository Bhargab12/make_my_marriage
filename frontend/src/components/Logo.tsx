type LogoProps = {
  /** "light" for burgundy backgrounds, "dark" for off-white ones. */
  tone?: 'light' | 'dark'
  /** Show the "M" tile before the wordmark. */
  withMark?: boolean
  className?: string
}

/** The "Make My Marriage" wordmark, optionally with the gold "M" tile. */
export function Logo({ tone = 'dark', withMark = false, className = '' }: LogoProps) {
  return (
    <span className={`inline-flex items-center gap-3 ${className}`}>
      {withMark && <LogoMark tone={tone} />}
      <span
        className={`font-headline-sm text-headline-sm tracking-tight md:font-headline-md md:text-headline-md ${
          tone === 'light' ? 'text-on-primary' : 'text-primary-container'
        }`}
      >
        Make My Marriage
      </span>
    </span>
  )
}

/** The square "M" tile. */
export function LogoMark({ tone = 'dark', className = 'size-10' }: { tone?: 'light' | 'dark'; className?: string }) {
  return (
    <span
      aria-hidden="true"
      className={`inline-flex items-center justify-center rounded-lg font-headline-sm text-headline-sm text-muted-gold ${
        tone === 'light' ? 'border border-muted-gold/40 bg-primary/50' : 'bg-primary-container'
      } ${className}`}
    >
      M
    </span>
  )
}
