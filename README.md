# Make My Marriage

A website that runs one wedding: events, guests, RSVPs, photos, live stream, expenses, planning checklist and guestbook, plus a read-only demo wedding, "Rahul's marriage".

It is one Spring Boot app with the React build inside it, backed by MongoDB and Cloudflare R2. The design lives in [docs/](docs/):

- [Product requirements](docs/Make-My-Marriage-PRD.md)
- [System design](docs/Make-My-Marriage-System-Design.md)
- [Database design](docs/Make-My-Marriage-Database-Design.md)
- [API design](docs/Make-My-Marriage-API-Design.md)

## Repository layout

| Folder | What it holds |
| --- | --- |
| `backend/` | Spring Boot 4.2, Java 25, Maven. One package per feature under `com.makemymarriage`. |
| `frontend/` | React with Vite and TypeScript, Tailwind CSS. |
| `design/stitch/` | The Google Stitch designs the pages are built from. |
| `docs/` | The design documents. |
| `docker-compose.yml` | Local MongoDB (a single-node replica set). |
| `Dockerfile` | Builds the React app and the jar into one image for Render. |

## Run locally

You need Java 25, Node 24 and Docker Desktop.

1. Start MongoDB:

   ```sh
   docker compose up -d
   ```

2. Start the backend on http://localhost:8080. `spring-boot:run` turns on the `local` profile.

   ```sh
   cd backend
   cp .env.example .env   # first time only; fill in values as later phases need them
   ./mvnw spring-boot:run
   ```

3. Start the frontend on http://localhost:5173, in a second terminal:

   ```sh
   cd frontend
   npm install            # first time only
   npm run dev
   ```

Open http://localhost:5173. Port 8080 serves only the API locally; opening a page there redirects to 5173. Vite proxies `/api`, `/oauth2`, `/login/oauth2`, `/logout` and `/actuator` to Spring Boot, so the browser sees one origin, as in production.

To stop MongoDB, run `docker compose down` (add `-v` to delete its data).

## Tests and builds

```sh
cd backend && ./mvnw verify                      # backend tests and jar
cd frontend && npm run lint && npm run build     # frontend checks
docker build -t make-my-marriage .               # the production image
```

GitHub Actions runs the backend and frontend checks on every pull request and push to `main`.

## Configuration

Settings are in `backend/src/main/resources/application.yml`, with a `local` and a `prod` profile. Secrets never go in the repo: locally they sit in `backend/.env` (ignored by git), and on Render they are environment variables. See the [system design](docs/Make-My-Marriage-System-Design.md#deployment) for the full list.
