# Weather App

A small REST API built with **Spring Boot** that fetches current weather data from the
[OpenWeatherMap API](https://openweathermap.org/) and stores every search in a
**PostgreSQL** database. It exposes one endpoint to look up the weather for a city and
another to list past searches.

## Features

- `GET /api/weather?city={cityName}` — fetches current weather for a city and saves the search.
- `GET /api/weather/history` — returns all past searches, most recent first.
- A simple web UI at <http://localhost:8080/> (plain HTML/CSS/JS).
- Clean JSON responses via dedicated DTOs.
- Global exception handling with proper HTTP status codes.

## Tech Stack

- Java 17
- Spring Boot 3.x (Web, Data JPA)
- Maven
- PostgreSQL
- Spring `RestTemplate` (OpenWeatherMap integration)
- Plain HTML/CSS/JavaScript frontend (no frameworks)

## Prerequisites

- **Java 17**
- **Maven** (or use the `./mvnw` wrapper if present)
- **PostgreSQL** (running locally)
- A free **OpenWeatherMap API key** (see below)

## Project Structure

```
src/main/java/com/example/weatherapp/
├── WeatherApplication.java          # Main entry point
├── controller/                      # REST endpoints
├── service/                         # Business logic + external API calls
├── repository/                      # Spring Data JPA repositories
├── model/                           # JPA entities (SearchHistory)
├── dto/                             # OpenWeatherMap + own response/error DTOs
├── config/                          # RestTemplate bean configuration
└── exception/                       # Custom exceptions + global handler

src/main/resources/static/           # Frontend served at http://localhost:8080/
├── index.html
├── style.css
└── script.js
```

## 1. Get a Free OpenWeatherMap API Key

1. Go to <https://openweathermap.org/> and create a free account.
2. After logging in, open the **API keys** tab in your account dashboard.
3. Copy the default key (or generate a new one).
4. Note: a brand-new key can take a little while (up to ~2 hours) to become active.

## 2. Set Up PostgreSQL

Make sure PostgreSQL is installed and running, then create a database:

```sql
CREATE DATABASE weatherdb;
```

The table (`search_history`) is created automatically by Hibernate on startup
(`spring.jpa.hibernate.ddl-auto=update`).

## 3. Configure Environment Variables

Secrets and connection settings are read from environment variables (with local
defaults for the database). Set at least the API key:

```bash
export OPENWEATHER_API_KEY=your_api_key_here

# Optional — override the defaults if needed:
export OPENWEATHER_API_URL=https://api.openweathermap.org/data/2.5/weather
export DB_URL=jdbc:postgresql://localhost:5432/weatherdb
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
```

On Windows (PowerShell):

```powershell
$env:OPENWEATHER_API_KEY="your_api_key_here"
```

## 4. Run the App

```bash
./mvnw spring-boot:run
# or, if Maven is installed globally:
mvn spring-boot:run
```

The app starts on <http://localhost:8080>.

## Frontend / UI

Once the app is running, open <http://localhost:8080/> in your browser to use the
simple weather UI. Type a city name and click **Search** (or press Enter) to see the
current temperature, "feels like", humidity, weather description, and wind speed.
The page is served automatically by Spring Boot from `src/main/resources/static/`
and calls the `GET /api/weather?city={city}` endpoint under the hood.

## API Endpoints

| Method | Endpoint                        | Description                                |
|--------|---------------------------------|--------------------------------------------|
| GET    | `/api/weather?city={cityName}`  | Current weather for a city (saves search). |
| GET    | `/api/weather/history`          | All past searches, most recent first.      |

## Example Requests & Responses

### Get weather for a city

```bash
curl "http://localhost:8080/api/weather?city=London"
```

Response:

```json
{
  "city": "London",
  "temperature": 12.4,
  "feelsLike": 11.8,
  "humidity": 76,
  "description": "broken clouds",
  "windSpeed": 4.1
}
```

### Get search history

```bash
curl "http://localhost:8080/api/weather/history"
```

Response:

```json
[
  {
    "id": 2,
    "cityName": "Paris",
    "temperature": 15.2,
    "searchedAt": "2026-06-19T14:32:10.123"
  },
  {
    "id": 1,
    "cityName": "London",
    "temperature": 12.4,
    "searchedAt": "2026-06-19T14:30:05.456"
  }
]
```

### Error response (city not found)

```bash
curl "http://localhost:8080/api/weather?city=NotARealCity"
```

```json
{
  "timestamp": "2026-06-19T14:35:00.000",
  "status": 404,
  "error": "City Not Found",
  "message": "City not found: NotARealCity"
}
```

## Notes

- The OpenWeatherMap request uses `units=metric`, so temperatures are in **Celsius**
  and wind speed is in **metres/second**.
- The API key is never committed — it is injected via the `OPENWEATHER_API_KEY`
  environment variable.
