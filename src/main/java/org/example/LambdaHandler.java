package org.example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.CityNotFoundHttpResponse;
import org.example.exceptions.CityNotFoundException;
import org.example.exceptions.InvalidInputException;


/** The entry point for the AWS Lambda function. Its sole responsibility is orchestration –
 * it triggers the service layer and formats the resulting Java objects into the final JSON output string
 * *
 * * Delegates the execution to {@link Service}.
 * */
public class LambdaHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private final OpenMeteoController openMeteoController;
    private final Service service;
    private final Validator validator;
    private final ObjectMapper objectMapper;

    public LambdaHandler() {
        this(
        "https://api.open-meteo.com/v1/forecast?latitude=%2.2f&longitude=%2.2f&current=temperature_2m",
        "https://geocoding-api.open-meteo.com/v1/search?name=");
    }


    public LambdaHandler(String baseUrl, String geocodeBaseUrl) {
        this.openMeteoController = new OpenMeteoController(baseUrl, geocodeBaseUrl);
        this.service= new Service(openMeteoController);
        this.validator = new Validator();
        this.objectMapper = new ObjectMapper();
    }


    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent input, Context context) {
        APIGatewayProxyResponseEvent apiResponse = new APIGatewayProxyResponseEvent();
        Object responseObject;

        try{

            String cityName = validator.extractCityName(input);
            responseObject = service.getCityTemperature(cityName);

        }catch (CityNotFoundException e){
            apiResponse.setBody(e.getMessage());
            apiResponse.setStatusCode(404);
            return apiResponse;

        }catch (InvalidInputException e){
            apiResponse.setBody(e.getMessage());
            apiResponse.setStatusCode(400);
            return apiResponse;
        }

        try {
            String responseString = objectMapper.writeValueAsString(responseObject);

            apiResponse.setBody(responseString);
            apiResponse.setStatusCode(200);
            return apiResponse;

        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }


}
