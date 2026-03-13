package com.embedded.smartlocker.modules.locker.repository;

import com.embedded.smartlocker.core.enums.LogicalStatus;
import com.embedded.smartlocker.modules.locker.entity.Locker;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LockerRepository extends JpaRepository<Locker, UUID> {

  List<Locker> findByStationId(UUID stationId);

  Optional<Locker> findByStationIdAndBoxNumber(UUID stationId, String boxNumber);

  List<Locker> findByStationIdAndLogicalStatus(UUID stationId, LogicalStatus status);

  // Check trùng số tủ trong 1 trạm
  boolean existsByStationIdAndBoxNumber(UUID stationId, String boxNumber);

  // Check trùng chân GPIO nối vào Relay trên cùng 1 con ESP32
  boolean existsByStationIdAndHardwarePin(UUID stationId, Integer hardwarePin);
}
