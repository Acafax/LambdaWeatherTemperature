# AWS Lambda Weather Temperature Service

This project is a serverless AWS Lambda application that fetches the current temperature in Wrocław from the Open-Meteo API, classifies it into a category (e.g., Freezing, Cold, Mild, Warm, Hot), and returns the data in a structured JSON format.

## Architecture

The application is structured using Object-Oriented Design principles and Separation of Concerns. The data flows through the following layers:

**Execution Flow:** `LambdaHandler` -> `Service` -> `OpenMeteoController`


## Performance Optimization (Cold Start)

To minimize AWS Lambda initialization times (Cold Starts), this application is built using **Vanilla Java** (Java's built-in `HttpClient` and basic libraries). By avoiding heavy frameworks like Spring Boot, the application results in a very lightweight `.jar` package. This drastically reduces the memory footprint and speeds up the Lambda's boot process.

## Testing

For reliable and isolated testing, the project utilizes **WireMock**.
Instead of making real HTTP network calls to the Open-Meteo API during test, WireMock simulates the external server. It intercepts the HTTP requests and serves a pre-prepared, stubbed JSON response (`meteoWroclawResponse.json`). This ensures that tests are deterministic, fast, and do not rely on external network connectivity or rate limits.

