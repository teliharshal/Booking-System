
package booking_system.service;

import booking_system.dto.BookingResponse;
import booking_system.entity.*;
import booking_system.exception.BookingConflictException;
import booking_system.exception.ResourceNotFoundException;
import booking_system.exception.UnAuthorizedException;
import booking_system.repository.BookingRepository;
import booking_system.repository.SlotRepository;
import booking_system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final SlotRepository slotRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    @Transactional
    public BookingResponse bookSlot(Long slotId, String username) {
        Slot slot = slotRepository.findByIdForUpdate(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Slot not found with id: " + slotId));

        if (slot.getStatus() == SlotStatus.BOOKED) {
            throw new BookingConflictException("Slot is already booked");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));

        slot.setStatus(SlotStatus.BOOKED);

        Booking booking = Booking.builder()
                .slot(slot)
                .user(user)
                .status(BookingStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();

        Booking savedBooking = bookingRepository.save(booking);
        slotRepository.save(slot);

        return new BookingResponse(
                savedBooking.getId(),
                savedBooking.getSlot().getId(),
                savedBooking.getUser().getUsername(),
                savedBooking.getStatus(),
                savedBooking.getCreatedAt()
        );
    }

    @Transactional
    public String cancelOwnBooking(Long bookingId, String username) {
        Booking booking = bookingRepository.findByIdAndStatus(bookingId, BookingStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Active booking not found with id: " + bookingId));

        if (!booking.getUser().getUsername().equals(username)) {
            throw new UnAuthorizedException("You can cancel only your own booking");
        }

        Slot slot = booking.getSlot();
        booking.setStatus(BookingStatus.CANCELLED);
        slot.setStatus(SlotStatus.AVAILABLE);

        bookingRepository.save(booking);
        slotRepository.save(slot);

        return "Booking cancelled successfully";
    }

    @Transactional
    public String cancelBookingByAdmin(Long bookingId) {
        Booking booking = bookingRepository.findByIdAndStatus(bookingId, BookingStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Active booking not found with id: " + bookingId));

        Slot slot = booking.getSlot();
        booking.setStatus(BookingStatus.CANCELLED);
        slot.setStatus(SlotStatus.AVAILABLE);

        bookingRepository.save(booking);
        slotRepository.save(slot);

        return "Booking cancelled by admin successfully";
    }
}
