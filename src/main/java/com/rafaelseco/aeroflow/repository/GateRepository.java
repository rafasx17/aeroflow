package com.rafaelseco.aeroflow.repository;

import com.rafaelseco.aeroflow.model.Gate;
import com.rafaelseco.aeroflow.model.enums.GateStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface GateRepository extends JpaRepository<Gate, Long> {
    Optional<Gate> findByGateNumber(String gateNumber);
    List<Gate> findByStatus(GateStatus status);
}