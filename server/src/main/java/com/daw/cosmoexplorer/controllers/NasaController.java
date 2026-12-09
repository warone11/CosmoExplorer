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

@RestController
@RequestMapping("/api/nasa")
public class NasaController {

    private final NasaService nasaService;

    public NasaController(NasaService nasaService) {
        this.nasaService = nasaService;
    }

    // Publicación de una fecha concreta
    @GetMapping("/apod/{date}")
    public NasaApodDTO getApodByDate(@PathVariable("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return nasaService.getApodByDate(date);
    }

    // Publicación más reciente
    @GetMapping("/apod")
    public NasaApodDTO getLatestApod() {
        return nasaService.getLatestApod();
    }

    // Listado paginado
    @GetMapping("/apod/list")
    public List<NasaApodDTO> getApodList(@RequestParam(name = "page", defaultValue = "1") int page, @RequestParam(name = "count", defaultValue = "10") int count) {
        return nasaService.getApodList(page, count);
    }

    // Publicaciones entre dos fechas
    @GetMapping("/apod/range")
    public List<NasaApodDTO> getApodByRange(@RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate, @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return nasaService.getApodByRange(startDate, endDate);
    }

    // Publicaciones aleatorias
    @GetMapping("/apod/random")
    public List<NasaApodDTO> getRandomApod(@RequestParam(name = "count", defaultValue = "5") int count) {
        return nasaService.getRandomApod(count);
    }

    // Gestionar errores de validación
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleValidationError(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).body(Map.of("error", ex.getReason()));
    }

    // Gestionar errores HTTP de NASA
    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<Map<String, String>> handleNasaError(RestClientResponseException ex) {

        if (ex.getStatusCode().value() == 404) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Recurso no encontrado en NASA"));
        }

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of("error", "Error en la API de NASA"));
    }

    // Gestionar errores de conexión
    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<Map<String, String>> handleConnectionError(ResourceAccessException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("error", "No se puede conectar con NASA"));
    }

    // Gestionar otros errores del cliente HTTP
    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<Map<String, String>> handleClientError(RestClientException ex) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of("error", "Respuesta incorrecta de NASA"));
    }
}
