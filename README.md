# API Uptime Monitor

A Spring Boot service for monitoring HTTP endpoints, recording ping history, and tracking outages. It uses PostgreSQL for monitor state and history, and exposes a REST API with interactive Swagger documentation.

## Features

- Checks active URLs in the background every 10 seconds and respects each monitor's configured check interval.
- Uses Java 21 Virtual Threads to run due HTTP checks concurrently.
- Opens an incident after three consecutive failed checks and resolves it when the monitor recovers.
- Sends optional webhook alerts only on incident state changes (`UP → DOWN` and `DOWN → UP`).
- Provides recent ping logs and aggregate uptime, latency, ping, and open incident summaries.
- Includes manual ping, monitor CRUD, incident history, and OpenAPI/Swagger UI.

## Architecture

```mermaid
flowchart LR
    Scheduler[10-second PingScheduler] -->|active, due monitors| PostgreSQL[(PostgreSQL)]
    Scheduler -->|submit each due check| VirtualThreads[Virtual Thread Executor]
    VirtualThreads --> PingService[PingService]
    PingService -->|HTTP check| RestClient[RestClient]
    RestClient --> Target[Monitored URL]
    PingService -->|save ping log and monitor state| PostgreSQL
    PingService --> IncidentService[IncidentService]
    IncidentService -->|open after 3 failures / resolve on recovery| PostgreSQL
    IncidentService -->|state change only| AlertService[AlertService]
    AlertService -->|optional JSON POST| Webhook[Alert Webhook]
    AlertService -.->|when webhook URL is blank, log alert| Logs[Application Logs]
```

## Quick start

### Requirements

- Java 21
- Docker with the Docker Compose plugin, or a reachable PostgreSQL instance

### Configure PostgreSQL and environment

From the project root, copy `.env.example` to `.env` and set the database values. For the included Compose service, use a database named `uptime_monitor`:

```dotenv
DB_URL=jdbc:postgresql://localhost:5432/uptime_monitor
DB_USERNAME=uptime
DB_PASSWORD=change-this-password
ALERT_WEBHOOK_URL=
OPENAI_API_KEY=
```

Start PostgreSQL:

```bash
docker compose up -d postgres
```

The backend imports the root `.env` from `backend/` through `spring.config.import`. Leave `ALERT_WEBHOOK_URL` blank to log state-change alerts locally, or set it to an HTTP webhook URL. `OPENAI_API_KEY` is optional; without it, incident summaries use the deterministic rule-based fallback.

For an existing PostgreSQL server, create a database and user, then set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` to match that server.

### Run the API

From the `backend` directory:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)  
OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

## API

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/monitors` | Create a monitor with `name`, `url`, and `checkIntervalSeconds`. |
| `GET` | `/api/monitors` | List monitors. |
| `GET` | `/api/monitors/{id}` | Get one monitor. |
| `DELETE` | `/api/monitors/{id}` | Delete a monitor and its ping logs and incidents. |
| `POST` | `/api/monitors/{id}/ping` | Run an immediate ping. |
| `GET` | `/api/monitors/{id}/logs?limit=50` | Get recent ping logs; `limit` is capped at 200. |
| `GET` | `/api/monitors/{id}/summary?hours=24` | Get uptime, average latency, ping counts, and open incident count for a time window. |
| `GET` | `/api/monitors/{id}/incidents` | Get incident history, newest first. |
| `GET` | `/api/monitors/{id}/incidents/{incidentId}/ai-summary` | Summarize an incident using AI when configured, otherwise rule-based analysis from the 10 most recent pings. |

All endpoints are also documented in Swagger UI. Unknown monitor IDs return `404 Not Found`.
