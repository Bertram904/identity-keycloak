package com.embedded.smartlocker.core.common;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import java.time.LocalDateTime;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/** base entity to provide common auditing fields for all table */
@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor
@SuperBuilder(toBuilder = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class BaseEntity {
  @CreationTimestamp
  @Column(name = "created_at", updatable = false)
  LocalDateTime createdAt;

  @CreationTimestamp
  @Column(name = "updated_at")
  LocalDateTime updatedAt;

  @CreatedBy
  @Column(name = "created_by", updatable = false, length = 50)
  String createdBy;

  @LastModifiedBy
  @Column(name = "updated_by", length = 50)
  String updatedBy;

  @Column(name = "deleted_by", length = 50)
  String deletedBy;

  @Column(name = "is_deleted", nullable = false)
  @Builder.Default
  Boolean isDeleted = false;
}
