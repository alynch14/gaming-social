# ─────────────────────────────────────────────────────────────────
# GuildNet — Makefile
# Wraps docker compose for convenience.  All commands run from this
# directory (the one containing docker-compose.yml).
#
# Usage:
#   make          → same as `make up`
#   make build    → build (or rebuild) all images
#   make up       → start everything in the background
#   make down     → stop and remove containers (data volumes kept)
#   make restart  → stop then start
#   make logs     → tail logs for all services
#   make logs-api → tail API logs only
#   make logs-ui  → tail UI logs only
#   make logs-db  → tail DB logs only
#   make ps       → show running containers and their ports
#   make shell-api→ open a bash shell in the API container
#   make shell-db → open a psql shell in the DB container
#   make clean    → remove containers AND named volumes (wipes DB!)
#   make reset    → clean then up (fresh start)
# ─────────────────────────────────────────────────────────────────

COMPOSE = docker compose
ENV_FILE = .env

# Create .env from .env.example if it doesn't exist yet
$(ENV_FILE):
	@echo "→ .env not found — copying from .env.example"
	@cp .env.example .env
	@echo "→ Edit .env if you want to change passwords or ports, then re-run make."

.PHONY: default build up down restart logs logs-api logs-ui logs-db \
        ps shell-api shell-db clean reset help

default: up

## Build all Docker images (or rebuild after code changes)
build: $(ENV_FILE)
	$(COMPOSE) build --no-cache

## Start all services in the background
up: $(ENV_FILE)
	$(COMPOSE) up -d --build
	@echo ""
	@echo "  ✓ GuildNet is starting up."
	@echo ""
	@echo "    UI  → http://localhost:$$(grep UI_HOST_PORT .env | cut -d= -f2)"
	@echo "    API → http://localhost:$$(grep API_HOST_PORT .env | cut -d= -f2)/api"
	@echo "    Swagger → http://localhost:$$(grep API_HOST_PORT .env | cut -d= -f2)/swagger-ui.html"
	@echo ""
	@echo "  Run 'make logs' to watch startup, or 'make ps' to see container status."

## Stop all services (preserves volumes/data)
down:
	$(COMPOSE) down

## Restart all services
restart: down up

## Tail logs for all services (Ctrl-C to stop)
logs:
	$(COMPOSE) logs -f

## Tail API logs only
logs-api:
	$(COMPOSE) logs -f api

## Tail UI logs only
logs-ui:
	$(COMPOSE) logs -f ui

## Tail DB logs only
logs-db:
	$(COMPOSE) logs -f db

## Show running containers with ports
ps:
	$(COMPOSE) ps

## Open a shell in the API container
shell-api:
	$(COMPOSE) exec api sh

## Open psql in the DB container
shell-db:
	$(COMPOSE) exec db psql -U $$(grep POSTGRES_USER .env | cut -d= -f2) \
	    -d $$(grep POSTGRES_DB .env | cut -d= -f2)

## Remove containers AND named volumes — THIS WIPES THE DATABASE
clean:
	$(COMPOSE) down -v
	@echo "→ All containers and volumes removed."

## Full reset: wipe everything and start fresh
reset: clean up

## Print this help
help:
	@grep -E '^##' Makefile | sed 's/## /  /'
