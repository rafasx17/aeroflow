package com.rafaelseco.aeroflow.service;

import com.rafaelseco.aeroflow.dto.GroundOperationResponseDTO;
import com.rafaelseco.aeroflow.dto.StatusUpdateDTO;
import com.rafaelseco.aeroflow.exception.BusinessException;
import com.rafaelseco.aeroflow.model.Flight;
import com.rafaelseco.aeroflow.model.Gate;
import com.rafaelseco.aeroflow.model.GroundOperation;
import com.rafaelseco.aeroflow.model.enums.FlightStatus;
import com.rafaelseco.aeroflow.model.enums.GateStatus;
import com.rafaelseco.aeroflow.repository.GroundOperationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GroundOperationService {

    private final GroundOperationRepository groundOperationRepository;
    private final FlightService flightService;
    private final GateService gateService;

    // Aloca um voo a um portão e inicia a operação de solo
    public GroundOperationResponseDTO iniciarOperacao(Long flightId, Long gateId) {

        // Verifica se já existe operação para esse voo
        groundOperationRepository.findByFlightId(flightId).ifPresent(op -> {
            throw new BusinessException(
                "Já existe uma operação de solo para o voo com id: " + flightId, 400
            );
        });

        Flight flight = flightService.buscarEntidadePorId(flightId);
        Gate gate = gateService.buscarPorId(gateId);

        // Verifica se o portão está livre
        gateService.verificarSePortaoEstaLivre(gate);

        // Ocupa o portão
        gate.setStatus(GateStatus.OCUPADO);
        gateService.atualizarStatus(gate.getId(), GateStatus.OCUPADO);

        // Cria a operação de solo
        GroundOperation operacao = GroundOperation.builder()
            .flight(flight)
            .gate(gate)
            .currentStatus(FlightStatus.CHECK_IN_ABERTO)
            .build();

        GroundOperation salva = groundOperationRepository.save(operacao);
        return toResponseDTO(salva);
    }

    // Avança o status do voo - AQUI MORA A MÁQUINA DE ESTADOS
    public GroundOperationResponseDTO avancarStatus(Long operacaoId, StatusUpdateDTO dto) {

        GroundOperation operacao = groundOperationRepository.findById(operacaoId)
            .orElseThrow(() -> new BusinessException(
                "Operação de solo não encontrada com id: " + operacaoId, 404
            ));

        FlightStatus statusAtual = operacao.getCurrentStatus();
        FlightStatus novoStatus = dto.getNewStatus();

        // VALIDAÇÃO DA MÁQUINA DE ESTADOS
        if (!statusAtual.podeTransicionarPara(novoStatus)) {
            throw new BusinessException(
                statusAtual.getMensagemErroTransicao(novoStatus), 400
            );
        }

        // Atualiza o status
        operacao.setCurrentStatus(novoStatus);

        if (dto.getObservations() != null) {
            operacao.setObservations(dto.getObservations());
        }

        // Se o voo está pronto para decolar, libera o portão
        if (novoStatus == FlightStatus.PRONTO_PARA_DECOLAGEM) {
            gateService.atualizarStatus(operacao.getGate().getId(), GateStatus.LIVRE);
        }

        GroundOperation atualizada = groundOperationRepository.save(operacao);
        return toResponseDTO(atualizada);
    }

    public GroundOperationResponseDTO buscarPorId(Long id) {
        GroundOperation operacao = groundOperationRepository.findById(id)
            .orElseThrow(() -> new BusinessException(
                "Operação de solo não encontrada com id: " + id, 404
            ));
        return toResponseDTO(operacao);
    }

    public GroundOperationResponseDTO buscarPorVooId(Long flightId) {
        GroundOperation operacao = groundOperationRepository.findByFlightId(flightId)
            .orElseThrow(() -> new BusinessException(
                "Nenhuma operação encontrada para o voo com id: " + flightId, 404
            ));
        return toResponseDTO(operacao);
    }

    public List<GroundOperationResponseDTO> listarTodas() {
        return groundOperationRepository.findAll()
            .stream()
            .map(this::toResponseDTO)
            .collect(Collectors.toList());
    }

    public List<GroundOperationResponseDTO> listarPorStatus(FlightStatus status) {
        return groundOperationRepository.findByCurrentStatus(status)
            .stream()
            .map(this::toResponseDTO)
            .collect(Collectors.toList());
    }

    private GroundOperationResponseDTO toResponseDTO(GroundOperation op) {
        return GroundOperationResponseDTO.builder()
            .operationId(op.getId())
            .flightNumber(op.getFlight().getFlightNumber())
            .airline(op.getFlight().getAirline())
            .origin(op.getFlight().getOrigin())
            .destination(op.getFlight().getDestination())
            .gateNumber(op.getGate().getGateNumber())
            .currentStatus(op.getCurrentStatus())
            .lastUpdated(op.getLastUpdated())
            .observations(op.getObservations())
            .build();
    }
}