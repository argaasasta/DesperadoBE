COMPOSE := docker compose -f infra/docker-compose.yml

.DEFAULT_GOAL := help

.PHONY: help db stop-db down up run run-prod test build logs psql restart redis redis-cli kafka kafka-bash

## help: tampilkan daftar target
help:
	@awk '/^## /{sub(/^## /,""); print "  " $$0}' $(MAKEFILE_LIST)

## db: nyalakan Postgres (lokal)
db:
	$(COMPOSE) up -d db

## redis: nyalakan Redis (lokal)
redis:
	$(COMPOSE) up -d redis

## redis-cli: masuk ke shell Redis
redis-cli:
	$(COMPOSE) exec redis redis-cli

## kafka
kafka:
	$(COMPOSE) up -d kafka

## kafka-bash
kafka-bash:
	$(COMPOSE) exec kafka bash

## stop-db: matikan Postgres tanpa hapus data
stop-db:
	$(COMPOSE) stop db

## down: hentikan semua container (db + app + tunnel)
down:
	$(COMPOSE) down

## up: build & jalankan seluruh stack di Docker (app + db)
up:
	$(COMPOSE) up -d --build

## run: jalankan aplikasi via Gradle (butuh `make db redis` dulu)
run:
	./gradlew bootRun

## run: jalankan aplikasi via Gradle debug, butuh debug run di 5005
run-debug:
	./gradlew bootRun --debug-jvm

## run-prod: jalankan app dengan profile prod (DB dikarahkan ke localhost)
run-prod:
	SPRING_PROFILES_ACTIVE=prod \
	SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/desperadobe \
	./gradlew bootRun

## test: jalankan unit + integration test (pakai Testcontainers, tidak butuh DB)
test:
	./gradlew test

## build: compile + test + buat jar
build:
	./gradlew build

## logs: tail log container app
logs:
	$(COMPOSE) logs -f app

## psql: masuk ke shell Postgres
psql:
	$(COMPOSE) exec db psql -U postgres -d desperadobe

## restart: restart container app (setelah rebuild image)
restart:
	$(COMPOSE) restart app
