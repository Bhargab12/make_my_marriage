# Stitch designs

Exported on 11 December 2026 from the Google Stitch project "Make My Marriage Landing Page". Each folder has `screen.png` (the design at 2560 px wide) and `code.html` (Stitch's Tailwind markup).

| Folder | Screen | Used for |
| --- | --- | --- |
| `landing/` | Landing page | `/` for signed-out visitors |
| `sign-in/` | Sign in | The sign-in page |
| `waiting-approval/` | Waiting for approval | Signed in, membership pending |
| `couple-dashboard/` | Couple dashboard | Home for the admin and the couple |
| `couple-dashboard-mobile/` | Couple dashboard, phone | Same, under 768 px |
| `approve-dialog/` | Approve guests dialog | Approving pending guests: side and invited events |
| `guest-home/` | Guest home | Home for approved guests |
| `guest-home-mobile/` | Guest home, phone | Same, under 768 px |
| `landing-mobile/` | Landing page, phone | `/` under 768 px |
| `sign-in-mobile/` | Sign in, phone | Sign-in page under 768 px |
| `not-invited/` | Not invited | Signed in, no membership or rejected |
| `invite-invalid/` | Invite link not valid | `/join/{code}` with a wrong or rotated code |

The screens from `couple-dashboard-mobile/` down were generated on 11 December 2026 with the project's burgundy design system, with wording written to match the PRD; their sample data (names, venues, counts, family notes) is illustrative only.

The `*-mobile` folders are kept for later: the site is desktop only for now (PRD, Desktop first).

These are a reference, not the spec. Where a design shows something the PRD rules out, the PRD wins. Known differences:

- **Landing:** "Start your wedding" becomes "Sign in" (no couple sign-up); feature copy promising budgets, dietary preferences, dress codes, task owners, high-resolution albums or a private stream is rewritten; the footer year is the current year. The sample couple is Rahul & Ananya (the demo wedding's names), with dates in February 2027 and counts that fit a 40-guest demo; the "Is it free?" and "Does it work on phones?" FAQs are replaced with questions the PRD can answer.
- **Sign in:** no Terms link (there is no terms page).
- **Waiting for approval:** heading reads "Waiting for approval", and the text says "the couple" instead of their names: people who are not approved yet must not see the couple's names (PRD A1). The left panel's dashboard preview uses only made-up demo data.
- **Approve dialog:** the dashboard behind it is the old desktop version; only the dialog itself is the reference.
- **Couple dashboard:** no "Add event" (the four events are fixed); expenses show paid and unpaid, not a budget; Approve opens a dialog asking for side and invited events; the user's role shows as "Couple", not bride or groom; checklist ticks and the gallery share toggle are read-only for roles that cannot change them.
