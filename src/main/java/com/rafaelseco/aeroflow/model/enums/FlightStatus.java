package com.rafaelseco.aeroflow.model.enums;


import java.util.List;
import java.util.Map;

public enum FlightStatus {

    CHECK_IN_ABERTO,
    EMBARQUE_FINALIZADO,
    PISTA_EM_ATENDIMENTO,
    LIBERADO_COI,
    PRONTO_PARA_DECOLAGEM;

    // Mapa que define quais transições são PERMITIDAS
    private static final Map<FlightStatus, List<FlightStatus>> TRANSICOES_PERMITIDAS = Map.of(
        CHECK_IN_ABERTO,        List.of(EMBARQUE_FINALIZADO),
        EMBARQUE_FINALIZADO,    List.of(PISTA_EM_ATENDIMENTO),
        PISTA_EM_ATENDIMENTO,   List.of(LIBERADO_COI),
        LIBERADO_COI,           List.of(PRONTO_PARA_DECOLAGEM),
        PRONTO_PARA_DECOLAGEM,  List.of() // Estado final
    );

    // Método que valida se a transição é válida
    public boolean podeTransicionarPara(FlightStatus novoStatus) {
        List<FlightStatus> permitidos = TRANSICOES_PERMITIDAS.get(this);
        return permitidos != null && permitidos.contains(novoStatus);
    }

    // Retorna mensagem de erro clara para o usuário da API
    public String getMensagemErroTransicao(FlightStatus tentativa) {
        return switch (tentativa) {
            case LIBERADO_COI -> 
                "Operação negada: O voo precisa passar por PISTA_EM_ATENDIMENTO antes da liberação do COI.";
            case PRONTO_PARA_DECOLAGEM -> 
                "Operação negada: Falta liberação do COI e serviços de pista.";
            case EMBARQUE_FINALIZADO -> 
                "Operação negada: O check-in precisa estar aberto antes de finalizar o embarque.";
            default -> 
                String.format("Operação negada: Transição de '%s' para '%s' não é permitida.", 
                    this.name(), tentativa.name());
        };
    }
}