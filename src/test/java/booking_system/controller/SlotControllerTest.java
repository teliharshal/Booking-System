package booking_system.controller;

import booking_system.dto.SlotRequest;
import booking_system.dto.SlotResponse;
import booking_system.entity.SlotStatus;
import booking_system.service.SlotService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = SlotController.class,
        excludeFilters = {
                @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = booking_system.security.JwtAuthenticationFilter.class),
                @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = booking_system.config.SecurityConfig.class)
        }
)
@AutoConfigureMockMvc(addFilters = false)
class SlotControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SlotService slotService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createSlot_shouldReturnCreatedSlot() throws Exception {
        SlotRequest request = new SlotRequest();
        request.setStartTime(LocalDateTime.of(2026, 7, 3, 10, 0));
        request.setEndTime(LocalDateTime.of(2026, 7, 3, 11, 0));

        SlotResponse response = new SlotResponse(
                1L,
                request.getStartTime(),
                request.getEndTime(),
                SlotStatus.AVAILABLE
        );

        when(slotService.createSlot(any(SlotRequest.class))).thenReturn(response);

        mockMvc.perform(post("/slots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("AVAILABLE"))
                .andExpect(jsonPath("$.startTime").value("2026-07-03T10:00:00"))
                .andExpect(jsonPath("$.endTime").value("2026-07-03T11:00:00"));
    }

    @Test
    void createSlot_shouldReturnBadRequest_whenStartTimeMissing() throws Exception {
        String requestBody = """
                {
                  "endTime": "2026-07-03T11:00:00"
                }
                """;

        mockMvc.perform(post("/slots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createSlot_shouldReturnBadRequest_whenEndTimeMissing() throws Exception {
        String requestBody = """
                {
                  "startTime": "2026-07-03T10:00:00"
                }
                """;

        mockMvc.perform(post("/slots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllSlots_shouldReturnListOfSlots() throws Exception {
        List<SlotResponse> slots = List.of(
                new SlotResponse(
                        1L,
                        LocalDateTime.of(2026, 7, 3, 10, 0),
                        LocalDateTime.of(2026, 7, 3, 11, 0),
                        SlotStatus.AVAILABLE
                ),
                new SlotResponse(
                        2L,
                        LocalDateTime.of(2026, 7, 3, 12, 0),
                        LocalDateTime.of(2026, 7, 3, 13, 0),
                        SlotStatus.BOOKED
                )
        );

        when(slotService.getAllSlots()).thenReturn(slots);

        mockMvc.perform(get("/slots"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].status").value("BOOKED"));
    }
}