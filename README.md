# GuildNet — Docker Setup

Run the entire stack (PostgreSQL + Spring Boot API + Vue 3 UI) with a single command.

## Prerequisites

| Tool | Version |
|------|---------|
| Docker | 24+ |
| Docker Compose | v2 (ships with Docker Desktop) |

That's it. Java, Node, Maven, and npm are **not** needed on your machine — everything builds inside Docker.

---

## Project layout

```
gaming-social/               ← this directory
├── docker-compose.yml
├── .env.example
├── Makefile
├── gaming-social-api/       ← Spring Boot API
│   ├── Dockerfile
│   ├── .dockerignore
│   └── src/...
└── gaming-social-ui/        ← Vue 3 frontend
    ├── Dockerfile
    ├── .dockerignore
    ├── nginx.conf
    └── src/...
```

---

## Quickstart

```bash
# 1 — Clone or unzip both projects into this directory, then:
cd gaming-social

# 2 — Start everything (builds images on first run, ~2–3 min)
make

# Or without Make:
docker compose up -d --build
```

Once healthy:

| Service | URL |
|---------|-----|
| **UI** | <http://localhost:80> |
| **API** | <http://localhost:8080/api> |
| **Swagger UI** | <http://localhost:8080/swagger-ui.html> |
| **PostgreSQL** | `localhost:5432` (user: `postgres`, db: `gaming_social`) |

> **First boot** takes 40–60 s for the JVM to start and seed the game catalog.  
> The UI won't be reachable until the API passes its healthcheck.

---

## Configuration

All variables live in `.env`. A `.env.example` is provided with safe defaults — copy it to get started:

```bash
cp .env.example .env
```

Key variables:

| Variable | Default | Notes |
|----------|---------|-------|
| `POSTGRES_PASSWORD` | `postgres` | Change for anything internet-facing |
| `JWT_SECRET` | *(long default string)* | **Must** be changed in production |
| `UI_HOST_PORT` | `80` | Change to e.g. `3000` if port 80 is taken |
| `API_HOST_PORT` | `8080` | Change to e.g. `8081` if port 8080 is taken |

---

## Common commands

```bash
make up          # start everything (builds if needed)
make down        # stop all containers (data preserved)
make restart     # stop then start
make logs        # tail logs for all services
make logs-api    # tail Spring Boot logs only
make ps          # show running containers

make shell-api   # bash shell inside the API container
make shell-db    # psql shell inside the DB container

make reset       # wipe all data and start fresh  ⚠️ deletes DB
make build       # force-rebuild all images after code changes
```

Without Make, use `docker compose <command>` directly:

```bash
docker compose up -d --build
docker compose logs -f
docker compose down
docker compose down -v   # ⚠️ also removes volumes (wipes DB)
```

---

## Rebuilding after code changes

Edit code in `gaming-social-api/` or `gaming-social-ui/`, then:

```bash
make build   # rebuilds changed images
make up      # restarts with new images
```

Or in one step:

```bash
docker compose up -d --build
```

Docker's layer cache means only changed stages are rebuilt — typically the final app layer, not the dependency install layer.

---

## Persistent data

Two named Docker volumes store data across restarts:

| Volume | Contents |
|--------|----------|
| `guildnet_db_data` | PostgreSQL data directory |
| `guildnet_uploads_data` | User-uploaded avatars, screenshots, listing images |

They survive `make down` but are removed by `make reset` / `docker compose down -v`.

---

## Architecture

```
Browser
  │
  ▼
┌─────────────────────────┐
│  nginx (port 80)        │  guildnet-ui
│  Serves Vue SPA         │
│  /api/*   → proxy       │──────────┐
│  /ws/*    → proxy       │          │
│  /uploads/* → proxy     │          │
└─────────────────────────┘          │
                                      ▼
                          ┌─────────────────────────┐
                          │  Spring Boot (port 8080) │  guildnet-api
                          │  REST API + WebSockets   │
                          └────────────┬────────────┘
                                       │ JDBC
                                       ▼
                          ┌─────────────────────────┐
                          │  PostgreSQL (port 5432)  │  guildnet-db
                          │  gaming_social database  │
                          └─────────────────────────┘
```

All three containers share a Docker bridge network (`guildnet`) and communicate by service name. The only published ports are the ones you access from your browser.
