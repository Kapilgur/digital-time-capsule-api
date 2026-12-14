.PHONY: up down reset logs test build ps
up:
	docker compose up --build -d
down:
	docker compose down
reset:
	docker compose down -v --remove-orphans
logs:
	docker compose logs -f api
ps:
	docker compose ps
build:
	docker compose build
test:
	docker build --target build -t digital-time-capsule-api-noauth-test .
