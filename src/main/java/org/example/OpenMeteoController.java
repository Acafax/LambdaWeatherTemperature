package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.MeteoAPIRequestDTO;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**The infrastructure layer responsible for HTTP communication with the external Open-Meteo API.
 * It handles native HTTP requests and maps the JSON response into Data Transfer Objects (DTOs) using Jackson
 *
 * Provides data for the {@link Service} layer.
 */
public class OpenMeteoController {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient client = HttpClient.newHttpClient();
    private final String baseUrl;

    public OpenMeteoController(String baseUrl){
        this.baseUrl=baseUrl;
    }

    public MeteoAPIRequestDTO getTemperature() {
        try{
            // Wroclaw Uri
            URI uri = URI.create(baseUrl);

            HttpRequest httpRequest = HttpRequest.newBuilder().uri(uri).build();

            HttpResponse<String> response = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            return objectMapper.readValue(response.body(), MeteoAPIRequestDTO.class);


        }catch (IOException | InterruptedException e){
            throw new RuntimeException("Failed to get weather data");
        }

    }




}
