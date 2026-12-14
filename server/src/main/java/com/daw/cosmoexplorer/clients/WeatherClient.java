package com.daw.cosmoexplorer.clients;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.daw.cosmoexplorer.dto.WeatherDTO;
@Component
public class WeatherClient {
    private final RestClient restClient;
    private static final String apiUrl="https://api.open-meteo.com/v1/forecast?hourly=temperature_2m,wind_speed_10m,precipitation,visibility,cloud_cover";
        // Constructor que obtiene la URL de application.properties
        // y configura el cliente HTTP.
        public WeatherClient() {

        // Configurar tiempos máximos de espera
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();

        // Establecemos los tiempos máximos de conexión y lectura
        // para evitar esperas indefinidas si la API no responde.
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);

        this.restClient = RestClient.builder().baseUrl(apiUrl).requestFactory(factory).build();
        }
        public WeatherDTO getWeather(float longitude, float latitude, String timezone) {
            return restClient.get()
                .uri(uriBuilder -> uriBuilder
                    .queryParam("hourly","temperature_2m,wind_speed_10m,precipitation,visibility,cloud_cover")
                    .queryParam("longitude",longitude)
                    .queryParam("latitude",latitude)
                    .queryParam("timezone",timezone)
                    .build())
                .retrieve()
                .body(WeatherDTO.class);

        }
        
}