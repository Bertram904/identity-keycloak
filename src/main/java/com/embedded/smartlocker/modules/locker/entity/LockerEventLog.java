package com.embedded.smartlocker.modules.locker.entity;

import com.embedded.smartlocker.core.enums.HardwareEvent;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

/**
 * Highly optimized, append-only log table for hardware events via MQTT. Does NOT inherit BaseEntity
 * because logs should never be updated or logically deleted.
 */
@Entity
@Table(name = "tbl_locker_event_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LockerEventLog {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  UUID id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "locker_id", nullable = false)
  Locker locker;

  @Enumerated(EnumType.STRING)
  @Column(name = "event_type", nullable = false)
  HardwareEvent eventType;

  // The raw JSON payload received from the MQTT topic for debugging
  @Column(name = "raw_payload", columnDefinition = "TEXT")
  String rawPayload;

  @CreationTimestamp
  @Column(name = "created_at", updatable = false)
  LocalDateTime createdAt;
}
