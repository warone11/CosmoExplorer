package com.daw.cosmoexplorer.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.NoArgsConstructor;

@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class NasaApodDTO {
    
    public String date;
    public String title;
    public String explanation;
    public String url;
    public String hdurl;
    public String copyright;

    @JsonProperty("media_type")
    public String mediaType;
}
