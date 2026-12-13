# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

Make My Marriage: a site that runs **one wedding** (events, guests, RSVPs, photos, live stream, expenses, checklist, guestbook) plus a read-only demo wedding, "Rahul's marriage". One Spring Boot app with the React build inside it, MongoDB Atlas, Cloudflare R2 for photos, deployed to Render as one Docker image.

The design docs in `docs/` are the spec. Read the relevant one before building a feature:

- `Make-My-Marriage-PRD.md`: features, roles and permission table, acceptance criteria.
- `Make-My-Marriage-Database-Design.md`: every collection, field, index and data rule.
- `Make-My-Marriage-API-Design.md`: every endpoint, request/response shape and error code.
- `Make-My-Marriage-System-Design.md`: architecture, sign-in/approval flow, photos, deployment.

Where they differ, the **Database and API designs win** over the System Design. If code needs to depart from a doc, update the doc in the same change.

## Status and build plan

Work goes one page at a time, each finished end to end (collections, API, tests, page wired up) before the next. Done: phase 0, the landing page, and sign-in (Google OAuth2, users, memberships, weddings seeding, `/api/me`, CSRF, error format, sessions in MongoDB). Phases, in order: 1 sign-in and access; 2 wedding, events, guests, join/approvals, members, RSVP; 3 wishes, tasks, expenses; 4 photos on R2; 5 public stream and demo; 6 hardening (CSV import, rate limit, backups, privacy page).

Dependencies are added only in the phase that needs them: Spring Security and OAuth2 client arrive in phase 1, AWS SDK v2 `s3` in phase 4, `commons-csv` with CSV import. No Render, Google Cloud or R2 accounts exist yet.

## Commands

```sh
docker compose up -d                 # local MongoDB (single-node replica set rs0) on 127.0.0.1:27017

cd backend
./mvnw spring-boot:run               # :8080, local profile is switched on by the pom's plugin config
./mvnw verify                        # tests + jar
./mvnw test -Dtest=ClassName         # one test class; -Dtest=ClassName#method for one method

cd frontend
npm run dev                          # :5173, proxies to :8080
npm run lint                         # oxlint
npm run build                        # tsc -b && vite build
npm run screenshot -- <url> <out-prefix> [1440]       # full-page PNGs per width via installed Chrome; exit 2 on console errors
npm run icons                        # regenerate src/components/icon-paths.ts after adding a name to scripts/build-icons.mjs

docker build -t make-my-marriage .   # production image (React built into the jar)
```

Backend tests do not need MongoDB running. Open the app at http://localhost:5173.

## How the pieces fit

- **Local dev is two servers, production is one.** Locally Vite serves React on :5173 and proxies `/api`, `/oauth2`, `/login/oauth2`, `/logout`, `/actuator` to Spring Boot on :8080 with `changeOrigin: false`, so Spring sees Host `localhost:5173`: cookies, CSRF and the Google redirect URI (`http://localhost:5173/login/oauth2/code/google`) behave as in production. Port 8080 serves no pages locally; `common/LocalDevRedirectFilter` (local profile only) redirects page requests there to :5173. In the Docker image, `common/SpaConfig` serves the React build from `classpath:/static/` and returns `index.html` for any non-API, non-file path so React Router handles it.
- **Config.** `application.yml` holds shared settings with `${ENV_VAR}` placeholders; `application-local.yml` imports secrets from `backend/.env` (gitignored, template `backend/.env.example`); `application-prod.yml` requires `MONGODB_URI`. Render sets `SPRING_PROFILES_ACTIVE=prod`. `server.forward-headers-strategy: framework` is needed behind Render's HTTPS proxy.
- **Spring Boot 4 property names:** use `spring.mongodb.uri`, not `spring.data.mongodb.uri`. Index creation is on (`spring.data.mongodb.auto-index-creation`); declare indexes on document classes.
- **Transactions** (`@Transactional` across collections, e.g. deleting a guest with their RSVPs and membership) need a replica set, which is why local Mongo runs as `rs0`.

## Rules the design depends on

- **Packages:** one flat package per feature under `com.makemymarriage` (`user`, `membership`, `wedding`, `events`, `guests`, `rsvp`, `photos`, `expenses`, `tasks`, `wishes`, `publicstream`, `demo`), plus `security` and `common`. Each has its controller, service, repository and model; packages call each other only through service classes.
- **Wedding scope:** there are exactly two weddings, `real` and `demo`. Every collection except `users` has `weddingId`; every repository query filters on it and every compound index starts with it. The wedding context in `common` picks real or demo per request.
- **Demo:** `/api/demo/...` mirrors the GET routes. One filter forwards them to the normal handlers with the demo wedding and the session's `demoRole` replacing the caller's roles; a service-layer guard rejects every write to the demo wedding with 403 `DEMO_READ_ONLY`. No membership or approval is needed for the demo.
- **Access:** every rule from the PRD permission table is enforced on the server (`@PreAuthorize` per controller method, plus row-level checks in services for guests). Unapproved users may call only `GET /api/me`, `POST /api/join/{inviteCode}`, `POST /logout` and demo routes. Items a guest may not see return 404, not 403.
- **Sign-in matching:** at every sign-in, the user's email is matched to an existing membership (staff) or a guest-list entry (pre-added guest gets `APPROVED` at once). Only unknown emails joining via `/join/{inviteCode}` go `PENDING`.
- **Data formats:** money is `long` paise (`amountPaise`); calendar days (event `date`, expense `date`, task `dueDate`) are `YYYY-MM-DD` strings in IST and `startTime` is `HH:mm`; instants are UTC; ids are 24-char hex in JSON; enums are upper-case strings.
- **API shape:** JSON under `/api`; every error is `{ code, message, fields? }` and the frontend branches on `code`, never `message`; long lists use cursor paging (`items`, `nextCursor`), not `skip`; writes send `X-XSRF-TOKEN` from the `XSRF-TOKEN` cookie.
- **Photos never pass through the server:** the browser resizes (HEIC converted with a lazy-loaded library) and uploads straight to a private R2 bucket with 5-minute signed PUT URLs; views use 15-minute signed GET URLs. Mongo stores metadata only; deletes are soft and an hourly job removes files after 7 days.
- **Privacy:** the store keeps only name, email and picture from Google. The public stream route returns only event type and YouTube video id. Logs never contain request bodies, emails or signed URLs.

## Frontend

React 19, TypeScript, Vite, Tailwind CSS, React Router imported from `react-router`. Pages live in `src/pages/`, API calls go through `src/api/client.ts`. Pages are built for desktop only for now (1280 px and up); phone layouts are deferred, so don't spend effort on them. The Stitch theme (colours, type scale, spacing) is in `src/styles/theme.css`; shared pieces (`Button`, `Card`, `Badge`, `Icon`, `Logo`, ...) are in `src/components/`, and `/dev/ui` (dev server only) shows them all.

Pages are built from the Google Stitch designs saved in `design/stitch/<screen>/` (`screen.png` + `code.html`); the live Stitch project is "Make My Marriage Landing Page", reachable through the `stitch` MCP server. Ignore the `*-mobile` folders until phone layouts are picked up. Reuse Stitch's Tailwind markup and its theme names (`bg-primary-container`, `font-headline-md`, ...), with three differences: Inter and Playfair Display come from npm packages, not Google Fonts; icons are bundled SVGs from the Material Symbols set, used as `<Icon name="..." />` instead of the Material Symbols font; and design copy that promises features outside the PRD (budgets, couple sign-up, dietary preferences and so on) is rewritten to match the PRD.

## Git and CI

Work happens on `dev` (pushed to `origin`); `main` has no commits yet. GitHub Actions (`.github/workflows/ci.yml`) runs `./mvnw verify` and the frontend lint and build on pull requests and on pushes to `main`. Render will deploy from `main`.
