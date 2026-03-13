package com.embedded.smartlocker.modules.locker.entity;

import com.embedded.smartlocker.core.common.BaseEntity;
import com.embedded.smartlocker.core.enums.LogicalStatus;
import com.embedded.smartlocker.core.enums.PhysicalDoorStatus;
import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Getter
@Setter
@Table(name = "tbl_locker")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@SQLDelete(sql = "UPDATE tbl_locker SET is_deleted = true WHERE id = ?")
@SQLRestriction("is_deleted = false")
public class Locker extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  UUID id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "station_id", nullable = false)
  Station station;

  @Column(name = "box_number", nullable = false)
  String boxNumber;

  @Column(name = "hardware_pin", nullable = false)
  Integer hardwarePin;

  @Enumerated(EnumType.STRING)
  @Column(name = "logical_status", nullable = false)
  @Builder.Default
  LogicalStatus logicalStatus = LogicalStatus.AVAILABLE;

  @Enumerated(EnumType.STRING)
  @Column(name = "physical_door_status", nullable = false)
  @Builder.Default
  PhysicalDoorStatus physicalDoorStatus = PhysicalDoorStatus.CLOSED;

  @Version Long version;
}
