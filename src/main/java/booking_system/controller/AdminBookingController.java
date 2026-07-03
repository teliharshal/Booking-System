package booking_system.controller;

import booking_system.dto.ApiResponse;
import booking_system.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/bookings")
@RequiredArgsConstructor
public class AdminBookingController {

    private final BookingService bookingService;

    @PostMapping("/{id}/cancel")
    public ApiResponse cancelBookingByAdmin(@PathVariable Long id) {
        String message = bookingService.cancelBookingByAdmin(id);
        return new ApiResponse(message);
    }
}
