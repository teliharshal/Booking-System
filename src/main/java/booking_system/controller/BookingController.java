package booking_system.controller;

import booking_system.dto.ApiResponse;
import booking_system.dto.BookingRequest;
import booking_system.dto.BookingResponse;
import booking_system.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public BookingResponse bookSlot(@Valid @RequestBody BookingRequest request,
                                    Authentication authentication) {
        String username = authentication.getName();
        return bookingService.bookSlot(request.getSlotId(), username);
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse cancelOwnBooking(@PathVariable Long id,
                                        Authentication authentication) {
        String username = authentication.getName();
        String message = bookingService.cancelOwnBooking(id, username);
        return new ApiResponse(message);
    }
}