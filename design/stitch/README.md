# Stitch designs

Exported on 11 December 2026 from the Google Stitch project "Make My Marriage Landing Page". Each folder has `screen.png` (the design at 2560 px wide) and `code.html` (Stitch's Tailwind markup).

| Folder | Screen | Used for |
| --- | --- | --- |
| `landing/` | Landing page | `/` for signed-out visitors |
| `sign-in/` | Sign in | The sign-in page |
| `waiting-approval/` | Waiting for approval | Signed in, membership pending |
| `couple-dashboard/` | Couple dashboard | Home for the admin and the couple |

These are a reference, not the spec. Where a design shows something the PRD rules out, the PRD wins. Known differences:

- **Landing:** "Start your wedding" becomes "Sign in" (no couple sign-up); feature copy promising budgets, dietary preferences, dress codes, task owners, high-resolution albums or a private stream is rewritten; the footer year is the current year.
- **Sign in:** no Terms link (there is no terms page).
- **Waiting for approval:** heading reads "Waiting for approval".
- **Couple dashboard:** no "Add event" (the four events are fixed); expenses show paid and unpaid, not a budget; Approve opens a dialog asking for side and invited events; the user's role shows as "Couple", not bride or groom; checklist ticks and the gallery share toggle are read-only for roles that cannot change them.
