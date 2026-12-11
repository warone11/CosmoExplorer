package com.daw.cosmoexplorer.clients;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.daw.cosmoexplorer.dto.WeatherDTO;

import org.springframework.beans.factory.annotation.Value;
@Component
public class WeatherClient {
    private final RestClient restClient;

        // Constructor que obtiene la URL de application.properties
        // y configura el cliente HTTP.
        public WeatherClient(@Value("${weather.api.url}") String apiUrl) {

        // Configurar tiempos máximos de espera
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();

        // Establecemos los tiempos máximos de conexión y lectura
        // para evitar esperas indefinidas si la API no responde.
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);

        this.restClient = RestClient.builder().baseUrl(apiUrl).requestFactory(factory).build();
        }
        public WeatherDTO getWeather(float longitude, float latitude) {
            return null;
        }
        
}