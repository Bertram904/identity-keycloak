package com.embedded.smartlocker.modules.booking.repository;

import com.embedded.smartlocker.core.enums.BookingStatus;
import com.embedded.smartlocker.modules.booking.entity.Booking;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository extends JpaRepository<Booking, UUID> {
  List<Booking> findByUserIdOrderByCreatedAtDesc(String userId);

  List<Booking> findByUserIdAndStatusIn(String userId, List<BookingStatus> statuses);

  Optional<Booking> findByLockerIdAndPasscodeAndStatus(
      UUID lockerId, String passcode, BookingStatus status);

  @Query("SELECT b FROM Booking b WHERE b.status = 'ACTIVE' AND b.expectedEndTime < :currentTime")
  List<Booking> findOverdueBookings(@Param("currentTime") LocalDateTime currentTime);
}
