package com.embedded.smartlocker.modules.user.entity;

import com.embedded.smartlocker.core.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Getter
@Setter
@Table(name = "tbl_user")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@SQLDelete(sql = "UPDATE tbl_user SET is_deleted = true WHERE id = ?")
@SQLRestriction("is_deleted = false")
public class User extends BaseEntity {

  @Id
  @Column(name = "user_id", length = 36, nullable = false)
  String id;

  @Column(name = "username", unique = true, nullable = false)
  String username;

  @Column(name = "email", unique = true)
  String email;

  @Column(name = "full_name")
  String fullName;

  @Column(name = "trust_score", nullable = false)
  @Builder.Default
  Integer trustScore = 100;
}
