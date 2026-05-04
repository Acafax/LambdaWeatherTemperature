package org.example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.CityNotFoundHttpResponse;
import org.example.dto.WeatherResponseDTO;
import org.example.exceptions.CityNotFoundException;


/** The entry point for the AWS Lambda function. Its sole responsibility is orchestration –
 * it triggers the service layer and formats the resulting Java objects into the final JSON output string
 * *
 * * Delegates the execution to {@link Service}.
 * */
public class LambdaHandler implements RequestHandler<String, String> {

    private final OpenMeteoController openMeteoController= new OpenMeteoController(
            "https://api.open-meteo.com/v1/forecast?latitude=%2.2f&longitude=%2.2f&current=temperature_2m",
            "https://geocoding-api.open-meteo.com/v1/search?name="
    );

    private final Service service = new Service(openMeteoController);

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String handleRequest(String input, Context context) {
        Object responseObject;
        try{
            responseObject = service.getCityTemperature(input);

        }catch (CityNotFoundException e){
            responseObject = new CityNotFoundHttpResponse(e.getMessage());
        }

        try {

            return objectMapper.writeValueAsString(responseObject);

        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
