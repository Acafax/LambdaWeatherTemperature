package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.CityLocalizationDTO;
import org.example.dto.CityLocalizationResponseDTO;
import org.example.dto.MeteoAPIRequestDTO;
import org.example.exceptions.CityNotFoundException;
import org.example.exceptions.CityNotFoundException;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**The infrastructure layer responsible for HTTP communication with the external Open-Meteo API.
 * It handles native HTTP requests and maps the JSON response into Data Transfer Objects (DTOs) using Jackson
 *
 * Provides data for the {@link Service} layer.
 */
public class OpenMeteoController {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient client = HttpClient.newHttpClient();
    private final String baseUrl;
    private final String geocodingBaseUrl;

    public OpenMeteoController(String baseUrl, String geocodingBaseUrl){
        // Open Meteo Uri > https://api.open-meteo.com/v1/forecast?latitude=%2.2f&longitude=%2.2f&current=temperature_2m
        this.baseUrl=baseUrl;
        //https://geocoding-api.open-meteo.com/v1/search?name=
        this.geocodingBaseUrl= geocodingBaseUrl;
    }

    public MeteoAPIRequestDTO getTemperature(String cityName) {
        try{
            CityLocalizationDTO cityLocalization = getCityLocalization(cityName);

            String urlWithProperLocalization = String.format(Locale.US, baseUrl, cityLocalization.latitude(), cityLocalization.longitude());

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(urlWithProperLocalization))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request ,HttpResponse.BodyHandlers.ofString());
            return objectMapper.readValue(response.body(), MeteoAPIRequestDTO.class);


        } catch (IOException |InterruptedException e) {
            throw new RuntimeException("Failed to get weather data for city: " + cityName, e);
        }

    }

    private CityLocalizationDTO getCityLocalization(String cityName){
        try{
            System.out.println(cityName);
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(geocodingBaseUrl + prepareCityNameForUrl(cityName)))
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            CityLocalizationResponseDTO cityLocalizationResponseDTO = objectMapper.readValue(response.body(), CityLocalizationResponseDTO.class);

            if (cityLocalizationResponseDTO.results() == null) throw new CityNotFoundException("City with name:"+cityName+" Not Exit" );

            return new CityLocalizationDTO(
                    cityLocalizationResponseDTO.results().getFirst().name(),
                    cityLocalizationResponseDTO.results().getFirst().latitude(),
                    cityLocalizationResponseDTO.results().getFirst().longitude()
                    );

        } catch ( CityNotFoundException e) {
            throw new CityNotFoundException(e.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }

    private String prepareCityNameForUrl(String cityName){
        String trimmedName = cityName.trim();

        return URLEncoder.encode(trimmedName, StandardCharsets.UTF_8);
    }



}
