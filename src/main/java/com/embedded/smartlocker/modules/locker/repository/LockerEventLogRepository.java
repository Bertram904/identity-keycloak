package com.embedded.smartlocker.modules.locker.repository;

import com.embedded.smartlocker.modules.locker.entity.LockerEventLog;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LockerEventLogRepository extends JpaRepository<LockerEventLog, UUID> {
  List<LockerEventLog> findByIdOrderByCreatedAtDesc(UUID lockerId);
}
