package com.rafaelseco.aeroflow.model;

import com.rafaelseco.aeroflow.model.enums.GateStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "gates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Gate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Número do portão é obrigatório")
    @Column(nullable = false, unique = true)
    private String gateNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GateStatus status;

    @PrePersist
    public void prePersist() {
        if (this.status == null) {
            this.status = GateStatus.LIVRE;
        }
    }
}