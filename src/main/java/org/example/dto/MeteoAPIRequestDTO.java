package org.example.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MeteoAPIRequestDTO(
        CurrentTemperatureDTO current
) {
}

