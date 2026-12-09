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

@Service
public class NasaService {

    private final NasaClient nasaClient;
    private static final DateTimeFormatter NASA_FORMAT = DateTimeFormatter.ofPattern("yyMMdd");
    private static final LocalDate MIN_DATE = LocalDate.of(1995, 6, 16);

    public NasaService(NasaClient nasaClient) {
        this.nasaClient = nasaClient;
    }

    // Obtener una publicación por fecha
    public NasaApodDTO getApodByDate(LocalDate date) {

        validateDate(date);
        return nasaClient.getApodByDate(date.format(NASA_FORMAT));
    }

    // Obtener la publicación más reciente
    public NasaApodDTO getLatestApod() {

        List<NasaApodDTO> publications = getApodList(1, 1);

        if (publications.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No hay publicaciones disponibles");
        }

        return publications.get(0);
    }

    // Obtener un listado paginado
    public List<NasaApodDTO> getApodList(int page, int count) {

        validateCount(count);

        if (page < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La pagina debe ser mayor o igual a 1");
        }

        List<NasaApodDTO> publications = nasaClient.getApodList(page, count);
        return publications == null ? List.of() : publications;
    }

    // Obtener publicaciones entre dos fechas
    public List<NasaApodDTO> getApodByRange(LocalDate startDate, LocalDate endDate) {

        validateDate(startDate);
        validateDate(endDate);

        if (startDate.isAfter(endDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha inicial no puede ser posterior a la final");
        }

        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;

        if (days > 25) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El intervalo no puede superar los 25 dias");
        }

        List<NasaApodDTO> publications = nasaClient.getApodByRange(startDate.format(NASA_FORMAT), endDate.format(NASA_FORMAT));
        return publications == null ? List.of() : publications;
    }

    // Obtener publicaciones aleatorias
    public List<NasaApodDTO> getRandomApod(int count) {

        validateCount(count);

        List<NasaApodDTO> publications = new ArrayList<>(getApodList(1, 25));
        Collections.shuffle(publications);

        return new ArrayList<>(publications.subList(0, Math.min(count, publications.size())));
    }

    // Validar fechas
    private void validateDate(LocalDate date) {

        if (date.isBefore(MIN_DATE) || date.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha introducida no es valida");
        }
    }

    // Validar cantidad de publicaciones
    private void validateCount(int count) {

        if (count < 1 || count > 25) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad debe estar entre 1 y 25");
        }
    }
}
