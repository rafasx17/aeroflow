package com.rafaelseco.aeroflow.dto;

import com.rafaelseco.aeroflow.model.enums.FlightStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StatusUpdateDTO {

    @NotNull(message = "O novo status é obrigatório")
    private FlightStatus newStatus;

    private String observations;
}