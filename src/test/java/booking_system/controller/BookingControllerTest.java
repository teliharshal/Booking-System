package booking_system.controller;

import booking_system.dto.BookingRequest;
import booking_system.dto.BookingResponse;
import booking_system.entity.BookingStatus;
import booking_system.service.BookingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = {BookingController.class, AdminBookingController.class},
        excludeFilters = {
                @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = booking_system.security.JwtAuthenticationFilter.class),
                @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = booking_system.config.SecurityConfig.class)
        }
)
@AutoConfigureMockMvc(addFilters = false)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookingService bookingService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void bookSlot_shouldReturnBookingResponse() throws Exception {
        BookingRequest request = new BookingRequest();
        request.setSlotId(1L);

        BookingResponse response = new BookingResponse(
                1L,
                1L,
                "user1",
                BookingStatus.ACTIVE,
                LocalDateTime.of(2026, 7, 3, 15, 0)
        );

        when(bookingService.bookSlot(1L, "user1")).thenReturn(response);

        mockMvc.perform(post("/bookings")
                        .principal(new UsernamePasswordAuthenticationToken("user1", null))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingId").value(1))
                .andExpect(jsonPath("$.slotId").value(1))
                .andExpect(jsonPath("$.username").value("user1"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void bookSlot_shouldReturnBadRequest_whenSlotIdMissing() throws Exception {
        String requestBody = "{}";

        mockMvc.perform(post("/bookings")
                        .principal(new UsernamePasswordAuthenticationToken("user1", null))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cancelOwnBooking_shouldReturnSuccessMessage() throws Exception {
        when(bookingService.cancelOwnBooking(1L, "user1"))
                .thenReturn("Booking cancelled successfully");

        mockMvc.perform(post("/bookings/1/cancel")
                        .principal(new UsernamePasswordAuthenticationToken("user1", null)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Booking cancelled successfully"));
    }

    @Test
    void cancelBookingByAdmin_shouldReturnSuccessMessage() throws Exception {
        when(bookingService.cancelBookingByAdmin(1L))
                .thenReturn("Booking cancelled by admin successfully");

        mockMvc.perform(post("/admin/bookings/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Booking cancelled by admin successfully"));
    }
}