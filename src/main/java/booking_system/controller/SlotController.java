package booking_system.controller;

import booking_system.dto.SlotRequest;
import booking_system.dto.SlotResponse;
import booking_system.service.SlotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/slots")
@RequiredArgsConstructor
public class SlotController {

    private final SlotService slotService;

    @PostMapping
    public SlotResponse createSlot(@Valid @RequestBody SlotRequest request) {
        return slotService.createSlot(request);
    }

    @GetMapping
    public List<SlotResponse> getAllSlots() {
        return slotService.getAllSlots();
    }
}

