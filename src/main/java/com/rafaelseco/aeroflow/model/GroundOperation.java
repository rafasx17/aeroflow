package com.rafaelseco.aeroflow.model;

import com.rafaelseco.aeroflow.model.enums.FlightStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ground_operations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroundOperation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "flight_id", nullable = false, unique = true)
    private Flight flight;

    @ManyToOne
    @JoinColumn(name = "gate_id", nullable = false)
    private Gate gate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FlightStatus currentStatus;

    @Column(nullable = false)
    private LocalDateTime lastUpdated;

    private String observations;

    @PrePersist
    public void prePersist() {
        if (this.currentStatus == null) {
            this.currentStatus = FlightStatus.CHECK_IN_ABERTO;
        }
        this.lastUpdated = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.lastUpdated = LocalDateTime.now();
    }
}