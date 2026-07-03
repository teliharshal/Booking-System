package booking_system.dto;

import booking_system.entity.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class BookingResponse {
    private Long bookingId;
    private Long slotId;
    private String username;
    private BookingStatus status;
    private LocalDateTime createdAt;
}