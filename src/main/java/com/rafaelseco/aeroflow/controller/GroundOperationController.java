package com.rafaelseco.aeroflow.controller;

import com.rafaelseco.aeroflow.dto.GroundOperationResponseDTO;
import com.rafaelseco.aeroflow.dto.StatusUpdateDTO;
import com.rafaelseco.aeroflow.service.GroundOperationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/operacoes")
@RequiredArgsConstructor
public class GroundOperationController {

    private final GroundOperationService groundOperationService;

    // Inicia uma operação alocando voo ao portão
    @PostMapping("/iniciar")
    public ResponseEntity<GroundOperationResponseDTO> iniciarOperacao(
            @RequestParam Long flightId,
            @RequestParam Long gateId) {
        GroundOperationResponseDTO response = groundOperationService.iniciarOperacao(flightId, gateId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<GroundOperationResponseDTO>> listarTodas() {
        return ResponseEntity.ok(groundOperationService.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<GroundOperationResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(groundOperationService.buscarPorId(id));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<GroundOperationResponseDTO> avancarStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateDTO dto) {
        GroundOperationResponseDTO response = groundOperationService.avancarStatus(id, dto);
        return ResponseEntity.ok(response);
    }
}
