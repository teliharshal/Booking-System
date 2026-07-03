package booking_system.controller;

import booking_system.dto.AuthResponse;
import booking_system.dto.LoginRequestDto;
import booking_system.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequestDto request) {
        return authService.login(request);
    }
}