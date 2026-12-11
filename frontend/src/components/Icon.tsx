import { iconPaths, type IconName } from './icon-paths.ts'

type IconProps = {
  name: IconName
  /** Size and colour classes; defaults to 20 px in the current text colour. */
  className?: string
  /** Text for screen readers. Leave out for decorative icons. */
  label?: string
}

/**
 * A Material Symbols icon (outlined, weight 300) drawn as inline SVG.
 * Replaces Stitch's `<span class="material-symbols-outlined">name</span>`:
 * use `<Icon name="name" className="size-5 text-muted-gold" />`.
 */
export function Icon({ name, className = 'size-5', label }: IconProps) {
  return (
    <svg
      viewBox="0 -960 960 960"
      fill="currentColor"
      className={`shrink-0 ${className}`}
      role={label ? 'img' : undefined}
      aria-label={label}
      aria-hidden={label ? undefined : true}
    >
      <path d={iconPaths[name]} />
    </svg>
  )
}
