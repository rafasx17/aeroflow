package com.rafaelseco.aeroflow.repository;

import com.rafaelseco.aeroflow.model.GroundOperation;
import com.rafaelseco.aeroflow.model.enums.FlightStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface GroundOperationRepository extends JpaRepository<GroundOperation, Long> {
    Optional<GroundOperation> findByFlightId(Long flightId);
    List<GroundOperation> findByCurrentStatus(FlightStatus status);
}