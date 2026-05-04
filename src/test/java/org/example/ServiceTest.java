package org.example;

import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.example.dto.WeatherResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@WireMockTest(httpPort = 8081)
public class ServiceTest {

    private Service service;

    @BeforeEach
    void setUp(){
        service = new Service(new OpenMeteoController("http://localhost:8081/v1/forecast?latitude=%2.2f&longitude=%2.2f&current=temperature_2m", "http://localhost:8081/v1/search?name="));
    }

    private String readJsonFile(String fileName) throws Exception {
        return new String(
                getClass().getClassLoader()
                        .getResourceAsStream(fileName)
                        .readAllBytes()
        );
    }

    @BeforeEach
    void setUpStubs() throws Exception {
        // Geocoding stubs
        stubFor(get(urlEqualTo("/v1/search?name=Wroclaw"))
                .willReturn(aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody(readJsonFile("wroclawGeocoding.json"))));

        stubFor(get(urlEqualTo("/v1/search?name=Warsaw"))
                .willReturn(aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody(readJsonFile("warsawGeocoding.json"))));

        stubFor(get(urlEqualTo("/v1/search?name=Berlin"))
                .willReturn(aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody(readJsonFile("berlinGeocoding.json"))));

        stubFor(get(urlPathEqualTo("/v1/search"))
                .withQueryParam("name", equalTo("Jelenia Góra"))
                .willReturn(aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody(readJsonFile("jeleniaGoraGeocoding.json"))));

        stubFor(get(urlPathEqualTo("/v1/search"))
                .withQueryParam("name", equalTo("NonExisting"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(readJsonFile("NonExistingGeocoding.json"))));


        // Weather stubs
        stubFor(get(urlEqualTo("/v1/forecast?latitude=51.10&longitude=17.03&current=temperature_2m"))
                .willReturn(aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody(readJsonFile("meteoWroclawResponse.json"))));

        stubFor(get(urlEqualTo("/v1/forecast?latitude=52.23&longitude=21.01&current=temperature_2m"))
                .willReturn(aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody(readJsonFile("meteoWarsawResponse.json"))));

        stubFor(get(urlEqualTo("/v1/forecast?latitude=52.52&longitude=13.41&current=temperature_2m"))
                .willReturn(aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody(readJsonFile("meteoBerlinResponse.json"))));

        stubFor(get(urlEqualTo("/v1/forecast?latitude=50.90&longitude=15.73&current=temperature_2m"))
                .willReturn(aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody(readJsonFile("meteoJeleniaGoraResponse.json"))));

    }

    @Test
    void shouldReturnCorrectTemperature() throws Exception {

        WeatherResponseDTO cityTemperature = service.getCityTemperature("Wroclaw");
        assertEquals(cityTemperature.temperature(), 19.3F);
        assertEquals(cityTemperature.category(), "Mild");
    }

    @Test
    void shouldReturnCorrectTemperatureWithIncorrectInput() throws Exception {

        WeatherResponseDTO cityTemperature = service.getCityTemperature("    Wroclaw\n");
        assertEquals(cityTemperature.temperature(), 19.3F);
        assertEquals(cityTemperature.category(), "Mild");
    }

    @Test
    void shouldReturnCorrectTemperatureWithTwoPartCityName() throws Exception {

        WeatherResponseDTO cityTemperature = service.getCityTemperature("Jelenia Góra");
        assertEquals(23.5F, cityTemperature.temperature());
        assertEquals("Warm", cityTemperature.category());
    }

    @Test
    void shouldReturnIncorrectTemperature(){
        WeatherResponseDTO cityTemperature = service.getCityTemperature("Wroclaw");
        assertNotEquals(cityTemperature.temperature(), 100F);
    }

    @Test
    void shouldReturnCorrectTemperatureForWarsaw() {
        WeatherResponseDTO cityTemperature = service.getCityTemperature("Warsaw");
        assertEquals(25.0F, cityTemperature.temperature());
        assertEquals("Warm", cityTemperature.category());
    }

    @Test
    void shouldReturnCorrectTemperatureForBerlin() {
        WeatherResponseDTO cityTemperature = service.getCityTemperature("Berlin");
        assertEquals(5.0F, cityTemperature.temperature());
        assertEquals("Cold", cityTemperature.category());
    }

}
