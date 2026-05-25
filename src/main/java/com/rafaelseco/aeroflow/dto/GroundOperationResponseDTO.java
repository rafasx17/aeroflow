package com.rafaelseco.aeroflow.dto;

import com.rafaelseco.aeroflow.model.enums.FlightStatus;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class GroundOperationResponseDTO {
    private Long operationId;
    private String flightNumber;
    private String airline;
    private String origin;
    private String destination;
    private String gateNumber;
    private FlightStatus currentStatus;
    private LocalDateTime lastUpdated;
    private String observations;
}