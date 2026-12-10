package com.daw.cosmoexplorer.clients;


import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import com.daw.cosmoexplorer.dto.NasaApodDTO;

// Cliente encargado de realizar las peticiones HTTP
// a la API externa de NASA.
@Component
public class NasaClient {
<<<<<<< HEAD
        
        private final RestClient restClient;

        // Constructor que obtiene la URL de application.properties
        // y configura el cliente HTTP.
        public NasaClient(@Value("${nasa.api.url}") String apiUrl) {
=======
    
    private final RestClient restClient;
    private final String apiUrl = "https://science.nasa.gov/wp-json/wp/v2/apod-basic";
    private final String apiKey;

public NasaClient(@Value("${nasa.api.key}") String apiKey) {
>>>>>>> 9d09b5db0aaa45ab2409778801caf3672fe8e933

                // Configurar tiempos máximos de espera
                SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();

                // Establecemos los tiempos máximos de conexión y lectura
                // para evitar esperas indefinidas si la API no responde.
                factory.setConnectTimeout(5000);
                factory.setReadTimeout(10000);

<<<<<<< HEAD
                this.restClient = RestClient.builder().baseUrl(apiUrl).requestFactory(factory).build();
        }
=======
        this.restClient = RestClient.builder()
                .baseUrl(apiUrl)
                .requestFactory(factory)
                .build();
        this.apiKey = apiKey;
    }
>>>>>>> 9d09b5db0aaa45ab2409778801caf3672fe8e933

        // Obtiene una publicación astronómica de una fecha concreta.
        // La fecha se recibe en el formato requerido por NASA (yyMMdd).
        public NasaApodDTO getApodByDate(String date) {

<<<<<<< HEAD
                return restClient.get().uri(uriBuilder -> uriBuilder.pathSegment(date).build()).retrieve().body(NasaApodDTO.class);
        }
=======
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .pathSegment(date)
                        .queryParam("api_key", apiKey)
                        .build())
                .retrieve()
                .body(NasaApodDTO.class);
    }
>>>>>>> 9d09b5db0aaa45ab2409778801caf3672fe8e933

        // Obtiene un listado paginado de publicaciones.
        // page indica la página y count la cantidad de resultados.
        public List<NasaApodDTO> getApodList(int page, int count) {
        
                // Convertimos el JSON recibido en una lista de DTO.
                return restClient.get().uri(uriBuilder -> uriBuilder.queryParam("page", page).queryParam("per_page", count).build()).retrieve().body(new ParameterizedTypeReference<List<NasaApodDTO>>() {});
        }

<<<<<<< HEAD
        // Obtiene las publicaciones comprendidas entre dos fechas.
        public List<NasaApodDTO> getApodByRange(String startDate, String endDate) {

                return restClient.get().uri(uriBuilder -> uriBuilder.queryParam("date_from", startDate).queryParam("date_to", endDate).queryParam("per_page", 25).queryParam("page", 1).build()).retrieve().body(new ParameterizedTypeReference<List<NasaApodDTO>>() {});
        }
=======
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .queryParam("page", page)
                        .queryParam("per_page", count)
                        .queryParam("api_key", apiKey)
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<List<NasaApodDTO>>() {});
    }

    // Obtener publicaciones entre dos fechas
    public List<NasaApodDTO> getApodByRange(String startDate, String endDate) {

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .queryParam("date_from", startDate)
                        .queryParam("date_to", endDate)
                        .queryParam("per_page", 25)
                        .queryParam("page", 1)
                        .queryParam("api_key", apiKey)
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<List<NasaApodDTO>>() {});
    }
>>>>>>> 9d09b5db0aaa45ab2409778801caf3672fe8e933

    
}
