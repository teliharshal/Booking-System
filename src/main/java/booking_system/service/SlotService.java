package booking_system.service;

import booking_system.dto.SlotRequest;
import booking_system.dto.SlotResponse;
import booking_system.entity.Slot;
import booking_system.entity.SlotStatus;
import booking_system.repository.SlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SlotService {

    private final SlotRepository slotRepository;

    public SlotResponse createSlot(SlotRequest request) {
        if (request.getEndTime().isBefore(request.getStartTime()) ||
                request.getEndTime().isEqual(request.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time");
        }

        Slot slot = Slot.builder()
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .status(SlotStatus.AVAILABLE)
                .build();

        Slot savedSlot = slotRepository.save(slot);

        return new SlotResponse(
                savedSlot.getId(),
                savedSlot.getStartTime(),
                savedSlot.getEndTime(),
                savedSlot.getStatus()
        );
    }

    public List<SlotResponse> getAllSlots() {
        return slotRepository.findAll()
                .stream()
                .map(slot -> new SlotResponse(
                        slot.getId(),
                        slot.getStartTime(),
                        slot.getEndTime(),
                        slot.getStatus()
                ))
                .toList();
    }
}

