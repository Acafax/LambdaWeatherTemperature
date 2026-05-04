package org.example;

import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import org.example.exceptions.InvalidInputException;

import java.util.Map;

public class Validator {

    public String extractCityName(APIGatewayProxyRequestEvent input){
        Map<String, String> queryParams = input.getQueryStringParameters();

        if (queryParams == null || !queryParams.containsKey("city-name")) {
            throw new InvalidInputException("Invalid url parameter, correct to '/?city-name='");
        }

        String cityName = queryParams.get("city-name");

        if (cityName == null || cityName.trim().isEmpty()) {
            throw new InvalidInputException("city-name is empty");
        }

        return cityName;
    }

}
