# AWS Lambda Weather Temperature Service

This project is a serverless AWS Lambda application that fetches the current temperature for any given city. The application first retrieves the city's geographical coordinates using the Open-Meteo Geocoding API, and then fetches the actual weather data. It then parses the result, classifies it into a category (e.g., Freezing, Cold, Mild, Warm, Hot), and returns the data in a structured JSON format.

## Architecture

The application is structured using Object-Oriented Design principles and Separation of Concerns. The data flows through the following layers:

**Technologies & Requirements:** The application requires **Java 21**. It uses the `aws-lambda-java-core` library for Lambda integration and Jackson (`jackson-databind`) for efficient JSON serialization and deserialization.

**Execution Flow:** `LambdaHandler` -> `Service` -> `OpenMeteoController`

**Data Parsing:** The external APIs return extensive JSON structures, but the application only requires a subset of this data. Instead of manually traversing tree structures like `JsonNode`, the project utilizes Data Transfer Objects (DTOs) for automatic response mapping. This approach significantly improves code readability.


## Performance Optimization (Cold Start)

To minimize AWS Lambda initialization times (Cold Starts), this application is built using **Vanilla Java** (Java's built-in `HttpClient` and basic libraries). By avoiding heavy frameworks like Spring Boot, the application results in a very lightweight `.jar` package. This drastically reduces the memory footprint and speeds up the Lambda's boot process.

## Testing

For reliable and isolated testing, the project utilizes **WireMock**.
Instead of making real HTTP network calls to the Open-Meteo API during test, WireMock simulates the external server. It intercepts the HTTP requests and serves a pre-prepared, stubbed JSON response (`meteoWroclawResponse.json`). This ensures that tests are deterministic, fast, and do not rely on external network connectivity or rate limits.

Furthermore, the test suite verifies input correctness and edge cases. It thoroughly tests the correct logic of distinguishing between cities, handling non-existent city inputs, and the accurate parsing of JSON results into DTOs.

## API Usage

The application is exposed via an AWS Lambda Function URL and acts as a HTTP endpoint.

### Endpoint

`GET https://7mzhhn3ohfww2o3a35i6xtqhpi0cdbye.lambda-url.eu-north-1.on.aws/?city-name=<cityName>`

**Query Parameters:**

| Parameter   | Type     | Required | Description |
| :---        | :---     | :---     | :---        |
| `city-name` | `string` | **Yes**  | The name of the city to map and fetch weather for. |

### Example Request (cURL)

```bash
curl -X GET "https://7mzhhn3ohfww2o3a35i6xtqhpi0cdbye.lambda-url.eu-north-1.on.aws/?city-name=paris"
```

### Example Response (200 OK)

```json
{
  "temperature": 18.5,
  "category": "Mild"
}
```

### Error Handling (400 Bad Request)

If the `city-name` parameter is omitted or empty, the API correctly responds with a validation error message:

```json
{
  "error": "Invalid input: Invalid url parameter, correct to '/?city-name='"
}
```

### Task 4

The current design follows the Single Responsibility Principle by separating the application flow (LambdaHandler), business logic (Service), and external API communication (OpenMeteoController).
This modularity provides a solid foundation for changes. However, the design currently limits seamless provider switching because the Service class is strongly coupled to the concrete OpenMeteoController implementation.
Adding a new provider like OpenWeather would require modifying the inner code of the Service class, which violates the Open-Closed Principle.

If I had more time, I would create interface (WeatherClient) with a single method 'getTemperature(cityName)' , which specific weather controllers would implement.
I would also introduce a common domain-level Data Object mapping, and add more weather details in the response, such as humidity or probability of precipitation.