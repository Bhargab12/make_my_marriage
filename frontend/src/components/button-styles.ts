// Class names for buttons, shared by <button>, <a> and React Router <Link>.
// Taken from the Stitch designs (sign-in, landing, dashboard, approve dialog).

export type ButtonVariant = 'primary' | 'outline' | 'google' | 'text'
export type ButtonSize = 'md' | 'lg'

const base =
  'inline-flex items-center justify-center gap-2 font-label-lg text-label-lg transition-all duration-200 ' +
  'focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-primary-container ' +
  'disabled:pointer-events-none disabled:opacity-50 active:scale-[0.99]'

const variants: Record<ButtonVariant, string> = {
  primary: 'rounded-lg bg-primary-container text-on-primary shadow-sm hover:bg-primary',
  outline:
    'rounded-lg border border-primary-container bg-transparent text-primary-container hover:bg-primary-fixed/30',
  google:
    'rounded-xl border border-outline-variant bg-surface-container-lowest text-on-surface shadow-sm hover:bg-surface-container-low',
  text: 'rounded-lg text-primary-container hover:text-primary hover:underline',
}

const sizes: Record<ButtonSize, string> = {
  md: 'h-10 px-4',
  lg: 'h-12 px-6',
}

export function buttonClasses(variant: ButtonVariant = 'primary', size: ButtonSize = 'md', extra = '') {
  const sizing = variant === 'text' ? 'px-1' : sizes[size]
  return `${base} ${variants[variant]} ${sizing} ${extra}`.trim()
}
