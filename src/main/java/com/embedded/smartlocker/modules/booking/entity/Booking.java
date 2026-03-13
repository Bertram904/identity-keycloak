package com.embedded.smartlocker.modules.booking.entity;

import com.embedded.smartlocker.core.common.BaseEntity;
import com.embedded.smartlocker.core.enums.BookingStatus;
import com.embedded.smartlocker.modules.locker.entity.Locker;
import com.embedded.smartlocker.modules.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "tbl_booking")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@SQLDelete(sql = "UPDATE bookings SET is_deleted = true WHERE id = ?")
@SQLRestriction("is_deleted = false")
public class Booking extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  UUID id;

  // Relates to the User who made the booking
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  User user;

  // Relates to the specific Locker being booked
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "locker_id", nullable = false)
  Locker locker;

  // The temporary OTP code used to unlock the hardware
  @Column(name = "passcode", nullable = false)
  String passcode;

  @Column(name = "start_time", nullable = false)
  LocalDateTime startTime;

  // When the user is supposed to return the locker
  @Column(name = "expected_end_time", nullable = false)
  LocalDateTime expectedEndTime;

  // The actual time the hardware reported the final DOOR_CLOSED event
  @Column(name = "actual_end_time")
  LocalDateTime actualEndTime;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false)
  @Builder.Default
  BookingStatus status = BookingStatus.PENDING;

  @Column(name = "is_paid", nullable = false)
  @Builder.Default
  Boolean isPaid = false;
}
