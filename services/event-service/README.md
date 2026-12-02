# Event Service

Spring Boot event catalogue microservice backed by Spring Data JPA
and PostgreSQL. It manages movie and concert listings and provides
REST APIs for retrieving and filtering event information.

## Requirements

- Java 21
- Maven 3.9+
- PostgreSQL
- Configured database environment variables

## Run

```bash
mvn spring-boot:run
```

Service URL: `http://localhost:8081`

## Endpoints

- `GET /api/events` — Retrieve all events. Supports filtering by
  city and category.
- `GET /api/events/{id}` — Retrieve event details by ID.
- `GET /actuator/health` — Health check.

## Test via API Gateway (:8080)

```bash
curl http://localhost:8080/api/events
curl "http://localhost:8080/api/events?city=Dublin&category=MOVIE"
curl http://localhost:8080/api/events/1
```

## Database

The Event Service uses PostgreSQL to store event information,
including:

- Event ID and title
- Category and city
- Venue
- Description
- Duration
- Genres
- Ratings and vote counts
- Ticket price
- Poster and backdrop URLs
- Available formats and languages

Database connection details are configured through environment
variables.

## Data Seeding

On startup, `DataInitializer` checks whether the events table
is empty. If it is empty, the following five sample events
are inserted:

| Event ID | Title | Category | City |
|----------|-------|----------|------|
| `1` | Interstellar | Movie | Dublin |
| `2` | Coldplay: Music of the Spheres | Concert | Dublin |
| `movie-001` | Inception | Movie | Dublin |
| `concert-001` | Ed Sheeran Live | Concert | Dublin |
| `movie-002` | Dune: Part Two | Movie | Cork |

Existing records are not overwritten during application startup.

## Image Assets

The application currently uses Unsplash images for event posters
and backdrop images. Image URLs are stored in the event records.

Additional display metadata is maintained in the frontend to
support search results and homepage spotlight content.

## Updating Existing Event Listings

For a fresh database, `DataInitializer` automatically inserts
the updated sample events.

For an existing database, execute the following SQL script
against the `hail_mary` PostgreSQL database:

```text
sql/update_event_listings.sql
```

The script updates:

- Event titles
- Event descriptions
- Movie durations
- Event genres

The script preserves:

- Existing event IDs
- Ticket prices
- Cities and venues
- Existing booking relationships
- Database table structure

No database reset or table recreation is required.

## Demonstration Data

Movie screenings, concert listings, ratings, ticket prices and
showtimes are sample data used for the Hail Mary academic project.

The listings do not represent actual scheduled screenings or
concerts.

## Project

Hail Mary - Online Movie and Event Ticket Booking System

MSc Computing (Advanced Software Development)

Technological University Dublin