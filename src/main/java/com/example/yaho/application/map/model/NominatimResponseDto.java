package com.example.yaho.application.map.model;

import lombok.Getter;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonProperty;

@Getter
@Setter
public class NominatimResponseDto {

    @JsonProperty("place_id")
    private Long placeId;

    private String lat;

    private String lon;

    @JsonProperty("display_name")
    private String displayName;
}