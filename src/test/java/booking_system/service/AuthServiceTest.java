package booking_system.service;

import booking_system.dto.AuthResponse;
import booking_system.dto.LoginRequestDto;
import booking_system.security.CustomUserDetailsService;
import booking_system.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private CustomUserDetailsService customUserDetailsService;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void login_shouldReturnToken_whenCredentialsAreValid() {
        // given
        LoginRequestDto request = new LoginRequestDto();
        request.setUsername("user1");
        request.setPassword("password123");

        UserDetails userDetails = new User(
                "user1",
                "password123",
                Collections.emptyList()
        );

        when(customUserDetailsService.loadUserByUsername("user1")).thenReturn(userDetails);
        when(jwtService.generateToken(userDetails)).thenReturn("mock-jwt-token");

        // when
        AuthResponse response = authService.login(request);

        // then
        assertNotNull(response);
        assertEquals("mock-jwt-token", response.getToken());

        verify(authenticationManager, times(1)).authenticate(any());
        verify(customUserDetailsService, times(1)).loadUserByUsername("user1");
        verify(jwtService, times(1)).generateToken(userDetails);
    }

    @Test
    void login_shouldThrowException_whenCredentialsAreInvalid() {
        // given
        LoginRequestDto request = new LoginRequestDto();
        request.setUsername("user1");
        request.setPassword("wrong-password");

        doThrow(new BadCredentialsException("Invalid credentials"))
                .when(authenticationManager)
                .authenticate(any());

        // when + then
        assertThrows(BadCredentialsException.class, () -> authService.login(request));

        verify(authenticationManager, times(1)).authenticate(any());
        verify(customUserDetailsService, never()).loadUserByUsername(anyString());
        verify(jwtService, never()).generateToken(any());
    }
}