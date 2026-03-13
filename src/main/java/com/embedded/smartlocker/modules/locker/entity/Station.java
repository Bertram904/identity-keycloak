package com.embedded.smartlocker.modules.locker.entity;

import com.embedded.smartlocker.core.common.BaseEntity;
import com.embedded.smartlocker.core.enums.StationStatus;
import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "tbl_station")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@SQLDelete(sql = "UPDATE tbl_station SET is_deleted = true WHERE id = ?")
@SQLRestriction("is_deleted = false")
public class Station extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  UUID id;

  @Column(name = "code", unique = true, nullable = false)
  String code;

  @Column(name = "mac_address", unique = true, nullable = false)
  String macAddress; // ESP32 MAC address for MQTT security

  @Enumerated(EnumType.STRING)
  @Column(name = "status")
  @Builder.Default
  StationStatus status = StationStatus.ONLINE;
}
