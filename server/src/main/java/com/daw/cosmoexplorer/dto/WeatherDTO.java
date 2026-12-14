package com.daw.cosmoexplorer.dto;

import java.util.ArrayList;
import java.util.HashMap;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.NoArgsConstructor;

@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class WeatherDTO {
    public float elevation;
    public HashMap<String, Object[]> hourly;
    public String timezone;
}