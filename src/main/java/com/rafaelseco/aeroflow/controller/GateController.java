package com.rafaelseco.aeroflow.controller;

import com.rafaelseco.aeroflow.model.Gate;
import com.rafaelseco.aeroflow.model.enums.GateStatus;
import com.rafaelseco.aeroflow.service.GateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/portoes")
@RequiredArgsConstructor
public class GateController {

    private final GateService gateService;

    @PostMapping
    public ResponseEntity<Gate> criarPortao(@RequestParam String gateNumber) {
        Gate gate = gateService.criarPortao(gateNumber);
        return ResponseEntity.status(HttpStatus.CREATED).body(gate);
    }

    @GetMapping
    public ResponseEntity<List<Gate>> listarTodos() {
        return ResponseEntity.ok(gateService.listarTodos());
    }

    @GetMapping("/livres")
    public ResponseEntity<List<Gate>> listarPortoesLivres() {
        return ResponseEntity.ok(gateService.listarPortoesLivres());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Gate> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(gateService.buscarPorId(id));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Gate> atualizarStatus(
            @PathVariable Long id,
            @RequestParam GateStatus novoStatus) {
        Gate gate = gateService.atualizarStatus(id, novoStatus);
        return ResponseEntity.ok(gate);
    }
}
