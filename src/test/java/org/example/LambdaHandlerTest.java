package org.example;

import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.example.exceptions.InvalidInputException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.junit.jupiter.api.Assertions.assertThrows;

@WireMockTest(httpPort = 8082)
public class LambdaHandlerTest {
    private LambdaHandler lambdaHandler;

    @BeforeEach
    void setUp(){
        lambdaHandler = new LambdaHandler("http://localhost:8082/v1/forecast?latitude=%2.2f&longitude=%2.2f&current=temperature_2m", "http://localhost:8082/v1/search?name=");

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
    void shoutReturnCityTemperature(){
        APIGatewayProxyRequestEvent input = new APIGatewayProxyRequestEvent();
        input.setQueryStringParameters(Map.of("city-name", "Wroclaw"));

        APIGatewayProxyResponseEvent responseEvent = lambdaHandler.handleRequest(input, null);

        assertEquals(
                "{\"temperature\":19.3,\"category\":\"Mild\"}",
                responseEvent.getBody());
        assertEquals(200, responseEvent.getStatusCode());

    }

    @Test
    void shoutReturnCityNotExit(){
        APIGatewayProxyRequestEvent input = new APIGatewayProxyRequestEvent();
        input.setQueryStringParameters(Map.of("city-name", "NonExisting"));

        APIGatewayProxyResponseEvent responseEvent = lambdaHandler.handleRequest(input, null);

        assertEquals(
                "City with name:NonExisting Not Exit",
                responseEvent.getBody());
        assertEquals(404, responseEvent.getStatusCode());

    }

    @Test
    void shoutHandleBlankParameter(){
        APIGatewayProxyRequestEvent input = new APIGatewayProxyRequestEvent();
        input.setQueryStringParameters(Map.of("city-name", ""));

        APIGatewayProxyResponseEvent responseEvent = lambdaHandler.handleRequest(input, null);

        assertEquals(
                "city-name is empty",
                responseEvent.getBody());
        assertEquals(400, responseEvent.getStatusCode());
        assertEquals("city-name is empty", responseEvent.getBody());

    }

    @Test
    void shoutHandleEmptyParameter(){
        APIGatewayProxyRequestEvent input = new APIGatewayProxyRequestEvent();
        input.setQueryStringParameters(Map.of("", "Wroclaw"));

        APIGatewayProxyResponseEvent responseEvent = lambdaHandler.handleRequest(input, null);

        assertEquals(400, responseEvent.getStatusCode());
        assertEquals("Invalid url parameter, correct to '/?city-name='", responseEvent.getBody());

    }


    @Test
    void shoutHandleInvalidParameter(){
        APIGatewayProxyRequestEvent input = new APIGatewayProxyRequestEvent();
        input.setQueryStringParameters(Map.of("invalid-parameter", "Wroclaw"));

        APIGatewayProxyResponseEvent responseEvent = lambdaHandler.handleRequest(input, null);

        assertEquals(400, responseEvent.getStatusCode());
        assertEquals("Invalid url parameter, correct to '/?city-name='", responseEvent.getBody());


    }


}
