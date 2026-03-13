package com.embedded.smartlocker.modules.telemetry.repository;

import com.embedded.smartlocker.modules.telemetry.entity.StationTelemetryLog;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StationTelemetryLogRepository extends JpaRepository<StationTelemetryLog, UUID> {
  List<StationTelemetryLog> findTop50ByStationIdOrderByCreatedAtDesc(UUID stationId);
}
