# Make My Marriage: Database Design

Dec 8, 2026 · @Bhargab · Updated Dec 10, 2026

## Overview and conventions

The app uses one MongoDB Atlas database, `makemymarriage`, with ten collections. It follows the [system design](https://claude.ai/artifact/WbnFksbUQnC1MoZnsio1QV) and the [PRD](https://claude.ai/artifact/36B84d9KYYdWGqeKLEh4E9). Spring Data MongoDB maps each collection to one Java class.

- **Ids.** Every document has an `_id` of type `ObjectId`. References to other documents store that `ObjectId`, named after the target (`eventId`, `guestId`).
- **Wedding scope.** Every collection except `users` has a `weddingId`. There are exactly two weddings: the real one and the demo. Every repository query filters on `weddingId`, and every compound index starts with it.
- **References, not embedding.** Collections point to each other by id. Embedding is used only for small, fixed lists that are always read with their parent, such as `invitedEventIds` on a guest.
- **Timestamps.** `createdAt` and `updatedAt` are UTC `Date` values set by Spring Data auditing. Calendar days (event `date`, expense `date`, task `dueDate`) are `YYYY-MM-DD` strings and event `startTime` is a `HH:mm` string, all in IST (`Asia/Kolkata`), since the wedding has one time zone. Strings avoid shifting the day when the server runs in UTC, and they still sort correctly. `rsvpDeadline` is a real instant, stored as a UTC `Date`.
- **Money.** Amounts are stored as whole paise in a 64-bit `long` (`amountPaise`), so 1,500.50 rupees is `150050`. No floating point.
- **Enums.** Stored as upper-case strings, such as `GUEST` or `PENDING`, and mapped to Java enums.
- **Field names.** camelCase, matching the Java fields.
- **Validation.** Spring validates on write with Jakarta Bean Validation, and the unique indexes below enforce the rules that need the database. There are no MongoDB `$jsonSchema` validators: Spring Data does not create them, and keeping a second copy of every rule in step is not worth it at this size.

## Relationships

&#91;embedded content: collections and references · arrows run from the field to the collection it names\]

Each arrow runs from a reference field to the collection it points to; the field names are under each collection's name. A membership ties a Google account to the wedding and, for an approved guest, to their guest-list entry.

## Collections

Each table lists the fields after `_id`. Required fields are marked with Yes. Every collection also has `createdAt`, and the ones people edit have `updatedAt`.

### weddings

Two documents: the real wedding and the demo.

| Field | Type | Required | Notes |
| --- | --- | --- | --- |
| `slug` | string | Yes | `real` or `demo`, unique |
| `brideName`, `groomName` | string | No | Empty until the admin fills them in. Shown inside the site only, never to signed-out visitors |
| `inviteCode` | string | Yes | 22-character random URL-safe token used in `/join/{inviteCode}`. Unique. Replaced when the admin rotates it |
| `rsvpDeadline` | Date | No | One deadline for the whole wedding (PRD A7) |
| `galleryShared` | boolean | Yes | Default `false`. Only the couple changes it |
| `galleryUpdatedAt` | Date | No | When the gallery was last shared or unshared |
| `readOnly` | boolean | Yes | `true` for the demo; every write to it is refused |

### users

One document per Google account that has signed in. Not scoped to a wedding.

| Field | Type | Required | Notes |
| --- | --- | --- | --- |
| `googleSub` | string | Yes | Google's stable account id, unique |
| `email` | string | Yes | Lower-case. Used to match pre-added guests and staff |
| `name` | string | Yes | From Google |
| `pictureUrl` | string | No | From Google |
| `lastLoginAt` | Date | Yes | Updated at each sign-in |

### memberships

Who has which role in a wedding, and their approval state.

| Field | Type | Required | Notes |
| --- | --- | --- | --- |
| `weddingId` | ObjectId | Yes |  |
| `email` | string | Yes | Lower-case. Lets the admin add staff before they ever sign in |
| `userId` | ObjectId | No | Empty until that email first signs in |
| `role` | enum | Yes | `ADMIN`, `COUPLE`, `PHOTOGRAPHER`, `GUEST` |
| `status` | enum | Yes | `PENDING`, `APPROVED`, `REJECTED` |
| `source` | enum | Yes | `ADMIN_EMAIL` (the admin, from the `ADMIN_EMAIL` setting), `ADDED_BY_ADMIN` (staff), `PRE_ADDED_GUEST` (email was on the guest list), `INVITE_LINK` (needed approval) |
| `guestId` | ObjectId | No | Set for an approved guest; points to their `guests` entry |
| `familyNote` | string | No | Up to 200 characters, typed by the guest on the pending screen |
| `decidedBy`, `decidedAt` | ObjectId, Date | No | Who approved or rejected, and when |

### guests

The guest list (PRD F2). One entry is a person or household.

| Field | Type | Required | Notes |
| --- | --- | --- | --- |
| `weddingId` | ObjectId | Yes |  |
| `name` | string | Yes |  |
| `email` | string | No | Lower-case Google email. If set, this guest is let in without approval on first sign-in through the invite link |
| `phone` | string | No |  |
| `side` | enum | Yes | `BRIDE` or `GROOM` |
| `invitedEventIds` | ObjectId\[\] | Yes | At least one event |
| `allowedCount` | int | Yes | Default 1, at least 1 |

### events

Four per wedding (PRD F1, F5).

| Field | Type | Required | Notes |
| --- | --- | --- | --- |
| `weddingId` | ObjectId | Yes |  |
| `type` | enum | Yes | `HALDI`, `SANGEET`, `WEDDING`, `RECEPTION`; one of each per wedding |
| `date` | string | Yes | `YYYY-MM-DD`, day of the event in IST. Date, time and venue may be empty only while the event is hidden |
| `startTime` | string | Yes | `HH:mm`, 24-hour |
| `venueName`, `venueAddress` | string | Yes |  |
| `mapUrl` | string | No |  |
| `youtubeUrl` | string | No | Checked to be a YouTube link |
| `youtubeVideoId` | string | No | Taken from `youtubeUrl` on save; the only stream field the public page reads |
| `hidden` | boolean | Yes | Default `false` |

### rsvps

One answer per guest per event (PRD F3).

| Field | Type | Required | Notes |
| --- | --- | --- | --- |
| `weddingId` | ObjectId | Yes |  |
| `guestId` | ObjectId | Yes |  |
| `eventId` | ObjectId | Yes | Must be in the guest's `invitedEventIds` |
| `attending` | boolean | Yes |  |
| `count` | int | Yes | 0 when not attending; 1 to `allowedCount` when attending |
| `updatedBy` | ObjectId | Yes | The guest, or the admin or couple who changed it |

No document means no reply yet.

### photos

Metadata for files stored in R2 (PRD F4).

| Field | Type | Required | Notes |
| --- | --- | --- | --- |
| `weddingId` | ObjectId | Yes |  |
| `eventId` | ObjectId | Yes |  |
| `uploaderId` | ObjectId | Yes | A `users` id |
| `uploaderName` | string | Yes | Copied at upload so the gallery needs no join |
| `objectKey`, `thumbKey` | string | Yes | `w/{weddingId}/full/{photoId}.jpg` and `w/{weddingId}/thumb/{photoId}.jpg` |
| `sizeBytes`, `width`, `height` | int | No | Filled when the upload completes |
| `status` | enum | Yes | `UPLOADING`, `READY`, `DELETED` |
| `deletedAt` | Date | No | Files are removed from R2 7 days after this |

### expenses

Admin and couple only (PRD F6).

| Field | Type | Required | Notes |
| --- | --- | --- | --- |
| `weddingId` | ObjectId | Yes |  |
| `eventId` | ObjectId | Yes |  |
| `description` | string | Yes | Up to 200 characters |
| `amountPaise` | long | Yes | Greater than 0 |
| `date` | string | Yes | `YYYY-MM-DD` |
| `paid` | boolean | Yes |  |
| `createdBy` | ObjectId | Yes |  |

### tasks

The admin's planning checklist (PRD F7).

| Field | Type | Required | Notes |
| --- | --- | --- | --- |
| `weddingId` | ObjectId | Yes |  |
| `title` | string | Yes | Up to 200 characters |
| `dueDate` | string | No | `YYYY-MM-DD` |
| `eventId` | ObjectId | No |  |
| `done` | boolean | Yes | Default `false` |
| `doneAt` | Date | No |  |

### wishes

The guestbook (PRD F8).

| Field | Type | Required | Notes |
| --- | --- | --- | --- |
| `weddingId` | ObjectId | Yes |  |
| `authorId` | ObjectId | Yes | A `users` id |
| `authorName` | string | Yes | Copied when posted |
| `message` | string | Yes | 1 to 500 characters, not only spaces |

## Indexes

Sixteen indexes cover every query the app runs; each one is declared on its Java class and created by Spring Data at startup. Unique indexes also enforce the rules the PRD states, such as one RSVP per guest per event.

| Collection | Index | Unique | Serves |
| --- | --- | --- | --- |
| `weddings` | `slug` | Yes | Loading the real or demo wedding |
| `weddings` | `inviteCode` | Yes | Opening an invite link |
| `users` | `googleSub` | Yes | Sign-in |
| `users` | `email` | No | Matching a new user to pre-added memberships |
| `memberships` | `weddingId, email` | Yes | One membership per email per wedding |
| `memberships` | `weddingId, userId` | Yes, only where `userId` exists | Loading the caller's role on every request |
| `memberships` | `weddingId, status, createdAt` | No | Pending requests list, oldest first |
| `guests` | `weddingId, email` | Yes, only where `email` is a string | No duplicate guest emails (PRD F2) |
| `guests` | `weddingId, name` | No | Guest list sorted by name |
| `events` | `weddingId, type` | Yes | One event of each type |
| `rsvps` | `guestId, eventId` | Yes | One answer per guest per event |
| `rsvps` | `weddingId, eventId` | No | Counts per event and the no-reply list |
| `photos` | `weddingId, status, eventId, createdAt` | No | Gallery pages, newest first, filtered by event |
| `photos` | `weddingId, uploaderId, status` | No | The 25-photo guest limit and "my photos" |
| `expenses` | `weddingId, eventId, date` | No | Expense list and totals per event |
| `wishes` | `weddingId, createdAt` | No | Guestbook, newest first |

`tasks` has no index beyond `_id`. A wedding has at most a few hundred tasks, so a scan on `weddingId` is fast enough. The `sessions` collection adds its own expiry index on `expireAt`.

## Key queries

Six queries carry most of the app's logic. Each one uses an index from the table above.

**Matching at sign-in and joining.** At every sign-in, after upserting the `users` document, the app looks for a membership in the real wedding with the user's email.

1. If a membership exists, the app fills in its `userId` and uses it as it is.
2. If not, but a `guests` entry has that email, the app creates an `APPROVED` membership with `source: PRE_ADDED_GUEST` and links its `guestId`. The guest gets in at once, with or without the invite link.
3. Otherwise the user has no membership. If they came through the invite link, `POST /api/join/{inviteCode}` finds the wedding by `inviteCode` and creates a `PENDING` membership with `source: INVITE_LINK`, and the guest waits for approval.

**RSVP counts per event.** One aggregation on `rsvps` returns attending people and not-attending replies per event. Invited people come from `guests` (the sum of `allowedCount` for guests invited to that event), and no-reply is invited guests minus those with an RSVP.

```javascript
db.rsvps.aggregate([
  { $match: { weddingId: W } },
  { $group: {
      _id: "$eventId",
      attendingPeople: { $sum: { $cond: ["$attending", "$count", 0] } },
      notAttendingReplies: { $sum: { $cond: ["$attending", 0, 1] } },
      replies: { $sum: 1 } } }
])
```

**Expense totals.** One aggregation on `expenses` groups by `eventId` and `paid` and sums `amountPaise`; the app adds the rows into per-event and grand totals, split into paid and unpaid.

**Gallery page.** Photos with `status: READY` for the wedding, optionally one `eventId`, sorted by `createdAt` newest first, 30 per page. Paging uses the last photo's `createdAt` and `_id` as the cursor, not `skip`, so pages stay fast as the gallery grows.

**Guest photo limit.** Before issuing upload URLs, the app counts the guest's photos with `status` of `UPLOADING` or `READY`. If that count plus the new files is over 25, the request is refused.

**Public stream.** The public page reads only `events.type` and `events.youtubeVideoId` for the real wedding: today's event with a link if there is one, otherwise the next upcoming event with a link. No other field leaves the database on that route.

## Data rules

**Deletes.** MongoDB does not enforce references, so the service layer does. Changes that touch more than one collection run in a transaction (`@Transactional`); the Atlas free cluster is a replica set, which supports transactions.

| When this is deleted or changed | The app also |
| --- | --- |
| A guest | Deletes their RSVPs and their guest membership, so they lose access |
| An event is removed from a guest's `invitedEventIds` | Deletes that guest's RSVP for the event |
| A photo | Sets `status: DELETED` and `deletedAt`; the hourly job removes the R2 files 7 days later |
| A staff member (photographer, couple) | Deletes the membership; their photos and wishes stay |
| An event | Not allowed: events are hidden, never deleted |
| An expense, task or wish | Deletes only that document |

**Seeding.** On first start, the app creates the real wedding with its four events marked `hidden`. Event date, time and venue may be empty while an event is hidden; the app refuses to unhide an event until they are filled in. It also adds the starter planning checklist (PRD A10). At every start, it makes sure `ADMIN_EMAIL` has the one approved `ADMIN` membership: it creates one if no admin exists yet, and re-approves it if needed. It changes nothing, and logs a warning, if another email is already the admin or `ADMIN_EMAIL` already has another role.

**Demo data.** A JSON file in the app's resources holds "Rahul's marriage": four events, about 40 guests with mixed RSVPs, about 20 photos, expenses, a partly ticked checklist and about 10 wishes. On start, the app loads it if the `demo` wedding does not exist. All demo names are made up. The demo photos are AI-generated images of no real person, uploaded once to R2 under the demo wedding's own prefix. Because the demo is `readOnly`, its data never changes and never mixes with the real wedding's.

**Sessions.** Login sessions live in a `sessions` collection, which is not one of the ten app collections. Each document has the session `_id`, `createdAt`, `lastAccessedAt`, `maxInactiveSeconds`, `expireAt` and the serialized session attributes (only our user id and the sign-in state, never Google's tokens). A TTL index on `expireAt` removes each session 30 days after last use.

**Backups.** A nightly GitHub Actions job runs `mongodump` and stores the archive in a separate private R2 bucket, keeping the last 14 nights. Restoring is `mongorestore` into a fresh database.

**Privacy requests.** When a guest asks to be removed (PRD privacy page), the admin deletes their guest entry, which removes their RSVPs and membership. The app then deletes their `users` document and wishes, and marks their photos deleted. Photos and wishes copy the uploader's name, so the copies go with them.
