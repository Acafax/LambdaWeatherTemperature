package org.example;

import org.example.dto.MeteoAPIRequestDTO;
import org.example.dto.WeatherResponseDTO;


/**The core business logic layer. It evaluates the temperature received from the controller and assigns the correct domain-specific temperature classification.
 *
 * Triggered by {@link LambdaHandler}, fetches raw data via {@link OpenMeteoController}.
 */
public class Service {

    private OpenMeteoController meteoController;

    public Service(OpenMeteoController meteoController) {
        this.meteoController=meteoController;
    }

    public WeatherResponseDTO getCityTemperature(String cityName){


        MeteoAPIRequestDTO meteoDto = meteoController.getTemperature(cityName);

        Float currentTemperature = meteoDto.current().temperature_2m();

        String temperatureCategory = getTemperatureCategory(currentTemperature);

        return new WeatherResponseDTO(currentTemperature, temperatureCategory);
    }


    private String getTemperatureCategory(float temperature){

        if (temperature < 0){
            return "Freezing";
        }else if (temperature <= 10){
            return "Cold";
        }else if (temperature <=20){
            return "Mild";

        }else if (temperature <= 30){
            return "Warm";

        }
        return "Hot";
    }



}


