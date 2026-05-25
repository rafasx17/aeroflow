package com.rafaelseco.aeroflow.service;

import com.rafaelseco.aeroflow.dto.FlightRequestDTO;
import com.rafaelseco.aeroflow.dto.FlightResponseDTO;
import com.rafaelseco.aeroflow.exception.BusinessException;
import com.rafaelseco.aeroflow.model.Flight;
import com.rafaelseco.aeroflow.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FlightService {

    private final FlightRepository flightRepository;

    public FlightResponseDTO criarVoo(FlightRequestDTO dto) {
        if (flightRepository.existsByFlightNumber(dto.getFlightNumber())) {
            throw new BusinessException(
                "Já existe um voo com o número: " + dto.getFlightNumber(), 400
            );
        }

        Flight flight = Flight.builder()
            .flightNumber(dto.getFlightNumber())
            .airline(dto.getAirline())
            .origin(dto.getOrigin())
            .destination(dto.getDestination())
            .scheduledTime(dto.getScheduledTime())
            .build();

        Flight salvo = flightRepository.save(flight);
        return toResponseDTO(salvo);
    }

    public FlightResponseDTO buscarPorId(Long id) {
        Flight flight = flightRepository.findById(id)
            .orElseThrow(() -> new BusinessException(
                "Voo não encontrado com id: " + id, 404
            ));
        return toResponseDTO(flight);
    }

    public List<FlightResponseDTO> listarTodos() {
        return flightRepository.findAll()
            .stream()
            .map(this::toResponseDTO)
            .collect(Collectors.toList());
    }

    public void deletarVoo(Long id) {
        if (!flightRepository.existsById(id)) {
            throw new BusinessException(
                "Voo não encontrado com id: " + id, 404
            );
        }
        flightRepository.deleteById(id);
    }

    public Flight buscarEntidadePorId(Long id) {
        return flightRepository.findById(id)
            .orElseThrow(() -> new BusinessException(
                "Voo não encontrado com id: " + id, 404
            ));
    }

    private FlightResponseDTO toResponseDTO(Flight flight) {
        return FlightResponseDTO.builder()
            .id(flight.getId())
            .flightNumber(flight.getFlightNumber())
            .airline(flight.getAirline())
            .origin(flight.getOrigin())
            .destination(flight.getDestination())
            .scheduledTime(flight.getScheduledTime())
            .createdAt(flight.getCreatedAt())
            .build();
    }
}