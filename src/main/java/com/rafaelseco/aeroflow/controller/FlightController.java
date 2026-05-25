package com.rafaelseco.aeroflow.controller;

import com.rafaelseco.aeroflow.dto.FlightRequestDTO;
import com.rafaelseco.aeroflow.dto.FlightResponseDTO;
import com.rafaelseco.aeroflow.service.FlightService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/voos")
@RequiredArgsConstructor
public class FlightController {

    private final FlightService flightService;

    @PostMapping
    public ResponseEntity<FlightResponseDTO> criarVoo(
            @Valid @RequestBody FlightRequestDTO dto) {
        FlightResponseDTO response = flightService.criarVoo(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<FlightResponseDTO>> listarTodos() {
        return ResponseEntity.ok(flightService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FlightResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(flightService.buscarPorId(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarVoo(@PathVariable Long id) {
        flightService.deletarVoo(id);
        return ResponseEntity.noContent().build();
    }
}
