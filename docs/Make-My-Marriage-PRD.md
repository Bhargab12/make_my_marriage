# Make My Marriage: Product Requirements

Dec 4, 2026 · @Bhargab · Updated Dec 10, 2026

## Overview

Make My Marriage is a simple website that runs one wedding at a time: its events, guests, RSVPs, photos, live stream, expenses, planning checklist and guestbook. It is a portfolio project that will also be used publicly by real couples, so it must be simple, reliable and safe with guest data.

**Goals**

- Give guests one place to see the events, RSVP, watch the stream, view photos and leave wishes.
- Give the bride, groom and admin one place to track guests, RSVPs, expenses and planning tasks.
- Show the whole product working through a demo wedding, "Rahul's marriage".

**Principles**

- One wedding per site. There is no multi-wedding or multi-tenant support.
- Keep it simple. Every feature does the smallest useful thing; no feature is added beyond the confirmed list.
- Private by default. Guest data, photos and expenses are visible only to the roles listed below.

**Stack:** Spring Boot (Java 25) with a React front end, MongoDB and Cloudflare R2; see the [system design](Make-My-Marriage-System-Design.md). This document covers requirements only, not design or code.

## Roles and permissions

Five kinds of people use the site. Everyone signs in with Google; the site matches their Google email to a role the admin assigned or to the guest list.

- **Admin:** the wedding manager. Sets up and manages everything.
- **Bride and groom:** see everything, including expenses. Share the photo gallery with guests.
- **Photographer:** uploads photos.
- **Guest:** someone on the guest list, or someone the admin or bride and groom approved after they opened the invitation link (A13). Signs in with Google, RSVPs, uploads and views photos, writes in the guestbook.
- **Visitor:** Anyone not signed in, or signed in but not yet approved as a guest. Visitors see only the landing page, the sign-in page and the public live stream page (A1).

| Feature | Admin | Bride and groom | Photographer | Guest | Visitor |
| --- | --- | --- | --- | --- | --- |
| See events (date, time, venue) | Edit | Edit | View | View | No (A1) |
| Guest list and counts | Edit | Edit | No | Own entry only | No |
| RSVP | View all, edit any | View all, edit any | No | Own RSVP | No |
| Upload photos | Yes | Yes | Yes | Yes | No |
| View gallery | Yes | Yes | Yes | After it is shared | No |
| Share gallery | No (A2) | Yes | No | No | No |
| Delete photos | Yes | Yes | Own photos | Own photos | No |
| Live stream link | Edit | Edit | View | View | Watch only, via the public stream page (A3) |
| Expenses | Edit | Edit | No | No | No |
| Planning checklist | Edit | View (A4) | No | No | No |
| Guestbook | Write, delete any | Write, delete any | Write, delete own | Write, delete own | No |
| Manage roles and users | Yes | No | No | No | No |

Codes such as (A1) point to assumptions listed at the end of this document.

## Features

Eight features make up the product, plus the demo wedding described in the next section. Each has user stories and acceptance criteria (AC) a tester can check.

### F1. Events

The wedding has four events: haldi, sangeet, wedding and reception. Each has a date, start time and venue.

**User stories**

- As the admin, I want to set the date, time and venue of each event so guests know where to be.
- As a guest, I want to see the events I am invited to in date order.

**Acceptance criteria**

1. The four events exist by default; the admin cannot add new event types (A5).
2. The admin or bride and groom can edit each event's date, start time, venue name, venue address and an optional map link.
3. The admin can hide an event the wedding does not have (for example, no haldi).
4. Events are shown in date and time order.
5. A guest sees only the events they are invited to.
6. Saving an event with no date, time or venue shows an error and does not save.

### F2. Guest list and counts

The admin keeps one guest list. Each entry is a household or person, with the events they are invited to and how many people are coming.

**User stories**

- As the admin, I want to add guests and choose which events each is invited to.
- As the bride and groom, I want to see how many people are invited and attending each event.

**Acceptance criteria**

1. A guest entry has: name, Google email, phone (optional), side (bride or groom), invited events, and number of people allowed (default 1).
2. The admin or bride and groom can add, edit and remove guests.
3. The Google email must be unique; a duplicate shows an error.
4. For each event the site shows: invited (people), attending, not attending, no reply yet.
5. Counts update as soon as an RSVP is saved.
6. The admin can import guests from a CSV file with the same fields (A6).

### F3. RSVP

Guests reply yes or no for each event they are invited to.

**User stories**

- As a guest, I want to say yes or no for each event and how many of my party will come.
- As the admin, I want to see who has not replied so I can follow up.

**Acceptance criteria**

1. After signing in, a guest sees each invited event with Yes and No options.
2. On Yes, the guest enters the number attending, from 1 up to their allowed number.
3. A guest can change their RSVP until the RSVP deadline the admin sets (A7).
4. After the deadline, the RSVP is read-only for the guest; the admin can still change it.
5. The admin sees a list of guests with no reply, per event.
6. A person whose email is not on the guest list can ask to join through the invitation link, and sees "Waiting for approval" until the admin or bride and groom approve them (A13). Someone who is rejected, or who signs in without the link, sees a message that they are not invited, and no RSVP form.

### F4. Photo gallery

The photographer and guests upload photos. Guests can see the gallery only after the bride and groom share it.

**User stories**

- As the photographer, I want to upload many photos at once, tagged by event.
- As a guest, I want to upload my own photos from the wedding.
- As the bride and groom, I want to choose when guests can see the gallery.
- As an invited guest, I want to view and download photos once they are shared.

**Acceptance criteria**

1. The admin, bride and groom, photographer and guests can upload JPG, PNG or HEIC photos, up to 15 MB each. Each guest can upload up to 25 photos; the photographer, admin and bride and groom have no limit. The browser shrinks each photo to about 2000 px (about 1 MB) before upload (A8).
2. Each photo is tagged with an event and shows who uploaded it.
3. Before sharing, only the admin, bride and groom and photographer can see the gallery. Guests see "Photos coming soon" and can still upload.
4. The bride or groom presses Share gallery. The site then shows a gallery link that can be sent to guests.
5. Opening the link asks for Google sign-in. Only approved guests can view; everyone else sees "You are not invited".
6. The bride or groom can unshare the gallery, which hides it from guests again.
7. Photos can be filtered by event.
8. An uploader can delete their own photos; the admin and bride and groom can delete any photo.
9. Guests can download single photos.

### F5. Live stream

The wedding page shows a YouTube live stream for those who cannot attend.

**User stories**

- As the admin, I want to paste a YouTube link for an event so guests can watch online.
- As a guest, I want to watch the stream on the site without searching for it.

**Acceptance criteria**

1. The admin or bride and groom can add one YouTube link per event.
2. A link that is not a YouTube URL shows an error and is not saved.
3. Signed-in guests see the video embedded on that event's page. The site also has one public stream page, open without sign-in, so relatives not on the guest list can watch.
4. The public stream page shows only the video and the event name. It shows no couple names, dates, venues or other wedding details. If no link is set, it says "No live stream right now".
5. The site does not host or record video; it only embeds YouTube.

### F6. Expenses

The admin and bride and groom track money spent for each event, with totals.

**User stories**

- As the bride and groom, I want to see what each event cost and the total for the wedding.
- As the admin, I want to log each expense as it happens.

**Acceptance criteria**

1. An expense has: event, description, amount in rupees, date, and paid or unpaid.
2. The admin or bride and groom can add, edit and delete expenses.
3. The site shows a total for each event and a grand total, split into paid and unpaid.
4. Amounts must be positive numbers; anything else shows an error.
5. Only the admin and bride and groom can see expenses; any other role gets an access denied page.
6. There is no budget or vendor tracking (A9).

### F7. Planning checklist

The admin keeps a to-do list for planning the wedding.

**User stories**

- As the admin, I want a list of planning tasks I can tick off so nothing is forgotten.

**Acceptance criteria**

1. A task has: title, optional due date, optional event, and done or not done.
2. The admin can add, edit, tick, untick and delete tasks.
3. Tasks not done are listed first, sorted by due date; tasks past their due date are highlighted.
4. The page shows progress, for example "12 of 30 done".
5. A new wedding starts with a short starter list of common tasks the admin can edit or delete (A10).

### F8. Guestbook

Guests leave wishes for the couple.

**User stories**

- As a guest, I want to write a wish for the couple.
- As the bride and groom, I want to read all the wishes in one place.

**Acceptance criteria**

1. A signed-in guest can post a message of up to 500 characters; it shows their name and the date.
2. Messages appear newest first, visible to all signed-in guests and roles.
3. A guest can delete their own message; the admin and bride and groom can delete any message.
4. Empty messages are rejected.

## Demo wedding: Rahul's marriage

The demo lets recruiters and new couples try every feature without touching real data. It is a read-only area inside the same site, filled with sample data for "Rahul's marriage" (A11).

**User stories**

- As a recruiter, I want to click "Try the demo" and see the whole product in under a minute.
- As a visitor, I want to switch between roles to see what the admin, the couple, the photographer and a guest each see.

**Acceptance criteria**

1. After Google sign-in with any account, a "Try the demo" button opens the demo. Being on the guest list is not needed for the demo.
2. The demo has: all four events with dates, times and venues; about 40 sample guests with mixed RSVPs; about 20 sample photos tagged by event; a sample YouTube link; expenses for each event with totals; a planning checklist partly ticked; and about 10 guestbook wishes.
3. A role switcher at the top lets the visitor view the demo as admin, bride and groom, photographer or guest.
4. A clear banner on every demo page says "Demo: Rahul's marriage. Changes are not saved."
5. In the demo, forms can be filled but nothing is saved; saving shows "This is a demo".
6. Demo data never mixes with the real wedding's data.
7. All sample names and numbers are made up, and the sample photos are AI-generated; no real person's data or likeness is used.

## Out of scope

These are not part of this version. They may come later but are not designed for now.

- Vendor list (caterers, decorators and similar), including vendor payments.
- Guest travel and stay (transport, hotel rooms, pickups).
- More than one wedding per site, or a sign-up for couples to create their own wedding.
- Sign-in other than Google (email and password, phone OTP).
- Sending invitations by email, SMS or WhatsApp from the site.
- Hosting or recording video; the live stream is a YouTube embed only.
- Online payments, gifts or registries.
- A mobile app.

## Non-functional requirements

These are kept light to match a simple product.

- **Desktop first:** pages are built for desktop browsers, 1280 px wide and up. Phone layouts are deferred (decided 11 December 2026); the phone designs are kept in `design/stitch/` for when they are picked up.
- **Sign-in:** Google sign-in only (OAuth 2.0). The site stores the guest's name and email, nothing more from Google.
- **Access control:** every page and API checks the user's role on the server, not only in the browser.
- **Photo privacy:** photo files are served only to signed-in users allowed to see them; direct file links do not work for others.
- **Speed:** pages load in under 3 seconds on a normal 4G connection; photos show as thumbnails first.
- **Data safety:** a daily backup of the database and photos.
- **Privacy:** a short privacy page explains what data is stored and how a guest can ask for it to be deleted.
- **Language:** English only for this version (A12).

## Assumptions and open questions

The feature list left a few details open. I filled them with the simplest choice; each can be changed.

| Code | Assumption |
| --- | --- |
| A1 | Decided: the whole site needs Google sign-in. Visitors who are not signed in see only a landing page that describes the product and offers the demo, and the sign-in page. Neither shows the real wedding's couple names, dates or any other detail; any example data is the made-up demo wedding. The public stream page is the one other exception. Updated 11 December 2026 to add the landing page. |
| A2 | Only the bride and groom can share or unshare the gallery, not the admin. |
| A3 | Decided: the live stream is public, on one page that needs no sign-in and shows only the video. |
| A4 | The bride and groom can view the planning checklist but only the admin edits it. |
| A5 | The four event types are fixed; events can be hidden but no new types are added. |
| A6 | Guests can be imported from a CSV file, to save typing a long list. |
| A7 | The admin sets one RSVP deadline for the whole wedding. |
| A8 | Decided: upload limits are 15 MB per photo and 25 photos per guest; the photographer, admin and bride and groom have no limit. |
| A9 | Expenses are in Indian rupees only, with no budget limits. |
| A10 | A new wedding starts with a short editable starter checklist. |
| A11 | Decided: the demo lives in the same site as a read-only area, kept apart from the real wedding's data. Any Google account can open it after sign-in. |
| A12 | The site is in English only. |
| A13 | Decided: guests can also join through the invitation link `/join/{code}`. A guest whose email the admin added beforehand gets in at once, with or without the link; anyone else waits until the admin or bride and groom approve them. This stops a forwarded link from giving access. |

**Open questions:** none. Bhargab answered the three open questions on 4 December 2026 (A1, A3, A11). A13 was added on 10 December 2026 to match the system design.
