# Make My Marriage: API Design

Dec 8, 2026 · @Bhargab · Updated Dec 10, 2026

## Conventions

The API is JSON over HTTPS under `/api`, served by the same Spring Boot app as the React pages. It follows the [system design](https://claude.ai/artifact/WbnFksbUQnC1MoZnsio1QV) and the [database design](https://claude.ai/artifact/WkKts7qeboNuPxK89PDZm5).

- **Sign-in.** Google sign-in starts at `/oauth2/authorization/google` and returns to `/login/oauth2/code/google`; Spring Security owns both. After that, the browser sends the `SESSION` cookie on every call. Calls without a session get `401`, except `GET /api/me` and the public stream.
- **Approval gate.** A signed-in user without an `APPROVED` membership can call only `GET /api/me`, `POST /api/join/{inviteCode}`, `POST /logout` and the demo routes. Anything else returns `403` with code `NOT_APPROVED`.
- **CSRF.** Every `POST`, `PUT`, `PATCH` and `DELETE` must send the `X-XSRF-TOKEN` header, copied from the `XSRF-TOKEN` cookie. Spring Security checks it.
- **Ids.** MongoDB `ObjectId` values are sent as 24-character hex strings.
- **Dates and times.** Instants are ISO 8601 in UTC (`2026-12-08T06:48:13Z`). Event days are `YYYY-MM-DD` and start times are `HH:mm`, both in IST.
- **Money.** Amounts are integers in paise (`amountPaise: 150050` is 1,500.50 rupees). The React app formats them.
- **Names.** JSON fields are camelCase and match the database fields.
- **Paging.** Long lists (photos, wishes) use a cursor. A response has `items` and `nextCursor`; send `?cursor=<nextCursor>` for the next page. `nextCursor` is `null` on the last page. Default page size is 30, maximum 100 via `?limit=`.
- **Updates.** `PUT` replaces the editable fields of a document; `PATCH` changes only the fields sent. Both return the updated document.
- **Demo.** Every read route also exists under `/api/demo/...` (for example `GET /api/demo/events`) and reads the demo wedding with the role chosen by `PUT /api/demo/role`. That role replaces the caller's real roles for demo calls only; no membership or approval is needed. Writes under `/api/demo` return `403` with code `DEMO_READ_ONLY`.
- **Errors.** Every error has the same body:

```json
{
  "code": "VALIDATION_FAILED",
  "message": "Amount must be more than 0.",
  "fields": { "amountPaise": "must be greater than 0" }
}
```

`fields` appears only for validation errors. `message` is safe to show to the user.

## Endpoint map

Forty-five endpoints cover the whole product. In the Who column, A is admin, C is the couple (bride or groom), P is photographer and G is an approved guest; "Signed in" means any Google account, approved or not.

| Area | Method | Path | Who |
| --- | --- | --- | --- |
| Session | GET | `/api/me` | Anyone |
| Session | POST | `/logout` | Signed in |
| Join | POST | `/api/join/{inviteCode}` | Signed in |
| Approvals | GET | `/api/approvals` | A, C |
| Approvals | POST | `/api/approvals/decide` | A, C |
| Members | GET | `/api/members` | A |
| Members | POST | `/api/members` | A |
| Members | DELETE | `/api/members/{id}` | A |
| Wedding | GET | `/api/wedding` | A, C, P, G |
| Wedding | PATCH | `/api/wedding` | A, C |
| Wedding | POST | `/api/wedding/invite-code/rotate` | A |
| Gallery | POST | `/api/wedding/gallery/share` | C |
| Gallery | POST | `/api/wedding/gallery/unshare` | C |
| Events | GET | `/api/events` | A, C, P, G |
| Events | PATCH | `/api/events/{id}` | A, C |
| Public | GET | `/api/public/stream` | Anyone, no sign-in |
| Guests | GET | `/api/guests` | A, C |
| Guests | POST | `/api/guests` | A, C |
| Guests | PUT | `/api/guests/{id}` | A, C |
| Guests | DELETE | `/api/guests/{id}` | A, C |
| Guests | POST | `/api/guests/import` | A |
| RSVP | GET | `/api/rsvps/me` | G |
| RSVP | PUT | `/api/rsvps/me/{eventId}` | G |
| RSVP | GET | `/api/rsvps/summary` | A, C |
| RSVP | GET | `/api/rsvps` | A, C |
| RSVP | PUT | `/api/rsvps/{guestId}/{eventId}` | A, C |
| Photos | POST | `/api/photos/upload-urls` | A, C, P, G |
| Photos | POST | `/api/photos/{id}/complete` | The uploader |
| Photos | GET | `/api/photos` | A, C, P; G once shared |
| Photos | GET | `/api/photos/mine` | A, C, P, G |
| Photos | GET | `/api/photos/{id}/url` | Same as `GET /api/photos` |
| Photos | DELETE | `/api/photos/{id}` | The uploader; A, C any |
| Expenses | GET | `/api/expenses` | A, C |
| Expenses | GET | `/api/expenses/summary` | A, C |
| Expenses | POST | `/api/expenses` | A, C |
| Expenses | PUT, DELETE | `/api/expenses/{id}` | A, C |
| Tasks | GET | `/api/tasks` | A, C |
| Tasks | POST | `/api/tasks` | A |
| Tasks | PUT, DELETE | `/api/tasks/{id}` | A |
| Guestbook | GET | `/api/wishes` | A, C, P, G |
| Guestbook | POST | `/api/wishes` | A, C, P, G |
| Guestbook | DELETE | `/api/wishes/{id}` | The author; A, C any |
| Demo | PUT | `/api/demo/role` | Signed in |

The demo mirrors every `GET` above under `/api/demo`, for example `GET /api/demo/photos`.

## Session, join and approvals

### GET /api/me

The React app calls this first on every page load to decide what to show: the full site, the pending screen or "You are not invited".

```json
{
  "user": { "id": "6573a1...", "name": "Priya Sharma", "email": "priya@gmail.com", "pictureUrl": "https://..." },
  "membership": { "id": "6573b2...", "role": "GUEST", "status": "PENDING", "guestId": null }
}
```

`membership` is `null` for a user who is neither staff nor on the guest list and has not joined through an invite link. Staff and pre-added guests are matched by email at sign-in, so they never need the link.

For a visitor who is not signed in, both `user` and `membership` are `null` (status `200`, not `401`), since the landing page asks on every visit. The call also sets the `XSRF-TOKEN` cookie.

### POST /api/join/{inviteCode}

Called when a signed-in user opens the invite link. If the person was not signed in yet, React keeps the code in `sessionStorage` while the browser goes to Google, and calls this route when they come back. Body (optional): `{ "familyNote": "Sharma family, groom's side" }`, up to 200 characters.

| Case | Status | Result |
| --- | --- | --- |
| The email is on the guest list | `200` | Already matched at sign-in: membership `APPROVED`, `source: PRE_ADDED_GUEST`, linked to that guest |
| The email is new | `201` | Membership `PENDING`, `source: INVITE_LINK` |
| A membership already exists | `200` | Returns it unchanged; a new `familyNote` is saved if still pending |
| The code is wrong or was rotated | `404` | Code `INVITE_NOT_FOUND` |

The response body is the same shape as `membership` in `GET /api/me`.

### GET /api/approvals

Query: `status` (`PENDING` by default, or `REJECTED`). Returns the list oldest first, with each person's Google name, email, family note and request time. Not paged: a wedding has at most a few hundred requests.

```json
{ "items": [ { "membershipId": "6573b2...", "name": "Priya Sharma", "email": "priya@gmail.com", "familyNote": "Sharma family, groom's side", "requestedAt": "2026-12-08T06:48:13Z" } ] }
```

### POST /api/approvals/decide

Bulk approve or reject. Every id is handled in one transaction.

```json
{
  "membershipIds": ["6573b2...", "6573b3..."],
  "decision": "APPROVE",
  "guestId": null,
  "side": "GROOM",
  "invitedEventIds": ["6573e1...", "6573e2..."]
}
```

- `decision` is `APPROVE` or `REJECT`.
- On approve with one id, `guestId` can link the person to an existing guest entry. Otherwise the app creates one guest entry per person from their Google name and email, using `side` and `invitedEventIds` (both required then) and `allowedCount` 1.
- Returns `200` with the updated memberships. An id that is not pending gives `409` with code `ALREADY_DECIDED`, and nothing is changed.

### Members (admin only)

- `GET /api/members` lists staff memberships (admin, couple, photographer) with email, role and whether they have signed in yet.
- `POST /api/members` with `{ "email": "photo@gmail.com", "role": "PHOTOGRAPHER" }` adds staff; the role can be `COUPLE` or `PHOTOGRAPHER`. Returns `201`. A second admin is not supported.
- `DELETE /api/members/{id}` removes a staff member and returns `204`. Guests are removed through `DELETE /api/guests/{id}` instead. The admin's own membership cannot be deleted (`409`, `CANNOT_REMOVE_ADMIN`).

### POST /logout

Ends the session and clears the cookie. Returns `204`.

## Wedding, events and public stream

### GET /api/wedding

```json
{
  "brideName": "Ananya",
  "groomName": "Rahul",
  "rsvpDeadline": "2027-01-20T18:29:59Z",
  "galleryShared": false,
  "inviteLink": "https://<app>.onrender.com/join/Xk2..."
}
```

`inviteLink` is included only for the admin and couple.

### PATCH /api/wedding

Admin or couple. Any of `brideName`, `groomName`, `rsvpDeadline`. Returns the wedding.

### POST /api/wedding/invite-code/rotate

Admin only. Makes a new invite code, so the old printed link stops working for new joins. People who already joined keep their access. Returns the new `inviteLink`.

### POST /api/wedding/gallery/share and /unshare

Couple only (PRD A2). Sets `galleryShared` and returns the wedding. Sharing when already shared is not an error.

### GET /api/events

Returns events sorted by date and start time. The admin and couple get all four, including hidden ones. The photographer gets every event that is not hidden; a guest gets only the ones they are invited to.

```json
{
  "items": [
    {
      "id": "6573e1...",
      "type": "SANGEET",
      "date": "2027-02-13",
      "startTime": "19:00",
      "venueName": "Lotus Banquet Hall",
      "venueAddress": "...",
      "mapUrl": "https://maps.google.com/...",
      "youtubeVideoId": "dQw4w9WgXcQ",
      "youtubeUrl": "https://youtu.be/dQw4w9WgXcQ",
      "hidden": false
    }
  ]
}
```

### PATCH /api/events/{id}

Admin or couple. Any of `date`, `startTime`, `venueName`, `venueAddress`, `mapUrl`, `youtubeUrl`, `hidden`. Rules:

- `youtubeUrl` must be on `youtube.com` or `youtu.be`; the server stores the video id from it. Send `null` to remove the stream.
- Setting `hidden: false` needs date, start time and venue to be filled in, or the call fails with `VALIDATION_FAILED`.
- Events cannot be created or deleted (PRD A5).

### GET /api/public/stream

No sign-in. Returns only what the public stream page shows: today's event with a stream, or else the next upcoming one.

```json
{ "eventType": "WEDDING", "youtubeVideoId": "dQw4w9WgXcQ" }
```

When no event has a stream it returns `{ "eventType": null, "youtubeVideoId": null }` and the page says "No live stream right now". It never returns names, dates or venues. The response is cached for 60 seconds.

## Guests and RSVP

### GET /api/guests

Admin or couple. Query: `side` (`BRIDE` or `GROOM`), `eventId`, `q` (matches name or email). Sorted by name, not paged. Each guest includes whether they have signed in (`linked: true` when an approved membership points to them).

```json
{
  "items": [
    {
      "id": "6573g1...",
      "name": "Sharma family",
      "email": "priya@gmail.com",
      "phone": "+91 98...",
      "side": "GROOM",
      "invitedEventIds": ["6573e1...", "6573e2..."],
      "allowedCount": 4,
      "linked": true
    }
  ]
}
```

### POST /api/guests and PUT /api/guests/{id}

Admin or couple. Body has `name`, `email` (optional), `phone` (optional), `side`, `invitedEventIds` (at least one) and `allowedCount` (at least 1). `POST` returns `201`.

- A duplicate email returns `409` with code `DUPLICATE_EMAIL` (PRD F2).
- Removing an event from `invitedEventIds` deletes this guest's RSVP for it.
- Lowering `allowedCount` below an existing RSVP count returns `409` with code `RSVP_OVER_LIMIT`, so the admin fixes the RSVP first.

### DELETE /api/guests/{id}

Admin or couple. Deletes the guest, their RSVPs and their guest membership in one transaction, so they lose access. Returns `204`.

### POST /api/guests/import

Admin only. `multipart/form-data` with one CSV file, up to 1 MB. Columns: `name, email, phone, side, events, allowedCount`, where `events` lists event types separated by `;` (for example `SANGEET;WEDDING`). All rows are checked first; if any row is wrong, nothing is saved.

```json
{ "imported": 0, "errors": [ { "row": 7, "message": "side must be BRIDE or GROOM" } ] }
```

### GET /api/rsvps/me

Guest. Returns one entry per invited event, with `attending` and `count` (both `null` when not answered yet), `allowedCount`, and `locked: true` after the RSVP deadline.

### PUT /api/rsvps/me/{eventId}

Guest. Body: `{ "attending": true, "count": 3 }`. `count` must be 1 to `allowedCount` when attending; it is set to 0 when not.

- An event the guest is not invited to returns `404`.
- After the deadline it returns `409` with code `RSVP_CLOSED`.

### GET /api/rsvps/summary

Admin or couple. One row per event, with people counts for the PRD's four numbers.

```json
{
  "items": [
    { "eventId": "6573e1...", "type": "SANGEET", "invitedPeople": 220, "attendingPeople": 140, "notAttendingGuests": 12, "noReplyGuests": 31 }
  ]
}
```

### GET /api/rsvps

Admin or couple. Query: `eventId` (required) and `status` (`YES`, `NO` or `NO_REPLY`). Returns guests with their answer, so the admin can follow up on who has not replied.

### PUT /api/rsvps/{guestId}/{eventId}

Admin or couple. Same body as the guest's own call. Works after the deadline too (PRD F3).

## Photos

The browser uploads straight to Cloudflare R2 with signed URLs; these endpoints hand out the URLs and keep the metadata. Limits: JPG, PNG or HEIC originals up to 15 MB, converted and resized in the browser before upload; guests 25 photos each; staff unlimited.

### POST /api/photos/upload-urls

Admin, couple, photographer or guest. Up to 50 files per call; the React app makes more calls for bigger batches.

```json
{
  "eventId": "6573e1...",
  "files": [ { "originalSizeBytes": 4800000 }, { "originalSizeBytes": 6100000 } ]
}
```

The server checks the role, the event, that each `originalSizeBytes` is at most 15 MB, and the guest limit (photos that are uploading or ready, plus this batch, must be 25 or fewer). It creates one `UPLOADING` photo per file and returns two signed `PUT` URLs each, valid for 5 minutes. Both uploads must send `Content-Type: image/jpeg`.

```json
{
  "items": [
    { "photoId": "6573p1...", "fullUploadUrl": "https://<account>.r2.cloudflarestorage.com/...", "thumbUploadUrl": "https://..." }
  ],
  "expiresAt": "2026-12-08T06:53:13Z"
}
```

Errors: `409` `PHOTO_LIMIT_REACHED` (with `remaining` in the body), `413` `FILE_TOO_LARGE`.

### POST /api/photos/{id}/complete

Only the uploader. Body: `{ "width": 2000, "height": 1333 }`. The server checks that both files are in R2, that the display copy is under 3 MB, and then marks the photo `READY`. Returns the photo. If a file is missing it returns `409` `UPLOAD_NOT_FOUND`; the hourly job later removes the unfinished photo.

### GET /api/photos

Query: `eventId` (optional), `cursor`, `limit`. The admin, couple and photographer can always call it. A guest gets `403` with code `GALLERY_NOT_SHARED` until the couple shares the gallery; the React app then shows "Photos coming soon". Returns ready photos, newest first, each with a thumbnail URL valid for 15 minutes.

```json
{
  "items": [
    { "id": "6573p1...", "eventId": "6573e1...", "uploaderName": "Priya Sharma", "width": 2000, "height": 1333, "createdAt": "2027-02-14T10:12:00Z", "thumbUrl": "https://...", "canDelete": false }
  ],
  "nextCursor": "MjAyNy0wMi0xNFQxMDoxMjowMFp8NjU3M3Ax"
}
```

### GET /api/photos/mine

The caller's own photos, same shape and paging, plus `remaining` for guests. Works before the gallery is shared, so guests can see what they uploaded.

### GET /api/photos/{id}/url

Same access as `GET /api/photos` (or the uploader for their own photo). Query: `download=true` to save the file. Returns `{ "url": "https://...", "expiresAt": "..." }`, a signed `GET` for the full-size copy, valid for 15 minutes. With `download=true` the URL makes the browser save the file instead of opening it.

### DELETE /api/photos/{id}

The uploader, or the admin or couple for any photo. Marks it deleted and returns `204`. The files are removed from R2 seven days later.

## Expenses, tasks and guestbook

### Expenses (admin and couple only)

Any other role gets `403` on every expense route (PRD F6).

- `GET /api/expenses` with optional `eventId`. Returns expenses sorted by date, newest first. Not paged.
- `POST /api/expenses` and `PUT /api/expenses/{id}` take `{ "eventId": "6573e1...", "description": "Mehndi artist", "amountPaise": 1500000, "date": "2027-02-12", "paid": false }`. `amountPaise` must be a whole number above 0; `description` is 1 to 200 characters. `POST` returns `201`.
- `DELETE /api/expenses/{id}` returns `204`.
- `GET /api/expenses/summary` returns totals per event and for the wedding, split into paid and unpaid:

```json
{
  "events": [ { "eventId": "6573e1...", "type": "SANGEET", "paidPaise": 8500000, "unpaidPaise": 2000000, "totalPaise": 10500000 } ],
  "wedding": { "paidPaise": 31000000, "unpaidPaise": 6500000, "totalPaise": 37500000 }
}
```

### Tasks (admin edits, couple views)

- `GET /api/tasks` returns tasks that are not done first, sorted by due date (tasks with no date last), then done tasks. Each task has `overdue: true` when its due date has passed and it is not done. The response also has `doneCount` and `totalCount` for the "12 of 30 done" line.
- `POST /api/tasks` and `PUT /api/tasks/{id}` take `{ "title": "Book the mehndi artist", "dueDate": "2027-01-10", "eventId": null, "done": false }`. `title` is 1 to 200 characters. Ticking a task is a `PUT` with `done: true`; the server sets `doneAt`.
- `DELETE /api/tasks/{id}` returns `204`.

### Guestbook

- `GET /api/wishes` with `cursor` and `limit`. Newest first. Each wish has `authorName`, `message`, `createdAt` and `canDelete`.
- `POST /api/wishes` takes `{ "message": "Wishing you both a lifetime of happiness!" }`. The message is trimmed and must be 1 to 500 characters (PRD F8). Returns `201`.
- `DELETE /api/wishes/{id}` by the author, or by the admin or couple for any wish. Returns `204`.

## Errors and status codes

Every error uses the body shape from Conventions. The React app picks its screen from `code`, never from `message`.

| Status | Code | When |
| --- | --- | --- |
| 400 | `VALIDATION_FAILED` | A field is missing or wrong; `fields` says which |
| 400 | `BAD_REQUEST` | The body is not valid JSON or a query value is malformed. Wrong method (`405`) or content type (`415`) also use this code, with their own status |
| 401 | `NOT_SIGNED_IN` | No session; the app sends the user to Google sign-in |
| 403 | `NOT_APPROVED` | Signed in but pending, rejected or not invited |
| 403 | `FORBIDDEN` | The role cannot do this (for example a guest opening expenses) |
| 403 | `GALLERY_NOT_SHARED` | A guest asks for the gallery before the couple shares it |
| 403 | `DEMO_READ_ONLY` | Any write in the demo; the app shows "This is a demo" |
| 403 | `CSRF_INVALID` | The `X-XSRF-TOKEN` header is missing or wrong |
| 404 | `NOT_FOUND` | No such item, or the caller may not know it exists |
| 404 | `INVITE_NOT_FOUND` | The invite code is wrong or was rotated |
| 409 | `DUPLICATE_EMAIL` | A guest with this email already exists |
| 409 | `ALREADY_DECIDED` | An approval request was already approved or rejected |
| 409 | `RSVP_CLOSED` | A guest changes their RSVP after the deadline |
| 409 | `RSVP_OVER_LIMIT` | `allowedCount` would drop below an existing RSVP |
| 409 | `PHOTO_LIMIT_REACHED` | A guest would go over 25 photos |
| 409 | `UPLOAD_NOT_FOUND` | Completing an upload whose files are not in R2 |
| 409 | `CANNOT_REMOVE_ADMIN` | Deleting the admin's membership |
| 413 | `FILE_TOO_LARGE` | A photo over 15 MB, or a CSV over 1 MB |
| 429 | `TOO_MANY_REQUESTS` | More than 60 writes a minute from one user |
| 500 | `INTERNAL_ERROR` | Anything unexpected; the server logs it with a request id |

Success codes: `200` for reads and updates, `201` when something is created, `204` for deletes and logout.

For a guest, an item they may not see (another guest's photo before sharing, an event they are not invited to) returns `404`, not `403`, so the API does not reveal that it exists.

The server writes each request's method, path, status, time taken and user id to the Render log, but never request bodies, emails or signed URLs.
