package com.daw.cosmoexplorer.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

// DTO que representa los datos recibidos de la API de NASA.
// Permite convertir la respuesta JSON en un objeto Java.

@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class NasaApodDTO {

    // Información de la publicación astronómica
    public String date;
    public String title;
    public String explanation;

    // Enlaces al contenido multimedia
    public String url;
    public String hdurl;

    // Derechos de autor de la publicación
    public String copyright;

    // Relacionamos el atributo media_type del JSON
    // con el atributo mediaType de Java.
    @JsonProperty("media_type")
    public String mediaType;
}