package com.daw.cosmoexplorer.services;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.daw.cosmoexplorer.clients.NasaClient;
import com.daw.cosmoexplorer.dto.NasaApodDTO;

// Servicio que contiene la lógica de negocio de NASA.
// Valida los datos y prepara las peticiones antes de llamar al cliente.
@Service
public class NasaService {

    private final NasaClient nasaClient;

    // Formato de fecha requerido por la API de NASA.
    private static final DateTimeFormatter NASA_FORMAT = DateTimeFormatter.ofPattern("yyMMdd");
    
    // Fecha de la primera publicación de NASA APOD.
    private static final LocalDate MIN_DATE = LocalDate.of(1995, 6, 16);

    // Inyección de dependencias mediante el constructor.
    public NasaService(NasaClient nasaClient) {
        this.nasaClient = nasaClient;
    }
    

    // Obtiene una publicación de una fecha concreta,
    // comprobando previamente que la fecha sea válida.
    public NasaApodDTO getApodByDate(LocalDate date) {

        validateDate(date);

        // Adaptamos la fecha al formato utilizado por NASA.
        return nasaClient.getApodByDate(date.format(NASA_FORMAT));
    }


    // Obtiene la publicación más reciente solicitando
    // únicamente el primer resultado de la primera página.
    public NasaApodDTO getLatestApod() {

        List<NasaApodDTO> publications = getApodList(1, 1);


        // Devolvemos un error 404 si no existen publicaciones.
        if (publications.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No hay publicaciones disponibles");
        }

        return publications.get(0);
    }

    // Obtiene un listado paginado de publicaciones,
    // validando la cantidad y el número de página.
    public List<NasaApodDTO> getApodList(int page, int count) {

        validateCount(count);

        if (page < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La pagina debe ser mayor o igual a 1");
        }

        List<NasaApodDTO> publications = nasaClient.getApodList(page, count);

        // Evitamos devolver valores nulos al frontend.
        return publications == null ? List.of() : publications;
    }

    // Obtener publicaciones entre dos fechas
    public List<NasaApodDTO> getApodByRange(LocalDate startDate, LocalDate endDate) {

        validateDate(startDate);
        validateDate(endDate);

        // Comprobamos que la fecha inicial sea anterior
        // o igual a la fecha final.
        if (startDate.isAfter(endDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha inicial no puede ser posterior a la final");
        }

        // Calculamos la cantidad de días incluyendo ambas fechas.
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;


        // Limitamos el intervalo a 25 días para ajustarnos
        // al máximo de resultados por página de NASA.
        if (days > 25) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El intervalo no puede superar los 25 dias");
        }

        List<NasaApodDTO> publications = nasaClient.getApodByRange(startDate.format(NASA_FORMAT), endDate.format(NASA_FORMAT));
        return publications == null ? List.of() : publications;
    }

    // Selecciona publicaciones aleatorias entre
    // las 25 publicaciones más recientes.
    public List<NasaApodDTO> getRandomApod(int count) {

        validateCount(count);

        List<NasaApodDTO> publications = new ArrayList<>(getApodList(1, 25));
        
        // Desordenamos aleatoriamente la lista de publicaciones.
        Collections.shuffle(publications);

        // Devolvemos únicamente la cantidad solicitada.
        // Math.min evita acceder a posiciones que no existen.
        return new ArrayList<>(publications.subList(0, Math.min(count, publications.size())));
    }

    // Comprueba que la fecha esté comprendida entre
    // la primera publicación de NASA y el día actual.
    private void validateDate(LocalDate date) {

        if (date.isBefore(MIN_DATE) || date.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha introducida no es valida");
        }
    }

    // Comprueba que la cantidad solicitada esté
    // dentro de los límites permitidos.
    private void validateCount(int count) {

        if (count < 1 || count > 25) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad debe estar entre 1 y 25");
        }
    }
}
