package org.example.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CityLocalizationDTO(
        String name,
        Float latitude,
        Float longitude
) {
}
