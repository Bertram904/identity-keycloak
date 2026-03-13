package com.embedded.smartlocker.modules.locker.repository;

import com.embedded.smartlocker.modules.locker.entity.Station;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StationRepository extends JpaRepository<Station, UUID> {

  Optional<Station> findByCode(String code);

  Optional<Station> findByMacAddress(String macAddress);

  boolean existsByCode(String code);

  boolean existsByMacAddress(String macAddress);
}
