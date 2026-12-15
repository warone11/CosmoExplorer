package com.daw.cosmoexplorer.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.daw.cosmoexplorer.clients.WeatherClient;
import com.daw.cosmoexplorer.dto.WeatherDTO;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/weather")
public class WeatherController {
    final WeatherClient weatherClient;
    public WeatherController(WeatherClient weatherClient) {
        this.weatherClient = weatherClient;
    }
    @GetMapping()
    public WeatherDTO getValues(@RequestParam float longitude, @RequestParam float latitude, @RequestParam String timezone) {
        return weatherClient.getWeather(longitude, latitude, timezone);
    }
    
}