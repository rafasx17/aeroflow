package com.rafaelseco.aeroflow.service;

import com.rafaelseco.aeroflow.exception.BusinessException;
import com.rafaelseco.aeroflow.model.Gate;
import com.rafaelseco.aeroflow.model.enums.GateStatus;
import com.rafaelseco.aeroflow.repository.GateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GateService {

    private final GateRepository gateRepository;

    public Gate criarPortao(String gateNumber) {
        if (gateRepository.findByGateNumber(gateNumber).isPresent()) {
            throw new BusinessException(
                "Já existe um portão com o número: " + gateNumber, 400
            );
        }

        Gate gate = Gate.builder()
            .gateNumber(gateNumber)
            .status(GateStatus.LIVRE)
            .build();

        return gateRepository.save(gate);
    }

    public List<Gate> listarTodos() {
        return gateRepository.findAll();
    }

    public List<Gate> listarPortoesLivres() {
        return gateRepository.findByStatus(GateStatus.LIVRE);
    }

    public Gate buscarPorId(Long id) {
        return gateRepository.findById(id)
            .orElseThrow(() -> new BusinessException(
                "Portão não encontrado com id: " + id, 404
            ));
    }

    public Gate atualizarStatus(Long id, GateStatus novoStatus) {
        Gate gate = buscarPorId(id);
        gate.setStatus(novoStatus);
        return gateRepository.save(gate);
    }

    public void verificarSePortaoEstaLivre(Gate gate) {
        if (gate.getStatus() == GateStatus.OCUPADO) {
            throw new BusinessException(
                "Portão " + gate.getGateNumber() + " já está ocupado.", 400
            );
        }
        if (gate.getStatus() == GateStatus.EM_MANUTENCAO) {
            throw new BusinessException(
                "Portão " + gate.getGateNumber() + " está em manutenção.", 400
            );
        }
    }
}