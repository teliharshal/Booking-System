package booking_system.service;

import booking_system.dto.SlotRequest;
import booking_system.dto.SlotResponse;
import booking_system.entity.Slot;
import booking_system.entity.SlotStatus;
import booking_system.repository.SlotRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SlotServiceTest {

    @Mock
    private SlotRepository slotRepository;

    @InjectMocks
    private SlotService slotService;

    @Test
    void createSlot_shouldCreateSlotSuccessfully() {
        // given
        SlotRequest request = new SlotRequest();
        request.setStartTime(LocalDateTime.of(2026, 7, 3, 10, 0));
        request.setEndTime(LocalDateTime.of(2026, 7, 3, 11, 0));

        Slot savedSlot = Slot.builder()
                .id(1L)
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .status(SlotStatus.AVAILABLE)
                .build();

        when(slotRepository.save(any(Slot.class))).thenReturn(savedSlot);

        // when
        SlotResponse response = slotService.createSlot(request);

        // then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(SlotStatus.AVAILABLE, response.getStatus());
        assertEquals(request.getStartTime(), response.getStartTime());
        assertEquals(request.getEndTime(), response.getEndTime());

        verify(slotRepository, times(1)).save(any(Slot.class));
    }

    @Test
    void createSlot_shouldThrowException_whenEndTimeIsBeforeStartTime() {
        // given
        SlotRequest request = new SlotRequest();
        request.setStartTime(LocalDateTime.of(2026, 7, 3, 11, 0));
        request.setEndTime(LocalDateTime.of(2026, 7, 3, 10, 0));

        // when + then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> slotService.createSlot(request)
        );

        assertEquals("End time must be after start time", exception.getMessage());
        verify(slotRepository, never()).save(any(Slot.class));
    }

    @Test
    void createSlot_shouldThrowException_whenStartTimeAndEndTimeAreEqual() {
        // given
        SlotRequest request = new SlotRequest();
        request.setStartTime(LocalDateTime.of(2026, 7, 3, 10, 0));
        request.setEndTime(LocalDateTime.of(2026, 7, 3, 10, 0));

        // when + then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> slotService.createSlot(request)
        );

        assertEquals("End time must be after start time", exception.getMessage());
        verify(slotRepository, never()).save(any(Slot.class));
    }

    @Test
    void getAllSlots_shouldReturnAllSlots() {
        // given
        Slot slot1 = Slot.builder()
                .id(1L)
                .startTime(LocalDateTime.of(2026, 7, 3, 10, 0))
                .endTime(LocalDateTime.of(2026, 7, 3, 11, 0))
                .status(SlotStatus.AVAILABLE)
                .build();

        Slot slot2 = Slot.builder()
                .id(2L)
                .startTime(LocalDateTime.of(2026, 7, 3, 12, 0))
                .endTime(LocalDateTime.of(2026, 7, 3, 13, 0))
                .status(SlotStatus.BOOKED)
                .build();

        when(slotRepository.findAll()).thenReturn(List.of(slot1, slot2));

        // when
        List<SlotResponse> responses = slotService.getAllSlots();

        // then
        assertNotNull(responses);
        assertEquals(2, responses.size());

        assertEquals(1L, responses.get(0).getId());
        assertEquals(SlotStatus.AVAILABLE, responses.get(0).getStatus());

        assertEquals(2L, responses.get(1).getId());
        assertEquals(SlotStatus.BOOKED, responses.get(1).getStatus());

        verify(slotRepository, times(1)).findAll();
    }

    @Test
    void getAllSlots_shouldReturnEmptyList_whenNoSlotsExist() {
        // given
        when(slotRepository.findAll()).thenReturn(List.of());

        // when
        List<SlotResponse> responses = slotService.getAllSlots();

        // then
        assertNotNull(responses);
        assertTrue(responses.isEmpty());

        verify(slotRepository, times(1)).findAll();
    }
}