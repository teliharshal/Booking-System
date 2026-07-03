package booking_system.repository;

import booking_system.entity.Booking;
import booking_system.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByIdAndStatus(Long id, BookingStatus status);
    long countBySlotIdAndStatus(Long slotId, BookingStatus status);
}
