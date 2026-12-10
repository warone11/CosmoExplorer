package com.daw.cosmoexplorer.controllers;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import com.daw.cosmoexplorer.dto.NasaApodDTO;
import com.daw.cosmoexplorer.services.NasaService;


// Controlador REST que proporciona los endpoints de NASA
// para que el frontend pueda acceder a las publicaciones.
@RestController
@RequestMapping("/api/nasa")
public class NasaController {

    private final NasaService nasaService;

    // Inyección del servicio de NASA mediante el constructor.
    public NasaController(NasaService nasaService) {
        this.nasaService = nasaService;
    }

    // GET /api/nasa/apod/{date}
    // Obtiene una publicación mediante una fecha incluida en la URL.
    @GetMapping("/apod/{date}")
    public NasaApodDTO getApodByDate(@PathVariable("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return nasaService.getApodByDate(date);
    }

    // GET /api/nasa/apod
    // Devuelve la publicación astronómica más reciente.
    @GetMapping("/apod")
    public NasaApodDTO getLatestApod() {
        return nasaService.getLatestApod();
    }

    // GET /api/nasa/apod/list?page=1&count=10
    // Devuelve un listado paginado de publicaciones.
    @GetMapping("/apod/list")
    public List<NasaApodDTO> getApodList(@RequestParam(name = "page", defaultValue = "1") int page, @RequestParam(name = "count", defaultValue = "10") int count) {
        return nasaService.getApodList(page, count);
    }

    // GET /api/nasa/apod/range?startDate=...&endDate=...
    // Devuelve las publicaciones comprendidas entre dos fechas.
    @GetMapping("/apod/range")
    public List<NasaApodDTO> getApodByRange(@RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate, @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return nasaService.getApodByRange(startDate, endDate);
    }

    // GET /api/nasa/apod/random?count=5
    // Devuelve una selección aleatoria de publicaciones recientes.
    @GetMapping("/apod/random")
    public List<NasaApodDTO> getRandomApod(@RequestParam(name = "count", defaultValue = "5") int count) {
        return nasaService.getRandomApod(count);
    }

    // Captura los errores de validación producidos en el servicio
    // y devuelve su código HTTP y mensaje correspondiente.
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleValidationError(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).body(Map.of("error", ex.getReason()));
    }


    // Gestiona los errores HTTP devueltos por la API de NASA.
    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<Map<String, String>> handleNasaError(RestClientResponseException ex) {


        // Si NASA no encuentra una publicación, devolvemos un 404.
        if (ex.getStatusCode().value() == 404) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Recurso no encontrado en NASA"));
        }

        // Para otros errores externos devolvemos un 502.
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of("error", "Error en la API de NASA"));
    }

    // Gestiona los fallos de conexión con la API externa.
    // Devuelve un código HTTP 503.
    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<Map<String, String>> handleConnectionError(ResourceAccessException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("error", "No se puede conectar con NASA"));
    }

    // Gestiona otros errores del cliente HTTP,
    // como respuestas que no se pueden interpretar.
    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<Map<String, String>> handleClientError(RestClientException ex) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of("error", "Respuesta incorrecta de NASA"));
    }
}
