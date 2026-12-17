# TaskFlow
Distributed job scheduler prototype. PostgreSQL is the durable priority queue; atomic claims with SKIP LOCKED allow multiple worker instances. Redis stores expiring worker heartbeats. Jobs have leases, up to three attempts, and delayed retries. The demo executes bounded SUM and SQUARE operations, not arbitrary user code.

## Run
Install Docker Desktop. Run `docker compose up --build` and open http://localhost:8081. Scale workers with `docker compose up --scale worker=3`. Submit jobs using the dashboard or POST /api/jobs with JSON `{"kind":"SUM","value":100,"priority":5}`. GET /api/jobs lists recent jobs. Stop with `docker compose down`.

## Tests
Java 21 and Maven: `mvn test`. Unit tests cover arithmetic, validation and retry policy. CI runs Maven verify. For manual integration testing, submit jobs concurrently, inspect status and results, and restart a worker. No automated database integration test or load benchmark is included. Maven and Docker were unavailable during generation, so build and runtime remain unverified.

## Design limits
At-least-once execution, not exactly once. Lease recovery can repeat work; operations are pure and bounded. Redis heartbeats are informational, not used for correctness. No authentication; bind only to localhost. Production requires authorization, secrets, metrics, migrations and integration testing. Independent portfolio project.

## Publish
Create an empty TaskFlow GitHub repository, then `git init`, `git add .`, `git commit -m "Initial TaskFlow prototype"`, `git branch -M main`, `git remote add origin https://github.com/YOUR_USERNAME/TaskFlow.git`, `git push -u origin main`.
