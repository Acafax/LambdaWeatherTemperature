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
        service = new Service(new OpenMeteoController("http://localhost:8081/v1/forecast?latitude=52.52&longitude=13.41&current=temperature_2m"));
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
        stubFor(get(urlEqualTo("/v1/forecast?latitude=52.52&longitude=13.41&current=temperature_2m"))
                .willReturn(aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody(readJsonFile("meteoWroclawResponse.json"))));
    }

    @Test
    void shouldReturnCorrectTemperature(){
        WeatherResponseDTO cityTemperature = service.getCityTemperature();
        assertEquals(cityTemperature.temperature(), 19.3F);
        assertEquals(cityTemperature.category(), "Mild");
    }

    @Test
    void shouldReturnIncorrectTemperature(){
        WeatherResponseDTO cityTemperature = service.getCityTemperature();
        assertNotEquals(cityTemperature.temperature(), 100F);
    }

}
