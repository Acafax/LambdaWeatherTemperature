package org.example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.WeatherResponseDTO;


/** The entry point for the AWS Lambda function. Its sole responsibility is orchestration –
 * it triggers the service layer and formats the resulting Java objects into the final JSON output string
 * *
 * * Delegates the execution to {@link Service}.
 * */
public class LambdaHandler implements RequestHandler<String, String> {

    private final OpenMeteoController openMeteoController= new OpenMeteoController("https://api.open-meteo.com/v1/forecast?latitude=51.1&longitude=17.0333&current=temperature_2m");

    private final Service service = new Service(openMeteoController);

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String handleRequest(String input, Context context) {
        try {
            WeatherResponseDTO cityTemperature = service.getCityTemperature();
            return objectMapper.writeValueAsString(cityTemperature);

        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
