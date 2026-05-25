package com.rafaelseco.aeroflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FlightRequestDTO {

    @NotBlank(message = "Número do voo é obrigatório")
    private String flightNumber;

    @NotBlank(message = "Companhia aérea é obrigatória")
    private String airline;

    @NotBlank(message = "Origem é obrigatória")
    private String origin;

    @NotBlank(message = "Destino é obrigatório")
    private String destination;

    @NotNull(message = "Horário previsto é obrigatório")
    private LocalDateTime scheduledTime;
}