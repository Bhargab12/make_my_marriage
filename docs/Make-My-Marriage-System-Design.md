# Make My Marriage: System Design

Dec 7, 2026 · @Bhargab · Updated Dec 10, 2026

## Overview

Make My Marriage runs as one Spring Boot app with the React build inside it, one MongoDB Atlas database and one Cloudflare R2 bucket for photos, deployed to Render from the main branch. It implements the [PRD](https://claude.ai/artifact/36B84d9KYYdWGqeKLEh4E9) for one wedding per site and stays small enough for one developer to build and run.

| Decision | Choice | Why |
| --- | --- | --- |
| Shape | Modular monolith (one Spring Boot app, one package per feature) | One deploy, no network calls between services, easy to explain in an interview |
| Frontend | React (Vite build) served by Spring Boot as static files | One URL, no CORS, session cookie works everywhere |
| Database | MongoDB Atlas free cluster (M0) | Free, managed, fits document-shaped data like events and guests |
| Photo storage | Cloudflare R2, private bucket | No egress fees; files never pass through the app server |
| Sign-in | Google via Spring Security OAuth2 login, server session | No passwords to store; the server checks every role |
| Hosting | Render free web service, Render URL | Free, auto-deploys on push to main |
| Notifications | None for now | Kept simple; guests learn about the site from the invitation card |

Out of scope, as in the PRD: vendor list, guest travel and stay, email or SMS, more than one wedding per site.

## Architecture and components

&#91;embedded content: architecture · one app, four outside services\]

The browser talks only to the Spring Boot app, except for two direct links: photo files go to and from R2 with signed URLs, and the stream plays from YouTube.

| Component | What it does |
| --- | --- |
| React app | All pages, built with Vite and Tailwind CSS from the Stitch designs in `design/stitch/`, and served by Spring Boot. Resizes photos before upload. Shows the pending screen, demo banner and role switcher. |
| Security module | Google sign-in, sessions, role checks, the guest approval queue and the demo read-only guard. |
| Feature modules | One Java package each under `com.makemymarriage`: `user`, `membership` (join, approvals, staff), `wedding`, `events`, `guests`, `rsvp`, `photos`, `expenses`, `tasks`, `wishes`, `publicstream`, `demo`. Each has its own controller, service, repository and model, kept flat in the package. Packages call each other only through service classes. |
| MongoDB Atlas | All app data and the login sessions. |
| Cloudflare R2 | Photo files and thumbnails, in a private bucket. |
| Google | Sign-in only. The app keeps the Google name and email. |
| YouTube | Plays the live stream. The app stores only the link. |

A shared `common` package holds the error handler, the current-user helper and the wedding context that picks the real or demo wedding for each request.

## Data model

Ten MongoDB collections hold everything. Every document carries a `weddingId`, which is either the real wedding or the demo wedding, so one query filter keeps demo and real data apart.

| Collection | Main fields | Notes |
| --- | --- | --- |
| `weddings` | `slug` (`real` or `demo`), `brideName`, `groomName`, `inviteCode`, `rsvpDeadline`, `galleryShared`, `readOnly` | Two documents only. The demo has `readOnly: true`. `inviteCode` is the random token in the invitation link and can be rotated. |
| `users` | `googleSub`, `email`, `name`, `pictureUrl`, `lastLoginAt` | One per Google account that ever signs in. Stores only what the PRD allows. |
| `memberships` | `weddingId`, `email`, `userId`, `role` (`ADMIN`, `COUPLE`, `PHOTOGRAPHER`, `GUEST`), `status` (`PENDING`, `APPROVED`, `REJECTED`), `source`, `guestId`, `familyNote`, `decidedBy`, `decidedAt` | Links an email to the wedding with a role. `userId` stays empty until that email first signs in, so the admin can add people before they sign in. Guests who join through the link start `PENDING`; staff and pre-added guests are `APPROVED`. |
| `guests` | `weddingId`, `name`, `email`, `phone`, `side` (`BRIDE` or `GROOM`), `invitedEventIds[]`, `allowedCount` | The guest list (PRD F2). An approved guest membership points to one of these. CSV import writes here. |
| `events` | `weddingId`, `type` (`HALDI`, `SANGEET`, `WEDDING`, `RECEPTION`), `date` (`YYYY-MM-DD`), `startTime` (`HH:mm`), `venueName`, `venueAddress`, `mapUrl`, `youtubeUrl`, `youtubeVideoId`, `hidden` | Four per wedding, created on setup (PRD F1, F5). |
| `rsvps` | `weddingId`, `guestId`, `eventId`, `attending` (yes or no), `count`, `updatedBy` | Unique on `guestId + eventId`. No document means no reply yet. Counts per event come from an aggregation on this collection. |
| `photos` | `weddingId`, `eventId`, `uploaderId`, `uploaderName`, `objectKey`, `thumbKey`, `sizeBytes`, `width`, `height`, `status` (`UPLOADING`, `READY`, `DELETED`), `deletedAt` | Metadata only. The image bytes live in R2 under `objectKey`. |
| `expenses` | `weddingId`, `eventId`, `description`, `amountPaise`, `date` (`YYYY-MM-DD`), `paid`, `createdBy` | Amount stored as whole paise (a `long`) to avoid rounding errors. Totals by aggregation. |
| `tasks` | `weddingId`, `title`, `dueDate` (`YYYY-MM-DD`), `eventId`, `done`, `doneAt` | Planning checklist (PRD F7). Seeded with a starter list. |
| `wishes` | `weddingId`, `authorId`, `authorName`, `message` (500 characters max) | Guestbook (PRD F8), newest first. |

Every document also has `createdAt`, and the ones people edit have `updatedAt`. The [database design](Make-My-Marriage-Database-Design.md) lists every field, the sixteen indexes and the data rules in full; where this table and that document differ, the database design wins. Spring Data MongoDB creates the indexes at startup.

## Sign-in, roles and guest approval

Every request except the landing page, the sign-in page, the public stream page and static files needs a Google session, and every API call checks the caller's role and approval status on the server.

**Sign-in.** Spring Security's `oauth2Login` handles the Google redirect. On success, a handler upserts the `users` document by Google `sub` and keeps a server session (cookie `SESSION`, `HttpOnly`, `Secure`, `SameSite=Lax`, 30 days). The session holds only our user id, never Google's tokens. Sessions are stored in MongoDB through Spring Session, so a Render restart does not sign everyone out. Spring Session 4 has no MongoDB module, so a small store in the `security` package (`MongoSessionRepository`) saves them; Spring Session's filter does the rest. CSRF protection stays on, using a cookie token that React sends back in a header.

**First admin.** The env var `ADMIN_EMAIL` names the admin. At every start the app makes sure that email has the approved `ADMIN` membership, creating it if no admin exists yet, and the first sign-in with that Google account links to it. The admin then adds the bride, groom and photographer by email; their memberships are created `APPROVED` and match on first sign-in.

**Matching at sign-in.** At every sign-in the app looks for a membership with the user's email in the real wedding and fills in its `userId`. If there is none but a guest-list entry has that email, it creates an `APPROVED` guest membership linked to that entry. So staff and pre-added guests get in just by signing in, with or without the invite link.

**Guest approval.** This flow stops a forwarded invitation link from giving access.

1. The invitation card prints the link `/join/{inviteCode}`.
2. The guest opens it and signs in with Google. React keeps the code in `sessionStorage` while the browser is away at Google, then calls `POST /api/join/{inviteCode}` once the guest is back.
3. If the code matches the real wedding and the person has no membership yet, the app creates a `GUEST` membership with status `PENDING` and asks for an optional family note, such as "Sharma family, groom's side".
4. The guest sees a "Waiting for approval" screen. Every API call except `GET /api/me`, `POST /api/join/{inviteCode}`, `POST /logout` and the demo routes returns 403 for them.
5. The admin or couple opens Pending requests, ticks one or many, and approves or rejects. Approving links the membership to an existing guest entry, or creates one from the Google name and email.
6. The guest's next page load shows the full site. A rejected guest keeps seeing "You are not invited".

If the admin added a guest's email to the guest list beforehand, that guest is approved on first sign-in, with or without the link, and never waits. A leaked link can be stopped by rotating `inviteCode`; already approved guests are not affected.

**Role checks.** Each controller method has a `@PreAuthorize` rule that matches the PRD permission table, for example `hasRole('ADMIN') or hasRole('COUPLE')` on expenses. A filter loads the caller's membership once per request and rejects `PENDING` or `REJECTED` members before any controller runs. Guests also get row-level checks in the service layer: a guest can read or change only their own RSVP, photos and wishes.

| Role | Granted by | Can do (summary of the PRD table) |
| --- | --- | --- |
| `ADMIN` | `ADMIN_EMAIL` at first sign-in | Everything except sharing the gallery |
| `COUPLE` | Admin | Everything, including expenses and sharing the gallery |
| `PHOTOGRAPHER` | Admin | View events and stream, upload unlimited photos, view gallery, write wishes |
| `GUEST` | Approval after the invite link | Own RSVP, up to 25 photos, view gallery once shared, wishes |

**Demo.** Any signed-in Google account can open `/demo`, with no membership or approval needed. The demo's role switcher (`PUT /api/demo/role`) sets a `demoRole` value in the session. One filter handles every `/api/demo/...` call: it forwards the request to the matching `/api/...` handler, points the wedding context at the demo wedding, and for that request only replaces the caller's roles with `demoRole`. The same `@PreAuthorize` rules then run unchanged. A guard on the service layer rejects every write to the demo wedding with 403 `DEMO_READ_ONLY` ("This is a demo"), so the demo stays read-only even if the browser is changed.

## Photo upload and viewing

Photos go straight from the browser to a private R2 bucket using short-lived signed URLs, so image bytes never pass through the Render server. MongoDB keeps only the metadata.

**Limits.** JPG, PNG or HEIC only; 15 MB max per original file; guests 25 photos each; photographer, admin and couple unlimited. These match PRD assumption A8.

**Upload**

1. The browser checks type and size. It converts HEIC to JPEG with a small library (such as heic2any), then makes two JPEGs: a display copy at most 2000 px on the long side (about 1 MB) and a thumbnail at 400 px.
2. The browser calls `POST /api/photos/upload-urls` with the event and the number of files. The server checks the role, the demo guard and the guest's 25-photo quota, creates `photos` documents with status `UPLOADING`, and returns two signed PUT URLs per photo, valid for 5 minutes.
3. The browser uploads each file straight to R2 with those URLs.
4. The browser calls `POST /api/photos/{id}/complete`. The server checks that the object exists in R2 and is under the size cap, then marks the photo `READY`.
5. A scheduled job each hour deletes `UPLOADING` photos older than one hour, with their R2 objects.

Object keys are `w/{weddingId}/full/{photoId}.jpg` and `w/{weddingId}/thumb/{photoId}.jpg`, so a key never contains a user's name. The Spring Boot app signs URLs with the AWS SDK v2 `S3Presigner` pointed at the R2 endpoint.

**Viewing.** `GET /api/photos` first checks access: staff roles always, guests only when `galleryShared` is true and their membership is approved. It then returns one page of photo metadata with signed GET URLs for the thumbnails, valid for 15 minutes. Opening a photo or pressing Download asks for a signed URL for the full copy; the download URL sets `Content-Disposition: attachment`. A copied URL stops working after 15 minutes, which meets the PRD rule that direct file links do not work for others.

**R2 settings.** The bucket has no public access. Its CORS rule allows `PUT` and `GET` only from the Render URL. The R2 access key used by the app is scoped to this one bucket.

## Main API

The React app talks to a JSON REST API under `/api`. Requests act on the real wedding by default; the same endpoints under `/api/demo/...` act on the demo wedding and accept reads only. Errors use one shape: `{ "code": "FORBIDDEN", "message": "..." }`. This table is a summary; the [API design](Make-My-Marriage-API-Design.md) is the full contract and wins where they differ.

| Area | Method and path | Who |
| --- | --- | --- |
| Session | `GET /api/me` (user, role, approval status) | Any signed-in user |
| Session | `POST /logout` | Any signed-in user |
| Join | `POST /api/join/{inviteCode}` with optional `familyNote` | Any signed-in user |
| Approvals | `GET /api/approvals?status=PENDING` | Admin, couple |
| Approvals | `POST /api/approvals/decide` with `membershipIds[]`, `decision`, optional `guestId`, `side`, `invitedEventIds` | Admin, couple |
| Members | `GET`, `POST /api/members`; `DELETE /api/members/{id}` | Admin |
| Wedding | `GET /api/wedding`; `PATCH /api/wedding` (names, RSVP deadline) | All approved; admin and couple edit |
| Wedding | `POST /api/wedding/invite-code/rotate` | Admin |
| Gallery | `POST /api/wedding/gallery/share`, `POST /api/wedding/gallery/unshare` | Couple |
| Events | `GET /api/events`; `PATCH /api/events/{id}` | All approved (guests see invited events only); admin, couple edit |
| Guests | `GET`, `POST /api/guests`; `PUT`, `DELETE /api/guests/{id}` | Admin, couple |
| Guests | `POST /api/guests/import` (CSV) | Admin |
| RSVP | `GET /api/rsvps/me`; `PUT /api/rsvps/me/{eventId}` | Guest |
| RSVP | `GET /api/rsvps/summary` (counts per event); `GET /api/rsvps?eventId=&status=NO_REPLY`; `PUT /api/rsvps/{guestId}/{eventId}` | Admin, couple |
| Photos | `POST /api/photos/upload-urls`; `POST /api/photos/{id}/complete` | Uploaders |
| Photos | `GET /api/photos?eventId=&cursor=`; `GET /api/photos/{id}/url?download=true` | Per gallery rules |
| Photos | `GET /api/photos/mine` | Uploaders, before or after sharing |
| Photos | `DELETE /api/photos/{id}` | Owner; admin, couple any |
| Expenses | `GET /api/expenses`; `GET /api/expenses/summary` (totals); `POST`; `PUT`, `DELETE /api/expenses/{id}` | Admin, couple |
| Tasks | `GET /api/tasks`; `POST`; `PUT`, `DELETE /api/tasks/{id}` | Admin edits; couple views |
| Guestbook | `GET /api/wishes?cursor=`; `POST /api/wishes`; `DELETE /api/wishes/{id}` | All approved; delete own, admin and couple any |
| Public | `GET /api/public/stream` (event name and YouTube video id only) | Anyone, no sign-in |
| Demo | `PUT /api/demo/role`; every `GET` above under `/api/demo/...` | Any signed-in user |

Validation uses Jakarta Bean Validation on request bodies (for example `@Positive` on expense amounts, `@Size(max = 500)` on wishes), and YouTube links are checked against `youtube.com` and `youtu.be` before they are saved.

## Deployment

A push to `main` on GitHub makes Render build one Docker image and replace the running app, with no manual steps.

**Repository layout.** One repo: `backend/` (Spring Boot 4, Maven, Java 25, base package `com.makemymarriage`), `frontend/` (React with Vite and TypeScript, Tailwind CSS; fonts and icons bundled, not loaded from Google), `design/stitch/` (the Stitch designs the pages are built from), `docs/`, a `docker-compose.yml` for local MongoDB, a `Dockerfile` at the root and a `README` with local setup.

**Build.** A multi-stage `Dockerfile`:

1. A Node stage runs `npm ci` and `npm run build` in `frontend/`.
2. A Maven stage runs `mvn package` with the React build copied into the jar's `static/` folder. Built files are never committed to git.
3. A slim Java 25 runtime stage runs the JAR, with `-Xmx` set to fit the free instance's memory.

Spring Boot serves the React files, and a fallback controller returns `index.html` for any non-API path so React Router handles page links.

**Environments and config.** Settings live in `application.yml`, with a `local` and a `prod` profile. Locally, MongoDB runs in Docker as a single-node replica set (transactions need a replica set), the Vite dev server on port 5173 proxies `/api`, `/oauth2`, `/login` and `/logout` to Spring Boot on port 8080, photos use a separate dev R2 bucket, and secrets sit in a gitignored `.env` file. On Render, settings come from environment variables, never from the repo:

| Variable | Used for |
| --- | --- |
| `MONGODB_URI` | Atlas connection string |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | Google sign-in; the redirect URIs are `https://<app>.onrender.com/login/oauth2/code/google` and, for local work, `http://localhost:5173/login/oauth2/code/google` |
| `R2_ACCOUNT_ID`, `R2_ACCESS_KEY_ID`, `R2_SECRET_ACCESS_KEY`, `R2_BUCKET` | Signing upload and view URLs |
| `ADMIN_EMAIL` | The first admin's Google email |
| `APP_BASE_URL` | Building invite links and the R2 CORS origin |
| `SPRING_PROFILES_ACTIVE` | `prod` on Render, `local` on a laptop |

**Checks before deploy.** A GitHub Actions workflow runs the backend tests and the frontend build on every pull request. Render deploys only what reaches `main`.

**Free tier limits** (checked 7 December 2026):

- Render free web services sleep after 15 minutes with no traffic and take about one minute to wake ([Render docs](https://render.com/docs/free)). The first guest after a quiet spell waits. A paid instance removes this if the real wedding needs it.
- R2's free tier covers 10 GB of storage a month, 1 million uploads and 10 million reads, with free egress ([R2 pricing](https://developers.cloudflare.com/r2/pricing)). At about 1.1 MB per photo with its thumbnail, 10 GB holds roughly 9,000 photos.
- The Atlas free cluster holds 512 MB, far more than this metadata needs (approximate, from memory).

**Backups.** The PRD asks for daily backups. A scheduled GitHub Actions job runs `mongodump` each night and stores the file in a separate private R2 bucket, keeping the last 14. Photos in R2 are not copied; instead, deleting a photo only marks it deleted, and the hourly job removes its files 7 days later.

## Risks and open items

| Risk or item | Effect | Plan |
| --- | --- | --- |
| Render free instance sleeps | First visitor after 15 idle minutes waits about a minute | Accept for the portfolio; move to a paid instance for the weeks around the real wedding if needed |
| Spring Boot on a small free instance | Slow start and memory pressure | Keep dependencies few, set `-Xmx`, lazy-init where safe |
| Spring Session MongoDB on Spring Boot 4 | Spring Session 4 dropped its MongoDB module (checked 13 December 2026) | Done: a small session store of our own on Spring Session's core, with a TTL index |
| HEIC in non-Safari browsers | Conversion library adds weight and time on the phone | Load the converter only when a HEIC file is picked |
| Lost or forwarded invite link | Strangers can request access | They stay pending until approved; rotate `inviteCode` if spam starts |
| Approval workload on the couple | Many pending requests near the wedding | Bulk approve, family note, and pre-added emails skip the queue |
| R2 free storage (10 GB) | About 9,000 photos at today's sizes | Show used storage on the admin page; R2 bills per GB beyond that |

Open items for Bhargab:

- [ ] Photo limits confirmed on 7 December 2026 (15 MB per original, 25 per guest, photographer unlimited); PRD assumption A8 updated to match.
- [ ] Pre-added guests confirmed on 8 December 2026: guests the admin added by email skip the pending screen.
- [x] Decided on 10 December 2026: Java 25; TypeScript with plain CSS; base package `com.makemymarriage`; local MongoDB in Docker; pre-added guests are matched at every sign-in, not only through the invite link; calendar days stored as `YYYY-MM-DD` strings; demo photos are AI-generated.
- [x] Decided on 11 December 2026: Tailwind CSS instead of plain CSS, so the Stitch markup can be reused; fonts and only the icons in use are bundled with the app; signed-out visitors see a landing page (PRD A1).
- [ ] Accounts needed before the first deploy: Render, a Google Cloud OAuth client, Cloudflare R2.
