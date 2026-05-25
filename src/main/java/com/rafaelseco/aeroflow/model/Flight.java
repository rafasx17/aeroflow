package com.rafaelseco.aeroflow.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "flights")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Flight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Número do voo é obrigatório")
    @Column(nullable = false, unique = true)
    private String flightNumber;

    @NotBlank(message = "Companhia aérea é obrigatória")
    @Column(nullable = false)
    private String airline;

    @NotBlank(message = "Origem é obrigatória")
    @Column(nullable = false)
    private String origin;

    @NotBlank(message = "Destino é obrigatório")
    @Column(nullable = false)
    private String destination;

    @NotNull(message = "Horário previsto é obrigatório")
    @Column(nullable = false)
    private LocalDateTime scheduledTime;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}